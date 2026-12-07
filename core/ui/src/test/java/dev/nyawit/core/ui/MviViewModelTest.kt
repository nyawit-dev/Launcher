package dev.nyawit.core.ui.mvi

import androidx.lifecycle.viewModelScope
import dev.nyawit.core.ui.testing.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

private data class CounterState(val count: Int = 0) : UiState

private sealed interface CounterIntent : UiIntent {
    data object Increment : CounterIntent
}

private sealed interface CounterEffect : UiEffect {
    data class Reached(val count: Int) : CounterEffect
}

private fun reduceCounter(
    state: CounterState,
    intent: CounterIntent,
): Transition<CounterState, CounterEffect> = when (intent) {
    CounterIntent.Increment -> {
        val count = state.count + 1
        Transition(state.copy(count = count), if (count == 2) CounterEffect.Reached(count) else null)
    }
}

private class CounterViewModel :
    MviViewModel<CounterState, CounterIntent, CounterEffect>(CounterState()) {

    override fun dispatch(intent: CounterIntent) {
        val transition = reduceCounter(currentState, intent)
        setState { transition.state }
        transition.effect?.let { effect ->
            viewModelScope.launch { emit(effect) }
        }
    }
}

class MviViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    @Test
    fun `an intent changes the state, and an effect is sent once`() = runTest {
        val viewModel = CounterViewModel()

        viewModel.dispatch(CounterIntent.Increment)
        assertEquals(1, viewModel.state.value.count)

        viewModel.dispatch(CounterIntent.Increment)
        assertEquals(2, viewModel.state.value.count)
        assertEquals(CounterEffect.Reached(2), viewModel.effects.first())
    }
}
