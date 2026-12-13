package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.WorkspacePremium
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.AppVersionInfo
import com.example.R
import com.example.data.model.ClubRecord
import com.example.data.model.EntitlementFeature
import com.example.data.model.PlayerProfileRecord
import com.example.data.model.SubscriptionPlanId
import com.example.ui.components.SubscriptionBadgePill
import com.example.ui.theme.WicketXScoreTypography
import com.example.ui.theme.WicketXThemeTokens
import com.example.ui.viewmodel.WicketXUserDashboard

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FollowingScreen(
  dashboard: WicketXUserDashboard,
  isBusy: Boolean,
  onToggleFollowPlayer: (String) -> Unit,
  onOpenPlayer: (PlayerProfileRecord) -> Unit,
  onEditFavoriteTeams: () -> Unit,
  onToggleFollowClub: (ClubRecord) -> Unit,
  onOpenMyClubs: () -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val colors = WicketXThemeTokens.colors
  val followedPlayers = dashboard.account.favoritePlayers
  val followedTeams = dashboard.account.favoriteTeams
  val followedClubs =
    remember(dashboard.publicClubs, dashboard.account.followedClubIds) {
      dashboard.publicClubs.filter { dashboard.account.followedClubIds.contains(it.id) }
    }
  val discoverPlayers =
    remember(dashboard.publicPlayers, followedPlayers) {
      dashboard.publicPlayers.filterNot { followedPlayers.contains(it.displayName) }.take(8)
    }
  val discoverClubs =
    remember(dashboard.publicClubs, dashboard.account.followedClubIds) {
      dashboard.publicClubs.filterNot { dashboard.account.followedClubIds.contains(it.id) }.take(6)
    }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
      HubScreenTopBar(
        title = "Following",
        subtitle = "${followedPlayers.size} players · ${followedTeams.size} teams · ${followedClubs.size} clubs",
        onBack = onBack,
        backTestTag = "following_back_button",
      )

      LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("following_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Followed Players Section
        item {
          Card(
            modifier = Modifier.fillMaxWidth().testTag("following_players_card"),
            colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
            border = BorderStroke(1.dp, colors.outlineVariant),
            shape = MaterialTheme.shapes.large,
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Person, contentDescription = null, tint = colors.neonGreen)
                Text("Followed Players (${followedPlayers.size})", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
              }
              if (followedPlayers.isEmpty()) {
                Text(
                  text = "You are not following any players yet. Follow players below or from any match scorecard.",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.onSurfaceVariant,
                )
              } else {
                followedPlayers.forEach { playerName ->
                  val matchedRecord = dashboard.publicPlayers.firstOrNull { it.displayName.equals(playerName, ignoreCase = true) }
                  Surface(
                    onClick = { if (matchedRecord != null) onOpenPlayer(matchedRecord) },
                    color = colors.pitchBlack,
                    border = BorderStroke(1.dp, colors.outlineVariant),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Column(modifier = Modifier.weight(1f)) {
                        Text(playerName, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        if (matchedRecord != null) {
                          Text(
                            text = "${matchedRecord.playerUniqueId} · ${matchedRecord.roleLabel} · ${matchedRecord.totalRuns}R / ${matchedRecord.wickets}W",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.neonGreen,
                          )
                        }
                      }
                      OutlinedButton(
                        onClick = { onToggleFollowPlayer(playerName) },
                        border = BorderStroke(1.dp, colors.outline),
                        modifier = Modifier.height(38.dp).testTag("unfollow_player_$playerName"),
                      ) {
                        Text("Following", color = colors.neonGreen, style = MaterialTheme.typography.labelMedium)
                      }
                    }
                  }
                }
              }

              if (discoverPlayers.isNotEmpty()) {
                HorizontalDivider(color = colors.outlineVariant)
                Text("Suggested Players", style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  discoverPlayers.forEach { p ->
                    FilterChip(
                      selected = false,
                      onClick = { onToggleFollowPlayer(p.displayName) },
                      label = { Text("+ ${p.displayName}") },
                      leadingIcon = { Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp)) },
                      colors =
                        FilterChipDefaults.filterChipColors(
                          containerColor = colors.pitchBlack,
                          labelColor = colors.neonGreen,
                          iconColor = colors.neonGreen,
                        ),
                    )
                  }
                }
              }
            }
          }
        }

        // Followed Teams Section
        item {
          Card(
            modifier = Modifier.fillMaxWidth().testTag("following_teams_card"),
            colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
            border = BorderStroke(1.dp, colors.outlineVariant),
            shape = MaterialTheme.shapes.large,
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Icon(Icons.Filled.Groups, contentDescription = null, tint = colors.neonGreen)
                  Text("Favorite Teams (${followedTeams.size})", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                }
                TextButton(
                  onClick = onEditFavoriteTeams,
                  modifier = Modifier.testTag("following_edit_teams_button"),
                ) {
                  Text("Edit Teams", color = colors.neonGreen)
                }
              }
              if (followedTeams.isEmpty()) {
                Text(
                  text = "No favorite teams selected yet. Tap Edit Teams to customize your feed.",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.onSurfaceVariant,
                )
              } else {
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  followedTeams.forEach { team ->
                    Surface(
                      color = colors.primaryContainer,
                      shape = RoundedCornerShape(999.dp),
                      border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.5f)),
                    ) {
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                      ) {
                        Icon(Icons.Filled.Favorite, contentDescription = null, tint = colors.neonGreen, modifier = Modifier.size(14.dp))
                        Text(team, style = MaterialTheme.typography.labelLarge, color = colors.onPrimaryContainer)
                      }
                    }
                  }
                }
              }
            }
          }
        }

        // Followed Clubs Section
        item {
          Card(
            modifier = Modifier.fillMaxWidth().testTag("following_clubs_card"),
            colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
            border = BorderStroke(1.dp, colors.outlineVariant),
            shape = MaterialTheme.shapes.large,
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Icon(Icons.Filled.Shield, contentDescription = null, tint = colors.neonGreen)
                  Text("Followed Clubs (${followedClubs.size})", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                }
                TextButton(onClick = onOpenMyClubs) {
                  Text("All Clubs", color = colors.neonGreen)
                }
              }
              if (followedClubs.isEmpty()) {
                Text(
                  text = "No clubs followed yet. Browse registered cricket clubs below or in My Clubs.",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.onSurfaceVariant,
                )
              } else {
                followedClubs.forEach { club ->
                  ClubDirectoryCard(
                    club = club,
                    isOwner = false,
                    isFollowed = true,
                    isBusy = isBusy,
                    onToggleFollow = { onToggleFollowClub(club) },
                  )
                }
              }

              if (discoverClubs.isNotEmpty()) {
                HorizontalDivider(color = colors.outlineVariant)
                Text("Clubs You Can Follow", style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
                discoverClubs.forEach { club ->
                  ClubDirectoryCard(
                    club = club,
                    isOwner = false,
                    isFollowed = false,
                    isBusy = isBusy,
                    onToggleFollow = { onToggleFollowClub(club) },
                  )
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
fun SettingsScreen(
  dashboard: WicketXUserDashboard,
  canPostNotifications: Boolean,
  appVersion: String = AppVersionInfo.currentVersion,
  onUpdateCustomAlerts: (Boolean, Boolean, Boolean) -> Unit,
  onEditFavoriteTeams: () -> Unit,
  onUnpinMatch: () -> Unit,
  onEditAccountName: () -> Unit,
  onOpenUpgradePlans: () -> Unit,
  onReplayOnboarding: () -> Unit,
  onRequestSignIn: () -> Unit,
  onSignOut: () -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val colors = WicketXThemeTokens.colors
  val hasPro = dashboard.hasFeature(EntitlementFeature.CUSTOM_ALERTS)
  val isPinned = dashboard.account.pinnedMatchId.isNotBlank()

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
      HubScreenTopBar(
        title = "Settings",
        subtitle = "Alerts, Teams, Notifications & Account Preferences",
        onBack = onBack,
        backTestTag = "settings_back_button",
      )

      Column(
        modifier =
          Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("settings_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Custom Match Alerts Card
        Card(
          modifier = Modifier.fillMaxWidth(),
          colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
          border = BorderStroke(1.dp, colors.outlineVariant),
          shape = MaterialTheme.shapes.large,
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                )
                Text("Match Alerts", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
              }
              if (!hasPro) {
                TextButton(onClick = onOpenUpgradePlans) {
                  Text("Unlock Pro", color = colors.neonGreen)
                }
              }
            }

            if (!hasPro) {
              Text(
                text = "Upgrade to WicketX Pro to customize wicket, batter milestone, and powerplay momentum alerts.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
              )
            }

            SettingsToggleRow(
              label = "Every Wicket Alert",
              checked = dashboard.account.customAlertWickets,
              enabled = hasPro && !dashboard.isGuest,
              onCheckedChange = {
                onUpdateCustomAlerts(it, dashboard.account.customAlertMilestones, dashboard.account.customAlertPowerplay)
              },
            )
            SettingsToggleRow(
              label = "50 / 100 Batter Milestones",
              checked = dashboard.account.customAlertMilestones,
              enabled = hasPro && !dashboard.isGuest,
              onCheckedChange = {
                onUpdateCustomAlerts(dashboard.account.customAlertWickets, it, dashboard.account.customAlertPowerplay)
              },
            )
            SettingsToggleRow(
              label = "Powerplay & Death Over Momentum",
              checked = dashboard.account.customAlertPowerplay,
              enabled = hasPro && !dashboard.isGuest,
              onCheckedChange = {
                onUpdateCustomAlerts(dashboard.account.customAlertWickets, dashboard.account.customAlertMilestones, it)
              },
            )
          }
        }

        // Personalization & Live Score Pinning
        Card(
          modifier = Modifier.fillMaxWidth(),
          colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
          border = BorderStroke(1.dp, colors.outlineVariant),
          shape = MaterialTheme.shapes.large,
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Feed & Live Score Pinning", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text("Favorite Teams", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(
                  text = dashboard.account.favoriteTeams.joinToString(", ").ifBlank { "None selected" },
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.onSurfaceVariant,
                )
              }
              OutlinedButton(
                onClick = onEditFavoriteTeams,
                border = BorderStroke(1.dp, colors.neonGreen),
                modifier = Modifier.testTag("settings_edit_teams_button"),
              ) { Text("Edit", color = colors.neonGreen) }
            }

            HorizontalDivider(color = colors.outlineVariant)

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  Icon(Icons.Filled.PushPin, contentDescription = null, tint = colors.neonGreen, modifier = Modifier.size(16.dp))
                  Text("Pinned Live Match", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                }
                Text(
                  text =
                    when {
                      isPinned -> "Match ID ${dashboard.account.pinnedMatchId} is currently pinned"
                      !canPostNotifications -> "Notification permission disabled on device"
                      else -> "No live score currently pinned"
                    },
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.onSurfaceVariant,
                )
              }
              if (isPinned) {
                OutlinedButton(
                  onClick = onUnpinMatch,
                  border = BorderStroke(1.dp, colors.warning),
                  modifier = Modifier.testTag("settings_unpin_button"),
                ) { Text("Unpin", color = colors.warning) }
              }
            }
          }
        }

        // Account, Membership & App Info
        Card(
          modifier = Modifier.fillMaxWidth(),
          colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
          border = BorderStroke(1.dp, colors.outlineVariant),
          shape = MaterialTheme.shapes.large,
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Account & Application", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
              SubscriptionBadgePill(badge = dashboard.statusSummary.badge)
            }

            if (!dashboard.isGuest) {
              OutlinedButton(
                onClick = onEditAccountName,
                border = BorderStroke(1.dp, colors.outline),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_edit_name_button"),
              ) {
                Icon(Icons.Filled.Edit, contentDescription = null, tint = colors.neonGreen, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Edit Display Name (${dashboard.account.fullName.ifBlank { "Member" }})", color = MaterialTheme.colorScheme.onSurface)
              }
            }

            OutlinedButton(
              onClick = onOpenUpgradePlans,
              border = BorderStroke(1.dp, colors.neonGreen),
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_plans_button"),
            ) {
              Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = colors.neonGreen, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(8.dp))
              Text(
                text = if (dashboard.statusSummary.planId == SubscriptionPlanId.FREE) "View Membership Plans" else "Manage ${dashboard.statusSummary.planName}",
                color = colors.neonGreen,
              )
            }

            OutlinedButton(
              onClick = onReplayOnboarding,
              border = BorderStroke(1.dp, colors.outline),
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_replay_onboarding_button"),
            ) {
              Icon(Icons.Filled.Refresh, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(8.dp))
              Text(stringResource(id = R.string.replay_onboarding_cta), color = MaterialTheme.colorScheme.onSurface)
            }

            if (dashboard.isGuest) {
              Button(
                onClick = onRequestSignIn,
                colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_sign_in_button"),
              ) {
                Text("Sign In to WicketX", fontWeight = FontWeight.Bold)
              }
            } else {
              OutlinedButton(
                onClick = onSignOut,
                border = BorderStroke(1.dp, colors.error.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_sign_out_button"),
              ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = colors.error, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Sign Out", color = colors.error)
              }
            }

            HorizontalDivider(color = colors.outlineVariant)
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Application Version", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
              Text(
                text = appVersion,
                style = WicketXScoreTypography.ScoreSm,
                color = colors.neonGreen,
                modifier = Modifier.testTag("settings_app_version"),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SettingsToggleRow(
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
      modifier = Modifier.weight(1f),
    )
    Switch(
      checked = checked && enabled,
      onCheckedChange = onCheckedChange,
      enabled = enabled,
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SupportScreen(
  dashboard: WicketXUserDashboard,
  isBusy: Boolean,
  onSubmitTicket: (category: String, subject: String, message: String, onSubmitted: () -> Unit) -> Unit,
  onOpenUpgradePlans: () -> Unit,
  onRequestSignIn: () -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val colors = WicketXThemeTokens.colors
  val context = LocalContext.current
  @Suppress("DEPRECATION")
  val clipboardManager = LocalClipboardManager.current
  val supportEmail = stringResource(id = R.string.priority_support_email)
  val hasPrioritySupport = dashboard.hasFeature(EntitlementFeature.PRIORITY_SUPPORT)
  var category by remember { mutableStateOf("General Help") }
  var subject by remember { mutableStateOf("") }
  var message by remember { mutableStateOf("") }
  var validationError by remember { mutableStateOf<String?>(null) }
  var emailFeedback by remember { mutableStateOf<String?>(null) }
  var expandedGuideIndex by remember { mutableIntStateOf(0) }

  val helpTopics =
    remember(supportEmail) {
      listOf(
        "Email Support & Response Times" to
          "Send questions, bug reports, or feedback anytime to $supportEmail. Standard requests receive an email response within 24–48 hours; WicketX Premium members receive priority email SLA handling.",
        "Live Scores, Scoring & Tournaments" to
          "Visitors can browse live matches, scorecards, and series without logging in. Sign in when you want to create tournaments, register teams, or score local matches.",
        "Player Unique ID & Career Stats" to
          "Your Player Unique ID (WX-...) syncs tournament runs, balls, boundaries, and wickets to your profile. Include your ID when emailing $supportEmail for profile recovery help.",
        "Plans & Account Preferences" to
          "Manage notifications, favorite teams, and Free/Pro/Premium plans in Settings. For account or billing inquiries, email $supportEmail with your registered account email.",
      )
    }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
      HubScreenTopBar(
        title = "Support",
        subtitle = stringResource(id = R.string.support_screen_subtitle),
        onBack = onBack,
        backTestTag = "support_back_button",
      )

      LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("support_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Public Official Email Contact Card (accessible to all logged-in & logged-out visitors)
        item {
          Card(
            modifier = Modifier.fillMaxWidth().testTag("support_public_contact_card"),
            colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
            border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.45f)),
            shape = MaterialTheme.shapes.large,
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                  imageVector = Icons.Filled.Email,
                  contentDescription = null,
                  tint = colors.neonGreen,
                )
                Text(
                  text = stringResource(id = R.string.support_public_contact_title),
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              Text(
                text = stringResource(id = R.string.support_public_contact_desc),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
              )
              Surface(
                color = colors.pitchBlack,
                border = BorderStroke(1.dp, colors.outlineVariant),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                SelectionContainer {
                  Text(
                    text = supportEmail,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.neonGreen,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp).testTag("support_official_email_text"),
                  )
                }
              }
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Button(
                  onClick = {
                    val intent =
                      Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:$supportEmail?subject=${Uri.encode("WicketX Support Request")}")
                      }
                    runCatching { context.startActivity(intent) }
                      .onSuccess {
                        emailFeedback = "Opening your email app for $supportEmail"
                      }
                      .onFailure {
                        clipboardManager.setText(AnnotatedString(supportEmail))
                        emailFeedback = "No email app installed — $supportEmail copied to clipboard."
                      }
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
                  modifier = Modifier.heightIn(min = 48.dp).testTag("support_email_button"),
                ) {
                  Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(6.dp))
                  Text(stringResource(id = R.string.support_email_cta), fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                  onClick = {
                    clipboardManager.setText(AnnotatedString(supportEmail))
                    emailFeedback = "Copied $supportEmail"
                  },
                  border = BorderStroke(1.dp, colors.neonGreen),
                  modifier = Modifier.heightIn(min = 48.dp).testTag("support_copy_email_button"),
                ) {
                  Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = colors.neonGreen, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(6.dp))
                  Text(stringResource(id = R.string.support_copy_email_cta), color = colors.neonGreen)
                }
              }
              if (emailFeedback != null) {
                Text(
                  text = emailFeedback ?: "",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier.testTag("support_email_feedback_text"),
                )
              }
            }
          }
        }

        // Normal Support Information & Help Guide (accessible without authentication)
        item {
          Card(
            modifier = Modifier.fillMaxWidth().testTag("support_help_guide_card"),
            colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
            border = BorderStroke(1.dp, colors.outlineVariant),
            shape = MaterialTheme.shapes.large,
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, tint = colors.neonGreen)
                Text(
                  text = stringResource(id = R.string.support_help_guide_title),
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              helpTopics.forEachIndexed { index, (topicTitle, topicBody) ->
                val expanded = expandedGuideIndex == index
                if (index > 0) {
                  HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.6f))
                }
                Column(
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .clickable { expandedGuideIndex = if (expanded) -1 else index }
                      .padding(vertical = 8.dp)
                      .testTag("support_faq_item_$index"),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 36.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Text(
                      text = topicTitle,
                      style = MaterialTheme.typography.titleSmall,
                      color = if (expanded) colors.neonGreen else MaterialTheme.colorScheme.onSurface,
                      modifier = Modifier.weight(1f),
                    )
                    Icon(
                      imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                      contentDescription = if (expanded) "Collapse $topicTitle" else "Expand $topicTitle",
                      tint = colors.onSurfaceVariant,
                    )
                  }
                  AnimatedVisibility(visible = expanded) {
                    Text(
                      text = topicBody,
                      style = MaterialTheme.typography.bodySmall,
                      color = colors.onSurfaceVariant,
                      modifier = Modifier.testTag("support_faq_body_$index"),
                    )
                  }
                }
              }
            }
          }
        }

        // Priority Customer Support Card (Email SLA only — no phone numbers)
        item {
          Card(
            modifier = Modifier.fillMaxWidth().testTag("support_priority_card"),
            colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
            border = BorderStroke(1.dp, if (hasPrioritySupport) colors.premiumGold else colors.outlineVariant),
            shape = MaterialTheme.shapes.large,
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                  imageVector = if (hasPrioritySupport) Icons.Filled.SupportAgent else Icons.Filled.Lock,
                  contentDescription = null,
                  tint = if (hasPrioritySupport) colors.premiumGold else colors.neonGreen,
                )
                Text("Priority Customer Support", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
              }
              if (hasPrioritySupport) {
                Text(
                  text = "Priority Email: $supportEmail",
                  style = MaterialTheme.typography.bodyMedium,
                  color = colors.neonGreen,
                )
                Text(
                  text = "Your WicketX Premium membership unlocks direct priority email SLA support.",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.onSurfaceVariant,
                )
              } else {
                Text(
                  text = "Email $supportEmail anytime for standard help, or upgrade to WicketX Premium for priority email SLA support.",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.onSurfaceVariant,
                )
                OutlinedButton(
                  onClick = onOpenUpgradePlans,
                  border = BorderStroke(1.dp, colors.neonGreen),
                  modifier = Modifier.heightIn(min = 48.dp).testTag("support_upgrade_button"),
                ) {
                  Text("Unlock Priority Support", color = colors.neonGreen)
                }
              }
            }
          }
        }

        // Submit Support Request Form
        item {
          Card(
            modifier = Modifier.fillMaxWidth().testTag("support_ticket_form_card"),
            colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
            border = BorderStroke(1.dp, colors.outlineVariant),
            shape = MaterialTheme.shapes.large,
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text("Submit a Support Request", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
              if (dashboard.isGuest) {
                Text(
                  text = "Sign in to submit and track in-app support tickets, or email $supportEmail directly without logging in.",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.onSurfaceVariant,
                )
                Button(
                  onClick = onRequestSignIn,
                  colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
                  modifier = Modifier.fillMaxWidth().height(48.dp).testTag("support_guest_sign_in_button"),
                ) {
                  Text("Sign In to Contact Support", fontWeight = FontWeight.Bold)
                }
              } else {
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  listOf("General Help", "Match Scoring", "Player ID", "Clubs & Tournaments", "Billing").forEach { cat ->
                    FilterChip(
                      selected = category == cat,
                      onClick = { category = cat },
                      label = { Text(cat) },
                      colors =
                        FilterChipDefaults.filterChipColors(
                          selectedContainerColor = colors.neonGreen,
                          selectedLabelColor = colors.onNeonGreen,
                          containerColor = colors.surfaceContainer,
                          labelColor = colors.onSurfaceVariant,
                        ),
                    )
                  }
                }
                OutlinedTextField(
                  value = subject,
                  onValueChange = {
                    subject = it
                    validationError = null
                  },
                  label = { Text("Subject *") },
                  placeholder = { Text("Unable to link tournament Player ID") },
                  singleLine = true,
                  modifier = Modifier.fillMaxWidth().testTag("support_subject_input"),
                )
                OutlinedTextField(
                  value = message,
                  onValueChange = {
                    message = it.take(1000)
                    validationError = null
                  },
                  label = { Text("Describe the issue *") },
                  placeholder = { Text("Share steps or match/club details...") },
                  minLines = 3,
                  maxLines = 5,
                  modifier = Modifier.fillMaxWidth().testTag("support_message_input"),
                )
                if (validationError != null) {
                  Text(validationError ?: "", style = MaterialTheme.typography.bodySmall, color = colors.error)
                }
                Button(
                  onClick = {
                    val cleanSubject = subject.trim()
                    val cleanMessage = message.trim()
                    when {
                      cleanSubject.length < 3 -> validationError = "Enter a subject (at least 3 characters)."
                      cleanMessage.length < 5 -> validationError = "Please describe your issue (at least 5 characters)."
                      else -> {
                        onSubmitTicket(category, cleanSubject, cleanMessage) {
                          subject = ""
                          message = ""
                        }
                      }
                    }
                  },
                  enabled = !isBusy,
                  colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
                  modifier = Modifier.fillMaxWidth().height(48.dp).testTag("support_submit_button"),
                ) {
                  if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = colors.onNeonGreen, strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                  }
                  Text("Send Support Request", fontWeight = FontWeight.Bold)
                }
              }
            }
          }
        }

        // Ticket History Section
        if (!dashboard.isGuest) {
          item {
            Text(
              text = "My Support Requests (${dashboard.supportTickets.size})",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          if (dashboard.supportTickets.isEmpty()) {
            item {
              HubEmptyStateCard(
                icon = Icons.Filled.SportsCricket,
                title = "No Support Tickets Yet",
                description = "Any support request you submit above will appear here with status updates.",
                cardTestTag = "support_tickets_empty_card",
              )
            }
          } else {
            items(dashboard.supportTickets, key = { it.id }) { ticket ->
              Card(
                modifier = Modifier.fillMaxWidth().testTag("support_ticket_${ticket.id}"),
                colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
                border = BorderStroke(1.dp, colors.outlineVariant),
                shape = MaterialTheme.shapes.large,
              ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(ticket.subject, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                    Surface(
                      color = if (ticket.status == "resolved") colors.primaryContainer else colors.surfaceContainerHigh,
                      shape = RoundedCornerShape(6.dp),
                    ) {
                      Text(
                        text = ticket.status.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (ticket.status == "resolved") colors.onPrimaryContainer else colors.warning,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                      )
                    }
                  }
                  Text(ticket.category, style = MaterialTheme.typography.labelSmall, color = colors.neonGreen)
                  Text(ticket.message, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                  if (ticket.adminReply.isNotBlank()) {
                    HorizontalDivider(color = colors.outlineVariant)
                    Text("Support Reply: ${ticket.adminReply}", style = MaterialTheme.typography.bodySmall, color = colors.neonGreen)
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
