package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import com.example.data.model.AccessRole
import com.example.data.model.ClubRecord
import com.example.data.model.LocalMatchRecord
import com.example.data.model.MatchPlayerSlot
import com.example.data.model.PlayerProfileRecord
import com.example.data.model.SubscriptionBadge
import com.example.data.model.SubscriptionCatalog
import com.example.data.model.SubscriptionPlanId
import com.example.data.model.SubscriptionStatusKey
import com.example.data.model.SubscriptionStatusSummary
import com.example.data.model.TeamRecord
import com.example.data.model.TournamentRecord
import com.example.data.model.UserAccount
import com.example.ui.screens.profile.PlayerProfileHub
import com.example.ui.screens.profile.ProfileDashboardSection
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
class PlayerProfileDashboardTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private fun richDashboard(): WicketXUserDashboard {
    val freePlan = SubscriptionCatalog.findPlan(SubscriptionPlanId.FREE)
    val profile =
      PlayerProfileRecord(
        id = "WX-ROHIT45",
        playerUniqueId = "WX-ROHIT45",
        ownerUserId = "uid-rohit",
        claimed = true,
        displayName = "Rohit Sharma",
        roleLabel = "Batter",
        nationality = "India",
        battingStyle = "Right-Hand Bat",
        bowlingStyle = "Right-Arm Offbreak",
        catches = 12L,
        matchesPlayed = 2L,
        totalRuns = 124L,
        totalBalls = 74L,
        fours = 14L,
        sixes = 5L,
        wickets = 2L,
        highScore = 76L,
        bowlingBalls = 18L,
        runsConceded = 20L,
      )
    val match =
      LocalMatchRecord(
        id = "m-101",
        userId = "uid-rohit",
        matchTitle = "Mumbai Champs vs Pune Kings",
        tournamentId = "t-101",
        tournamentName = "West Premier League",
        venue = "Wankhede Stadium",
        totalOvers = 20L,
        teamAName = "Mumbai Champs",
        teamBName = "Pune Kings",
        teamARuns = 186L,
        teamAWickets = 4L,
        teamBRuns = 170L,
        teamBWickets = 8L,
        status = "completed",
        resultText = "Mumbai Champs won by 16 runs",
        rosterPlayers =
          listOf(
            MatchPlayerSlot(
              slotId = "slot-1",
              playerName = "Rohit Sharma",
              playerUniqueId = "WX-ROHIT45",
              linkedById = true,
              teamSide = 1L,
              runs = 76L,
              balls = 42L,
              fours = 8L,
              sixes = 4L,
              wickets = 1L,
              bowlingBalls = 12L,
              runsConceded = 11L,
            )
          ),
      )
    val team =
      TeamRecord(
        id = "team-101",
        name = "Mumbai Champs",
        shortCode = "MC",
        city = "Mumbai",
        captainName = "Rohit Sharma",
        ownerUserId = "uid-rohit",
        rosterPlayerIds = listOf("WX-ROHIT45"),
        tournamentIds = listOf("t-101"),
      )
    val tournament =
      TournamentRecord(
        id = "t-101",
        name = "West Premier League",
        formatTag = "T20",
        organizerUid = "uid-rohit",
        organizerName = "Rohit Sharma",
        venue = "Wankhede",
        maxTeams = 8L,
        registeredTeamIds = listOf("team-101"),
        registeredTeamNames = listOf("Mumbai Champs"),
        status = "live",
      )
    val club =
      ClubRecord(
        id = "club-101",
        name = "Shivaji Park Gymkhana",
        shortCode = "SPG",
        city = "Mumbai",
        homeGround = "Shivaji Park",
        category = "Community Club",
        description = "Historic cricket club",
        ownerUserId = "uid-rohit",
        ownerName = "Rohit Sharma",
        memberUserIds = listOf("uid-rohit"),
      )

