package app.forkluck.ui.results

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.forkluck.core.designsystem.component.HairlineIconButton
import app.forkluck.core.designsystem.component.ScreenScaffold
import app.forkluck.core.designsystem.component.SecondaryButton
import app.forkluck.core.designsystem.theme.ForkluckTheme
import app.forkluck.ui.components.RecipeCardSkeleton
import app.forkluck.ui.decide.components.DecideResults
import app.forkluck.ui.subscription.SubscriptionViewModel
import app.forkluck.ui.subscription.components.PaywallSheet
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * "Here's tonight": the two-variant answer to the question asked on Home. The paywall is a modal
 * over the pair and never replaces it; back returns to Home so another craving can be asked.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ResultsScreen(
    craving: String,
    onBack: () -> Unit,
    onOpenDetail: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ResultsViewModel = koinViewModel { parametersOf(craving) },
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
                    text = "Here's tonight",
                    style = ForkluckTheme.typography.display,
                    color = colors.textPrimary,
                )
            }

            Spacer(Modifier.height(spacing.x2))
            Text(
                text = state.craving,
                style = ForkluckTheme.typography.meta,
                color = colors.textSecondary,
            )

            Spacer(Modifier.height(spacing.x6))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            ) {
                when (state.phase) {
                    ResultsPhase.Loading -> LoadingPair()

                    ResultsPhase.Results -> state.pair?.let { pair ->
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

                    ResultsPhase.Empty,
                    ResultsPhase.Error -> MessageBlock(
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
