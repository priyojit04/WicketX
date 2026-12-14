package com.example.data.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class PlayerMatchPerformance(
  val matchId: String,
  val matchTitle: String,
  val tournamentName: String,
  val formatTag: String,
  val dateLabel: String,
  val year: Int,
  val timestampMs: Long,
  val teamAName: String,
  val teamBName: String,
  val playerTeamName: String,
  val opponentTeamName: String,
  val status: String,
  val resultText: String,
  val runs: Long,
  val balls: Long,
  val fours: Long,
  val sixes: Long,
  val wickets: Long,
  val bowlingBalls: Long,
  val runsConceded: Long,
  val isNotOut: Boolean,
  val isMatchParticipant: Boolean,
  val isCreatorMatch: Boolean,
) {
  val battingStrikeRate: Double
    get() = if (balls > 0L) (runs * 100.0) / balls.toDouble() else 0.0

  val bowlingEconomy: Double
    get() = if (bowlingBalls > 0L) (runsConceded * 6.0) / bowlingBalls.toDouble() else 0.0

  val oversBowledDisplay: String
    get() = "${bowlingBalls / 6L}.${bowlingBalls % 6L}"

  fun battingLine(): String =
    if (balls > 0L || runs > 0L) {
      val star = if (isNotOut) "*" else ""
      "${runs}$star (${balls})"
    } else {
      "DNB"
    }

  fun bowlingLine(): String =
    if (bowlingBalls > 0L || wickets > 0L || runsConceded > 0L) {
      "$wickets/$runsConceded ($oversBowledDisplay ov)"
    } else {
      "—"
    }
}

data class CareerBattingSummary(
  val matches: Long,
  val innings: Long,
  val runs: Long,
  val balls: Long,
  val highScore: Long,
  val notOuts: Long,
  val average: Double,
  val strikeRate: Double,
  val fours: Long,
  val sixes: Long,
  val thirties: Int,
  val fifties: Int,
  val hundreds: Int,
  val boundaryRunsPercent: Double,
  val ballsPerBoundary: Double,
)

data class CareerBowlingSummary(
  val matches: Long,
  val innings: Long,
  val balls: Long,
  val runsConceded: Long,
  val wickets: Long,
  val economy: Double,
  val average: Double,
  val strikeRate: Double,
  val bestWickets: Long,
  val bestRunsConceded: Long,
  val threeWicketHauls: Int,
  val fiveWicketHauls: Int,
) {
  val oversDisplay: String
    get() = "${balls / 6L}.${balls % 6L}"

  val bestFiguresDisplay: String
    get() = if (bestWickets > 0L || (balls > 0L && bestRunsConceded < Long.MAX_VALUE)) {
      "$bestWickets/$bestRunsConceded"
    } else {
      "0/0"
    }
}

data class FormatPerformanceBreakdown(
  val formatTag: String,
  val matches: Int,
  val battingInnings: Int,
  val runs: Long,
  val balls: Long,
  val highScore: Long,
  val fours: Long,
  val sixes: Long,
  val battingAverage: Double,
  val battingStrikeRate: Double,
  val bowlingInnings: Int,
  val wickets: Long,
  val bowlingBalls: Long,
  val runsConceded: Long,
  val bowlingEconomy: Double,
  val bowlingAverage: Double,
)

data class YearPerformanceBreakdown(
  val yearLabel: String,
  val matches: Int,
  val runs: Long,
  val balls: Long,
  val highScore: Long,
  val battingAverage: Double,
  val battingStrikeRate: Double,
  val wickets: Long,
  val bowlingBalls: Long,
  val runsConceded: Long,
  val bowlingEconomy: Double,
)

data class OpponentPerformance(
  val opponentName: String,
  val matches: Int,
  val runs: Long,
  val balls: Long,
  val highScore: Long,
  val wickets: Long,
  val bowlingBalls: Long,
  val runsConceded: Long,
  val battingStrikeRate: Double,
  val bowlingEconomy: Double,
)

data class PlayerAchievement(
  val id: String,
  val title: String,
  val description: String,
  val unlocked: Boolean,
  val progressLabel: String,
)

