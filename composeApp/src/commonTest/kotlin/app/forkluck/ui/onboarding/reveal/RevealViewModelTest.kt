package app.forkluck.ui.onboarding.reveal

import app.cash.turbine.test
import app.forkluck.MainDispatcherTestCase
import app.forkluck.awaitMatching
import app.forkluck.core.data.fake.InMemoryPreferencesRepository
import app.forkluck.core.data.fake.InMemoryRecipeRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class RevealViewModelTest : MainDispatcherTestCase() {

    @Test
    fun loadsARealPairThenCompletesOnboarding() = runTest(dispatcher) {
        val preferences = InMemoryPreferencesRepository()
        val viewModel = RevealViewModel(
            recipes = InMemoryRecipeRepository(delayMillis = 0L),
            preferences = preferences,
        )

        viewModel.state.test {
            val loaded = awaitMatching { it.pair != null }
            assertEquals(2, assertNotNull(loaded.pair).all.size)
            assertEquals(RevealStage.Pair, loaded.stage)

            viewModel.onStartDeciding()
            assertEquals(
                RevealStage.NotificationAsk,
                awaitMatching { it.stage == RevealStage.NotificationAsk }.stage,
            )

            viewModel.onNotificationsAnswered(true)
            assertEquals(
                RevealStage.Complete,
                awaitMatching { it.stage == RevealStage.Complete }.stage,
            )
            cancelAndIgnoreRemainingEvents()
        }

        val stored = preferences.preferences.first()
        assertTrue(stored.onboardingCompleted)
        assertTrue(stored.notificationsEnabled)
    }

    @Test
    fun decliningNotificationsStillCompletesOnboarding() = runTest(dispatcher) {
        val preferences = InMemoryPreferencesRepository()
        val viewModel = RevealViewModel(
            recipes = InMemoryRecipeRepository(delayMillis = 0L),
            preferences = preferences,
        )

        viewModel.onStartDeciding()
        viewModel.onNotificationsAnswered(false)

        val stored = preferences.preferences.first()
        assertTrue(stored.onboardingCompleted)
        assertTrue(!stored.notificationsEnabled)
    }
}
