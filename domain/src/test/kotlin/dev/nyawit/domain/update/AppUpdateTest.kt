package dev.nyawit.domain.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateTest {

    @Test
    fun `versions compare numerically part by part`() {
        assertTrue(compareVersions("1.0.1", "1.0.0") > 0)
        assertTrue(compareVersions("1.0.10", "1.0.9") > 0)
        assertTrue(compareVersions("1.1", "1.0.9") > 0)
        assertTrue(compareVersions("2.0.0", "10.0.0") < 0)
    }

    @Test
    fun `versions compare equal across prefix and missing parts`() {
        assertEquals(0, compareVersions("v1.0.1", "1.0.1"))
        assertEquals(0, compareVersions("1.1", "1.1.0"))
        assertEquals(0, compareVersions("1.0.0", "1.0.0"))
    }

    @Test
    fun `parses the fields of a latest release response`() {
        val json = """
            {
              "tag_name": "v1.0.2",
              "name": "Nyawit Launcher v1.0.2",
              "body": "Line one\nLine two",
              "published_at": "2026-12-08T00:00:00Z",
              "assets": [
                {
                  "name": "nyawit-launcher-v1.0.2-release.apk",
                  "browser_download_url": "https://github.com/nyawit-dev/launcher-tv/releases/download/v1.0.2/nyawit-launcher-v1.0.2-release.apk"
                }
              ]
            }
        """.trimIndent()

        val release = parseLatestRelease(json)

        assertEquals("1.0.2", release?.versionName)
        assertEquals(
            "https://github.com/nyawit-dev/launcher-tv/releases/download/v1.0.2/nyawit-launcher-v1.0.2-release.apk",
            release?.downloadUrl,
        )
        assertEquals("Nyawit Launcher v1.0.2", release?.releaseName)
        assertEquals("Line one\nLine two", release?.notes)
        assertEquals("2026-12-08T00:00:00Z", release?.publishedAt)
    }

    @Test
    fun `parses null status when the response has no tag`() {
        assertNull(parseLatestRelease("""{"message":"Not Found"}"""))
    }

    @Test
    fun `a release without an apk asset parses with a blank download url`() {
        val json = """{"tag_name":"v2.0.0","name":"v2","body":"","assets":[]}"""

        assertEquals("", parseLatestRelease(json)?.downloadUrl)
    }

    @Test
    fun `parses sha256sums asset url and extracts matching asset digest`() {
        val json = """
            {
              "tag_name": "v1.0.3",
              "name": "v1.0.3",
              "body": "",
              "assets": [
                {
                  "name": "nyawit-launcher-v1.0.3-release.apk",
                  "browser_download_url": "https://example.com/nyawit-launcher-v1.0.3-release.apk"
                },
                {
                  "name": "SHA256SUMS.txt",
                  "browser_download_url": "https://example.com/SHA256SUMS.txt"
                }
              ]
            }
        """.trimIndent()
        val release = parseLatestRelease(json)
        assertEquals("https://example.com/SHA256SUMS.txt", release?.sha256Url)

        val digest = "a".repeat(64)
        val sums = "$digest  nyawit-launcher-v1.0.3-release.apk\n${"b".repeat(64)}  other.apk"
        assertEquals(digest, parseSha256ForAsset(sums, "nyawit-launcher-v1.0.3-release.apk"))
        assertNull(parseSha256ForAsset(sums, "missing.apk"))
    }
}
