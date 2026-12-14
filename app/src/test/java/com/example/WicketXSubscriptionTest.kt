package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.example.data.model.AccessRole
import com.example.data.model.PaymentTransaction
import com.example.data.model.SubscriptionBadge
import com.example.data.model.SubscriptionCatalog
import com.example.data.model.SubscriptionPlanId
import com.example.data.model.SubscriptionStatusKey
import com.example.data.model.SubscriptionStatusSummary
import com.example.data.model.UserAccount
import com.example.data.model.UserSubscription
import com.example.data.repository.WicketXRepository
import com.example.ui.screens.SubscriptionPlansScreen
import com.example.ui.theme.WicketXTheme
import com.example.ui.viewmodel.WicketXUserDashboard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WicketXSubscriptionTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `plan pricing durations and benefits match exact specification`() {
    assertEquals(4, SubscriptionCatalog.plans.size)

    val free = SubscriptionCatalog.findPlan(SubscriptionPlanId.FREE)
    assertEquals("Free", free.name)
    assertEquals(0, free.priceInr)
    assertNull(free.durationDays)
    assertEquals("₹0 / Lifetime", free.priceDisplay)
    assertTrue(free.highlights.any { it.contains("Live Cricket Scores", ignoreCase = true) })

    val proMonthly = SubscriptionCatalog.findPlan(SubscriptionPlanId.PRO_MONTHLY)
    assertEquals("WicketX Pro Monthly", proMonthly.name)
    assertEquals(11, proMonthly.priceInr)
    assertEquals(30, proMonthly.durationDays)
    assertEquals("₹11/month", proMonthly.priceDisplay)
    assertTrue(proMonthly.highlights.any { it.contains("Wagon Wheel", ignoreCase = true) })

    val proYearly = SubscriptionCatalog.findPlan(SubscriptionPlanId.PRO_YEARLY)
    assertEquals("WicketX Pro Yearly", proYearly.name)
    assertEquals(99, proYearly.priceInr)
    assertEquals(365, proYearly.durationDays)
    assertEquals("₹99/year", proYearly.priceDisplay)
    assertTrue(proYearly.highlights.any { it.contains("12 full months", ignoreCase = true) })

    val premium = SubscriptionCatalog.findPlan(SubscriptionPlanId.PREMIUM_YEARLY)
    assertEquals("WicketX Premium", premium.name)
    assertEquals(399, premium.priceInr)
    assertEquals(365, premium.durationDays)
    assertEquals("₹399/year", premium.priceDisplay)
    assertTrue(premium.billingCycleLabel.contains("Yearly only", ignoreCase = true))
    assertTrue(premium.highlights.any { it.contains("support.wicketx@gmail.com") })
  }

  @Test
  fun `resolveStatusSummary enforces all five statuses and preserves legacy subscriptions`() {
    val now = 1_750_000_000_000L
    val account = UserAccount(userId = "u1", email = "fan@example.com", fullName = "Fan")

    val noneSummary = WicketXRepository.resolveStatusSummary(account, emptyList(), now)
    assertEquals(SubscriptionStatusKey.NONE, noneSummary.statusKey)
    assertEquals("FREE MEMBER", noneSummary.badge.label)
    assertEquals("You haven't purchased a subscription yet.", noneSummary.statusMessage)
    assertFalse(noneSummary.demoMode)

    // Active verified subscription
    val verifiedActiveSub =
      UserSubscription(
        id = "s1",
        userId = "u1",
        planId = "pro_yearly",
        status = "active",
        provider = "google_play",
        startedAtMs = now - 86_400_000L,
        expiresAtMs = now + 30L * 86_400_000L,
        demoMode = false,
      )
    val activeSummary = WicketXRepository.resolveStatusSummary(account, listOf(verifiedActiveSub), now)
    assertEquals(SubscriptionStatusKey.ACTIVE, activeSummary.statusKey)
    assertEquals("PRO MEMBER", activeSummary.badge.label)
    assertEquals("Your subscription is active.", activeSummary.statusMessage)
    assertFalse(activeSummary.demoMode)

    // Preserved legacy subscription record
    val legacyActiveSub =
      verifiedActiveSub.copy(
        id = "s_legacy",
        status = "demo_active",
        provider = "demo",
        demoMode = true,
      )
    val legacySummary = WicketXRepository.resolveStatusSummary(account, listOf(legacyActiveSub), now)
    assertEquals(SubscriptionStatusKey.ACTIVE, legacySummary.statusKey)
    assertEquals(SubscriptionPlanId.PRO_YEARLY, legacySummary.planId)

    val soonSub = verifiedActiveSub.copy(expiresAtMs = now + 3L * 86_400_000L)
    val soonSummary = WicketXRepository.resolveStatusSummary(account, listOf(soonSub), now)
    assertEquals(SubscriptionStatusKey.EXPIRING_SOON, soonSummary.statusKey)
    assertEquals("Your subscription is ending soon.", soonSummary.statusMessage)

    val cancelledSub = verifiedActiveSub.copy(status = "cancelled", cancelAtPeriodEnd = true)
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
        status = "active",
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
    assertFalse(expiredSummary.demoMode)
  }

  @Test
  fun `SubscriptionPlansScreen displays four plans payment history and removes demo checkout and coupons`() {
    val freePlan = SubscriptionCatalog.findPlan(SubscriptionPlanId.FREE)
    val tx =
      PaymentTransaction(
        id = "tx-1",
        userId = "u1",
        subscriptionId = "sub-1",
        planId = SubscriptionPlanId.PRO_YEARLY.wireId,
        amountInr = 99L,
        currency = "INR",
        provider = "razorpay",
        idempotencyKey = "idem-12345678",
        status = "captured",
        invoiceNumber = "INV-20261101-9901",
        demoMode = false,
      )
    val dashboard =
      WicketXUserDashboard(
        accessRole = AccessRole.USER,
        account = UserAccount(userId = "u1", email = "fan@example.com", fullName = "Cricket Fan"),
        transactions = listOf(tx),
        statusSummary =
          SubscriptionStatusSummary(
            planId = SubscriptionPlanId.FREE,
            planName = freePlan.name,
            badge = SubscriptionBadge("FREE MEMBER", "free"),
            statusKey = SubscriptionStatusKey.NONE,
            statusMessage = "You haven't purchased a subscription yet.",
            priceDisplay = freePlan.priceDisplay,
            startedAtMs = 0L,
            expiresAtMs = 0L,
            cancelAtPeriodEnd = false,
            unlockedFeatures = emptyList(),
            demoMode = false,
          ),
      )

    var refreshCount = 0
    composeTestRule.setContent {
      WicketXTheme {
        SubscriptionPlansScreen(
          dashboard = dashboard,
          isBusy = false,
          lastReceipt = null,
          onDismissReceipt = {},
          onRefreshStatus = { refreshCount++ },
          onCancelSubscription = {},
          onAdminGrantPlan = {},
          onOpenSupport = {},
          onBack = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("sync_subscription_status_button").performClick()
    assertEquals(1, refreshCount)

    // All 4 plans rendered with exact names & pricing
    composeTestRule.onNodeWithTag("subscription_plans_list").performScrollToNode(hasTestTag("plan_card_free"))
    composeTestRule.onNodeWithTag("plan_card_free").assertIsDisplayed()
    assertTrue(composeTestRule.onAllNodesWithText("₹0 / Lifetime").fetchSemanticsNodes().isNotEmpty())

    composeTestRule.onNodeWithTag("subscription_plans_list").performScrollToNode(hasTestTag("plan_card_pro_monthly"))
    composeTestRule.onNodeWithTag("plan_card_pro_monthly").assertIsDisplayed()
    composeTestRule.onNodeWithText("₹11/month").assertIsDisplayed()

    composeTestRule.onNodeWithTag("subscription_plans_list").performScrollToNode(hasTestTag("plan_card_pro_yearly"))
    composeTestRule.onNodeWithTag("plan_card_pro_yearly").assertIsDisplayed()
    assertTrue(composeTestRule.onAllNodesWithText("₹99/year").fetchSemanticsNodes().isNotEmpty())

    composeTestRule.onNodeWithTag("subscription_plans_list").performScrollToNode(hasTestTag("plan_card_premium_yearly"))
    composeTestRule.onNodeWithTag("plan_card_premium_yearly").assertIsDisplayed()
    composeTestRule.onNodeWithText("₹399/year").assertIsDisplayed()

    composeTestRule.onNodeWithTag("subscription_plans_list").performScrollToNode(hasTestTag("subscription_summary_card"))
    composeTestRule.onNodeWithTag("subscription_summary_card").assertIsDisplayed()

    composeTestRule.onNodeWithTag("subscription_plans_list").performScrollToNode(hasTestTag("payment_history_item_INV-20261101-9901"))
    composeTestRule.onNodeWithTag("payment_history_item_INV-20261101-9901").assertIsDisplayed()

    // Demo checkout summary, fake coupons, demo mode totals, and fake confirmations are completely absent
    assertEquals(0, composeTestRule.onAllNodesWithTag("coupon_code_input").fetchSemanticsNodes().size)
    assertEquals(0, composeTestRule.onAllNodesWithTag("confirm_demo_checkout_button").fetchSemanticsNodes().size)
    assertEquals(0, composeTestRule.onAllNodesWithText("Demo", substring = true, ignoreCase = true).fetchSemanticsNodes().size)
    assertEquals(0, composeTestRule.onAllNodesWithText("Coupon", substring = true, ignoreCase = true).fetchSemanticsNodes().size)
    assertEquals(0, composeTestRule.onAllNodesWithText("WICKET20", substring = true).fetchSemanticsNodes().size)
    assertEquals(0, composeTestRule.onAllNodesWithText("PRO50", substring = true).fetchSemanticsNodes().size)
    assertEquals(0, composeTestRule.onAllNodesWithText("FIRST5", substring = true).fetchSemanticsNodes().size)
  }
}
