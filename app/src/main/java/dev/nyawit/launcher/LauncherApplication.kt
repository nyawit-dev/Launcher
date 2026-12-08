package dev.nyawit.launcher

import android.app.Application
import android.content.ComponentCallbacks2
import dev.nyawit.launcher.di.AppGraph

/** Holds the process's single [AppGraph], created on first use. */
class LauncherApplication : Application() {

    @Volatile
    private var graphInitialized = false

    val graph: AppGraph by lazy {
        AppGraph(this).also { graphInitialized = true }
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (!graphInitialized) return
        @Suppress("DEPRECATION")
        when (level) {
            ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW,
            ComponentCallbacks2.TRIM_MEMORY_COMPLETE,
            ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN,
            -> {
                graph.appArtworks.clearCache()
                graph.wallpaperImages.clearCache()
            }
        }
    }
}
