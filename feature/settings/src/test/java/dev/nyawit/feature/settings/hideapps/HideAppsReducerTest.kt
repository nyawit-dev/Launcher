package dev.nyawit.feature.settings.hideapps

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HideAppsReducerTest {

    @Test
    fun `a toggle hides the app, and another shows it`() {
        val hidden = reduceHideApps(HideAppsState(), HideAppsIntent.Toggled("a/b")).state
        assertTrue("a/b" in hidden.hidden)

        val shown = reduceHideApps(hidden, HideAppsIntent.Toggled("a/b")).state
        assertFalse("a/b" in shown.hidden)
    }
}
