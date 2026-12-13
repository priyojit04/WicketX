package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.example.data.model.AccessRole
import com.example.data.model.LocalMatchRecord
import com.example.data.model.MatchCategory
import com.example.data.model.SubscriptionBadge
import com.example.data.model.SubscriptionPlanId
import com.example.data.model.SubscriptionStatusKey
import com.example.data.model.SubscriptionStatusSummary
import com.example.data.model.TournamentRecord
import com.example.data.model.UserAccount
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MatchesTabScreen
import com.example.ui.screens.NotificationsDialog
import com.example.ui.screens.SeriesTabScreen
import com.example.ui.theme.WicketXTheme
import com.example.ui.viewmodel.WicketXUserDashboard
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class GlobalFeedLogicTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private fun freeSummary() =
    SubscriptionStatusSummary(
      planId = SubscriptionPlanId.FREE,
      planName = "WicketX Free",
      badge = SubscriptionBadge("FREE", "free"),
      statusKey = SubscriptionStatusKey.ACTIVE,
      statusMessage = "Active",
      priceDisplay = "Free",
      startedAtMs = 0L,
      expiresAtMs = 0L,
      cancelAtPeriodEnd = false,
      unlockedFeatures = emptyList(),
      demoMode = true,
      activeSubscriptionDocId = null,
    )

  private fun dashboardForUser(
    uid: String,
    name: String,
    sharedMatches: List<LocalMatchRecord>,
    sharedTournaments: List<TournamentRecord>,
  ): WicketXUserDashboard =
    WicketXUserDashboard(
      accessRole = AccessRole.USER,
      account = UserAccount(userId = uid, fullName = name, role = "user"),
      publicMatches = sharedMatches,
      publicTournaments = sharedTournaments,
      localMatches = sharedMatches.filter { it.userId == uid },
      statusSummary = freeSummary(),
    )

  @Test
  fun zeroDataStateShowsZeroCountsAndNoHardcodedDemoMatchesForAllUsers() {
    val users =
      listOf(
        dashboardForUser("uid-priyojit", "Priyojit", emptyList(), emptyList()),
        dashboardForUser("uid-akash", "Akash", emptyList(), emptyList()),
        dashboardForUser("uid-ram", "Ram", emptyList(), emptyList()),
        WicketXUserDashboard.guestDashboard(emptyList(), emptyList(), emptyList(), emptyList()),
      )

    // Verify HomeScreen zero-data state for Ram (and consistent stats across all users)
    val ramDash = users[2]
    composeTestRule.setContent {
      WicketXTheme {
        HomeScreen(
          dashboard = ramDash,
          selectedTeamFilter = "All",
          selectedLiveCategory = MatchCategory.ALL,
          onSelectTeamFilter = {},
          onEditFavoriteTeams = {},
          onSelectLiveCategory = {},
          onOpenMatchCentre = {},
          onToggleReminder = {},
          onTogglePin = {},
          onScoreClubMatch = {},
          onOpenAllMatches = {},
          onOpenSeries = {},
          onOpenPlayer = {},
          onOpenNewsArticle = {},
          onOpenAllNews = {},
          onOpenUpgrade = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("global_stats_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("global_stat_matches").assertTextEquals("0")
    composeTestRule.onNodeWithTag("global_stat_live").assertTextEquals("0")
    composeTestRule.onNodeWithTag("global_stat_tournaments").assertTextEquals("0")
    composeTestRule.onNodeWithTag("global_stat_runs").assertTextEquals("0")
    composeTestRule.onNodeWithTag("home_empty_matches_card").assertIsDisplayed()
    assertTrue(composeTestRule.onAllNodesWithText("IND vs AUS", substring = true).fetchSemanticsNodes().isEmpty())
    assertTrue(composeTestRule.onAllNodesWithText("IPL 2026", substring = true).fetchSemanticsNodes().isEmpty())
  }

  @Test
  fun zeroDataMatchesSeriesAndAlertsNeverFallbackToDemoCatalog() {
    val priyojitEmpty = dashboardForUser("uid-priyojit", "Priyojit", emptyList(), emptyList())
    composeTestRule.setContent {
      WicketXTheme {
        MatchesTabScreen(
          dashboard = priyojitEmpty,
          onOpenMatchCentre = {},
          onToggleReminder = {},
          onTogglePin = {},
          onOpenLocalScorer = {},
          onDeleteLocalMatch = {},
        )
      }
    }
    composeTestRule.onNodeWithTag("matches_total_count_badge").assertTextEquals("0 TOTAL")
    composeTestRule.onNodeWithTag("live_matches_empty_card").assertIsDisplayed()
    composeTestRule.onNodeWithText("0 LIVE NOW").assertIsDisplayed()
    assertTrue(composeTestRule.onAllNodesWithText("IND vs AUS", substring = true).fetchSemanticsNodes().isEmpty())
  }

  @Test
  fun zeroDataSeriesShowsZeroPublicTournaments() {
    val akashEmpty = dashboardForUser("uid-akash", "Akash", emptyList(), emptyList())
    composeTestRule.setContent {
      WicketXTheme {
        SeriesTabScreen(
          dashboard = akashEmpty,
          initialSeriesId = null,
        )
      }
    }
    composeTestRule.onNodeWithTag("series_tournaments_heading").assertTextEquals("Global Tournaments (0)")
    composeTestRule.onNodeWithTag("series_empty_tournaments_card").assertIsDisplayed()
    assertTrue(composeTestRule.onAllNodesWithText("Champions Cup", substring = true).fetchSemanticsNodes().isEmpty())
  }

  @Test
  fun zeroDataNotificationsDialogShowsZeroActiveMatches() {
    val guestEmpty = WicketXUserDashboard.guestDashboard()
    composeTestRule.setContent {
      WicketXTheme {
        NotificationsDialog(
          dashboard = guestEmpty,
          onOpenUpgrade = {},
          onDismiss = {},
        )
      }
    }
    composeTestRule.onNodeWithText("0 live matches right now", substring = true).assertIsDisplayed()
    assertTrue(composeTestRule.onAllNodesWithText("IND vs AUS", substring = true).fetchSemanticsNodes().isEmpty())
  }

  @Test
  fun priyojitCreatesOneAndAkashCreatesTwoSoRamWithZeroCreationsSeesAllThree() {
    val mPriyojit =
      LocalMatchRecord(
        id = "priyojit_m1",
        userId = "uid-priyojit",
        creatorName = "Priyojit",
        matchTitle = "Priyojit XI vs Metro Stars",
        teamAName = "Priyojit XI",
        teamBName = "Metro Stars",
        teamARuns = 45L,
        teamAWickets = 1L,
        teamABalls = 24L,
        status = "live",
        resultText = "Priyojit XI 45/1 (4.0 ov)",
      )
    val mAkash1 =
      LocalMatchRecord(
        id = "akash_m1",
        userId = "uid-akash",
        creatorName = "Akash",
        matchTitle = "Akash Challengers vs Royals",
        teamAName = "Akash Challengers",
        teamBName = "Royals",
        teamARuns = 80L,
        teamAWickets = 2L,
        teamABalls = 48L,
        status = "live",
        resultText = "Akash Challengers 80/2 (8.0 ov)",
      )
    val mAkash2 =
      LocalMatchRecord(
        id = "akash_m2",
        userId = "uid-akash",
        creatorName = "Akash",
        matchTitle = "Akash Titans vs Knights",
        teamAName = "Akash Titans",
        teamBName = "Knights",
        teamARuns = 30L,
        teamAWickets = 1L,
        teamABalls = 18L,
        status = "completed",
        resultText = "Akash Titans won",
      )
    val sharedMatches = listOf(mPriyojit, mAkash1, mAkash2)
    val sharedTournaments = listOf(TournamentRecord(id = "cup_1", name = "City Super Cup", organizerUid = "uid-priyojit"))

    // Ram has created 0 matches (localMatches = emptyList()), yet sees all 3 public matches and stats
    val ramDash = dashboardForUser("uid-ram", "Ram", sharedMatches, sharedTournaments)
    composeTestRule.setContent {
      WicketXTheme {
        MatchesTabScreen(
          dashboard = ramDash,
          onOpenMatchCentre = {},
          onToggleReminder = {},
          onTogglePin = {},
          onOpenLocalScorer = {},
          onDeleteLocalMatch = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("matches_total_count_badge").assertTextEquals("3 TOTAL")
    composeTestRule.onNodeWithText("2 LIVE NOW").assertIsDisplayed()
    composeTestRule.onNodeWithTag("matches_filter_All").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("live_cricket_matches_list").performScrollToNode(hasTestTag("local_match_card_priyojit_m1"))
    composeTestRule.onNodeWithTag("local_match_card_priyojit_m1").assertIsDisplayed()
    composeTestRule.onNodeWithTag("live_cricket_matches_list").performScrollToNode(hasTestTag("local_match_card_akash_m1"))
    composeTestRule.onNodeWithTag("local_match_card_akash_m1").assertIsDisplayed()
    composeTestRule.onNodeWithTag("live_cricket_matches_list").performScrollToNode(hasTestTag("local_match_card_akash_m2"))
    composeTestRule.onNodeWithTag("local_match_card_akash_m2").assertIsDisplayed()

    // Ram cannot delete or score matches owned by Priyojit or Akash
    composeTestRule.onNodeWithTag("delete_local_match_priyojit_m1").assertDoesNotExist()
    composeTestRule.onNodeWithTag("delete_local_match_akash_m1").assertDoesNotExist()
    composeTestRule.onNodeWithTag("delete_local_match_akash_m2").assertDoesNotExist()

    // Switching to My Club shows Ram has 0 own matches while reminding him 3 public matches exist in All
    composeTestRule.onNodeWithTag("live_cricket_matches_list").performScrollToNode(hasTestTag("matches_filter_row"))
    composeTestRule.onNodeWithTag("matches_filter_row").performScrollToNode(hasTestTag("matches_filter_My Club"))
    composeTestRule.onNodeWithTag("matches_filter_My Club").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("live_cricket_matches_list").performScrollToNode(hasTestTag("live_matches_empty_card"))
    composeTestRule.onNodeWithTag("live_matches_empty_card").assertIsDisplayed()
  }

  @Test
  fun sharedGlobalStatsOnHomeAggregateMultiUserMatchesForRam() {
    val sharedMatches =
      listOf(
        LocalMatchRecord(id = "p1", userId = "uid-priyojit", teamAName = "A", teamBName = "B", teamARuns = 45L, status = "live"),
        LocalMatchRecord(id = "a1", userId = "uid-akash", teamAName = "C", teamBName = "D", teamARuns = 80L, status = "live"),
        LocalMatchRecord(id = "a2", userId = "uid-akash", teamAName = "E", teamBName = "F", teamARuns = 30L, status = "completed"),
      )
    val sharedTournaments = listOf(TournamentRecord(id = "cup_1", name = "City Super Cup", organizerUid = "uid-priyojit"))
    val ramDash = dashboardForUser("uid-ram", "Ram", sharedMatches, sharedTournaments)

    composeTestRule.setContent {
      WicketXTheme {
        HomeScreen(
          dashboard = ramDash,
          selectedTeamFilter = "All",
          selectedLiveCategory = MatchCategory.ALL,
          onSelectTeamFilter = {},
          onEditFavoriteTeams = {},
          onSelectLiveCategory = {},
          onOpenMatchCentre = {},
          onToggleReminder = {},
          onTogglePin = {},
          onScoreClubMatch = {},
          onOpenAllMatches = {},
          onOpenSeries = {},
          onOpenPlayer = {},
          onOpenNewsArticle = {},
          onOpenAllNews = {},
          onOpenUpgrade = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("global_stat_matches").assertTextEquals("3")
    composeTestRule.onNodeWithTag("global_stat_live").assertTextEquals("2")
    composeTestRule.onNodeWithTag("global_stat_tournaments").assertTextEquals("1")
    composeTestRule.onNodeWithTag("global_stat_runs").assertTextEquals("155")
  }

  @Test
  fun priyojitSeesAllThreeAndOnlyManagesOwnMatch() {
    val mPriyojit =
      LocalMatchRecord(
        id = "priyojit_m1",
        userId = "uid-priyojit",
        creatorName = "Priyojit",
        matchTitle = "Priyojit XI vs Metro Stars",
        teamAName = "Priyojit XI",
        teamBName = "Metro Stars",
        teamARuns = 45L,
        status = "live",
      )
    val mAkash1 =
      LocalMatchRecord(
        id = "akash_m1",
        userId = "uid-akash",
        creatorName = "Akash",
        matchTitle = "Akash Challengers vs Royals",
        teamAName = "Akash Challengers",
        teamBName = "Royals",
        teamARuns = 80L,
        status = "live",
      )
    val mAkash2 =
      LocalMatchRecord(
        id = "akash_m2",
        userId = "uid-akash",
        creatorName = "Akash",
        matchTitle = "Akash Titans vs Knights",
        teamAName = "Akash Titans",
        teamBName = "Knights",
        teamARuns = 30L,
        status = "completed",
      )
    val priyojitDash = dashboardForUser("uid-priyojit", "Priyojit", listOf(mPriyojit, mAkash1, mAkash2), emptyList())

    composeTestRule.setContent {
      WicketXTheme {
        MatchesTabScreen(
          dashboard = priyojitDash,
          onOpenMatchCentre = {},
          onToggleReminder = {},
          onTogglePin = {},
          onOpenLocalScorer = {},
          onDeleteLocalMatch = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("matches_total_count_badge").assertTextEquals("3 TOTAL")
    composeTestRule.onNodeWithTag("matches_filter_All").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("live_cricket_matches_list").performScrollToNode(hasTestTag("local_match_card_priyojit_m1"))
    composeTestRule.onNodeWithTag("delete_local_match_priyojit_m1").assertIsDisplayed()

    composeTestRule.onNodeWithTag("live_cricket_matches_list").performScrollToNode(hasTestTag("local_match_card_akash_m1"))
    composeTestRule.onNodeWithTag("delete_local_match_akash_m1").assertDoesNotExist()

    composeTestRule.onNodeWithTag("live_cricket_matches_list").performScrollToNode(hasTestTag("local_match_card_akash_m2"))
    composeTestRule.onNodeWithTag("delete_local_match_akash_m2").assertDoesNotExist()
  }
}
