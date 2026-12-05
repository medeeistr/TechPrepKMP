package com.techprep.kmp.core

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class CreateSessionPayload(
    val problemId: String,
    val language: ProgrammingLanguage
)

@Serializable
data class UpdateCodePayload(
    val code: String
)

@Serializable
data class UpdateExplanationPayload(
    val spokenExplanation: String
)

@Serializable
data class SubmitInterviewPayload(
    val code: String
)

class InterviewSyncClient(
    var serverBaseUrl: String = "http://127.0.0.1:8080"
) {
    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
    }

    private fun cleanUrl(): String = serverBaseUrl.trimEnd('/')

    suspend fun createSession(problemId: String, language: ProgrammingLanguage): Result<InterviewSession> =
        runCatching {
            client.post("${cleanUrl()}/api/session/create") {
                contentType(ContentType.Application.Json)
                setBody(CreateSessionPayload(problemId, language))
            }.body()
        }

    suspend fun joinSession(sessionCode: String): Result<InterviewSession> =
        runCatching {
            client.post("${cleanUrl()}/api/session/$sessionCode/join").body()
        }

    suspend fun getSession(sessionCode: String): Result<InterviewSession> =
        runCatching {
            client.get("${cleanUrl()}/api/session/$sessionCode").body()
        }

    suspend fun updateCode(sessionCode: String, code: String): Result<InterviewSession> =
        runCatching {
            client.post("${cleanUrl()}/api/session/$sessionCode/code") {
                contentType(ContentType.Application.Json)
                setBody(UpdateCodePayload(code))
            }.body()
        }

    suspend fun updateExplanation(sessionCode: String, explanation: String): Result<InterviewSession> =
        runCatching {
            client.post("${cleanUrl()}/api/session/$sessionCode/explanation") {
                contentType(ContentType.Application.Json)
                setBody(UpdateExplanationPayload(explanation))
            }.body()
        }

    suspend fun submitInterview(
        sessionCode: String,
        code: String
    ): Result<InterviewSession> =
        runCatching {
            client.post("${cleanUrl()}/api/session/$sessionCode/submit") {
                contentType(ContentType.Application.Json)
                setBody(SubmitInterviewPayload(code))
            }.body()
        }

    suspend fun getPortfolio(): Result<List<PortfolioSubmission>> =
        runCatching {
            client.get("${cleanUrl()}/api/portfolio").body()
        }

    suspend fun saveToPortfolio(submission: PortfolioSubmission): Result<List<PortfolioSubmission>> =
        runCatching {
            client.post("${cleanUrl()}/api/portfolio") {
                contentType(ContentType.Application.Json)
                setBody(submission)
            }.body()
        }
}
