package com.example

import com.example.data.model.LocalMatchRecord
import com.example.data.model.MatchPlayerSlot
import com.example.data.model.PlayerIdCodec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerUniqueIdTest {

  @Test
  fun normalizeAndValidatePlayerUniqueId() {
    assertEquals("WX-A1B2C3", PlayerIdCodec.normalize("  wx-a1b2c3 "))
    assertTrue(PlayerIdCodec.isValid("WX-A1B2C3"))
    assertFalse(PlayerIdCodec.isValid("wx"))
    assertFalse(PlayerIdCodec.isValid("WX BAD ID!"))
  }

  @Test
  fun deterministicIdIsStableAndValid() {
    val first = PlayerIdCodec.deterministicIdForUid("user_abc_123")
    val second = PlayerIdCodec.deterministicIdForUid("user_abc_123")
    assertEquals(first, second)
    assertTrue(PlayerIdCodec.isValid(first))
    assertTrue(first.startsWith("WX-"))
  }

  @Test
  fun onlyIdLinkedSlotsQualifyForProfileSync() {
    val linked =
      MatchPlayerSlot(
        slotId = "s1",
        playerName = "Priyojit",
        playerUniqueId = "WX-P12345",
        linkedById = true,
        teamSide = 1L,
      )
    val guestWithoutId =
      MatchPlayerSlot(
        slotId = "s2",
        playerName = "Guest Batter",
        playerUniqueId = "",
        linkedById = false,
        teamSide = 1L,
      )
    val guestFlagFalseEvenWithText =
      MatchPlayerSlot(
        slotId = "s3",
        playerName = "Manual Player",
        playerUniqueId = "WX-99999",
        linkedById = false,
        teamSide = 2L,
      )

    val persistable = PlayerIdCodec.filterPersistableSlots(listOf(linked, guestWithoutId, guestFlagFalseEvenWithText))
    assertEquals(1, persistable.size)
    assertEquals("s1", persistable.first().slotId)

    val record = LocalMatchRecord(rosterPlayers = listOf(linked, guestWithoutId, guestFlagFalseEvenWithText))
    assertEquals(1, record.linkedPlayerCount())
    assertEquals(2, record.guestPlayerCount())
  }

  @Test
  fun applyBallToRosterTracksRunsBoundariesAndWicketsPerSlot() {
    val striker =
      MatchPlayerSlot(
        slotId = "bat1",
        playerName = "Rohit",
        playerUniqueId = "WX-ROH45",
        linkedById = true,
        teamSide = 1L,
      )
    val bowler =
      MatchPlayerSlot(
        slotId = "bowl1",
        playerName = "Guest Bowler",
        playerUniqueId = "",
        linkedById = false,
        teamSide = 2L,
      )

    var roster = PlayerIdCodec.applyBallToRoster(listOf(striker, bowler), "6", "bat1", "bowl1")
    roster = PlayerIdCodec.applyBallToRoster(roster, "4", "bat1", "bowl1")
    roster = PlayerIdCodec.applyBallToRoster(roster, "WD", "bat1", "bowl1")
    roster = PlayerIdCodec.applyBallToRoster(roster, "W", "bat1", "bowl1")

    val updatedStriker = roster.first { it.slotId == "bat1" }
    val updatedBowler = roster.first { it.slotId == "bowl1" }

    assertEquals(10L, updatedStriker.runs)
    assertEquals(3L, updatedStriker.balls) // 6, 4, W (WD is not a legal ball)
    assertEquals(1L, updatedStriker.fours)
    assertEquals(1L, updatedStriker.sixes)
    assertEquals(1L, updatedBowler.wickets)
  }
}
