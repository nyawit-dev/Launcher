package dev.nyawit.feature.home

import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleStartEffect
import dev.nyawit.core.ui.mvi.MviHost
import dev.nyawit.domain.apps.InstalledApp
import kotlinx.coroutines.launch

private data class PendingArtworkPick(
    val app: InstalledApp,
    val isBanner: Boolean,
    val oldPath: String?,
)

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
    loadAppArtwork: (suspend (packageName: String, activityName: String, customIconPath: String?, customBannerPath: String?, iconPackPackage: String?) -> Pair<Bitmap?, Bitmap?>)? = null,
    saveCustomArtwork: suspend (key: String, sourceUri: String, isBanner: Boolean) -> String? = { _, _, _ -> null },
    deleteCustomArtwork: (path: String?) -> Unit = {},
    invalidateArtwork: (packageName: String, activityName: String) -> Unit = { _, _ -> },
    verifyPin: (String) -> Boolean = { false },
    onToggleKidMode: (Boolean) -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var pendingArtwork by remember { mutableStateOf<PendingArtworkPick?>(null) }

    fun handlePickedArtwork(uri: Uri?) {
        val target = pendingArtwork
        pendingArtwork = null
        if (uri != null && target != null) {
            scope.launch {
                val savedPath = saveCustomArtwork(target.app.key, uri.toString(), target.isBanner)
                if (savedPath != null) {
                    if (target.oldPath != null && target.oldPath != savedPath) {
                        deleteCustomArtwork(target.oldPath)
                    }
                    invalidateArtwork(target.app.packageName, target.app.activityName)
                    viewModel.dispatch(
                        HomeIntent.SetCustomArtwork(
                            key = target.app.key,
                            path = savedPath,
                            isBanner = target.isBanner,
                        ),
                    )
                }
            }
        }
    }

    val artworkPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = ::handlePickedArtwork,
    )
    val fallbackArtworkPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = ::handlePickedArtwork,
    )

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
                is HomeEffect.ToggleKidMode -> onToggleKidMode(effect.enabled)
                is HomeEffect.PickCustomArtwork -> {
                    pendingArtwork = PendingArtworkPick(
                        app = effect.app,
                        isBanner = effect.isBanner,
                        oldPath = effect.oldPath,
                    )
                    val opened = runCatching { artworkPicker.launch(arrayOf("image/*")) }.isSuccess ||
                        runCatching { fallbackArtworkPicker.launch("image/*") }.isSuccess
                    if (!opened) {
                        pendingArtwork = null
                        Toast.makeText(context, R.string.home_no_file_picker, Toast.LENGTH_SHORT).show()
                    }
                }
                is HomeEffect.ClearCustomArtwork -> {
                    deleteCustomArtwork(effect.iconPath)
                    deleteCustomArtwork(effect.bannerPath)
                    invalidateArtwork(effect.app.packageName, effect.app.activityName)
                }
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
            loadAppArtwork = loadAppArtwork,
            verifyPin = verifyPin,
        )
    }
}
