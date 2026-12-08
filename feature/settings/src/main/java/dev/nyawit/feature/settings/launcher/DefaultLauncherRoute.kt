package dev.nyawit.feature.settings.launcher

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LifecycleStartEffect
import dev.nyawit.core.ui.mvi.MviHost

/**
 * Connects the Default Launcher settings screen to its [DefaultLauncherViewModel], tries
 * [defaultHomeIntents] in sequence when launching the system Home picker, and refreshes status
 * when returning from system settings.
 */
@Composable
fun DefaultLauncherRoute(
    viewModel: DefaultLauncherViewModel,
    defaultHomeIntents: () -> List<Intent> = { emptyList() },
    modifier: Modifier = Modifier,
) {
    val currentDefaultHomeIntents by rememberUpdatedState(defaultHomeIntents)

    LifecycleStartEffect(viewModel) {
        viewModel.dispatch(DefaultLauncherIntent.Started)
        onStopOrDispose { viewModel.dispatch(DefaultLauncherIntent.Stopped) }
    }

    val systemPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        viewModel.dispatch(DefaultLauncherIntent.SystemDefaultResult)
    }

    MviHost(
        viewModel = viewModel,
        onEffect = { effect ->
            when (effect) {
                DefaultLauncherEffect.LaunchSystemDefaultPicker -> {
                    val launched = currentDefaultHomeIntents().any { intent ->
                        runCatching { systemPickerLauncher.launch(intent) }.isSuccess
                    }
                    if (!launched) {
                        viewModel.dispatch(DefaultLauncherIntent.NoSystemDialogAvailable)
                    }
                }
                DefaultLauncherEffect.OpenAccessibilitySettings -> Unit
            }
        },
    ) { state, dispatch ->
        DefaultLauncherScreen(
            state = state,
            onIntent = dispatch,
            modifier = modifier,
        )
    }
}
