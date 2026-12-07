package dev.nyawit.launcher

import android.app.Application
import dev.nyawit.launcher.di.AppGraph

/** Holds the process's single [AppGraph], created on first use. */
class LauncherApplication : Application() {

    val graph: AppGraph by lazy { AppGraph(this) }
}
