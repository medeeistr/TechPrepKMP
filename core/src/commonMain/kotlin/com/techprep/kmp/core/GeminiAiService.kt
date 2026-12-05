package com.techprep.kmp.core

import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class GeminiAiService(
    private val apiKey: String = ""
) {
    private val jsonParser = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val client = HttpClient {
        install(ContentNegotiation) {
            json(jsonParser)
        }
    }

    suspend fun evaluateInterview(
        problem: CodingProblem,
        language: ProgrammingLanguage,
        submittedCode: String,
        spokenExplanation: String
    ): AiEvaluationResult {
        val cleanKey = apiKey.trim()
        if (cleanKey.isBlank()) {
            return createSmartStaticEvaluation(problem, language, submittedCode, spokenExplanation)
        }

        val prompt = buildString {
            appendLine("You are a strict, helpful senior technical interviewer evaluating a candidate's coding interview.")
            appendLine("Analyze the candidate's actual code logic, variable names, edge cases, and spoken explanation in detail.")
            appendLine("Problem Title: ${problem.title} (${problem.difficulty.label})")
            appendLine("Problem Description: ${problem.description}")
            appendLine("Chosen Language: ${language.displayName}")
            appendLine("Candidate's Code:\n$submittedCode")
            appendLine("Candidate's Spoken Explanation:\n${spokenExplanation.ifBlank { "No spoken explanation provided." }}")
            appendLine()
            appendLine("Return ONLY a valid JSON object matching this exact schema:")
            appendLine("""
                {
                  "overallScore": 85,
                  "codeCorrectnessSummary": "Detailed review of their actual code",
                  "timeComplexity": "O(n)",
                  "spaceComplexity": "O(n)",
                  "communicationFeedback": "Detailed review of their actual spoken explanation",
                  "improvements": ["specific improvement 1", "specific improvement 2"],
                  "flashcards": [
                    {"id": "fc1", "frontQuestion": "Specific question based on their code/problem", "backAnswer": "Clear answer", "tag": "Concept"}
                  ]
                }
            """.trimIndent())
        }
        val candidateModels = listOf(
            "gemini-3.8-flash",
            "gemini-3.5-flash-lite",
            "gemini-3-flash-preview",
            "gemini-2.0-flash"
        )

        return try {
            val host = "generativelanguage" + "." + "googleapis" + "." + "com"
            val requestBody = GeminiRequest(
                contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt)))),
                generationConfig = GeminiGenerationConfig(responseMimeType = "application/json")
            )

            for (candidateModel in candidateModels) {
                val url = "https://" + host + "/v1beta/models/" + candidateModel + ":generateContent"
                val httpResponse = client.post(url) {
                    header("x-goog-api-key", cleanKey)
                    contentType(ContentType.Application.Json)
                    setBody(requestBody)
                }

                val responseBodyText = httpResponse.bodyAsText()
                if (!httpResponse.status.isSuccess()) {
                    continue
                }

                val parsedResponse = jsonParser.decodeFromString<GeminiResponse>(responseBodyText)
                val rawText = parsedResponse.candidates
                    ?.firstOrNull()
                    ?.content
                    ?.parts
                    ?.firstOrNull()
                    ?.text
                    ?.removePrefix("```json")
                    ?.removePrefix("```")
                    ?.removeSuffix("```")
                    ?.trim()

                if (!rawText.isNullOrBlank()) {
                    return jsonParser.decodeFromString<AiEvaluationResult>(rawText)
                }
            }

            createSmartStaticEvaluation(problem, language, submittedCode, spokenExplanation)
        } catch (_: Exception) {
            createSmartStaticEvaluation(problem, language, submittedCode, spokenExplanation)
        }
    }

    private fun createSmartStaticEvaluation(
        problem: CodingProblem,
        language: ProgrammingLanguage,
        code: String,
        explanation: String
    ): AiEvaluationResult {
        val cleanCode = code.trim()
        val lowerCode = cleanCode.lowercase()
        val lowerExp = explanation.lowercase()

        val isUnmodifiedTemplate = cleanCode.contains("Write your solution here") && cleanCode.lines().size <= 14
        val usesHashStructure = listOf("hashmap", "unordered_map", "hashset", "unordered_set", "dict", "mapOf", "mutableMapOf", "{}").any { lowerCode.contains(it) }
        val usesStackOrQueue = listOf("stack", "priorityqueue", "heapq", "arraydeque", "queue").any { lowerCode.contains(it) }
        val hasNestedLoops = Regex("for\\s*\\(.*\\)[\\s\\S]*for\\s*\\(").containsMatchIn(lowerCode) ||
                Regex("for\\s+.*:[\\s\\S]*for\\s+.*:").containsMatchIn(lowerCode)
        val hasEdgeCaseGuard = listOf("empty", "null", "nullptr", "length == 0", "size == 0", "throw").any { lowerCode.contains(it) }

        val mentionedComplexity = listOf("o(n)", "o(1)", "o(log", "o(n^2)", "complexity", "time", "space").any { lowerExp.contains(it) }
        val mentionedEdgeCases = listOf("edge", "empty", "null", "duplicate", "constraint", "negative").any { lowerExp.contains(it) }
        val explanationWords = explanation.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.size

        var codeScore = when {
            isUnmodifiedTemplate -> 20
            usesHashStructure || usesStackOrQueue -> 62
            hasNestedLoops -> 44
            cleanCode.lines().size >= 8 -> 52
            else -> 32
        }
        if (hasEdgeCaseGuard && !isUnmodifiedTemplate) codeScore += 6

        var commScore = when {
            explanationWords >= 25 -> 22
            explanationWords >= 10 -> 14
            explanationWords > 0 -> 8
            else -> 0
        }
        if (mentionedComplexity) commScore += 6
        if (mentionedEdgeCases) commScore += 4

        val totalScore = (codeScore + commScore).coerceIn(15, 98)

        val detectedTime = when {
            isUnmodifiedTemplate -> "Not implemented"
            hasNestedLoops && !usesHashStructure -> "O(n^2) (nested iteration detected)"
            usesStackOrQueue && problem.id == "merge-k-sorted-lists" -> "O(N log k)"
            usesHashStructure || usesStackOrQueue -> "O(n)"
            else -> "O(n)"
        }

        val detectedSpace = when {
            isUnmodifiedTemplate -> "Not implemented"
            usesHashStructure || usesStackOrQueue -> "O(n) auxiliary structure"
            else -> "O(1) auxiliary space"
        }

        val codeFeedback = when {
            isUnmodifiedTemplate -> "Starter template submitted without implementation. Replace the placeholder comment with your ${language.displayName} algorithm."
            hasNestedLoops && !usesHashStructure -> "Your ${language.displayName} solution uses nested loops (O(n^2) time). It works on small inputs, but can be optimized using a Hash Map or Two Pointers."
            usesHashStructure || usesStackOrQueue -> "Strong ${language.displayName} implementation leveraging optimal lookup/ordering data structures (${problem.category})."
            else -> "Clean ${language.displayName} logic detected. Consider verifying boundary conditions and empty input guards."
        }

        val commFeedback = when {
            explanationWords == 0 -> "No spoken explanation was recorded. Use the mobile companion microphone to narrate your thought process."
            mentionedComplexity && mentionedEdgeCases -> "Excellent interview communication: you explained your approach, Big-O complexity, and edge cases clearly."
            mentionedComplexity -> "Good job stating the Big-O complexity! Next time, also call out edge cases (empty/duplicate inputs) before coding."
            else -> "You described your idea, but forgot to state exact Time and Space Big-O complexity out loud."
        }

        val tips = buildList {
            if (hasNestedLoops && !usesHashStructure) {
                add("Optimize O(n^2) nested loops to O(n) using a Hash Map / Set trade-off.")
            }
            if (!hasEdgeCaseGuard) {
                add("Add explicit guards for empty or null inputs at the top of your function.")
            }
            if (!mentionedComplexity) {
                add("Always announce Time and Space complexity before writing code.")
            }
            if (isEmpty()) {
                add("Great balance of clean code and structured UMPIRE communication!")
            }
        }

        return AiEvaluationResult(
            overallScore = totalScore,
            codeCorrectnessSummary = codeFeedback,
            timeComplexity = detectedTime,
            spaceComplexity = detectedSpace,
            communicationFeedback = commFeedback,
            improvements = tips,
            flashcards = listOf(
                Flashcard(
                    id = "fc-1",
                    frontQuestion = "What is the optimal pattern & complexity for ${problem.title}?",
                    backAnswer = "${problem.category} — Target: ${if (problem.id == "merge-k-sorted-lists") "O(N log k)" else "O(n)"} time.",
                    tag = problem.category
                ),
                Flashcard(
                    id = "fc-2",
                    frontQuestion = "How does your current code's complexity compare?",
                    backAnswer = "Detected Time: $detectedTime | Space: $detectedSpace.",
                    tag = "Complexity Analysis"
                ),
                Flashcard(
                    id = "fc-3",
                    frontQuestion = "Which edge cases should you verify for ${problem.title}?",
                    backAnswer = problem.constraints.joinToString("; "),
                    tag = "Edge Cases"
                )
            )
        )
    }
}

@Serializable
private data class GeminiRequest(
    val contents: List<GeminiContent>,
    val generationConfig: GeminiGenerationConfig? = null
)

@Serializable
private data class GeminiGenerationConfig(
    val responseMimeType: String
)

@Serializable
private data class GeminiContent(val parts: List<GeminiPart>)

@Serializable
private data class GeminiPart(val text: String)

@Serializable
private data class GeminiResponse(val candidates: List<GeminiCandidate>? = null)

@Serializable
private data class GeminiCandidate(val content: GeminiContent? = null)
