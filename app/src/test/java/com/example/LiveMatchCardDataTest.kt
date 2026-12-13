package com.example

import com.example.data.model.GlobalFeedStats
import com.example.data.model.LocalMatchRecord
import com.example.data.model.MatchPlayerSlot
import com.example.data.model.MatchStatus
import com.example.data.model.PlayerProfileRecord
import com.example.data.model.TeamRecord
import com.example.data.model.TournamentRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveMatchCardDataTest {

  @Test
  fun `public LocalMatchRecord maps accurately to CricketMatch with roster stats`() {
    val record =
      LocalMatchRecord(
        id = "match_global_1",
        userId = "uid_priyojit",
        creatorName = "Priyojit",
        matchTitle = "Bengal XI vs Kolkata Strikers",
        tournamentName = "Super 8 Cup",
        venue = "Eden Gardens Practice",
        totalOvers = 20L,
        teamAName = "Bengal XI",
        teamBName = "Kolkata Strikers",
        battingTeamIndex = 1L,
        inningsNumber = 1L,
        teamARuns = 124L,
        teamAWickets = 3L,
        teamABalls = 75L,
        recentBalls = listOf("4", "1", "6"),
        rosterPlayers =
          listOf(
            MatchPlayerSlot(
              slotId = "s1",
              playerName = "Arjun",
              playerUniqueId = "WX-ARJ001",
              linkedById = true,
              teamSide = 1L,
              runs = 64L,
              balls = 38L,
              fours = 7L,
              sixes = 2L,
            ),
            MatchPlayerSlot(
              slotId = "s2",
              playerName = "Rohan",
              playerUniqueId = "WX-ROH002",
              linkedById = true,
              teamSide = 2L,
              wickets = 2L,
              bowlingBalls = 18L,
              runsConceded = 21L,
            ),
          ),
        status = "live",
        resultText = "Bengal XI 124/3 (12.3 ov)",
      )

    val match = record.toCricketMatch()
    assertEquals("match_global_1", match.id)
    assertEquals(MatchStatus.LIVE, match.status)
    assertEquals("LIVE", match.statusBadge)
    assertEquals("Bengal XI", match.teamA.name)
    assertEquals(124, match.teamA.runs)
    assertEquals(3, match.teamA.wickets)
    assertEquals("12.3", match.teamA.overs)
    assertTrue(match.crr.isNotBlank())
    assertEquals(1, match.battingCard.size)
    assertEquals(1, match.bowlingCard.size)
    assertTrue(match.keyPerformers.contains("Arjun"))
  }

  @Test
  fun `global stats return zero when empty and aggregate all public database records`() {
    val emptyStats = GlobalFeedStats.from(emptyList(), emptyList(), emptyList(), emptyList())
    assertEquals(0, emptyStats.totalMatches)
    assertEquals(0, emptyStats.liveMatches)
    assertEquals(0, emptyStats.upcomingMatches)
    assertEquals(0, emptyStats.completedMatches)
    assertEquals(0, emptyStats.totalTournaments)
    assertEquals(0, emptyStats.totalTeams)
    assertEquals(0, emptyStats.totalPlayers)
    assertEquals(0L, emptyStats.totalRuns)
    assertEquals(0L, emptyStats.totalWickets)

    val matches =
      listOf(
        LocalMatchRecord(
          id = "m1",
          userId = "uid-priyojit",
          teamAName = "A",
          teamBName = "B",
          teamARuns = 45L,
          teamAWickets = 2L,
          status = "live",
        ),
        LocalMatchRecord(
          id = "m2",
          userId = "uid-akash",
          teamAName = "C",
          teamBName = "D",
          teamARuns = 80L,
          teamAWickets = 4L,
          status = "live",
        ),
        LocalMatchRecord(
          id = "m3",
          userId = "uid-akash",
          teamAName = "E",
          teamBName = "F",
          teamARuns = 30L,
          teamAWickets = 1L,
          teamBRuns = 31L,
          teamBWickets = 0L,
          status = "completed",
        ),
        LocalMatchRecord(
          id = "m4",
          userId = "uid-priyojit",
          teamAName = "G",
          teamBName = "H",
          teamARuns = 12L,
          teamAWickets = 0L,
          status = "abandoned",
          resultText = "Match abandoned due to rain",
        ),
      )
    val aggregated =
      GlobalFeedStats.from(
        matches = matches,
        tournaments = listOf(TournamentRecord(id = "t1", name = "Global Cup")),
        teams = listOf(TeamRecord(id = "tm1", name = "Titans")),
        players = listOf(PlayerProfileRecord(id = "p1", playerUniqueId = "WX-1")),
      )
    assertEquals(4, aggregated.totalMatches)
    assertEquals(2, aggregated.liveMatches)
    assertEquals(1, aggregated.completedMatches)
    assertEquals(1, aggregated.abandonedMatches)
    assertEquals(1, aggregated.totalTournaments)
    assertEquals(1, aggregated.totalTeams)
    assertEquals(1, aggregated.totalPlayers)
    assertEquals(198L, aggregated.totalRuns)
    assertEquals(7L, aggregated.totalWickets)
    assertEquals(MatchStatus.ABANDONED, matches.last().toCricketMatch().status)
    assertEquals("ABANDONED", matches.last().toCricketMatch().statusBadge)
  }

  @Test
  fun `local club match calculates live CRR and chase RRR accurately`() {
    val firstInnings =
      LocalMatchRecord(
        id = "club_1",
        teamAName = "Metro Titans",
        teamBName = "Strikers",
        totalOvers = 20L,
        battingTeamIndex = 1L,
        inningsNumber = 1L,
        teamARuns = 90L,
        teamAWickets = 2L,
        teamABalls = 60L,
        status = "live",
      )
    assertEquals("10.0", firstInnings.oversDisplay(60L))
    assertEquals("9.00", firstInnings.activeCrr())
    assertNull(firstInnings.chaseRrr())

    val secondInningsChase =
      firstInnings.copy(
        battingTeamIndex = 2L,
        inningsNumber = 2L,
        teamARuns = 160L,
        teamABalls = 120L,
        teamBRuns = 101L,
        teamBWickets = 3L,
        teamBBalls = 60L,
      )
    assertEquals("10.10", secondInningsChase.activeCrr())
    assertNotNull(secondInningsChase.chaseRrr())
    assertEquals("6.00", secondInningsChase.chaseRrr())
  }
}
