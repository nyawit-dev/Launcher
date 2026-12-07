package dev.nyawit.core.ui.mvi

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Draws a screen from its [MviViewModel]: the state is collected only while the screen is at
 * least started, and each effect is handled once by [onEffect].
 */
@Composable
fun <S : UiState, I : UiIntent, E : UiEffect> MviHost(
    viewModel: MviViewModel<S, I, E>,
    onEffect: (E) -> Unit,
    content: @Composable (state: S, dispatch: (I) -> Unit) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnEffect by rememberUpdatedState(onEffect)

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect -> currentOnEffect(effect) }
    }

    content(state, viewModel::dispatch)
}
