package dev.nyawit.feature.settings.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupReducerTest {

    @Test
    fun `export click sets busy and clears previous status`() {
        val initial = BackupState(busy = false, status = BackupStatus.Error(BackupError.Import))

        val result = reduceBackup(initial, BackupIntent.ExportClicked)

        assertTrue(result.state.busy)
        assertEquals(BackupStatus.Idle, result.state.status)
        assertNull(result.effect)
    }

    @Test
    fun `export click is ignored while already busy`() {
        val busyState = BackupState(busy = true, status = BackupStatus.Idle)

        val result = reduceBackup(busyState, BackupIntent.ExportClicked)

        assertEquals(busyState, result.state)
        assertNull(result.effect)
    }

    @Test
    fun `export completion updates status for success and failure`() {
        val busy = BackupState(busy = true)

        val succeeded = reduceBackup(busy, BackupIntent.ExportCompleted(success = true))
        assertFalse(succeeded.state.busy)
        assertEquals(BackupStatus.Exported, succeeded.state.status)

        val failed = reduceBackup(busy, BackupIntent.ExportCompleted(success = false))
        assertFalse(failed.state.busy)
        assertEquals(BackupStatus.Error(BackupError.Export), failed.state.status)
    }

    @Test
    fun `import click emits PromptOpenDocument when idle and is ignored when busy`() {
        val started = reduceBackup(BackupState(), BackupIntent.ImportClicked)
        assertTrue(started.state.busy)
        assertEquals(BackupEffect.PromptOpenDocument, started.effect)

        val ignored = reduceBackup(started.state, BackupIntent.ImportClicked)
        assertEquals(started.state, ignored.state)
        assertNull(ignored.effect)
    }

    @Test
    fun `cancel and error intents clear busy state`() {
        val busy = BackupState(busy = true)

        assertFalse(reduceBackup(busy, BackupIntent.ExportCancelled).state.busy)
        assertFalse(reduceBackup(busy, BackupIntent.ImportCancelled).state.busy)

        val readFailed = reduceBackup(busy, BackupIntent.ImportReadFailed).state
        assertFalse(readFailed.busy)
        assertEquals(BackupStatus.Error(BackupError.Import), readFailed.status)

        val noPicker = reduceBackup(busy, BackupIntent.FilePickerUnavailable).state
        assertFalse(noPicker.busy)
        assertEquals(BackupStatus.Error(BackupError.NoFilePicker), noPicker.status)
    }

    @Test
    fun `clear message resets status to idle`() {
        val withStatus = BackupState(busy = false, status = BackupStatus.Imported(restoredSections = 4, skippedItems = 1))

        val cleared = reduceBackup(withStatus, BackupIntent.ClearMessage)

        assertEquals(BackupStatus.Idle, cleared.state.status)
    }
}
