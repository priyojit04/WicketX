package com.example

object AppVersionInfo {
  val currentVersion: String
    get() = BuildConfig.APP_VERSION.ifBlank { BuildConfig.VERSION_NAME }

  val currentVersionCode: Int
    get() = BuildConfig.VERSION_CODE

  private val SEMVER_REGEX = Regex("""^(\d+)\.(\d+)\.(\d+)(?:-([0-9A-Za-z.-]+))?$""")

  fun computeVersionCode(version: String): Int {
    val match = SEMVER_REGEX.matchEntire(normalizeVersion(version)) ?: return 1
    val major = match.groupValues[1].toIntOrNull() ?: 1
    val minor = match.groupValues[2].toIntOrNull() ?: 0
    val patch = match.groupValues[3].toIntOrNull() ?: 0
    return maxOf(1, major * 10000 + minor * 100 + patch)
  }

  fun normalizeVersion(version: String): String =
    version.trim().removePrefix("v").removePrefix("V").trim()

  fun isValidSemanticVersion(version: String): Boolean =
    SEMVER_REGEX.matches(normalizeVersion(version))

  fun parseVersionFromPackageJson(rawJson: String): String? {
    val match = Regex(""""version"\s*:\s*"([^"]+)"""").find(rawJson) ?: return null
    val candidate = normalizeVersion(match.groupValues.getOrNull(1).orEmpty())
    return candidate.takeIf { isValidSemanticVersion(it) }
  }

  /**
   * Compares two semantic version strings. Returns >0 if [versionA] > [versionB],
   * <0 if [versionA] < [versionB], or 0 if equal.
   */
  fun compareSemanticVersions(versionA: String, versionB: String): Int {
    val matchA = SEMVER_REGEX.matchEntire(normalizeVersion(versionA)) ?: return 0
    val matchB = SEMVER_REGEX.matchEntire(normalizeVersion(versionB)) ?: return 0

    for (index in 1..3) {
      val partA = matchA.groupValues[index].toIntOrNull() ?: 0
      val partB = matchB.groupValues[index].toIntOrNull() ?: 0
      if (partA != partB) return partA.compareTo(partB)
    }

    val preA = matchA.groupValues[4]
    val preB = matchB.groupValues[4]
    return when {
      preA.isEmpty() && preB.isEmpty() -> 0
      preA.isEmpty() -> 1
      preB.isEmpty() -> -1
      else -> preA.compareTo(preB)
    }
  }

  fun isUpdateAvailable(currentVersion: String, latestVersion: String): Boolean {
    val cleanCurrent = normalizeVersion(currentVersion)
    val cleanLatest = normalizeVersion(latestVersion)
    if (!isValidSemanticVersion(cleanCurrent) || !isValidSemanticVersion(cleanLatest)) {
      return false
    }
    return compareSemanticVersions(cleanLatest, cleanCurrent) > 0
  }
}
