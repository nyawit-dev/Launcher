package dev.nyawit.core.ui.mvi

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

/** What a screen shows: one immutable value, the only source of truth of the screen. */
interface UiState

/** What the user (or the system) wants to do, in the screen's own terms, never a widget event. */
interface UiIntent

/** Something that happens once, outside the state: open an app, navigate, show a message. */
interface UiEffect

/** The result of applying one intent to a state. Pure: the same pair always gives the same result. */
data class Transition<S : UiState, E : UiEffect>(
    val state: S,
    val effect: E? = null,
)

/**
 * The MVI loop: intents come in through [dispatch], state goes out as [state], and one-shot
 * effects as [effects].
 *
 * Subclasses keep the transition itself in a pure reducer (a plain function, tested on the JVM)
 * and use this class only to hold the state, run the work that needs coroutines, and send the
 * effects.
 */
abstract class MviViewModel<S : UiState, I : UiIntent, E : UiEffect>(
    initialState: S,
) : ViewModel() {

    private val mutableState = MutableStateFlow(initialState)

    val state: StateFlow<S> = mutableState.asStateFlow()

    private val effectChannel = Channel<E>(Channel.BUFFERED)

    val effects: Flow<E> = effectChannel.receiveAsFlow()

    protected val currentState: S get() = mutableState.value

    protected fun setState(reduce: (S) -> S) {
        mutableState.update(reduce)
    }

    protected suspend fun emit(effect: E) {
        effectChannel.send(effect)
    }

    abstract fun dispatch(intent: I)
}
