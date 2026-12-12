package com.example

import com.example.data.model.SubscriptionCatalog
import com.example.data.model.SubscriptionPlanId
import com.example.data.model.SubscriptionStatusKey
import com.example.data.model.UserAccount
import com.example.data.model.UserSubscription
import com.example.data.repository.WicketXRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class WicketXSubscriptionTest {

  @Test
  fun `plan pricing matches exact specification`() {
    assertEquals(0, SubscriptionCatalog.findPlan(SubscriptionPlanId.FREE).priceInr)
    assertEquals(11, SubscriptionCatalog.findPlan(SubscriptionPlanId.PRO_MONTHLY).priceInr)
    assertEquals(99, SubscriptionCatalog.findPlan(SubscriptionPlanId.PRO_YEARLY).priceInr)
    assertEquals(399, SubscriptionCatalog.findPlan(SubscriptionPlanId.PREMIUM_YEARLY).priceInr)
  }

  @Test
  fun `demo coupons validate scope and discount correctly`() {
    val proMonthly = SubscriptionCatalog.findPlan(SubscriptionPlanId.PRO_MONTHLY)
    val proYearly = SubscriptionCatalog.findPlan(SubscriptionPlanId.PRO_YEARLY)
    val premium = SubscriptionCatalog.findPlan(SubscriptionPlanId.PREMIUM_YEARLY)

    val (first5, first5Discount) = SubscriptionCatalog.evaluateCoupon("FIRST5", proMonthly)
    assertNotNull(first5)
    assertEquals(5, first5Discount)

    val (pro50Monthly, pro50MonthlyDiscount) = SubscriptionCatalog.evaluateCoupon("PRO50", proMonthly)
    assertNotNull(pro50Monthly)
    assertEquals(5, pro50MonthlyDiscount)

    val (pro50Valid, pro50YearlyDiscount) = SubscriptionCatalog.evaluateCoupon("pro50", proYearly)
    assertNotNull(pro50Valid)
    assertEquals(49, pro50YearlyDiscount)

    val (pro50PremiumInvalid, pro50PremiumDiscount) = SubscriptionCatalog.evaluateCoupon("PRO50", premium)
    assertNull(pro50PremiumInvalid)
    assertEquals(0, pro50PremiumDiscount)

    val (wicket20, wicket20Discount) = SubscriptionCatalog.evaluateCoupon("WICKET20", premium)
    assertNotNull(wicket20)
    assertEquals(79, wicket20Discount)
  }

  @Test
  fun `resolveStatusSummary enforces all five subscription status messages`() {
    val now = 1_750_000_000_000L
    val account = UserAccount(userId = "u1", email = "fan@example.com", fullName = "Fan")

    val noneSummary = WicketXRepository.resolveStatusSummary(account, emptyList(), now)
    assertEquals(SubscriptionStatusKey.NONE, noneSummary.statusKey)
    assertEquals("FREE MEMBER", noneSummary.badge.label)
    assertEquals("You haven't purchased a subscription yet.", noneSummary.statusMessage)

    val activeSub =
      UserSubscription(
        id = "s1",
        userId = "u1",
        planId = "pro_yearly",
        status = "demo_active",
        startedAtMs = now - 86_400_000L,
        expiresAtMs = now + 30L * 86_400_000L,
      )
    val activeSummary = WicketXRepository.resolveStatusSummary(account, listOf(activeSub), now)
    assertEquals(SubscriptionStatusKey.ACTIVE, activeSummary.statusKey)
    assertEquals("PRO MEMBER", activeSummary.badge.label)
    assertEquals("Your subscription is active.", activeSummary.statusMessage)

    val soonSub = activeSub.copy(expiresAtMs = now + 3L * 86_400_000L)
    val soonSummary = WicketXRepository.resolveStatusSummary(account, listOf(soonSub), now)
    assertEquals(SubscriptionStatusKey.EXPIRING_SOON, soonSummary.statusKey)
    assertEquals("Your subscription is ending soon.", soonSummary.statusMessage)

    val cancelledSub = activeSub.copy(status = "cancelled", cancelAtPeriodEnd = true)
    val cancelledSummary = WicketXRepository.resolveStatusSummary(account, listOf(cancelledSub), now)
    assertEquals(SubscriptionStatusKey.CANCELLED, cancelledSummary.statusKey)
    assertEquals(
      "Your subscription is cancelled but remains active until the expiry date.",
      cancelledSummary.statusMessage,
    )

    val expiredSub =
      UserSubscription(
        id = "s2",
        userId = "u1",
        planId = "premium_yearly",
        status = "demo_active",
        startedAtMs = now - 400L * 86_400_000L,
        expiresAtMs = now - 1000L,
      )
    val expiredSummary = WicketXRepository.resolveStatusSummary(account, listOf(expiredSub), now)
    assertEquals(SubscriptionStatusKey.EXPIRED, expiredSummary.statusKey)
    assertEquals(SubscriptionPlanId.FREE, expiredSummary.planId)
    assertEquals("FREE MEMBER", expiredSummary.badge.label)
    assertEquals(
      "Your subscription has expired. You are now on the Free Plan.",
      expiredSummary.statusMessage,
    )
  }
}
