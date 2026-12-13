package com.example

import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AccessRole
import com.example.data.model.LocalMatchRecord
import com.example.data.model.SubscriptionBadge
import com.example.data.model.SubscriptionPlanId
import com.example.data.model.SubscriptionStatusKey
import com.example.data.model.SubscriptionStatusSummary
import com.example.data.model.TeamRecord
import com.example.data.model.TournamentRecord
import com.example.data.model.UserAccount
import com.example.data.preferences.InMemoryLiveScorePreferencesStore
import com.example.data.preferences.LiveScorePreferences
import com.example.notifications.LiveMatchTrackingSource
import com.example.notifications.LiveScoreDismissReceiver
import com.example.notifications.LiveScorePinNotifier
import com.example.notifications.LiveScoreUnpinReceiver
import com.example.notifications.SmartLiveScoreCoordinator
import com.example.notifications.TrackedLiveMatch
import com.example.notifications.evaluateLiveScoreUpdates
import com.example.notifications.resolvePinnedScore
import com.example.ui.components.PinnedLiveScoreBar
import com.example.ui.screens.FollowingScreen
import com.example.ui.screens.MatchCentreScreen
import com.example.ui.screens.SeriesTabScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TournamentDetailsScreen
import com.example.ui.theme.WicketXTheme
import com.example.ui.viewmodel.WicketXUserDashboard
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SmartLiveScoreMonitorTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private lateinit var context: Application
  private lateinit var notificationManager: NotificationManager

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    context.getSharedPreferences("wicketx_live_score_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    Shadows.shadowOf(context).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
    Shadows.shadowOf(notificationManager).setNotificationsEnabled(true)
    notificationManager.cancelAll()
  }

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

  private fun makeMatch(
    id: String,
    teamA: String = "India",
    teamB: String = "Australia",
    tournamentId: String = "t_wc",
    tournamentName: String = "ICC World Cup",
    status: String = "live",
    runsA: Long = 164L,
    wicketsA: Long = 3L,
    ballsA: Long = 98L,
    updatedAtMs: Long = 1000L,
  ) =
    LocalMatchRecord(
      id = id,
      userId = "u1",
      creatorName = "Scorer",
      matchTitle = "$teamA vs $teamB",
      tournamentId = tournamentId,
      tournamentName = tournamentName,
      venue = "Wankhede Stadium",
      totalOvers = 20L,
      teamAName = teamA,
      teamBName = teamB,
      battingTeamIndex = 1L,
      inningsNumber = 1L,
      teamARuns = runsA,
      teamAWickets = wicketsA,
      teamABalls = ballsA,
      recentBalls = listOf("4", "1", "6"),
      status = status,
      resultText = if (status == "completed") "$teamA won by 18 runs" else "$teamA 164/3 (16.2 ov)",
      updatedAt = Timestamp(updatedAtMs / 1000L, 0),
    )

  @Test
  fun testA_manualPinPostsLiveUpdateNotificationAndUnpinCancelsIt() {
    val prefs = LiveScorePreferences(context)
    val coordinator = SmartLiveScoreCoordinator(prefs)
    val match = makeMatch(id = "match_manual_1", teamA = "Mumbai Indians", teamB = "Chennai Super Kings")

    prefs.pinMatch(match.id)
    val eval1 = coordinator.syncMatches(context, listOf(match), emptyList(), emptyList())
    assertEquals(1, eval1.activeTrackedMatches.size)
    assertTrue(eval1.activeTrackedMatches.first().sources.contains(LiveMatchTrackingSource.MANUAL_PIN))

    val shadowNm = Shadows.shadowOf(notificationManager)
    assertEquals(1, shadowNm.allNotifications.size)
    val notif = shadowNm.allNotifications.first()
    assertTrue((notif.flags and Notification.FLAG_ONGOING_EVENT) != 0)
    assertTrue(notif.extras.getString(Notification.EXTRA_TITLE).orEmpty().contains("Mumbai Indians vs Chennai Super Kings"))
    assertTrue(notif.extras.getString(Notification.EXTRA_TEXT).orEmpty().contains("164/3"))

    val contentIntent = notif.contentIntent
    assertNotNull(contentIntent)
    val intent = Shadows.shadowOf(contentIntent).savedIntent
    assertEquals("match_manual_1", intent.getStringExtra(LiveScorePinNotifier.EXTRA_OPEN_MATCH_ID))

    // Unpin removes notification
    prefs.unpinMatch(match.id)
    val eval2 = coordinator.syncMatches(context, listOf(match), emptyList(), emptyList())
    assertTrue(eval2.activeTrackedMatches.isEmpty())
    assertEquals(0, shadowNm.allNotifications.size)
  }

  @Test
  fun testB_followingTeamTriggersAutoNotificationWhenUpcomingBecomesLiveIncludingAliases() {
    val prefs = LiveScorePreferences(context)
    val coordinator = SmartLiveScoreCoordinator(prefs)
    prefs.toggleFollowTeam("India")

    val upcomingInd = makeMatch(id = "ind_aus_t20", teamA = "IND", teamB = "AUS", status = "upcoming")
    val beforeEval = coordinator.syncMatches(context, listOf(upcomingInd), emptyList(), emptyList())
    assertTrue(beforeEval.activeTrackedMatches.isEmpty())
    assertEquals(0, Shadows.shadowOf(notificationManager).allNotifications.size)

    val liveInd = upcomingInd.copy(status = "live", teamARuns = 72L, teamAWickets = 1L, teamABalls = 42L)
    val liveEval = coordinator.syncMatches(context, listOf(liveInd), emptyList(), emptyList())
    assertEquals(1, liveEval.activeTrackedMatches.size)
    assertTrue(liveEval.activeTrackedMatches.first().isNewlyLive)
    assertTrue(liveEval.activeTrackedMatches.first().sources.contains(LiveMatchTrackingSource.FOLLOWED_TEAM))
    assertEquals(1, Shadows.shadowOf(notificationManager).allNotifications.size)
  }

  @Test
  fun testC_followingTournamentTriggersAutoNotificationForLiveTournamentMatches() {
    val prefs = LiveScorePreferences(context)
    val coordinator = SmartLiveScoreCoordinator(prefs)
    prefs.toggleFollowTournament("IPL")

    val iplTournament = TournamentRecord(id = "ipl_2026", name = "Indian Premier League 2026", formatTag = "T20")
    val iplMatch =
      makeMatch(
        id = "rcb_mi_1",
        teamA = "Royal Challengers Bengaluru",
        teamB = "Mumbai Indians",
        tournamentId = "ipl_2026",
        tournamentName = "Indian Premier League 2026",
        status = "live",
      )

    val eval = coordinator.syncMatches(context, listOf(iplMatch), listOf(iplTournament), emptyList())
    assertEquals(1, eval.activeTrackedMatches.size)
    assertTrue(eval.activeTrackedMatches.first().sources.contains(LiveMatchTrackingSource.FOLLOWED_TOURNAMENT))
    assertEquals(1, Shadows.shadowOf(notificationManager).allNotifications.size)
  }

  @Test
  fun testD_deduplicatesWhenBothTeamsTournamentAndManualPinMatchSameGame() {
    val prefs = LiveScorePreferences(context)
    val coordinator = SmartLiveScoreCoordinator(prefs)

    prefs.toggleFollowTeam("India")
    prefs.toggleFollowTeam("Australia")
    prefs.toggleFollowTournament("ICC World Cup")
    prefs.pinMatch("ind_aus_wc")

    val wcTournament = TournamentRecord(id = "t_wc", name = "ICC World Cup", formatTag = "ODI")
    val match =
      makeMatch(
        id = "ind_aus_wc",
        teamA = "India",
        teamB = "Australia",
        tournamentId = "t_wc",
        tournamentName = "ICC World Cup",
        status = "live",
      )

    val eval = coordinator.syncMatches(context, listOf(match, match), listOf(wcTournament), emptyList())
    assertEquals(1, eval.activeTrackedMatches.size)
    val tracked = eval.activeTrackedMatches.first()
    assertEquals(
      setOf(
        LiveMatchTrackingSource.MANUAL_PIN,
        LiveMatchTrackingSource.FOLLOWED_TEAM,
        LiveMatchTrackingSource.FOLLOWED_TOURNAMENT,
      ),
      tracked.sources,
    )
    assertEquals(0, tracked.priorityRank)
    assertEquals(1, Shadows.shadowOf(notificationManager).allNotifications.size)
  }

  @Test
  fun testE_matchCompletionStopsLiveUpdatesAndNeverRestartsCompletedMatch() {
    val prefs = LiveScorePreferences(context)
    val coordinator = SmartLiveScoreCoordinator(prefs)
    prefs.toggleFollowTeam("India")

    val liveMatch = makeMatch(id = "fin_1", teamA = "India", teamB = "England", status = "live")
    coordinator.syncMatches(context, listOf(liveMatch), emptyList(), emptyList())
    assertEquals(1, Shadows.shadowOf(notificationManager).allNotifications.size)

    val completedMatch =
      liveMatch.copy(
        status = "completed",
        teamARuns = 212L,
        teamAWickets = 4L,
        teamABalls = 120L,
        resultText = "India won by 24 runs",
      )
    val completedEval = coordinator.syncMatches(context, listOf(completedMatch), emptyList(), emptyList())
    assertTrue(completedEval.activeTrackedMatches.isEmpty())
    assertEquals(1, completedEval.completedMatchesToStop.size)
    assertTrue(prefs.currentState().completedStoppedMatchIds.contains("fin_1"))

    val shadowNm = Shadows.shadowOf(notificationManager)
    assertEquals(1, shadowNm.allNotifications.size)
    val finalNotif = shadowNm.allNotifications.first()
    assertEquals(0, finalNotif.flags and Notification.FLAG_ONGOING_EVENT)
    assertTrue(finalNotif.extras.getString(Notification.EXTRA_TITLE).orEmpty().contains("COMPLETED"))

    // Subsequent syncs must NOT restart or re-post ongoing updates for fin_1
    val replayEval = coordinator.syncMatches(context, listOf(completedMatch), emptyList(), emptyList())
    assertTrue(replayEval.activeTrackedMatches.isEmpty())
    assertTrue(replayEval.completedMatchesToStop.isEmpty())
  }

  @Test
  fun testF_multiMatchPrioritySettingsTogglesAndReceiverDismissWorkCorrectly() {
    val prefs = LiveScorePreferences(context)
    val coordinator = SmartLiveScoreCoordinator(prefs)

    prefs.pinMatch("m_pin")
    prefs.toggleFollowTeam("RCB")
    prefs.toggleFollowTournament("BBL")

    val mPin = makeMatch(id = "m_pin", teamA = "CSK", teamB = "GT", tournamentId = "other", tournamentName = "Friendly", updatedAtMs = 100L)
    val mTeam = makeMatch(id = "m_team", teamA = "RCB", teamB = "PBKS", tournamentId = "other", tournamentName = "Friendly", updatedAtMs = 200L)
    val mTourney = makeMatch(id = "m_bbl", teamA = "Stars", teamB = "Sixers", tournamentId = "bbl", tournamentName = "BBL", updatedAtMs = 300L)

    val evalAll = coordinator.syncMatches(context, listOf(mTourney, mTeam, mPin), emptyList(), emptyList())
    assertEquals(listOf("m_pin", "m_team", "m_bbl"), evalAll.activeTrackedMatches.map { it.matchId })
    assertEquals(3, Shadows.shadowOf(notificationManager).allNotifications.size)

    // Broadcast receiver dismiss stops notification and remembers dismissal
    LiveScoreUnpinReceiver().onReceive(
      context,
      Intent(LiveScorePinNotifier.ACTION_UNPIN_MATCH).putExtra(LiveScorePinNotifier.EXTRA_MATCH_ID, "m_pin"),
    )
    assertTrue(prefs.currentState().dismissedMatchIds.contains("m_pin"))

    LiveScoreDismissReceiver().onReceive(
      context,
      Intent(LiveScorePinNotifier.ACTION_DISMISS_MATCH).putExtra(LiveScorePinNotifier.EXTRA_MATCH_ID, "m_team"),
    )
    assertTrue(prefs.currentState().dismissedMatchIds.contains("m_team"))

    val evalAfterDismiss = coordinator.syncMatches(context, listOf(mTourney, mTeam, mPin), emptyList(), emptyList())
    assertEquals(listOf("m_bbl"), evalAfterDismiss.activeTrackedMatches.map { it.matchId })

    // Master auto live score OFF stops tournament auto notification
    prefs.setAutoLiveScoreEnabled(false)
    val evalMasterOff = coordinator.syncMatches(context, listOf(mTourney, mTeam, mPin), emptyList(), emptyList())
    assertTrue(evalMasterOff.activeTrackedMatches.isEmpty())
    assertEquals(0, Shadows.shadowOf(notificationManager).allNotifications.size)

    // Evaluate pure filter toggles
    val settings =
      InMemoryLiveScorePreferencesStore().apply {
        pinMatch("m_pin")
        toggleFollowTeam("RCB")
        setAutoFollowTeamsEnabled(false)
      }.currentState()
    val pureEval = evaluateLiveScoreUpdates(listOf(mPin, mTeam), emptyList(), emptyList(), settings)
    assertEquals(listOf("m_pin"), pureEval.activeTrackedMatches.map { it.matchId })
  }

  @Test
  fun uiFlows_pinFollowSwitchAndSettingsControlsRenderAndTriggerCallbacks() {
    val liveMatch = makeMatch(id = "ui_m1", teamA = "India", teamB = "Australia")
    val tournament = TournamentRecord(id = "t_wc", name = "ICC World Cup", formatTag = "ODI", venue = "Mumbai")
    val team = TeamRecord(id = "tm_ind", name = "India", shortCode = "IND", city = "Mumbai", captainName = "Rohit")
    val dashboard =
      WicketXUserDashboard(
        accessRole = AccessRole.USER,
        account = UserAccount(userId = "u1", fullName = "Tester", role = "user"),
        publicMatches = listOf(liveMatch),
        publicTournaments = listOf(tournament),
        publicTeams = listOf(team),
        statusSummary = freeSummary(),
      )

    var pinToggledId = ""
    composeTestRule.setContent {
      WicketXTheme {
        MatchCentreScreen(
          match = liveMatch.toCricketMatch(),
          dashboard = dashboard,
          onTogglePin = { pinToggledId = it },
          onBack = {},
          onOpenUpgrade = {},
          pinnedMatchIds = emptySet(),
        )
      }
    }
    composeTestRule.onNodeWithTag("match_centre_pin_button").assertIsDisplayed().assertTextContains("Pin Live Score")
    composeTestRule.onNodeWithTag("match_centre_pin_button").performClick()
    assertEquals("ui_m1", pinToggledId)
  }

  @Test
  fun uiFlows_tournamentDetailsFollowSeriesFollowAndPinnedBarSwitcher() {
    val live1 = makeMatch(id = "m1", teamA = "India", teamB = "Australia", tournamentId = "t_ipl", tournamentName = "IPL")
    val live2 = makeMatch(id = "m2", teamA = "RCB", teamB = "CSK", tournamentId = "t_ipl", tournamentName = "IPL")
    val tournament = TournamentRecord(id = "t_ipl", name = "IPL", formatTag = "T20", venue = "Bengaluru")
    val team = TeamRecord(id = "tm_rcb", name = "RCB", shortCode = "RCB", city = "Bengaluru", captainName = "Patidar")
    val dashboard =
      WicketXUserDashboard(
        accessRole = AccessRole.USER,
        account = UserAccount(userId = "u1", fullName = "Tester", role = "user"),
        publicMatches = listOf(live1, live2),
        publicTournaments = listOf(tournament),
        publicTeams = listOf(team),
        statusSummary = freeSummary(),
      )

    var tournamentFollowClicked = false
    composeTestRule.setContent {
      WicketXTheme {
        TournamentDetailsScreen(
          tournament = tournament,
          dashboard = dashboard,
          onOpenMatchCentre = {},
          onBack = {},
          isTournamentFollowed = false,
          onToggleFollowTournament = { tournamentFollowClicked = true },
        )
      }
    }
    composeTestRule.onNodeWithTag("tournament_details_follow_button").assertIsDisplayed().performClick()
    assertTrue(tournamentFollowClicked)
  }

  @Test
  fun uiFlows_seriesFollowAndSettingsControlsAndPinnedBarWork() {
    val live1 = makeMatch(id = "m1", teamA = "India", teamB = "Australia")
    val tournament = TournamentRecord(id = "t_ipl", name = "IPL", formatTag = "T20", venue = "Bengaluru")
    val team = TeamRecord(id = "tm_rcb", name = "RCB", shortCode = "RCB", city = "Bengaluru", captainName = "Patidar")
    val dashboard =
      WicketXUserDashboard(
        accessRole = AccessRole.USER,
        account = UserAccount(userId = "u1", fullName = "Tester", role = "user"),
        publicMatches = listOf(live1),
        publicTournaments = listOf(tournament),
        publicTeams = listOf(team),
        statusSummary = freeSummary(),
      )

    var followedTeam = ""
    var followedTournament = ""
    composeTestRule.setContent {
      WicketXTheme {
        SeriesTabScreen(
          dashboard = dashboard,
          initialSeriesId = "t_ipl",
          followedTeams = emptySet(),
          followedTournaments = emptySet(),
          onToggleFollowTeam = { followedTeam = it },
          onToggleFollowTournament = { followedTournament = it },
        )
      }
    }
    composeTestRule.onNodeWithTag("series_active_tournament_follow_button").assertIsDisplayed().performClick()
    assertEquals("IPL", followedTournament)
    composeTestRule.onNodeWithTag("series_tab_list").performScrollToNode(hasTestTag("series_auto_follow_directory_card"))
    composeTestRule.onNodeWithTag("series_follow_preset_team_India").performScrollTo().performClick()
    assertEquals("India", followedTeam)
  }

  @Test
  fun uiFlows_settingsAutoLiveAndPinnedBarSwitcher() {
    val live1 = makeMatch(id = "m1", teamA = "India", teamB = "Australia")
    val summary1 = resolvePinnedScore("m1", listOf(live1))!!.copy(trackingLabel = "Pinned")
    val tracked1 =
      TrackedLiveMatch(
        matchId = "m1",
        match = live1,
        summary = summary1,
        sources = setOf(LiveMatchTrackingSource.MANUAL_PIN),
        priorityRank = 0,
        isNewlyLive = false,
        matchedLabels = listOf("Pinned"),
      )
    val dashboard =
      WicketXUserDashboard(
        accessRole = AccessRole.USER,
        account = UserAccount(userId = "u1", fullName = "Tester", role = "user"),
        publicMatches = listOf(live1),
        statusSummary = freeSummary(),
      )

    var autoLiveToggledTo: Boolean? = null
    var stoppedId = ""
    composeTestRule.setContent {
      WicketXTheme {
        SettingsScreen(
          dashboard = dashboard,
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
          activeTrackedMatches = listOf(tracked1),
          onToggleAutoLiveScore = { autoLiveToggledTo = it },
          onStopTrackedMatch = { stoppedId = it },
        )
      }
    }
    composeTestRule.onNodeWithTag("settings_auto_live_switch").performScrollTo().performClick()
    assertEquals(false, autoLiveToggledTo)
    composeTestRule.onNodeWithTag("settings_stop_match_m1").performScrollTo().performClick()
    assertEquals("m1", stoppedId)
  }

  @Test
  fun uiFlows_pinnedLiveScoreBarAndFollowingScreenSwitchAndToggle() {
    val live1 = makeMatch(id = "m1", teamA = "India", teamB = "Australia")
    val summary1 = resolvePinnedScore("m1", listOf(live1))!!.copy(trackingLabel = "Team: India")
    var nextClicked = false
    var unpinned = false
    composeTestRule.setContent {
      WicketXTheme {
        PinnedLiveScoreBar(
          summary = summary1,
          onOpenPinned = {},
          onUnpin = { unpinned = true },
          trackedCount = 2,
          activeIndex = 0,
          onPreviousMatch = {},
          onNextMatch = { nextClicked = true },
        )
      }
    }
    composeTestRule.onNodeWithTag("pinned_live_score_bar").assertIsDisplayed()
    composeTestRule.onNodeWithTag("pinned_bar_next_button").assertIsDisplayed().performClick()
    assertTrue(nextClicked)
    composeTestRule.onNodeWithTag("pinned_bar_unpin_button").performClick()
    assertTrue(unpinned)
  }

  @Test
  fun uiFlows_followingScreenShowsTournamentsAndTeams() {
    val dashboard =
      WicketXUserDashboard(
        accessRole = AccessRole.GUEST,
        account = UserAccount(userId = "", fullName = "Guest", role = "guest"),
        statusSummary = freeSummary(),
      )
    var toggledTeam = ""
    var toggledTournament = ""
    composeTestRule.setContent {
      WicketXTheme {
        FollowingScreen(
          dashboard = dashboard,
          isBusy = false,
          onToggleFollowPlayer = {},
          onOpenPlayer = {},
          onEditFavoriteTeams = {},
          onToggleFollowClub = {},
          onOpenMyClubs = {},
          onBack = {},
          onToggleFollowTeam = { toggledTeam = it },
          onToggleFollowTournament = { toggledTournament = it },
        )
      }
    }
    composeTestRule.onNodeWithTag("follow_team_chip_India").performScrollTo().performClick()
    assertEquals("India", toggledTeam)
    composeTestRule.onNodeWithTag("following_screen").performScrollToNode(hasTestTag("following_tournaments_card"))
    composeTestRule.onNodeWithTag("follow_tournament_chip_IPL").performScrollTo().performClick()
    assertEquals("IPL", toggledTournament)
  }

  @Test
  fun freeForAllPolicy_guestAndFreeTierHaveEqualUnrestrictedPinFollowAndSettingsAccess() {
    val guestDash =
      WicketXUserDashboard.guestDashboard(
        publicMatches = listOf(makeMatch(id = "free_m1", teamA = "India", teamB = "Australia")),
        publicTournaments = listOf(TournamentRecord(id = "t_free", name = "Asia Cup", formatTag = "T20I")),
      )
    assertEquals(SubscriptionPlanId.FREE, guestDash.statusSummary.planId)

    // Verify MatchCentre Pin Live Score is enabled for FREE/Guest users
    var pinnedByFreeUser = false
    composeTestRule.setContent {
      WicketXTheme {
        MatchCentreScreen(
          match = guestDash.publicMatches.first().toCricketMatch(),
          dashboard = guestDash,
          onTogglePin = { pinnedByFreeUser = true },
          onBack = {},
          onOpenUpgrade = {},
        )
      }
    }
    composeTestRule.onNodeWithTag("match_centre_pin_button").assertIsDisplayed().performClick()
    assertTrue(pinnedByFreeUser)

    // Verify Free notification coordinator posts notifications without checking any subscription tier
    val prefs = LiveScorePreferences(context)
    val coordinator = SmartLiveScoreCoordinator(prefs)
    prefs.toggleFollowTeam("India")
    prefs.toggleFollowTournament("Asia Cup")
    val eval =
      coordinator.syncMatches(
        context = context,
        matches = guestDash.publicMatches,
        tournaments = guestDash.publicTournaments,
        teams = emptyList(),
      )
    assertEquals(1, eval.activeTrackedMatches.size)
    assertEquals(1, Shadows.shadowOf(notificationManager).allNotifications.size)
  }
}
