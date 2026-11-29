package app.forkluck.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.forkluck.AppInfo
import app.forkluck.core.data.repository.AuthRepository
import app.forkluck.core.data.repository.PreferencesRepository
import app.forkluck.core.model.DietaryPreference
import app.forkluck.core.model.UserPreferences
import app.forkluck.ui.common.label
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private const val CalorieStep = 10
private const val MinuteStep = 5

data class ProfileUiState(
    val dietaryPreferences: Set<DietaryPreference> = emptySet(),
    val dietarySummary: String = "None",
    val householdSize: Int = UserPreferences.DefaultHouseholdSize,
    val householdOptions: List<Int> = UserPreferences.HouseholdRange.toList(),
    val maxCalories: Int = UserPreferences.DefaultCalorieCeiling,
    val calorieRange: IntRange = UserPreferences.CalorieRange,
    val maxMinutes: Int = UserPreferences.DefaultTimeCeiling,
    val minuteRange: IntRange = UserPreferences.MinuteRange,
    val notificationsEnabled: Boolean = false,
    val appVersion: String = "",
    val isDietEditorOpen: Boolean = false,
    val isHouseholdEditorOpen: Boolean = false,
    val isCalorieEditorOpen: Boolean = false,
    val isTimeEditorOpen: Boolean = false,
    val isSignOutConfirmationOpen: Boolean = false,
    val message: String? = null,
)

/**
 * Profile re-edits every answer onboarding collects, so the questionnaire is a first-run ritual and
 * not the only way to change the diet, ceilings, household size or dinner nudge. All writes go
 * straight to [PreferencesRepository], which is the same source of truth onboarding uses.
 */
class ProfileViewModel(
    private val preferences: PreferencesRepository,
    private val auth: AuthRepository,
    appInfo: AppInfo,
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileUiState(appVersion = appInfo.versionName))
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            preferences.preferences.collect { current ->
                _state.update {
                    it.copy(
                        dietaryPreferences = current.dietaryPreferences,
                        dietarySummary = summary(current.dietaryPreferences),
                        householdSize = current.householdSize,
                        maxCalories = current.maxCalories,
                        maxMinutes = current.maxMinutes,
                        notificationsEnabled = current.notificationsEnabled,
                    )
                }
            }
        }
    }

    fun onOpenDietEditor() = _state.update { it.copy(isDietEditorOpen = true) }

    fun onCloseDietEditor() = _state.update { it.copy(isDietEditorOpen = false) }

    fun onToggleDiet(preference: DietaryPreference) {
        viewModelScope.launch {
            preferences.update { current ->
                val next = if (preference in current.dietaryPreferences) {
                    current.dietaryPreferences - preference
                } else {
                    current.dietaryPreferences + preference
                }
                current.copy(dietaryPreferences = next)
            }
        }
    }

    fun onOpenHouseholdEditor() = _state.update { it.copy(isHouseholdEditorOpen = true) }

    fun onCloseHouseholdEditor() = _state.update { it.copy(isHouseholdEditorOpen = false) }

    fun onSelectHousehold(size: Int) {
        viewModelScope.launch {
            preferences.update {
                it.copy(householdSize = size.coerceIn(UserPreferences.HouseholdRange))
            }
        }
    }

    fun onOpenCalorieEditor() = _state.update { it.copy(isCalorieEditorOpen = true) }

    fun onCloseCalorieEditor() = _state.update { it.copy(isCalorieEditorOpen = false) }

    fun onCalorieChange(raw: Int) {
        val stepped = (raw / CalorieStep.toFloat()).roundToInt() * CalorieStep
        viewModelScope.launch {
            preferences.update {
                it.copy(maxCalories = stepped.coerceIn(UserPreferences.CalorieRange))
            }
        }
    }

    fun onOpenTimeEditor() = _state.update { it.copy(isTimeEditorOpen = true) }

    fun onCloseTimeEditor() = _state.update { it.copy(isTimeEditorOpen = false) }

    fun onTimeChange(raw: Int) {
        val stepped = (raw / MinuteStep.toFloat()).roundToInt() * MinuteStep
        viewModelScope.launch {
            preferences.update {
                it.copy(maxMinutes = stepped.coerceIn(UserPreferences.MinuteRange))
            }
        }
    }

    fun onNotificationsAnswered(granted: Boolean) {
        viewModelScope.launch {
            preferences.update { it.copy(notificationsEnabled = granted) }
        }
    }

    fun onSignOutRequested() = _state.update { it.copy(isSignOutConfirmationOpen = true) }

    fun onSignOutCancelled() = _state.update { it.copy(isSignOutConfirmationOpen = false) }

    fun onSignOutConfirmed() {
        viewModelScope.launch {
            auth.signOut()
            _state.update {
                it.copy(isSignOutConfirmationOpen = false, message = "Signed out.")
            }
        }
    }

    private fun summary(preferences: Set<DietaryPreference>): String =
        if (preferences.isEmpty()) {
            "None"
        } else {
            preferences.map { it.label() }.sorted().joinToString(", ")
        }
}
