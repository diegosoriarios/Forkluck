package app.forkluck.ui.profile

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.forkluck.core.designsystem.component.HairlineDivider
import app.forkluck.core.designsystem.component.HairlineIconButton
import app.forkluck.core.designsystem.component.ScreenScaffold
import app.forkluck.core.designsystem.component.SettingsRow
import app.forkluck.core.designsystem.theme.ForkluckTheme
import app.forkluck.core.subscriptions.EntitlementState
import app.forkluck.notifications.rememberNotificationPermissionController
import app.forkluck.platform.rememberUrlOpener
import app.forkluck.ui.profile.components.CalorieCeilingSheet
import app.forkluck.ui.profile.components.DietPreferencesSheet
import app.forkluck.ui.profile.components.HouseholdSheet
import app.forkluck.ui.profile.components.SignOutConfirmation
import app.forkluck.ui.profile.components.TimeCeilingSheet
import app.forkluck.ui.subscription.SubscriptionViewModel
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

// TODO: replace with the published policy URL before release.
private const val PrivacyPolicyUrl = "https://forkluck.app/privacy"

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = koinViewModel(),
    subscriptionViewModel: SubscriptionViewModel = koinInject(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val subscription by subscriptionViewModel.state.collectAsStateWithLifecycle()
    val urlOpener = rememberUrlOpener()
    val permissionController = rememberNotificationPermissionController()
    val scope = rememberCoroutineScope()

    BackHandler(
        enabled = state.isSignOutConfirmationOpen ||
            state.isDietEditorOpen ||
            state.isHouseholdEditorOpen ||
            state.isCalorieEditorOpen ||
            state.isTimeEditorOpen,
    ) {
        when {
            state.isSignOutConfirmationOpen -> viewModel.onSignOutCancelled()
            state.isDietEditorOpen -> viewModel.onCloseDietEditor()
            state.isHouseholdEditorOpen -> viewModel.onCloseHouseholdEditor()
            state.isCalorieEditorOpen -> viewModel.onCloseCalorieEditor()
            state.isTimeEditorOpen -> viewModel.onCloseTimeEditor()
        }
    }

    LaunchedEffect(subscription.manageUrl) {
        val url = subscription.manageUrl
        if (!url.isNullOrBlank()) {
            urlOpener.open(url)
            subscriptionViewModel.onManageUrlOpened()
        }
    }
    val colors = ForkluckTheme.colors
    val spacing = ForkluckTheme.spacing

    Box(modifier = modifier.fillMaxSize()) {
        ScreenScaffold {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HairlineIconButton(
                    onClick = onBack,
                    contentDescription = "Back",
                ) {
                    Text(
                        text = "‹",
                        style = ForkluckTheme.typography.title,
                        color = colors.textPrimary,
                    )
                }
                Spacer(Modifier.width(spacing.x3))
                Text(
                    text = "Profile",
                    style = ForkluckTheme.typography.display,
                    color = colors.textPrimary,
                )
            }

            Spacer(Modifier.height(spacing.x6))

            SectionLabel("PREFERENCES")
            SettingsRow(
                label = "Dietary preferences",
                value = state.dietarySummary,
                onClick = viewModel::onOpenDietEditor,
            )
            HairlineDivider()
            SettingsRow(
                label = "Household size",
                value = state.householdSize.toString(),
                onClick = viewModel::onOpenHouseholdEditor,
            )
            HairlineDivider()
            SettingsRow(
                label = "Calorie ceiling",
                value = "${state.maxCalories} kcal",
                onClick = viewModel::onOpenCalorieEditor,
            )
            HairlineDivider()
            SettingsRow(
                label = "Time ceiling",
                value = "${state.maxMinutes} min",
                onClick = viewModel::onOpenTimeEditor,
            )
            HairlineDivider()
            SettingsRow(
                label = "Dinner nudge",
                value = if (state.notificationsEnabled) "On" else "Off",
                onClick = {
                    if (state.notificationsEnabled) {
                        viewModel.onNotificationsAnswered(false)
                    } else {
                        scope.launch {
                            viewModel.onNotificationsAnswered(permissionController.requestPermission())
                        }
                    }
                },
            )

            Spacer(Modifier.height(spacing.x6))

            SectionLabel("SUBSCRIPTION")
            SettingsRow(
                label = "Status",
                value = subscription.entitlement.displayLabel(),
            )
            HairlineDivider()
            SettingsRow(
                label = "Manage subscription",
                onClick = subscriptionViewModel::onManage,
            )
            HairlineDivider()
            SettingsRow(
                label = "Restore purchases",
                onClick = subscriptionViewModel::onRestore,
            )

            subscription.message?.let { message ->
                Spacer(Modifier.height(spacing.x2))
                Text(
                    text = message,
                    style = ForkluckTheme.typography.meta,
                    color = colors.textSecondary,
                )
            }

            Spacer(Modifier.height(spacing.x6))

            // TODO(account-deletion): no deletion flow in this build; add it with the account work.
            SectionLabel("ACCOUNT")
            SettingsRow(
                label = "Sign out",
                onClick = viewModel::onSignOutRequested,
            )

            Spacer(Modifier.height(spacing.x6))

            SectionLabel("ABOUT")
            SettingsRow(
                label = "Privacy policy",
                onClick = { urlOpener.open(PrivacyPolicyUrl) },
            )
            HairlineDivider()
            SettingsRow(
                label = "Version",
                value = state.appVersion.ifBlank { "unknown" },
            )

            state.message?.let { message ->
                Spacer(Modifier.height(spacing.x4))
                Text(
                    text = message,
                    style = ForkluckTheme.typography.meta,
                    color = colors.textSecondary,
                )
            }

            Spacer(Modifier.height(spacing.x8))
        }

        if (state.isDietEditorOpen) {
            DietPreferencesSheet(
                selected = state.dietaryPreferences,
                onToggle = viewModel::onToggleDiet,
                onDone = viewModel::onCloseDietEditor,
            )
        }

        if (state.isHouseholdEditorOpen) {
            HouseholdSheet(
                selected = state.householdSize,
                options = state.householdOptions,
                onSelect = viewModel::onSelectHousehold,
                onDone = viewModel::onCloseHouseholdEditor,
            )
        }

        if (state.isCalorieEditorOpen) {
            CalorieCeilingSheet(
                value = state.maxCalories,
                range = state.calorieRange,
                onChange = viewModel::onCalorieChange,
                onDone = viewModel::onCloseCalorieEditor,
            )
        }

        if (state.isTimeEditorOpen) {
            TimeCeilingSheet(
                value = state.maxMinutes,
                range = state.minuteRange,
                onChange = viewModel::onTimeChange,
                onDone = viewModel::onCloseTimeEditor,
            )
        }

        if (state.isSignOutConfirmationOpen) {
            SignOutConfirmation(
                onConfirm = viewModel::onSignOutConfirmed,
                onCancel = viewModel::onSignOutCancelled,
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = ForkluckTheme.typography.section,
        color = ForkluckTheme.colors.textSecondary,
    )
    Spacer(Modifier.height(ForkluckTheme.spacing.x2))
}

private fun EntitlementState.displayLabel(): String = when (this) {
    EntitlementState.Unknown -> "Checking…"
    EntitlementState.Free -> "Free"
    EntitlementState.Pro -> "Pro"
}
