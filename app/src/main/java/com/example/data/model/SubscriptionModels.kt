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

data class DemoCoupon(
  val code: String,
  val description: String,
  val discountPercent: Int = 0,
  val flatDiscountInr: Int = 0,
  val minPlanRank: Int = 1,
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
  val demoMode: Boolean,
  val activeSubscriptionDocId: String? = null,
)

object SubscriptionCatalog {
  val plans: List<SubscriptionPlanSpec> =
    listOf(
      SubscriptionPlanSpec(
        id = SubscriptionPlanId.FREE,
        name = "Free Plan",
        priceInr = 0,
        billingCycleLabel = "Lifetime",
        priceDisplay = "₹0 / Lifetime",
        durationDays = null,
        badgeLabel = "FREE MEMBER",
        highlights =
          listOf(
            "All Live Cricket Scores & Ball-by-ball commentary",
            "Full match scorecards, schedules & IPL / T20 leagues",
            "Player & team profiles, points tables & news",
            "Free Live Score Pin, Team/Tournament Auto-Follow & Match Alerts",
          ),
      ),
      SubscriptionPlanSpec(
        id = SubscriptionPlanId.PRO_MONTHLY,
        name = "WicketX Pro (Monthly)",
        priceInr = 11,
        billingCycleLabel = "Monthly (30 days)",
        priceDisplay = "₹11/month",
        durationDays = 30,
        badgeLabel = "PRO MEMBER",
        highlights =
          listOf(
            "Everything in Free + Ad-free experience",
            "Wagon Wheel, Manhattan, Worm & Momentum Graphs",
            "Detailed batting & bowling analytics",
            "Team comparison & advanced match insights",
          ),
      ),
      SubscriptionPlanSpec(
        id = SubscriptionPlanId.PRO_YEARLY,
        name = "WicketX Pro (Yearly)",
        priceInr = 99,
        billingCycleLabel = "Yearly (12 months total)",
        priceDisplay = "₹99/year",
        durationDays = 365,
        badgeLabel = "PRO MEMBER",
        highlights =
          listOf(
            "All WicketX Pro features for 12 full months",
            "Billed ₹99 total per year (save ₹33 vs monthly)",
            "Wagon Wheel, Manhattan, Worm & Momentum Graphs",
            "Extended historical stats & Pro match insights",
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
            "Everything in Pro + Deep player comparison",
            "Advanced head-to-head analysis & career insights",
            "Custom analytics dashboard & exclusive reports",
            "Priority email support: support.wicketx@gmail.com",
          ),
      ),
    )

  val coupons: List<DemoCoupon> =
    listOf(
      DemoCoupon(
        code = "WICKET20",
        description = "20% off any paid Pro or Premium demo plan",
        discountPercent = 20,
        minPlanRank = 1,
      ),
      DemoCoupon(
        code = "PRO50",
        description = "50% off Pro Monthly or Pro Yearly demo plans",
        discountPercent = 50,
        minPlanRank = 1,
      ),
      DemoCoupon(
        code = "FIRST5",
        description = "₹5 flat demo discount on any paid plan",
        flatDiscountInr = 5,
        minPlanRank = 1,
      ),
    )

  fun findPlan(id: SubscriptionPlanId): SubscriptionPlanSpec =
    plans.firstOrNull { it.id == id } ?: plans.first()

  fun evaluateCoupon(code: String, plan: SubscriptionPlanSpec): Pair<DemoCoupon?, Int> {
    if (plan.priceInr <= 0) return null to 0
    val normalized = code.trim().uppercase()
    val coupon = coupons.firstOrNull { it.code == normalized } ?: return null to 0
    if (normalized == "PRO50" && plan.id == SubscriptionPlanId.PREMIUM_YEARLY) {
      return null to 0
    }
    val discount =
      if (coupon.discountPercent > 0) {
        (plan.priceInr * coupon.discountPercent) / 100
      } else {
        coupon.flatDiscountInr.coerceAtMost(plan.priceInr)
      }
    return coupon to discount.coerceAtMost(plan.priceInr)
  }
}
