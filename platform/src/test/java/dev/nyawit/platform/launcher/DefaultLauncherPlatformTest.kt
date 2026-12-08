package dev.nyawit.platform.launcher

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultLauncherPlatformTest {

    @Test
    fun `matchesEnabledAccessibilityService recognizes full and short component formats`() {
        val pkg = "dev.nyawit.launcher"
        val cls = "dev.nyawit.platform.launcher.LauncherAccessibilityService"

        assertTrue(matchesEnabledAccessibilityService("$pkg/$cls", pkg, cls))
        assertTrue(matchesEnabledAccessibilityService("other/Service:$pkg/$cls", pkg, cls))
        assertFalse(matchesEnabledAccessibilityService("other/Service", pkg, cls))
        assertFalse(matchesEnabledAccessibilityService("", pkg, cls))
        assertFalse(matchesEnabledAccessibilityService(null, pkg, cls))

        val samePkgCls = "dev.nyawit.platform.launcher.LauncherAccessibilityService"
        assertTrue(
            matchesEnabledAccessibilityService(
                "dev.nyawit.platform/.launcher.LauncherAccessibilityService",
                "dev.nyawit.platform",
                samePkgCls,
            ),
        )
    }

    @Test
    fun `shouldRedirectPackage triggers for stock or current home and skips own, settings, and dialogs`() {
        val own = "dev.nyawit.launcher"

        assertTrue(
            shouldRedirectPackage(
                eventPackage = "com.google.android.tvlauncher",
                ownPackage = own,
                systemHomePackage = "com.google.android.tvlauncher",
                className = "com.google.android.tvlauncher.MainActivity",
            ),
        )
        assertTrue(
            shouldRedirectPackage(
                eventPackage = "com.oem.custom.tvhome",
                ownPackage = own,
                systemHomePackage = "com.oem.custom.tvhome",
                className = "com.oem.custom.tvhome.HomeActivity",
            ),
        )
        assertFalse(
            shouldRedirectPackage(
                eventPackage = own,
                ownPackage = own,
                systemHomePackage = own,
                className = "dev.nyawit.launcher.MainActivity",
            ),
        )
        assertFalse(
            shouldRedirectPackage(
                eventPackage = "com.android.tv.settings",
                ownPackage = own,
                systemHomePackage = "com.google.android.tvlauncher",
                className = "com.android.tv.settings.MainSettings",
            ),
        )
        assertFalse(
            shouldRedirectPackage(
                eventPackage = "com.android.settings",
                ownPackage = own,
                systemHomePackage = "com.google.android.tvlauncher",
                className = "com.android.settings.Settings",
            ),
        )
        assertFalse(
            shouldRedirectPackage(
                eventPackage = "com.google.android.tvlauncher",
                ownPackage = own,
                systemHomePackage = "com.google.android.tvlauncher",
                className = "com.android.internal.app.ResolverActivity",
            ),
        )
        assertFalse(
            shouldRedirectPackage(
                eventPackage = "com.google.android.tvlauncher",
                ownPackage = own,
                systemHomePackage = "com.google.android.tvlauncher",
                className = "com.android.permissioncontroller.permission.ui.GrantPermissionsActivity",
            ),
        )
        assertFalse(
            shouldRedirectPackage(
                eventPackage = null,
                ownPackage = own,
                systemHomePackage = "com.google.android.tvlauncher",
                className = null,
            ),
        )
    }
}
