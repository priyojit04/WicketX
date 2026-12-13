package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.filled.SportsScore
import androidx.compose.material.icons.filled.Stadium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ClubRecord
import com.example.data.model.CricketMatch
import com.example.data.model.PlayerIdCodec
import com.example.data.model.PlayerProfileRecord
import com.example.data.model.SubscriptionPlanId
import com.example.data.model.TeamRecord
import com.example.data.model.TournamentRecord
import com.example.ui.components.MatchCard
import com.example.ui.components.SubscriptionBadgePill
import com.example.ui.theme.WicketXScoreTypography
import com.example.ui.theme.WicketXThemeTokens
import com.example.ui.viewmodel.WicketXUserDashboard

@Composable
fun ProfileOverlayScreen(
  dashboard: WicketXUserDashboard,
  isBusy: Boolean,
  openClaimPlayerIdRequest: Boolean,
  onConsumeClaimPlayerIdRequest: () -> Unit,
  openCreateTeammateRequest: Boolean,
  onConsumeCreateTeammateRequest: () -> Unit,
  openEditNameRequest: Boolean,
  onConsumeEditNameRequest: () -> Unit,
  onRequestSignIn: () -> Unit,
  onRequestCreateAccount: () -> Unit,
  onAttemptClaimPlayerId: () -> Unit,
  onAttemptCreateTeammateId: () -> Unit,
  onAttemptEditAccountName: () -> Unit,
  onClaimPlayerUniqueId: (String) -> Unit,
  onUpdateAccountName: (String) -> Unit,
  onAdminModerateTournament: (String, Boolean, String) -> Unit,
  onAdminDeleteTeam: (String) -> Unit,
  onAdminResolveReport: (String, String, String) -> Unit,
  onReplayOnboarding: () -> Unit,
  onOpenUpgradePlans: () -> Unit,
  onCancelSubscription: () -> Unit,
  onUpdateCustomAlerts: (Boolean, Boolean, Boolean) -> Unit,
  onEditFavoriteTeams: () -> Unit,
  onSimulateExpiringSoon: () -> Unit,
  onSimulateExpiryDowngrade: () -> Unit,
  onAdminExtendDays: (Int) -> Unit,
  onAdminGrantPremium: () -> Unit,
  onAdminRevokeFree: () -> Unit,
  onLookupPlayerById: (String, (Result<PlayerProfileRecord?>) -> Unit) -> Unit,
  onCreateTeammatePlayerId: (String, String) -> Unit,
  onUpdatePlayerRole: (String, String) -> Unit,
  onSignOut: () -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
      HubScreenTopBar(
        title = "Profile",
        subtitle = "Account, Player ID, Subscription & Controls",
        onBack = onBack,
        backTestTag = "profile_overlay_back_button",
      )
      Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
        ProfileTabScreen(
          dashboard = dashboard,
          isBusy = isBusy,
          openClaimPlayerIdRequest = openClaimPlayerIdRequest,
          onConsumeClaimPlayerIdRequest = onConsumeClaimPlayerIdRequest,
          openCreateTeammateRequest = openCreateTeammateRequest,
          onConsumeCreateTeammateRequest = onConsumeCreateTeammateRequest,
          openEditNameRequest = openEditNameRequest,
          onConsumeEditNameRequest = onConsumeEditNameRequest,
          onRequestSignIn = onRequestSignIn,
          onRequestCreateAccount = onRequestCreateAccount,
          onAttemptClaimPlayerId = onAttemptClaimPlayerId,
          onAttemptCreateTeammateId = onAttemptCreateTeammateId,
          onAttemptEditAccountName = onAttemptEditAccountName,
          onClaimPlayerUniqueId = onClaimPlayerUniqueId,
          onUpdateAccountName = onUpdateAccountName,
          onAdminModerateTournament = onAdminModerateTournament,
          onAdminDeleteTeam = onAdminDeleteTeam,
          onAdminResolveReport = onAdminResolveReport,
          onReplayOnboarding = onReplayOnboarding,
          onOpenUpgradePlans = onOpenUpgradePlans,
          onCancelSubscription = onCancelSubscription,
          onUpdateCustomAlerts = onUpdateCustomAlerts,
          onEditFavoriteTeams = onEditFavoriteTeams,
          onSimulateExpiringSoon = onSimulateExpiringSoon,
          onSimulateExpiryDowngrade = onSimulateExpiryDowngrade,
          onAdminExtendDays = onAdminExtendDays,
          onAdminGrantPremium = onAdminGrantPremium,
          onAdminRevokeFree = onAdminRevokeFree,
          onLookupPlayerById = onLookupPlayerById,
          onCreateTeammatePlayerId = onCreateTeammatePlayerId,
          onUpdatePlayerRole = onUpdatePlayerRole,
          onSignOut = onSignOut,
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MyProfileScreen(
  dashboard: WicketXUserDashboard,
  isBusy: Boolean,
  onUpdateAccountName: (String) -> Unit,
  onClaimPlayerUniqueId: (String) -> Unit,
  onUpdatePlayerRole: (String, String) -> Unit,
  onOpenFullProfile: () -> Unit,
  onOpenMyMatches: () -> Unit,
  onOpenMyTournaments: () -> Unit,
  onOpenMyTeams: () -> Unit,
  onOpenMyClubs: () -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val colors = WicketXThemeTokens.colors
  val clipboardManager = LocalClipboardManager.current
  val uid = dashboard.account.userId
  val ownProfile = dashboard.playerProfile
  val ownUniqueId =
    ownProfile?.playerUniqueId?.takeIf { it.isNotBlank() }
      ?: dashboard.account.playerUniqueId
  val activeRole = ownProfile?.roleLabel ?: "All-Rounder"

  val myMatchesCount = dashboard.publicMatches.count { it.userId == uid }
  val myTournamentsCount = dashboard.publicTournaments.count { it.organizerUid == uid }
  val myTeamsCount = dashboard.publicTeams.count { it.ownerUserId == uid }
  val myClubsCount = dashboard.publicClubs.count { it.ownerUserId == uid || it.memberUserIds.contains(uid) }

  var copiedId by remember { mutableStateOf(false) }
  var showEditNameDialog by remember { mutableStateOf(false) }
  var showClaimIdDialog by remember { mutableStateOf(false) }

  if (showEditNameDialog) {
    var editedName by remember(dashboard.account.fullName) { mutableStateOf(dashboard.account.fullName) }
    AlertDialog(
      onDismissRequest = { showEditNameDialog = false },
      containerColor = colors.surfaceContainer,
      title = { Text("Edit Full Name", color = MaterialTheme.colorScheme.onSurface) },
      text = {
        OutlinedTextField(
          value = editedName,
          onValueChange = { editedName = it },
          label = { Text("Full Name") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("my_profile_edit_name_input"),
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
        ) { Text("Save") }
      },
      dismissButton = { TextButton(onClick = { showEditNameDialog = false }) { Text("Cancel") } },
    )
  }

  if (showClaimIdDialog) {
    var claimInput by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { showClaimIdDialog = false },
      containerColor = colors.surfaceContainer,
      title = { Text("Claim Player Unique ID", color = MaterialTheme.colorScheme.onSurface) },
      text = {
        OutlinedTextField(
          value = claimInput,
          onValueChange = { claimInput = it.uppercase() },
          label = { Text("Player Unique ID") },
          placeholder = { Text("WX-XXXXXXXX") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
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
        ) { Text("Link ID") }
      },
      dismissButton = { TextButton(onClick = { showClaimIdDialog = false }) { Text("Cancel") } },
    )
  }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
      HubScreenTopBar(
        title = "My Profile",
        subtitle = "Personal cricketer identity & career record",
        onBack = onBack,
        backTestTag = "my_profile_back_button",
      )

      LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("my_profile_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        item {
          val initials =
            dashboard.account.fullName
              .trim()
              .split(Regex("\\s+"))
              .filter { it.isNotBlank() }
              .take(2)
              .joinToString("") { it.first().uppercaseChar().toString() }
              .ifBlank { "WX" }

          Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
            border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.55f)),
            shape = MaterialTheme.shapes.large,
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Box(
                  contentAlignment = Alignment.Center,
                  modifier =
                    Modifier
                      .size(56.dp)
                      .clip(CircleShape)
                      .background(colors.neonGreen.copy(alpha = 0.18f)),
                ) {
                  Text(
                    text = initials,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.neonGreen,
                    fontWeight = FontWeight.Bold,
                  )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                      text = dashboard.account.fullName.ifBlank { "Cricket Player" },
                      style = MaterialTheme.typography.headlineSmall,
                      color = MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.weight(1f, fill = false),
                    )
                    IconButton(
                      onClick = { showEditNameDialog = true },
                      modifier = Modifier.size(36.dp).testTag("my_profile_edit_name_button"),
                    ) {
                      Icon(Icons.Filled.Edit, contentDescription = "Edit name", tint = colors.neonGreen, modifier = Modifier.size(18.dp))
                    }
                  }
                  if (dashboard.account.phoneNumber.isNotBlank()) {
                    Text(dashboard.account.phoneNumber, style = MaterialTheme.typography.bodySmall, color = colors.neonGreen)
                  }
                  if (dashboard.account.email.isNotBlank()) {
                    Text(dashboard.account.email, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                  }
                }
                SubscriptionBadgePill(badge = dashboard.statusSummary.badge)
              }

              HorizontalDivider(color = colors.outlineVariant)

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Icon(Icons.Filled.Badge, contentDescription = null, tint = colors.neonGreen)
                  Column {
                    Text("Player Unique ID", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                    Text(
                      text = ownUniqueId.ifBlank { "Assigning ID..." },
                      style = WicketXScoreTypography.ScoreMd.copy(fontFamily = FontFamily.Monospace),
                      color = colors.neonGreen,
                    )
                  }
                }
                if (ownUniqueId.isNotBlank()) {
                  OutlinedButton(
                    onClick = {
                      clipboardManager.setText(AnnotatedString(ownUniqueId))
                      copiedId = true
                    },
                    border = BorderStroke(1.dp, colors.neonGreen),
                  ) {
                    Icon(
                      imageVector = if (copiedId) Icons.Filled.Check else Icons.Filled.ContentCopy,
                      contentDescription = null,
                      tint = colors.neonGreen,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (copiedId) "Copied" else "Copy ID", color = colors.neonGreen)
                  }
                }
              }

              if (ownUniqueId.isNotBlank()) {
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  listOf("Batter", "Bowler", "All-Rounder", "Wicketkeeper").forEach { roleOption ->
                    FilterChip(
                      selected = activeRole == roleOption,
                      onClick = { onUpdatePlayerRole(ownUniqueId, roleOption) },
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

              OutlinedButton(
                onClick = { showClaimIdDialog = true },
                border = BorderStroke(1.dp, colors.outline),
                modifier = Modifier.fillMaxWidth().height(48.dp),
              ) {
                Icon(Icons.Filled.Link, contentDescription = null, tint = colors.neonGreen, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Link Existing Player ID", color = MaterialTheme.colorScheme.onSurface)
              }
            }
          }
        }

        // Career Stats Card
        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
            border = BorderStroke(1.dp, colors.outlineVariant),
            shape = MaterialTheme.shapes.large,
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text("Career Statistics", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                HubMetricCell("Matches", "${ownProfile?.matchesPlayed ?: 0L}", modifier = Modifier.weight(1f))
                HubMetricCell("Runs", "${ownProfile?.totalRuns ?: 0L}", highlight = true, modifier = Modifier.weight(1f))
                HubMetricCell("High", "${ownProfile?.highScore ?: 0L}", modifier = Modifier.weight(1f))
                HubMetricCell("Wickets", "${ownProfile?.wickets ?: 0L}", modifier = Modifier.weight(1f))
              }
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                HubMetricCell("Average", ownProfile?.averageDisplay() ?: "0.0", modifier = Modifier.weight(1f))
                HubMetricCell("Strike Rate", ownProfile?.strikeRateDisplay() ?: "0.0", modifier = Modifier.weight(1f))
                HubMetricCell("Economy", ownProfile?.bowlingEconomyDisplay() ?: "0.00", modifier = Modifier.weight(1f))
                HubMetricCell("4s / 6s", "${ownProfile?.fours ?: 0L} / ${ownProfile?.sixes ?: 0L}", modifier = Modifier.weight(1f))
              }
            }
          }
        }

        // My Cricket Activity Shortcuts
        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
            border = BorderStroke(1.dp, colors.outlineVariant),
            shape = MaterialTheme.shapes.large,
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text("My Cricket Contributions", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HubCountActionTile("Matches", myMatchesCount, Icons.Filled.SportsCricket, onOpenMyMatches, Modifier.weight(1f))
                HubCountActionTile("Tournaments", myTournamentsCount, Icons.Filled.EmojiEvents, onOpenMyTournaments, Modifier.weight(1f))
              }
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HubCountActionTile("Teams", myTeamsCount, Icons.Filled.Groups, onOpenMyTeams, Modifier.weight(1f))
                HubCountActionTile("Clubs", myClubsCount, Icons.Filled.Shield, onOpenMyClubs, Modifier.weight(1f))
              }
              OutlinedButton(
                onClick = onOpenFullProfile,
                border = BorderStroke(1.dp, colors.neonGreen),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("my_profile_open_full_profile_button"),
              ) {
                Text("Open Full Profile & Account Controls", color = colors.neonGreen, fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun HubMetricCell(
  label: String,
  value: String,
  highlight: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val colors = WicketXThemeTokens.colors
  Column(modifier = modifier) {
    Text(label, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
    Text(
      value,
      style = WicketXScoreTypography.ScoreMd,
      color = if (highlight) colors.neonGreen else MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun HubCountActionTile(
  label: String,
  count: Int,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = WicketXThemeTokens.colors
  Surface(
    onClick = onClick,
    color = colors.surfaceContainer,
    border = BorderStroke(1.dp, colors.outlineVariant),
    shape = MaterialTheme.shapes.medium,
    modifier = modifier.height(74.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(icon, contentDescription = null, tint = colors.neonGreen, modifier = Modifier.size(22.dp))
      Column {
        Text("$count", style = WicketXScoreTypography.ScoreMd, color = MaterialTheme.colorScheme.onSurface)
        Text(label, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
      }
    }
  }
}

@Composable
fun MyMatchesScreen(
  dashboard: WicketXUserDashboard,
  onOpenMatchCentre: (CricketMatch) -> Unit,
  onOpenScorer: (String?) -> Unit,
  onTogglePin: (String) -> Unit,
  onToggleReminder: (String) -> Unit,
  onDeleteMatch: (String) -> Unit,
  onViewTournament: (TournamentRecord) -> Unit,
  onBack: () -> Unit,
  pinnedMatchIds: Set<String> = emptySet(),
) {
  BackHandler(onBack = onBack)
  val colors = WicketXThemeTokens.colors
  val uid = dashboard.account.userId
  val myMatches = remember(dashboard.publicMatches, uid) {
    dashboard.publicMatches.filter { it.userId == uid }
  }
  var confirmDeleteId by remember { mutableStateOf<String?>(null) }

  if (confirmDeleteId != null) {
    val targetId = confirmDeleteId!!
    AlertDialog(
      onDismissRequest = { confirmDeleteId = null },
      containerColor = colors.surfaceContainer,
      title = { Text("Delete Match?", color = MaterialTheme.colorScheme.onSurface) },
      text = { Text("This removes your match from the live and recent feeds.", color = colors.onSurfaceVariant) },
      confirmButton = {
        Button(
          onClick = {
            onDeleteMatch(targetId)
            confirmDeleteId = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = colors.error, contentColor = MaterialTheme.colorScheme.onError),
        ) { Text("Delete") }
      },
      dismissButton = { TextButton(onClick = { confirmDeleteId = null }) { Text("Cancel") } },
    )
  }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
      HubScreenTopBar(
        title = "My Matches",
        subtitle = "${myMatches.size} match(es) created by you",
        onBack = onBack,
        backTestTag = "my_matches_back_button",
        trailingContent = {
          Button(
            onClick = { onOpenScorer(null) },
            colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
            modifier = Modifier.height(40.dp).testTag("my_matches_start_match_button"),
          ) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Start Match", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
          }
        },
      )

      LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("my_matches_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        if (myMatches.isEmpty()) {
          item {
            HubEmptyStateCard(
              icon = Icons.Filled.SportsCricket,
              title = "No Matches Created Yet",
              description = "Start scoring a club or tournament match to publish live ball-by-ball updates here.",
              actionLabel = "Start Match",
              actionTestTag = "my_matches_empty_start_button",
              onAction = { onOpenScorer(null) },
              cardTestTag = "my_matches_empty_card",
            )
          }
        } else {
          items(myMatches, key = { it.id }) { record ->
            val cricketMatch = record.toCricketMatch()
            val linkedTournament = record.resolveAssociatedTournament(dashboard.publicTournaments)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              MatchCard(
                match = cricketMatch,
                isReminded = dashboard.account.reminderMatchIds.contains(cricketMatch.id),
                onOpenCentre = onOpenMatchCentre,
                onToggleReminder = onToggleReminder,
                onScoreClubMatch = { onOpenScorer(record.id) },
                isPinned =
                  pinnedMatchIds.contains(cricketMatch.id) ||
                    dashboard.account.pinnedMatchId == cricketMatch.id ||
                    dashboard.account.pinnedMatchId == "local:${cricketMatch.id}",
                onTogglePin = onTogglePin,
                associatedTournament = linkedTournament,
                onViewTournament = onViewTournament,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                if (record.status == "live" || record.status == "upcoming") {
                  Button(
                    onClick = { onOpenScorer(record.id) },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
                    modifier = Modifier.weight(1f).height(44.dp).testTag("my_match_score_${record.id}"),
                  ) {
                    Icon(Icons.Filled.SportsScore, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Score Match", fontWeight = FontWeight.Bold)
                  }
                }
                OutlinedButton(
                  onClick = { confirmDeleteId = record.id },
                  border = BorderStroke(1.dp, colors.error.copy(alpha = 0.7f)),
                  modifier = Modifier.height(44.dp).testTag("my_match_delete_${record.id}"),
                ) {
                  Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete match", tint = colors.error, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("Delete", color = colors.error)
                }
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MyTournamentsScreen(
  dashboard: WicketXUserDashboard,
  isBusy: Boolean,
  onCreateTournament: () -> Unit,
  onViewTournament: (TournamentRecord) -> Unit,
  onUpdateStatus: (String, String) -> Unit,
  onDeleteTournament: (String) -> Unit,
  onScoreTournamentMatch: (TournamentRecord) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val colors = WicketXThemeTokens.colors
  val uid = dashboard.account.userId
  val myTournaments = remember(dashboard.publicTournaments, uid) {
    dashboard.publicTournaments.filter { it.organizerUid == uid }
  }
  var deleteTarget by remember { mutableStateOf<TournamentRecord?>(null) }

  if (deleteTarget != null) {
    val target = deleteTarget!!
    AlertDialog(
      onDismissRequest = { deleteTarget = null },
      containerColor = colors.surfaceContainer,
      title = { Text("Delete ${target.name}?", color = MaterialTheme.colorScheme.onSurface) },
      text = { Text("This tournament will be removed from the public Series directory.", color = colors.onSurfaceVariant) },
      confirmButton = {
        Button(
          onClick = {
            onDeleteTournament(target.id)
            deleteTarget = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = colors.error, contentColor = MaterialTheme.colorScheme.onError),
        ) { Text("Delete") }
      },
      dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Cancel") } },
    )
  }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
      HubScreenTopBar(
        title = "My Tournaments",
        subtitle = "${myTournaments.size} tournament(s) organized by you",
        onBack = onBack,
        backTestTag = "my_tournaments_back_button",
        trailingContent = {
          Button(
            onClick = onCreateTournament,
            colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
            modifier = Modifier.height(40.dp).testTag("my_tournaments_create_button"),
          ) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Create", fontWeight = FontWeight.Bold)
          }
        },
      )

      LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("my_tournaments_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        if (myTournaments.isEmpty()) {
          item {
            HubEmptyStateCard(
              icon = Icons.Filled.EmojiEvents,
              title = "No Tournaments Created Yet",
              description = "Create a T20, T10, ODI, or Test tournament to invite teams and track standings.",
              actionLabel = "Create Tournament",
              actionTestTag = "my_tournaments_empty_create_button",
              onAction = onCreateTournament,
              cardTestTag = "my_tournaments_empty_card",
            )
          }
        } else {
          items(myTournaments, key = { it.id }) { tournament ->
            Card(
              onClick = { onViewTournament(tournament) },
              modifier = Modifier.fillMaxWidth().testTag("my_tournament_card_${tournament.id}"),
              colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
              border = BorderStroke(1.dp, colors.outlineVariant),
              shape = MaterialTheme.shapes.large,
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(tournament.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                      text = "${tournament.formatTag} · ${tournament.venue.ifBlank { "Multi-venue" }}",
                      style = MaterialTheme.typography.bodySmall,
                      color = colors.onSurfaceVariant,
                    )
                  }
                  Surface(color = colors.primaryContainer, shape = RoundedCornerShape(6.dp)) {
                    Text(
                      text = tournament.status.uppercase(),
                      style = MaterialTheme.typography.labelSmall,
                      color = colors.onPrimaryContainer,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                  }
                }
                Text(
                  text = "${tournament.registeredTeamIds.size} / ${tournament.maxTeams} Teams Registered",
                  style = MaterialTheme.typography.labelMedium,
                  color = colors.neonGreen,
                )
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Button(
                    onClick = { onScoreTournamentMatch(tournament) },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
                    modifier = Modifier.height(40.dp),
                  ) { Text("Score Match", fontWeight = FontWeight.Bold) }

                  if (tournament.status == "open") {
                    OutlinedButton(
                      onClick = { onUpdateStatus(tournament.id, "live") },
                      enabled = !isBusy,
                      border = BorderStroke(1.dp, colors.neonGreen),
                      modifier = Modifier.height(40.dp),
                    ) { Text("Go Live", color = colors.neonGreen) }
                  } else if (tournament.status == "live") {
                    OutlinedButton(
                      onClick = { onUpdateStatus(tournament.id, "completed") },
                      enabled = !isBusy,
                      border = BorderStroke(1.dp, colors.warning),
                      modifier = Modifier.height(40.dp),
                    ) { Text("Complete", color = colors.warning) }
                  }

                  OutlinedButton(
                    onClick = { onViewTournament(tournament) },
                    border = BorderStroke(1.dp, colors.outline),
                    modifier = Modifier.height(40.dp),
                  ) { Text("Details", color = MaterialTheme.colorScheme.onSurface) }

                  OutlinedButton(
                    onClick = { deleteTarget = tournament },
                    enabled = !isBusy,
                    border = BorderStroke(1.dp, colors.error.copy(alpha = 0.7f)),
                    modifier = Modifier.height(40.dp),
                  ) { Text("Delete", color = colors.error) }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun MyTeamsScreen(
  dashboard: WicketXUserDashboard,
  isBusy: Boolean,
  onCreateTeam: (name: String, shortCode: String, city: String, captainName: String) -> Unit,
  onDeleteTeam: (String) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val colors = WicketXThemeTokens.colors
  val uid = dashboard.account.userId
  val myTeams = remember(dashboard.publicTeams, uid) {
    dashboard.publicTeams.filter { it.ownerUserId == uid }
  }
  var showCreateDialog by remember { mutableStateOf(false) }
  var deleteTarget by remember { mutableStateOf<TeamRecord?>(null) }

  if (showCreateDialog) {
    var teamName by remember { mutableStateOf("") }
    var shortCode by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var captainName by remember { mutableStateOf(dashboard.account.fullName) }

    AlertDialog(
      onDismissRequest = { showCreateDialog = false },
      containerColor = colors.surfaceContainer,
      title = { Text("Create Cricket Team", color = MaterialTheme.colorScheme.onSurface) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = teamName,
            onValueChange = { teamName = it },
            label = { Text("Team Name") },
            placeholder = { Text("Bengal Tigers XI") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("my_teams_create_name_input"),
          )
          OutlinedTextField(
            value = shortCode,
            onValueChange = { shortCode = it.uppercase().take(4) },
            label = { Text("Short Code (2-4 letters)") },
            placeholder = { Text("BTX") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("my_teams_create_code_input"),
          )
          OutlinedTextField(
            value = city,
            onValueChange = { city = it },
            label = { Text("Home City / Club") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = captainName,
            onValueChange = { captainName = it },
            label = { Text("Captain Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (teamName.trim().length >= 2) {
              onCreateTeam(
                teamName.trim(),
                shortCode.trim().ifBlank { teamName.trim().take(3).uppercase() },
                city.trim(),
                captainName.trim(),
              )
              showCreateDialog = false
            }
          },
          enabled = !isBusy && teamName.trim().length >= 2,
          colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
          modifier = Modifier.testTag("my_teams_confirm_create_button"),
        ) { Text("Create Team") }
      },
      dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") } },
    )
  }

  if (deleteTarget != null) {
    val target = deleteTarget!!
    AlertDialog(
      onDismissRequest = { deleteTarget = null },
      containerColor = colors.surfaceContainer,
      title = { Text("Delete ${target.name}?", color = MaterialTheme.colorScheme.onSurface) },
      text = { Text("This removes your team from the directory.", color = colors.onSurfaceVariant) },
      confirmButton = {
        Button(
          onClick = {
            onDeleteTeam(target.id)
            deleteTarget = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = colors.error, contentColor = MaterialTheme.colorScheme.onError),
        ) { Text("Delete") }
      },
      dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Cancel") } },
    )
  }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
      HubScreenTopBar(
        title = "My Teams",
        subtitle = "${myTeams.size} team(s) managed by you",
        onBack = onBack,
        backTestTag = "my_teams_back_button",
        trailingContent = {
          Button(
            onClick = { showCreateDialog = true },
            colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
            modifier = Modifier.height(40.dp).testTag("my_teams_create_button"),
          ) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("New Team", fontWeight = FontWeight.Bold)
          }
        },
      )

      LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("my_teams_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        if (myTeams.isEmpty()) {
          item {
            HubEmptyStateCard(
              icon = Icons.Filled.Groups,
              title = "No Teams Created Yet",
              description = "Create a cricket team to register in tournaments and build your squad roster.",
              actionLabel = "Create Team",
              actionTestTag = "my_teams_empty_create_button",
              onAction = { showCreateDialog = true },
              cardTestTag = "my_teams_empty_card",
            )
          }
        } else {
          items(myTeams, key = { it.id }) { team ->
            Card(
              modifier = Modifier.fillMaxWidth().testTag("my_team_card_${team.id}"),
              colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
              border = BorderStroke(1.dp, colors.outlineVariant),
              shape = MaterialTheme.shapes.large,
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Surface(
                  color = colors.neonGreen.copy(alpha = 0.16f),
                  border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.6f)),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier.size(46.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text(
                      text = team.shortCode.ifBlank { team.name.take(3).uppercase() },
                      style = MaterialTheme.typography.titleSmall,
                      color = colors.neonGreen,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                  Text(team.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                  Text(
                    text = listOfNotNull(
                      team.city.takeIf { it.isNotBlank() },
                      team.captainName.takeIf { it.isNotBlank() }?.let { "Capt. $it" },
                    ).joinToString(" · ").ifBlank { "Club Squad" },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                  )
                  Text(
                    text = "${team.rosterPlayerIds.size} linked player(s) · ${team.tournamentIds.size} tournament(s)",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.neonGreen,
                  )
                }
                IconButton(
                  onClick = { deleteTarget = team },
                  modifier = Modifier.size(48.dp).testTag("my_team_delete_${team.id}"),
                ) {
                  Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete team", tint = colors.error)
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun MyClubsScreen(
  dashboard: WicketXUserDashboard,
  isBusy: Boolean,
  onRegisterClub: () -> Unit,
  onToggleFollowClub: (ClubRecord) -> Unit,
  onDeleteClub: (String) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val colors = WicketXThemeTokens.colors
  val uid = dashboard.account.userId
  val myClubs = remember(dashboard.publicClubs, uid) {
    dashboard.publicClubs.filter { it.ownerUserId == uid || it.memberUserIds.contains(uid) }
  }
  val communityClubs = remember(dashboard.publicClubs, uid) {
    dashboard.publicClubs.filterNot { it.ownerUserId == uid || it.memberUserIds.contains(uid) }
  }
  var deleteTarget by remember { mutableStateOf<ClubRecord?>(null) }

  if (deleteTarget != null) {
    val target = deleteTarget!!
    AlertDialog(
      onDismissRequest = { deleteTarget = null },
      containerColor = colors.surfaceContainer,
      title = { Text("Remove ${target.name}?", color = MaterialTheme.colorScheme.onSurface) },
      text = { Text("This deletes your registered cricket club.", color = colors.onSurfaceVariant) },
      confirmButton = {
        Button(
          onClick = {
            onDeleteClub(target.id)
            deleteTarget = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = colors.error, contentColor = MaterialTheme.colorScheme.onError),
        ) { Text("Delete") }
      },
      dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Cancel") } },
    )
  }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
      HubScreenTopBar(
        title = "My Clubs",
        subtitle = "${myClubs.size} associated club(s)",
        onBack = onBack,
        backTestTag = "my_clubs_back_button",
        trailingContent = {
          Button(
            onClick = onRegisterClub,
            colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
            modifier = Modifier.height(40.dp).testTag("my_clubs_register_button"),
          ) {
            Icon(Icons.Filled.AddBusiness, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Register", fontWeight = FontWeight.Bold)
          }
        },
      )

      LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("my_clubs_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        if (myClubs.isEmpty()) {
          item {
            HubEmptyStateCard(
              icon = Icons.Filled.Shield,
              title = "No Clubs Associated Yet",
              description = "Register your cricket club or academy to manage home grounds, members, and local visibility.",
              actionLabel = "Register As Club",
              actionTestTag = "my_clubs_empty_register_button",
              onAction = onRegisterClub,
              cardTestTag = "my_clubs_empty_card",
            )
          }
        } else {
          item {
            Text("Your Clubs", style = MaterialTheme.typography.titleMedium, color = colors.neonGreen)
          }
          items(myClubs, key = { "own_${it.id}" }) { club ->
            val isFollowed = dashboard.account.followedClubIds.contains(club.id)
            ClubDirectoryCard(
              club = club,
              isOwner = dashboard.canManageClub(club),
              isFollowed = isFollowed,
              isBusy = isBusy,
              onToggleFollow = { onToggleFollowClub(club) },
              onDelete = { deleteTarget = club },
            )
          }
        }

        if (communityClubs.isNotEmpty()) {
          item {
            Spacer(Modifier.height(4.dp))
            Text("Discover Cricket Clubs", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
          }
          items(communityClubs, key = { "pub_${it.id}" }) { club ->
            val isFollowed = dashboard.account.followedClubIds.contains(club.id)
            ClubDirectoryCard(
              club = club,
              isOwner = dashboard.canManageClub(club),
              isFollowed = isFollowed,
              isBusy = isBusy,
              onToggleFollow = { onToggleFollowClub(club) },
              onDelete = { deleteTarget = club },
            )
          }
        }
      }
    }
  }
}

@Composable
fun ClubDirectoryCard(
  club: ClubRecord,
  isOwner: Boolean,
  isFollowed: Boolean,
  isBusy: Boolean,
  onToggleFollow: () -> Unit,
  onDelete: (() -> Unit)? = null,
) {
  val colors = WicketXThemeTokens.colors
  Card(
    modifier = Modifier.fillMaxWidth().testTag("club_card_${club.id}"),
    colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
    border = BorderStroke(1.dp, colors.outlineVariant),
    shape = MaterialTheme.shapes.large,
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Surface(
          color = colors.primaryContainer,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.size(44.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(
              text = club.shortCode.ifBlank { club.name.take(3).uppercase() },
              style = MaterialTheme.typography.titleSmall,
              color = colors.onPrimaryContainer,
              fontWeight = FontWeight.Bold,
            )
          }
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(club.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
          Text(
            text = "${club.category} · ${club.city.ifBlank { "Community" }}",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
          )
        }
        IconButton(
          onClick = onToggleFollow,
          modifier = Modifier.size(48.dp).testTag("club_follow_button_${club.id}"),
        ) {
          Icon(
            imageVector = if (isFollowed) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
            contentDescription = if (isFollowed) "Unfollow club" else "Follow club",
            tint = if (isFollowed) colors.neonGreen else colors.onSurfaceVariant,
          )
        }
      }

      if (club.homeGround.isNotBlank()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Icon(Icons.Filled.Stadium, contentDescription = null, tint = colors.neonGreen, modifier = Modifier.size(15.dp))
          Text("Home Ground: ${club.homeGround}", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
        }
      }

      if (club.description.isNotBlank()) {
        Text(club.description, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Admin: ${club.ownerName.ifBlank { "Club Admin" }} · ${club.memberUserIds.size.coerceAtLeast(1)} member(s)",
          style = MaterialTheme.typography.labelSmall,
          color = colors.neonGreen,
        )
        if (isOwner && onDelete != null) {
          TextButton(
            onClick = onDelete,
            enabled = !isBusy,
            modifier = Modifier.testTag("club_delete_button_${club.id}"),
          ) {
            Text("Delete", color = colors.error)
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RegisterClubScreen(
  isBusy: Boolean,
  onSubmitClub: (
    name: String,
    shortCode: String,
    city: String,
    homeGround: String,
    category: String,
    description: String,
  ) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val colors = WicketXThemeTokens.colors
  var clubName by remember { mutableStateOf("") }
  var shortCode by remember { mutableStateOf("") }
  var city by remember { mutableStateOf("") }
  var homeGround by remember { mutableStateOf("") }
  var category by remember { mutableStateOf("Community Club") }
  var description by remember { mutableStateOf("") }
  var validationError by remember { mutableStateOf<String?>(null) }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
      HubScreenTopBar(
        title = "Register As Club",
        subtitle = "Publish your official cricket club or academy",
        onBack = onBack,
        backTestTag = "register_club_back_button",
      )

      Column(
        modifier =
          Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("register_club_form"),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Card(
          modifier = Modifier.fillMaxWidth(),
          colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
          border = BorderStroke(1.dp, colors.outlineVariant),
          shape = MaterialTheme.shapes.large,
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
              value = clubName,
              onValueChange = {
                clubName = it
                validationError = null
              },
              label = { Text("Club Name *") },
              placeholder = { Text("Metro Strikers Cricket Club") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("register_club_name_input"),
            )
            OutlinedTextField(
              value = shortCode,
              onValueChange = { shortCode = it.uppercase().take(6) },
              label = { Text("Short Code (2-6 chars)") },
              placeholder = { Text("MSCC") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("register_club_code_input"),
            )
            OutlinedTextField(
              value = city,
              onValueChange = {
                city = it
                validationError = null
              },
              label = { Text("City / District *") },
              placeholder = { Text("Bengaluru") },
              leadingIcon = { Icon(Icons.Filled.LocationOn, contentDescription = null) },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("register_club_city_input"),
            )
            OutlinedTextField(
              value = homeGround,
              onValueChange = { homeGround = it },
              label = { Text("Home Ground") },
              placeholder = { Text("Chinnaswamy Practice Oval") },
              leadingIcon = { Icon(Icons.Filled.Stadium, contentDescription = null) },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("register_club_ground_input"),
            )

            Text("Club Category", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              listOf("Community Club", "Academy", "Corporate", "District Association").forEach { option ->
                FilterChip(
                  selected = category == option,
                  onClick = { category = option },
                  label = { Text(option) },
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

            OutlinedTextField(
              value = description,
              onValueChange = { description = it.take(280) },
              label = { Text("About the Club (Optional)") },
              placeholder = { Text("Weekend T20 club & youth net coaching") },
              minLines = 3,
              maxLines = 4,
              modifier = Modifier.fillMaxWidth().testTag("register_club_description_input"),
            )

            if (validationError != null) {
              Text(
                text = validationError ?: "",
                style = MaterialTheme.typography.bodySmall,
                color = colors.error,
              )
            }

            Button(
              onClick = {
                val cleanName = clubName.trim()
                val cleanCity = city.trim()
                when {
                  cleanName.length < 2 -> validationError = "Enter a valid club name (at least 2 characters)."
                  cleanCity.length < 2 -> validationError = "Enter the club's city or district."
                  else -> {
                    onSubmitClub(
                      cleanName,
                      shortCode.trim().ifBlank { cleanName.filter { it.isLetterOrDigit() }.take(4).uppercase() },
                      cleanCity,
                      homeGround.trim(),
                      category,
                      description.trim(),
                    )
                  }
                }
              },
              enabled = !isBusy,
              colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
              modifier = Modifier.fillMaxWidth().height(50.dp).testTag("register_club_submit_button"),
            ) {
              if (isBusy) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = colors.onNeonGreen, strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
              }
              Text("Register Club", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }
  }
}
