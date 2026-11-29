package app.forkluck.voice

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@Composable
actual fun rememberVoiceInputController(): VoiceInputController {
    val context = LocalContext.current.applicationContext
    val controller = remember(context) { AndroidVoiceInputController(context) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            controller.startListening()
        } else {
            controller.onPermissionDenied()
        }
    }
    controller.requestRecordAudioPermission = {
        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    DisposableEffect(controller) {
        onDispose { controller.release() }
    }

    return controller
}

private class AndroidVoiceInputController(
    private val context: Context,
) : VoiceInputController {

    private val _state = MutableStateFlow(VoiceInputState())
    override val state: StateFlow<VoiceInputState> = _state.asStateFlow()

    var requestRecordAudioPermission: (() -> Unit)? = null

    private var recognizer: SpeechRecognizer? = null

    private val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
    }

    override fun start() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO,
        ) == PackageManager.PERMISSION_GRANTED

        if (granted) {
            startListening()
        } else {
            requestRecordAudioPermission?.invoke()
        }
    }

    fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            _state.value = VoiceInputState(
                status = VoiceInputStatus.Unavailable,
                message = "Voice input isn't available on this device.",
            )
            return
        }

        val recognizer = recognizer ?: SpeechRecognizer.createSpeechRecognizer(context).also {
            it.setRecognitionListener(listener)
            this.recognizer = it
        }

        _state.value = VoiceInputState(status = VoiceInputStatus.Listening)
        recognizer.startListening(intent)
    }

    fun onPermissionDenied() {
        _state.value = VoiceInputState(
            status = VoiceInputStatus.Denied,
            message = "Microphone access is off. Type your craving or allow the mic in Settings.",
        )
    }

    override fun stop() {
        recognizer?.stopListening()
        _state.update { it.copy(status = VoiceInputStatus.Idle) }
    }

    fun release() {
        recognizer?.destroy()
        recognizer = null
    }

    private val listener = object : RecognitionListener {

        override fun onReadyForSpeech(params: Bundle?) {
            _state.update { it.copy(status = VoiceInputStatus.Listening, message = null) }
        }

        override fun onBeginningOfSpeech() = Unit

        override fun onRmsChanged(rmsdB: Float) = Unit

        override fun onBufferReceived(buffer: ByteArray?) = Unit

        override fun onEndOfSpeech() = Unit

        override fun onError(error: Int) {
            when (error) {
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> onPermissionDenied()

                SpeechRecognizer.ERROR_NO_MATCH,
                SpeechRecognizer.ERROR_SPEECH_TIMEOUT,
                -> _state.update {
                    it.copy(status = VoiceInputStatus.Idle, message = "We didn't catch that. Try again.")
                }

                SpeechRecognizer.ERROR_NETWORK,
                SpeechRecognizer.ERROR_NETWORK_TIMEOUT,
                SpeechRecognizer.ERROR_SERVER,
                -> _state.update {
                    it.copy(status = VoiceInputStatus.Error, message = "Speech recognition needs a connection right now.")
                }

                else -> _state.update {
                    it.copy(status = VoiceInputStatus.Idle, message = "Voice input stopped. Try again.")
                }
            }
        }

        override fun onPartialResults(partialResults: Bundle?) {
            val text = bestResult(partialResults)
            if (text.isNotBlank()) {
                _state.update { it.copy(status = VoiceInputStatus.Listening, transcript = text) }
            }
        }

        override fun onResults(results: Bundle?) {
            val text = bestResult(results)
            _state.update {
                it.copy(
                    status = VoiceInputStatus.Idle,
                    transcript = if (text.isBlank()) it.transcript else text,
                    message = null,
                )
            }
        }

        override fun onEvent(eventType: Int, params: Bundle?) = Unit
    }

    private fun bestResult(bundle: Bundle?): String =
        bundle?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
}
