package app.forkluck.ui.cook

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.forkluck.core.data.repository.RecipeRepository
import app.forkluck.core.model.RecipeVariant
import app.forkluck.core.model.Step
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class StepTimerUi(
    val remainingSeconds: Int,
    val totalSeconds: Int,
    val isRunning: Boolean,
) {
    val progress: Float
        get() = if (totalSeconds <= 0) 0f else remainingSeconds.toFloat() / totalSeconds

    val isFinished: Boolean get() = remainingSeconds <= 0
}

data class CookUiState(
    val variant: RecipeVariant? = null,
    val isLoading: Boolean = true,
    val failed: Boolean = false,
    val stepIndex: Int = 0,
    val timer: StepTimerUi? = null,
    val checkedIngredients: Set<String> = emptySet(),
    val isChecklistOpen: Boolean = false,
    val showExitConfirmation: Boolean = false,
) {
    val step: Step? get() = variant?.steps?.getOrNull(stepIndex)
    val stepCount: Int get() = variant?.steps?.size ?: 0
    val isFirstStep: Boolean get() = stepIndex == 0
    val isLastStep: Boolean get() = variant != null && stepIndex >= variant.steps.lastIndex
}

/**
 * One step at a time. The timer exists only for steps that declare a duration, and a step change
 * always discards the previous countdown. Exiting is confirmed because a stray back gesture would
 * otherwise drop the cook out of the flow.
 */
class CookViewModel(
    private val recipes: RecipeRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(CookUiState())
    val state: StateFlow<CookUiState> = _state.asStateFlow()

    private var requestedId: String? = null
    private var timerJob: Job? = null

    fun load(variantId: String) {
        if (requestedId == variantId) return
        requestedId = variantId
        timerJob?.cancel()
        timerJob = null
        _state.value = CookUiState(isLoading = true)

        viewModelScope.launch {
            val variant = recipes.variant(variantId)
            _state.value = if (variant == null) {
                CookUiState(isLoading = false, failed = true)
            } else {
                CookUiState(
                    variant = variant,
                    isLoading = false,
                    timer = variant.steps.firstOrNull()?.durationMinutes?.let { minutes ->
                        StepTimerUi(
                            remainingSeconds = minutes * 60,
                            totalSeconds = minutes * 60,
                            isRunning = false,
                        )
                    },
                )
            }
        }
    }

    fun onRetry() {
        val id = requestedId ?: return
        requestedId = null
        load(id)
    }

    fun onNext() {
        val current = _state.value
        if (current.isLastStep) return
        changeStep(current.stepIndex + 1)
    }

    fun onPrevious() {
        val current = _state.value
        if (current.isFirstStep) return
        changeStep(current.stepIndex - 1)
    }

    fun onToggleTimer() {
        val timer = _state.value.timer ?: return
        if (timer.isRunning) pauseTimer() else startTimer()
    }

    fun onToggleChecklist() {
        _state.update { it.copy(isChecklistOpen = !it.isChecklistOpen) }
    }

    fun onCloseChecklist() {
        _state.update { it.copy(isChecklistOpen = false) }
    }

    fun onToggleIngredient(name: String) {
        _state.update {
            val checked = it.checkedIngredients
            it.copy(
                checkedIngredients = if (name in checked) checked - name else checked + name,
            )
        }
    }

    fun onExitRequested() {
        _state.update { it.copy(showExitConfirmation = true) }
    }

    fun onCancelExit() {
        _state.update { it.copy(showExitConfirmation = false) }
    }

    private fun changeStep(index: Int) {
        timerJob?.cancel()
        timerJob = null

        _state.update { current ->
            val duration = current.variant?.steps?.getOrNull(index)?.durationMinutes
            current.copy(
                stepIndex = index,
                timer = duration?.let { minutes ->
                    StepTimerUi(
                        remainingSeconds = minutes * 60,
                        totalSeconds = minutes * 60,
                        isRunning = false,
                    )
                },
            )
        }
    }

    private fun startTimer() {
        val timer = _state.value.timer ?: return
        val remaining = if (timer.isFinished) timer.totalSeconds else timer.remainingSeconds

        timerJob?.cancel()
        _state.update {
            it.copy(timer = timer.copy(remainingSeconds = remaining, isRunning = true))
        }

        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1_000)
                if (!isActive) break
                val current = _state.value.timer ?: break
                if (!current.isRunning) break

                val next = (current.remainingSeconds - 1).coerceAtLeast(0)
                _state.update {
                    it.copy(timer = current.copy(remainingSeconds = next, isRunning = next > 0))
                }
                if (next == 0) break
            }
        }
    }

    private fun pauseTimer() {
        timerJob?.cancel()
        timerJob = null
        _state.update { it.copy(timer = it.timer?.copy(isRunning = false)) }
    }
}
