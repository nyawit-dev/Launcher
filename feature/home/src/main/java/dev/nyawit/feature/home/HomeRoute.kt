package dev.nyawit.feature.home

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LifecycleStartEffect
import dev.nyawit.core.ui.mvi.MviHost
import dev.nyawit.domain.apps.InstalledApp

/**
 * Connects the home screen to its [HomeViewModel]: watching starts and stops with the screen's
 * lifecycle, and one-shot platform actions are delegated via callbacks.
 */
@Composable
fun HomeRoute(
    viewModel: HomeViewModel,
    onOpenApp: (InstalledApp) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAccountPicker: () -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onUninstallApp: (String) -> Unit,
    onOpenNetworkSettings: () -> Unit,
    onOpenBluetoothSettings: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    onOpenTvInputs: () -> Unit,
    loadWallpaper: suspend (uri: String, blurDp: Int) -> Bitmap?,
    loadAppIcon: suspend (packageName: String, activityName: String) -> Bitmap?,
    loadAppBanner: suspend (packageName: String, activityName: String) -> Bitmap?,
    modifier: Modifier = Modifier,
) {
    LifecycleStartEffect(viewModel) {
        viewModel.dispatch(HomeIntent.Started)
        onStopOrDispose { viewModel.dispatch(HomeIntent.Stopped) }
    }

    MviHost(
        viewModel = viewModel,
        onEffect = { effect ->
            when (effect) {
                is HomeEffect.OpenApp -> onOpenApp(effect.app)
                HomeEffect.OpenSearch -> onOpenSearch()
                HomeEffect.OpenSettings -> onOpenSettings()
                HomeEffect.OpenAccountPicker -> onOpenAccountPicker()
                is HomeEffect.OpenAppInfo -> onOpenAppInfo(effect.packageName)
                is HomeEffect.UninstallApp -> onUninstallApp(effect.packageName)
                HomeEffect.OpenNetworkSettings -> onOpenNetworkSettings()
                HomeEffect.OpenBluetoothSettings -> onOpenBluetoothSettings()
                HomeEffect.OpenSystemSettings -> onOpenSystemSettings()
                HomeEffect.OpenTvInputs -> onOpenTvInputs()
            }
        },
    ) { state, dispatch ->
        HomeScreen(
            state = state,
            onIntent = dispatch,
            loadWallpaper = loadWallpaper,
            loadAppIcon = loadAppIcon,
            loadAppBanner = loadAppBanner,
            modifier = modifier,
        )
    }
}
