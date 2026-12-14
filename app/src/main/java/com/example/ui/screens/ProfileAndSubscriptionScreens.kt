package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.EntitlementFeature
import com.example.data.model.PaymentTransaction
import com.example.data.model.PlayerIdCodec
import com.example.data.model.PlayerProfileRecord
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileTabScreen(
  dashboard: WicketXUserDashboard,
  isBusy: Boolean,
  openClaimPlayerIdRequest: Boolean = false,
  onConsumeClaimPlayerIdRequest: () -> Unit = {},
  openCreateTeammateRequest: Boolean = false,
  onConsumeCreateTeammateRequest: () -> Unit = {},
  openEditNameRequest: Boolean = false,
  onConsumeEditNameRequest: () -> Unit = {},
  onRequestSignIn: () -> Unit = {},
  onRequestCreateAccount: () -> Unit = {},
  onAttemptClaimPlayerId: () -> Unit = {},
  onAttemptCreateTeammateId: () -> Unit = {},
  onAttemptEditAccountName: () -> Unit = {},
  onClaimPlayerUniqueId: (String) -> Unit = {},
  onUpdateAccountName: (String) -> Unit = {},
  onAdminModerateTournament: (String, Boolean, String) -> Unit = { _, _, _ -> },
  onAdminDeleteTeam: (String) -> Unit = {},
  onAdminResolveReport: (String, String, String) -> Unit = { _, _, _ -> },
  onReplayOnboarding: () -> Unit = {},
  onOpenUpgradePlans: () -> Unit,
  onCancelSubscription: () -> Unit,
  onUpdateCustomAlerts: (Boolean, Boolean, Boolean) -> Unit,
  onEditFavoriteTeams: () -> Unit,
  onAdminGrantPremium: () -> Unit,
  onAdminRevokeFree: () -> Unit,
  onLookupPlayerById: (String, (Result<PlayerProfileRecord?>) -> Unit) -> Unit = { _, cb -> cb(Result.success(null)) },
  onCreateTeammatePlayerId: (String, String) -> Unit = { _, _ -> },
  onUpdatePlayerRole: (String, String) -> Unit = { _, _ -> },
  onSignOut: () -> Unit,
) {
  val colors = WicketXThemeTokens.colors
  val clipboardManager = LocalClipboardManager.current
  val summary = dashboard.statusSummary
  val hasPro = dashboard.hasFeature(EntitlementFeature.CUSTOM_ALERTS)
  val hasPrioritySupport = dashboard.hasFeature(EntitlementFeature.PRIORITY_SUPPORT)

  var copiedId by remember { mutableStateOf<String?>(null) }
  var lookupQuery by remember { mutableStateOf("") }
  var lookupResult by remember { mutableStateOf<PlayerProfileRecord?>(null) }
  var lookupMessage by remember { mutableStateOf<String?>(null) }
  var showCreateTeammateDialog by remember { mutableStateOf(false) }
  var showClaimIdDialog by remember { mutableStateOf(false) }
  var showEditNameDialog by remember { mutableStateOf(false) }

  LaunchedEffect(openClaimPlayerIdRequest) {
    if (openClaimPlayerIdRequest && !dashboard.isGuest) {
      showClaimIdDialog = true
      onConsumeClaimPlayerIdRequest()
    }
  }

  LaunchedEffect(openCreateTeammateRequest) {
    if (openCreateTeammateRequest && !dashboard.isGuest) {
      showCreateTeammateDialog = true
      onConsumeCreateTeammateRequest()
    }
  }

  LaunchedEffect(openEditNameRequest) {
    if (openEditNameRequest && !dashboard.isGuest) {
      showEditNameDialog = true
      onConsumeEditNameRequest()
    }
  }

  if (showEditNameDialog) {
    var editedName by remember(dashboard.account.fullName) { mutableStateOf(dashboard.account.fullName) }
    AlertDialog(
      onDismissRequest = { showEditNameDialog = false },
      containerColor = colors.surfaceContainer,
      title = { Text("Update Account Name", color = MaterialTheme.colorScheme.onSurface) },
      text = {
        OutlinedTextField(
          value = editedName,
          onValueChange = { editedName = it },
          label = { Text("Full Name") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("edit_account_name_input"),
        )
      },
      confirmButton = {
        Button(
          onClick = {
            if (editedName.trim().length >= 2) {
              onUpdateAccountName(editedName.trim())
              showEditNameDialog = false
            }
          },
          enabled = !isBusy && editedName.trim().length >= 2,
          colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
          modifier = Modifier.testTag("confirm_edit_account_name_button"),
        ) {
          Text("Save")
        }
      },
      dismissButton = {
        TextButton(onClick = { showEditNameDialog = false }) { Text("Cancel") }
      },
    )
  }

  if (showClaimIdDialog) {
    var claimInput by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { showClaimIdDialog = false },
      containerColor = colors.surfaceContainer,
      title = { Text("Claim Player Unique ID", color = MaterialTheme.colorScheme.onSurface) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "Enter an unclaimed squad Player Unique ID (e.g. WX-XXXX) created during a tournament to link its career runs, wickets, and history to your account.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
          )
          OutlinedTextField(
            value = claimInput,
            onValueChange = { claimInput = it.uppercase() },
            label = { Text("Player Unique ID") },
            placeholder = { Text("WX-XXXXXXXX") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("claim_player_id_input"),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            val normalized = PlayerIdCodec.normalize(claimInput)
            if (PlayerIdCodec.isValid(normalized)) {
              onClaimPlayerUniqueId(normalized)
              showClaimIdDialog = false
            }
          },
          enabled = !isBusy && PlayerIdCodec.isValid(claimInput),
          colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
          modifier = Modifier.testTag("confirm_claim_player_id_button"),
        ) {
          Text("Claim & Link")
        }
      },
      dismissButton = {
        TextButton(onClick = { showClaimIdDialog = false }) { Text("Cancel") }
      },
    )
  }

  if (showCreateTeammateDialog) {
    var teammateName by remember { mutableStateOf("") }
    var teammateRole by remember { mutableStateOf("All-Rounder") }
    AlertDialog(
      onDismissRequest = { showCreateTeammateDialog = false },
      containerColor = colors.surfaceContainer,
      title = { Text("Create Teammate Player ID", color = MaterialTheme.colorScheme.onSurface) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "Generate a cloud-synced claimable Player Unique ID so your teammate's tournament stats save automatically.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
          )
          OutlinedTextField(
            value = teammateName,
            onValueChange = { teammateName = it },
            label = { Text("Player Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("teammate_name_input"),
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            listOf("Batter", "Bowler", "All-Rounder", "Wicketkeeper").forEach { roleOption ->
              val selected = teammateRole == roleOption
              FilterChip(
                selected = selected,
                onClick = { teammateRole = roleOption },
                label = { Text(roleOption) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = colors.neonGreen,
                    selectedLabelColor = colors.onNeonGreen,
                    containerColor = colors.pitchBlack,
                    labelColor = colors.onSurfaceVariant,
                  ),
              )
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (teammateName.isNotBlank()) {
              onCreateTeammatePlayerId(teammateName.trim(), teammateRole)
              showCreateTeammateDialog = false
            }
          },
          enabled = teammateName.isNotBlank() && !isBusy,
          colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
          modifier = Modifier.testTag("confirm_create_teammate_id_button"),
        ) {
          Text("Create ID")
        }
      },
      dismissButton = {
        TextButton(onClick = { showCreateTeammateDialog = false }) { Text("Cancel") }
      },
    )
  }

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
      // User Account Card (Guest vs Authenticated)
      item {
        if (dashboard.isGuest) {
          Card(
            modifier = Modifier.fillMaxWidth().testTag("guest_account_card"),
            colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
            border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.6f)),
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
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Icon(Icons.Filled.Person, contentDescription = null, tint = colors.neonGreen)
                  Text(
                    text = stringResource(id = R.string.guest_mode_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
                SubscriptionBadgePill(badge = summary.badge)
              }
              Text(
                text = stringResource(id = R.string.guest_mode_desc),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Button(
                  onClick = onRequestSignIn,
                  colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
                  modifier = Modifier.weight(1f).height(48.dp).testTag("profile_guest_sign_in_button"),
                ) {
                  Text(stringResource(id = R.string.auth_prompt_sign_in), fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                  onClick = onRequestCreateAccount,
                  border = BorderStroke(1.dp, colors.neonGreen),
                  modifier = Modifier.weight(1f).height(48.dp).testTag("profile_guest_create_account_button"),
                ) {
                  Text(stringResource(id = R.string.auth_prompt_create_account), color = colors.neonGreen)
                }
              }
            }
          }
        } else {
          Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
            border = BorderStroke(1.dp, colors.outlineVariant),
            shape = MaterialTheme.shapes.large,
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                      text = dashboard.account.fullName.ifBlank { "Cricket Fan" },
                      style = MaterialTheme.typography.headlineMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    IconButton(
                      onClick = onAttemptEditAccountName,
                      modifier = Modifier.size(36.dp).testTag("edit_account_name_button"),
                    ) {
                      Icon(Icons.Filled.Edit, contentDescription = "Edit account name", tint = colors.neonGreen, modifier = Modifier.size(18.dp))
                    }
                  }
                  if (dashboard.account.phoneNumber.isNotBlank()) {
                    Text(
                      text = dashboard.account.phoneNumber,
                      style = MaterialTheme.typography.bodySmall,
                      color = colors.neonGreen,
                    )
                  }
                  if (dashboard.account.email.isNotBlank()) {
                    Text(
                      text = dashboard.account.email,
                      style = MaterialTheme.typography.bodySmall,
                      color = colors.onSurfaceVariant,
                    )
                  }
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    SubscriptionBadgePill(badge = summary.badge)
                    Surface(
                      color = if (dashboard.isAdmin) colors.premiumGold.copy(alpha = 0.2f) else colors.primaryContainer,
                      shape = RoundedCornerShape(999.dp),
                    ) {
                      Text(
                        text = dashboard.accessRole.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (dashboard.isAdmin) colors.premiumGold else colors.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                      )
                    }
                  }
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
        }
      }

      // Quick Replay Entry for Welcome & Onboarding
      item {
        OutlinedButton(
          onClick = onReplayOnboarding,
          border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.55f)),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("replay_onboarding_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.SportsCricket,
            contentDescription = null,
            tint = colors.neonGreen,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text = stringResource(id = R.string.replay_onboarding_cta),
            style = MaterialTheme.typography.labelLarge,
            color = colors.neonGreen,
          )
        }
      }

      // Player Unique ID & Career Tournament Stats Card
      item {
        if (dashboard.isGuest) {
          Card(
            modifier = Modifier.fillMaxWidth().testTag("guest_player_identity_card"),
            colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
            border = BorderStroke(1.dp, colors.outlineVariant),
            shape = MaterialTheme.shapes.large,
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Badge, contentDescription = null, tint = colors.neonGreen)
                Text(
                  text = stringResource(id = R.string.player_unique_id_title),
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              Text(
                text = "Sign in or create an account to generate your personal Player Unique ID (WX-...) or claim an existing tournament profile so your runs, wickets, and averages stay synced.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
              )
              Button(
                onClick = onAttemptClaimPlayerId,
                colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("guest_claim_player_id_button"),
              ) {
                Icon(Icons.Filled.Link, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Create or Claim Player ID", fontWeight = FontWeight.Bold)
              }
            }
          }
        } else {
          val ownProfile = dashboard.playerProfile
          val ownUniqueId =
            ownProfile?.playerUniqueId?.takeIf { it.isNotBlank() }
              ?: dashboard.account.playerUniqueId
          val activeRole = ownProfile?.roleLabel ?: "All-Rounder"

          Card(
            modifier = Modifier.fillMaxWidth().testTag("profile_player_unique_id_card"),
            colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
            border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.65f)),
            shape = MaterialTheme.shapes.large,
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(Icons.Filled.Badge, contentDescription = null, tint = colors.neonGreen)
                  Text(
                    text = stringResource(id = R.string.player_unique_id_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
                if (ownUniqueId.isNotBlank()) {
                  OutlinedButton(
                    onClick = {
                      clipboardManager.setText(AnnotatedString(ownUniqueId))
                      copiedId = ownUniqueId
                    },
                    border = BorderStroke(1.dp, colors.neonGreen),
                    modifier = Modifier.testTag("copy_player_id_button"),
                  ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = colors.neonGreen, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                      text = if (copiedId == ownUniqueId) "Copied" else stringResource(id = R.string.copy_player_id),
                      color = colors.neonGreen,
                      style = MaterialTheme.typography.labelLarge,
                    )
                  }
                }
              }

              Surface(
                color = colors.pitchBlack,
                border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.5f)),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = ownUniqueId.ifBlank { "Generating ID..." },
                    style = WicketXScoreTypography.ScoreLg.copy(fontFamily = FontFamily.Monospace),
                    color = colors.neonGreen,
                  )
                  Surface(color = colors.primaryContainer, shape = RoundedCornerShape(6.dp)) {
                    Text(
                      text = activeRole.uppercase(),
                      style = MaterialTheme.typography.labelSmall,
                      color = colors.onPrimaryContainer,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                  }
                }
              }

              Text(
                text = stringResource(id = R.string.player_id_sync_hint),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
              )

              if (ownUniqueId.isNotBlank()) {
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  listOf("Batter", "Bowler", "All-Rounder", "Wicketkeeper").forEach { roleOption ->
                    val selected = activeRole == roleOption
                    FilterChip(
                      selected = selected,
                      onClick = { onUpdatePlayerRole(ownUniqueId, roleOption) },
                      label = { Text(roleOption, style = MaterialTheme.typography.labelMedium) },
                      colors =
                        FilterChipDefaults.filterChipColors(
                          selectedContainerColor = colors.neonGreen,
                          selectedLabelColor = colors.onNeonGreen,
                          containerColor = colors.pitchBlack,
                          labelColor = colors.onSurfaceVariant,
                        ),
                    )
                  }
                }
              }

              OutlinedButton(
                onClick = onAttemptClaimPlayerId,
                border = BorderStroke(1.dp, colors.outline),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("claim_player_id_button"),
              ) {
                Icon(Icons.Filled.Link, contentDescription = null, tint = colors.neonGreen, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("Claim / Link Another Player ID", color = MaterialTheme.colorScheme.onSurface)
              }

              HorizontalDivider(color = colors.outlineVariant)

              PlayerStatsSummaryGrid(profile = ownProfile)
            }
          }
        }
      }

      // Lookup Player by Unique ID Card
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
            Text(
              text = stringResource(id = R.string.lookup_player_id_title),
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              OutlinedTextField(
                value = lookupQuery,
                onValueChange = { lookupQuery = it.uppercase() },
                label = { Text("Enter ID (e.g. WX-XXXXXX)") },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("profile_lookup_player_input"),
              )
              Button(
                onClick = {
                  val normalized = PlayerIdCodec.normalize(lookupQuery)
                  lookupMessage = null
                  onLookupPlayerById(normalized) { res ->
                    res.fold(
                      onSuccess = { found ->
                        lookupResult = found
                        if (found == null) {
                          lookupMessage = "No player profile found for ID $normalized"
                        }
                      },
                      onFailure = { err ->
                        lookupResult = null
                        lookupMessage = err.localizedMessage ?: "Lookup failed"
                      },
                    )
                  }
                },
                enabled = !isBusy && lookupQuery.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
                modifier = Modifier.height(52.dp).testTag("profile_lookup_player_button"),
              ) {
                Icon(Icons.Filled.Search, contentDescription = "Lookup player")
              }
            }

            if (lookupMessage != null) {
              Text(
                text = lookupMessage ?: "",
                style = MaterialTheme.typography.bodySmall,
                color = colors.warning,
              )
            }

            val found = lookupResult
            if (found != null) {
              Surface(
                color = colors.surfaceContainer,
                border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.4f)),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(
                  modifier = Modifier.padding(12.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Column {
                      Text(found.displayName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                      Text("${found.playerUniqueId} · ${found.roleLabel}", style = MaterialTheme.typography.labelLarge, color = colors.neonGreen)
                    }
                  }
                  PlayerStatsSummaryGrid(profile = found)
                }
              }
            }
          }
        }
      }

      // Managed / Teammate Player Unique IDs Card (Auth-Gated Creation)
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
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Squad Player IDs (${dashboard.managedPlayerProfiles.size})",
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "Create claimable Unique IDs for teammates so their tournament stats stay saved.",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.onSurfaceVariant,
                )
              }
              OutlinedButton(
                onClick = onAttemptCreateTeammateId,
                border = BorderStroke(1.dp, colors.neonGreen),
                modifier = Modifier.testTag("create_teammate_id_button"),
              ) {
                Icon(Icons.Filled.PersonAdd, contentDescription = null, tint = colors.neonGreen, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("New ID", color = colors.neonGreen)
              }
            }

            dashboard.managedPlayerProfiles.forEach { teammate ->
              Surface(
                color = colors.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, colors.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(10.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(teammate.displayName, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                      text = "${teammate.playerUniqueId} · ${teammate.roleLabel} · " +
                        if (teammate.claimed) "Claimed" else "Claimable",
                      style = MaterialTheme.typography.labelMedium,
                      color = colors.neonGreen,
                    )
                    Text(
                      text = "${teammate.matchesPlayed}M · ${teammate.totalRuns}R · ${teammate.wickets}W",
                      style = MaterialTheme.typography.bodySmall,
                      color = colors.onSurfaceVariant,
                    )
                  }
                  IconButton(
                    onClick = {
                      clipboardManager.setText(AnnotatedString(teammate.playerUniqueId))
                      copiedId = teammate.playerUniqueId
                    },
                  ) {
                    Icon(
                      imageVector = if (copiedId == teammate.playerUniqueId) Icons.Filled.Check else Icons.Filled.ContentCopy,
                      contentDescription = "Copy teammate Player ID",
                      tint = colors.neonGreen,
                    )
                  }
                }
              }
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

      // Match Notifications (Free for All)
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
                  imageVector = Icons.Filled.NotificationsActive,
                  contentDescription = null,
                  tint = colors.neonGreen,
                  modifier = Modifier.size(20.dp),
                )
                Text(
                  text = "Match Alerts (Free)",
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              TextButton(onClick = onEditFavoriteTeams) {
                Text("Teams (${dashboard.account.favoriteTeams.size})", color = colors.neonGreen)
              }
            }

            Text(
              text = "Live score pinning, team/tournament auto-follow, and match alerts are free for all WicketX users.",
              style = MaterialTheme.typography.bodySmall,
              color = colors.onSurfaceVariant,
            )

            AlertSwitchRow(
              label = "Every Wicket Alert",
              checked = dashboard.account.customAlertWickets,
              enabled = !dashboard.isGuest,
              onCheckedChange = {
                onUpdateCustomAlerts(it, dashboard.account.customAlertMilestones, dashboard.account.customAlertPowerplay)
              },
            )
            AlertSwitchRow(
              label = "50 / 100 Batter Milestones",
              checked = dashboard.account.customAlertMilestones,
              enabled = !dashboard.isGuest,
              onCheckedChange = {
                onUpdateCustomAlerts(dashboard.account.customAlertWickets, it, dashboard.account.customAlertPowerplay)
              },
            )
            AlertSwitchRow(
              label = "Powerplay & Death Over Momentum",
              checked = dashboard.account.customAlertPowerplay,
              enabled = !dashboard.isGuest,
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
                text = "Direct priority email SLA support is active on your WicketX Premium plan.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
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

      // Administrator Moderation Console (Strictly Server-Authorized Admins Only)
      if (dashboard.isAdmin) {
        item {
          Card(
            modifier = Modifier.fillMaxWidth().testTag("admin_moderation_panel"),
            colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
            border = BorderStroke(1.dp, colors.premiumGold.copy(alpha = 0.7f)),
            shape = MaterialTheme.shapes.large,
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.GppGood, contentDescription = null, tint = colors.premiumGold)
                Text(
                  text = "Administrator Moderation",
                  style = MaterialTheme.typography.titleLarge,
                  color = colors.premiumGold,
                )
              }
              Text(
                text = "Open Reports: ${dashboard.moderationReports.count { it.status == "open" }} · Public Tournaments: ${dashboard.publicTournaments.size} · Teams: ${dashboard.publicTeams.size}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
              )

              dashboard.moderationReports.take(5).forEach { report ->
                Surface(
                  color = colors.pitchBlack,
                  shape = MaterialTheme.shapes.medium,
                  border = BorderStroke(1.dp, colors.outlineVariant),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      Icon(Icons.Filled.Report, contentDescription = null, tint = colors.warning, modifier = Modifier.size(16.dp))
                      Text("${report.targetName} (${report.targetType})", style = MaterialTheme.typography.titleSmall)
                      Spacer(Modifier.weight(1f))
                      Text(report.status.uppercase(), style = MaterialTheme.typography.labelSmall, color = colors.neonGreen)
                    }
                    Text(report.reason, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    if (report.status == "open") {
                      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                          onClick = { onAdminResolveReport(report.id, "resolved", "Reviewed by WicketX Admin") },
                          enabled = !isBusy,
                        ) {
                          Text("Resolve", color = colors.neonGreen)
                        }
                        OutlinedButton(
                          onClick = { onAdminResolveReport(report.id, "dismissed", "No policy violation") },
                          enabled = !isBusy,
                        ) {
                          Text("Dismiss")
                        }
                      }
                    }
                  }
                }
              }

              dashboard.publicTournaments.take(5).forEach { tournament ->
                val isSuspended = tournament.moderated || tournament.status == "suspended"
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(tournament.name, style = MaterialTheme.typography.titleSmall)
                    Text("${tournament.status.uppercase()} · ${tournament.organizerName}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                  }
                  OutlinedButton(
                    onClick = {
                      onAdminModerateTournament(
                        tournament.id,
                        !isSuspended,
                        if (!isSuspended) "Suspended by WicketX Administrator" else "Restored by Administrator",
                      )
                    },
                    enabled = !isBusy,
                  ) {
                    Text(if (isSuspended) "Restore" else "Suspend", color = if (isSuspended) colors.neonGreen else colors.warning)
                  }
                }
              }

              dashboard.publicTeams.take(4).forEach { team ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text("${team.name} (${team.shortCode})", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                  TextButton(
                    onClick = { onAdminDeleteTeam(team.id) },
                    enabled = !isBusy,
                  ) {
                    Text("Remove Team", color = colors.liveDot)
                  }
                }
              }
            }
          }
        }
      }

      // Verified Admin Subscription Controls (Admins Only)
      if (dashboard.isAdmin) {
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
                  text = "Admin Subscription Controls",
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              Text(
                text = "Manage server-verified administrative membership grants and revocations.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
              )

              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                  onClick = onAdminGrantPremium,
                  enabled = !isBusy,
                  modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("admin_grant_premium_button"),
                ) {
                  Text("Grant Premium", style = MaterialTheme.typography.labelLarge)
                }
                if (summary.planId != SubscriptionPlanId.FREE) {
                  OutlinedButton(
                    onClick = onAdminRevokeFree,
                    enabled = !isBusy,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("admin_revoke_free_button"),
                  ) {
                    Text("Revoke to Free", color = colors.liveDot, style = MaterialTheme.typography.labelLarge)
                  }
                }
              }
            }
          }
        }
      }

      // Payment History
      if (dashboard.transactions.isNotEmpty()) {
        item {
          Text(
            text = "Payment History (${dashboard.transactions.size})",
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
                    text = "${SubscriptionCatalog.findPlan(SubscriptionPlanId.fromWireId(tx.planId)).name} · ${tx.provider} · ${tx.status}",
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
private fun PlayerStatsSummaryGrid(profile: PlayerProfileRecord?) {
  val colors = WicketXThemeTokens.colors
  val matches = profile?.matchesPlayed ?: 0L
  val runs = profile?.totalRuns ?: 0L
  val highScore = profile?.highScore ?: 0L
  val fours = profile?.fours ?: 0L
  val sixes = profile?.sixes ?: 0L
  val wickets = profile?.wickets ?: 0L
  val avg = profile?.averageDisplay() ?: "0.0"
  val sr = profile?.strikeRateDisplay() ?: "0.0"
  val economy = profile?.bowlingEconomyDisplay() ?: "0.00"

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      ProfileStatMetric(label = "Matches", value = "$matches", modifier = Modifier.weight(1f))
      ProfileStatMetric(label = "Runs", value = "$runs", highlight = true, modifier = Modifier.weight(1f))
      ProfileStatMetric(label = "High", value = "$highScore", modifier = Modifier.weight(1f))
      ProfileStatMetric(label = "Wickets", value = "$wickets", modifier = Modifier.weight(1f))
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      ProfileStatMetric(label = "Average", value = avg, modifier = Modifier.weight(1f))
      ProfileStatMetric(label = "Strike Rate", value = sr, modifier = Modifier.weight(1f))
      ProfileStatMetric(label = "Economy", value = economy, modifier = Modifier.weight(1f))
      ProfileStatMetric(label = "4s / 6s", value = "$fours / $sixes", modifier = Modifier.weight(1f))
    }
    if (!profile?.lastTournamentName.isNullOrBlank()) {
      Text(
        text = "Last Tournament: ${profile.lastTournamentName}",
        style = MaterialTheme.typography.labelMedium,
        color = colors.neonGreen,
      )
    }
  }
}

@Composable
private fun ProfileStatMetric(
  label: String,
  value: String,
  highlight: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val colors = WicketXThemeTokens.colors
  Column(modifier = modifier) {
    Text(text = label, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
    Text(
      text = value,
      style = WicketXScoreTypography.ScoreMd,
      color = if (highlight) colors.neonGreen else MaterialTheme.colorScheme.onSurface,
    )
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
  dashboard: WicketXUserDashboard,
  isBusy: Boolean,
  lastReceipt: PaymentTransaction?,
  onDismissReceipt: () -> Unit,
  onRefreshStatus: () -> Unit,
  onCancelSubscription: () -> Unit,
  onAdminGrantPlan: (SubscriptionPlanId) -> Unit,
  onOpenSupport: () -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val colors = WicketXThemeTokens.colors
  val summary = dashboard.statusSummary
  val currentPlanId = summary.planId
  var selectedPlan by remember(currentPlanId) {
    mutableStateOf(
      if (currentPlanId == SubscriptionPlanId.FREE) SubscriptionPlanId.PRO_YEARLY else currentPlanId
    )
  }
  var showCancelConfirmDialog by remember { mutableStateOf(false) }
  val selectedSpec: SubscriptionPlanSpec = SubscriptionCatalog.findPlan(selectedPlan)

  if (showCancelConfirmDialog) {
    AlertDialog(
      onDismissRequest = { showCancelConfirmDialog = false },
      containerColor = colors.surfaceContainer,
      title = {
        Text("Cancel Subscription?", color = MaterialTheme.colorScheme.onSurface)
      },
      text = {
        Text(
          text = "Your ${summary.planName} benefits will remain active until ${formatEpochDate(summary.expiresAtMs)}, after which your account will revert to the Free plan.",
          style = MaterialTheme.typography.bodyMedium,
          color = colors.onSurfaceVariant,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showCancelConfirmDialog = false
            onCancelSubscription()
          },
          colors = ButtonDefaults.buttonColors(containerColor = colors.warning, contentColor = colors.onNeonGreen),
          modifier = Modifier.testTag("confirm_cancel_subscription_button"),
        ) {
          Text("Cancel at Period End", fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showCancelConfirmDialog = false }) {
          Text("Keep Plan")
        }
      },
    )
  }

  if (lastReceipt != null) {
    AlertDialog(
      onDismissRequest = onDismissReceipt,
      containerColor = colors.surfaceContainer,
      title = {
        Text("Membership Activated", color = colors.neonGreen)
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text("Invoice: ${lastReceipt.invoiceNumber}", style = WicketXScoreTypography.ScoreSm)
          Text("Plan: ${SubscriptionCatalog.findPlan(SubscriptionPlanId.fromWireId(lastReceipt.planId)).name}")
          Text("Provider: ${lastReceipt.provider}")
          Text("Status: ${lastReceipt.status}")
          Text("Amount: ₹${lastReceipt.amountInr}")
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

  val statusColor =
    when (summary.statusKey) {
      SubscriptionStatusKey.ACTIVE -> colors.neonGreen
      SubscriptionStatusKey.EXPIRING_SOON, SubscriptionStatusKey.CANCELLED -> colors.warning
      SubscriptionStatusKey.EXPIRED -> colors.liveDot
      SubscriptionStatusKey.NONE -> colors.onSurfaceVariant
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
              .statusBarsPadding()
              .padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.size(48.dp).testTag("plans_back_button"),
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
              text = "Compare plans, benefits & server-verified billing",
              style = MaterialTheme.typography.bodySmall,
              color = colors.neonGreen,
            )
          }
        }
      }

      LazyColumn(
        modifier = Modifier.fillMaxSize().navigationBarsPadding().testTag("subscription_plans_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Current Membership Status Card
        item {
          Card(
            modifier = Modifier.fillMaxWidth().testTag("subscription_current_status_card"),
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
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = summary.planName,
                    style = MaterialTheme.typography.headlineSmall,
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
                style = MaterialTheme.typography.bodyMedium,
                color = statusColor,
                modifier = Modifier.testTag("subscription_status_message"),
              )

              if (summary.planId != SubscriptionPlanId.FREE) {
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
                      text = if (summary.cancelAtPeriodEnd) "Access Ends" else "Expires / Renews",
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
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                OutlinedButton(
                  onClick = onRefreshStatus,
                  enabled = !isBusy && !dashboard.isGuest,
                  border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.7f)),
                  modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("sync_subscription_status_button"),
                ) {
                  Icon(Icons.Filled.Refresh, contentDescription = null, tint = colors.neonGreen, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("Sync Status", color = colors.neonGreen)
                }
                if (summary.planId != SubscriptionPlanId.FREE && !summary.cancelAtPeriodEnd) {
                  OutlinedButton(
                    onClick = { showCancelConfirmDialog = true },
                    enabled = !isBusy,
                    border = BorderStroke(1.dp, colors.warning),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("cancel_subscription_button"),
                  ) {
                    Text("Cancel Plan", color = colors.warning)
                  }
                }
              }
            }
          }
        }

        // Four Subscription Plans
        items(SubscriptionCatalog.plans, key = { it.id.wireId }) { plan ->
          val isSelected = selectedPlan == plan.id
          val isCurrent = currentPlanId == plan.id
          Card(
            onClick = { selectedPlan = plan.id },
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
                Column(modifier = Modifier.weight(1f)) {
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

        // Plan Summary & Secure Backend Payment Verification
        item {
          Card(
            modifier = Modifier.fillMaxWidth().testTag("subscription_summary_card"),
            colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
            border = BorderStroke(1.dp, colors.outlineVariant),
            shape = MaterialTheme.shapes.large,
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = colors.neonGreen)
                Text(
                  text = "Plan Summary & Payment Verification",
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }

              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Selected Plan", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                Text(selectedSpec.name, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
              }
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Billing Cycle", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                Text(selectedSpec.billingCycleLabel, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
              }
              HorizontalDivider(color = colors.outlineVariant)
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Plan Price", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(
                  text = selectedSpec.priceDisplay,
                  style = WicketXScoreTypography.ScoreLg,
                  color = if (selectedSpec.id == SubscriptionPlanId.PREMIUM_YEARLY) colors.premiumGold else colors.neonGreen,
                )
              }

              Surface(
                color = colors.pitchBlack,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, colors.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = stringResource(id = R.string.subscription_security_note),
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.onSurfaceVariant,
                  modifier = Modifier.padding(12.dp),
                )
              }

              if (dashboard.isAdmin && selectedPlan != SubscriptionPlanId.FREE) {
                Button(
                  onClick = { onAdminGrantPlan(selectedPlan) },
                  enabled = !isBusy,
                  colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
                  modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("admin_grant_plan_button"),
                ) {
                  Text(
                    text = "Admin Verified Grant (${selectedSpec.name})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Button(
                  onClick = onRefreshStatus,
                  enabled = !isBusy && !dashboard.isGuest,
                  colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
                  modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("verify_membership_sync_button"),
                ) {
                  Text(
                    text = "Verify & Sync",
                    fontWeight = FontWeight.Bold,
                  )
                }
                OutlinedButton(
                  onClick = onOpenSupport,
                  border = BorderStroke(1.dp, colors.outline),
                  modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("subscription_contact_support_button"),
                ) {
                  Text("Billing Support", color = MaterialTheme.colorScheme.onSurface)
                }
              }
            }
          }
        }

        // Preserved Payment History
        item {
          Text(
            text = "Payment History (${dashboard.transactions.size})",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.testTag("payment_history_heading"),
          )
        }
        if (dashboard.transactions.isEmpty()) {
          item {
            Card(
              modifier = Modifier.fillMaxWidth().testTag("payment_history_empty_card"),
              colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
              border = BorderStroke(1.dp, colors.outlineVariant),
            ) {
              Text(
                text = "No payment transactions recorded yet.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(16.dp),
              )
            }
          }
        } else {
          items(dashboard.transactions.take(15), key = { it.id.ifBlank { it.invoiceNumber } }) { tx ->
            val txPlanName = SubscriptionCatalog.findPlan(SubscriptionPlanId.fromWireId(tx.planId)).name
            val createdMs = tx.createdAt?.toDate()?.time ?: 0L
            Card(
              modifier = Modifier.fillMaxWidth().testTag("payment_history_item_${tx.invoiceNumber}"),
              colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
              border = BorderStroke(1.dp, colors.outlineVariant),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, tint = colors.neonGreen)
                  Column {
                    Text(
                      text = tx.invoiceNumber.ifBlank { tx.id },
                      style = WicketXScoreTypography.ScoreSm,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = "$txPlanName · ${tx.provider} · ${tx.status}",
                      style = MaterialTheme.typography.bodySmall,
                      color = colors.onSurfaceVariant,
                    )
                    if (createdMs > 0L) {
                      Text(
                        text = formatEpochDate(createdMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                      )
                    }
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
}
