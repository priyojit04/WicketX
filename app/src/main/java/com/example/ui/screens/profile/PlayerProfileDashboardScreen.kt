package com.example.ui.screens.profile

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.PlayerCareerAnalytics
import com.example.data.model.PlayerIdCodec
import com.example.data.model.PlayerProfileRecord
import com.example.ui.screens.HubScreenTopBar
import com.example.ui.theme.WicketXScoreTypography
import com.example.ui.viewmodel.WicketXUserDashboard

data class ProfileDashboardGridItem(
  val id: String,
  val title: String,
  val description: String,
  val icon: ImageVector,
  val section: ProfileDashboardSection?,
  val badgeText: String = "",
)

@Composable
fun PlayerProfileDashboardScreen(
  dashboard: WicketXUserDashboard,
  analytics: PlayerCareerAnalytics,
  isBusy: Boolean,
  openClaimPlayerIdRequest: Boolean = false,
  onConsumeClaimPlayerIdRequest: () -> Unit = {},
  openCreateTeammateRequest: Boolean = false,
  onConsumeCreateTeammateRequest: () -> Unit = {},
  openEditNameRequest: Boolean = false,
  onConsumeEditNameRequest: () -> Unit = {},
  onRequestSignIn: () -> Unit = {},
  onRequestCreateAccount: () -> Unit = {},
  onUpdatePlayerBio: (
    playerUniqueId: String,
    displayName: String,
    roleLabel: String,
    nationality: String,
    battingStyle: String,
    bowlingStyle: String,
    photoUrl: String,
  ) -> Unit,
  onClaimPlayerUniqueId: (String) -> Unit = {},
  onLookupPlayerById: (String, (Result<PlayerProfileRecord?>) -> Unit) -> Unit = { _, cb -> cb(Result.success(null)) },
  onCreateTeammatePlayerId: (String, String) -> Unit = { _, _ -> },
  onOpenSection: (ProfileDashboardSection) -> Unit,
  onOpenSubscription: () -> Unit,
  onOpenAdminPanel: (() -> Unit)? = null,
  onReplayOnboarding: () -> Unit = {},
  onSignOut: () -> Unit = {},
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val context = LocalContext.current
  val uid = dashboard.account.userId
  val ownProfile = dashboard.playerProfile
  val ownUniqueId =
    ownProfile?.playerUniqueId?.takeIf { it.isNotBlank() }
      ?: dashboard.account.playerUniqueId

  var showEditBioDialog by remember { mutableStateOf(false) }
  var showClaimDialog by remember { mutableStateOf(false) }
  var showCreateTeammateDialog by remember { mutableStateOf(false) }
  var showToolsExpanded by remember { mutableStateOf(false) }
  var lookupQuery by remember { mutableStateOf("") }
  var lookupResult by remember { mutableStateOf<PlayerProfileRecord?>(null) }
  var lookupMessage by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(openClaimPlayerIdRequest) {
    if (openClaimPlayerIdRequest && !dashboard.isGuest) {
      showClaimDialog = true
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
      showEditBioDialog = true
      onConsumeEditNameRequest()
    }
  }

  if (showEditBioDialog && !dashboard.isGuest && ownUniqueId.isNotBlank()) {
    EditPlayerBioDialog(
      initialName =
        ownProfile?.displayName?.takeIf { it.isNotBlank() }
          ?: dashboard.account.fullName,
      playerUniqueId = ownUniqueId,
      profile = ownProfile,
      isBusy = isBusy,
      onSave = { name, role, nat, bat, bowl, photo ->
        onUpdatePlayerBio(ownUniqueId, name, role, nat, bat, bowl, photo)
        showEditBioDialog = false
      },
      onDismiss = { showEditBioDialog = false },
    )
  }

  if (showClaimDialog) {
    var claimInput by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { showClaimDialog = false },
      containerColor = ProfileThemeTokens.CharcoalCard,
      title = { Text("Claim Player Unique ID", color = ProfileThemeTokens.WhiteText) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Link an unclaimed squad Player Unique ID (e.g. WX-XXXX) to your account.",
            style = MaterialTheme.typography.bodySmall,
            color = ProfileThemeTokens.MutedText,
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
              showClaimDialog = false
            }
          },
          enabled = !isBusy && PlayerIdCodec.isValid(claimInput),
          colors = ButtonDefaults.buttonColors(containerColor = ProfileThemeTokens.NeonLime, contentColor = ProfileThemeTokens.OnNeonLime),
          modifier = Modifier.testTag("confirm_claim_player_id_button"),
        ) {
          Text("Claim & Link")
        }
      },
      dismissButton = {
        TextButton(onClick = { showClaimDialog = false }) { Text("Cancel") }
      },
    )
  }

  if (showCreateTeammateDialog) {
    var teammateName by remember { mutableStateOf("") }
    var teammateRole by remember { mutableStateOf("All-Rounder") }
    AlertDialog(
      onDismissRequest = { showCreateTeammateDialog = false },
      containerColor = ProfileThemeTokens.CharcoalCard,
      title = { Text("Create Teammate Player ID", color = ProfileThemeTokens.WhiteText) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = teammateName,
            onValueChange = { teammateName = it },
            label = { Text("Teammate Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = teammateRole,
            onValueChange = { teammateRole = it },
            label = { Text("Role (Batter / Bowler / All-Rounder)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (teammateName.trim().length >= 2) {
              onCreateTeammatePlayerId(teammateName.trim(), teammateRole.trim().ifBlank { "All-Rounder" })
              showCreateTeammateDialog = false
            }
          },
          enabled = !isBusy && teammateName.trim().length >= 2,
          colors = ButtonDefaults.buttonColors(containerColor = ProfileThemeTokens.NeonLime, contentColor = ProfileThemeTokens.OnNeonLime),
        ) {
          Text("Generate ID")
        }
      },
      dismissButton = {
        TextButton(onClick = { showCreateTeammateDialog = false }) { Text("Cancel") }
      },
    )
  }

  val ownedTeamsCount = remember(dashboard.publicTeams, uid) { dashboard.publicTeams.count { it.ownerUserId == uid } }
  val ownedTournamentsCount = remember(dashboard.publicTournaments, uid) { dashboard.publicTournaments.count { it.organizerUid == uid } }
  val ownedClubsCount = remember(dashboard.publicClubs, uid) {
    dashboard.publicClubs.count { it.ownerUserId == uid || it.memberUserIds.contains(uid) }
  }

  val gridItems =
    remember(analytics, ownedTeamsCount, ownedTournamentsCount, ownedClubsCount, dashboard.statusSummary.badge) {
      listOf(
        ProfileDashboardGridItem(
          id = "overview",
          title = "Overview",
          description = "Summaries, form, yearly & awards",
          icon = Icons.Filled.Dashboard,
          section = ProfileDashboardSection.OVERVIEW,
          badgeText = "${analytics.achievements.count { it.unlocked }}/${analytics.achievements.size}",
        ),
        ProfileDashboardGridItem(
          id = "statistics",
          title = "Statistics",
          description = "Batting, bowling, fielding & splits",
          icon = Icons.Filled.QueryStats,
          section = ProfileDashboardSection.STATISTICS,
          badgeText = "${analytics.batting.matches} M",
        ),
        ProfileDashboardGridItem(
          id = "matches",
          title = "Matches",
          description = "Fixtures, results & scorecards",
          icon = Icons.Filled.SportsCricket,
          section = ProfileDashboardSection.MATCHES,
          badgeText = "${analytics.accessibleMatches.size}",
        ),
        ProfileDashboardGridItem(
          id = "team",
          title = "Team",
          description = "Created squads & roster members",
          icon = Icons.Filled.Groups,
          section = ProfileDashboardSection.TEAM,
          badgeText = "$ownedTeamsCount",
        ),
        ProfileDashboardGridItem(
          id = "tournament",
          title = "Tournament",
          description = "Leagues, formats & team entries",
          icon = Icons.Filled.EmojiEvents,
          section = ProfileDashboardSection.TOURNAMENT,
          badgeText = "$ownedTournamentsCount",
        ),
        ProfileDashboardGridItem(
          id = "club",
          title = "Club",
          description = "Clubs, ground details & members",
          icon = Icons.Filled.Shield,
          section = ProfileDashboardSection.CLUB,
          badgeText = "$ownedClubsCount",
        ),
        ProfileDashboardGridItem(
          id = "insight",
          title = "Insight",
          description = "Batting & bowling trend charts",
          icon = Icons.Filled.Insights,
          section = ProfileDashboardSection.INSIGHT,
          badgeText = "Charts",
        ),
        ProfileDashboardGridItem(
          id = "subscription",
          title = "Subscription",
          description = "Membership tier & demo plans",
          icon = Icons.Filled.WorkspacePremium,
          section = null,
          badgeText = dashboard.statusSummary.badge.label,
        ),
      )
    }

  Box(
    modifier = Modifier.fillMaxSize().background(ProfileThemeTokens.PitchSurface),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
      HubScreenTopBar(
        title = "Player Profile",
        subtitle = "WicketX Career Dashboard",
        onBack = onBack,
        backTestTag = "profile_dashboard_back_button",
      )

      LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("player_profile_dashboard_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        if (dashboard.isGuest) {
          item {
            Card(
              modifier = Modifier.fillMaxWidth().testTag("profile_guest_signin_card"),
              colors = CardDefaults.cardColors(containerColor = ProfileThemeTokens.CharcoalCard),
              border = BorderStroke(1.dp, ProfileThemeTokens.NeonLime.copy(alpha = 0.55f)),
              shape = RoundedCornerShape(18.dp),
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                  text = "Sign in to unlock your WicketX Player ID",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = ProfileThemeTokens.WhiteText,
                )
                Text(
                  text = "Create an account or log in to manage your career bio, teams, tournaments, clubs, and analytics.",
                  style = MaterialTheme.typography.bodySmall,
                  color = ProfileThemeTokens.MutedText,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  Button(
                    onClick = onRequestSignIn,
                    colors = ButtonDefaults.buttonColors(containerColor = ProfileThemeTokens.NeonLime, contentColor = ProfileThemeTokens.OnNeonLime),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("profile_guest_sign_in_button"),
                  ) { Text("Sign In", fontWeight = FontWeight.Bold) }
                  OutlinedButton(
                    onClick = onRequestCreateAccount,
                    border = BorderStroke(1.dp, ProfileThemeTokens.NeonLime),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("profile_guest_create_account_button"),
                  ) { Text("Create Account", color = ProfileThemeTokens.NeonLime) }
                }
              }
            }
          }
        }

        item {
          PlayerProfileHeaderCard(
            dashboard = dashboard,
            analytics = analytics,
            isBusy = isBusy,
            onEditBioClick = { showEditBioDialog = true },
            onShareProfile = { body -> sharePlayerProfileText(context, body) },
          )
        }

        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Player Hub",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = ProfileThemeTokens.WhiteText,
            )
            Text(
              text = "8 Modules",
              style = MaterialTheme.typography.labelMedium,
              color = ProfileThemeTokens.NeonLime,
            )
          }
        }

        // Strict 2-column dashboard grid containing 8 clickable cards
        val rows = gridItems.chunked(2)
        items(rows.size) { rowIndex ->
          val pair = rows[rowIndex]
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            pair.forEach { item ->
              ProfileGridCard(
                item = item,
                onClick = {
                  if (item.section != null) {
                    onOpenSection(item.section)
                  } else {
                    onOpenSubscription()
                  }
                },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }

        // Utility drawer for ID lookup, teammate IDs, claiming, admin & account actions
        item {
          Card(
            modifier = Modifier.fillMaxWidth().testTag("profile_tools_card"),
            colors = CardDefaults.cardColors(containerColor = ProfileThemeTokens.CharcoalCard),
            border = BorderStroke(1.dp, ProfileThemeTokens.CardStroke),
            shape = RoundedCornerShape(18.dp),
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { showToolsExpanded = !showToolsExpanded }
                    .padding(vertical = 4.dp)
                    .testTag("profile_tools_toggle"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Icon(Icons.Filled.Badge, contentDescription = null, tint = ProfileThemeTokens.NeonLime)
                  Column {
                    Text(
                      text = "Player ID Tools & Account",
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.SemiBold,
                      color = ProfileThemeTokens.WhiteText,
                    )
                    Text(
                      text = "Lookup IDs, claim squad ID, onboarding & sign out",
                      style = MaterialTheme.typography.bodySmall,
                      color = ProfileThemeTokens.MutedText,
                    )
                  }
                }
                Icon(
                  imageVector = if (showToolsExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                  contentDescription = if (showToolsExpanded) "Collapse tools" else "Expand tools",
                  tint = ProfileThemeTokens.NeonLime,
                )
              }

              AnimatedVisibility(visible = showToolsExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  HorizontalDivider(color = ProfileThemeTokens.CardStroke)

                  // Lookup Player by Unique ID
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    OutlinedTextField(
                      value = lookupQuery,
                      onValueChange = { lookupQuery = it.uppercase() },
                      label = { Text("Lookup Player ID") },
                      placeholder = { Text("WX-A1B2C3") },
                      singleLine = true,
                      modifier = Modifier.weight(1f).testTag("lookup_player_id_input"),
                    )
                    Button(
                      onClick = {
                        onLookupPlayerById(lookupQuery) { res ->
                          res.fold(
                            onSuccess = { p ->
                              lookupResult = p
                              lookupMessage = if (p == null) "No player found for $lookupQuery" else null
                            },
                            onFailure = { e ->
                              lookupResult = null
                              lookupMessage = e.localizedMessage ?: "Lookup failed"
                            },
                          )
                        }
                      },
                      enabled = !isBusy && lookupQuery.isNotBlank(),
                      colors = ButtonDefaults.buttonColors(containerColor = ProfileThemeTokens.NeonLime, contentColor = ProfileThemeTokens.OnNeonLime),
                      modifier = Modifier.height(52.dp).testTag("lookup_player_id_button"),
                    ) {
                      Icon(Icons.Filled.Search, contentDescription = "Lookup Player")
                    }
                  }

                  val found = lookupResult
                  if (found != null) {
                    Surface(
                      color = ProfileThemeTokens.PitchSurface,
                      shape = RoundedCornerShape(12.dp),
                      border = BorderStroke(1.dp, ProfileThemeTokens.NeonLime.copy(alpha = 0.4f)),
                      modifier = Modifier.fillMaxWidth(),
                    ) {
                      Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                          text = "${found.displayName} (${found.playerUniqueId})",
                          style = MaterialTheme.typography.titleSmall,
                          color = ProfileThemeTokens.NeonLime,
                        )
                        Text(
                          text = "${found.roleLabel} · ${found.totalRuns} Runs · ${found.wickets} Wkts · ${found.catches} Catches",
                          style = MaterialTheme.typography.bodySmall,
                          color = ProfileThemeTokens.MutedText,
                        )
                      }
                    }
                  }
                  if (lookupMessage != null) {
                    Text(lookupMessage.orEmpty(), style = MaterialTheme.typography.bodySmall, color = ProfileThemeTokens.MutedText)
                  }

                  if (!dashboard.isGuest) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                      OutlinedButton(
                        onClick = { showClaimDialog = true },
                        border = BorderStroke(1.dp, ProfileThemeTokens.CardStroke),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("claim_player_id_button"),
                      ) {
                        Icon(Icons.Filled.Link, contentDescription = null, tint = ProfileThemeTokens.NeonLime, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Claim ID", color = ProfileThemeTokens.WhiteText, maxLines = 1)
                      }
                      OutlinedButton(
                        onClick = { showCreateTeammateDialog = true },
                        border = BorderStroke(1.dp, ProfileThemeTokens.CardStroke),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("create_teammate_id_button"),
                      ) {
                        Icon(Icons.Filled.PersonAdd, contentDescription = null, tint = ProfileThemeTokens.NeonLime, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Teammate ID", color = ProfileThemeTokens.WhiteText, maxLines = 1)
                      }
                    }
                  }

                  if (dashboard.managedPlayerProfiles.size > 1) {
                    Text("Managed Squad IDs", style = MaterialTheme.typography.labelMedium, color = ProfileThemeTokens.MutedText)
                    dashboard.managedPlayerProfiles.take(5).forEach { managed ->
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                      ) {
                        Text(
                          text = managed.displayName,
                          style = MaterialTheme.typography.bodySmall,
                          color = ProfileThemeTokens.WhiteText,
                        )
                        Text(
                          text = managed.playerUniqueId,
                          style = WicketXScoreTypography.ScoreSm.copy(fontFamily = FontFamily.Monospace),
                          color = ProfileThemeTokens.NeonLime,
                        )
                      }
                    }
                  }

                  OutlinedButton(
                    onClick = onReplayOnboarding,
                    border = BorderStroke(1.dp, ProfileThemeTokens.CardStroke),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                  ) {
                    Icon(Icons.Filled.Replay, contentDescription = null, tint = ProfileThemeTokens.NeonLime, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Replay Welcome & Onboarding", color = ProfileThemeTokens.WhiteText)
                  }

                  if (dashboard.isAdmin && onOpenAdminPanel != null) {
                    OutlinedButton(
                      onClick = onOpenAdminPanel,
                      border = BorderStroke(1.dp, ProfileThemeTokens.NeonLime.copy(alpha = 0.5f)),
                      modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_moderation_panel"),
                    ) {
                      Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = ProfileThemeTokens.NeonLime, modifier = Modifier.size(16.dp))
                      Spacer(modifier = Modifier.width(8.dp))
                      Text("Open Admin Moderation Controls", color = ProfileThemeTokens.NeonLime)
                    }
                  }

                  if (!dashboard.isGuest) {
                    OutlinedButton(
                      onClick = onSignOut,
                      border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                      modifier = Modifier.fillMaxWidth().height(48.dp).testTag("profile_sign_out_button"),
                    ) {
                      Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                      Spacer(modifier = Modifier.width(8.dp))
                      Text("Sign Out", color = MaterialTheme.colorScheme.error)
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
}

@Composable
private fun ProfileGridCard(
  item: ProfileDashboardGridItem,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier =
      modifier
        .heightIn(min = 136.dp)
        .clickable(onClick = onClick)
        .testTag("profile_grid_card_${item.id}"),
    colors = CardDefaults.cardColors(containerColor = ProfileThemeTokens.CharcoalCard),
    border = BorderStroke(1.dp, ProfileThemeTokens.CardStroke),
    shape = RoundedCornerShape(18.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxSize().padding(14.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          color = ProfileThemeTokens.NeonLime.copy(alpha = 0.14f),
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, ProfileThemeTokens.NeonLime.copy(alpha = 0.35f)),
          modifier = Modifier.size(40.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = item.icon,
              contentDescription = item.title,
              tint = ProfileThemeTokens.NeonLime,
              modifier = Modifier.size(21.dp),
            )
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          if (item.badgeText.isNotBlank()) {
            Surface(
              color = ProfileThemeTokens.CharcoalElevated,
              shape = RoundedCornerShape(999.dp),
            ) {
              Text(
                text = item.badgeText,
                style = MaterialTheme.typography.labelSmall,
                color = ProfileThemeTokens.NeonLime,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }
          Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = "Open ${item.title}",
            tint = ProfileThemeTokens.MutedText,
            modifier = Modifier.size(20.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
          text = item.title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = ProfileThemeTokens.WhiteText,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = item.description,
          style = MaterialTheme.typography.bodySmall,
          color = ProfileThemeTokens.MutedText,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
