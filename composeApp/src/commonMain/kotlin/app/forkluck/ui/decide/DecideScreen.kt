package app.forkluck.ui.decide

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.forkluck.core.designsystem.component.ScreenScaffold
import app.forkluck.core.designsystem.component.SecondaryButton
import app.forkluck.core.designsystem.theme.ForkluckTheme
import app.forkluck.ui.components.RecipeCardSkeleton
import app.forkluck.ui.decide.components.DecideResults
import app.forkluck.ui.decide.components.PantryField
import app.forkluck.ui.decide.components.QueryBar
import app.forkluck.ui.decide.components.SuggestionRow
import app.forkluck.ui.subscription.SubscriptionViewModel
import app.forkluck.ui.subscription.components.PaywallSheet
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

/**
 * Decide and Results are one screen. The query bar and fridge field stay pinned; only the area
 * beneath them changes between suggestions, skeletons, the pair, and the explicit empty/error
 * states. The paywall is a modal over this screen and never replaces the pair.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun DecideScreen(
    onOpenSettings: () -> Unit,
    onOpenDetail: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DecideViewModel = koinViewModel(),
    subscriptionViewModel: SubscriptionViewModel = koinInject(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val subscription by subscriptionViewModel.state.collectAsStateWithLifecycle()
    val colors = ForkluckTheme.colors
    val spacing = ForkluckTheme.spacing

    LaunchedEffect(state.searchToken) {
        if (state.searchToken > 0) {
            subscriptionViewModel.onSuccessfulSearch(state.searchToken)
        }
    }

    BackHandler(enabled = subscription.paywall != null) {
        subscriptionViewModel.onPaywallDismissed()
    }

    Box(modifier = modifier.fillMaxSize()) {
        ScreenScaffold(scrollable = false) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "DECIDE",
                    style = ForkluckTheme.typography.section,
                    color = colors.textSecondary,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    onClick = onOpenSettings,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = colors.textSecondary,
                        disabledContentColor = colors.actionDisabledContent,
                    ),
                ) {
                    Text(
                        text = "Settings",
                        style = ForkluckTheme.typography.button,
                    )
                }
            }

            Spacer(Modifier.height(spacing.x2))

            QueryBar(
                value = state.query,
                onValueChange = viewModel::onQueryChange,
                onSubmit = viewModel::onSubmit,
                submitEnabled = state.phase != DecidePhase.Loading,
            )

            Spacer(Modifier.height(spacing.x3))

            PantryField(
                items = state.pantry,
                isEditorOpen = state.isPantryEditorOpen,
                draft = state.pantryDraft,
                onDraftChange = viewModel::onPantryDraftChange,
                onSubmit = viewModel::onPantrySubmit,
                onOpen = viewModel::onOpenPantryEditor,
                onRemove = viewModel::onRemovePantry,
            )

            Spacer(Modifier.height(spacing.x4))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            ) {
                when (state.phase) {
                    DecidePhase.Idle -> SuggestionsSection(
                        suggestions = state.suggestions,
                        onSelect = viewModel::onSelectSuggestion,
                    )

                    DecidePhase.Loading -> LoadingPair()

                    DecidePhase.Results -> state.pair?.let { pair ->
                        DecideResults(
                            pair = pair,
                            onOpenDetail = onOpenDetail,
                            onRegenerate = {
                                if (subscriptionViewModel.tryConsumeRegeneration()) {
                                    viewModel.onRegenerate()
                                }
                            },
                        )
                    }

                    DecidePhase.Empty,
                    DecidePhase.Error -> MessageBlock(
                        message = state.failureMessage ?: "Something came out wrong. Try again.",
                        onAction = viewModel::onTryAgain,
                    )
                }

                Spacer(Modifier.height(spacing.x8))
            }
        }

        subscription.paywall?.let { kind ->
            PaywallSheet(
                kind = kind,
                offering = subscription.offering,
                isPurchasing = subscription.isPurchasing,
                message = subscription.message,
                onPurchase = subscriptionViewModel::onPurchase,
                onRestore = subscriptionViewModel::onRestore,
                onDismiss = subscriptionViewModel::onPaywallDismissed,
            )
        }
    }
}

@Composable
private fun SuggestionsSection(
    suggestions: List<DecideSuggestion>,
    onSelect: (Int) -> Unit,
) {
    val colors = ForkluckTheme.colors
    val spacing = ForkluckTheme.spacing

    Text(
        text = "TRY ONE OF THESE",
        style = ForkluckTheme.typography.section,
        color = colors.textSecondary,
    )
    Spacer(Modifier.height(spacing.x3))

    suggestions.forEachIndexed { index, suggestion ->
        SuggestionRow(
            suggestion = suggestion,
            onClick = { onSelect(index) },
        )
        Spacer(Modifier.height(spacing.x2))
    }
}

@Composable
private fun LoadingPair() {
    Row(horizontalArrangement = Arrangement.spacedBy(ForkluckTheme.spacing.cardGap)) {
        RecipeCardSkeleton(modifier = Modifier.weight(1f))
        RecipeCardSkeleton(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun MessageBlock(
    message: String,
    onAction: () -> Unit,
) {
    val colors = ForkluckTheme.colors
    val spacing = ForkluckTheme.spacing

    Text(
        text = message,
        style = ForkluckTheme.typography.body,
        color = colors.textSecondary,
    )
    Spacer(Modifier.height(spacing.x4))
    SecondaryButton(
        text = "Try again",
        onClick = onAction,
    )
}
