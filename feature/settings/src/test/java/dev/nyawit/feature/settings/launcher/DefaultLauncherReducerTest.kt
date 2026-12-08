package dev.nyawit.feature.settings.launcher

import dev.nyawit.domain.launcher.DefaultLauncherStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultLauncherReducerTest {

    @Test
    fun `lifecycle and refresh intents keep state unchanged with no effect`() {
        val initial = DefaultLauncherState(
            status = DefaultLauncherStatus(
                isSystemDefault = false,
                isAccessibilityEnabled = true,
                overrideHomeEnabled = true,
                currentSystemHomePackage = "com.google.android.tvlauncher",
            ),
            message = DefaultLauncherMessage.NO_SYSTEM_DIALOG,
        )

        listOf(
            DefaultLauncherIntent.Started,
            DefaultLauncherIntent.Stopped,
            DefaultLauncherIntent.Refresh,
        ).forEach { intent ->
            val transition = reduceDefaultLauncher(initial, intent)
            assertEquals(initial, transition.state)
            assertNull(transition.effect)
        }
    }

    @Test
    fun `request system default clears message and emits LaunchSystemDefaultPicker`() {
        val initial = DefaultLauncherState(message = DefaultLauncherMessage.NO_SYSTEM_DIALOG)

        val transition = reduceDefaultLauncher(initial, DefaultLauncherIntent.RequestSystemDefault)

        assertNull(transition.state.message)
        assertEquals(DefaultLauncherEffect.LaunchSystemDefaultPicker, transition.effect)
    }

    @Test
    fun `open accessibility settings clears message and emits OpenAccessibilitySettings`() {
        val initial = DefaultLauncherState(message = DefaultLauncherMessage.NO_SYSTEM_DIALOG)

        val transition = reduceDefaultLauncher(initial, DefaultLauncherIntent.OpenAccessibilitySettings)

        assertNull(transition.state.message)
        assertEquals(DefaultLauncherEffect.OpenAccessibilitySettings, transition.effect)
    }

    @Test
    fun `toggle override home flips overrideHomeEnabled without emitting effect`() {
        val enabled = DefaultLauncherState(
            status = DefaultLauncherStatus(overrideHomeEnabled = true),
        )
        val disabledTransition = reduceDefaultLauncher(enabled, DefaultLauncherIntent.ToggleOverrideHome)
        assertFalse(disabledTransition.state.status.overrideHomeEnabled)
        assertNull(disabledTransition.effect)

        val reenabledTransition = reduceDefaultLauncher(
            disabledTransition.state,
            DefaultLauncherIntent.ToggleOverrideHome,
        )
        assertTrue(reenabledTransition.state.status.overrideHomeEnabled)
        assertNull(reenabledTransition.effect)
    }

    @Test
    fun `no system dialog available sets message and dismiss or system result clears it`() {
        val noDialog = reduceDefaultLauncher(
            DefaultLauncherState(),
            DefaultLauncherIntent.NoSystemDialogAvailable,
        )
        assertEquals(DefaultLauncherMessage.NO_SYSTEM_DIALOG, noDialog.state.message)
        assertNull(noDialog.effect)

        val dismissed = reduceDefaultLauncher(
            noDialog.state,
            DefaultLauncherIntent.DismissMessage,
        )
        assertNull(dismissed.state.message)
        assertNull(dismissed.effect)

        val afterResult = reduceDefaultLauncher(
            noDialog.state,
            DefaultLauncherIntent.SystemDefaultResult,
        )
        assertNull(afterResult.state.message)
        assertNull(afterResult.effect)
    }
}
