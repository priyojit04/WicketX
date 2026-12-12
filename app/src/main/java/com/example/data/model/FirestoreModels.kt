package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserAccount(
  @DocumentId val id: String = "",
  val userId: String = "",
  val email: String = "",
  val fullName: String = "",
  val role: String = "user",
  val activePlanId: String = "free",
  val favoriteTeams: List<String> = listOf("India", "RCB", "Australia"),
  val favoritePlayers: List<String> = listOf("Virat Kohli", "J. Bumrah"),
  val reminderMatchIds: List<String> = emptyList(),
  val customAlertWickets: Boolean = true,
  val customAlertMilestones: Boolean = false,
  val customAlertPowerplay: Boolean = false,
  val pinnedMatchId: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class UserSubscription(
  @DocumentId val id: String = "",
  val userId: String = "",
  val planId: String = "free",
  val status: String = "demo_active",
  val provider: String = "demo",
  val startedAtMs: Long = 0L,
  val expiresAtMs: Long = 0L,
  val cancelAtPeriodEnd: Boolean = false,
  val demoMode: Boolean = true,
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
  val provider: String = "demo",
  val idempotencyKey: String = "",
  val status: String = "demo_success",
  val invoiceNumber: String = "",
  val demoMode: Boolean = true,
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
  val matchTitle: String = "",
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
}
