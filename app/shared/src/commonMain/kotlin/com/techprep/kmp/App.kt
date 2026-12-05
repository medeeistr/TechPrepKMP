package com.techprep.kmp

import androidx.compose.runtime.*
import com.techprep.kmp.core.InterviewSyncClient

@Composable
fun App(
    onRequestVoiceInput: ((onTranscript: (String) -> Unit) -> Unit)? = null
) {
    val syncClient = remember { InterviewSyncClient() }
    val platformName = remember { getPlatform().name }
    val isDesktop = platformName.startsWith("Java", ignoreCase = true)
    var isDarkMode by remember { mutableStateOf(false) }

    TechPrepTheme(darkTheme = isDarkMode) {
        if (isDesktop) {
            DesktopIdeScreen(
                syncClient = syncClient,
                isDarkMode = isDarkMode,
                onToggleTheme = { isDarkMode = !isDarkMode }
            )
        } else {
            MobileCompanionScreen(
                syncClient = syncClient,
                isDarkMode = isDarkMode,
                onToggleTheme = { isDarkMode = !isDarkMode },
                onRequestVoiceInput = onRequestVoiceInput
            )
        }
    }
}
