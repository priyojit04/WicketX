package com.example.data.model

enum class MatchStatus {
  LIVE,
  UPCOMING,
  COMPLETED,
  ABANDONED,
}

enum class MatchCategory(val label: String) {
  ALL("All"),
  INTERNATIONAL("International"),
  T20_LEAGUES("T20 Leagues"),
  DOMESTIC("Domestic"),
  WOMENS("Women's"),
  TEST("Test"),
  ODI("ODI"),
}

enum class TeamTintKey {
  INDIA,
  AUSTRALIA,
  ENGLAND,
  SOUTH_AFRICA,
  CSK,
  MI,
  RCB,
  NZ,
  PAK,
  SL,
  BAN,
  CLUB,
}

data class TeamScore(
  val code: String,
  val name: String,
  val shortCode: String,
  val runs: Int = 0,
  val wickets: Int = 0,
  val overs: String = "",
  val yetToBat: Boolean = false,
  val tintKey: TeamTintKey,
) {
  val formattedScore: String
    get() = if (yetToBat) "Yet to bat" else "$runs/$wickets"
}

data class BatterStat(
  val name: String,
  val runs: Int,
  val balls: Int,
  val fours: Int,
  val sixes: Int,
  val dismissal: String,
  val isNotOut: Boolean = false,
) {
  val strikeRate: String
    get() = if (balls == 0) "0.0" else String.format(java.util.Locale.US, "%.1f", (runs * 100.0) / balls)
}

data class BowlerStat(
  val name: String,
  val overs: String,
  val maidens: Int,
  val runs: Int,
  val wickets: Int,
) {
  val economy: String
    get() {
      val parts = overs.split(".")
      val whole = parts.getOrNull(0)?.toDoubleOrNull() ?: 0.0
      val balls = parts.getOrNull(1)?.toDoubleOrNull() ?: 0.0
      val totalOvers = whole + (balls / 6.0)
      return if (totalOvers <= 0.0) "0.00" else String.format(java.util.Locale.US, "%.2f", runs / totalOvers)
    }
}

data class CommentaryBall(
  val overBall: String,
  val summary: String,
  val badge: String,
)

data class WagonShot(
  val angleDeg: Float,
  val distanceNorm: Float,
  val runs: Int,
)

data class OverRuns(
  val over: Int,
  val runs: Int,
  val wickets: Int,
)

data class HeadToHeadSummary(
  val teamACode: String,
  val teamBCode: String,
  val totalMatches: Int,
  val teamAWins: Int,
  val teamBWins: Int,
  val noResult: Int,
  val avgFirstInningsScore: Int,
  val highestChase: String,
  val momentumNote: String,
)

data class MatchAnalyticsData(
  val wagonWheelShots: List<WagonShot>,
  val manhattanOvers: List<OverRuns>,
  val wormTeamA: List<Pair<Int, Int>>,
  val wormTeamB: List<Pair<Int, Int>>,
  val momentumByOver: List<Float>,
  val h2hSummary: HeadToHeadSummary,
)

data class CricketMatch(
  val id: String,
  val title: String,
  val seriesName: String,
  val tournamentId: String = "",
  val venue: String,
  val formatLabel: String,
  val categories: List<MatchCategory>,
  val status: MatchStatus,
  val statusBadge: String,
  val teamA: TeamScore,
  val teamB: TeamScore,
  val summaryLine: String,
  val crr: String = "",
  val rrr: String = "",
  val recentBalls: List<String> = emptyList(),
  val keyPerformers: String = "",
  val startTime: String = "",
  val potm: String = "",
  val featured: Boolean = false,
  val isLocalClub: Boolean = false,
  val battingCard: List<BatterStat> = emptyList(),
  val bowlingCard: List<BowlerStat> = emptyList(),
  val commentary: List<CommentaryBall> = emptyList(),
  val analytics: MatchAnalyticsData? = null,
)

data class TournamentStanding(
  val position: Int,
  val teamCode: String,
  val teamName: String,
  val played: Int,
  val won: Int,
  val lost: Int,
  val points: Int,
  val nrr: String,
  val tintKey: TeamTintKey,
)

data class TournamentSeries(
  val id: String,
  val name: String,
  val formatTag: String,
  val subtitle: String,
  val seasonSummary: String,
  val standings: List<TournamentStanding>,
  val fixtureNote: String,
)

data class PlayerProfile(
  val id: String,
  val initials: String,
  val name: String,
  val teamName: String,
  val role: String,
  val liveHighlight: String,
  val matches: Int,
  val runs: Int,
  val average: String,
  val strikeRate: String,
  val wickets: Int,
  val economy: String,
  val recentScores: List<Int>,
  val vsOpponentsNote: String,
  val tintKey: TeamTintKey,
)

data class NewsArticle(
  val id: String,
  val categoryTag: String,
  val timeAgo: String,
  val headline: String,
  val summary: String,
  val author: String,
  val venueTag: String,
  val bodyParagraphs: List<String>,
)
