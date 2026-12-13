package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.printToString
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.Menu
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AccessRole
import com.example.data.model.ClubRecord
import com.example.data.model.LocalMatchRecord
import com.example.data.model.PlayerProfileRecord
import com.example.data.model.SubscriptionBadge
import com.example.data.model.SubscriptionCatalog
import com.example.data.model.SubscriptionPlanId
import com.example.data.model.SubscriptionStatusKey
import com.example.data.model.SubscriptionStatusSummary
import com.example.data.model.SupportTicket
import com.example.data.model.TeamRecord
import com.example.data.model.TournamentRecord
import com.example.data.model.UserAccount
import com.example.ui.screens.FollowingScreen
import com.example.ui.screens.MoreMenuOption
import com.example.ui.screens.MyClubsScreen
import com.example.ui.screens.MyMatchesScreen
import com.example.ui.screens.MyTeamsScreen
import com.example.ui.screens.MyTournamentsScreen
import com.example.ui.screens.RegisterClubScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SupportScreen
import com.example.ui.screens.WicketXMoreMenuSheet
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
class MoreMenuAndVersionTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private fun sampleDashboard(
    uid: String = "user-123",
    matches: List<LocalMatchRecord> = emptyList(),
    tournaments: List<TournamentRecord> = emptyList(),
    teams: List<TeamRecord> = emptyList(),
    clubs: List<ClubRecord> = emptyList(),
    players: List<PlayerProfileRecord> = emptyList(),
    tickets: List<SupportTicket> = emptyList(),
  ): WicketXUserDashboard {
    val freePlan = SubscriptionCatalog.findPlan(SubscriptionPlanId.FREE)
    return WicketXUserDashboard(
      accessRole = AccessRole.USER,
      account =
        UserAccount(
          userId = uid,
          fullName = "Aarav Sharma",
          email = "aarav@example.com",
          favoriteTeams = listOf("India", "RCB"),
          favoritePlayers = listOf("Virat Kohli"),
          followedClubIds = clubs.take(1).map { it.id },
          playerUniqueId = "WX-AARAV1",
        ),
      publicMatches = matches,
      publicTournaments = tournaments,
      publicTeams = teams,
      publicClubs = clubs,
      publicPlayers = players,
      supportTickets = tickets,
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
  fun bottomNavigationTabsAreExactInOrder() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val expectedOrder =
      listOf(
        WicketXTab.HOME,
        WicketXTab.MATCHES,
        WicketXTab.SERIES,
        WicketXTab.NEWS,
        WicketXTab.MORE,
      )
    assertEquals(expectedOrder, WicketXTab.entries)
    val labels = WicketXTab.entries.map { context.getString(it.labelRes) }
    assertEquals(listOf("Home", "Match", "Series", "News", "More"), labels)
    assertEquals(Icons.Filled.Menu, WicketXTab.MORE.selectedIcon)
    assertEquals(Icons.Outlined.Menu, WicketXTab.MORE.unselectedIcon)
  }

  @Test
  fun moreMenuOptionsMatchExactListAndOrder() {
    val expectedLabels =
      listOf(
        "My Profile",
        "My Matches",
        "My Tournaments",
        "Profile",
        "My Teams",
        "My Clubs",
        "Start Match",
        "Create Tournament",
        "Register As Club",
        "Following",
        "Settings",
        "Support",
      )
    assertEquals(12, MoreMenuOption.entries.size)
    assertEquals(expectedLabels, MoreMenuOption.entries.map { it.label })
  }

  @Test
  fun dynamicVersionReadsFromPackageJsonAndBuildConfig() {
    assertEquals(BuildConfig.APP_VERSION, AppVersionInfo.currentVersion)
    assertTrue(AppVersionInfo.isValidSemanticVersion(AppVersionInfo.currentVersion))

    assertEquals("1.2.0", AppVersionInfo.parseVersionFromPackageJson("""{"name":"wicketx","version":"1.2.0"}"""))
    assertEquals("1.3.0", AppVersionInfo.parseVersionFromPackageJson("""{ "version": "1.3.0" }"""))
    assertEquals("1.3.1", AppVersionInfo.parseVersionFromPackageJson("""{"version":"1.3.1"}"""))
    assertEquals("2.0.0", AppVersionInfo.parseVersionFromPackageJson("""{"version":"2.0.0"}"""))
    assertNull(AppVersionInfo.parseVersionFromPackageJson("""{"version":"invalid"}"""))
  }

  @Test
  fun moreMenuSheetDisplaysAllTwelveOptionsVersionAndFiresClicks() {
    val clickedOptions = mutableListOf<MoreMenuOption>()
    composeTestRule.setContent {
      WicketXTheme {
        WicketXMoreMenuSheet(
          visible = true,
          userDisplayName = "Aarav Sharma",
          isGuest = false,
          badge = SubscriptionBadge("PRO", "pro"),
          onOptionClick = { clickedOptions.add(it) },
          onDismiss = {},
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("more_menu_sheet").assertIsDisplayed()
    composeTestRule
      .onNodeWithTag("more_menu_version_text")
      .assertIsDisplayed()
      .assertTextEquals("Version ${AppVersionInfo.currentVersion}")

    MoreMenuOption.entries.forEach { option ->
      val tag = "more_menu_item_${option.testTagSuffix}"
      composeTestRule.onNodeWithTag("more_menu_options_list").performScrollToNode(hasTestTag(tag))
      composeTestRule.onNodeWithTag(tag).performClick()
      composeTestRule.waitForIdle()
    }

    assertEquals(MoreMenuOption.entries, clickedOptions)
  }

  @Test
  fun myMatchesScreenFiltersToSignedInUserMatches() {
    val owned =
      LocalMatchRecord(
        id = "m-own",
        userId = "user-123",
        matchTitle = "Royal XI vs Tigers",
        teamAName = "Royal XI",
        teamBName = "Tigers",
        status = "live",
      )
    val others =
      LocalMatchRecord(
        id = "m-other",
        userId = "other-999",
        matchTitle = "External Match",
        teamAName = "Alpha",
        teamBName = "Beta",
        status = "live",
      )

    composeTestRule.setContent {
      WicketXTheme {
        MyMatchesScreen(
          dashboard = sampleDashboard(matches = listOf(owned, others)),
          onOpenMatchCentre = {},
          onOpenScorer = {},
          onTogglePin = {},
          onToggleReminder = {},
          onDeleteMatch = {},
          onViewTournament = {},
          onBack = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("match_card_m-own").assertIsDisplayed()
    composeTestRule.onNodeWithTag("match_card_m-other").assertDoesNotExist()
  }

  @Test
  fun myTournamentsFiltersByOwner() {
    val ownTournament =
      TournamentRecord(
        id = "t-own",
        name = "Kolkata Club Cup",
        organizerUid = "user-123",
        status = "open",
      )
    val otherTournament =
      TournamentRecord(
        id = "t-other",
        name = "Other City Cup",
        organizerUid = "other-999",
        status = "open",
      )

    composeTestRule.setContent {
      WicketXTheme {
        MyTournamentsScreen(
          dashboard = sampleDashboard(tournaments = listOf(ownTournament, otherTournament)),
          isBusy = false,
          onCreateTournament = {},
          onViewTournament = {},
          onUpdateStatus = { _, _ -> },
          onDeleteTournament = {},
          onScoreTournamentMatch = {},
          onBack = {},
        )
      }
    }
    composeTestRule.onNodeWithTag("my_tournament_card_t-own").assertIsDisplayed()
    composeTestRule.onNodeWithTag("my_tournament_card_t-other").assertDoesNotExist()
  }

  @Test
  fun myTeamsFiltersByOwner() {
    val ownTeam = TeamRecord(id = "team-own", name = "Metro XI", shortCode = "MXI", ownerUserId = "user-123")
    val otherTeam = TeamRecord(id = "team-other", name = "Other XI", shortCode = "OXI", ownerUserId = "other-999")

    composeTestRule.setContent {
      WicketXTheme {
        MyTeamsScreen(
          dashboard = sampleDashboard(teams = listOf(ownTeam, otherTeam)),
          isBusy = false,
          onCreateTeam = { _, _, _, _ -> },
          onDeleteTeam = {},
          onBack = {},
        )
      }
    }
    composeTestRule.onNodeWithTag("my_team_card_team-own").assertIsDisplayed()
    composeTestRule.onNodeWithTag("my_team_card_team-other").assertDoesNotExist()
  }

  @Test
  fun registerClubFormValidatesAndSubmitsClubData() {
    var submittedName = ""
    var submittedCity = ""
    composeTestRule.setContent {
      WicketXTheme {
        RegisterClubScreen(
          isBusy = false,
          onSubmitClub = { name, _, city, _, _, _ ->
            submittedName = name
            submittedCity = city
          },
          onBack = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("register_club_name_input").performTextInput("Eden Strikers Club")
    composeTestRule.onNodeWithTag("register_club_city_input").performScrollTo().performTextInput("Kolkata")
    composeTestRule.onNodeWithTag("register_club_submit_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    assertEquals("Eden Strikers Club", submittedName)
    assertEquals("Kolkata", submittedCity)
  }

  @Test
  fun myClubsRendersAssociatedClub() {
    val club =
      ClubRecord(
        id = "club-1",
        name = "Bengal Cricket Club",
        shortCode = "BCC",
        city = "Kolkata",
        ownerUserId = "user-123",
        ownerName = "Aarav Sharma",
        memberUserIds = listOf("user-123"),
      )
    composeTestRule.setContent {
      WicketXTheme {
        MyClubsScreen(
          dashboard = sampleDashboard(clubs = listOf(club)),
          isBusy = false,
          onRegisterClub = {},
          onToggleFollowClub = {},
          onDeleteClub = {},
          onBack = {},
        )
      }
    }
    composeTestRule.onNodeWithTag("club_card_club-1").assertIsDisplayed()
  }

  @Test
  fun followingScreenRendersPlayersTeamsAndClubs() {
    val club =
      ClubRecord(
        id = "club-1",
        name = "Bengal Cricket Club",
        shortCode = "BCC",
        city = "Kolkata",
        ownerUserId = "user-123",
        ownerName = "Aarav Sharma",
        memberUserIds = listOf("user-123"),
      )
    composeTestRule.setContent {
      WicketXTheme {
        FollowingScreen(
          dashboard = sampleDashboard(clubs = listOf(club)),
          isBusy = false,
          onToggleFollowPlayer = {},
          onOpenPlayer = {},
          onEditFavoriteTeams = {},
          onToggleFollowClub = {},
          onOpenMyClubs = {},
          onBack = {},
        )
      }
    }
    composeTestRule.onNodeWithTag("following_players_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("following_teams_card").performScrollTo()
    composeTestRule.onNodeWithTag("following_teams_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("following_screen").performScrollToNode(hasTestTag("following_clubs_card"))
    composeTestRule.onNodeWithTag("following_clubs_card").assertIsDisplayed()
  }

  @Test
  fun settingsScreenDisplaysDynamicAppVersion() {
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
        )
      }
    }
    composeTestRule.onNodeWithTag("settings_app_version").performScrollTo().assertTextEquals(AppVersionInfo.currentVersion)
  }

  @Test
  fun supportScreenRendersTickets() {
    val ticket =
      SupportTicket(
        id = "tick-1",
        userId = "user-123",
        subject = "Player ID Sync",
        message = "Need help linking match stats",
        status = "open",
      )
    composeTestRule.setContent {
      WicketXTheme {
        SupportScreen(
          dashboard = sampleDashboard(tickets = listOf(ticket)),
          isBusy = false,
          onSubmitTicket = { _, _, _, _ -> },
          onOpenUpgradePlans = {},
          onRequestSignIn = {},
          onBack = {},
        )
      }
    }
    composeTestRule.onNodeWithTag("support_screen").performScrollToNode(hasTestTag("support_ticket_tick-1"))
    composeTestRule.onNodeWithTag("support_ticket_tick-1").assertIsDisplayed()
  }

  @Test
  fun supportScreenAllowsGuestAccessToPublicEmailAndHelpWithoutPhoneNumbers() {
    val freePlan = SubscriptionCatalog.findPlan(SubscriptionPlanId.FREE)
    val guestDashboard =
      WicketXUserDashboard(
        accessRole = AccessRole.GUEST,
        account = UserAccount(userId = "", fullName = "Guest Explorer", role = "guest"),
        statusSummary =
          SubscriptionStatusSummary(
            planId = SubscriptionPlanId.FREE,
            planName = freePlan.name,
            badge = SubscriptionBadge("GUEST", "free"),
            statusKey = SubscriptionStatusKey.NONE,
            statusMessage = "Guest Mode",
            priceDisplay = freePlan.priceDisplay,
            startedAtMs = 0L,
            expiresAtMs = 0L,
            cancelAtPeriodEnd = false,
            unlockedFeatures = emptyList(),
            demoMode = true,
            activeSubscriptionDocId = null,
          ),
      )

    composeTestRule.setContent {
      WicketXTheme {
        SupportScreen(
          dashboard = guestDashboard,
          isBusy = false,
          onSubmitTicket = { _, _, _, _ -> },
          onOpenUpgradePlans = {},
          onRequestSignIn = {},
          onBack = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("support_public_contact_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("support_official_email_text").assertTextEquals("support.wicketx@gmail.com")
    composeTestRule.onNodeWithTag("support_email_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("support_copy_email_button").performClick()
    composeTestRule.onNodeWithTag("support_email_feedback_text").assertTextEquals("Copied support.wicketx@gmail.com")

    composeTestRule.onNodeWithTag("support_screen").performScrollToNode(hasTestTag("support_help_guide_card"))
    composeTestRule.onNodeWithTag("support_help_guide_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("support_faq_item_1").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("support_faq_item_1").performScrollTo()
    composeTestRule.onNodeWithTag("support_faq_body_1", useUnmergedTree = true).assertIsDisplayed()

    composeTestRule.onNodeWithTag("support_screen").performScrollToNode(hasTestTag("support_ticket_form_card"))
    composeTestRule.onNodeWithTag("support_guest_sign_in_button").performScrollTo().assertIsDisplayed()

    assertEquals(0, composeTestRule.onAllNodesWithText("8918633570", substring = true).fetchSemanticsNodes().size)
    assertEquals(0, composeTestRule.onAllNodesWithText("phone", substring = true, ignoreCase = true).fetchSemanticsNodes().size)
  }

  @Test
  fun supportScreenPremiumUserSeesEmailOnlyWithNoPhoneNumber() {
    val premiumPlan = SubscriptionCatalog.findPlan(SubscriptionPlanId.PREMIUM_YEARLY)
    val premiumDashboard =
      sampleDashboard().copy(
        statusSummary =
          SubscriptionStatusSummary(
            planId = SubscriptionPlanId.PREMIUM_YEARLY,
            planName = premiumPlan.name,
            badge = SubscriptionBadge("PREMIUM", "premium"),
            statusKey = SubscriptionStatusKey.ACTIVE,
            statusMessage = "Active",
            priceDisplay = premiumPlan.priceDisplay,
            startedAtMs = 1L,
            expiresAtMs = Long.MAX_VALUE,
            cancelAtPeriodEnd = false,
            unlockedFeatures = listOf("Priority customer support"),
            demoMode = true,
            activeSubscriptionDocId = "sub-1",
          ),
      )

    composeTestRule.setContent {
      WicketXTheme {
        SupportScreen(
          dashboard = premiumDashboard,
          isBusy = false,
          onSubmitTicket = { _, _, _, _ -> },
          onOpenUpgradePlans = {},
          onRequestSignIn = {},
          onBack = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("support_official_email_text").assertTextEquals("support.wicketx@gmail.com")
    composeTestRule.onNodeWithTag("support_screen").performScrollToNode(hasTestTag("support_priority_card"))
    composeTestRule.onNodeWithTag("support_priority_card").assertIsDisplayed()

    val treeText = composeTestRule.onRoot().printToString()
    assertTrue(!treeText.contains("8918633570"))
    assertEquals(0, composeTestRule.onAllNodesWithText("phone", substring = true, ignoreCase = true).fetchSemanticsNodes().size)
  }
}
