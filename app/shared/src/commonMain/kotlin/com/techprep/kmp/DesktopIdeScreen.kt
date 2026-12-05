package com.techprep.kmp

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techprep.kmp.core.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class UserRole {
    NONE,
    CANDIDATE,
    RECRUITER
}

private enum class CandidateTab(val label: String) {
    CATALOG("Work & Problems"),
    WORKSPACE("Studio IDE"),
    CV_AUDIT("CV & Skills"),
    PLAYBOOK("Playbook")
}

private enum class SkillStatus(val badge: String) {
    VERIFIED("Verified"),
    NEEDS_WORK("Needs Practice"),
    UNVERIFIED("Unverified Claim")
}

private fun generateShareCode(name: String): String {
    val clean = name.trim().uppercase().filter { it.isLetter() }.take(4).ifEmpty { "USER" }
    return "$clean-2026"
}

private fun parseSkillsList(raw: String): List<String> =
    raw.split(",", "\n", ";")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinct()

private fun evaluateSkillAgainstPortfolio(
    skill: String,
    submissions: List<PortfolioSubmission>
): Pair<SkillStatus, String> {
    val key = skill.lowercase()
    val matching = submissions.filter { sub ->
        val problem = TechPrepRepository.getProblemById(sub.problemId)
        sub.language.displayName.lowercase().contains(key) ||
                key.contains(sub.language.displayName.lowercase()) ||
                sub.problemTitle.lowercase().contains(key) ||
                (problem?.category?.lowercase()?.contains(key) == true) ||
                (problem?.category?.lowercase()?.split("&", " ")?.any { it.length > 2 && key.contains(it) } == true)
    }
    if (matching.isEmpty()) {
        return SkillStatus.UNVERIFIED to "Claimed in CV, no solved interview problem yet."
    }
    val best = matching.maxOf { it.evaluation.overallScore }
    return if (best >= 80) {
        SkillStatus.VERIFIED to "Proven in ${matching.size} interview(s) • Best score $best%"
    } else {
        SkillStatus.NEEDS_WORK to "Attempted ($best%), aim for >= 80% to verify."
    }
}
@Composable
fun DesktopIdeScreen(
    syncClient: InterviewSyncClient,
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit
) {
    val palette = LocalPastelPalette.current
    val scope = rememberCoroutineScope()

    var currentRole by remember { mutableStateOf(UserRole.NONE) }
    var candidateName by remember { mutableStateOf("Alex Popescu") }
    var candidateBio by remember {
        mutableStateOf("Software Engineering candidate focusing on clean algorithms, Kotlin Multiplatform, and clear technical communication.")
    }
    var candidateCvRaw by remember {
        mutableStateOf("Kotlin, C++, Arrays & Hashing, Stack, Sliding Window, Trees, Heaps")
    }
    var candidateShareCode by remember { mutableStateOf("ALEX-2026") }
    var recruiterLookupCode by remember { mutableStateOf("ALEX-2026") }

    var candidateTab by remember { mutableStateOf(CandidateTab.CATALOG) }
    var selectedProblem by remember { mutableStateOf(TechPrepRepository.problems.first()) }
    var selectedLanguage by remember { mutableStateOf(ProgrammingLanguage.KOTLIN) }
    var codeText by remember {
        mutableStateOf(selectedProblem.starterCode[selectedLanguage] ?: "")
    }

    var activeSession by remember { mutableStateOf<InterviewSession?>(null) }
    var showPairDialog by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf("Editorial Studio Ready.") }
    var isSubmitting by remember { mutableStateOf(false) }
    var evaluationResult by remember { mutableStateOf<AiEvaluationResult?>(null) }
    var portfolioList by remember { mutableStateOf(TechPrepRepository.initialPortfolio) }

    LaunchedEffect(Unit) {
        syncClient.getPortfolio().onSuccess { remote ->
            if (remote.isNotEmpty()) portfolioList = remote
        }
    }

    LaunchedEffect(activeSession?.sessionCode) {
        val code = activeSession?.sessionCode ?: return@LaunchedEffect
        while (true) {
            delay(2000)
            syncClient.getSession(code).onSuccess { updated ->
                activeSession = updated
                if (updated.evaluationResult != null) {
                    evaluationResult = updated.evaluationResult
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.background)
                .padding(horizontal = 36.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                Text(
                    text = if (currentRole == UserRole.CANDIDATE) candidateName else "TechPrepKMP",
                    color = palette.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp
                )
                Text(
                    text = when (currentRole) {
                        UserRole.NONE -> "INTERVIEW & CV PORTFOLIO STUDIO"
                        UserRole.CANDIDATE -> "CANDIDATE • $candidateShareCode"
                        UserRole.RECRUITER -> "RECRUITER VERIFICATION (READ-ONLY)"
                    },
                    color = palette.textSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                if (currentRole == UserRole.CANDIDATE) {
                    CandidateTab.entries.forEach { tab ->
                        val isSelected = candidateTab == tab
                        Text(
                            text = tab.label,
                            color = if (isSelected) palette.textPrimary else palette.textSecondary,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 14.sp,
                            modifier = Modifier.clickable { candidateTab = tab }
                        )
                    }

                    if (activeSession != null) {
                        val session = activeSession!!
                        val connected = session.status != SessionStatus.WAITING_FOR_PHONE
                        Text(
                            text = if (connected) "● Phone #${session.sessionCode}" else "○ Code ${session.sessionCode}",
                            color = if (connected) palette.easyMint else palette.mediumPeach,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp
                        )
                    }
                }

                if (currentRole != UserRole.NONE) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(palette.surfaceElevated)
                            .border(1.dp, palette.border, CircleShape)
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val roles = listOf(
                            UserRole.CANDIDATE to "Candidate",
                            UserRole.RECRUITER to "Recruiter"
                        )
                        roles.forEach { (role, label) ->
                            val selected = currentRole == role
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (selected) palette.primary else Color.Transparent)
                                    .clickable {
                                        if (role == UserRole.RECRUITER) {
                                            recruiterLookupCode = candidateShareCode
                                        }
                                        currentRole = role
                                    }
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = label,
                                    color = if (selected) palette.onPrimary else palette.textSecondary,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .border(1.dp, palette.border, CircleShape)
                        .clickable { onToggleTheme() }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (isDarkMode) "Light" else "Dark",
                        color = palette.textPrimary,
                        fontSize = 12.sp
                    )
                }
            }
        }

        HorizontalDivider(color = palette.border, thickness = 1.dp)
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (currentRole) {
                UserRole.NONE -> {
                    EditorialRoleGate(
                        candidateName = candidateName,
                        onCandidateNameChange = {
                            candidateName = it
                            candidateShareCode = generateShareCode(it)
                        },
                        generatedShareCode = candidateShareCode,
                        onEnterCandidate = {
                            candidateShareCode = generateShareCode(candidateName)
                            candidateTab = CandidateTab.CATALOG
                            statusMessage = "Signed in as $candidateName • Share Code: $candidateShareCode"
                            currentRole = UserRole.CANDIDATE
                        },
                        recruiterCodeInput = recruiterLookupCode,
                        onRecruiterCodeChange = { recruiterLookupCode = it.uppercase() },
                        onEnterRecruiter = {
                            statusMessage = "Viewing Read-Only Portfolio for $recruiterLookupCode"
                            currentRole = UserRole.RECRUITER
                        }
                    )
                }

                UserRole.CANDIDATE -> {
                    when (candidateTab) {
                        CandidateTab.CATALOG -> {
                            EditorialProblemCatalogPage(
                                candidateName = candidateName,
                                candidateBio = candidateBio,
                                problems = TechPrepRepository.problems,
                                onOpenProblem = { problem ->
                                    selectedProblem = problem
                                    codeText = problem.starterCode[selectedLanguage] ?: ""
                                    evaluationResult = null
                                    candidateTab = CandidateTab.WORKSPACE
                                    statusMessage = "Selected ${problem.title}."
                                },
                                onOpenCvAudit = { candidateTab = CandidateTab.CV_AUDIT }
                            )
                        }

                        CandidateTab.WORKSPACE -> {
                            FocusedWorkspacePage(
                                problem = selectedProblem,
                                selectedLanguage = selectedLanguage,
                                onLanguageChange = { lang ->
                                    selectedLanguage = lang
                                    codeText = selectedProblem.starterCode[lang] ?: ""
                                },
                                codeText = codeText,
                                onCodeChange = { codeText = it },
                                activeSession = activeSession,
                                evaluationResult = evaluationResult,
                                isSubmitting = isSubmitting,
                                onPairPhone = {
                                    scope.launch {
                                        statusMessage = "Creating mobile session..."
                                        syncClient.createSession(selectedProblem.id, selectedLanguage)
                                            .onSuccess { session ->
                                                activeSession = session
                                                evaluationResult = null
                                                showPairDialog = true
                                                statusMessage = "Session ${session.sessionCode} ready for mobile companion."
                                            }
                                            .onFailure {
                                                showPairDialog = true
                                                statusMessage = "Server offline (start ApplicationKt to pair phone)."
                                            }
                                    }
                                },
                                onSubmit = {
                                    scope.launch {
                                        isSubmitting = true
                                        statusMessage = "Evaluating solution & communication..."
                                        val session = activeSession
                                        if (session != null) {
                                            syncClient.submitInterview(session.sessionCode, codeText)
                                                .onSuccess { updated ->
                                                    activeSession = updated
                                                    evaluationResult = updated.evaluationResult
                                                    statusMessage = "Evaluation complete."
                                                }
                                                .onFailure {
                                                    evaluationResult = GeminiAiService().evaluateInterview(
                                                        selectedProblem, selectedLanguage, codeText, ""
                                                    )
                                                    statusMessage = "Evaluated locally."
                                                }
                                        } else {
                                            evaluationResult = GeminiAiService().evaluateInterview(
                                                selectedProblem, selectedLanguage, codeText, ""
                                            )
                                            statusMessage = "Evaluation complete."
                                        }
                                        isSubmitting = false
                                    }
                                },
                                onSaveToPortfolio = { eval ->
                                    scope.launch {
                                        val skills = parseSkillsList(candidateCvRaw)
                                        val submission = PortfolioSubmission(
                                            id = "sub-${selectedProblem.id}-${selectedLanguage.name}",
                                            shareCode = candidateShareCode,
                                            candidateName = candidateName,
                                            cvSkills = skills,
                                            problemId = selectedProblem.id,
                                            problemTitle = selectedProblem.title,
                                            difficulty = selectedProblem.difficulty,
                                            language = selectedLanguage,
                                            submittedCode = codeText,
                                            spokenExplanation = activeSession?.spokenExplanation.orEmpty(),
                                            evaluation = eval
                                        )
                                        portfolioList = listOf(submission) + portfolioList.filterNot {
                                            it.shareCode == submission.shareCode &&
                                                    it.problemId == submission.problemId &&
                                                    it.language == submission.language
                                        }
                                        syncClient.saveToPortfolio(submission)
                                        statusMessage =
                                            "Published to portfolio ($candidateShareCode) & updated CV Skill Audit."
                                    }
                                }
                            )
                        }

                        CandidateTab.CV_AUDIT -> {
                            val mySubmissions = remember(portfolioList, candidateShareCode) {
                                portfolioList.filter { it.shareCode.equals(candidateShareCode, ignoreCase = true) }
                            }
                            CandidateCvAuditPage(
                                candidateName = candidateName,
                                candidateBio = candidateBio,
                                onBioChange = { candidateBio = it },
                                cvSkillsRaw = candidateCvRaw,
                                onCvSkillsChange = { candidateCvRaw = it },
                                submissions = mySubmissions
                            )
                        }

                        CandidateTab.PLAYBOOK -> {
                            InterviewPlaybookPage()
                        }
                    }
                }

                UserRole.RECRUITER -> {
                    val matchingSubmissions = remember(portfolioList, recruiterLookupCode) {
                        portfolioList.filter { it.shareCode.equals(recruiterLookupCode.trim(), ignoreCase = true) }
                    }
                    RecruiterPortfolioPage(
                        lookupCode = recruiterLookupCode.trim(),
                        onLookupCodeChange = { recruiterLookupCode = it.uppercase() },
                        submissions = matchingSubmissions
                    )
                }
            }
        }
        if (showPairDialog) {
            AlertDialog(
                onDismissRequest = { showPairDialog = false },
                containerColor = palette.surface,
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "MOBILE VOICE COMPANION",
                            color = palette.textSecondary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp
                        )
                        Text(
                            text = if (activeSession != null) "Session Code: ${activeSession!!.sessionCode}" else "Server Offline",
                            color = palette.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        )
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (activeSession != null) {
                            Text(
                                text = "1. Open TechPrepKMP on your Android phone (or emulator).",
                                color = palette.textPrimary,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "2. Keep Server URL as http://127.0.0.1:8080 (for USB with adb reverse tcp:8080 tcp:8080) or http://10.0.2.2:8080 (for Emulator).",
                                color = palette.textSecondary,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "3. Enter the 4-digit code ${activeSession!!.sessionCode} and tap 'Join Live Interview'.",
                                color = palette.textPrimary,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "4. Tap the microphone button on your phone to speak your approach & Big-O complexity while coding here.",
                                color = palette.secondary,
                                fontSize = 13.sp
                            )
                        } else {
                            Text(
                                text = "Could not reach the Ktor sync server on port 8080. Make sure 'ApplicationKt' is running in IntelliJ, then click 'Pair Phone' again.",
                                color = palette.hardCoral,
                                fontSize = 13.sp
                            )
                        }
                    }
                },
                confirmButton = {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(palette.primary)
                            .clickable { showPairDialog = false }
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        Text("Got it", color = palette.onPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            )
        }

        HorizontalDivider(color = palette.border, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.background)
                .padding(horizontal = 36.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(statusMessage, color = palette.textSecondary, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
            Text("PORTFOLIO • 2026", color = palette.textSecondary, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
        }
    }
}
@Composable
private fun EditorialRoleGate(
    candidateName: String,
    onCandidateNameChange: (String) -> Unit,
    generatedShareCode: String,
    onEnterCandidate: () -> Unit,
    recruiterCodeInput: String,
    onRecruiterCodeChange: (String) -> Unit,
    onEnterRecruiter: () -> Unit
) {
    val palette = LocalPastelPalette.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 48.dp, vertical = 36.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp)
    ) {
        Text(
            text = "PORTFOLIO • 2026 / INTERVIEW STUDIO",
            color = palette.textSecondary,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            letterSpacing = 1.2.sp
        )

        Text(
            text = "Quiet, structured\ninterview mastery.",
            color = palette.textPrimary,
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 52.sp,
            letterSpacing = (-1).sp
        )

        Text(
            text = "Practice algorithms in C++, Java, Python, or Kotlin, narrate your reasoning via mobile voice-to-text, and verify CV skills with real interview proof.",
            color = palette.textSecondary,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            modifier = Modifier.widthIn(max = 620.dp)
        )

        HorizontalDivider(color = palette.border, thickness = 1.dp)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(palette.surfaceElevated, RoundedCornerShape(16.dp))
                    .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                    .padding(28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "(01) CANDIDATE WORKSPACE",
                    color = palette.textSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp
                )
                Text(
                    text = "Practice & Verify CV",
                    color = palette.textPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Enter your name to generate a personal Portfolio Share Code ($generatedShareCode) and audit your CV claims against solved interviews.",
                    color = palette.textSecondary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )

                OutlinedTextField(
                    value = candidateName,
                    onValueChange = onCandidateNameChange,
                    label = { Text("Candidate Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(palette.primary)
                        .clickable(enabled = candidateName.trim().isNotEmpty()) { onEnterCandidate() }
                        .padding(horizontal = 22.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "Start an interview",
                        color = palette.onPrimary,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(palette.surface, RoundedCornerShape(16.dp))
                    .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                    .padding(28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "(02) RECRUITER PORTAL",
                    color = palette.textSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp
                )
                Text(
                    text = "Inspect Candidate Proof",
                    color = palette.textPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Enter a candidate's Share Code (e.g. ALEX-2026) to review their CV skill verification matrix, submitted code, and voice transcripts in Read-Only mode.",
                    color = palette.textSecondary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )

                OutlinedTextField(
                    value = recruiterCodeInput,
                    onValueChange = onRecruiterCodeChange,
                    label = { Text("Share Code (e.g. ALEX-2026)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .border(1.dp, palette.primary, CircleShape)
                        .clickable(enabled = recruiterCodeInput.trim().isNotEmpty()) { onEnterRecruiter() }
                        .padding(horizontal = 22.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "See the portfolio",
                        color = palette.textPrimary,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}
@Composable
private fun EditorialProblemCatalogPage(
    candidateName: String,
    candidateBio: String,
    problems: List<CodingProblem>,
    onOpenProblem: (CodingProblem) -> Unit,
    onOpenCvAudit: () -> Unit
) {
    val palette = LocalPastelPalette.current
    var filter by remember { mutableStateOf<Difficulty?>(null) }

    val filtered = remember(problems, filter) {
        problems.filter { filter == null || it.difficulty == filter }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 48.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = "PORTFOLIO • 2026",
            color = palette.textSecondary,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            letterSpacing = 1.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column(modifier = Modifier.weight(0.65f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = candidateName,
                    color = palette.textPrimary,
                    fontSize = 46.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-1).sp
                )
                Text(
                    text = candidateBio,
                    color = palette.textSecondary,
                    fontSize = 15.sp,
                    lineHeight = 22.sp
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(palette.primary)
                        .clickable { onOpenProblem(problems.first()) }
                        .padding(horizontal = 20.dp, vertical = 11.dp)
                ) {
                    Text("Start a problem", color = palette.onPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .border(1.dp, palette.border, CircleShape)
                        .clickable { onOpenCvAudit() }
                        .padding(horizontal = 20.dp, vertical = 11.dp)
                ) {
                    Text("Audit CV skills", color = palette.textPrimary, fontSize = 13.sp)
                }
            }
        }

        HorizontalDivider(color = palette.border, thickness = 1.dp)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "(01) SELECTED CHALLENGES",
                    color = palette.textSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp
                )
                Text(
                    text = "Interview problems",
                    color = palette.textPrimary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = filter == null, onClick = { filter = null }, label = { Text("All") })
                Difficulty.entries.forEach { diff ->
                    FilterChip(
                        selected = filter == diff,
                        onClick = { filter = if (filter == diff) null else diff },
                        label = { Text(diff.label) }
                    )
                }
            }
        }

        filtered.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                rowItems.forEach { problem ->
                    val diffColor = when (problem.difficulty) {
                        Difficulty.EASY -> palette.easyMint
                        Difficulty.MEDIUM -> palette.mediumPeach
                        Difficulty.HARD -> palette.hardCoral
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.surfaceElevated)
                            .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                            .clickable { onOpenProblem(problem) }
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = problem.category.uppercase(),
                                color = palette.textSecondary,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp
                            )
                            Text(
                                text = problem.difficulty.label,
                                color = diffColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }

                        Text(
                            text = problem.title,
                            color = palette.textPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = problem.description.lines().firstOrNull().orEmpty(),
                            color = palette.textSecondary,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            maxLines = 2
                        )

                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Open in Studio IDE",
                            color = palette.textPrimary,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp
                        )
                    }
                }
                if (rowItems.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
@Composable
private fun FocusedWorkspacePage(
    problem: CodingProblem,
    selectedLanguage: ProgrammingLanguage,
    onLanguageChange: (ProgrammingLanguage) -> Unit,
    codeText: String,
    onCodeChange: (String) -> Unit,
    activeSession: InterviewSession?,
    evaluationResult: AiEvaluationResult?,
    isSubmitting: Boolean,
    onPairPhone: () -> Unit,
    onSubmit: () -> Unit,
    onSaveToPortfolio: (AiEvaluationResult) -> Unit
) {
    val palette = LocalPastelPalette.current

    Row(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(0.42f)
                .fillMaxHeight()
                .background(palette.surface)
                .border(1.dp, palette.border)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(problem.category.uppercase(), color = palette.textSecondary, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
            Text(problem.title, color = palette.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(problem.description, color = palette.textPrimary, fontSize = 14.sp, lineHeight = 21.sp)

            Text("Examples", color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            problem.examples.forEach { ex ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.surfaceElevated, RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Input: ${ex.input}", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = palette.textPrimary)
                    Text("Output: ${ex.output}", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = palette.easyMint)
                    ex.explanation?.let { Text("Why: $it", fontSize = 12.sp, color = palette.textSecondary) }
                }
            }

            Text("Constraints", color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            problem.constraints.forEach { c ->
                Text("• $c", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = palette.textSecondary)
            }

            Text("Interview Tips", color = palette.mediumPeach, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            problem.interviewHints.forEach { hint ->
                Text("→ $hint", fontSize = 13.sp, color = palette.textSecondary)
            }

            if (!activeSession?.spokenExplanation.isNullOrBlank()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.surfaceElevated, RoundedCornerShape(10.dp))
                        .border(1.dp, palette.secondary, RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("LIVE VOICE TRANSCRIPT (MOBILE)", color = palette.secondary, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                    Text(activeSession!!.spokenExplanation, color = palette.textPrimary, fontSize = 13.sp)
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(0.58f)
                .fillMaxHeight()
                .background(palette.editorBackground)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.surface)
                    .border(1.dp, palette.border)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ProgrammingLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = lang == selectedLanguage,
                            onClick = { onLanguageChange(lang) },
                            label = { Text(lang.displayName, fontSize = 12.sp) }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .border(1.dp, palette.border, CircleShape)
                            .clickable { onPairPhone() }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text("Pair Phone", color = palette.textPrimary, fontSize = 12.sp)
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(palette.primary)
                            .clickable(enabled = !isSubmitting) { onSubmit() }
                            .padding(horizontal = 18.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = if (isSubmitting) "Evaluating..." else "Submit & Review",
                            color = palette.onPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            val lines = remember(codeText) { codeText.lines() }
            Row(
                modifier = Modifier
                    .weight(if (evaluationResult != null) 0.54f else 1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .background(palette.gutterBackground)
                        .padding(horizontal = 14.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    lines.forEachIndexed { index, _ ->
                        Text(
                            text = "${index + 1}",
                            color = palette.textSecondary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )
                    }
                }

                BasicTextField(
                    value = codeText,
                    onValueChange = onCodeChange,
                    textStyle = TextStyle(
                        color = palette.textPrimary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    ),
                    cursorBrush = SolidColor(palette.primary),
                    modifier = Modifier.weight(1f).padding(horizontal = 14.dp)
                )
            }

            evaluationResult?.let { eval ->
                Column(
                    modifier = Modifier
                        .weight(0.46f)
                        .fillMaxWidth()
                        .background(palette.surface)
                        .border(1.dp, palette.border)
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Evaluation Score: ${eval.overallScore} / 100", color = palette.easyMint, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(palette.primary)
                                .clickable { onSaveToPortfolio(eval) }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text("Publish & Verify CV", color = palette.onPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                    Text("Code Analysis: " + eval.codeCorrectnessSummary, color = palette.textPrimary, fontSize = 13.sp)
                    Text("Complexity: Time ${eval.timeComplexity}  |  Space ${eval.spaceComplexity}", color = palette.mediumPeach, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                    Text("Communication: " + eval.communicationFeedback, color = palette.textSecondary, fontSize = 13.sp)
                }
            }
        }
    }
}
@Composable
private fun CandidateCvAuditPage(
    candidateName: String,
    candidateBio: String,
    onBioChange: (String) -> Unit,
    cvSkillsRaw: String,
    onCvSkillsChange: (String) -> Unit,
    submissions: List<PortfolioSubmission>
) {
    val palette = LocalPastelPalette.current
    val skills = remember(cvSkillsRaw) { parseSkillsList(cvSkillsRaw) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 48.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        Text("(02) CV & SKILL AUDIT", color = palette.textSecondary, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
        Text("Resume Claims vs. Interview Proof", color = palette.textPrimary, fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Text(
            text = "List the languages and algorithmic skills written on your CV. As you solve challenges and publish them, TechPrepKMP verifies each skill for recruiters.",
            color = palette.textSecondary,
            fontSize = 14.sp
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Column(
                modifier = Modifier
                    .weight(0.45f)
                    .background(palette.surface, RoundedCornerShape(14.dp))
                    .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("EDIT CANDIDATE CV PROFILE", color = palette.textSecondary, fontFamily = FontFamily.Monospace, fontSize = 11.sp)

                OutlinedTextField(
                    value = candidateBio,
                    onValueChange = onBioChange,
                    label = { Text("Editorial Headline / Bio ($candidateName)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = cvSkillsRaw,
                    onValueChange = onCvSkillsChange,
                    label = { Text("CV Skills (comma-separated)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column(
                modifier = Modifier
                    .weight(0.55f)
                    .background(palette.surfaceElevated, RoundedCornerShape(14.dp))
                    .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("LIVE CV VERIFICATION MATRIX (${submissions.size} SOLVED)", color = palette.textSecondary, fontFamily = FontFamily.Monospace, fontSize = 11.sp)

                skills.forEach { skill ->
                    val (status, detail) = evaluateSkillAgainstPortfolio(skill, submissions)
                    val badgeColor = when (status) {
                        SkillStatus.VERIFIED -> palette.easyMint
                        SkillStatus.NEEDS_WORK -> palette.mediumPeach
                        SkillStatus.UNVERIFIED -> palette.hardCoral
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(palette.surface, RoundedCornerShape(10.dp))
                            .border(1.dp, palette.border, RoundedCornerShape(10.dp))
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(skill, color = palette.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                            Text(detail, color = palette.textSecondary, fontSize = 12.sp)
                        }
                        Text(
                            text = status.badge,
                            color = badgeColor,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}
@Composable
private fun InterviewPlaybookPage() {
    val palette = LocalPastelPalette.current
    var selectedArticle by remember { mutableStateOf(TechPrepRepository.theoryArticles.first()) }

    Row(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .width(310.dp)
                .fillMaxHeight()
                .background(palette.surface)
                .border(1.dp, palette.border)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("(03) INTERVIEW PLAYBOOK", color = palette.textSecondary, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
            TechPrepRepository.theoryArticles.forEach { article ->
                val selected = article.id == selectedArticle.id
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) palette.surfaceElevated else Color.Transparent)
                        .clickable { selectedArticle = article }
                        .padding(14.dp)
                ) {
                    Text(article.title, color = palette.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("${article.category} • ${article.readTimeMinutes} min", color = palette.textSecondary, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(40.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(selectedArticle.category.uppercase(), color = palette.textSecondary, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
            Text(selectedArticle.title, color = palette.textPrimary, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Text(selectedArticle.summary, color = palette.textSecondary, fontSize = 15.sp, lineHeight = 22.sp)

            selectedArticle.sections.forEach { sec ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.surface, RoundedCornerShape(12.dp))
                        .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(sec.heading, color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(sec.content, color = palette.textSecondary, fontSize = 14.sp, lineHeight = 22.sp)
                }
            }

            Text("Actionable Checklist", color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            selectedArticle.interviewTips.forEach { tip ->
                Text("→ $tip", color = palette.textSecondary, fontSize = 14.sp)
            }
        }
    }
}
@Composable
private fun RecruiterPortfolioPage(
    lookupCode: String,
    onLookupCodeChange: (String) -> Unit,
    submissions: List<PortfolioSubmission>
) {
    val palette = LocalPastelPalette.current
    var selectedSubmission by remember(submissions) { mutableStateOf(submissions.firstOrNull()) }

    val avgScore = remember(submissions) {
        if (submissions.isEmpty()) 0 else submissions.map { it.evaluation.overallScore }.average().toInt()
    }
    val candidateDisplayName = submissions.firstOrNull()?.candidateName ?: "Unknown Candidate"
    val candidateSkills = submissions.firstOrNull()?.cvSkills.orEmpty()

    Row(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .width(340.dp)
                .fillMaxHeight()
                .background(palette.surface)
                .border(1.dp, palette.border)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                "CANDIDATE LOOKUP (READ-ONLY)",
                color = palette.textSecondary,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp
            )

            OutlinedTextField(
                value = lookupCode,
                onValueChange = onLookupCodeChange,
                label = { Text("Candidate Share Code") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (submissions.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.surfaceElevated, RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        candidateDisplayName,
                        color = palette.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        "Verified Interviews: ${submissions.size} • Avg Score: $avgScore%",
                        color = palette.easyMint,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp
                    )
                }
            }

            Text(
                "VERIFIED SUBMISSIONS",
                color = palette.textSecondary,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp
            )

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(submissions) { item ->
                    val isSelected = item.id == selectedSubmission?.id
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) palette.surfaceElevated else palette.background)
                            .border(
                                1.dp,
                                if (isSelected) palette.primary else palette.border,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedSubmission = item }
                            .padding(12.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                item.problemTitle,
                                color = palette.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                            Text(
                                "${item.evaluation.overallScore}%",
                                color = palette.easyMint,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${item.language.displayName} • ${item.difficulty.label} • ${item.evaluation.timeComplexity}",
                            color = palette.textSecondary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        val item = selectedSubmission
        if (item == null) {
            Box(modifier = Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No portfolio found for '$lookupCode'. Try 'ALEX-2026' or publish an interview in Candidate Mode.",
                    color = palette.textSecondary
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(36.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text(
                    "PORTFOLIO • 2026 / VERIFIED CANDIDATE",
                    color = palette.textSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            item.candidateName,
                            color = palette.textPrimary,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Inspecting: ${item.problemTitle} (${item.language.displayName}) • Strict Read-Only",
                            color = palette.textSecondary,
                            fontSize = 14.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(palette.primary)
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                    ) {
                        Text(
                            "Score: ${item.evaluation.overallScore} / 100",
                            color = palette.onPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }

                if (candidateSkills.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(palette.surfaceElevated, RoundedCornerShape(12.dp))
                            .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "(01) CV SKILL VERIFICATION MATRIX",
                            color = palette.textSecondary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp
                        )
                        candidateSkills.forEach { skill ->
                            val (status, detail) = evaluateSkillAgainstPortfolio(skill, submissions)
                            val color = when (status) {
                                SkillStatus.VERIFIED -> palette.easyMint
                                SkillStatus.NEEDS_WORK -> palette.mediumPeach
                                SkillStatus.UNVERIFIED -> palette.hardCoral
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("$skill — $detail", color = palette.textPrimary, fontSize = 13.sp)
                                Text(
                                    status.badge,
                                    color = color,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.editorBackground, RoundedCornerShape(12.dp))
                        .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "(02) SUBMITTED SOLUTION (READ-ONLY)",
                        color = palette.textSecondary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp
                    )
                    Text(
                        text = item.submittedCode,
                        color = palette.textPrimary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    )
                }

                if (item.spokenExplanation.isNotBlank()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(palette.surface, RoundedCornerShape(12.dp))
                            .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "(03) SPOKEN INTERVIEW TRANSCRIPT",
                            color = palette.secondary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp
                        )
                        Text(
                            "'" + item.spokenExplanation + "'",
                            color = palette.textPrimary,
                            fontSize = 14.sp,
                            lineHeight = 21.sp
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.surface, RoundedCornerShape(12.dp))
                        .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "(04) TECHNICAL ASSESSMENT",
                        color = palette.textSecondary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp
                    )
                    Text(item.evaluation.codeCorrectnessSummary, color = palette.textPrimary, fontSize = 14.sp)
                    Text(
                        text = "Detected Complexity: Time ${item.evaluation.timeComplexity} | Space ${item.evaluation.spaceComplexity}",
                        color = palette.mediumPeach,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp
                    )
                    Text(
                        "Communication: " + item.evaluation.communicationFeedback,
                        color = palette.textSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}