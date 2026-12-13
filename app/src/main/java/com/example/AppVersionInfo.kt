package com.example

object AppVersionInfo {
  val currentVersion: String
    get() = BuildConfig.APP_VERSION.ifBlank { BuildConfig.VERSION_NAME }

  private val SEMVER_REGEX = Regex("""^\d+\.\d+\.\d+(-[0-9A-Za-z.-]+)?$""")

  fun isValidSemanticVersion(version: String): Boolean =
    SEMVER_REGEX.matches(version.trim())

  fun parseVersionFromPackageJson(rawJson: String): String? {
    val match = Regex(""""version"\s*:\s*"([^"]+)"""").find(rawJson) ?: return null
    val candidate = match.groupValues.getOrNull(1)?.trim().orEmpty()
    return candidate.takeIf { isValidSemanticVersion(it) }
  }
}