    return WicketXUserDashboard(
      accessRole = AccessRole.USER,
      account =
        UserAccount(
          userId = "uid-rohit",
          fullName = "Rohit Sharma",
          email = "rohit@example.com",
          playerUniqueId = "WX-ROHIT45",
        ),
      playerProfile = profile,
      publicMatches = listOf(match),
      publicTournaments = listOf(tournament),
      publicTeams = listOf(team),
      publicClubs = listOf(club),
      publicPlayers = listOf(profile),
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
  fun profileHeaderDisplaysBioPermanentIdCareerTotalsAndAllEightGridCards() {
    var subscriptionClicked = false
    composeTestRule.setContent {
      var section by mutableStateOf(ProfileDashboardSection.DASHBOARD)
      WicketXTheme {
        PlayerProfileHub(
          dashboard = richDashboard(),
          isBusy = false,
          currentSection = section,
          onSectionChange = { section = it },
          onUpdatePlayerBio = { _, _, _, _, _, _, _ -> },
          onOpenMatchCentre = {},
          onCreateTeam = { _, _, _, _ -> },
          onDeleteTeam = {},
          onCreateTournament = { _, _, _, _, _ -> },
          onViewTournament = {},
          onDeleteTournament = {},
          onAddClub = {},
          onDeleteClub = {},
          onOpenSubscription = { subscriptionClicked = true },
          onBackToApp = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("profile_header_name").assertTextContains("Rohit Sharma")
    composeTestRule.onNodeWithTag("profile_header_role").assertTextContains("Batter")
    composeTestRule.onNodeWithTag("profile_header_nationality").assertTextContains("India")
    composeTestRule.onNodeWithTag("profile_player_unique_id_text").assertTextContains("WX-ROHIT45")
    composeTestRule.onNodeWithTag("copy_player_id_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("share_profile_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("career_summary_runs").assertTextContains("124")
    composeTestRule.onNodeWithTag("career_summary_wickets").assertTextContains("2")
    composeTestRule.onNodeWithTag("career_summary_catches").assertTextContains("12")

    val list = composeTestRule.onNodeWithTag("player_profile_dashboard_list")
    val expectedCardIds = listOf("overview", "statistics", "matches", "team", "tournament", "club", "insight", "subscription")
    expectedCardIds.forEach { cardId ->
      list.performScrollToNode(hasTestTag("profile_grid_card_$cardId"))
      composeTestRule.onNodeWithTag("profile_grid_card_$cardId").assertIsDisplayed()
    }

    composeTestRule.onNodeWithTag("profile_grid_card_subscription").performClick()
    composeTestRule.waitForIdle()
    assertTrue(subscriptionClicked)
  }

  @Test
  fun dashboardNavigatesAllSevenSectionsWithBackReturningToDashboard() {
    val openedMatches = mutableListOf<String>()
    var addClubTriggered = false
    var createdTeamName = ""
    var createdTournamentName = ""

    composeTestRule.setContent {
      var section by mutableStateOf(ProfileDashboardSection.DASHBOARD)
      WicketXTheme {
        PlayerProfileHub(
          dashboard = richDashboard(),
          isBusy = false,
          currentSection = section,
          onSectionChange = { section = it },
          onUpdatePlayerBio = { _, _, _, _, _, _, _ -> },
          onOpenMatchCentre = { openedMatches.add(it) },
          onCreateTeam = { name, _, _, _ -> createdTeamName = name },
          onDeleteTeam = {},
          onCreateTournament = { name, _, _, _, _ -> createdTournamentName = name },
          onViewTournament = {},
          onDeleteTournament = {},
          onAddClub = { addClubTriggered = true },
          onDeleteClub = {},
          onOpenSubscription = {},
          onBackToApp = {},
        )
      }
    }

    // 1. Overview -> Back
    composeTestRule.onNodeWithTag("player_profile_dashboard_list").performScrollToNode(hasTestTag("profile_grid_card_overview"))
    composeTestRule.onNodeWithTag("profile_grid_card_overview").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("profile_overview_screen").assertIsDisplayed()
    composeTestRule.onNodeWithTag("overview_batting_summary").assertIsDisplayed()
    composeTestRule.onNodeWithTag("profile_overview_back_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("player_profile_dashboard_list").assertIsDisplayed()

    // 2. Statistics -> Back
    composeTestRule.onNodeWithTag("player_profile_dashboard_list").performScrollToNode(hasTestTag("profile_grid_card_statistics"))
    composeTestRule.onNodeWithTag("profile_grid_card_statistics").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("profile_statistics_screen").assertIsDisplayed()
    composeTestRule.onNodeWithTag("stats_batting_section").assertIsDisplayed()
    composeTestRule.onNodeWithTag("profile_statistics_back_button").performClick()
    composeTestRule.waitForIdle()

    // 3. Matches -> Click match -> Back
    composeTestRule.onNodeWithTag("player_profile_dashboard_list").performScrollToNode(hasTestTag("profile_grid_card_matches"))
    composeTestRule.onNodeWithTag("profile_grid_card_matches").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("profile_match_card_m-101").performClick()
    composeTestRule.waitForIdle()
    assertEquals(listOf("m-101"), openedMatches)
    composeTestRule.onNodeWithTag("profile_matches_back_button").performClick()
    composeTestRule.waitForIdle()

    // 4. Team -> Add New Team -> Back
    composeTestRule.onNodeWithTag("player_profile_dashboard_list").performScrollToNode(hasTestTag("profile_grid_card_team"))
    composeTestRule.onNodeWithTag("profile_grid_card_team").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("profile_team_card_team-101").assertIsDisplayed()
    composeTestRule.onNodeWithTag("profile_add_team_button").performClick()
    composeTestRule.onNodeWithTag("profile_team_name_input").performTextInput("Worli Warriors")
    composeTestRule.onNodeWithTag("profile_team_submit_button").performClick()
    composeTestRule.waitForIdle()
    assertEquals("Worli Warriors", createdTeamName)
    composeTestRule.onNodeWithTag("profile_teams_back_button").performClick()
    composeTestRule.waitForIdle()

    // 5. Tournament -> Create New Tournament -> Back
    composeTestRule.onNodeWithTag("player_profile_dashboard_list").performScrollToNode(hasTestTag("profile_grid_card_tournament"))
    composeTestRule.onNodeWithTag("profile_grid_card_tournament").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("profile_tournament_card_t-101").assertIsDisplayed()
    composeTestRule.onNodeWithTag("profile_create_tournament_button").performClick()
    composeTestRule.onNodeWithTag("profile_tournament_name_input").performTextInput("Monsoon T20 Cup")
    composeTestRule.onNodeWithTag("profile_tournament_submit_button").performClick()
    composeTestRule.waitForIdle()
    assertEquals("Monsoon T20 Cup", createdTournamentName)
    composeTestRule.onNodeWithTag("profile_tournaments_back_button").performClick()
    composeTestRule.waitForIdle()

    // 6. Club -> Add New Club -> Back
    composeTestRule.onNodeWithTag("player_profile_dashboard_list").performScrollToNode(hasTestTag("profile_grid_card_club"))
    composeTestRule.onNodeWithTag("profile_grid_card_club").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("profile_club_card_club-101").assertIsDisplayed()
    composeTestRule.onNodeWithTag("profile_add_club_button").performClick()
    assertTrue(addClubTriggered)
    composeTestRule.onNodeWithTag("profile_clubs_back_button").performClick()
    composeTestRule.waitForIdle()

    // 7. Insight -> Batting & Bowling sections -> Back
    composeTestRule.onNodeWithTag("player_profile_dashboard_list").performScrollToNode(hasTestTag("profile_grid_card_insight"))
    composeTestRule.onNodeWithTag("profile_grid_card_insight").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("insight_batting_section").assertIsDisplayed()
    composeTestRule.onNodeWithTag("insight_tab_bowling").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("insight_bowling_section").assertIsDisplayed()
    composeTestRule.onNodeWithTag("profile_insight_back_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("player_profile_dashboard_list").assertIsDisplayed()
  }
}
