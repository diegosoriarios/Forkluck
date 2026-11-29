package app.forkluck.voice

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.AVFAudio.AVAudioEngine
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryRecord
import platform.AVFAudio.AVAudioSessionModeMeasurement
import platform.Foundation.NSLocale
import platform.Speech.SFSpeechAudioBufferRecognitionRequest
import platform.Speech.SFSpeechRecognitionTask
import platform.Speech.SFSpeechRecognizer
import platform.Speech.SFSpeechRecognizerAuthorizationStatusAuthorized
import platform.Speech.SFSpeechRecognizerAuthorizationStatusDenied
import platform.Speech.SFSpeechRecognizerAuthorizationStatusRestricted

@Composable
actual fun rememberVoiceInputController(): VoiceInputController {
    val controller = remember { IosVoiceInputController() }
    DisposableEffect(controller) {
        onDispose { controller.release() }
    }
    return controller
}

/**
 * Speech-framework based controller. Recognition is a push-to-talk toggle: the user taps the mic to
 * start and taps again to finish, which keeps the panel predictable without depending on automatic
 * end-of-speech detection.
 */
private class IosVoiceInputController : VoiceInputController {

    private val _state = MutableStateFlow(VoiceInputState())
    override val state: StateFlow<VoiceInputState> = _state.asStateFlow()

    private val engine = AVAudioEngine()
    private var recognizer: SFSpeechRecognizer? = null
    private var request: SFSpeechAudioBufferRecognitionRequest? = null
    private var task: SFSpeechRecognitionTask? = null
    private var tapInstalled = false

    override fun start() {
        stopInternal()

        val recognizer = SFSpeechRecognizer(locale = NSLocale.currentLocale) ?: run {
            _state.value = VoiceInputState(
                status = VoiceInputStatus.Unavailable,
                message = "Speech recognition isn't available for this language.",
            )
            return
        }
        this.recognizer = recognizer

        SFSpeechRecognizer.requestAuthorization { status ->
            when (status) {
                SFSpeechRecognizerAuthorizationStatusAuthorized -> requestMicrophone()

                SFSpeechRecognizerAuthorizationStatusDenied,
                SFSpeechRecognizerAuthorizationStatusRestricted,
                -> _state.value = VoiceInputState(
                    status = VoiceInputStatus.Denied,
                    message = "Speech recognition permission is off. Enable it in Settings.",
                )

                else -> _state.value = VoiceInputState(
                    status = VoiceInputStatus.Unavailable,
                    message = "Speech recognition isn't available right now.",
                )
            }
        }
    }

    private fun requestMicrophone() {
        AVAudioSession.sharedInstance().requestRecordPermission { granted ->
            if (granted) {
                startRecognition()
            } else {
                _state.value = VoiceInputState(
                    status = VoiceInputStatus.Denied,
                    message = "Microphone access is off. Enable it in Settings.",
                )
            }
        }
    }

    private fun startRecognition() {
        val recognizer = recognizer ?: return

        val session = AVAudioSession.sharedInstance()
        session.setCategory(AVAudioSessionCategoryRecord, error = null)
        session.setMode(AVAudioSessionModeMeasurement, error = null)
        session.setActive(true, error = null)

        val request = SFSpeechAudioBufferRecognitionRequest().apply {
            shouldReportPartialResults = true
        }
        this.request = request

        val inputNode = engine.inputNode
        val format = inputNode.outputFormatForBus(0u)
        inputNode.installTapOnBus(0u, 1024u, format) { buffer, _ ->
            if (buffer != null) request.appendAudioPCMBuffer(buffer)
        }
        tapInstalled = true

        _state.value = VoiceInputState(status = VoiceInputStatus.Listening)

        task = recognizer.recognitionTaskWithRequest(request) { result, error ->
            val text = result?.bestTranscription?.formattedString.orEmpty()
            if (text.isNotBlank()) {
                _state.value = _state.value.copy(transcript = text, message = null)
            }
            if (error != null) {
                stopInternal()
                _state.value = _state.value.copy(
                    status = VoiceInputStatus.Error,
                    message = "We couldn't hear that. Try again.",
                )
            }
        }

        engine.prepare()
        engine.startAndReturnError(null)
    }

    override fun stop() {
        stopInternal()
        _state.value = _state.value.copy(status = VoiceInputStatus.Idle)
    }

    fun release() {
        stopInternal()
    }

    private fun stopInternal() {
        request?.endAudio()
        task?.cancel()
        task = null
        request = null
        engine.stop()
        if (tapInstalled) {
            engine.inputNode.removeTapOnBus(0u)
            tapInstalled = false
        }
        AVAudioSession.sharedInstance().setActive(false, error = null)
    }
}
