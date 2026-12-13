package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.example.data.model.AccessRole
import com.example.data.model.LocalMatchRecord
import com.example.data.model.MatchCategory
import com.example.data.model.PaginatedLiveMatches
import com.example.data.model.SubscriptionBadge
import com.example.data.model.SubscriptionPlanId
import com.example.data.model.SubscriptionStatusKey
import com.example.data.model.SubscriptionStatusSummary
import com.example.data.model.UserAccount
import com.example.ui.screens.AllLiveMatchesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MatchesTabScreen
import com.example.ui.theme.WicketXTheme
import com.example.ui.viewmodel.WicketXUserDashboard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class HomeLiveMatchesTest {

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

  private fun dashboardWith(matches: List<LocalMatchRecord>): WicketXUserDashboard =
    WicketXUserDashboard(
      accessRole = AccessRole.USER,
      account = UserAccount(userId = "uid-tester", fullName = "Tester", role = "user"),
      publicMatches = matches,
      localMatches = matches.filter { it.userId == "uid-tester" },
      statusSummary = freeSummary(),
    )

  private fun liveMatch(id: String, teamA: String, teamB: String, runs: Long): LocalMatchRecord =
    LocalMatchRecord(
      id = id,
      userId = "uid-tester",
      creatorName = "Tester",
      matchTitle = "$teamA vs $teamB",
      tournamentName = "WicketX Cup",
      venue = "Eden Gardens",
      totalOvers = 20L,
      teamAName = teamA,
      teamBName = teamB,
      battingTeamIndex = 1L,
      inningsNumber = 1L,
      teamARuns = runs,
      teamAWickets = 2L,
      teamABalls = 36L,
      recentBalls = listOf("4", "1", "6"),
      status = "live",
      resultText = "$teamA $runs/2 (6.0 ov)",
    )

  @Test
  fun zeroLiveMatchesDisplaysCountZeroAndEmptyStateWithoutFakeScores() {
    val emptyDash = dashboardWith(emptyList())
    var navigatedToAllLive = false

    composeTestRule.setContent {
      WicketXTheme {
        HomeScreen(
          dashboard = emptyDash,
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
          onOpenAllLiveMatches = { navigatedToAllLive = true },
          onOpenSeries = {},
          onOpenPlayer = {},
          onOpenNewsArticle = {},
          onOpenAllNews = {},
          onOpenUpgrade = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("home_feed_list").performScrollToNode(hasTestTag("home_empty_live_matches_card"))
    composeTestRule.onNodeWithTag("home_all_live_matches_link").assertExists()
    composeTestRule.onNodeWithTag("home_empty_live_matches_card").assertIsDisplayed()
    assertTrue(composeTestRule.onAllNodesWithText("Live Matches: 0").fetchSemanticsNodes().isNotEmpty())
    assertTrue(composeTestRule.onAllNodesWithText("IND vs AUS", substring = true).fetchSemanticsNodes().isEmpty())

    composeTestRule.onNodeWithTag("home_all_live_matches_button").performClick()
    assertTrue(navigatedToAllLive)
  }

  @Test
  fun allLiveMatchesZeroStateDisplaysLiveMatchesZero() {
    composeTestRule.setContent {
      WicketXTheme {
        AllLiveMatchesScreen(
          paginatedLiveMatches = PaginatedLiveMatches(matches = emptyList(), pageLimit = 20L, hasMore = false),
          dashboard = dashboardWith(emptyList()),
          onLoadMore = {},
          onOpenMatchCentre = {},
          onTogglePin = {},
          onOpenLocalScorer = {},
          onDeleteLocalMatch = {},
          onBack = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("all_live_count_text").assertTextEqualsOrContains("Live Matches: 0")
    composeTestRule.onNodeWithTag("all_live_matches_empty_card").assertIsDisplayed()
    composeTestRule.onNodeWithText("0 LIVE NOW").assertIsDisplayed()
  }

  @Test
  fun homeScreenLimitsLivePreviewToThreeAndOpensAllLiveMatches() {
    val fiveLiveMatches =
      listOf(
        liveMatch("live_1", "Bengal XI", "Titans", 82L),
        liveMatch("live_2", "Mumbai Aces", "Warriors", 94L),
        liveMatch("live_3", "Delhi Royals", "Kings", 61L),
        liveMatch("live_4", "Chennai Stars", "Riders", 110L),
        liveMatch("live_5", "Pune Strikers", "Giants", 44L),
      )
    val dash = dashboardWith(fiveLiveMatches)
    var openedAllLive = false

    composeTestRule.setContent {
      WicketXTheme {
        HomeScreen(
          dashboard = dash,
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
          onOpenAllLiveMatches = { openedAllLive = true },
          onOpenSeries = {},
          onOpenPlayer = {},
          onOpenNewsArticle = {},
          onOpenAllNews = {},
          onOpenUpgrade = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("home_feed_list").performScrollToNode(hasTestTag("home_all_live_matches_button"))
    composeTestRule.onNodeWithText("Live Matches: 5").assertExists()
    composeTestRule.onNodeWithTag("match_card_live_1").assertExists()
    composeTestRule.onNodeWithTag("match_card_live_2").assertExists()
    composeTestRule.onNodeWithTag("match_card_live_3").assertExists()

    // 4th and 5th live matches must NOT be rendered in Home preview
    assertEquals(0, composeTestRule.onAllNodesWithTag("match_card_live_4").fetchSemanticsNodes().size)
    assertEquals(0, composeTestRule.onAllNodesWithTag("match_card_live_5").fetchSemanticsNodes().size)

    composeTestRule.onNodeWithTag("home_all_live_matches_button").performClick()
    assertTrue(openedAllLive)
  }

  @Test
  fun allLiveMatchesPageShowsAllDeduplicatedLiveMatchesAndSupportsPagination() {
    val liveMatches =
      listOf(
        liveMatch("live_1", "Bengal XI", "Titans", 82L),
        liveMatch("live_1", "Bengal XI", "Titans", 82L), // duplicate record must be deduplicated
        liveMatch("live_2", "Mumbai Aces", "Warriors", 94L),
        liveMatch("live_3", "Delhi Royals", "Kings", 61L),
        liveMatch("live_4", "Chennai Stars", "Riders", 110L),
        liveMatch("completed_1", "Finished A", "Finished B", 150L).copy(status = "completed"),
      )
    var loadMoreCalls = 0

    composeTestRule.setContent {
      WicketXTheme {
        AllLiveMatchesScreen(
          paginatedLiveMatches = PaginatedLiveMatches(matches = liveMatches, pageLimit = 4L, hasMore = true),
          dashboard = dashboardWith(liveMatches),
          onLoadMore = { loadMoreCalls += 1 },
          onOpenMatchCentre = {},
          onTogglePin = {},
          onOpenLocalScorer = {},
          onDeleteLocalMatch = {},
          onBack = {},
        )
      }
    }

    composeTestRule.onNodeWithText("Live Matches: 4").assertIsDisplayed()
    composeTestRule.onNodeWithText("4 LIVE NOW").assertIsDisplayed()
    assertEquals(0, composeTestRule.onAllNodesWithTag("local_match_card_completed_1").fetchSemanticsNodes().size)

    composeTestRule.onNodeWithTag("all_live_matches_list").performScrollToNode(hasTestTag("local_match_card_live_4"))
    composeTestRule.onNodeWithTag("local_match_card_live_4").assertIsDisplayed()
    assertTrue(loadMoreCalls >= 1)

    composeTestRule.onNodeWithTag("all_live_matches_list").performScrollToNode(hasTestTag("all_live_load_more_button"))
    val beforeClick = loadMoreCalls
    composeTestRule.onNodeWithTag("all_live_load_more_button").performClick()
    assertTrue(loadMoreCalls > beforeClick)
  }

  @Test
  fun matchStatusTransitionsMoveMatchOutOfLiveIntoCompletedAndAbandoned() {
    val m1 = liveMatch("m_1", "Alpha XI", "Beta Club", 102L)
    val m2 = liveMatch("m_2", "Gamma Tigers", "Delta Stars", 15L).copy(status = "upcoming", resultText = "Scheduled")
    var stateMatches by mutableStateOf(listOf(m1, m2))

    composeTestRule.setContent {
      WicketXTheme {
        MatchesTabScreen(
          dashboard = dashboardWith(stateMatches),
          onOpenMatchCentre = {},
          onToggleReminder = {},
          onTogglePin = {},
          onOpenLocalScorer = {},
          onDeleteLocalMatch = {},
        )
      }
    }

    // Initially m_1 is live, m_2 is upcoming
    composeTestRule.onNodeWithText("1 LIVE NOW").assertIsDisplayed()
    composeTestRule.onNodeWithTag("local_match_card_m_1").assertIsDisplayed()

    // Transition m_1 -> completed, and m_2 -> abandoned
    stateMatches =
      listOf(
        m1.copy(status = "completed", resultText = "Alpha XI won by 12 runs"),
        m2.copy(status = "abandoned", resultText = "Match abandoned due to rain"),
      )
    composeTestRule.waitForIdle()

    // Live Matches now automatically shows 0 live matches
    composeTestRule.onNodeWithText("0 LIVE NOW").assertIsDisplayed()
    composeTestRule.onNodeWithTag("live_matches_empty_card").assertIsDisplayed()

    // Completed tab contains m_1
    composeTestRule.onNodeWithTag("matches_filter_row").performScrollToNode(hasTestTag("matches_filter_Completed"))
    composeTestRule.onNodeWithTag("matches_filter_Completed").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("local_match_card_m_1").assertIsDisplayed()

    // Abandoned tab contains m_2
    composeTestRule.onNodeWithTag("matches_filter_row").performScrollToNode(hasTestTag("matches_filter_Abandoned"))
    composeTestRule.onNodeWithTag("matches_filter_Abandoned").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("local_match_card_m_2").assertIsDisplayed()
  }

  @Test
  fun globalMatchdayStatsShowsOnlyWhenAtLeastOneMatchIsLive() {
    val upcoming = liveMatch("up_1", "Alpha XI", "Beta Club", 0L).copy(status = "upcoming", resultText = "Scheduled")
    val completed = liveMatch("done_1", "Gamma XI", "Delta Stars", 142L).copy(status = "completed", resultText = "Gamma XI won")
    val live = liveMatch("live_1", "Royal XI", "Tigers", 88L)

    var matches by mutableStateOf<List<LocalMatchRecord>>(emptyList())

    composeTestRule.setContent {
      WicketXTheme {
        HomeScreen(
          dashboard = dashboardWith(matches),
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

    // 1. Hidden by default when no matches exist
    assertEquals(0, composeTestRule.onAllNodesWithTag("global_stats_card").fetchSemanticsNodes().size)

    // 2. Still hidden when only upcoming and completed matches exist
    matches = listOf(upcoming, completed)
    composeTestRule.waitForIdle()
    assertEquals(0, composeTestRule.onAllNodesWithTag("global_stats_card").fetchSemanticsNodes().size)

    // 3. Automatically visible once a live match is present
    matches = listOf(upcoming, completed, live)
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("global_stats_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("global_stat_live").assertIsDisplayed()

    // 4. Automatically hidden again when the live match completes
    matches = listOf(upcoming, completed, live.copy(status = "completed", resultText = "Royal XI won"))
    composeTestRule.waitForIdle()
    assertEquals(0, composeTestRule.onAllNodesWithTag("global_stats_card").fetchSemanticsNodes().size)
  }

  private fun androidx.compose.ui.test.SemanticsNodeInteraction.assertTextEqualsOrContains(expected: String) {
    val node = fetchSemanticsNode()
    val text =
      node.config
        .getOrElse(androidx.compose.ui.semantics.SemanticsProperties.Text) { emptyList() }
        .joinToString(" ") { it.text }
    assertTrue("Expected text to contain '$expected' but was '$text'", text.contains(expected))
  }
}
