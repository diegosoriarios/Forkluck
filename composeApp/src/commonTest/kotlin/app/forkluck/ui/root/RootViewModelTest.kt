package app.forkluck.ui.root

import app.cash.turbine.test
import app.forkluck.MainDispatcherTestCase
import app.forkluck.awaitMatching
import app.forkluck.core.data.fake.InMemoryPreferencesRepository
import app.forkluck.core.model.UserPreferences
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class RootViewModelTest : MainDispatcherTestCase() {

    @Test
    fun startsAtOnboardingWhenOnboardingIsNotFinished() = runTest(dispatcher) {
        val viewModel = RootViewModel(InMemoryPreferencesRepository())

        viewModel.state.test {
            val ready = awaitMatching { it is RootUiState.Ready } as RootUiState.Ready
            assertEquals(StartDestination.Onboarding, ready.start)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun startsAtDecideWhenOnboardingIsFinished() = runTest(dispatcher) {
        val viewModel = RootViewModel(
            InMemoryPreferencesRepository(UserPreferences(onboardingCompleted = true)),
        )

        viewModel.state.test {
            val ready = awaitMatching { it is RootUiState.Ready } as RootUiState.Ready
            assertEquals(StartDestination.Decide, ready.start)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
