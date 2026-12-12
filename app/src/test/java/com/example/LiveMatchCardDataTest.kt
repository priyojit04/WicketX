package com.example

import com.example.data.model.LocalMatchRecord
import com.example.data.model.MatchStatus
import com.example.data.repository.CricketCatalogData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveMatchCardDataTest {

  @Test
  fun `all live catalog matches contain team names, scores, overs, and run rates`() {
    val liveMatches = CricketCatalogData.matches.filter { it.status == MatchStatus.LIVE }
    assertTrue("Expected at least one live catalog match", liveMatches.isNotEmpty())

    liveMatches.forEach { match ->
      assertTrue("Missing teamA name for ${match.id}", match.teamA.name.isNotBlank())
      assertTrue("Missing teamB name for ${match.id}", match.teamB.name.isNotBlank())
      assertTrue("Missing teamA score for ${match.id}", match.teamA.formattedScore.isNotBlank())
      assertTrue("Missing teamA overs for ${match.id}", match.teamA.overs.isNotBlank())
      assertTrue("Missing CRR for ${match.id}", match.crr.isNotBlank())
    }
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
    // Target = 161, runs needed = 60 in 60 balls (10 overs) => RRR = 6.00
    assertEquals("10.10", secondInningsChase.activeCrr())
    assertNotNull(secondInningsChase.chaseRrr())
    assertEquals("6.00", secondInningsChase.chaseRrr())
  }
}
