package dev.nyawit.feature.settings.companion

import dev.nyawit.domain.companion.WebCompanionStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CompanionReducerTest {

    @Test
    fun `toggle server emits StartServer when stopped and StopServer when running`() {
        val stopped = CompanionState(status = WebCompanionStatus(running = false))
        val startTransition = reduceCompanion(stopped, CompanionIntent.ToggleServerClicked)
        assertEquals(CompanionEffect.StartServer, startTransition.effect)
        assertEquals(stopped, startTransition.state)

        val running = CompanionState(
            status = WebCompanionStatus(
                running = true,
                url = "http://192.168.1.50:8080",
                port = 8080,
            ),
        )
        val stopTransition = reduceCompanion(running, CompanionIntent.ToggleServerClicked)
        assertEquals(CompanionEffect.StopServer, stopTransition.effect)
        assertEquals(running, stopTransition.state)
    }

    @Test
    fun `status update stores latest server state including url and error`() {
        val status = WebCompanionStatus(
            running = true,
            url = "http://192.168.1.50:8080",
            port = 8080,
            error = null,
        )

        val updated = reduceCompanion(CompanionState(), CompanionIntent.StatusUpdated(status))
        assertEquals(status, updated.state.status)
        assertNull(updated.effect)

        val erroredStatus = WebCompanionStatus(
            running = false,
            url = null,
            port = 8080,
            error = "Port 8080 already in use",
        )
        val errored = reduceCompanion(updated.state, CompanionIntent.StatusUpdated(erroredStatus))
        assertEquals(erroredStatus, errored.state.status)
        assertNull(errored.effect)
    }

    @Test
    fun `lifecycle intents leave state unchanged`() {
        val initial = CompanionState(
            status = WebCompanionStatus(running = true, url = "http://10.0.0.2:8080"),
        )

        val started = reduceCompanion(initial, CompanionIntent.Started)
        val stopped = reduceCompanion(initial, CompanionIntent.Stopped)

        assertEquals(initial, started.state)
        assertNull(started.effect)
        assertEquals(initial, stopped.state)
        assertNull(stopped.effect)
    }
}
