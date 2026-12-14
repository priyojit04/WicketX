package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AccessRole(val label: String) {
  GUEST("Guest"),
  USER("Member"),
  ADMIN("Administrator"),
}

@Keep
@IgnoreExtraProperties
data class UserAccount(
  @DocumentId val id: String = "",
  val userId: String = "",
  val email: String = "",
  val phoneNumber: String = "",
  val fullName: String = "",
  val role: String = "user",
  val suspended: Boolean = false,
  val activePlanId: String = "free",
  val favoriteTeams: List<String> = listOf("India", "RCB", "Australia"),
  val favoritePlayers: List<String> = listOf("Virat Kohli", "J. Bumrah"),
  val reminderMatchIds: List<String> = emptyList(),
  val customAlertWickets: Boolean = true,
  val customAlertMilestones: Boolean = false,
  val customAlertPowerplay: Boolean = false,
  val pinnedMatchId: String = "",
  val playerUniqueId: String = "",
  val followedClubIds: List<String> = emptyList(),
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PlayerProfileRecord(
  @DocumentId val id: String = "",
  val playerUniqueId: String = "",
  val ownerUserId: String = "",
  val claimed: Boolean = true,
  val displayName: String = "",
  val roleLabel: String = "All-Rounder",
  val nationality: String = "",
  val battingStyle: String = "",
  val bowlingStyle: String = "",
  val photoUrl: String = "",
  val catches: Long = 0L,
  val matchesPlayed: Long = 0L,
  val totalRuns: Long = 0L,
  val totalBalls: Long = 0L,
  val fours: Long = 0L,
  val sixes: Long = 0L,
  val wickets: Long = 0L,
  val highScore: Long = 0L,
  val bowlingBalls: Long = 0L,
  val runsConceded: Long = 0L,
  val lastTournamentName: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun strikeRateDisplay(): String {
    if (totalBalls <= 0L) return "0.0"
    return String.format(java.util.Locale.US, "%.1f", (totalRuns * 100.0) / totalBalls)
  }

  fun averageDisplay(): String {
    if (matchesPlayed <= 0L) return "0.0"
    return String.format(java.util.Locale.US, "%.1f", totalRuns.toDouble() / matchesPlayed)
  }

  fun bowlingEconomyDisplay(): String {
    if (bowlingBalls <= 0L) return "0.00"
    val overs = bowlingBalls.toDouble() / 6.0
    return String.format(java.util.Locale.US, "%.2f", runsConceded.toDouble() / overs)
  }
}

@Keep
@IgnoreExtraProperties
data class TournamentRecord(
  @DocumentId val id: String = "",
  val name: String = "",
  val formatTag: String = "T20",
  val organizerUid: String = "",
  val organizerName: String = "",
  val venue: String = "",
  val seasonSummary: String = "",
  val maxTeams: Long = 8L,
  val registeredTeamIds: List<String> = emptyList(),
  val registeredTeamNames: List<String> = emptyList(),
  val status: String = "open",
  val moderated: Boolean = false,
  val moderationNote: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class TeamRecord(
  @DocumentId val id: String = "",
  val name: String = "",
  val shortCode: String = "",
  val city: String = "",
  val captainName: String = "",
  val ownerUserId: String = "",
  val rosterPlayerIds: List<String> = emptyList(),
  val tournamentIds: List<String> = emptyList(),
  val moderated: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ModerationReport(
  @DocumentId val id: String = "",
  val reporterUid: String = "",
  val targetType: String = "tournament",
  val targetId: String = "",
  val targetName: String = "",
  val reason: String = "",
  val status: String = "open",
  val adminNote: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ClubRecord(
  @DocumentId val id: String = "",
  val name: String = "",
  val shortCode: String = "",
  val city: String = "",
  val homeGround: String = "",
  val category: String = "Community Club",
  val description: String = "",
  val ownerUserId: String = "",
  val ownerName: String = "",
  val memberUserIds: List<String> = emptyList(),
  val status: String = "active",
  val moderated: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SupportTicket(
  @DocumentId val id: String = "",
  val userId: String = "",
  val userName: String = "",
  val category: String = "General Help",
  val subject: String = "",
  val message: String = "",
  val status: String = "open",
  val adminReply: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class MatchPlayerSlot(
  val slotId: String = "",
  val playerName: String = "",
  val playerUniqueId: String = "",
  val linkedById: Boolean = false,
  val teamSide: Long = 1L,
  val runs: Long = 0L,
  val balls: Long = 0L,
  val fours: Long = 0L,
  val sixes: Long = 0L,
  val wickets: Long = 0L,
  val bowlingBalls: Long = 0L,
  val runsConceded: Long = 0L,
) {
  fun qualifiesForProfileSync(): Boolean = PlayerIdCodec.isLinkedSlot(this)

  fun toFirestoreMap(): Map<String, Any> =
    mapOf(
      "slotId" to slotId,
      "playerName" to playerName.trim().take(80),
      "playerUniqueId" to PlayerIdCodec.normalize(playerUniqueId).take(32),
      "linkedById" to linkedById,
      "teamSide" to teamSide,
      "runs" to runs.coerceAtLeast(0L),
      "balls" to balls.coerceAtLeast(0L),
      "fours" to fours.coerceAtLeast(0L),
      "sixes" to sixes.coerceAtLeast(0L),
      "wickets" to wickets.coerceAtLeast(0L),
      "bowlingBalls" to bowlingBalls.coerceAtLeast(0L),
      "runsConceded" to runsConceded.coerceAtLeast(0L),
    )
}

object PlayerIdCodec {
  private val VALID_ID_REGEX = Regex("^[A-Za-z0-9_\\-]{4,32}$")

  fun normalize(raw: String): String = raw.trim().uppercase()

  fun isValid(raw: String): Boolean = VALID_ID_REGEX.matches(normalize(raw))

  fun deterministicIdForUid(uid: String): String {
    val cleanUid = uid.replace(Regex("[^A-Za-z0-9]"), "").uppercase()
    val digest = java.security.MessageDigest.getInstance("SHA-256").digest(uid.toByteArray())
    val hexSuffix = digest.take(3).joinToString("") { "%02X".format(it) }
    val prefix = cleanUid.take(2).ifEmpty { "PL" }
    return "WX-$prefix$hexSuffix"
  }

  fun generateRandomId(): String {
    val token = java.util.UUID.randomUUID().toString().replace("-", "").uppercase().take(8)
    return "WX-$token"
  }

  fun isLinkedSlot(slot: MatchPlayerSlot): Boolean =
    slot.linkedById && isValid(slot.playerUniqueId)

  fun filterPersistableSlots(roster: List<MatchPlayerSlot>): List<MatchPlayerSlot> =
    roster.filter { isLinkedSlot(it) }

  fun applyBallToRoster(
    roster: List<MatchPlayerSlot>,
    ballToken: String,
    strikerSlotId: String?,
    bowlerSlotId: String?,
  ): List<MatchPlayerSlot> {
    if (roster.isEmpty()) return roster
    val batterRuns =
      when (ballToken) {
        "1" -> 1L
        "2" -> 2L
        "3" -> 3L
        "4" -> 4L
        "6" -> 6L
        else -> 0L
      }
    val bowlerRuns =
      when (ballToken) {
        "1", "WD", "NB" -> 1L
        "2" -> 2L
        "3" -> 3L
        "4" -> 4L
        "6" -> 6L
        else -> 0L
      }
    val isLegalDelivery = ballToken != "WD" && ballToken != "NB"
    val isFour = ballToken == "4"
    val isSix = ballToken == "6"
    val isWicket = ballToken == "W"

    return roster.map { slot ->
      var updated = slot
      if (strikerSlotId != null && slot.slotId == strikerSlotId) {
        updated =
          updated.copy(
            runs = updated.runs + batterRuns,
            balls = updated.balls + if (isLegalDelivery) 1L else 0L,
            fours = updated.fours + if (isFour) 1L else 0L,
            sixes = updated.sixes + if (isSix) 1L else 0L,
          )
      }
      if (bowlerSlotId != null && slot.slotId == bowlerSlotId) {
        updated =
          updated.copy(
            wickets = updated.wickets + if (isWicket) 1L else 0L,
            bowlingBalls = updated.bowlingBalls + if (isLegalDelivery) 1L else 0L,
            runsConceded = updated.runsConceded + bowlerRuns,
          )
      }
      updated
    }
  }
}

@Keep
@IgnoreExtraProperties
data class UserSubscription(
  @DocumentId val id: String = "",
  val userId: String = "",
  val planId: String = "free",
  val status: String = "active",
  val provider: String = "google_play",
  val startedAtMs: Long = 0L,
  val expiresAtMs: Long = 0L,
  val cancelAtPeriodEnd: Boolean = false,
  val demoMode: Boolean = false,
  val couponCode: String? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PaymentTransaction(
  @DocumentId val id: String = "",
  val userId: String = "",
  val subscriptionId: String = "",
  val planId: String = "free",
  val couponCode: String? = null,
  val amountInr: Long = 0L,
  val discountInr: Long = 0L,
  val currency: String = "INR",
  val provider: String = "google_play",
  val idempotencyKey: String = "",
  val status: String = "captured",
  val invoiceNumber: String = "",
  val demoMode: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SubscriptionHistoryEntry(
  @DocumentId val id: String = "",
  val userId: String = "",
  val subscriptionId: String = "",
  val action: String = "activated",
  val fromPlanId: String = "free",
  val toPlanId: String = "free",
  val notes: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class LocalMatchRecord(
  @DocumentId val id: String = "",
  val userId: String = "",
  val creatorName: String = "",
  val matchTitle: String = "",
  val tournamentName: String = "",
  val tournamentId: String = "",
  val venue: String = "",
  val totalOvers: Long = 20L,
  val teamAName: String = "",
  val teamBName: String = "",
  val battingTeamIndex: Long = 1L,
  val inningsNumber: Long = 1L,
  val teamARuns: Long = 0L,
  val teamAWickets: Long = 0L,
  val teamABalls: Long = 0L,
  val teamBRuns: Long = 0L,
  val teamBWickets: Long = 0L,
  val teamBBalls: Long = 0L,
  val recentBalls: List<String> = emptyList(),
  val rosterPlayers: List<MatchPlayerSlot> = emptyList(),
  val statsSynced: Boolean = false,
  val status: String = "live",
  val resultText: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun oversDisplay(balls: Long): String {
    val whole = balls / 6
    val rem = balls % 6
    return "$whole.$rem"
  }

  fun crrDisplay(runs: Long, balls: Long): String {
    if (balls <= 0L) return "0.00"
    return String.format(java.util.Locale.US, "%.2f", (runs * 6.0) / balls)
  }

  fun activeCrr(): String {
    val (runs, balls) =
      if (battingTeamIndex == 1L) teamARuns to teamABalls else teamBRuns to teamBBalls
    return crrDisplay(runs, balls)
  }

  fun chaseRrr(): String? {
    if (inningsNumber != 2L || status != "live") return null
    val (chasingRuns, chasingBalls, target) =
      if (battingTeamIndex == 2L) {
        Triple(teamBRuns, teamBBalls, teamARuns + 1L)
      } else {
        Triple(teamARuns, teamABalls, teamBRuns + 1L)
      }
    val runsNeeded = (target - chasingRuns).coerceAtLeast(0L)
    if (runsNeeded == 0L) return "0.00"
    val ballsLeft = (totalOvers * 6L - chasingBalls).coerceAtLeast(0L)
    if (ballsLeft <= 0L) return null
    return String.format(java.util.Locale.US, "%.2f", (runsNeeded * 6.0) / ballsLeft)
  }

  fun linkedPlayerCount(): Int = rosterPlayers.count { PlayerIdCodec.isLinkedSlot(it) }

  fun guestPlayerCount(): Int = rosterPlayers.count { !PlayerIdCodec.isLinkedSlot(it) }

  fun belongsToTournament(tournament: TournamentRecord): Boolean {
    val cleanId = tournamentId.trim()
    if (cleanId.isNotEmpty() && tournament.id.isNotBlank()) {
      return cleanId == tournament.id
    }
    val cleanName = tournamentName.trim()
    return cleanName.isNotEmpty() && cleanName.equals(tournament.name.trim(), ignoreCase = true)
  }

  fun resolveAssociatedTournament(tournaments: List<TournamentRecord>): TournamentRecord? {
    if (tournaments.isEmpty()) return null
    val cleanId = tournamentId.trim()
    if (cleanId.isNotEmpty()) {
      tournaments.firstOrNull { it.id == cleanId }?.let { return it }
    }
    val cleanName = tournamentName.trim()
    if (cleanName.isNotEmpty()) {
      return tournaments.firstOrNull { it.name.trim().equals(cleanName, ignoreCase = true) }
    }
    return null
  }

  fun toCricketMatch(): CricketMatch {
    val cleanTeamA = teamAName.ifBlank { "Team A" }
    val cleanTeamB = teamBName.ifBlank { "Team B" }
    val codeA = cleanTeamA.filter { it.isLetterOrDigit() }.take(3).uppercase().ifBlank { "TMA" }
    val codeB = cleanTeamB.filter { it.isLetterOrDigit() }.take(3).uppercase().ifBlank { "TMB" }
    val mappedStatus =
      when (status) {
        "completed" -> MatchStatus.COMPLETED
        "upcoming" -> MatchStatus.UPCOMING
        "abandoned" -> MatchStatus.ABANDONED
        else -> MatchStatus.LIVE
      }
    val badge =
      when (mappedStatus) {
        MatchStatus.LIVE -> "LIVE"
        MatchStatus.UPCOMING -> "UPCOMING"
        MatchStatus.COMPLETED -> "COMPLETED"
        MatchStatus.ABANDONED -> "ABANDONED"
      }
    val topBatter = rosterPlayers.maxByOrNull { it.runs }?.takeIf { it.runs > 0L || it.balls > 0L }
    val topBowler = rosterPlayers.maxByOrNull { it.wickets * 100L - it.runsConceded }?.takeIf { it.wickets > 0L || it.bowlingBalls > 0L }
    val performers =
      buildList {
        if (topBatter != null) add("${topBatter.playerName} ${topBatter.runs}(${topBatter.balls})")
        if (topBowler != null) add("${topBowler.playerName} ${topBowler.wickets}/${topBowler.runsConceded}")
      }.joinToString(" · ").ifBlank {
        if (creatorName.isNotBlank()) "Scorer: $creatorName" else "Public WicketX Match"
      }

    val batters =
      rosterPlayers
        .filter { it.runs > 0L || it.balls > 0L }
        .map { slot ->
          BatterStat(
            name = slot.playerName.ifBlank { "Batter" },
            runs = slot.runs.toInt(),
            balls = slot.balls.toInt(),
            fours = slot.fours.toInt(),
            sixes = slot.sixes.toInt(),
            dismissal = if (PlayerIdCodec.isLinkedSlot(slot)) "ID: ${slot.playerUniqueId}" else "Club player",
            isNotOut = mappedStatus == MatchStatus.LIVE,
          )
        }
    val bowlers =
      rosterPlayers
        .filter { it.bowlingBalls > 0L || it.wickets > 0L || it.runsConceded > 0L }
        .map { slot ->
          BowlerStat(
            name = slot.playerName.ifBlank { "Bowler" },
            overs = oversDisplay(slot.bowlingBalls),
            maidens = 0,
            runs = slot.runsConceded.toInt(),
            wickets = slot.wickets.toInt(),
          )
        }

    return CricketMatch(
      id = id,
      title = matchTitle.ifBlank { "$cleanTeamA vs $cleanTeamB" },
      seriesName = tournamentName.ifBlank { "WicketX Global Matchday" },
      tournamentId = tournamentId,
      venue = venue.ifBlank { "Local Ground" },
      formatLabel = "${totalOvers} OV",
      categories = listOf(MatchCategory.ALL, MatchCategory.DOMESTIC),
      status = mappedStatus,
      statusBadge = badge,
      teamA =
        TeamScore(
          code = codeA,
          name = cleanTeamA,
          shortCode = codeA,
          runs = teamARuns.toInt(),
          wickets = teamAWickets.toInt(),
          overs = oversDisplay(teamABalls),
          yetToBat = mappedStatus == MatchStatus.UPCOMING,
          tintKey = TeamTintKey.CLUB,
        ),
      teamB =
        TeamScore(
          code = codeB,
          name = cleanTeamB,
          shortCode = codeB,
          runs = teamBRuns.toInt(),
          wickets = teamBWickets.toInt(),
          overs = oversDisplay(teamBBalls),
          yetToBat = mappedStatus == MatchStatus.UPCOMING || (inningsNumber < 2L && teamBBalls == 0L && teamBRuns == 0L),
          tintKey = TeamTintKey.RCB,
        ),
      summaryLine =
        resultText.ifBlank {
          when (mappedStatus) {
            MatchStatus.LIVE -> "Match in progress"
            MatchStatus.UPCOMING -> "Upcoming public fixture"
            MatchStatus.COMPLETED -> "Match completed"
            MatchStatus.ABANDONED -> "Match abandoned"
          }
        },
      crr = if (mappedStatus == MatchStatus.LIVE) activeCrr() else "",
      rrr = chaseRrr() ?: "",
      recentBalls = recentBalls,
      keyPerformers = performers,
      startTime = if (mappedStatus == MatchStatus.UPCOMING) "Scheduled" else "",
      isLocalClub = true,
      battingCard = batters,
      bowlingCard = bowlers,
    )
  }
}

data class GlobalFeedStats(
  val totalMatches: Int = 0,
  val liveMatches: Int = 0,
  val upcomingMatches: Int = 0,
  val completedMatches: Int = 0,
  val abandonedMatches: Int = 0,
  val totalTournaments: Int = 0,
  val totalTeams: Int = 0,
  val totalPlayers: Int = 0,
  val totalRuns: Long = 0L,
  val totalWickets: Long = 0L,
) {
  companion object {
    fun from(
      matches: List<LocalMatchRecord>,
      tournaments: List<TournamentRecord>,
      teams: List<TeamRecord>,
      players: List<PlayerProfileRecord>,
    ): GlobalFeedStats =
      GlobalFeedStats(
        totalMatches = matches.size,
        liveMatches = matches.count { it.status == "live" },
        upcomingMatches = matches.count { it.status == "upcoming" },
        completedMatches = matches.count { it.status == "completed" },
        abandonedMatches = matches.count { it.status == "abandoned" },
        totalTournaments = tournaments.size,
        totalTeams = teams.size,
        totalPlayers = players.size,
        totalRuns = matches.sumOf { it.teamARuns.coerceAtLeast(0L) + it.teamBRuns.coerceAtLeast(0L) },
        totalWickets = matches.sumOf { it.teamAWickets.coerceAtLeast(0L) + it.teamBWickets.coerceAtLeast(0L) },
      )
  }
}

data class PaginatedLiveMatches(
  val matches: List<LocalMatchRecord> = emptyList(),
  val pageLimit: Long = 20L,
  val hasMore: Boolean = false,
)
