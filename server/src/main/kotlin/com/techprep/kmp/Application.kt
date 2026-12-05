package com.techprep.kmp

import com.techprep.kmp.core.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.random.Random

@Serializable
data class CreateSessionRequest(
    val problemId: String,
    val language: ProgrammingLanguage
)

@Serializable
data class UpdateCodeRequest(
    val code: String
)

@Serializable
data class UpdateExplanationRequest(
    val spokenExplanation: String
)

@Serializable
data class SubmitInterviewRequest(
    val code: String
)

private val activeSessions = ConcurrentHashMap<String, InterviewSession>()
private val portfolioItems = CopyOnWriteArrayList<PortfolioSubmission>().apply {
    addAll(TechPrepRepository.initialPortfolio)
}

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    install(ContentNegotiation) {
        json()
    }

    val serverApiKey = System.getenv("GEMINI_API_KEY").orEmpty()
    val aiService = GeminiAiService(apiKey = serverApiKey)

    routing {
        get("/") {
            call.respondText("TechPrepKMP Interview Sync Server is running!")
        }

        post("/api/session/create") {
            val req = call.receive<CreateSessionRequest>()
            val problem = TechPrepRepository.getProblemById(req.problemId)
            if (problem == null) {
                call.respond(HttpStatusCode.NotFound, "Problem not found")
                return@post
            }

            var code: String
            do {
                code = Random.nextInt(1000, 9999).toString()
            } while (activeSessions.containsKey(code))

            val starter = problem.starterCode[req.language] ?: ""
            val session = InterviewSession(
                sessionCode = code,
                problemId = problem.id,
                selectedLanguage = req.language,
                currentCode = starter,
                status = SessionStatus.WAITING_FOR_PHONE
            )
            activeSessions[code] = session
            call.respond(HttpStatusCode.Created, session)
        }

        post("/api/session/{code}/join") {
            val code = call.parameters["code"] ?: return@post call.respond(HttpStatusCode.BadRequest)
            val existing = activeSessions[code] ?: return@post call.respond(HttpStatusCode.NotFound, "Session not found")

            val updated = existing.copy(status = SessionStatus.IN_PROGRESS)
            activeSessions[code] = updated
            call.respond(updated)
        }

        get("/api/session/{code}") {
            val code = call.parameters["code"] ?: return@get call.respond(HttpStatusCode.BadRequest)
            val session = activeSessions[code] ?: return@get call.respond(HttpStatusCode.NotFound, "Session not found")
            call.respond(session)
        }

        post("/api/session/{code}/code") {
            val code = call.parameters["code"] ?: return@post call.respond(HttpStatusCode.BadRequest)
            val existing = activeSessions[code] ?: return@post call.respond(HttpStatusCode.NotFound)
            val req = call.receive<UpdateCodeRequest>()

            val updated = existing.copy(currentCode = req.code)
            activeSessions[code] = updated
            call.respond(updated)
        }

        post("/api/session/{code}/explanation") {
            val code = call.parameters["code"] ?: return@post call.respond(HttpStatusCode.BadRequest)
            val existing = activeSessions[code] ?: return@post call.respond(HttpStatusCode.NotFound)
            val req = call.receive<UpdateExplanationRequest>()

            val updated = existing.copy(spokenExplanation = req.spokenExplanation)
            activeSessions[code] = updated
            call.respond(updated)
        }

        post("/api/session/{code}/submit") {
            val code = call.parameters["code"] ?: return@post call.respond(HttpStatusCode.BadRequest)
            val existing = activeSessions[code] ?: return@post call.respond(HttpStatusCode.NotFound)
            val req = call.receive<SubmitInterviewRequest>()

            val problem = TechPrepRepository.getProblemById(existing.problemId)
                ?: return@post call.respond(HttpStatusCode.NotFound)

            val evaluatingSession = existing.copy(
                currentCode = req.code,
                status = SessionStatus.EVALUATING
            )
            activeSessions[code] = evaluatingSession

            val result = aiService.evaluateInterview(
                problem = problem,
                language = existing.selectedLanguage,
                submittedCode = req.code,
                spokenExplanation = existing.spokenExplanation
            )

            val completedSession = evaluatingSession.copy(
                status = SessionStatus.COMPLETED,
                evaluationResult = result
            )
            activeSessions[code] = completedSession
            call.respond(completedSession)
        }

        // Read-Only Candidate Portfolio endpoints
        get("/api/portfolio") {
            call.respond(portfolioItems.toList())
        }

        post("/api/portfolio") {
            val item = call.receive<PortfolioSubmission>()
            portfolioItems.removeAll { it.problemId == item.problemId && it.language == item.language }
            portfolioItems.add(0, item)
            call.respond(HttpStatusCode.Created, portfolioItems.toList())
        }
    }
}
