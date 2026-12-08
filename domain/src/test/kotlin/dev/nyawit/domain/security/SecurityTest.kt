package dev.nyawit.domain.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class SecurityTest {

    @Test
    fun `hashLauncherPin is deterministic and distinct across PINs`() {
        val h1 = hashLauncherPin("1234")
        val h2 = hashLauncherPin("1234")
        val h3 = hashLauncherPin("0000")

        assertEquals(64, h1.length)
        assertEquals(h1, h2)
        assertNotEquals(h1, h3)
    }
}
