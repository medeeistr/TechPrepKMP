package com.techprep.kmp

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techprep.kmp.core.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun MobileCompanionScreen(
    syncClient: InterviewSyncClient,
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    onRequestVoiceInput: ((onTranscript: (String) -> Unit) -> Unit)? = null
) {
    val palette = LocalPastelPalette.current
    val scope = rememberCoroutineScope()

    var serverIpInput by remember { mutableStateOf("http://127.0.0.1:8080") }
    var sessionCodeInput by remember { mutableStateOf("") }
    var activeSession by remember { mutableStateOf<InterviewSession?>(null) }
    var explanationText by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf("Enter the 4-digit code shown on your laptop.") }
    var isRecording by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableStateOf(0) }

    LaunchedEffect(activeSession?.sessionCode, activeSession?.status) {
        val session = activeSession ?: return@LaunchedEffect
        if (session.status == SessionStatus.IN_PROGRESS) {
            while (true) {
                delay(1000)
                elapsedSeconds++
            }
        }
    }

    LaunchedEffect(activeSession?.sessionCode) {
        val code = activeSession?.sessionCode ?: return@LaunchedEffect
        while (true) {
            delay(2000)
            syncClient.getSession(code).onSuccess { updated ->
                activeSession = updated
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("TechPrepKMP", color = palette.primary, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                Text("Mobile Interview Companion", color = palette.textSecondary, fontSize = 13.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (activeSession != null) {
                    val mins = (elapsedSeconds / 60).toString().padStart(2, '0')
                    val secs = (elapsedSeconds % 60).toString().padStart(2, '0')
                    Surface(color = palette.surfaceElevated, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = "⏱ $mins:$secs",
                            color = palette.secondary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                OutlinedButton(onClick = onToggleTheme, shape = RoundedCornerShape(8.dp)) {
                    Text(if (isDarkMode) "☀️" else "🌙", fontSize = 13.sp)
                }
            }
        }

        val session = activeSession
        if (session == null) {
            Surface(
                color = palette.surface,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, palette.border, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Connect to Laptop IDE", color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(
                        "1. Click 'Pair Phone' on your laptop.\n2. Enter the 4-digit session code below.",
                        color = palette.textSecondary,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )

                    OutlinedTextField(
                        value = serverIpInput,
                        onValueChange = {
                            serverIpInput = it
                            syncClient.serverBaseUrl = it
                        },
                        label = { Text("Server URL (USB default: http://127.0.0.1:8080)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = sessionCodeInput,
                        onValueChange = { if (it.length <= 4) sessionCodeInput = it },
                        label = { Text("4-Digit Session Code") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            scope.launch {
                                statusMessage = "Connecting to session $sessionCodeInput..."
                                syncClient.serverBaseUrl = serverIpInput
                                syncClient.joinSession(sessionCodeInput.trim())
                                    .onSuccess { joined ->
                                        activeSession = joined
                                        elapsedSeconds = 0
                                        statusMessage = "Connected! Explain your approach out loud while coding."
                                    }
                                    .onFailure { err ->
                                        statusMessage = "Connection failed: ${err.message ?: "Check adb reverse & server"}"
                                    }
                            }
                        },
                        enabled = sessionCodeInput.length == 4,
                        colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Join Live Interview", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }

                    Text(statusMessage, color = palette.mediumPeach, fontSize = 12.sp)
                }
            }
        } else {
            val problem = TechPrepRepository.getProblemById(session.problemId)

            Surface(
                color = palette.surface,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, palette.border, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = problem?.title ?: "Interview Problem",
                            color = palette.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Code #${session.sessionCode}",
                            color = palette.easyMint,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }

                    Text(
                        text = "Explain your approach, edge cases, and Big-O complexity out loud:",
                        color = palette.textSecondary,
                        fontSize = 13.sp
                    )

                    if (onRequestVoiceInput != null) {
                        Button(
                            onClick = {
                                isRecording = true
                                onRequestVoiceInput { transcript ->
                                    isRecording = false
                                    if (transcript.isNotBlank()) {
                                        explanationText = if (explanationText.isBlank()) transcript else "$explanationText $transcript"
                                        scope.launch {
                                            syncClient.updateExplanation(session.sessionCode, explanationText)
                                        }
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isRecording) palette.hardCoral else palette.secondary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(
                                text = if (isRecording) "🎙️ Listening... Speak now" else "🎙️ Speak Explanation (Voice-to-Text)",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    OutlinedTextField(
                        value = explanationText,
                        onValueChange = { newText ->
                            explanationText = newText
                            scope.launch {
                                syncClient.updateExplanation(session.sessionCode, newText)
                            }
                        },
                        label = { Text("Live Spoken Explanation") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Synced live to your laptop. Click 'Submit & Review' on your laptop when finished!",
                        color = palette.secondary,
                        fontSize = 12.sp
                    )
                }
            }

            session.evaluationResult?.let { eval ->
                Surface(
                    color = palette.surface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, palette.primary, RoundedCornerShape(14.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Interview Review", color = palette.primary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("Score: ${eval.overallScore}/100", color = palette.easyMint, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }

                        Text("Code Summary:", color = palette.textSecondary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(eval.codeCorrectnessSummary, color = palette.textPrimary, fontSize = 13.sp)

                        Text("Communication Feedback:", color = palette.textSecondary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(eval.communicationFeedback, color = palette.textPrimary, fontSize = 13.sp)

                        if (eval.improvements.isNotEmpty()) {
                            Text("Key Improvements:", color = palette.mediumPeach, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            eval.improvements.forEach { tip ->
                                Text("• $tip", color = palette.textPrimary, fontSize = 13.sp)
                            }
                        }
                    }
                }

                Text(
                    text = "Study Flashcards (Tap card to flip)",
                    color = palette.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )

                eval.flashcards.forEach { card ->
                    FlashcardItem(card)
                }
            }

            OutlinedButton(
                onClick = {
                    activeSession = null
                    explanationText = ""
                    elapsedSeconds = 0
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Disconnect / New Session")
            }
        }
    }
}

@Composable
private fun FlashcardItem(card: Flashcard) {
    val palette = LocalPastelPalette.current
    var flipped by remember { mutableStateOf(false) }

    Surface(
        color = if (flipped) palette.primary.copy(alpha = 0.16f) else palette.surfaceElevated,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(
                width = 1.dp,
                color = if (flipped) palette.primary else palette.border,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable { flipped = !flipped }
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (flipped) "ANSWER" else "QUESTION",
                    color = if (flipped) palette.easyMint else palette.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
                Text(
                    text = card.tag,
                    color = palette.textSecondary,
                    fontSize = 11.sp
                )
            }
            Text(
                text = if (flipped) card.backAnswer else card.frontQuestion,
                color = palette.textPrimary,
                fontWeight = if (flipped) FontWeight.Normal else FontWeight.SemiBold,
                fontSize = 15.sp,
                textAlign = TextAlign.Start
            )
            Text(
                text = "Tap to flip ↻",
                color = palette.textSecondary,
                fontSize = 11.sp
            )
        }
    }
}
