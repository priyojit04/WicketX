package com.example

import com.example.data.model.LocalMatchRecord
import com.example.notifications.resolvePinnedScore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveScorePinTest {

  @Test
  fun `resolvePinnedScore returns null when global database has no matching public match`() {
    assertNull(resolvePinnedScore("ind_aus_3rd_t20i", emptyList()))
    assertNull(resolvePinnedScore("club_1", emptyList()))
  }

  @Test
  fun `resolvePinnedScore resolves live public match dynamically with CRR`() {
    val liveMatch =
      LocalMatchRecord(
        id = "club_1",
        userId = "u1",
        creatorName = "Priyojit",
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

    val byRawId = resolvePinnedScore("club_1", listOf(liveMatch))
    assertNotNull(byRawId)
    assertEquals("LIVE", byRawId!!.badgeText)
    assertTrue(byRawId.scoreLine.contains("84/2"))
    assertTrue(byRawId.summaryLine.contains("CRR"))
    assertEquals("6", byRawId.lastBall)

    val byLocalPrefix = resolvePinnedScore("local:club_1", listOf(liveMatch))
    assertNotNull(byLocalPrefix)
    assertEquals(byRawId.scoreLine, byLocalPrefix!!.scoreLine)
  }

  @Test
  fun `resolvePinnedScore returns null when unpinned or missing`() {
    assertNull(resolvePinnedScore("", emptyList()))
    assertNull(resolvePinnedScore("unknown_id", emptyList()))
  }
}
