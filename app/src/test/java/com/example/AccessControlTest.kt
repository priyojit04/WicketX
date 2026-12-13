package com.example

import com.example.data.model.AccessRole
import com.example.data.model.MatchPlayerSlot
import com.example.data.model.PlayerIdCodec
import com.example.data.model.PlayerProfileRecord
import com.example.data.model.SubscriptionBadge
import com.example.data.model.SubscriptionPlanId
import com.example.data.model.SubscriptionStatusKey
import com.example.data.model.SubscriptionStatusSummary
import com.example.data.model.TeamRecord
import com.example.data.model.TournamentRecord
import com.example.data.model.UserAccount
import com.example.ui.viewmodel.WicketXUserDashboard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AccessControlTest {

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

  @Test
  fun guestDashboardIsReadOnlyAndExposesPublicCatalog() {
    val tournament =
      TournamentRecord(
        id = "t1",
        name = "Dhaka Premier Cup",
        formatTag = "T20",
        organizerUid = "user-123",
      )
    val team =
      TeamRecord(
        id = "team-1",
        name = "Bengal Tigers",
        shortCode = "BTG",
        ownerUserId = "user-123",
      )
    val dash =
      WicketXUserDashboard.guestDashboard(
        publicTournaments = listOf(tournament),
        publicTeams = listOf(team),
      )

    assertTrue(dash.isGuest)
    assertFalse(dash.isAuthenticated)
    assertFalse(dash.isAdmin)
    assertEquals(AccessRole.GUEST, dash.accessRole)
    assertEquals("guest", dash.statusSummary.badge.tier)
    assertEquals(1, dash.publicTournaments.size)
    assertEquals(1, dash.publicTeams.size)
    assertFalse(dash.canManageTournament(tournament))
    assertFalse(dash.canManageTeam(team))
  }

  @Test
  fun authenticatedUserManagesOnlyOwnedTournamentsAndTeams() {
    val ownTournament = TournamentRecord(id = "t1", name = "Own Cup", organizerUid = "uid-a")
    val otherTournament = TournamentRecord(id = "t2", name = "Other Cup", organizerUid = "uid-b")
    val ownTeam = TeamRecord(id = "tm1", name = "Own XI", shortCode = "OWN", ownerUserId = "uid-a")
    val otherTeam = TeamRecord(id = "tm2", name = "Rival XI", shortCode = "RIV", ownerUserId = "uid-b")

    val userDash =
      WicketXUserDashboard(
        accessRole = AccessRole.USER,
        account = UserAccount(userId = "uid-a", fullName = "Arjun", role = "user"),
        statusSummary = freeSummary(),
      )

    assertFalse(userDash.isGuest)
    assertTrue(userDash.isAuthenticated)
    assertFalse(userDash.isAdmin)
    assertTrue(userDash.canManageTournament(ownTournament))
    assertFalse(userDash.canManageTournament(otherTournament))
    assertTrue(userDash.canManageTeam(ownTeam))
    assertFalse(userDash.canManageTeam(otherTeam))
  }

  @Test
  fun adminDashboardCanModerateAnyTournamentOrTeam() {
    val foreignTournament = TournamentRecord(id = "t9", name = "Public Cup", organizerUid = "uid-other")
    val foreignTeam = TeamRecord(id = "tm9", name = "Club XI", shortCode = "CLB", ownerUserId = "uid-other")

    val adminDash =
      WicketXUserDashboard(
        accessRole = AccessRole.ADMIN,
        account = UserAccount(userId = "admin-1", fullName = "WicketX Admin", role = "admin"),
        statusSummary = freeSummary(),
      )

    assertFalse(adminDash.isGuest)
    assertTrue(adminDash.isAuthenticated)
    assertTrue(adminDash.isAdmin)
    assertTrue(adminDash.canManageTournament(foreignTournament))
    assertTrue(adminDash.canManageTeam(foreignTeam))
  }

  @Test
  fun canManageMatchEnforcesCreatorOrAdminOwnership() {
    val priyojitMatch =
      com.example.data.model.LocalMatchRecord(
        id = "m_priyojit",
        userId = "uid-priyojit",
        creatorName = "Priyojit",
        matchTitle = "Priyojit XI vs Star XI",
      )
    val guestDash = WicketXUserDashboard.guestDashboard(publicMatches = listOf(priyojitMatch))
    val priyojitDash =
      WicketXUserDashboard(
        accessRole = AccessRole.USER,
        account = UserAccount(userId = "uid-priyojit", fullName = "Priyojit", role = "user"),
        publicMatches = listOf(priyojitMatch),
        statusSummary = freeSummary(),
      )
    val ramDash =
      WicketXUserDashboard(
        accessRole = AccessRole.USER,
        account = UserAccount(userId = "uid-ram", fullName = "Ram", role = "user"),
        publicMatches = listOf(priyojitMatch),
        statusSummary = freeSummary(),
      )
    val adminDash =
      WicketXUserDashboard(
        accessRole = AccessRole.ADMIN,
        account = UserAccount(userId = "uid-admin", fullName = "Admin", role = "admin"),
        publicMatches = listOf(priyojitMatch),
        statusSummary = freeSummary(),
      )

    assertFalse(guestDash.canManageMatch(priyojitMatch))
    assertTrue(priyojitDash.canManageMatch(priyojitMatch))
    assertFalse(ramDash.canManageMatch(priyojitMatch))
    assertTrue(adminDash.canManageMatch(priyojitMatch))
  }

  @Test
  fun bowlingEconomyAndRosterTrackingComputeAccurately() {
    val batter =
      MatchPlayerSlot(
        slotId = "s1",
        playerName = "Imran",
        playerUniqueId = "WX-BAT001",
        linkedById = true,
        teamSide = 1L,
      )
    val bowler =
      MatchPlayerSlot(
        slotId = "s2",
        playerName = "Mustafiz",
        playerUniqueId = "WX-BWL001",
        linkedById = true,
        teamSide = 2L,
      )

    var roster = listOf(batter, bowler)
    roster = PlayerIdCodec.applyBallToRoster(roster, "4", strikerSlotId = "s1", bowlerSlotId = "s2")
    roster = PlayerIdCodec.applyBallToRoster(roster, "6", strikerSlotId = "s1", bowlerSlotId = "s2")
    roster = PlayerIdCodec.applyBallToRoster(roster, "WD", strikerSlotId = "s1", bowlerSlotId = "s2")
    roster = PlayerIdCodec.applyBallToRoster(roster, "W", strikerSlotId = "s1", bowlerSlotId = "s2")

    val updatedBatter = roster.first { it.slotId == "s1" }
    val updatedBowler = roster.first { it.slotId == "s2" }

    assertEquals(10L, updatedBatter.runs)
    assertEquals(3L, updatedBatter.balls) // WD does not add batter legal ball
    assertEquals(1L, updatedBatter.fours)
    assertEquals(1L, updatedBatter.sixes)

    assertEquals(1L, updatedBowler.wickets)
    assertEquals(3L, updatedBowler.bowlingBalls) // WD does not add legal bowling ball
    assertEquals(11L, updatedBowler.runsConceded) // 4 + 6 + 1(WD)

    val profile =
      PlayerProfileRecord(
        playerUniqueId = "WX-BWL001",
        bowlingBalls = 12L,
        runsConceded = 15L,
      )
    assertEquals("7.50", profile.bowlingEconomyDisplay())
  }
}
