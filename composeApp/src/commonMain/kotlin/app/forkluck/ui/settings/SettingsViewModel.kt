package app.forkluck.ui.settings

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

data class SettingsUiState(
    val dietaryPreferences: Set<DietaryPreference> = emptySet(),
    val dietarySummary: String = "None",
    val householdSize: Int = UserPreferences.DefaultHouseholdSize,
    val householdOptions: List<Int> = UserPreferences.HouseholdRange.toList(),
    val appVersion: String = "",
    val isDietEditorOpen: Boolean = false,
    val isHouseholdEditorOpen: Boolean = false,
    val isSignOutConfirmationOpen: Boolean = false,
    val message: String? = null,
)

/**
 * Settings re-edits the same persisted answers onboarding collects and performs the account action.
 * Subscription status and store actions are owned by the single [app.forkluck.ui.subscription
 * .SubscriptionViewModel] and rendered here.
 */
class SettingsViewModel(
    private val preferences: PreferencesRepository,
    private val auth: AuthRepository,
    appInfo: AppInfo,
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState(appVersion = appInfo.versionName))
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            preferences.preferences.collect { current ->
                _state.update {
                    it.copy(
                        dietaryPreferences = current.dietaryPreferences,
                        dietarySummary = summary(current.dietaryPreferences),
                        householdSize = current.householdSize,
                    )
                }
            }
        }
    }

    fun onOpenDietEditor() {
        _state.update { it.copy(isDietEditorOpen = true) }
    }

    fun onCloseDietEditor() {
        _state.update { it.copy(isDietEditorOpen = false) }
    }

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

    fun onOpenHouseholdEditor() {
        _state.update { it.copy(isHouseholdEditorOpen = true) }
    }

    fun onCloseHouseholdEditor() {
        _state.update { it.copy(isHouseholdEditorOpen = false) }
    }

    fun onSelectHousehold(size: Int) {
        viewModelScope.launch {
            preferences.update {
                it.copy(householdSize = size.coerceIn(UserPreferences.HouseholdRange))
            }
        }
    }

    fun onSignOutRequested() {
        _state.update { it.copy(isSignOutConfirmationOpen = true) }
    }

    fun onSignOutCancelled() {
        _state.update { it.copy(isSignOutConfirmationOpen = false) }
    }

    fun onSignOutConfirmed() {
        viewModelScope.launch {
            auth.signOut()
            _state.update {
                it.copy(isSignOutConfirmationOpen = false, message = "Signed out.")
            }
        }
    }

    fun onMessageDismissed() {
        _state.update { it.copy(message = null) }
    }

    private fun summary(preferences: Set<DietaryPreference>): String =
        if (preferences.isEmpty()) {
            "None"
        } else {
            preferences.map { it.label() }.sorted().joinToString(", ")
        }
}
