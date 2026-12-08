package dev.nyawit.domain.launcher

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultLauncherTest {

    @Test
    fun `recognizes stock TV launcher packages and excludes third-party apps`() {
        assertTrue(isStockTvLauncherPackage("com.google.android.tvlauncher"))
        assertTrue(isStockTvLauncherPackage("com.google.android.apps.tv.launcherx"))
        assertTrue(isStockTvLauncherPackage("com.google.android.leanbacklauncher"))
        assertFalse(isStockTvLauncherPackage("dev.nyawit.launcher"))
        assertFalse(isStockTvLauncherPackage(null))
    }
}