data class PlayerCareerAnalytics(
  val playerUniqueId: String,
  val batting: CareerBattingSummary,
  val bowling: CareerBowlingSummary,
  val catches: Long,
  val matchPerformances: List<PlayerMatchPerformance>,
  val accessibleMatches: List<LocalMatchRecord>,
  val recentForm: List<PlayerMatchPerformance>,
  val formatBreakdown: List<FormatPerformanceBreakdown>,
  val yearBreakdown: List<YearPerformanceBreakdown>,
  val bestAgainstTeams: List<OpponentPerformance>,
  val achievements: List<PlayerAchievement>,
  val battingProgressionChronological: List<PlayerMatchPerformance>,
  val bowlingProgressionChronological: List<PlayerMatchPerformance>,
)

object PlayerAnalyticsEngine {
  fun compute(
    userId: String,
    playerUniqueId: String,
    profile: PlayerProfileRecord?,
    publicMatches: List<LocalMatchRecord>,
    publicTournaments: List<TournamentRecord>,
    publicTeams: List<TeamRecord>,
    publicClubs: List<ClubRecord>,
  ): PlayerCareerAnalytics {
    val normalizedId = PlayerIdCodec.normalize(playerUniqueId)
    val tournamentById = publicTournaments.associateBy { it.id }

    val performancesNewestFirst =
      publicMatches
        .mapNotNull { match ->
          val matchingSlots =
            if (normalizedId.isBlank()) {
              emptyList()
            } else {
              match.rosterPlayers.filter { slot ->
                PlayerIdCodec.normalize(slot.playerUniqueId) == normalizedId
              }
            }
          val isCreator = userId.isNotBlank() && match.userId == userId
          if (matchingSlots.isEmpty()) {
            return@mapNotNull null
          }

          val teamSide = matchingSlots.firstOrNull()?.teamSide ?: 1L
          val playerTeam = if (teamSide == 2L) match.teamBName else match.teamAName
          val opponentTeam = if (teamSide == 2L) match.teamAName else match.teamBName

          val runs = matchingSlots.sumOf { it.runs.coerceAtLeast(0L) }
          val balls = matchingSlots.sumOf { it.balls.coerceAtLeast(0L) }
          val fours = matchingSlots.sumOf { it.fours.coerceAtLeast(0L) }
          val sixes = matchingSlots.sumOf { it.sixes.coerceAtLeast(0L) }
          val wickets = matchingSlots.sumOf { it.wickets.coerceAtLeast(0L) }
          val bowlingBalls = matchingSlots.sumOf { it.bowlingBalls.coerceAtLeast(0L) }
          val runsConceded = matchingSlots.sumOf { it.runsConceded.coerceAtLeast(0L) }

          val tsMs = matchTimestampMs(match)
          val year = extractYear(tsMs)
          val dateLabel = formatDateLabel(tsMs)
          val formatTag = resolveFormatTag(match, tournamentById)

          PlayerMatchPerformance(
            matchId = match.id,
            matchTitle = match.matchTitle.ifBlank { "${match.teamAName} vs ${match.teamBName}" },
            tournamentName = match.tournamentName.ifBlank { "Community Match" },
            formatTag = formatTag,
            dateLabel = dateLabel,
            year = year,
            timestampMs = tsMs,
            teamAName = match.teamAName.ifBlank { "Team A" },
            teamBName = match.teamBName.ifBlank { "Team B" },
            playerTeamName = playerTeam.ifBlank { "Team" },
            opponentTeamName = opponentTeam.ifBlank { "Opponent" },
            status = match.status,
            resultText = match.resultText.ifBlank { match.status.uppercase(Locale.US) },
            runs = runs,
            balls = balls,
            fours = fours,
            sixes = sixes,
            wickets = wickets,
            bowlingBalls = bowlingBalls,
            runsConceded = runsConceded,
            isNotOut = match.status == "live",
            isMatchParticipant = true,
            isCreatorMatch = isCreator,
          )
        }
        .sortedByDescending { it.timestampMs }

    val accessibleMatches =
      publicMatches
        .filter { match ->
          val isCreator = userId.isNotBlank() && match.userId == userId
          val isParticipant =
            normalizedId.isNotBlank() &&
              match.rosterPlayers.any { PlayerIdCodec.normalize(it.playerUniqueId) == normalizedId }
          isCreator || isParticipant || match.status in listOf("live", "completed", "upcoming", "abandoned")
        }
        .sortedByDescending { matchTimestampMs(it) }

    val battingPerformances = performancesNewestFirst.filter { it.balls > 0L || it.runs > 0L }
    val bowlingPerformances =
      performancesNewestFirst.filter { it.bowlingBalls > 0L || it.wickets > 0L || it.runsConceded > 0L }

    // Authoritative totals preserve historical career stats on PlayerProfileRecord even if fewer
    // match docs exist locally, while match-derived counters summarize real match records.
    val totalMatches = maxOf(profile?.matchesPlayed ?: 0L, performancesNewestFirst.size.toLong())
    val totalRuns = maxOf(profile?.totalRuns ?: 0L, performancesNewestFirst.sumOf { it.runs })
    val totalBalls = maxOf(profile?.totalBalls ?: 0L, performancesNewestFirst.sumOf { it.balls })
    val totalFours = maxOf(profile?.fours ?: 0L, performancesNewestFirst.sumOf { it.fours })
    val totalSixes = maxOf(profile?.sixes ?: 0L, performancesNewestFirst.sumOf { it.sixes })
    val totalWickets = maxOf(profile?.wickets ?: 0L, performancesNewestFirst.sumOf { it.wickets })
    val totalBowlingBalls = maxOf(profile?.bowlingBalls ?: 0L, performancesNewestFirst.sumOf { it.bowlingBalls })
    val totalRunsConceded = maxOf(profile?.runsConceded ?: 0L, performancesNewestFirst.sumOf { it.runsConceded })
    val highScore = maxOf(profile?.highScore ?: 0L, performancesNewestFirst.maxOfOrNull { it.runs } ?: 0L)
    val catches = (profile?.catches ?: 0L).coerceAtLeast(0L)

    val batInnings =
      maxOf(
        battingPerformances.size.toLong(),
        if (totalRuns > 0L || totalBalls > 0L) totalMatches.coerceAtLeast(1L) else 0L,
      )
    val notOuts = battingPerformances.count { it.isNotOut }.toLong()
    val dismissals = (batInnings - notOuts).coerceAtLeast(if (batInnings > 0L) 1L else 0L)
    val battingAverage = if (dismissals > 0L) totalRuns.toDouble() / dismissals.toDouble() else 0.0
    val battingStrikeRate = if (totalBalls > 0L) (totalRuns * 100.0) / totalBalls.toDouble() else 0.0
    val boundaryRuns = totalFours * 4L + totalSixes * 6L
    val boundaryCount = totalFours + totalSixes
    val boundaryRunsPercent = if (totalRuns > 0L) (boundaryRuns * 100.0) / totalRuns.toDouble() else 0.0
    val ballsPerBoundary = if (boundaryCount > 0L) totalBalls.toDouble() / boundaryCount.toDouble() else 0.0

    val thirties = battingPerformances.count { it.runs in 30L..49L }
    val fifties = battingPerformances.count { it.runs in 50L..99L }
    val hundreds = battingPerformances.count { it.runs >= 100L }

    val bowlInnings =
      maxOf(
        bowlingPerformances.size.toLong(),
        if (totalBowlingBalls > 0L || totalWickets > 0L) 1L else 0L,
      )
    val bowlingEconomy =
      if (totalBowlingBalls > 0L) (totalRunsConceded * 6.0) / totalBowlingBalls.toDouble() else 0.0
    val bowlingAverage =
      if (totalWickets > 0L) totalRunsConceded.toDouble() / totalWickets.toDouble() else 0.0
    val bowlingStrikeRate =
      if (totalWickets > 0L) totalBowlingBalls.toDouble() / totalWickets.toDouble() else 0.0

    val bestBowling =
      bowlingPerformances.maxWithOrNull(
        compareBy<PlayerMatchPerformance> { it.wickets }.thenByDescending { -it.runsConceded }
      )
    val threeW = bowlingPerformances.count { it.wickets in 3L..4L }
    val fiveW = bowlingPerformances.count { it.wickets >= 5L }

    val formatBreakdown =
      performancesNewestFirst
        .groupBy { it.formatTag }
        .entries
        .sortedBy { it.key }
        .map { (format, items) ->
          val runs = items.sumOf { it.runs }
          val balls = items.sumOf { it.balls }
          val fours = items.sumOf { it.fours }
          val sixes = items.sumOf { it.sixes }
          val wkts = items.sumOf { it.wickets }
          val bBalls = items.sumOf { it.bowlingBalls }
          val rConceded = items.sumOf { it.runsConceded }
          val batInns = items.count { it.balls > 0L || it.runs > 0L }
          val bowlInns = items.count { it.bowlingBalls > 0L || it.wickets > 0L || it.runsConceded > 0L }
          val outs = (batInns - items.count { (it.balls > 0L || it.runs > 0L) && it.isNotOut }).coerceAtLeast(if (batInns > 0) 1 else 0)
          FormatPerformanceBreakdown(
            formatTag = format,
            matches = items.size,
            battingInnings = batInns,
            runs = runs,
            balls = balls,
            highScore = items.maxOfOrNull { it.runs } ?: 0L,
            fours = fours,
            sixes = sixes,
            battingAverage = if (outs > 0) runs.toDouble() / outs.toDouble() else 0.0,
            battingStrikeRate = if (balls > 0L) (runs * 100.0) / balls.toDouble() else 0.0,
            bowlingInnings = bowlInns,
            wickets = wkts,
            bowlingBalls = bBalls,
            runsConceded = rConceded,
            bowlingEconomy = if (bBalls > 0L) (rConceded * 6.0) / bBalls.toDouble() else 0.0,
            bowlingAverage = if (wkts > 0L) rConceded.toDouble() / wkts.toDouble() else 0.0,
          )
        }

    val yearBreakdown =
      performancesNewestFirst
        .groupBy { if (it.year > 0) it.year.toString() else "Recent" }
        .entries
        .sortedByDescending { it.key }
        .map { (yearLabel, items) ->
          val runs = items.sumOf { it.runs }
          val balls = items.sumOf { it.balls }
          val wkts = items.sumOf { it.wickets }
          val bBalls = items.sumOf { it.bowlingBalls }
          val rConceded = items.sumOf { it.runsConceded }
          val batInns = items.count { it.balls > 0L || it.runs > 0L }
          val outs = (batInns - items.count { (it.balls > 0L || it.runs > 0L) && it.isNotOut }).coerceAtLeast(if (batInns > 0) 1 else 0)
          YearPerformanceBreakdown(
            yearLabel = yearLabel,
            matches = items.size,
            runs = runs,
            balls = balls,
            highScore = items.maxOfOrNull { it.runs } ?: 0L,
            battingAverage = if (outs > 0) runs.toDouble() / outs.toDouble() else 0.0,
            battingStrikeRate = if (balls > 0L) (runs * 100.0) / balls.toDouble() else 0.0,
            wickets = wkts,
            bowlingBalls = bBalls,
            runsConceded = rConceded,
            bowlingEconomy = if (bBalls > 0L) (rConceded * 6.0) / bBalls.toDouble() else 0.0,
          )
        }

    val bestAgainst =
      performancesNewestFirst
        .groupBy { it.opponentTeamName }
        .entries
        .map { (opponent, items) ->
          val runs = items.sumOf { it.runs }
          val balls = items.sumOf { it.balls }
          val bBalls = items.sumOf { it.bowlingBalls }
          val rConceded = items.sumOf { it.runsConceded }
          OpponentPerformance(
            opponentName = opponent,
            matches = items.size,
            runs = runs,
            balls = balls,
            highScore = items.maxOfOrNull { it.runs } ?: 0L,
            wickets = items.sumOf { it.wickets },
            bowlingBalls = bBalls,
            runsConceded = rConceded,
            battingStrikeRate = if (balls > 0L) (runs * 100.0) / balls.toDouble() else 0.0,
            bowlingEconomy = if (bBalls > 0L) (rConceded * 6.0) / bBalls.toDouble() else 0.0,
          )
        }
        .sortedWith(compareByDescending<OpponentPerformance> { it.runs + it.wickets * 20L }.thenByDescending { it.matches })

    val ownedTeamsCount = if (userId.isBlank()) 0 else publicTeams.count { it.ownerUserId == userId }
    val ownedTournamentsCount = if (userId.isBlank()) 0 else publicTournaments.count { it.organizerUid == userId }
    val ownedClubsCount =
      if (userId.isBlank()) 0
      else publicClubs.count { it.ownerUserId == userId || it.memberUserIds.contains(userId) }

    val achievements =
      listOf(
        PlayerAchievement(
          id = "first_match",
          title = "Matchday Debut",
          description = "Play your first ID-linked cricket match",
          unlocked = totalMatches >= 1L,
          progressLabel = "${totalMatches.coerceAtMost(1L)}/1 match",
        ),
        PlayerAchievement(
          id = "half_century",
          title = "Half-Century Club",
          description = "Score 50+ runs in an innings",
          unlocked = highScore >= 50L || fifties > 0 || hundreds > 0,
          progressLabel = "Best $highScore / 50",
        ),
        PlayerAchievement(
          id = "century",
          title = "Centurion",
          description = "Reach 100+ runs in a single innings",
          unlocked = highScore >= 100L || hundreds > 0,
          progressLabel = "Best $highScore / 100",
        ),
        PlayerAchievement(
          id = "three_wicket_haul",
          title = "Strike Bowler",
          description = "Take 3+ wickets in an innings or 10 career wickets",
          unlocked = threeW > 0 || fiveW > 0 || totalWickets >= 10L,
          progressLabel = "$totalWickets career wkts",
        ),
        PlayerAchievement(
          id = "boundary_hitter",
          title = "Boundary Magnet",
          description = "Hit 25+ career boundaries (4s & 6s)",
          unlocked = boundaryCount >= 25L,
          progressLabel = "$boundaryCount / 25 boundaries",
        ),
        PlayerAchievement(
          id = "squad_captain",
          title = "Squad Leader",
          description = "Create a team, tournament, or club on WicketX",
          unlocked = ownedTeamsCount > 0 || ownedTournamentsCount > 0 || ownedClubsCount > 0,
          progressLabel = "${ownedTeamsCount + ownedTournamentsCount + ownedClubsCount} managed",
        ),
      )

    return PlayerCareerAnalytics(
      playerUniqueId = normalizedId,
      batting =
        CareerBattingSummary(
          matches = totalMatches,
          innings = batInnings,
          runs = totalRuns,
          balls = totalBalls,
          highScore = highScore,
          notOuts = notOuts,
          average = battingAverage,
          strikeRate = battingStrikeRate,
          fours = totalFours,
          sixes = totalSixes,
          thirties = thirties,
          fifties = fifties,
          hundreds = hundreds,
          boundaryRunsPercent = boundaryRunsPercent,
          ballsPerBoundary = ballsPerBoundary,
        ),
      bowling =
        CareerBowlingSummary(
          matches = totalMatches,
          innings = bowlInnings,
          balls = totalBowlingBalls,
          runsConceded = totalRunsConceded,
          wickets = totalWickets,
          economy = bowlingEconomy,
          average = bowlingAverage,
          strikeRate = bowlingStrikeRate,
          bestWickets = bestBowling?.wickets ?: 0L,
          bestRunsConceded = bestBowling?.runsConceded ?: 0L,
          threeWicketHauls = threeW,
          fiveWicketHauls = fiveW,
        ),
      catches = catches,
      matchPerformances = performancesNewestFirst,
      accessibleMatches = accessibleMatches,
      recentForm = performancesNewestFirst.take(5),
      formatBreakdown = formatBreakdown,
      yearBreakdown = yearBreakdown,
      bestAgainstTeams = bestAgainst,
      achievements = achievements,
      battingProgressionChronological = battingPerformances.sortedBy { it.timestampMs },
      bowlingProgressionChronological = bowlingPerformances.sortedBy { it.timestampMs },
    )
  }

  private fun matchTimestampMs(match: LocalMatchRecord): Long {
    val ts = match.updatedAt ?: match.createdAt
    return ts?.toDate()?.time ?: 0L
  }

  private fun extractYear(ms: Long): Int {
    if (ms <= 0L) return 0
    val cal = Calendar.getInstance()
    cal.timeInMillis = ms
    return cal.get(Calendar.YEAR)
  }

  private fun formatDateLabel(ms: Long): String {
    if (ms <= 0L) return "Recent"
    return SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(ms))
  }

  private fun resolveFormatTag(
    match: LocalMatchRecord,
    tournamentById: Map<String, TournamentRecord>,
  ): String {
    val tourneyFormat = tournamentById[match.tournamentId]?.formatTag?.trim().orEmpty()
    if (tourneyFormat.isNotEmpty()) return tourneyFormat
    val overs = match.totalOvers
    return when {
      overs <= 10L -> "T10"
      overs <= 20L -> "T20"
      overs <= 50L -> "ODI"
      else -> "TEST"
    }
  }
}
