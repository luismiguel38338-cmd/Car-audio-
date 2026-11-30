package com.caraudiodsp.data

import com.caraudiodsp.model.AppUpdateCheckState
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

/**
 * Verificador oficial de nuevas versiones vía GitHub Releases API pública.
 * Abre la descarga en el navegador sin requerir permisos restringidos (REQUEST_INSTALL_PACKAGES).
 */
object GitHubReleaseUpdateChecker {
    const val RELEASES_API_URL = "https://api.github.com/repos/luismiguel38338-cmd/Car-audio-/releases/latest"
    const val RELEASES_WEB_URL = "https://github.com/luismiguel38338-cmd/Car-audio-/releases"

    fun fetchLatestRelease(currentVersion: String = "6.7.0"): AppUpdateCheckState {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(RELEASES_API_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "CarAudioDSPPro/$currentVersion")
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.use { input ->
                BufferedReader(InputStreamReader(input)).readText()
            }.orEmpty()

            if (code in 200..299 && body.isNotBlank()) {
                parseReleaseJson(body, currentVersion)
            } else {
                AppUpdateCheckState(
                    isChecking = false,
                    currentVersion = currentVersion,
                    releaseUrl = RELEASES_WEB_URL,
                    statusMessage = "No se pudo consultar GitHub Releases (HTTP $code).",
                    errorMessage = "HTTP $code",
                    checkedAtMs = System.currentTimeMillis()
                )
            }
        } catch (t: Throwable) {
            AppUpdateCheckState(
                isChecking = false,
                currentVersion = currentVersion,
                releaseUrl = RELEASES_WEB_URL,
                statusMessage = "Sin conexión para comprobar actualizaciones.",
                errorMessage = t.localizedMessage ?: "Error de red",
                checkedAtMs = System.currentTimeMillis()
            )
        } finally {
            try {
                conn?.disconnect()
            } catch (_: Throwable) {}
        }
    }

    fun parseReleaseJson(json: String, currentVersion: String = "6.7.0"): AppUpdateCheckState {
        return try {
            val obj = JSONObject(json)
            val rawTag = obj.optString("tag_name", "").trim()
            val cleanLatest = rawTag.removePrefix("v").removePrefix("V").trim()
            val htmlUrl = obj.optString("html_url", RELEASES_WEB_URL).ifBlank { RELEASES_WEB_URL }
            val notes = obj.optString("body", "").takeIf { it.isNotBlank() }

            var apkUrl: String? = null
            val assets = obj.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name", "")
                    val dl = asset.optString("browser_download_url", "")
                    if (name.endsWith(".apk", ignoreCase = true) && dl.startsWith("https://")) {
                        apkUrl = dl
                        break
                    }
                }
            }

            val isNewer = isNewerVersion(cleanLatest, currentVersion)
            val msg = when {
                cleanLatest.isBlank() -> "No se encontraron lanzamientos publicados aún en GitHub Releases."
                isNewer -> "Nueva versión disponible: v$cleanLatest (actual v$currentVersion)."
                else -> "Tienes la última versión disponible (v$currentVersion)."
            }

            AppUpdateCheckState(
                isChecking = false,
                currentVersion = currentVersion,
                latestVersion = cleanLatest.ifBlank { null },
                updateAvailable = isNewer,
                releaseNotes = notes,
                releaseUrl = htmlUrl,
                apkDownloadUrl = apkUrl,
                statusMessage = msg,
                errorMessage = null,
                checkedAtMs = System.currentTimeMillis()
            )
        } catch (t: Throwable) {
            AppUpdateCheckState(
                isChecking = false,
                currentVersion = currentVersion,
                releaseUrl = RELEASES_WEB_URL,
                statusMessage = "Respuesta de GitHub Releases no válida.",
                errorMessage = t.localizedMessage ?: "Error al analizar JSON",
                checkedAtMs = System.currentTimeMillis()
            )
        }
    }

    fun isNewerVersion(latestRaw: String, currentRaw: String): Boolean {
        val latestParts = parseSemverParts(latestRaw)
        val currentParts = parseSemverParts(currentRaw)
        if (latestParts.isEmpty() || currentParts.isEmpty()) return false
        val maxLen = maxOf(latestParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val l = latestParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (l > c) return true
            if (l < c) return false
        }
        return false
    }

    private fun parseSemverParts(raw: String): List<Int> {
        val cleaned = raw.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore("-")
            .substringBefore("+")
        if (cleaned.isBlank()) return emptyList()
        return cleaned.split(".").map { segment ->
            segment.filter { it.isDigit() }.toIntOrNull() ?: 0
        }
    }
}
