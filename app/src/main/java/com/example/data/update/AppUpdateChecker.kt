package com.example.data.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.AppVersionInfo
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

sealed interface AppUpdateState {
  data object Idle : AppUpdateState

  data object Checking : AppUpdateState

  data class UpToDate(
    val currentVersion: String,
    val latestVersion: String,
    val checkedAtMs: Long,
    val sourceLabel: String,
  ) : AppUpdateState

  data class UpdateAvailable(
    val currentVersion: String,
    val latestVersion: String,
    val releaseTitle: String,
    val releaseNotes: String,
    val releaseUrl: String,
    val downloadUrl: String?,
    val publishedAt: String?,
    val sourceLabel: String,
  ) : AppUpdateState

  data class Error(
    val message: String,
  ) : AppUpdateState
}

data class AppUpdateSettingsState(
  val autoCheckOnLaunch: Boolean = true,
  val dismissedVersion: String = "",
  val lastCheckedAtMs: Long = 0L,
)

class AppUpdatePreferences(context: Context) {
  private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
  private val _settingsState = MutableStateFlow(readState())
  val settingsState: StateFlow<AppUpdateSettingsState> = _settingsState.asStateFlow()

  private fun readState(): AppUpdateSettingsState =
    AppUpdateSettingsState(
      autoCheckOnLaunch = prefs.getBoolean(KEY_AUTO_CHECK, true),
      dismissedVersion = prefs.getString(KEY_DISMISSED_VERSION, "") ?: "",
      lastCheckedAtMs = prefs.getLong(KEY_LAST_CHECKED_MS, 0L),
    )

  fun setAutoCheckOnLaunch(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_AUTO_CHECK, enabled).apply()
    _settingsState.value = readState()
  }

  fun dismissVersion(version: String) {
    val clean = AppVersionInfo.normalizeVersion(version)
    prefs.edit().putString(KEY_DISMISSED_VERSION, clean).apply()
    _settingsState.value = readState()
  }

  fun recordCheckedNow(timestampMs: Long = System.currentTimeMillis()) {
    prefs.edit().putLong(KEY_LAST_CHECKED_MS, timestampMs).apply()
    _settingsState.value = readState()
  }

  companion object {
    private const val PREFS_NAME = "wicketx_app_update_prefs"
    private const val KEY_AUTO_CHECK = "auto_check_on_launch"
    private const val KEY_DISMISSED_VERSION = "dismissed_version"
    private const val KEY_LAST_CHECKED_MS = "last_checked_at_ms"
  }
}

object AppUpdateRepository {
  const val GITHUB_RELEASES_API = "https://api.github.com/repos/priyojit04/WicketX/releases/latest"
  const val GITHUB_PACKAGE_JSON_RAW = "https://raw.githubusercontent.com/priyojit04/WicketX/main/package.json"
  const val GITHUB_RELEASES_PAGE = "https://github.com/priyojit04/WicketX/releases"

