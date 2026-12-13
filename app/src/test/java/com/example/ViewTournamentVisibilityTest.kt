package com.example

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
import com.example.data.model.TournamentRecord
import com.example.data.model.UserAccount
import com.example.ui.screens.AllLiveMatchesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MatchCentreScreen
import com.example.ui.screens.MatchesTabScreen
import com.example.ui.screens.TournamentDetailsScreen
import com.example.ui.theme.WicketXTheme
import com.example.ui.viewmodel.WicketXUserDashboard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ViewTournamentVisibilityTest {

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

  private val dhakaCup =
    TournamentRecord(
      id = "tourn_dhaka_cup",
      name = "Dhaka Premier Cup",
      formatTag = "T20",
      organizerUid = "uid-priyojit",
      organizerName = "Priyojit",
      venue = "Mirpur Oval",
      seasonSummary = "16-team knockout championship across Dhaka clubs.",
      maxTeams = 8L,
      registeredTeamIds = listOf("team_a", "team_b"),
      registeredTeamNames = listOf("Bengal Tigers", "Metro Titans"),
      status = "live",
    )

  private fun dashboardFor(
    userId: String,
    role: AccessRole,
    matches: List<LocalMatchRecord>,
    tournaments: List<TournamentRecord>,
  ): WicketXUserDashboard =
    WicketXUserDashboard(
      accessRole = role,
      account = UserAccount(userId = userId, fullName = userId, role = if (role == AccessRole.GUEST) "guest" else "user"),
      publicMatches = matches,
      localMatches = matches.filter { it.userId == userId },
      publicTournaments = tournaments,
      statusSummary = freeSummary(),
    )

  private fun sampleMatch(
    id: String,
    teamA: String,
    teamB: String,
    status: String = "live",
    tournamentId: String = "",
    tournamentName: String = "",
  ): LocalMatchRecord =
    LocalMatchRecord(
      id = id,
      userId = "uid-priyojit",
      creatorName = "Priyojit",
      matchTitle = "$teamA vs $teamB",
      tournamentId = tournamentId,
      tournamentName = tournamentName,
      venue = "Mirpur Oval",
      totalOvers = 20L,
      teamAName = teamA,
      teamBName = teamB,
      battingTeamIndex = 1L,
      inningsNumber = 1L,
      teamARuns = 112L,
      teamAWickets = 3L,
      teamABalls = 78L,
      recentBalls = listOf("4", "1", "6"),
      status = status,
      resultText = if (status == "completed") "$teamA won by 15 runs" else "$teamA 112/3 (13.0 ov)",
    )

  @Test
  fun tournamentResolutionRespectsDatabaseRelationshipOnly() {
    val byId = sampleMatch("m_id", "A", "B", tournamentId = dhakaCup.id, tournamentName = "")
    val byName = sampleMatch("m_name", "A", "B", tournamentId = "", tournamentName = "  dhaka premier cup ")
    val independent = sampleMatch("m_indep", "A", "B", tournamentId = "", tournamentName = "")
    val nonexistentTournament = sampleMatch("m_fake", "A", "B", tournamentId = "", tournamentName = "Unknown Trophy")

    assertEquals(dhakaCup, byId.resolveAssociatedTournament(listOf(dhakaCup)))
    assertEquals(dhakaCup, byName.resolveAssociatedTournament(listOf(dhakaCup)))
    assertNull(independent.resolveAssociatedTournament(listOf(dhakaCup)))
    assertNull(nonexistentTournament.resolveAssociatedTournament(listOf(dhakaCup)))
  }

  @Test
  fun homeScreenIndependentlyChecksLiveMatchesAndShowsViewTournamentOnlyForAssociatedMatches() {
    val tourneyLive = sampleMatch("live_tourn", "Bengal Tigers", "Metro Titans", "live", tournamentId = dhakaCup.id, tournamentName = dhakaCup.name)
    val indepLive = sampleMatch("live_indep", "Street XI", "Park Strikers", "live", tournamentId = "", tournamentName = "")
    val fakeLive = sampleMatch("live_fake", "Club X", "Club Y", "live", tournamentId = "", tournamentName = "Nonexistent Cup")
    val allMatches = listOf(indepLive, tourneyLive, fakeLive)
    val dash = dashboardFor("uid-ram", AccessRole.USER, allMatches, listOf(dhakaCup))
    var openedTournament: TournamentRecord? = null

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
          onOpenSeries = {},
          onViewTournament = { openedTournament = it },
          onOpenPlayer = {},
          onOpenNewsArticle = {},
          onOpenAllNews = {},
          onOpenUpgrade = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("home_feed_list").performScrollToNode(hasTestTag("view_tournament_button_live_tourn"))
    composeTestRule.onNodeWithTag("view_tournament_button_live_tourn").assertIsDisplayed()

    // Independent live match and unlinked tournament name live match must NOT show View Tournament
    assertEquals(0, composeTestRule.onAllNodesWithTag("view_tournament_button_live_indep").fetchSemanticsNodes().size)
    assertEquals(0, composeTestRule.onAllNodesWithTag("view_tournament_button_live_fake").fetchSemanticsNodes().size)
    // Featured match is indepLive (firstOrNull), so featured CTA must also be absent
    assertEquals(0, composeTestRule.onAllNodesWithTag("view_tournament_featured_button").fetchSemanticsNodes().size)

    composeTestRule.onNodeWithTag("view_tournament_button_live_tourn").performClick()
    assertEquals(dhakaCup.id, openedTournament?.id)
  }

  @Test
  fun allLiveMatchesAndMatchesTabShowIdenticalViewTournamentVisibilityAcrossUsersAndGuests() {
    val tourneyLive = sampleMatch("live_tourn", "Bengal Tigers", "Metro Titans", "live", tournamentId = dhakaCup.id, tournamentName = dhakaCup.name)
    val indepLive = sampleMatch("live_indep", "Street XI", "Park Strikers", "live", tournamentId = "", tournamentName = "")
    val tourneyCompleted = sampleMatch("done_tourn", "Titans", "Riders", "completed", tournamentId = dhakaCup.id, tournamentName = dhakaCup.name)
    val allMatches = listOf(tourneyLive, indepLive, tourneyCompleted)

    // Verify Guest sees identical automatic visibility (no user/owner controls)
    val guestDash = dashboardFor("guest", AccessRole.GUEST, allMatches, listOf(dhakaCup))
    var openedFromAllLive: TournamentRecord? = null

    composeTestRule.setContent {
      WicketXTheme {
        AllLiveMatchesScreen(
          paginatedLiveMatches = PaginatedLiveMatches(matches = allMatches, pageLimit = 20L, hasMore = false),
          dashboard = guestDash,
          onLoadMore = {},
          onOpenMatchCentre = {},
          onTogglePin = {},
          onOpenLocalScorer = {},
          onDeleteLocalMatch = {},
          onViewTournament = { openedFromAllLive = it },
          onBack = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("all_live_matches_list").performScrollToNode(hasTestTag("view_tournament_button_live_tourn"))
    composeTestRule.onNodeWithTag("view_tournament_button_live_tourn").assertIsDisplayed()
    assertEquals(0, composeTestRule.onAllNodesWithTag("view_tournament_button_live_indep").fetchSemanticsNodes().size)

    composeTestRule.onNodeWithTag("view_tournament_button_live_tourn").performClick()
    assertEquals(dhakaCup.id, openedFromAllLive?.id)
  }

  @Test
  fun completedTournamentMatchInMatchesTabDoesNotDisplayViewTournament() {
    val tourneyCompleted = sampleMatch("done_tourn", "Titans", "Riders", "completed", tournamentId = dhakaCup.id, tournamentName = dhakaCup.name)
    val creatorDash = dashboardFor("uid-priyojit", AccessRole.USER, listOf(tourneyCompleted), listOf(dhakaCup))

    composeTestRule.setContent {
      WicketXTheme {
        MatchesTabScreen(
          dashboard = creatorDash,
          onOpenMatchCentre = {},
          onToggleReminder = {},
          onTogglePin = {},
          onOpenLocalScorer = {},
          onDeleteLocalMatch = {},
          onViewTournament = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("matches_filter_row").performScrollToNode(hasTestTag("matches_filter_Completed"))
    composeTestRule.onNodeWithTag("matches_filter_Completed").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("local_match_card_done_tourn").assertIsDisplayed()
    assertEquals(0, composeTestRule.onAllNodesWithTag("view_tournament_button_done_tourn").fetchSemanticsNodes().size)
    assertEquals(0, composeTestRule.onAllNodesWithText("View Tournament").fetchSemanticsNodes().size)
  }

  @Test
  fun tournamentDetailsScreenShowsFullTournamentDetailsAndAllAssociatedMatches() {
    val m1 = sampleMatch("t_m1", "Bengal Tigers", "Metro Titans", "live", tournamentId = dhakaCup.id, tournamentName = dhakaCup.name)
    val m2 = sampleMatch("t_m2", "Dhaka Stars", "Chittagong XI", "completed", tournamentId = "", tournamentName = dhakaCup.name)
    val m3 = sampleMatch("t_m3", "Sylhet Club", "Rajshahi XI", "upcoming", tournamentId = dhakaCup.id, tournamentName = dhakaCup.name)
    val unrelated = sampleMatch("indep_m4", "Street XI", "Park Strikers", "live", tournamentId = "", tournamentName = "")

    val dash = dashboardFor("uid-ram", AccessRole.USER, listOf(m1, m2, m3, unrelated), listOf(dhakaCup))
    var openedMatchId: String? = null

    composeTestRule.setContent {
      WicketXTheme {
        TournamentDetailsScreen(
          tournament = dhakaCup,
          dashboard = dash,
          onOpenMatchCentre = { openedMatchId = it.id },
          onBack = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("tournament_details_info_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("tournament_details_title_text").assertIsDisplayed()
    composeTestRule.onNodeWithText("Organizer: Priyojit").assertIsDisplayed()
    composeTestRule.onNodeWithText("Venue: Mirpur Oval").assertIsDisplayed()
    composeTestRule.onNodeWithText("Teams Registered: 2/8").assertIsDisplayed()
    composeTestRule.onNodeWithText("Bengal Tigers").assertIsDisplayed()
    composeTestRule.onNodeWithText("Metro Titans").assertIsDisplayed()

    composeTestRule.onNodeWithTag("tournament_details_list").performScrollToNode(hasTestTag("tournament_details_matches_heading"))
    composeTestRule.onNodeWithText("Tournament Matches (3)").assertIsDisplayed()

    composeTestRule.onNodeWithTag("tournament_details_list").performScrollToNode(hasTestTag("tournament_match_card_t_m1"))
    composeTestRule.onNodeWithTag("tournament_match_card_t_m1").assertIsDisplayed()
    composeTestRule.onNodeWithTag("tournament_details_list").performScrollToNode(hasTestTag("tournament_match_card_t_m2"))
    composeTestRule.onNodeWithTag("tournament_match_card_t_m2").assertIsDisplayed()
    composeTestRule.onNodeWithTag("tournament_details_list").performScrollToNode(hasTestTag("tournament_match_card_t_m3"))
    composeTestRule.onNodeWithTag("tournament_match_card_t_m3").assertIsDisplayed()

    // Unrelated match must NOT appear inside Tournament Details
    assertEquals(0, composeTestRule.onAllNodesWithTag("tournament_match_card_indep_m4").fetchSemanticsNodes().size)

    composeTestRule.onNodeWithTag("tournament_match_card_t_m2").performClick()
    assertEquals("t_m2", openedMatchId)
  }

  @Test
  fun matchCentreShowsViewTournamentOnlyWhenLiveAndAssociatedWithTournament() {
    val liveTourney = sampleMatch("mc_live_t", "Bengal Tigers", "Metro Titans", "live", tournamentId = dhakaCup.id, tournamentName = dhakaCup.name)
    val dash = dashboardFor("uid-akash", AccessRole.USER, listOf(liveTourney), listOf(dhakaCup))
    var navigatedTournamentId: String? = null

    composeTestRule.setContent {
      WicketXTheme {
        MatchCentreScreen(
          match = liveTourney.toCricketMatch(),
          dashboard = dash,
          onTogglePin = {},
          onBack = {},
          onOpenUpgrade = {},
          onViewTournament = { navigatedTournamentId = it.id },
        )
      }
    }

    composeTestRule.onNodeWithTag("match_centre_view_tournament_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("match_centre_view_tournament_button").performClick()
    assertTrue(navigatedTournamentId == dhakaCup.id)
  }

  @Test
  fun matchCentreHidesViewTournamentForIndependentLiveMatch() {
    val liveIndep = sampleMatch("mc_live_indep", "Street XI", "Park Strikers", "live", tournamentId = "", tournamentName = "")
    val dash = dashboardFor("uid-akash", AccessRole.USER, listOf(liveIndep), listOf(dhakaCup))

    composeTestRule.setContent {
      WicketXTheme {
        MatchCentreScreen(
          match = liveIndep.toCricketMatch(),
          dashboard = dash,
          onTogglePin = {},
          onBack = {},
          onOpenUpgrade = {},
          onViewTournament = {},
        )
      }
    }

    assertEquals(0, composeTestRule.onAllNodesWithTag("match_centre_view_tournament_button").fetchSemanticsNodes().size)
  }
}
