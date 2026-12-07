package dev.nyawit.domain.apps

import dev.nyawit.domain.appearance.AppSortOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeAppsTest {

    private val tv = InstalledApp("com.tv", "TvActivity", "TV app", tvApp = true, appCategory = AppCategory.MEDIA)
    private val game = InstalledApp("com.game", "GameActivity", "Game", tvApp = true, appCategory = AppCategory.GAME)
    private val phone = InstalledApp("com.phone", "PhoneActivity", "Phone app", tvApp = false, appCategory = AppCategory.OTHER)

    @Test
    fun `the user's order comes first, then the rest as listed`() {
        val apps = homeApps(
            installed = listOf(tv, game, phone),
            order = listOf(phone.key),
            customizations = emptyMap(),
            category = Category.ALL,
        )

        assertEquals(listOf(phone.key, tv.key, game.key), apps.map { it.key })
    }

    @Test
    fun `each category filters its apps accurately`() {
        val all = homeApps(listOf(tv, game, phone), emptyList(), emptyMap(), Category.ALL)
        val tvApps = homeApps(listOf(tv, game, phone), emptyList(), emptyMap(), Category.TV)
        val games = homeApps(listOf(tv, game, phone), emptyList(), emptyMap(), Category.GAMES)
        val media = homeApps(listOf(tv, game, phone), emptyList(), emptyMap(), Category.MEDIA)
        val other = homeApps(listOf(tv, game, phone), emptyList(), emptyMap(), Category.OTHER)

        assertEquals(listOf(tv.key, game.key, phone.key), all.map { it.key })
        assertEquals(listOf(tv.key, game.key), tvApps.map { it.key })
        assertEquals(listOf(game.key), games.map { it.key })
        assertEquals(listOf(tv.key), media.map { it.key })
        assertEquals(listOf(phone.key), other.map { it.key })
    }

    @Test
    fun `a hidden app is left out`() {
        val apps = homeApps(
            installed = listOf(tv, game),
            order = emptyList(),
            customizations = mapOf(tv.key to AppCustomization(hidden = true)),
            category = Category.TV,
        )

        assertEquals(listOf(game.key), apps.map { it.key })
    }

    @Test
    fun `a custom name replaces the app's own`() {
        val apps = homeApps(
            installed = listOf(tv),
            order = emptyList(),
            customizations = mapOf(tv.key to AppCustomization(name = "Mine")),
            category = Category.TV,
        )

        assertEquals("Mine", apps.single().name)
    }

    @Test
    fun `an app the order names but the device no longer has is skipped`() {
        val apps = homeApps(
            installed = listOf(tv),
            order = listOf("com.gone/GoneActivity", tv.key),
            customizations = emptyMap(),
            category = Category.TV,
        )

        assertEquals(listOf(tv.key), apps.map { it.key })
    }

    @Test
    fun `manual category override moves a sideloaded app into the chosen category`() {
        val custom = mapOf(phone.key to AppCustomization(categoryOverride = Category.GAMES))

        val games = homeApps(listOf(tv, game, phone), emptyList(), custom, Category.GAMES)
        val other = homeApps(listOf(tv, game, phone), emptyList(), custom, Category.OTHER)

        assertEquals(listOf(game.key, phone.key), games.map { it.key })
        assertTrue(other.isEmpty())
    }

    @Test
    fun `pinned apps come first and recent sort orders by lastOpenedAt descending`() {
        val custom = mapOf(
            phone.key to AppCustomization(pinned = true, lastOpenedAt = 10L),
            game.key to AppCustomization(lastOpenedAt = 500L),
            tv.key to AppCustomization(lastOpenedAt = 200L),
        )

        val recent = homeApps(
            installed = listOf(tv, game, phone),
            order = emptyList(),
            customizations = custom,
            category = Category.ALL,
            sortOrder = AppSortOrder.RECENT,
        )

        assertEquals(listOf(phone.key, game.key, tv.key), recent.map { it.key })
        assertTrue(recent.first().pinned)
    }

    @Test
    fun `isNew flags recently installed unopened apps only`() {
        val dayMs = 24L * 60L * 60L * 1000L
        val freshApp = HomeApp(phone.copy(firstInstallTime = 1_000L), phone.label, lastOpenedAt = 0L)
        val openedApp = freshApp.copy(lastOpenedAt = 2_000L)

        assertTrue(freshApp.isNew(nowMillis = 1_000L + 2 * dayMs))
        assertFalse(freshApp.isNew(nowMillis = 1_000L + 10 * dayMs))
        assertFalse(openedApp.isNew(nowMillis = 1_000L + 2 * dayMs))
    }
}
