package app.forkluck

import app.cash.turbine.ReceiveTurbine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest

/**
 * Keeps every ViewModel test on one deterministic Main dispatcher with virtual time, so flows from
 * `stateIn` and countdown loops are observable without wall-clock waits.
 */
@OptIn(ExperimentalCoroutinesApi::class)
abstract class MainDispatcherTestCase {

    protected val scheduler = TestCoroutineScheduler()
    protected val dispatcher = UnconfinedTestDispatcher(scheduler)

    @BeforeTest
    fun installMainDispatcher() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun restoreMainDispatcher() {
        Dispatchers.resetMain()
    }
}

/** Skips intermediate conflated emissions until the expected state arrives. */
suspend fun <T> ReceiveTurbine<T>.awaitMatching(predicate: (T) -> Boolean): T {
    while (true) {
        val item = awaitItem()
        if (predicate(item)) return item
    }
}
