package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AccessRole
import com.example.data.model.SubscriptionBadge
import com.example.data.model.SubscriptionCatalog
import com.example.data.model.SubscriptionPlanId
import com.example.data.model.SubscriptionStatusKey
import com.example.data.model.SubscriptionStatusSummary
import com.example.data.model.UserAccount
import com.example.data.update.AppUpdatePreferences
import com.example.data.update.AppUpdateRepository
import com.example.data.update.AppUpdateState
import com.example.ui.screens.AppUpdateDialog
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WicketXMoreMenuSheet
import com.example.ui.theme.WicketXTheme
import com.example.ui.viewmodel.WicketXUserDashboard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AppUpdateSystemTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private fun sampleDashboard(): WicketXUserDashboard {
    val freePlan = SubscriptionCatalog.findPlan(SubscriptionPlanId.FREE)
    return WicketXUserDashboard(
      accessRole = AccessRole.USER,
      account = UserAccount(userId = "user-update-1", fullName = "Rohan Das"),
      statusSummary =
        SubscriptionStatusSummary(
          planId = SubscriptionPlanId.FREE,
          planName = freePlan.name,
          badge = SubscriptionBadge("FREE", "free"),
          statusKey = SubscriptionStatusKey.NONE,
          statusMessage = "Free Plan",
          priceDisplay = freePlan.priceDisplay,
          startedAtMs = 0L,
          expiresAtMs = 0L,
          cancelAtPeriodEnd = false,
          unlockedFeatures = emptyList(),
          demoMode = true,
          activeSubscriptionDocId = null,
        ),
    )
  }

  @Test
  fun semanticVersionComparisonHandlesPrefixesAndUpdates() {
    assertEquals("1.3.0", AppVersionInfo.normalizeVersion(" v1.3.0 "))
    assertEquals("2.0.1", AppVersionInfo.normalizeVersion("V2.0.1"))
    assertTrue(AppVersionInfo.compareSemanticVersions("1.3.0", "1.2.0") > 0)
    assertTrue(AppVersionInfo.compareSemanticVersions("2.0.0", "1.9.9") > 0)
    assertTrue(AppVersionInfo.compareSemanticVersions("1.2.1", "1.2.0") > 0)
    assertEquals(0, AppVersionInfo.compareSemanticVersions("v1.2.0", "1.2.0"))
    assertTrue(AppVersionInfo.compareSemanticVersions("1.2.0-beta.1", "1.2.0") < 0)

    assertTrue(AppVersionInfo.isUpdateAvailable("1.2.0", "v1.3.0"))
    assertFalse(AppVersionInfo.isUpdateAvailable("1.2.0", "1.2.0"))
    assertFalse(AppVersionInfo.isUpdateAvailable("1.3.0", "1.2.0"))
    assertFalse(AppVersionInfo.isUpdateAvailable("1.2.0", "invalid-tag"))

    assertEquals(BuildConfig.VERSION_CODE, AppVersionInfo.currentVersionCode)
    assertEquals(
      AppVersionInfo.computeVersionCode(AppVersionInfo.currentVersion),
      AppVersionInfo.currentVersionCode,
    )
    assertTrue(AppVersionInfo.computeVersionCode("1.2.4") > AppVersionInfo.computeVersionCode("1.2.3"))
  }

  @Test
  fun parseGitHubReleaseJsonDetectsApkAssetAndReleaseNotes() {
    val releaseJson =
      """
      {
        "tag_name": "v1.4.0",
        "name": "WicketX v1.4.0 - Live Sync Boost",
        "html_url": "https://github.com/priyojit04/WicketX/releases/tag/v1.4.0",
        "published_at": "2026-12-10T10:00:00Z",
        "body": "- Faster live scorecard\n- Improved notifications",
        "assets": [
          {
            "name": "WicketX-debug.apk",
            "browser_download_url": "https://github.com/priyojit04/WicketX/releases/download/v1.4.0/WicketX-debug.apk"
          },
          {
            "name": "wicketx-1.4.0-release.apk",
            "browser_download_url": "https://github.com/priyojit04/WicketX/releases/download/v1.4.0/wicketx-1.4.0-release.apk"
          }
        ]
      }
      """.trimIndent()

    val state = AppUpdateRepository.parseGitHubReleaseJson(releaseJson, currentVersion = "1.2.0")
    assertTrue(state is AppUpdateState.UpdateAvailable)
    val available = state as AppUpdateState.UpdateAvailable
    assertEquals("1.2.0", available.currentVersion)
    assertEquals("1.4.0", available.latestVersion)
    assertEquals("WicketX v1.4.0 - Live Sync Boost", available.releaseTitle)
    assertEquals(
      "https://github.com/priyojit04/WicketX/releases/download/v1.4.0/wicketx-1.4.0-release.apk",
      available.downloadUrl,
    )
    assertEquals("https://github.com/priyojit04/WicketX/releases/tag/v1.4.0", available.releaseUrl)
  }

  @Test
  fun parseGitHubReleaseJsonHandlesUpToDateAndNoApkAssets() {
    val noApkJson =
      """
      {
        "tag_name": "v1.3.0",
        "html_url": "https://github.com/priyojit04/WicketX/releases/tag/v1.3.0",
        "assets": []
      }
      """.trimIndent()

    val available = AppUpdateRepository.parseGitHubReleaseJson(noApkJson, currentVersion = "1.2.0") as AppUpdateState.UpdateAvailable
    assertNull(available.downloadUrl)
    assertEquals("https://github.com/priyojit04/WicketX/releases/tag/v1.3.0", available.releaseUrl)

    val upToDate = AppUpdateRepository.parseGitHubReleaseJson(noApkJson, currentVersion = "1.3.0")
    assertTrue(upToDate is AppUpdateState.UpToDate)

    val invalidTag = AppUpdateRepository.parseGitHubReleaseJson("""{"tag_name":"nightly"}""", currentVersion = "1.2.0")
    assertTrue(invalidTag is AppUpdateState.Error)
  }

  @Test
  fun parsePackageJsonUpdateDetectsAvailableAndUpToDate() {
    val newer = AppUpdateRepository.parsePackageJsonUpdate("""{"name":"wicketx","version":"1.5.0"}""", currentVersion = "1.2.0")
    assertTrue(newer is AppUpdateState.UpdateAvailable)
    assertEquals("1.5.0", (newer as AppUpdateState.UpdateAvailable).latestVersion)

    val same = AppUpdateRepository.parsePackageJsonUpdate("""{"name":"wicketx","version":"1.2.0"}""", currentVersion = "1.2.0")
    assertTrue(same is AppUpdateState.UpToDate)
  }

  @Test
  fun appUpdatePreferencesPersistsAutoCheckAndDismissedVersion() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = AppUpdatePreferences(context)
    assertTrue(prefs.settingsState.value.autoCheckOnLaunch)

    prefs.setAutoCheckOnLaunch(false)
    prefs.dismissVersion("v1.4.0")
    prefs.recordCheckedNow(123456L)

    val reloaded = AppUpdatePreferences(context)
    assertFalse(reloaded.settingsState.value.autoCheckOnLaunch)
    assertEquals("1.4.0", reloaded.settingsState.value.dismissedVersion)
    assertEquals(123456L, reloaded.settingsState.value.lastCheckedAtMs)
  }

  @Test
  fun settingsScreenAppUpdatesCardTriggersCheckAndDownloadCallbacks() {
    var checkClicked = false
    var autoToggledValue: Boolean? = null
    var openedUrl = ""
    var releasesClicked = false

    val available =
      AppUpdateState.UpdateAvailable(
        currentVersion = "1.2.0",
        latestVersion = "1.4.0",
        releaseTitle = "WicketX v1.4.0",
        releaseNotes = "Faster live scores and dark mode polish.",
        releaseUrl = "https://github.com/priyojit04/WicketX/releases/tag/v1.4.0",
        downloadUrl = "https://github.com/priyojit04/WicketX/releases/download/v1.4.0/wicketx.apk",
        publishedAt = null,
        sourceLabel = "GitHub Releases",
      )

    composeTestRule.setContent {
      WicketXTheme {
        SettingsScreen(
          dashboard = sampleDashboard(),
          canPostNotifications = true,
          onUpdateCustomAlerts = { _, _, _ -> },
          onEditFavoriteTeams = {},
          onUnpinMatch = {},
          onEditAccountName = {},
          onOpenUpgradePlans = {},
          onReplayOnboarding = {},
          onRequestSignIn = {},
          onSignOut = {},
          onBack = {},
          updateState = available,
          autoCheckUpdatesOnLaunch = true,
          lastUpdateCheckAtMs = 1_700_000_000_000L,
          onToggleAutoCheckUpdates = { autoToggledValue = it },
          onCheckForUpdates = { checkClicked = true },
          onOpenUpdateUrl = { openedUrl = it },
          onOpenReleasesOrStore = { releasesClicked = true },
        )
      }
    }

    composeTestRule.onNodeWithTag("settings_app_updates_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("settings_update_status_badge").performScrollTo().assertTextEquals("UPDATE v1.4.0")
    composeTestRule.onNodeWithTag("settings_download_update_button").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("settings_auto_update_switch").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("settings_check_updates_button").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("settings_open_releases_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    assertEquals("https://github.com/priyojit04/WicketX/releases/download/v1.4.0/wicketx.apk", openedUrl)
    assertEquals(false, autoToggledValue)
    assertTrue(checkClicked)
    assertTrue(releasesClicked)
  }

  @Test
  fun appUpdateDialogDisplaysVersionDiffAndFiresButtons() {
    var updatedUrl = ""
    var releaseUrl = ""
    var dismissed = false

    val available =
      AppUpdateState.UpdateAvailable(
        currentVersion = "1.2.0",
        latestVersion = "1.5.0",
        releaseTitle = "WicketX v1.5.0",
        releaseNotes = "New ball-by-ball timeline.",
        releaseUrl = "https://github.com/priyojit04/WicketX/releases/tag/v1.5.0",
        downloadUrl = "https://github.com/priyojit04/WicketX/releases/download/v1.5.0/wicketx.apk",
        publishedAt = null,
        sourceLabel = "GitHub Releases",
      )

    composeTestRule.setContent {
      WicketXTheme {
        AppUpdateDialog(
          updateState = available,
          onUpdateNow = { updatedUrl = it },
          onViewRelease = { releaseUrl = it },
          onDismiss = { dismissed = true },
        )
      }
    }

    composeTestRule.onNodeWithTag("app_update_dialog").assertIsDisplayed()
    composeTestRule.onNodeWithTag("app_update_version_diff").assertTextEquals("v1.2.0 → v1.5.0")
    composeTestRule.onNodeWithTag("app_update_now_button").performClick()
    composeTestRule.onNodeWithTag("app_update_release_notes_button").performClick()
    composeTestRule.onNodeWithTag("app_update_later_button").performClick()
    composeTestRule.waitForIdle()

    assertEquals("https://github.com/priyojit04/WicketX/releases/download/v1.5.0/wicketx.apk", updatedUrl)
    assertEquals("https://github.com/priyojit04/WicketX/releases/tag/v1.5.0", releaseUrl)
    assertTrue(dismissed)
  }

  @Test
  fun moreMenuSheetShowsUpdatePillWithoutAlteringVersionText() {
    var badgeClicked = false
    composeTestRule.setContent {
      WicketXTheme {
        WicketXMoreMenuSheet(
          visible = true,
          userDisplayName = "Rohan Das",
          isGuest = false,
          badge = SubscriptionBadge("FREE", "free"),
          availableUpdateVersion = "1.4.0",
          onUpdateBadgeClick = { badgeClicked = true },
          onOptionClick = {},
          onDismiss = {},
        )
      }
    }

    composeTestRule
      .onNodeWithTag("more_menu_version_text")
      .assertIsDisplayed()
      .assertTextEquals("Version ${AppVersionInfo.currentVersion}")
    composeTestRule
      .onNodeWithTag("more_menu_update_badge")
      .assertIsDisplayed()
      .performClick()
    composeTestRule.waitForIdle()
    assertTrue(badgeClicked)
  }
}
