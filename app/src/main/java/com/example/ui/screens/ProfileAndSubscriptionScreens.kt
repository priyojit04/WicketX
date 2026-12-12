package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.EntitlementFeature
import com.example.data.model.PaymentTransaction
import com.example.data.model.SubscriptionCatalog
import com.example.data.model.SubscriptionPlanId
import com.example.data.model.SubscriptionPlanSpec
import com.example.data.model.SubscriptionStatusKey
import com.example.ui.components.SubscriptionBadgePill
import com.example.ui.theme.WicketXScoreTypography
import com.example.ui.theme.WicketXThemeTokens
import com.example.ui.viewmodel.WicketXUserDashboard
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun formatEpochDate(ms: Long): String {
  if (ms <= 0L) return "Lifetime"
  return SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(ms))
}

@Composable
fun ProfileTabScreen(
  dashboard: WicketXUserDashboard,
  isBusy: Boolean,
  onOpenUpgradePlans: () -> Unit,
  onCancelSubscription: () -> Unit,
  onUpdateCustomAlerts: (Boolean, Boolean, Boolean) -> Unit,
  onEditFavoriteTeams: () -> Unit,
  onSimulateExpiringSoon: () -> Unit,
  onSimulateExpiryDowngrade: () -> Unit,
  onAdminExtendDays: (Int) -> Unit,
  onAdminGrantPremium: () -> Unit,
  onAdminRevokeFree: () -> Unit,
  onSignOut: () -> Unit,
) {
  val colors = WicketXThemeTokens.colors
  val summary = dashboard.statusSummary
  val hasPro = dashboard.hasFeature(EntitlementFeature.CUSTOM_ALERTS)
  val hasPrioritySupport = dashboard.hasFeature(EntitlementFeature.PRIORITY_SUPPORT)

  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier =
        Modifier
          .widthIn(max = 760.dp)
          .fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Demo mode disclosure
      item {
        Surface(
          color = colors.primaryContainer.copy(alpha = 0.7f),
          shape = MaterialTheme.shapes.medium,
          border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.5f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = stringResource(id = R.string.demo_subscription_banner),
            style = MaterialTheme.typography.labelLarge,
            color = colors.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          )
        }
      }

      // User Account Card
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
          border = BorderStroke(1.dp, colors.outlineVariant),
          shape = MaterialTheme.shapes.large,
        ) {
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = dashboard.account.fullName.ifBlank { "Cricket Fan" },
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              if (dashboard.account.email.isNotBlank()) {
                Text(
                  text = dashboard.account.email,
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.onSurfaceVariant,
                )
              }
              Spacer(modifier = Modifier.height(4.dp))
              SubscriptionBadgePill(badge = summary.badge)
            }
            OutlinedButton(
              onClick = onSignOut,
              border = BorderStroke(1.dp, colors.outline),
              modifier = Modifier.testTag("sign_out_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.Logout,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(16.dp),
              )
              Spacer(Modifier.width(6.dp))
              Text("Sign out", color = MaterialTheme.colorScheme.onSurface)
            }
          }
        }
      }

      // Active Subscription Status Contract Card
      item {
        val statusColor =
          when (summary.statusKey) {
            SubscriptionStatusKey.ACTIVE -> colors.neonGreen
            SubscriptionStatusKey.EXPIRING_SOON, SubscriptionStatusKey.CANCELLED -> colors.warning
            SubscriptionStatusKey.EXPIRED -> colors.liveDot
            SubscriptionStatusKey.NONE -> colors.onSurfaceVariant
          }

        Card(
          modifier = Modifier.fillMaxWidth(),
          colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
          border = BorderStroke(1.dp, colors.outlineVariant),
          shape = MaterialTheme.shapes.large,
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text(
                  text = summary.planName,
                  style = MaterialTheme.typography.headlineMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = summary.priceDisplay,
                  style = WicketXScoreTypography.ScoreMd,
                  color = colors.neonGreen,
                )
              }
              SubscriptionBadgePill(badge = summary.badge)
            }

            Text(
              text = summary.statusMessage,
              style = MaterialTheme.typography.titleMedium,
              color = statusColor,
              modifier = Modifier.testTag("subscription_status_message"),
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column {
                Text("Started", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                Text(
                  text = formatEpochDate(summary.startedAtMs),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              Column(horizontalAlignment = Alignment.End) {
                Text(
                  text = if (summary.cancelAtPeriodEnd) "Access Ends" else "Renews / Expires",
                  style = MaterialTheme.typography.labelSmall,
                  color = colors.onSurfaceVariant,
                )
                Text(
                  text = formatEpochDate(summary.expiresAtMs),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }

            HorizontalDivider(color = colors.outlineVariant)

            Text(
              text = "Unlocked Entitlements",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            summary.unlockedFeatures.take(6).forEach { feat ->
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = colors.neonGreen, modifier = Modifier.size(16.dp))
                Text(feat, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Button(
                onClick = onOpenUpgradePlans,
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
                modifier = Modifier.weight(1f).height(48.dp).testTag("manage_plans_button"),
              ) {
                Icon(Icons.Filled.WorkspacePremium, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (summary.planId == SubscriptionPlanId.FREE) "Upgrade Plan" else "Change Plan")
              }
              if (summary.planId != SubscriptionPlanId.FREE && !summary.cancelAtPeriodEnd) {
                OutlinedButton(
                  onClick = onCancelSubscription,
                  enabled = !isBusy,
                  border = BorderStroke(1.dp, colors.warning),
                  modifier = Modifier.height(48.dp).testTag("cancel_subscription_button"),
                ) {
                  Text("Cancel", color = colors.warning)
                }
              }
            }
          }
        }
      }

      // Custom Match Notifications (Pro Entitlement)
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
          border = BorderStroke(1.dp, colors.outlineVariant),
          shape = MaterialTheme.shapes.large,
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                  imageVector = if (hasPro) Icons.Filled.NotificationsActive else Icons.Filled.Lock,
                  contentDescription = null,
                  tint = if (hasPro) colors.neonGreen else colors.warning,
                  modifier = Modifier.size(20.dp),
                )
                Text(
                  text = "Custom Match Alerts",
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              TextButton(onClick = onEditFavoriteTeams) {
                Text("Teams (${dashboard.account.favoriteTeams.size})", color = colors.neonGreen)
              }
            }

            if (!hasPro) {
              Text(
                text = "Standard score alerts are active for free. Upgrade to WicketX Pro for custom wicket, milestone, and powerplay alerts.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
              )
            }

            AlertSwitchRow(
              label = "Every Wicket Alert",
              checked = dashboard.account.customAlertWickets,
              enabled = hasPro,
              onCheckedChange = {
                onUpdateCustomAlerts(it, dashboard.account.customAlertMilestones, dashboard.account.customAlertPowerplay)
              },
            )
            AlertSwitchRow(
              label = "50 / 100 Batter Milestones",
              checked = dashboard.account.customAlertMilestones,
              enabled = hasPro,
              onCheckedChange = {
                onUpdateCustomAlerts(dashboard.account.customAlertWickets, it, dashboard.account.customAlertPowerplay)
              },
            )
            AlertSwitchRow(
              label = "Powerplay & Death Over Momentum",
              checked = dashboard.account.customAlertPowerplay,
              enabled = hasPro,
              onCheckedChange = {
                onUpdateCustomAlerts(dashboard.account.customAlertWickets, dashboard.account.customAlertMilestones, it)
              },
            )
          }
        }
      }

      // Priority Support Card
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
          border = BorderStroke(1.dp, if (hasPrioritySupport) colors.premiumGold else colors.outlineVariant),
          shape = MaterialTheme.shapes.large,
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(
                imageVector = if (hasPrioritySupport) Icons.Filled.SupportAgent else Icons.Filled.Lock,
                contentDescription = null,
                tint = if (hasPrioritySupport) colors.premiumGold else colors.onSurfaceVariant,
              )
              Text(
                text = "Priority Customer Support",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            if (hasPrioritySupport) {
              Text(
                text = "Email: ${stringResource(id = R.string.priority_support_email)}",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.neonGreen,
              )
              Text(
                text = "Priority Desk: ${stringResource(id = R.string.priority_support_phone)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            } else {
              Text(
                text = "Dedicated priority support (${stringResource(id = R.string.priority_support_email)}) is unlocked on WicketX Premium (₹399/yr).",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
              )
            }
          }
        }
      }

      // Demo Lifecycle & Admin Test Controls
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
          border = BorderStroke(1.dp, colors.outlineVariant),
          shape = MaterialTheme.shapes.large,
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = colors.neonGreen)
              Text(
                text = "Demo Subscription & Admin Controls",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            Text(
              text = "Test subscription states, manual admin grants, extensions, and expiry auto-downgrade in Demo Mode.",
              style = MaterialTheme.typography.bodySmall,
              color = colors.onSurfaceVariant,
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              OutlinedButton(
                onClick = onAdminGrantPremium,
                enabled = !isBusy,
                modifier = Modifier.weight(1f).testTag("demo_admin_grant_premium"),
              ) {
                Text("Grant Premium", style = MaterialTheme.typography.labelLarge)
              }
              OutlinedButton(
                onClick = { onAdminExtendDays(30) },
                enabled = !isBusy && summary.planId != SubscriptionPlanId.FREE,
                modifier = Modifier.weight(1f).testTag("demo_admin_extend_30d"),
              ) {
                Text("+30 Days", style = MaterialTheme.typography.labelLarge)
              }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              OutlinedButton(
                onClick = onSimulateExpiringSoon,
                enabled = !isBusy && summary.planId != SubscriptionPlanId.FREE,
                modifier = Modifier.weight(1f).testTag("demo_sim_expiring_soon"),
              ) {
                Text("Preview 4d Left", style = MaterialTheme.typography.labelLarge)
              }
              OutlinedButton(
                onClick = onSimulateExpiryDowngrade,
                enabled = !isBusy && summary.planId != SubscriptionPlanId.FREE,
                modifier = Modifier.weight(1f).testTag("demo_sim_expire"),
              ) {
                Text("Expire -> Free", style = MaterialTheme.typography.labelLarge)
              }
            }
            if (summary.planId != SubscriptionPlanId.FREE) {
              TextButton(onClick = onAdminRevokeFree, enabled = !isBusy) {
                Text("Demo Admin: Revoke to Free Plan", color = colors.liveDot)
              }
            }
          }
        }
      }

      // Demo Invoices & History
      if (dashboard.transactions.isNotEmpty()) {
        item {
          Text(
            text = "Demo Invoices (${dashboard.transactions.size})",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        items(dashboard.transactions.take(5), key = { it.id }) { tx ->
          Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
            border = BorderStroke(1.dp, colors.outlineVariant),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, tint = colors.neonGreen)
                Column {
                  Text(tx.invoiceNumber, style = WicketXScoreTypography.ScoreSm, color = MaterialTheme.colorScheme.onSurface)
                  Text(
                    text = "${SubscriptionCatalog.findPlan(SubscriptionPlanId.fromWireId(tx.planId)).name} · ${tx.provider}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                  )
                }
              }
              Text(
                text = "₹${tx.amountInr}",
                style = WicketXScoreTypography.ScoreMd,
                color = colors.neonGreen,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AlertSwitchRow(
  label: String,
  checked: Boolean,
  enabled: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = if (enabled) MaterialTheme.colorScheme.onSurface else WicketXThemeTokens.colors.onSurfaceVariant,
    )
    Switch(
      checked = checked && enabled,
      onCheckedChange = onCheckedChange,
      enabled = enabled,
    )
  }
}

@Composable
fun SubscriptionPlansScreen(
  currentPlanId: SubscriptionPlanId,
  isBusy: Boolean,
  lastReceipt: PaymentTransaction?,
  onDismissReceipt: () -> Unit,
  onActivateDemoPlan: (SubscriptionPlanId, String?) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val colors = WicketXThemeTokens.colors
  var selectedPlan by remember(currentPlanId) {
    mutableStateOf(
      if (currentPlanId == SubscriptionPlanId.FREE) SubscriptionPlanId.PRO_YEARLY else currentPlanId
    )
  }
  var couponInput by remember { mutableStateOf("") }
  val selectedSpec: SubscriptionPlanSpec = SubscriptionCatalog.findPlan(selectedPlan)
  val (validCoupon, discount) = SubscriptionCatalog.evaluateCoupon(couponInput, selectedSpec)
  val payableAmount = (selectedSpec.priceInr - discount).coerceAtLeast(0)

  if (lastReceipt != null) {
    AlertDialog(
      onDismissRequest = onDismissReceipt,
      containerColor = colors.surfaceContainer,
      title = {
        Text("Demo Activation Confirmed", color = colors.neonGreen)
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text("Invoice: ${lastReceipt.invoiceNumber}", style = WicketXScoreTypography.ScoreSm)
          Text("Plan: ${SubscriptionCatalog.findPlan(SubscriptionPlanId.fromWireId(lastReceipt.planId)).name}")
          Text("Amount Charged: ₹${lastReceipt.amountInr} (Demo Mode — ₹0 real charge)")
          if (lastReceipt.discountInr > 0) {
            Text("Coupon Discount: -₹${lastReceipt.discountInr}", color = colors.neonGreen)
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onDismissReceipt()
            onBack()
          },
          colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
        ) {
          Text("Done")
        }
      },
    )
  }

  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 760.dp)
          .fillMaxSize(),
    ) {
      Surface(color = colors.pitchBlack) {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.size(44.dp).testTag("plans_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = stringResource(id = R.string.cd_back),
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
          Column {
            Text(
              text = "WicketX Membership Plans",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = stringResource(id = R.string.demo_subscription_banner),
              style = MaterialTheme.typography.bodySmall,
              color = colors.neonGreen,
            )
          }
        }
      }

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        items(SubscriptionCatalog.plans) { plan ->
          val isSelected = selectedPlan == plan.id
          val isCurrent = currentPlanId == plan.id
          Card(
            onClick = { if (plan.id != SubscriptionPlanId.FREE) selectedPlan = plan.id },
            modifier =
              Modifier
                .fillMaxWidth()
                .testTag("plan_card_${plan.id.wireId}"),
            colors =
              CardDefaults.cardColors(
                containerColor = if (isSelected) colors.surfaceContainer else colors.pitchBlack
              ),
            border =
              BorderStroke(
                width = if (isSelected) 2.dp else 1.dp,
                color =
                  when {
                    isSelected && plan.id == SubscriptionPlanId.PREMIUM_YEARLY -> colors.premiumGold
                    isSelected -> colors.neonGreen
                    else -> colors.outlineVariant
                  },
              ),
            shape = MaterialTheme.shapes.large,
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column {
                  Text(
                    text = plan.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = plan.billingCycleLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                  )
                }
                Column(horizontalAlignment = Alignment.End) {
                  Text(
                    text = plan.priceDisplay,
                    style = WicketXScoreTypography.ScoreMd,
                    color = if (plan.id == SubscriptionPlanId.PREMIUM_YEARLY) colors.premiumGold else colors.neonGreen,
                  )
                  if (isCurrent) {
                    Surface(color = colors.primaryContainer, shape = RoundedCornerShape(6.dp)) {
                      Text(
                        text = "CURRENT",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                      )
                    }
                  }
                }
              }
              plan.highlights.forEach { item ->
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(Icons.Filled.Check, contentDescription = null, tint = colors.neonGreen, modifier = Modifier.size(16.dp))
                  Text(item, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
              }
            }
          }
        }

        // Demo Checkout Box
        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
            border = BorderStroke(1.dp, colors.outlineVariant),
            shape = MaterialTheme.shapes.large,
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text(
                text = "Demo Checkout Summary",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              OutlinedTextField(
                value = couponInput,
                onValueChange = { couponInput = it },
                label = { Text("Demo Coupon (try WICKET20, PRO50, FIRST5)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("coupon_code_input"),
              )
              if (couponInput.isNotBlank()) {
                Text(
                  text =
                    if (validCoupon != null) "Applied ${validCoupon.code}: ${validCoupon.description}"
                    else "Coupon not valid for ${selectedSpec.name}",
                  style = MaterialTheme.typography.bodySmall,
                  color = if (validCoupon != null) colors.neonGreen else colors.warning,
                )
              }
              HorizontalDivider(color = colors.outlineVariant)
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Plan Subtotal", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                Text("₹${selectedSpec.priceInr}", style = WicketXScoreTypography.ScoreSm, color = MaterialTheme.colorScheme.onSurface)
              }
              if (discount > 0) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                  Text("Coupon Discount", style = MaterialTheme.typography.bodyMedium, color = colors.neonGreen)
                  Text("-₹$discount", style = WicketXScoreTypography.ScoreSm, color = colors.neonGreen)
                }
              }
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total (Demo Mode)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text("₹$payableAmount", style = WicketXScoreTypography.ScoreLg, color = colors.neonGreen)
              }

              Button(
                onClick = { onActivateDemoPlan(selectedPlan, validCoupon?.code) },
                enabled = !isBusy && selectedPlan != SubscriptionPlanId.FREE,
                colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("confirm_demo_checkout_button"),
              ) {
                Text(
                  text = "Activate ${selectedSpec.name} (Demo ₹$payableAmount)",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }
      }
    }
  }
}
