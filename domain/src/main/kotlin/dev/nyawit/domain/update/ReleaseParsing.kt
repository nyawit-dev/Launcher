package dev.nyawit.domain.update

/** One GitHub release as the update check needs it, before comparing versions. */
data class LatestRelease(
    val versionName: String,
    val downloadUrl: String,
    val releaseName: String,
    val notes: String,
    val publishedAt: String,
)

/**
 * Compares dotted version names numerically, part by part (`1.0.10` beats `1.0.9`), ignoring a
 * leading `v` and treating missing or non-numeric parts as 0. Negative when [first] is older.
 */
fun compareVersions(first: String, second: String): Int {
    val left = first.trim().trimStart('v', 'V').split('.')
    val right = second.trim().trimStart('v', 'V').split('.')
    for (index in 0 until maxOf(left.size, right.size)) {
        val a = left.getOrNull(index).numberPart()
        val b = right.getOrNull(index).numberPart()
        if (a != b) return a.compareTo(b)
    }
    return 0
}

private fun String?.numberPart(): Int = this?.takeWhile { it.isDigit() }?.toIntOrNull() ?: 0

/**
 * Reads the fields the update check needs out of a GitHub "latest release" JSON response.
 * Pure string work (no JSON library), so it is unit-testable on the JVM. Null when the response
 * carries no `tag_name`; [LatestRelease.downloadUrl] is blank when the release has no APK asset.
 */
fun parseLatestRelease(json: String): LatestRelease? {
    val tag = jsonStringField(json, "tag_name") ?: return null
    val apkUrl = Regex("\"browser_download_url\"\\s*:\\s*\"([^\"]+\\.apk)\"")
        .find(json)?.groupValues?.get(1).orEmpty()
    return LatestRelease(
        versionName = tag.trim().trimStart('v', 'V'),
        downloadUrl = apkUrl,
        releaseName = jsonStringField(json, "name").orEmpty(),
        notes = jsonStringField(json, "body").orEmpty().trim().take(600),
        publishedAt = jsonStringField(json, "published_at").orEmpty(),
    )
}

private fun jsonStringField(json: String, field: String): String? {
    val pattern = Regex("\"" + Regex.escape(field) + "\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"")
    val raw = pattern.find(json)?.groupValues?.get(1) ?: return null
    return unescapeJson(raw)
}

private fun unescapeJson(raw: String): String {
    val out = StringBuilder(raw.length)
    var index = 0
    while (index < raw.length) {
        val char = raw[index]
        if (char == '\\' && index + 1 < raw.length) {
            when (val next = raw[index + 1]) {
                'n' -> { out.append('\n'); index += 2 }
                'r' -> { out.append('\r'); index += 2 }
                't' -> { out.append('\t'); index += 2 }
                '"', '\\', '/' -> { out.append(next); index += 2 }
                'u' -> {
                    val hex = raw.getOrNull(index + 2)?.let { c1 ->
                        raw.getOrNull(index + 3)?.let { c2 ->
                            raw.getOrNull(index + 4)?.let { c3 ->
                                raw.getOrNull(index + 5)?.let { c4 -> "$c1$c2$c3$c4" }
                            }
                        }
                    }
                    val code = hex?.toIntOrNull(16)
                    if (code != null) out.append(code.toChar()) else out.append(next)
                    index += if (code != null) 6 else 2
                }
                else -> { out.append(next); index += 2 }
            }
        } else {
            out.append(char)
            index++
        }
    }
    return out.toString()
}
