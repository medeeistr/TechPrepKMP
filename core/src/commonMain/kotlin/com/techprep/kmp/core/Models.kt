package com.techprep.kmp.core

import kotlinx.serialization.Serializable

@Serializable
enum class ProgrammingLanguage(val displayName: String, val fileExtension: String) {
    CPP("C++", "cpp"),
    JAVA("Java", "java"),
    PYTHON("Python", "py"),
    KOTLIN("Kotlin", "kt")
}

@Serializable
enum class Difficulty(val label: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard")
}

@Serializable
data class ProblemExample(
    val input: String,
    val output: String,
    val explanation: String? = null
)

@Serializable
data class CodingProblem(
    val id: String,
    val title: String,
    val difficulty: Difficulty,
    val category: String,
    val description: String,
    val constraints: List<String>,
    val examples: List<ProblemExample>,
    val starterCode: Map<ProgrammingLanguage, String>,
    val interviewHints: List<String>
)

@Serializable
data class TheoryArticle(
    val id: String,
    val title: String,
    val category: String,
    val readTimeMinutes: Int,
    val summary: String,
    val sections: List<TheorySection>,
    val interviewTips: List<String>
)

@Serializable
data class TheorySection(
    val heading: String,
    val content: String,
    val codeSnippet: String? = null
)

@Serializable
data class Flashcard(
    val id: String,
    val frontQuestion: String,
    val backAnswer: String,
    val tag: String
)

@Serializable
data class AiEvaluationResult(
    val overallScore: Int,
    val codeCorrectnessSummary: String,
    val timeComplexity: String,
    val spaceComplexity: String,
    val communicationFeedback: String,
    val improvements: List<String>,
    val flashcards: List<Flashcard>
)

@Serializable
enum class SessionStatus {
    WAITING_FOR_PHONE,
    IN_PROGRESS,
    EVALUATING,
    COMPLETED
}

@Serializable
data class InterviewSession(
    val sessionCode: String,
    val problemId: String,
    val selectedLanguage: ProgrammingLanguage,
    val currentCode: String = "",
    val spokenExplanation: String = "",
    val status: SessionStatus = SessionStatus.WAITING_FOR_PHONE,
    val evaluationResult: AiEvaluationResult? = null
)

@Serializable
data class PortfolioSubmission(
    val id: String,
    val shareCode: String = "ALEX-2026",
    val candidateName: String,
    val cvSkills: List<String> = listOf("Kotlin", "C++", "Arrays & Hashing", "Stack", "Sliding Window"),
    val problemId: String,
    val problemTitle: String,
    val difficulty: Difficulty,
    val language: ProgrammingLanguage,
    val submittedCode: String,
    val spokenExplanation: String,
    val evaluation: AiEvaluationResult
)

