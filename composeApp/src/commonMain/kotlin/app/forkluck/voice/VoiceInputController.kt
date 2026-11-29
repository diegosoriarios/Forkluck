package app.forkluck.voice

import androidx.compose.runtime.Composable
import kotlinx.coroutines.flow.StateFlow

enum class VoiceInputStatus {
    Idle,
    Listening,
    Unavailable,
    Denied,
    Error,
}

data class VoiceInputState(
    val status: VoiceInputStatus = VoiceInputStatus.Idle,
    val transcript: String = "",
    val message: String? = null,
)

/**
 * Thin boundary over on-device speech recognition. There is no backend transcription: Android uses
 * `SpeechRecognizer`, iOS the Speech framework. The controller reports permission and availability
 * failures so Home can explain them instead of silently doing nothing.
 */
interface VoiceInputController {
    val state: StateFlow<VoiceInputState>

    fun start()

    fun stop()
}

@Composable
expect fun rememberVoiceInputController(): VoiceInputController