  suspend fun checkForUpdate(
    currentVersion: String = AppVersionInfo.currentVersion,
  ): AppUpdateState =
    withContext(Dispatchers.IO) {
      val cleanCurrent = AppVersionInfo.normalizeVersion(currentVersion)
      try {
        val releaseResponse = fetchUrl(GITHUB_RELEASES_API, acceptHeader = "application/vnd.github+json", userAgent = "WicketX-Android/$cleanCurrent")
        when (releaseResponse.code) {
          in 200..299 -> parseGitHubReleaseJson(releaseResponse.body, cleanCurrent)
          404 -> {
            // Repository has no published GitHub Release tag yet; fall back to package.json version on main
            val pkgResponse = fetchUrl(GITHUB_PACKAGE_JSON_RAW, acceptHeader = "application/json", userAgent = "WicketX-Android/$cleanCurrent")
            if (pkgResponse.code in 200..299) {
              parsePackageJsonUpdate(pkgResponse.body, cleanCurrent)
            } else {
              AppUpdateState.Error("Unable to check for updates (HTTP ${pkgResponse.code}).")
            }
          }
          403, 429 -> {
            // Rate-limited on GitHub REST API; fall back to raw.githubusercontent.com
            val pkgResponse = fetchUrl(GITHUB_PACKAGE_JSON_RAW, acceptHeader = "application/json", userAgent = "WicketX-Android/$cleanCurrent")
            if (pkgResponse.code in 200..299) {
              parsePackageJsonUpdate(pkgResponse.body, cleanCurrent)
            } else {
              AppUpdateState.Error("Update server temporarily busy. Please try again shortly.")
            }
          }
          else -> AppUpdateState.Error("Update check failed (HTTP ${releaseResponse.code}).")
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        AppUpdateState.Error(e.localizedMessage ?: "Unable to reach update server. Check your internet connection.")
      }
    }

  fun parseGitHubReleaseJson(
    rawJson: String,
    currentVersion: String = AppVersionInfo.currentVersion,
    checkedAtMs: Long = System.currentTimeMillis(),
  ): AppUpdateState {
    val json = JSONObject(rawJson)
    val rawTag = json.optString("tag_name", "").ifBlank { json.optString("name", "") }
    val latestVersion = AppVersionInfo.normalizeVersion(rawTag)
    val cleanCurrent = AppVersionInfo.normalizeVersion(currentVersion)
    if (!AppVersionInfo.isValidSemanticVersion(latestVersion)) {
      return AppUpdateState.Error("Latest release tag '$rawTag' is not a valid version.")
    }

    val htmlUrl = json.optString("html_url", "").ifBlank { GITHUB_RELEASES_PAGE }
    val releaseTitle = json.optString("name", "").ifBlank { "WicketX v$latestVersion" }
    val releaseNotes = json.optString("body", "").trim()
    val publishedAt = json.optString("published_at", "").takeIf { it.isNotBlank() }

    val assets = json.optJSONArray("assets")
    var apkDownloadUrl: String? = null
    if (assets != null) {
      var fallbackApkUrl: String? = null
      for (i in 0 until assets.length()) {
        val asset = assets.optJSONObject(i) ?: continue
        val assetName = asset.optString("name", "")
        val download = asset.optString("browser_download_url", "")
        if (assetName.endsWith(".apk", ignoreCase = true) && download.startsWith("https://")) {
          if (assetName.contains("release", ignoreCase = true)) {
            apkDownloadUrl = download
            break
          }
          if (fallbackApkUrl == null) {
            fallbackApkUrl = download
          }
        }
      }
      if (apkDownloadUrl == null) {
        apkDownloadUrl = fallbackApkUrl
      }
    }

    return if (AppVersionInfo.isUpdateAvailable(cleanCurrent, latestVersion)) {
      AppUpdateState.UpdateAvailable(
        currentVersion = cleanCurrent,
        latestVersion = latestVersion,
        releaseTitle = releaseTitle,
        releaseNotes = releaseNotes.ifEmpty { "Includes the latest WicketX features, live scoring improvements, and bug fixes." },
        releaseUrl = htmlUrl,
        downloadUrl = apkDownloadUrl,
        publishedAt = publishedAt,
        sourceLabel = "GitHub Releases",
      )
    } else {
      AppUpdateState.UpToDate(
        currentVersion = cleanCurrent,
        latestVersion = latestVersion,
        checkedAtMs = checkedAtMs,
        sourceLabel = "GitHub Releases",
      )
    }
  }

  fun parsePackageJsonUpdate(
    rawJson: String,
    currentVersion: String = AppVersionInfo.currentVersion,
    checkedAtMs: Long = System.currentTimeMillis(),
  ): AppUpdateState {
    val cleanCurrent = AppVersionInfo.normalizeVersion(currentVersion)
    val latestVersion = AppVersionInfo.parseVersionFromPackageJson(rawJson)
      ?: return AppUpdateState.Error("Could not parse latest version metadata.")

    return if (AppVersionInfo.isUpdateAvailable(cleanCurrent, latestVersion)) {
      AppUpdateState.UpdateAvailable(
        currentVersion = cleanCurrent,
        latestVersion = latestVersion,
        releaseTitle = "WicketX v$latestVersion",
        releaseNotes = "A newer version (v$latestVersion) of WicketX is available.",
        releaseUrl = GITHUB_RELEASES_PAGE,
        downloadUrl = null,
        publishedAt = null,
        sourceLabel = "WicketX Release Feed",
      )
    } else {
      AppUpdateState.UpToDate(
        currentVersion = cleanCurrent,
        latestVersion = latestVersion,
        checkedAtMs = checkedAtMs,
        sourceLabel = "WicketX Release Feed",
      )
    }
  }

  fun openExternalUrl(context: Context, url: String): Boolean {
    val safeUrl = url.trim().takeIf { it.startsWith("https://") || it.startsWith("market://") } ?: return false
    return runCatching {
      val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      context.startActivity(intent)
      true
    }.getOrDefault(false)
  }

  fun openStoreOrReleasesPage(context: Context): Boolean {
    val marketUri = Uri.parse("market://details?id=${context.packageName}")
    val openedPlayStore =
      runCatching {
        val playIntent =
          Intent(Intent.ACTION_VIEW, marketUri)
            .setPackage("com.android.vending")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(playIntent)
        true
      }.getOrDefault(false)
    if (openedPlayStore) return true
    return openExternalUrl(context, GITHUB_RELEASES_PAGE)
  }

  private data class HttpResult(val code: Int, val body: String)

  private fun fetchUrl(urlString: String, acceptHeader: String, userAgent: String): HttpResult {
    val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
      requestMethod = "GET"
      connectTimeout = 8000
      readTimeout = 8000
      setRequestProperty("Accept", acceptHeader)
      setRequestProperty("User-Agent", userAgent)
    }
    return try {
      val code = conn.responseCode
      val stream = if (code in 200..299) conn.inputStream else conn.errorStream
      val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
      HttpResult(code, body)
    } finally {
      conn.disconnect()
    }
  }
}
