package com.example

import com.example.data.model.LocalMatchRecord
import com.example.notifications.resolvePinnedScore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveScorePinTest {

  @Test
  fun `resolvePinnedScore resolves catalog live match`() {
    val summary = resolvePinnedScore("ind_aus_3rd_t20i", emptyList())
    assertNotNull(summary)
    assertFalse(summary!!.isLocalClub)
    assertTrue(summary.scoreLine.contains("IND"))
    assertTrue(summary.scoreLine.contains("AUS"))
  }

  @Test
  fun `resolvePinnedScore resolves live local club match dynamically`() {
    val local =
      LocalMatchRecord(
        id = "club_1",
        userId = "u1",
        matchTitle = "Metro Titans vs Strikers",
        venue = "Oval Ground 2",
        teamAName = "Metro Titans",
        teamBName = "Strikers",
        battingTeamIndex = 1L,
        inningsNumber = 1L,
        teamARuns = 84L,
        teamAWickets = 2L,
        teamABalls = 51L,
        recentBalls = listOf("1", "4", "6"),
        status = "live",
        resultText = "Metro Titans: 84/2 (8.3 ov)",
      )
    val summary = resolvePinnedScore("local:club_1", listOf(local))
    assertNotNull(summary)
    assertTrue(summary!!.isLocalClub)
    assertEquals("CLUB LIVE", summary.badgeText)
    assertTrue(summary.scoreLine.contains("84/2"))
    assertEquals("6", summary.lastBall)
  }

  @Test
  fun `resolvePinnedScore returns null when unpinned or missing`() {
    assertNull(resolvePinnedScore("", emptyList()))
    assertNull(resolvePinnedScore("unknown_id", emptyList()))
  }
}
