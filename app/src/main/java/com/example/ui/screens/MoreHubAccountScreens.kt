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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EmojiEvents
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
import androidx.compose.material.icons.filled.SystemUpdate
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.AppVersionInfo
import com.example.R
import com.example.data.model.ClubRecord
import com.example.data.model.EntitlementFeature
import com.example.data.update.AppUpdateState
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import com.example.data.model.PlayerProfileRecord
import com.example.data.model.SubscriptionPlanId
import com.example.data.preferences.LiveScoreSettingsState
import com.example.data.repository.CricketCatalogData
import com.example.notifications.CricketFollowCatalog
import com.example.notifications.TrackedLiveMatch
import com.example.ui.components.FollowToggleButton
import com.example.ui.components.LiveBadge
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
  liveSettings: LiveScoreSettingsState = LiveScoreSettingsState(),
  onToggleFollowTeam: (String) -> Unit = {},
  onToggleFollowTournament: (String) -> Unit = {},
) {
  BackHandler(onBack = onBack)
  val colors = WicketXThemeTokens.colors
  val followedPlayers = dashboard.account.favoritePlayers
  val followedTeams =
    remember(liveSettings.followedTeams, dashboard.account.favoriteTeams) {
      if (liveSettings.followedTeams.isNotEmpty() || dashboard.isGuest) {
        liveSettings.followedTeams.toList()
      } else {
        dashboard.account.favoriteTeams
      }
    }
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

        // Followed Teams Section (Auto Live Score Eligible)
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
                  Text("Followed Teams (${followedTeams.size})", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                }
                TextButton(
                  onClick = onEditFavoriteTeams,
                  modifier = Modifier.testTag("following_edit_teams_button"),
                ) {
                  Text("Edit Teams", color = colors.neonGreen)
                }
              }
              Text(
                text = "Matches featuring any followed team automatically appear as live score notifications.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
              )
              val candidateTeams =
                remember(CricketCatalogData.availableTeams, dashboard.publicTeams, followedTeams) {
                  (CricketCatalogData.availableTeams + dashboard.publicTeams.map { it.name } + followedTeams)
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .distinctBy { it.lowercase() }
                }
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                candidateTeams.forEach { teamName ->
                  val isFollowed =
                    CricketFollowCatalog.isTeamFollowed(
                      teamName = teamName,
                      followedTeams = followedTeams.toSet(),
                      publicTeams = dashboard.publicTeams,
                    )
                  FilterChip(
                    selected = isFollowed,
                    onClick = { onToggleFollowTeam(teamName) },
                    label = { Text(teamName) },
                    leadingIcon = {
                      Icon(
                        imageVector = if (isFollowed) Icons.Filled.Check else Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                      )
                    },
                    colors =
                      FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.primaryContainer,
                        selectedLabelColor = colors.onPrimaryContainer,
                        selectedLeadingIconColor = colors.neonGreen,
                        containerColor = colors.pitchBlack,
                        labelColor = MaterialTheme.colorScheme.onSurface,
                        iconColor = colors.onSurfaceVariant,
                      ),
                    border =
                      FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isFollowed,
                        borderColor = colors.outlineVariant,
                        selectedBorderColor = colors.neonGreen,
                      ),
                    modifier = Modifier.testTag("follow_team_chip_$teamName"),
                  )
                }
              }
            }
          }
        }

        // Followed Tournaments Section (Auto Live Score Eligible)
        item {
          val followedTournaments = liveSettings.followedTournaments
          Card(
            modifier = Modifier.fillMaxWidth().testTag("following_tournaments_card"),
            colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
            border = BorderStroke(1.dp, colors.outlineVariant),
            shape = MaterialTheme.shapes.large,
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = colors.neonGreen)
                Text(
                  text = "Followed Tournaments (${followedTournaments.size})",
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              Text(
                text = "Any live match inside a followed tournament shows live updates automatically and stops on completion.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
              )
              val tournamentOptions =
                remember(dashboard.publicTournaments) {
                  val presets = CricketFollowCatalog.popularTournaments.map { it.displayName to it.formatTag }
                  val dbOnes = dashboard.publicTournaments.map { it.name to it.formatTag }
                  (presets + dbOnes).distinctBy { it.first.lowercase() }
                }
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                tournamentOptions.forEach { (tName, fmt) ->
                  val isFollowed =
                    CricketFollowCatalog.isTournamentFollowed(
                      tournamentId = tName,
                      tournamentName = tName,
                      followedTournaments = followedTournaments,
                      publicTournaments = dashboard.publicTournaments,
                    )
                  FilterChip(
                    selected = isFollowed,
                    onClick = { onToggleFollowTournament(tName) },
                    label = { Text("$tName ($fmt)") },
                    leadingIcon = {
                      Icon(
                        imageVector = if (isFollowed) Icons.Filled.Check else Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                      )
                    },
                    colors =
                      FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.primaryContainer,
                        selectedLabelColor = colors.onPrimaryContainer,
                        selectedLeadingIconColor = colors.neonGreen,
                        containerColor = colors.pitchBlack,
                        labelColor = MaterialTheme.colorScheme.onSurface,
                        iconColor = colors.onSurfaceVariant,
                      ),
                    border =
                      FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isFollowed,
                        borderColor = colors.outlineVariant,
                        selectedBorderColor = colors.neonGreen,
                      ),
                    modifier = Modifier.testTag("follow_tournament_chip_$tName"),
                  )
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

@OptIn(ExperimentalLayoutApi::class)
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
  liveSettings: LiveScoreSettingsState = LiveScoreSettingsState(),
  activeTrackedMatches: List<TrackedLiveMatch> = emptyList(),
  canPostPromotedLiveUpdates: Boolean = false,
  onRequestNotificationPermission: () -> Unit = {},
  onOpenPromotedNotificationSettings: () -> Unit = {},
  onToggleAutoLiveScore: (Boolean) -> Unit = {},
  onToggleAutoFollowTeams: (Boolean) -> Unit = {},
  onToggleAutoFollowTournaments: (Boolean) -> Unit = {},
  onToggleManualPin: (Boolean) -> Unit = {},
  onOpenMatchCentre: (String) -> Unit = {},
  onStopTrackedMatch: (String) -> Unit = {},
  onStopAllTrackedMatches: () -> Unit = {},
  onOpenFollowing: () -> Unit = {},
  updateState: AppUpdateState = AppUpdateState.Idle,
  autoCheckUpdatesOnLaunch: Boolean = true,
  lastUpdateCheckAtMs: Long = 0L,
  onToggleAutoCheckUpdates: (Boolean) -> Unit = {},
  onCheckForUpdates: () -> Unit = {},
  onOpenUpdateUrl: (String) -> Unit = {},
  onOpenReleasesOrStore: () -> Unit = {},
) {
  BackHandler(onBack = onBack)
  val colors = WicketXThemeTokens.colors
  val activePinnedId = liveSettings.manuallyPinnedMatchIds.firstOrNull() ?: dashboard.account.pinnedMatchId
  val isPinned = activePinnedId.isNotBlank()

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
      HubScreenTopBar(
        title = "Settings",
        subtitle = "Auto Live Score, Teams, Notifications & Account Preferences",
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
        // Smart Live Score & Auto-Follow Notification Controls
        Card(
          modifier = Modifier.fillMaxWidth().testTag("settings_auto_live_card"),
          colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
          border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.45f)),
          shape = MaterialTheme.shapes.large,
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.PushPin, contentDescription = null, tint = colors.neonGreen)
                Text(
                  text = stringResource(id = R.string.auto_live_score_title),
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              if (activeTrackedMatches.isNotEmpty()) {
                LiveBadge("${activeTrackedMatches.size} ACTIVE")
              }
            }

            if (!canPostNotifications) {
              Surface(
                color = colors.error.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, colors.error.copy(alpha = 0.6f)),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = "Notifications are disabled. Grant permission to show live score updates.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                  )
                  Spacer(Modifier.width(8.dp))
                  Button(
                    onClick = onRequestNotificationPermission,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
                    modifier = Modifier.testTag("settings_enable_notifications_button"),
                  ) {
                    Text(stringResource(id = R.string.enable_notifications_cta), fontWeight = FontWeight.Bold)
                  }
                }
              }
            } else if (android.os.Build.VERSION.SDK_INT >= 36 && !canPostPromotedLiveUpdates) {
              Surface(
                color = colors.pitchBlack,
                border = BorderStroke(1.dp, colors.outlineVariant),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = "Android 16 Promoted Live Updates can be enabled in system notification settings.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                  )
                  TextButton(
                    onClick = onOpenPromotedNotificationSettings,
                    modifier = Modifier.testTag("settings_promoted_live_button"),
                  ) {
                    Text("Allow", color = colors.neonGreen)
                  }
                }
              }
            }

            SettingsToggleRow(
              label = stringResource(id = R.string.auto_live_master_label),
              checked = liveSettings.autoLiveScoreEnabled,
              enabled = true,
              testTag = "settings_auto_live_switch",
              onCheckedChange = onToggleAutoLiveScore,
            )
            SettingsToggleRow(
              label = "${stringResource(id = R.string.auto_live_teams_label)} (${liveSettings.followedTeams.size})",
              checked = liveSettings.autoFollowTeamsEnabled,
              enabled = liveSettings.autoLiveScoreEnabled,
              testTag = "settings_auto_team_switch",
              onCheckedChange = onToggleAutoFollowTeams,
            )
            SettingsToggleRow(
              label = "${stringResource(id = R.string.auto_live_tournaments_label)} (${liveSettings.followedTournaments.size})",
              checked = liveSettings.autoFollowTournamentsEnabled,
              enabled = liveSettings.autoLiveScoreEnabled,
              testTag = "settings_auto_tournament_switch",
              onCheckedChange = onToggleAutoFollowTournaments,
            )
            SettingsToggleRow(
              label = stringResource(id = R.string.manual_pin_alerts_label),
              checked = liveSettings.manualPinEnabled,
              enabled = true,
              testTag = "settings_manual_pin_switch",
              onCheckedChange = onToggleManualPin,
            )

            OutlinedButton(
              onClick = onOpenFollowing,
              border = BorderStroke(1.dp, colors.neonGreen),
              modifier = Modifier.fillMaxWidth().height(44.dp).testTag("settings_manage_following_button"),
            ) {
              Text("Manage Followed Teams & Tournaments", color = colors.neonGreen)
            }

            if (activeTrackedMatches.isNotEmpty()) {
              HorizontalDivider(color = colors.outlineVariant)
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Active Live Notifications (${activeTrackedMatches.size})",
                  style = MaterialTheme.typography.titleSmall,
                  color = colors.neonGreen,
                )
                TextButton(
                  onClick = onStopAllTrackedMatches,
                  modifier = Modifier.testTag("settings_stop_all_button"),
                ) {
                  Text(stringResource(id = R.string.stop_all_live_notifications), color = colors.warning)
                }
              }
              activeTrackedMatches.forEach { tracked ->
                Surface(
                  color = colors.pitchBlack,
                  border = BorderStroke(1.dp, colors.outlineVariant),
                  shape = MaterialTheme.shapes.medium,
                  modifier = Modifier.fillMaxWidth().testTag("settings_active_match_${tracked.matchId}"),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                      Text(
                        text = tracked.summary.titleLine,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                      Text(
                        text = tracked.summary.scoreLine,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.neonGreen,
                      )
                      Text(
                        text = tracked.matchedLabels.joinToString(" · "),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                      )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                      TextButton(
                        onClick = { onOpenMatchCentre(tracked.matchId) },
                        modifier = Modifier.testTag("settings_open_match_${tracked.matchId}"),
                      ) {
                        Text(stringResource(id = R.string.open_match_action), color = colors.neonGreen)
                      }
                      TextButton(
                        onClick = { onStopTrackedMatch(tracked.matchId) },
                        modifier = Modifier.testTag("settings_stop_match_${tracked.matchId}"),
                      ) {
                        Text(stringResource(id = R.string.stop_live_score_action), color = colors.warning)
                      }
                    }
                  }
                }
              }
            }
          }
        }

        // Match Alerts Card (Free for all WicketX users)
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
                  imageVector = Icons.Filled.NotificationsActive,
                  contentDescription = null,
                  tint = colors.neonGreen,
                )
                Text("Match Alerts", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
              }
              Text(
                text = "FREE",
                style = MaterialTheme.typography.labelMedium,
                color = colors.neonGreen,
                fontWeight = FontWeight.Bold,
              )
            }

            Text(
              text =
                if (dashboard.isGuest) {
                  "Live Score Pin & Auto-Follow work right away for all users. Sign in anytime to sync wicket & milestone alerts across devices."
                } else {
                  "All wicket, batter milestone, and powerplay momentum alerts are free for every WicketX user."
                },
              style = MaterialTheme.typography.bodySmall,
              color = colors.onSurfaceVariant,
            )

            SettingsToggleRow(
              label = "Every Wicket Alert",
              checked = dashboard.account.customAlertWickets,
              enabled = !dashboard.isGuest,
              onCheckedChange = {
                onUpdateCustomAlerts(it, dashboard.account.customAlertMilestones, dashboard.account.customAlertPowerplay)
              },
            )
            SettingsToggleRow(
              label = "50 / 100 Batter Milestones",
              checked = dashboard.account.customAlertMilestones,
              enabled = !dashboard.isGuest,
              onCheckedChange = {
                onUpdateCustomAlerts(dashboard.account.customAlertWickets, it, dashboard.account.customAlertPowerplay)
              },
            )
            SettingsToggleRow(
              label = "Powerplay & Death Over Momentum",
              checked = dashboard.account.customAlertPowerplay,
              enabled = !dashboard.isGuest,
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
                      isPinned -> "Match ID $activePinnedId is currently pinned"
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

        // App Updates Card
        val lastCheckedFormatted =
          remember(lastUpdateCheckAtMs) {
            if (lastUpdateCheckAtMs > 0L) {
              DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, Locale.getDefault())
                .format(Date(lastUpdateCheckAtMs))
            } else {
              "Not checked yet"
            }
          }
        Card(
          modifier = Modifier.fillMaxWidth().testTag("settings_app_updates_card"),
          colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
          border =
            BorderStroke(
              width = 1.dp,
              color =
                if (updateState is AppUpdateState.UpdateAvailable) colors.neonGreen.copy(alpha = 0.7f)
                else colors.outlineVariant,
            ),
          shape = MaterialTheme.shapes.large,
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.SystemUpdate, contentDescription = null, tint = colors.neonGreen)
                Text("App Updates", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
              }
              val statusBadgeText =
                when (updateState) {
                  AppUpdateState.Idle -> "v$appVersion"
                  AppUpdateState.Checking -> "CHECKING"
                  is AppUpdateState.UpToDate -> "UP TO DATE"
                  is AppUpdateState.UpdateAvailable -> "UPDATE v${updateState.latestVersion}"
                  is AppUpdateState.Error -> "RETRY"
                }
              val statusBadgeColor =
                when (updateState) {
                  is AppUpdateState.UpdateAvailable -> colors.neonGreen
                  is AppUpdateState.UpToDate -> colors.neonGreen
                  is AppUpdateState.Error -> colors.warning
                  else -> colors.onSurfaceVariant
                }
              Surface(
                color = statusBadgeColor.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, statusBadgeColor.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(999.dp),
              ) {
                Text(
                  text = statusBadgeText,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = statusBadgeColor,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp).testTag("settings_update_status_badge"),
                )
              }
            }

            Text(
              text = "Installed: v$appVersion (Build ${AppVersionInfo.currentVersionCode}) · Last checked: $lastCheckedFormatted",
              style = MaterialTheme.typography.bodySmall,
              color = colors.onSurfaceVariant,
            )

            when (updateState) {
              AppUpdateState.Idle -> {
                Text(
                  text = "Check for the newest WicketX release anytime or enable automatic checks at launch.",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.onSurfaceVariant,
                )
              }

              AppUpdateState.Checking -> {
                Text(
                  text = "Checking for the latest WicketX version...",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.neonGreen,
                )
              }

              is AppUpdateState.UpToDate -> {
                Text(
                  text = "You're running the latest release (v${updateState.currentVersion}) via ${updateState.sourceLabel}.",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.neonGreen,
                  modifier = Modifier.testTag("settings_update_uptodate_text"),
                )
              }

              is AppUpdateState.UpdateAvailable -> {
                Surface(
                  color = colors.pitchBlack,
                  border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.45f)),
                  shape = MaterialTheme.shapes.medium,
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Text(
                      text = updateState.releaseTitle,
                      style = MaterialTheme.typography.titleSmall,
                      color = colors.neonGreen,
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = updateState.releaseNotes,
                      style = MaterialTheme.typography.bodySmall,
                      color = colors.onSurfaceVariant,
                      maxLines = 5,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Button(
                      onClick = { onOpenUpdateUrl(updateState.downloadUrl ?: updateState.releaseUrl) },
                      colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
                      modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_download_update_button"),
                    ) {
                      Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                      Spacer(Modifier.width(8.dp))
                      Text(
                        text =
                          if (updateState.downloadUrl != null) "Download v${updateState.latestVersion}"
                          else "Update to v${updateState.latestVersion}",
                        fontWeight = FontWeight.Bold,
                      )
                    }
                  }
                }
              }

              is AppUpdateState.Error -> {
                Text(
                  text = updateState.message,
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.error,
                  modifier = Modifier.testTag("settings_update_error_text"),
                )
              }
            }

            SettingsToggleRow(
              label = "Auto-check for updates on launch",
              checked = autoCheckUpdatesOnLaunch,
              enabled = true,
              testTag = "settings_auto_update_switch",
              onCheckedChange = onToggleAutoCheckUpdates,
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Button(
                onClick = onCheckForUpdates,
                enabled = updateState !is AppUpdateState.Checking,
                colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
                modifier = Modifier.weight(1f).height(48.dp).testTag("settings_check_updates_button"),
              ) {
                if (updateState is AppUpdateState.Checking) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = colors.onNeonGreen,
                  )
                  Spacer(Modifier.width(8.dp))
                  Text("Checking...", fontWeight = FontWeight.Bold)
                } else {
                  Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("Check for Updates", fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
              }

              OutlinedButton(
                onClick = onOpenReleasesOrStore,
                border = BorderStroke(1.dp, colors.outline),
                modifier = Modifier.height(48.dp).testTag("settings_open_releases_button"),
              ) {
                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Releases", color = MaterialTheme.colorScheme.onSurface)
              }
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
  testTag: String? = null,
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
      modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier,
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
