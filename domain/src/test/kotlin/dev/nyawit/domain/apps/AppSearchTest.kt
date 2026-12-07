package dev.nyawit.domain.apps

import org.junit.Assert.assertEquals
import org.junit.Test

class AppSearchTest {

    private val alpha = InstalledApp("com.alpha", "AlphaActivity", "Alpha Player", tvApp = true)
    private val beta = InstalledApp("com.beta", "BetaActivity", "Beta", tvApp = false)

    @Test
    fun `matches the name or the package, case-insensitively`() {
        assertEquals(listOf(alpha), searchApps(listOf(alpha, beta), "player"))
        assertEquals(listOf(beta), searchApps(listOf(alpha, beta), "COM.BETA"))
    }

    @Test
    fun `a blank query gives every app`() {
        assertEquals(listOf(alpha, beta), searchApps(listOf(alpha, beta), "  "))
    }

    @Test
    fun `nothing matching gives nothing`() {
        assertEquals(emptyList<InstalledApp>(), searchApps(listOf(alpha, beta), "zzz"))
    }
}
