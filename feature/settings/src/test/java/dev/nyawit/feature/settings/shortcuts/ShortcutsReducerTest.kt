package dev.nyawit.feature.settings.shortcuts

import dev.nyawit.domain.apps.Category
import dev.nyawit.domain.shortcuts.ShortcutKind
import dev.nyawit.domain.shortcuts.ShortcutTile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShortcutsReducerTest {

    @Test
    fun `add clicked opens dialog with default draft and dismiss closes it`() {
        val opened = reduceShortcuts(ShortcutsState(), ShortcutsIntent.AddClicked).state
        assertTrue(opened.showAddDialog)
        assertEquals(ShortcutKind.URL, opened.draftKind)
        assertEquals(Category.OTHER, opened.draftCategory)
        assertFalse(opened.canSave)

        val dismissed = reduceShortcuts(opened, ShortcutsIntent.AddDismissed).state
        assertFalse(dismissed.showAddDialog)
    }

    @Test
    fun `draft updates enable save only when label and target are non-blank`() {
        var state = reduceShortcuts(ShortcutsState(), ShortcutsIntent.AddClicked).state
        state = reduceShortcuts(state, ShortcutsIntent.DraftKindSelected(ShortcutKind.TV_INPUT)).state
        state = reduceShortcuts(state, ShortcutsIntent.DraftCategorySelected(Category.TV)).state
        state = reduceShortcuts(state, ShortcutsIntent.DraftLabelChanged("HDMI 1")).state
        assertFalse(state.canSave)

        // Saving while target is blank keeps dialog open
        val stillOpen = reduceShortcuts(state, ShortcutsIntent.SaveClicked).state
        assertTrue(stillOpen.showAddDialog)

        state = reduceShortcuts(state, ShortcutsIntent.DraftTargetChanged("hdmi://1")).state
        assertTrue(state.canSave)
        assertEquals(ShortcutKind.TV_INPUT, state.draftKind)
        assertEquals(Category.TV, state.draftCategory)

        val saved = reduceShortcuts(state, ShortcutsIntent.SaveClicked).state
        assertFalse(saved.showAddDialog)
        assertEquals("", saved.draftLabel)
        assertEquals("", saved.draftTarget)
    }

    @Test
    fun `selecting ALL category falls back to OTHER`() {
        val state = reduceShortcuts(
            ShortcutsState(),
            ShortcutsIntent.DraftCategorySelected(Category.ALL),
        ).state
        assertEquals(Category.OTHER, state.draftCategory)
    }

    @Test
    fun `delete removes matching shortcut tile`() {
        val tiles = listOf(
            ShortcutTile(id = "1", label = "Web", kind = ShortcutKind.URL, target = "https://example.com"),
            ShortcutTile(id = "2", label = "HDMI", kind = ShortcutKind.TV_INPUT, target = "hdmi://1"),
        )
        val initial = ShortcutsState(shortcuts = tiles, loading = false)

        val after = reduceShortcuts(initial, ShortcutsIntent.DeleteClicked("1")).state

        assertEquals(listOf(tiles[1]), after.shortcuts)
    }
}
