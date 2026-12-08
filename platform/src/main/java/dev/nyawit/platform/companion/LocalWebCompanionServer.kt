package dev.nyawit.platform.companion

import android.content.Context
import android.net.Uri
import android.util.Base64
import dev.nyawit.domain.apps.AppArrangements
import dev.nyawit.domain.apps.AppCustomizations
import dev.nyawit.domain.apps.InstalledApps
import dev.nyawit.domain.backup.BackupManager
import dev.nyawit.domain.companion.WebCompanionServer
import dev.nyawit.domain.companion.WebCompanionStatus
import dev.nyawit.domain.pictures.WallpaperSettings
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * Pure-[ServerSocket] HTTP/1.1 [WebCompanionServer] exposing a local Wi-Fi web UI and JSON API
 * for managing app order/customizations, uploading wallpapers, and exporting/restoring backups.
 */
class LocalWebCompanionServer(
    context: Context,
    private val installedApps: InstalledApps,
    private val arrangements: AppArrangements,
    private val customizations: AppCustomizations,
    private val wallpaperSettings: WallpaperSettings,
    private val backupManager: BackupManager,
) : WebCompanionServer {

    private val appContext = context.applicationContext
    private val status = MutableStateFlow(WebCompanionStatus())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val lock = Any()

    private var serverSocket: ServerSocket? = null
    private var acceptJob: Job? = null

    override fun observe(): Flow<WebCompanionStatus> = status.asStateFlow()

    override fun start() {
        synchronized(lock) {
            if (acceptJob?.isActive == true) return
            acceptJob = scope.launch {
                val bound = bindServerSocket()
                if (bound == null) {
                    status.value = WebCompanionStatus(
                        running = false,
                        url = null,
                        port = DEFAULT_PORT,
                        error = "No available port in $DEFAULT_PORT..$MAX_PORT",
                    )
                    return@launch
                }

                val (socket, port) = bound
                synchronized(lock) {
                    if (acceptJob?.isActive != true) {
                        runCatching { socket.close() }
                        return@launch
                    }
                    serverSocket = socket
                }

                val host = findLocalIpv4Address()
                status.value = WebCompanionStatus(
                    running = true,
                    url = "http://$host:$port",
                    port = port,
                    error = null,
                )

                try {
                    while (!socket.isClosed) {
                        val client = socket.accept()
                        scope.launch { handleClient(client) }
                    }
                } catch (_: SocketException) {
                    // Expected when stop() closes the listening socket.
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    if (status.value.running) {
                        status.value = WebCompanionStatus(
                            running = false,
                            url = null,
                            port = port,
                            error = e.message ?: "Server error",
                        )
                    }
                } finally {
                    runCatching { socket.close() }
                    synchronized(lock) {
                        if (serverSocket === socket) {
                            serverSocket = null
                        }
                    }
                }
            }
        }
    }

    override fun stop() {
        synchronized(lock) {
            acceptJob?.cancel()
            acceptJob = null
            runCatching { serverSocket?.close() }
            serverSocket = null
            status.value = WebCompanionStatus(
                running = false,
                url = null,
                port = DEFAULT_PORT,
                error = null,
            )
        }
    }

    private fun bindServerSocket(): Pair<ServerSocket, Int>? {
        for (port in DEFAULT_PORT..MAX_PORT) {
            val candidate = runCatching {
                ServerSocket().apply {
                    reuseAddress = true
                    bind(InetSocketAddress(port))
                }
            }.getOrNull()
            if (candidate != null) return candidate to port
        }
        return null
    }

    private suspend fun handleClient(client: Socket) {
        client.use { socket ->
            runCatching { socket.soTimeout = CLIENT_TIMEOUT_MS }
            val input = BufferedInputStream(socket.getInputStream())
            val output = socket.getOutputStream()

            val request = try {
                readHttpRequest(input)
            } catch (e: PayloadTooLargeException) {
                writeJson(output, 413, "Payload Too Large", errorJson(e.message ?: "Payload too large"))
                return
            } catch (e: BadRequestException) {
                writeJson(output, 400, "Bad Request", errorJson(e.message ?: "Bad request"))
                return
            } catch (_: IOException) {
                return
            } ?: return

            try {
                routeRequest(request, output)
            } catch (e: CancellationException) {
                throw e
            } catch (e: BadRequestException) {
                writeJson(output, 400, "Bad Request", errorJson(e.message ?: "Bad request"))
            } catch (e: IllegalArgumentException) {
                writeJson(output, 400, "Bad Request", errorJson(e.message ?: "Invalid request"))
            } catch (e: JSONException) {
                writeJson(output, 400, "Bad Request", errorJson(e.message ?: "Invalid JSON"))
            } catch (e: Exception) {
                writeJson(output, 500, "Internal Server Error", errorJson(e.message ?: "Server error"))
            }
        }
    }

    private suspend fun routeRequest(request: HttpRequest, output: OutputStream) {
        if (request.method == "OPTIONS") {
            writeResponse(output, 204, "No Content", "text/plain; charset=utf-8", ByteArray(0))
            return
        }

        when (request.method to request.path) {
            "GET" to "/", "GET" to "/index.html" -> {
                writeResponse(
                    output = output,
                    statusCode = 200,
                    reason = "OK",
                    contentType = "text/html; charset=utf-8",
                    body = COMPANION_HTML.toByteArray(Charsets.UTF_8),
                )
            }

            "GET" to "/api/apps" -> {
                val json = buildAppsJson()
                writeJson(output, 200, "OK", json)
            }

            "POST" to "/api/apps/order" -> {
                val count = applyAppsOrder(request.bodyText())
                writeJson(
                    output,
                    200,
                    "OK",
                    JSONObject().put("ok", true).put("count", count).toString(),
                )
            }

            "POST" to "/api/apps/customize" -> {
                applyAppCustomization(request.bodyText())
                writeJson(output, 200, "OK", JSONObject().put("ok", true).toString())
            }

            "POST" to "/api/wallpaper" -> {
                val uri = applyUploadedWallpaper(request.bodyText())
                writeJson(
                    output,
                    200,
                    "OK",
                    JSONObject().put("ok", true).put("uri", uri).toString(),
                )
            }

            "GET" to "/api/backup" -> {
                val backupJson = backupManager.exportJson()
                writeResponse(
                    output = output,
                    statusCode = 200,
                    reason = "OK",
                    contentType = "application/json; charset=utf-8",
                    body = backupJson.toByteArray(Charsets.UTF_8),
                    extraHeaders = mapOf(
                        "Content-Disposition" to "attachment; filename=\"nyawit-launcher-backup.json\"",
                    ),
                )
            }

            "POST" to "/api/backup" -> {
                val result = backupManager.importJson(request.bodyText())
                val body = JSONObject()
                    .put("ok", true)
                    .put("restoredSections", result.restoredSections)
                    .put("skippedItems", result.skippedItems)
                    .toString()
                writeJson(output, 200, "OK", body)
            }

            else -> {
                writeJson(output, 404, "Not Found", errorJson("Not found"))
            }
        }
    }

    private suspend fun buildAppsJson(): String {
        val apps = installedApps.observe().first()
        val order = arrangements.observe().first()
        val customMap = customizations.observe().first()

        val orderIndex = HashMap<String, Int>(order.size)
        order.forEachIndexed { idx, key -> orderIndex.putIfAbsent(key, idx) }

        val sorted = apps.sortedWith(
            compareBy<dev.nyawit.domain.apps.InstalledApp>(
                { orderIndex[it.key] ?: Int.MAX_VALUE },
                { (customMap[it.key]?.name?.takeIf { n -> n.isNotBlank() } ?: it.label).lowercase() },
            ),
        )

        val array = JSONArray()
        sorted.forEach { app ->
            val custom = customMap[app.key]
            val customName = custom?.name?.takeIf { it.isNotBlank() }
            array.put(
                JSONObject().apply {
                    put("key", app.key)
                    put("packageName", app.packageName)
                    put("activityName", app.activityName)
                    put("label", app.label)
                    put("customName", customName ?: JSONObject.NULL)
                    put("displayName", customName ?: app.label)
                    put("pinned", custom?.pinned == true)
                    put("hidden", custom?.hidden == true)
                    put("tvApp", app.tvApp)
                    put("category", (custom?.categoryOverride?.name ?: app.appCategory.name))
                },
            )
        }
        return JSONObject().put("apps", array).toString()
    }

    private fun applyAppsOrder(body: String): Int {
        val trimmed = body.trim()
        if (trimmed.isEmpty()) throw BadRequestException("Empty request body")
        val array = if (trimmed.startsWith("[")) {
            JSONArray(trimmed)
        } else {
            JSONObject(trimmed).optJSONArray("order")
                ?: throw BadRequestException("Missing 'order' array")
        }
        val order = ArrayList<String>(array.length())
        for (i in 0 until array.length()) {
            val key = array.opt(i) as? String ?: continue
            if (key.isNotBlank()) order += key
        }
        arrangements.write(order)
        return order.size
    }

    private fun applyAppCustomization(body: String) {
        val obj = JSONObject(body)
        val key = obj.optString("key").trim()
        if (key.isEmpty()) throw BadRequestException("Missing 'key'")

        if (obj.has("name")) {
            val name = if (obj.isNull("name")) {
                null
            } else {
                obj.optString("name").trim().takeIf { it.isNotEmpty() }
            }
            customizations.rename(key, name)
        }

        if (obj.has("pinned") && !obj.isNull("pinned")) {
            val pinned = obj.opt("pinned") as? Boolean
                ?: throw BadRequestException("'pinned' must be boolean")
            customizations.setPinned(key, pinned)
        }

        if (obj.has("hidden") && !obj.isNull("hidden")) {
            val hidden = obj.opt("hidden") as? Boolean
                ?: throw BadRequestException("'hidden' must be boolean")
            customizations.setHidden(key, hidden)
        }
    }

    private fun applyUploadedWallpaper(body: String): String {
        val obj = JSONObject(body)
        val rawFilename = obj.optString("filename", "wallpaper.jpg")
        val rawBase64 = obj.optString("base64").trim()
        if (rawBase64.isEmpty()) throw BadRequestException("Missing 'base64'")

        val payload = rawBase64.substringAfter("base64,", rawBase64)
        val bytes = try {
            Base64.decode(payload, Base64.DEFAULT)
        } catch (e: IllegalArgumentException) {
            throw BadRequestException("Invalid base64 image data")
        }
        if (bytes.isEmpty()) throw BadRequestException("Decoded image is empty")

        val sanitized = sanitizeFilename(rawFilename)
        val dir = File(appContext.filesDir, WALLPAPER_DIR).apply { mkdirs() }
        val file = File(dir, "${System.currentTimeMillis()}_$sanitized")
        file.writeBytes(bytes)
        dir.listFiles()?.forEach { existing ->
            if (existing.absolutePath != file.absolutePath) {
                runCatching { existing.delete() }
            }
        }

        val uriString = Uri.fromFile(file).toString()
        wallpaperSettings.keep(uriString)
        return uriString
    }

    private fun writeJson(output: OutputStream, statusCode: Int, reason: String, json: String) {
        writeResponse(
            output = output,
            statusCode = statusCode,
            reason = reason,
            contentType = "application/json; charset=utf-8",
            body = json.toByteArray(Charsets.UTF_8),
        )
    }

    private fun writeResponse(
        output: OutputStream,
        statusCode: Int,
        reason: String,
        contentType: String,
        body: ByteArray,
        extraHeaders: Map<String, String> = emptyMap(),
    ) {
        val headerBuilder = StringBuilder()
            .append("HTTP/1.1 ").append(statusCode).append(' ').append(reason).append("\r\n")
            .append("Content-Type: ").append(contentType).append("\r\n")
            .append("Content-Length: ").append(body.size).append("\r\n")
            .append("Access-Control-Allow-Origin: *\r\n")
            .append("Access-Control-Allow-Methods: GET, POST, OPTIONS\r\n")
            .append("Access-Control-Allow-Headers: Content-Type\r\n")
            .append("Connection: close\r\n")
        extraHeaders.forEach { (k, v) ->
            headerBuilder.append(k).append(": ").append(v).append("\r\n")
        }
        headerBuilder.append("\r\n")

        output.write(headerBuilder.toString().toByteArray(Charsets.US_ASCII))
        if (body.isNotEmpty()) {
            output.write(body)
        }
        output.flush()
    }

    private fun readHttpRequest(input: InputStream): HttpRequest? {
        val requestLine = readHeaderLine(input) ?: return null
        if (requestLine.isEmpty()) return null
        val parts = requestLine.split(' ')
        if (parts.size < 2) throw BadRequestException("Malformed request line")
        val method = parts[0].uppercase()
        val path = parts[1].substringBefore('?')

        val headers = HashMap<String, String>()
        while (true) {
            val line = readHeaderLine(input) ?: break
            if (line.isEmpty()) break
            val colon = line.indexOf(':')
            if (colon > 0) {
                val name = line.substring(0, colon).trim().lowercase()
                val value = line.substring(colon + 1).trim()
                headers[name] = value
            }
        }

        val contentLength = headers["content-length"]?.let { raw ->
            val parsed = raw.toIntOrNull() ?: throw BadRequestException("Invalid Content-Length")
            if (parsed < 0) throw BadRequestException("Negative Content-Length")
            if (parsed > MAX_BODY_BYTES) throw PayloadTooLargeException("Request exceeds 16 MB limit")
            parsed
        } ?: 0

        val body = if (contentLength > 0) {
            readExactBytes(input, contentLength)
        } else {
            ByteArray(0)
        }

        return HttpRequest(method = method, path = path, headers = headers, body = body)
    }

    private fun readHeaderLine(input: InputStream): String? {
        val buffer = ByteArrayOutputStream(128)
        var byteRead = input.read()
        if (byteRead == -1) return null
        while (byteRead != -1) {
            if (byteRead == '\n'.code) break
            if (byteRead != '\r'.code) {
                if (buffer.size() >= MAX_HEADER_LINE_BYTES) {
                    throw BadRequestException("Header line too long")
                }
                buffer.write(byteRead)
            }
            byteRead = input.read()
        }
        return buffer.toString(Charsets.US_ASCII.name())
    }

    private fun readExactBytes(input: InputStream, length: Int): ByteArray {
        val result = ByteArray(length)
        var offset = 0
        while (offset < length) {
            val count = input.read(result, offset, length - offset)
            if (count <= 0) throw BadRequestException("Unexpected EOF while reading body")
            offset += count
        }
        return result
    }

    private fun findLocalIpv4Address(): String = runCatching {
        val interfaces = NetworkInterface.getNetworkInterfaces()?.toList().orEmpty()
        var fallbackSiteLocal: String? = null
        var fallbackOther: String? = null
        for (iface in interfaces) {
            if (!iface.isUp || iface.isLoopback) continue
            for (addr in iface.inetAddresses.toList()) {
                if (addr !is Inet4Address || addr.isLoopbackAddress) continue
                val host = addr.hostAddress ?: continue
                if (addr.isSiteLocalAddress) {
                    if (!iface.isVirtual) return@runCatching host
                    if (fallbackSiteLocal == null) fallbackSiteLocal = host
                } else if (fallbackOther == null) {
                    fallbackOther = host
                }
            }
        }
        fallbackSiteLocal ?: fallbackOther ?: "127.0.0.1"
    }.getOrDefault("127.0.0.1")

    private fun sanitizeFilename(raw: String): String {
        val base = raw.substringAfterLast('/').substringAfterLast('\\').trim()
        val cleaned = base.replace(Regex("[^a-zA-Z0-9._-]"), "_").trim('_')
        return cleaned.ifEmpty { "wallpaper.jpg" }.take(80)
    }

    private fun errorJson(message: String): String =
        JSONObject().put("error", message).toString()

    private class HttpRequest(
        val method: String,
        val path: String,
        val headers: Map<String, String>,
        val body: ByteArray,
    ) {
        fun bodyText(): String = String(body, Charsets.UTF_8)
    }

    private class BadRequestException(message: String) : Exception(message)
    private class PayloadTooLargeException(message: String) : Exception(message)

    private companion object {
        const val DEFAULT_PORT = 8080
        const val MAX_PORT = 8090
        const val CLIENT_TIMEOUT_MS = 15_000
        const val MAX_HEADER_LINE_BYTES = 16 * 1024
        const val MAX_BODY_BYTES = 16 * 1024 * 1024
        const val WALLPAPER_DIR = "web_wallpapers"

        val COMPANION_HTML = """
            <!doctype html>
            <html lang="en">
            <head>
              <meta charset="utf-8" />
              <meta name="viewport" content="width=device-width, initial-scale=1" />
              <title>Nyawit Launcher Companion</title>
              <style>
                :root {
                  --bg: #0d1117;
                  --panel: #161b22;
                  --panel-2: #1f2630;
                  --border: #30363d;
                  --text: #e6edf3;
                  --muted: #8b949e;
                  --accent: #58a6ff;
                  --accent-2: #238636;
                  --danger: #f85149;
                  --warn: #d29922;
                }
                * { box-sizing: border-box; }
                body {
                  margin: 0;
                  font-family: system-ui, -apple-system, Segoe UI, Roboto, sans-serif;
                  background: var(--bg);
                  color: var(--text);
                  line-height: 1.45;
                }
                header {
                  padding: 18px 20px;
                  border-bottom: 1px solid var(--border);
                  background: var(--panel);
                  display: flex;
                  flex-wrap: wrap;
                  align-items: center;
                  justify-content: space-between;
                  gap: 12px;
                }
                header h1 { margin: 0; font-size: 1.15rem; }
                header p { margin: 2px 0 0; color: var(--muted); font-size: 0.85rem; }
                .tabs {
                  display: flex;
                  gap: 8px;
                  padding: 14px 20px 0;
                  max-width: 960px;
                  margin: 0 auto;
                  flex-wrap: wrap;
                }
                .tab-btn {
                  background: var(--panel);
                  color: var(--muted);
                  border: 1px solid var(--border);
                  border-radius: 10px;
                  padding: 9px 16px;
                  cursor: pointer;
                  font-weight: 600;
                }
                .tab-btn.active {
                  background: var(--accent);
                  color: #08121e;
                  border-color: var(--accent);
                }
                main {
                  max-width: 960px;
                  margin: 0 auto;
                  padding: 16px 20px 48px;
                }
                .card {
                  background: var(--panel);
                  border: 1px solid var(--border);
                  border-radius: 14px;
                  padding: 18px;
                  display: none;
                }
                .card.active { display: block; }
                .toolbar {
                  display: flex;
                  flex-wrap: wrap;
                  gap: 10px;
                  align-items: center;
                  justify-content: space-between;
                  margin-bottom: 14px;
                }
                input[type="text"], input[type="search"] {
                  background: var(--bg);
                  color: var(--text);
                  border: 1px solid var(--border);
                  border-radius: 8px;
                  padding: 8px 11px;
                  font-size: 0.92rem;
                }
                button {
                  background: var(--panel-2);
                  color: var(--text);
                  border: 1px solid var(--border);
                  border-radius: 8px;
                  padding: 7px 12px;
                  font-size: 0.85rem;
                  cursor: pointer;
                }
                button:hover { border-color: var(--accent); }
                button.primary {
                  background: var(--accent);
                  color: #08121e;
                  border-color: var(--accent);
                  font-weight: 600;
                }
                button.success {
                  background: var(--accent-2);
                  color: #fff;
                  border-color: var(--accent-2);
                  font-weight: 600;
                }
                button.on {
                  background: rgba(88, 166, 255, 0.18);
                  border-color: var(--accent);
                  color: var(--accent);
                }
                button.warn-on {
                  background: rgba(210, 153, 34, 0.18);
                  border-color: var(--warn);
                  color: var(--warn);
                }
                .app-list { display: flex; flex-direction: column; gap: 8px; }
                .app-row {
                  display: flex;
                  flex-wrap: wrap;
                  align-items: center;
                  justify-content: space-between;
                  gap: 10px;
                  background: var(--panel-2);
                  border: 1px solid var(--border);
                  border-radius: 10px;
                  padding: 10px 12px;
                }
                .app-meta { min-width: 180px; flex: 1 1 220px; }
                .app-title { font-weight: 600; }
                .app-sub { font-size: 0.78rem; color: var(--muted); word-break: break-all; }
                .app-actions { display: flex; flex-wrap: wrap; gap: 6px; align-items: center; }
                .status {
                  margin-top: 12px;
                  padding: 10px 12px;
                  border-radius: 8px;
                  background: var(--panel-2);
                  border: 1px solid var(--border);
                  font-size: 0.88rem;
                  display: none;
                }
                .status.show { display: block; }
                .status.err { border-color: var(--danger); color: #ff9492; }
                .status.ok { border-color: var(--accent-2); color: #7ee787; }
                .preview {
                  margin-top: 14px;
                  max-width: 100%;
                  max-height: 280px;
                  border-radius: 10px;
                  border: 1px solid var(--border);
                  display: none;
                }
                .stack { display: flex; flex-direction: column; gap: 14px; }
                .row-gap { display: flex; flex-wrap: wrap; gap: 10px; align-items: center; }
                .muted { color: var(--muted); font-size: 0.88rem; }
              </style>
            </head>
            <body>
              <header>
                <div>
                  <h1>Nyawit Launcher Companion</h1>
                  <p>Manage TV apps, wallpaper, and backups from your browser</p>
                </div>
                <button id="refreshBtn">Refresh</button>
              </header>

              <div class="tabs">
                <button class="tab-btn active" data-tab="apps">Apps</button>
                <button class="tab-btn" data-tab="wallpaper">Wallpaper</button>
                <button class="tab-btn" data-tab="backup">Backup &amp; Restore</button>
              </div>

              <main>
                <section id="tab-apps" class="card active">
                  <div class="toolbar">
                    <input id="appFilter" type="search" placeholder="Filter apps..." />
                    <div class="row-gap">
                      <button id="saveOrderBtn" class="primary">Save Order</button>
                    </div>
                  </div>
                  <div id="appsList" class="app-list"></div>
                  <div id="appsStatus" class="status"></div>
                </section>

                <section id="tab-wallpaper" class="card">
                  <div class="stack">
                    <div class="muted">Upload an image (up to 16 MB JSON payload) to set it as your TV wallpaper immediately.</div>
                    <div class="row-gap">
                      <input id="wallpaperFile" type="file" accept="image/*" />
                      <button id="uploadWallpaperBtn" class="primary">Upload &amp; Apply</button>
                    </div>
                    <img id="wallpaperPreview" class="preview" alt="Wallpaper preview" />
                    <div id="wallpaperStatus" class="status"></div>
                  </div>
                </section>

                <section id="tab-backup" class="card">
                  <div class="stack">
                    <div>
                      <h3 style="margin:0 0 6px">Export Backup</h3>
                      <p class="muted" style="margin:0 0 10px">Download your launcher appearance, app order, customizations, shortcuts, security, and weather config.</p>
                      <button id="downloadBackupBtn" class="primary">Download Backup JSON</button>
                    </div>
                    <hr style="border:0;border-top:1px solid var(--border);width:100%" />
                    <div>
                      <h3 style="margin:0 0 6px">Restore Backup</h3>
                      <p class="muted" style="margin:0 0 10px">Select a previously exported JSON backup file to restore settings on the TV.</p>
                      <div class="row-gap">
                        <input id="backupFile" type="file" accept=".json,application/json" />
                        <button id="restoreBackupBtn" class="success">Restore Backup</button>
                      </div>
                    </div>
                    <div id="backupStatus" class="status"></div>
                  </div>
                </section>
              </main>

              <script>
                let apps = [];
                const tabButtons = document.querySelectorAll('.tab-btn');
                const cards = document.querySelectorAll('.card');
                tabButtons.forEach(btn => {
                  btn.addEventListener('click', () => {
                    tabButtons.forEach(b => b.classList.remove('active'));
                    cards.forEach(c => c.classList.remove('active'));
                    btn.classList.add('active');
                    document.getElementById('tab-' + btn.dataset.tab).classList.add('active');
                  });
                });

                function showStatus(id, text, isError) {
                  const el = document.getElementById(id);
                  el.textContent = text;
                  el.className = 'status show ' + (isError ? 'err' : 'ok');
                }

                async function loadApps() {
                  try {
                    const res = await fetch('/api/apps');
                    const data = await res.json();
                    if (!res.ok) throw new Error(data.error || 'Failed to load apps');
                    apps = data.apps || [];
                    renderApps();
                  } catch (err) {
                    showStatus('appsStatus', err.message, true);
                  }
                }

                function renderApps() {
                  const list = document.getElementById('appsList');
                  const filter = document.getElementById('appFilter').value.trim().toLowerCase();
                  list.innerHTML = '';

                  apps.forEach((app, index) => {
                    const hay = (app.displayName + ' ' + app.label + ' ' + app.packageName).toLowerCase();
                    if (filter && !hay.includes(filter)) return;

                    const row = document.createElement('div');
                    row.className = 'app-row';

                    const meta = document.createElement('div');
                    meta.className = 'app-meta';
                    const title = document.createElement('div');
                    title.className = 'app-title';
                    title.textContent = app.displayName;
                    const sub = document.createElement('div');
                    sub.className = 'app-sub';
                    sub.textContent = app.packageName + (app.customName ? ' (original: ' + app.label + ')' : '');
                    meta.appendChild(title);
                    meta.appendChild(sub);

                    const actions = document.createElement('div');
                    actions.className = 'app-actions';

                    const upBtn = document.createElement('button');
                    upBtn.textContent = 'Up';
                    upBtn.disabled = index === 0;
                    upBtn.onclick = () => moveApp(index, -1);

                    const downBtn = document.createElement('button');
                    downBtn.textContent = 'Down';
                    downBtn.disabled = index === apps.length - 1;
                    downBtn.onclick = () => moveApp(index, 1);

                    const renameBtn = document.createElement('button');
                    renameBtn.textContent = 'Rename';
                    renameBtn.onclick = () => renameApp(app);

                    const pinBtn = document.createElement('button');
                    pinBtn.textContent = app.pinned ? 'Pinned' : 'Pin';
                    if (app.pinned) pinBtn.classList.add('on');
                    pinBtn.onclick = () => toggleFlag(app, 'pinned', !app.pinned);

                    const hideBtn = document.createElement('button');
                    hideBtn.textContent = app.hidden ? 'Hidden' : 'Hide';
                    if (app.hidden) hideBtn.classList.add('warn-on');
                    hideBtn.onclick = () => toggleFlag(app, 'hidden', !app.hidden);

                    actions.append(upBtn, downBtn, renameBtn, pinBtn, hideBtn);
                    row.append(meta, actions);
                    list.appendChild(row);
                  });
                }

                function moveApp(index, delta) {
                  const target = index + delta;
                  if (target < 0 || target >= apps.length) return;
                  const item = apps.splice(index, 1)[0];
                  apps.splice(target, 0, item);
                  renderApps();
                }

                async function saveOrder() {
                  try {
                    const order = apps.map(a => a.key);
                    const res = await fetch('/api/apps/order', {
                      method: 'POST',
                      headers: { 'Content-Type': 'application/json' },
                      body: JSON.stringify({ order }),
                    });
                    const data = await res.json();
                    if (!res.ok) throw new Error(data.error || 'Failed to save order');
                    showStatus('appsStatus', 'Saved order for ' + data.count + ' apps.', false);
                  } catch (err) {
                    showStatus('appsStatus', err.message, true);
                  }
                }

                async function renameApp(app) {
                  const next = window.prompt('Custom name (leave blank to reset):', app.customName || app.label);
                  if (next === null) return;
                  try {
                    const trimmed = next.trim();
                    const res = await fetch('/api/apps/customize', {
                      method: 'POST',
                      headers: { 'Content-Type': 'application/json' },
                      body: JSON.stringify({ key: app.key, name: trimmed || null }),
                    });
                    const data = await res.json();
                    if (!res.ok) throw new Error(data.error || 'Rename failed');
                    app.customName = trimmed || null;
                    app.displayName = trimmed || app.label;
                    renderApps();
                    showStatus('appsStatus', 'Updated name for ' + app.displayName + '.', false);
                  } catch (err) {
                    showStatus('appsStatus', err.message, true);
                  }
                }

                async function toggleFlag(app, field, value) {
                  try {
                    const payload = { key: app.key };
                    payload[field] = value;
                    const res = await fetch('/api/apps/customize', {
                      method: 'POST',
                      headers: { 'Content-Type': 'application/json' },
                      body: JSON.stringify(payload),
                    });
                    const data = await res.json();
                    if (!res.ok) throw new Error(data.error || 'Update failed');
                    app[field] = value;
                    renderApps();
                    showStatus('appsStatus', 'Updated ' + app.displayName + '.', false);
                  } catch (err) {
                    showStatus('appsStatus', err.message, true);
                  }
                }

                document.getElementById('appFilter').addEventListener('input', renderApps);
                document.getElementById('saveOrderBtn').addEventListener('click', saveOrder);
                document.getElementById('refreshBtn').addEventListener('click', loadApps);

                const wallpaperInput = document.getElementById('wallpaperFile');
                const preview = document.getElementById('wallpaperPreview');
                let selectedWallpaperDataUrl = null;
                wallpaperInput.addEventListener('change', () => {
                  const file = wallpaperInput.files[0];
                  selectedWallpaperDataUrl = null;
                  if (!file) { preview.style.display = 'none'; return; }
                  const reader = new FileReader();
                  reader.onload = () => {
                    selectedWallpaperDataUrl = reader.result;
                    preview.src = selectedWallpaperDataUrl;
                    preview.style.display = 'block';
                  };
                  reader.readAsDataURL(file);
                });

                document.getElementById('uploadWallpaperBtn').addEventListener('click', async () => {
                  const file = wallpaperInput.files[0];
                  if (!file || !selectedWallpaperDataUrl) {
                    showStatus('wallpaperStatus', 'Choose an image file first.', true);
                    return;
                  }
                  try {
                    const base64 = String(selectedWallpaperDataUrl).split(',')[1] || '';
                    const res = await fetch('/api/wallpaper', {
                      method: 'POST',
                      headers: { 'Content-Type': 'application/json' },
                      body: JSON.stringify({ filename: file.name, base64 }),
                    });
                    const data = await res.json();
                    if (!res.ok) throw new Error(data.error || 'Upload failed');
                    showStatus('wallpaperStatus', 'Wallpaper applied (' + data.uri + ').', false);
                  } catch (err) {
                    showStatus('wallpaperStatus', err.message, true);
                  }
                });

                document.getElementById('downloadBackupBtn').addEventListener('click', () => {
                  window.location.href = '/api/backup';
                });

                document.getElementById('restoreBackupBtn').addEventListener('click', async () => {
                  const file = document.getElementById('backupFile').files[0];
                  if (!file) {
                    showStatus('backupStatus', 'Choose a backup JSON file first.', true);
                    return;
                  }
                  try {
                    const text = await file.text();
                    const res = await fetch('/api/backup', {
                      method: 'POST',
                      headers: { 'Content-Type': 'application/json' },
                      body: text,
                    });
                    const data = await res.json();
                    if (!res.ok) throw new Error(data.error || 'Restore failed');
                    showStatus(
                      'backupStatus',
                      'Restored ' + data.restoredSections + ' sections (skipped ' + data.skippedItems + ' items).',
                      false,
                    );
                    loadApps();
                  } catch (err) {
                    showStatus('backupStatus', err.message, true);
                  }
                });

                loadApps();
              </script>
            </body>
            </html>
        """.trimIndent()
    }
}
