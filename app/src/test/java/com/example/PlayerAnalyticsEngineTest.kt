package com.example

import com.example.data.model.ClubRecord
import com.example.data.model.LocalMatchRecord
import com.example.data.model.MatchPlayerSlot
import com.example.data.model.PlayerAnalyticsEngine
import com.example.data.model.PlayerProfileRecord
import com.example.data.model.TeamRecord
import com.example.data.model.TournamentRecord
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.Date

class PlayerAnalyticsEngineTest {

  private fun timestampForYear(year: Int, month: Int, day: Int): Timestamp {
    val cal = Calendar.getInstance()
    cal.set(year, month, day, 14, 0, 0)
    return Timestamp(Date(cal.timeInMillis))
  }

  @Test
  fun computesRealMatchFormatYearOpponentAndAchievementsFromLinkedSlots() {
    val profile =
      PlayerProfileRecord(
        id = "WX-TEST01",
        playerUniqueId = "WX-TEST01",
        ownerUserId = "uid-1",
        displayName = "Rohan Das",
        roleLabel = "All-Rounder",
        nationality = "India",
        battingStyle = "Right-Hand Bat",
        bowlingStyle = "Right-Arm Fast",
        catches = 7L,
        matchesPlayed = 2L,
        totalRuns = 92L,
        totalBalls = 50L,
        fours = 9L,
        sixes = 4L,
        wickets = 4L,
        highScore = 62L,
        bowlingBalls = 36L,
        runsConceded = 40L,
      )

    val t20Tournament = TournamentRecord(id = "t-20", name = "Metro T20", formatTag = "T20", organizerUid = "uid-1")
    val odiTournament = TournamentRecord(id = "t-odi", name = "City 50 Cup", formatTag = "ODI", organizerUid = "uid-2")

    val match1 =
      LocalMatchRecord(
        id = "m-1",
        userId = "uid-1",
        matchTitle = "Royals vs Titans",
        tournamentId = "t-20",
        tournamentName = "Metro T20",
        totalOvers = 20L,
        teamAName = "Royals",
        teamBName = "Titans",
        status = "completed",
        resultText = "Royals won by 15 runs",
        createdAt = timestampForYear(2025, Calendar.MARCH, 10),
        rosterPlayers =
          listOf(
            MatchPlayerSlot(
              slotId = "s1",
              playerName = "Rohan Das",
              playerUniqueId = "WX-TEST01",
              linkedById = true,
              teamSide = 1L,
              runs = 62L,
              balls = 32L,
              fours = 6L,
              sixes = 3L,
              wickets = 3L,
              bowlingBalls = 24L,
              runsConceded = 22L,
            ),
            MatchPlayerSlot(
              slotId = "s2",
              playerName = "Other Player",
              playerUniqueId = "WX-OTHER",
              linkedById = true,
              teamSide = 2L,
              runs = 19L,
              balls = 15L,
            ),
          ),
      )

    val match2 =
      LocalMatchRecord(
        id = "m-2",
        userId = "uid-2",
        matchTitle = "Royals vs Strikers",
        tournamentId = "t-odi",
        tournamentName = "City 50 Cup",
        totalOvers = 50L,
        teamAName = "Strikers",
        teamBName = "Royals",
        status = "completed",
        resultText = "Strikers won by 4 wickets",
        createdAt = timestampForYear(2026, Calendar.JANUARY, 15),
        rosterPlayers =
          listOf(
            MatchPlayerSlot(
              slotId = "s3",
              playerName = "Rohan Das",
              playerUniqueId = "wx-test01",
              linkedById = true,
              teamSide = 2L,
              runs = 30L,
              balls = 18L,
              fours = 3L,
              sixes = 1L,
              wickets = 1L,
              bowlingBalls = 12L,
              runsConceded = 18L,
            )
          ),
      )

    val analytics =
      PlayerAnalyticsEngine.compute(
        userId = "uid-1",
        playerUniqueId = "WX-TEST01",
        profile = profile,
        publicMatches = listOf(match1, match2),
        publicTournaments = listOf(t20Tournament, odiTournament),
        publicTeams = listOf(TeamRecord(id = "tm1", ownerUserId = "uid-1", name = "Royals")),
        publicClubs = listOf(ClubRecord(id = "clb1", ownerUserId = "uid-1", name = "Eden Club")),
      )

    assertEquals(92L, analytics.batting.runs)
    assertEquals(62L, analytics.batting.highScore)
    assertEquals(4L, analytics.bowling.wickets)
    assertEquals(7L, analytics.catches)
    assertEquals(2, analytics.matchPerformances.size)
    assertEquals("3/22", analytics.bowling.bestFiguresDisplay)
    assertEquals(1, analytics.batting.fifties)
    assertEquals(1, analytics.batting.thirties)
    assertEquals(1, analytics.bowling.threeWicketHauls)

    assertEquals(listOf("ODI", "T20"), analytics.formatBreakdown.map { it.formatTag })
    assertEquals(listOf("2026", "2025"), analytics.yearBreakdown.map { it.yearLabel })
    assertEquals("Titans", analytics.bestAgainstTeams.first().opponentName)

    val unlockedIds = analytics.achievements.filter { it.unlocked }.map { it.id }.toSet()
    assertTrue(unlockedIds.contains("first_match"))
    assertTrue(unlockedIds.contains("half_century"))
    assertTrue(unlockedIds.contains("three_wicket_haul"))
    assertTrue(unlockedIds.contains("squad_captain"))
    assertFalse(unlockedIds.contains("century"))
  }

  @Test
  fun emptyMatchesNeverFabricatesProgressionOrSplits() {
    val profile =
      PlayerProfileRecord(
        playerUniqueId = "WX-EMPTY1",
        ownerUserId = "uid-empty",
        displayName = "New Player",
        matchesPlayed = 0L,
        totalRuns = 0L,
        wickets = 0L,
        catches = 0L,
      )
    val analytics =
      PlayerAnalyticsEngine.compute(
        userId = "uid-empty",
        playerUniqueId = "WX-EMPTY1",
        profile = profile,
        publicMatches = emptyList(),
        publicTournaments = emptyList(),
        publicTeams = emptyList(),
        publicClubs = emptyList(),
      )

    assertEquals(0L, analytics.batting.runs)
    assertEquals(0L, analytics.bowling.wickets)
    assertEquals(0L, analytics.catches)
    assertTrue(analytics.matchPerformances.isEmpty())
    assertTrue(analytics.formatBreakdown.isEmpty())
    assertTrue(analytics.yearBreakdown.isEmpty())
    assertTrue(analytics.bestAgainstTeams.isEmpty())
    assertTrue(analytics.battingProgressionChronological.isEmpty())
    assertTrue(analytics.bowlingProgressionChronological.isEmpty())
    assertTrue(analytics.achievements.none { it.unlocked })
  }
}
