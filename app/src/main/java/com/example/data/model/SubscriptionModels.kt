package com.example.data.model

enum class SubscriptionPlanId(val wireId: String, val tierRank: Int) {
  FREE("free", 0),
  PRO_MONTHLY("pro_monthly", 1),
  PRO_YEARLY("pro_yearly", 1),
  PREMIUM_YEARLY("premium_yearly", 2);

  companion object {
    fun fromWireId(raw: String?): SubscriptionPlanId =
      entries.firstOrNull { it.wireId == raw } ?: FREE
  }
}

enum class EntitlementFeature(val label: String, val requiredTierRank: Int) {
  LIVE_SCORES("All live scores, commentary & scorecards", 0),
  AD_FREE("Ad-free experience", 1),
  WAGON_WHEEL("Advanced Wagon Wheel", 1),
  MANHATTAN_CHART("Manhattan Chart", 1),
  WORM_CHART("Worm Chart", 1),
  MOMENTUM_GRAPH("Match Momentum Graphs", 1),
  ADVANCED_ANALYTICS("Detailed batting, bowling & team analytics", 1),
  CUSTOM_ALERTS("Live score pinning & match notifications (Free for all)", 0),
  DEEP_PLAYER_COMPARISON("Deep player comparison", 2),
  ADVANCED_H2H("Advanced head-to-head analysis", 2),
  CUSTOM_DASHBOARD("Custom analytics dashboard & historical insights", 2),
  EXCLUSIVE_REPORTS("Exclusive cricket reports & career insights", 2),
  PRIORITY_SUPPORT("Priority customer support", 2),
}

enum class SubscriptionStatusKey {
  ACTIVE,
  EXPIRING_SOON,
  EXPIRED,
  CANCELLED,
  NONE,
}

data class SubscriptionPlanSpec(
  val id: SubscriptionPlanId,
  val name: String,
  val priceInr: Int,
  val billingCycleLabel: String,
  val priceDisplay: String,
  val durationDays: Int?,
  val badgeLabel: String,
  val highlights: List<String>,
)

data class SubscriptionBadge(
  val label: String,
  val tier: String,
)

data class SubscriptionStatusSummary(
  val planId: SubscriptionPlanId,
  val planName: String,
  val badge: SubscriptionBadge,
  val statusKey: SubscriptionStatusKey,
  val statusMessage: String,
  val priceDisplay: String,
  val startedAtMs: Long,
  val expiresAtMs: Long,
  val cancelAtPeriodEnd: Boolean,
  val unlockedFeatures: List<String>,
  val demoMode: Boolean = false,
  val activeSubscriptionDocId: String? = null,
)

object SubscriptionCatalog {
  val plans: List<SubscriptionPlanSpec> =
    listOf(
      SubscriptionPlanSpec(
        id = SubscriptionPlanId.FREE,
        name = "Free",
        priceInr = 0,
        billingCycleLabel = "Lifetime (Perpetual)",
        priceDisplay = "₹0 / Lifetime",
        durationDays = null,
        badgeLabel = "FREE MEMBER",
        highlights =
          listOf(
            "All Live Cricket Scores, ball-by-ball commentary & full match scorecards",
            "Match schedule, International cricket, IPL & T20 leagues",
            "Player & team profiles, tournament info, points tables & cricket news",
            "Basic match statistics, basic cricket analytics & match results history",
            "Favorite teams & players, live score pinning & standard match notifications",
          ),
      ),
      SubscriptionPlanSpec(
        id = SubscriptionPlanId.PRO_MONTHLY,
        name = "WicketX Pro Monthly",
        priceInr = 11,
        billingCycleLabel = "Monthly (30 days)",
        priceDisplay = "₹11/month",
        durationDays = 30,
        badgeLabel = "PRO MEMBER",
        highlights =
          listOf(
            "Everything in Free + Ad-free experience",
            "Advanced Wagon Wheel, Manhattan Chart, Worm Chart & Match Momentum Graphs",
            "Detailed bowling & batting analytics and advanced player statistics",
            "Team performance comparison, extended historical stats & advanced match insights",
            "Custom match notifications & advanced performance trends",
          ),
      ),
      SubscriptionPlanSpec(
        id = SubscriptionPlanId.PRO_YEARLY,
        name = "WicketX Pro Yearly",
        priceInr = 99,
        billingCycleLabel = "Yearly · 12 months (365 days)",
        priceDisplay = "₹99/year",
        durationDays = 365,
        badgeLabel = "PRO MEMBER",
        highlights =
          listOf(
            "All WicketX Pro features for 12 full months (billed ₹99 total — save ₹33 vs monthly)",
            "Ad-free experience + Wagon Wheel, Manhattan, Worm & Match Momentum Graphs",
            "Detailed bowling & batting analytics and advanced player statistics",
            "Team performance comparison, extended historical stats & advanced match insights",
            "Custom match notifications & advanced performance trends",
          ),
      ),
      SubscriptionPlanSpec(
        id = SubscriptionPlanId.PREMIUM_YEARLY,
        name = "WicketX Premium",
        priceInr = 399,
        billingCycleLabel = "Yearly only (365 days)",
        priceDisplay = "₹399/year",
        durationDays = 365,
        badgeLabel = "PREMIUM MEMBER",
        highlights =
          listOf(
            "Everything in Pro + Deep player comparison & advanced head-to-head analysis",
            "Complete historical performance insights & custom analytics dashboard",
            "Exclusive cricket reports, premium performance analytics & career insights",
            "Priority customer support (support.wicketx@gmail.com)",
          ),
      ),
    )

  fun findPlan(id: SubscriptionPlanId): SubscriptionPlanSpec =
    plans.firstOrNull { it.id == id } ?: plans.first()
}
