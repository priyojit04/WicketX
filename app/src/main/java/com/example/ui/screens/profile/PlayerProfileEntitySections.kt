package com.example.ui.screens.profile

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsCricket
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ClubRecord
import com.example.data.model.PlayerCareerAnalytics
import com.example.data.model.PlayerIdCodec
import com.example.data.model.TournamentRecord
import com.example.ui.screens.HubEmptyStateCard
import com.example.ui.screens.HubScreenTopBar
import com.example.ui.theme.WicketXScoreTypography
import com.example.ui.viewmodel.WicketXUserDashboard
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun formatTimestampLabel(seconds: Long?): String {
  if (seconds == null || seconds <= 0L) return "Recent"
  return SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(seconds * 1000L))
}

@Composable
fun PlayerProfileMatchesScreen(
  dashboard: WicketXUserDashboard,
  analytics: PlayerCareerAnalytics,
  onOpenMatchCentre: (String) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val uid = dashboard.account.userId
  val ownId = PlayerIdCodec.normalize(dashboard.playerProfile?.playerUniqueId ?: dashboard.account.playerUniqueId)
  var showOnlyMyInnings by remember { mutableStateOf(false) }

  val filteredMatches =
    remember(analytics.accessibleMatches, showOnlyMyInnings, ownId, uid) {
      if (!showOnlyMyInnings) {
        analytics.accessibleMatches
      } else {
        analytics.accessibleMatches.filter { match ->
          match.userId == uid ||
            (ownId.isNotBlank() && match.rosterPlayers.any { PlayerIdCodec.normalize(it.playerUniqueId) == ownId })
        }
      }
    }

  Box(
    modifier = Modifier.fillMaxSize().background(ProfileThemeTokens.PitchSurface),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
      HubScreenTopBar(
        title = "Matches",
        subtitle = "${filteredMatches.size} accessible match(es)",
        onBack = onBack,
        backTestTag = "profile_matches_back_button",
      )

      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilterChip(
          selected = !showOnlyMyInnings,
          onClick = { showOnlyMyInnings = false },
          label = { Text("All Accessible (${analytics.accessibleMatches.size})") },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = ProfileThemeTokens.NeonLime,
              selectedLabelColor = ProfileThemeTokens.OnNeonLime,
            ),
          modifier = Modifier.testTag("profile_matches_filter_all"),
        )
        FilterChip(
          selected = showOnlyMyInnings,
          onClick = { showOnlyMyInnings = true },
          label = { Text("My ID & Created") },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = ProfileThemeTokens.NeonLime,
              selectedLabelColor = ProfileThemeTokens.OnNeonLime,
            ),
          modifier = Modifier.testTag("profile_matches_filter_mine"),
        )
      }

      LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("profile_matches_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        if (filteredMatches.isEmpty()) {
          item {
            HubEmptyStateCard(
              icon = Icons.Filled.SportsCricket,
              title = "No accessible matches yet",
              description = "Matches you play with your Player ID or score on WicketX will appear here.",
            )
          }
        } else {
          items(filteredMatches, key = { it.id.ifBlank { it.matchTitle + it.teamAName } }) { match ->
            val playerSlots =
              if (ownId.isBlank()) emptyList()
              else match.rosterPlayers.filter { PlayerIdCodec.normalize(it.playerUniqueId) == ownId }
            val runs = playerSlots.sumOf { it.runs }
            val balls = playerSlots.sumOf { it.balls }
            val wickets = playerSlots.sumOf { it.wickets }
            val bowlingBalls = playerSlots.sumOf { it.bowlingBalls }
            val perfText =
              if (playerSlots.isNotEmpty()) {
                val batPart = if (balls > 0L || runs > 0L) "$runs ($balls)" else "DNB"
                val bowlPart = if (bowlingBalls > 0L || wickets > 0L) "$wickets wkts" else "—"
                "Your Stats: $batPart · Bowl: $bowlPart"
              } else if (match.userId == uid) {
                "Scored by you"
              } else {
                "Public fixture · Tap for scorecard"
              }

            Card(
              onClick = { onOpenMatchCentre(match.id) },
              modifier = Modifier.fillMaxWidth().testTag("profile_match_card_${match.id}"),
              colors = CardDefaults.cardColors(containerColor = ProfileThemeTokens.CharcoalCard),
              border = BorderStroke(1.dp, ProfileThemeTokens.CardStroke),
              shape = RoundedCornerShape(16.dp),
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = match.tournamentName.ifBlank { "Community Fixture" },
                    style = MaterialTheme.typography.labelMedium,
                    color = ProfileThemeTokens.NeonLime,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                  )
                  Text(
                    text = formatTimestampLabel((match.updatedAt ?: match.createdAt)?.seconds),
                    style = MaterialTheme.typography.labelSmall,
                    color = ProfileThemeTokens.MutedText,
                  )
                }

                Text(
                  text = "${match.teamAName.ifBlank { "Team A" }} vs ${match.teamBName.ifBlank { "Team B" }}",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = ProfileThemeTokens.WhiteText,
                )

                Text(
                  text = "${match.teamAName}: ${match.teamARuns}/${match.teamAWickets}  ·  ${match.teamBName}: ${match.teamBRuns}/${match.teamBWickets}",
                  style = WicketXScoreTypography.ScoreSm,
                  color = ProfileThemeTokens.WhiteText,
                )

                Text(
                  text = match.resultText.ifBlank { match.status.uppercase(Locale.US) },
                  style = MaterialTheme.typography.bodySmall,
                  color = ProfileThemeTokens.MutedText,
                )

                HorizontalDivider(color = ProfileThemeTokens.CardStroke)

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = perfText,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (playerSlots.isNotEmpty()) ProfileThemeTokens.NeonLime else ProfileThemeTokens.MutedText,
                    fontWeight = FontWeight.SemiBold,
                  )
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Match Details", style = MaterialTheme.typography.labelSmall, color = ProfileThemeTokens.NeonLime)
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Open match details", tint = ProfileThemeTokens.NeonLime, modifier = Modifier.size(18.dp))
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayerProfileTeamsScreen(
  dashboard: WicketXUserDashboard,
  isBusy: Boolean,
  onCreateTeam: (name: String, shortCode: String, city: String, captainName: String) -> Unit,
  onDeleteTeam: (String) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val uid = dashboard.account.userId
  val myTeams = remember(dashboard.publicTeams, uid) { dashboard.publicTeams.filter { it.ownerUserId == uid } }
  val playerById =
    remember(dashboard.publicPlayers) {
      dashboard.publicPlayers.associateBy { PlayerIdCodec.normalize(it.playerUniqueId) }
    }
  var showCreateDialog by remember { mutableStateOf(false) }

  if (showCreateDialog) {
    var name by remember { mutableStateOf("") }
    var shortCode by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var captain by remember(dashboard.account.fullName) { mutableStateOf(dashboard.account.fullName) }

    AlertDialog(
      onDismissRequest = { showCreateDialog = false },
      containerColor = ProfileThemeTokens.CharcoalCard,
      title = { Text("Add New Team", color = ProfileThemeTokens.WhiteText, fontWeight = FontWeight.Bold) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Team Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("profile_team_name_input"),
          )
          OutlinedTextField(
            value = shortCode,
            onValueChange = { shortCode = it.uppercase().take(5) },
            label = { Text("Short Code (e.g. RCB)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("profile_team_code_input"),
          )
          OutlinedTextField(
            value = city,
            onValueChange = { city = it },
            label = { Text("City / Home Ground") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("profile_team_city_input"),
          )
          OutlinedTextField(
            value = captain,
            onValueChange = { captain = it },
            label = { Text("Captain Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("profile_team_captain_input"),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (name.trim().length >= 2) {
              onCreateTeam(name.trim(), shortCode.trim(), city.trim(), captain.trim().ifBlank { "Captain" })
              showCreateDialog = false
            }
          },
          enabled = !isBusy && name.trim().length >= 2,
          colors = ButtonDefaults.buttonColors(containerColor = ProfileThemeTokens.NeonLime, contentColor = ProfileThemeTokens.OnNeonLime),
          modifier = Modifier.testTag("profile_team_submit_button"),
        ) { Text("Create Team", fontWeight = FontWeight.Bold) }
      },
      dismissButton = {
        TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
      },
    )
  }

  Box(
    modifier = Modifier.fillMaxSize().background(ProfileThemeTokens.PitchSurface),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
      HubScreenTopBar(
        title = "Team",
        subtitle = "${myTeams.size} team(s) created by you",
        onBack = onBack,
        backTestTag = "profile_teams_back_button",
      )

      LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("profile_teams_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          Button(
            onClick = { showCreateDialog = true },
            enabled = !isBusy && !dashboard.isGuest,
            colors = ButtonDefaults.buttonColors(containerColor = ProfileThemeTokens.NeonLime, contentColor = ProfileThemeTokens.OnNeonLime),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("profile_add_team_button"),
          ) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Add New Team", fontWeight = FontWeight.Bold)
          }
        }

        if (myTeams.isEmpty()) {
          item {
            HubEmptyStateCard(
              icon = Icons.Filled.Groups,
              title = "No teams created yet",
              description = "Tap Add New Team to register your cricket squad with WicketX.",
            )
          }
        } else {
          items(myTeams, key = { it.id.ifBlank { it.name } }) { team ->
            Card(
              modifier = Modifier.fillMaxWidth().testTag("profile_team_card_${team.id}"),
              colors = CardDefaults.cardColors(containerColor = ProfileThemeTokens.CharcoalCard),
              border = BorderStroke(1.dp, ProfileThemeTokens.CardStroke),
              shape = RoundedCornerShape(18.dp),
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Box(
                    contentAlignment = Alignment.Center,
                    modifier =
                      Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ProfileThemeTokens.NeonLime.copy(alpha = 0.16f)),
                  ) {
                    Text(
                      text = team.shortCode.ifBlank { "TM" },
                      style = WicketXScoreTypography.ScoreSm,
                      fontWeight = FontWeight.Bold,
                      color = ProfileThemeTokens.NeonLime,
                    )
                  }
                  Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(team.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ProfileThemeTokens.WhiteText)
                    Text(
                      text = "Captain: ${team.captainName.ifBlank { "N/A" }} · ${team.city.ifBlank { "Local" }}",
                      style = MaterialTheme.typography.bodySmall,
                      color = ProfileThemeTokens.MutedText,
                    )
                  }
                  IconButton(
                    onClick = { onDeleteTeam(team.id) },
                    enabled = !isBusy,
                    modifier = Modifier.size(48.dp),
                  ) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete team", tint = ProfileThemeTokens.MutedText)
                  }
                }

                HorizontalDivider(color = ProfileThemeTokens.CardStroke)

                Text(
                  text = "Team Members (${team.rosterPlayerIds.size.coerceAtLeast(1)}): ${team.tournamentIds.size} tournament(s) joined",
                  style = MaterialTheme.typography.labelMedium,
                  color = ProfileThemeTokens.NeonLime,
                )
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  if (team.rosterPlayerIds.isEmpty()) {
                    MemberBadgeChip("${team.captainName} (Captain)")
                  } else {
                    team.rosterPlayerIds.forEach { memberId ->
                      val resolved = playerById[PlayerIdCodec.normalize(memberId)]
                      val label = if (resolved != null) "${resolved.displayName} ($memberId)" else memberId
                      MemberBadgeChip(label)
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
private fun MemberBadgeChip(label: String) {
  Surface(
    color = ProfileThemeTokens.PitchSurface,
    shape = RoundedCornerShape(999.dp),
    border = BorderStroke(1.dp, ProfileThemeTokens.CardStroke),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = ProfileThemeTokens.WhiteText,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayerProfileTournamentsScreen(
  dashboard: WicketXUserDashboard,
  isBusy: Boolean,
  onCreateTournament: (
    name: String,
    formatTag: String,
    venue: String,
    summary: String,
    maxTeams: Int,
  ) -> Unit,
  onViewTournament: (TournamentRecord) -> Unit,
  onDeleteTournament: (String) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val uid = dashboard.account.userId
  val myTournaments = remember(dashboard.publicTournaments, uid) {
    dashboard.publicTournaments.filter { it.organizerUid == uid }
  }
  var showCreateDialog by remember { mutableStateOf(false) }

  if (showCreateDialog) {
    var name by remember { mutableStateOf("") }
    var formatTag by remember { mutableStateOf("T20") }
    var venue by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var maxTeamsText by remember { mutableStateOf("8") }

    AlertDialog(
      onDismissRequest = { showCreateDialog = false },
      containerColor = ProfileThemeTokens.CharcoalCard,
      title = { Text("Create New Tournament", color = ProfileThemeTokens.WhiteText, fontWeight = FontWeight.Bold) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Tournament Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("profile_tournament_name_input"),
          )
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("T20", "T10", "ODI", "TEST").forEach { fmt ->
              FilterChip(
                selected = formatTag == fmt,
                onClick = { formatTag = fmt },
                label = { Text(fmt) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ProfileThemeTokens.NeonLime,
                    selectedLabelColor = ProfileThemeTokens.OnNeonLime,
                  ),
              )
            }
          }
          OutlinedTextField(
            value = venue,
            onValueChange = { venue = it },
            label = { Text("Venue") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("profile_tournament_venue_input"),
          )
          OutlinedTextField(
            value = maxTeamsText,
            onValueChange = { maxTeamsText = it.filter { ch -> ch.isDigit() }.take(2) },
            label = { Text("Max Teams (2-32)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = summary,
            onValueChange = { summary = it },
            label = { Text("Season Summary") },
            modifier = Modifier.fillMaxWidth(),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (name.trim().length >= 2) {
              onCreateTournament(
                name.trim(),
                formatTag,
                venue.trim().ifBlank { "Local Cricket Ground" },
                summary.trim(),
                (maxTeamsText.toIntOrNull() ?: 8).coerceIn(2, 32),
              )
              showCreateDialog = false
            }
          },
          enabled = !isBusy && name.trim().length >= 2,
          colors = ButtonDefaults.buttonColors(containerColor = ProfileThemeTokens.NeonLime, contentColor = ProfileThemeTokens.OnNeonLime),
          modifier = Modifier.testTag("profile_tournament_submit_button"),
        ) { Text("Publish", fontWeight = FontWeight.Bold) }
      },
      dismissButton = {
        TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
      },
    )
  }

  Box(
    modifier = Modifier.fillMaxSize().background(ProfileThemeTokens.PitchSurface),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
      HubScreenTopBar(
        title = "Tournament",
        subtitle = "${myTournaments.size} tournament(s) created by you",
        onBack = onBack,
        backTestTag = "profile_tournaments_back_button",
      )

      LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("profile_tournaments_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          Button(
            onClick = { showCreateDialog = true },
            enabled = !isBusy && !dashboard.isGuest,
            colors = ButtonDefaults.buttonColors(containerColor = ProfileThemeTokens.NeonLime, contentColor = ProfileThemeTokens.OnNeonLime),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("profile_create_tournament_button"),
          ) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Create New Tournament", fontWeight = FontWeight.Bold)
          }
        }

        if (myTournaments.isEmpty()) {
          item {
            HubEmptyStateCard(
              icon = Icons.Filled.EmojiEvents,
              title = "No tournaments organized yet",
              description = "Tap Create New Tournament to host a league or knockout cup.",
            )
          }
        } else {
          items(myTournaments, key = { it.id.ifBlank { it.name } }) { tournament ->
            Card(
              onClick = { onViewTournament(tournament) },
              modifier = Modifier.fillMaxWidth().testTag("profile_tournament_card_${tournament.id}"),
              colors = CardDefaults.cardColors(containerColor = ProfileThemeTokens.CharcoalCard),
              border = BorderStroke(1.dp, ProfileThemeTokens.CardStroke),
              shape = RoundedCornerShape(18.dp),
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Surface(
                    color = ProfileThemeTokens.NeonLime.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.size(48.dp),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Icon(Icons.Filled.EmojiEvents, contentDescription = tournament.name, tint = ProfileThemeTokens.NeonLime)
                    }
                  }
                  Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(tournament.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ProfileThemeTokens.WhiteText)
                    Text(
                      text = "${tournament.formatTag} · ${tournament.venue.ifBlank { "Venue TBD" }} · ${formatTimestampLabel(tournament.createdAt?.seconds)}",
                      style = MaterialTheme.typography.labelSmall,
                      color = ProfileThemeTokens.MutedText,
                    )
                  }
                  Surface(
                    color = ProfileThemeTokens.NeonLime.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(999.dp),
                  ) {
                    Text(
                      text = tournament.status.uppercase(Locale.US),
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                      color = ProfileThemeTokens.NeonLime,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                  }
                }

                HorizontalDivider(color = ProfileThemeTokens.CardStroke)

                Text(
                  text = "Participating Teams (${tournament.registeredTeamNames.size}/${tournament.maxTeams})",
                  style = MaterialTheme.typography.labelMedium,
                  color = ProfileThemeTokens.WhiteText,
                )
                if (tournament.registeredTeamNames.isNotEmpty()) {
                  FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    tournament.registeredTeamNames.forEach { teamName ->
                      MemberBadgeChip(teamName)
                    }
                  }
                } else {
                  Text("Open for team registrations", style = MaterialTheme.typography.bodySmall, color = ProfileThemeTokens.MutedText)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                  TextButton(onClick = { onViewTournament(tournament) }) {
                    Text("View Tournament", color = ProfileThemeTokens.NeonLime)
                  }
                  IconButton(onClick = { onDeleteTournament(tournament.id) }, enabled = !isBusy, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete tournament", tint = ProfileThemeTokens.MutedText)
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
fun PlayerProfileClubsScreen(
  dashboard: WicketXUserDashboard,
  isBusy: Boolean,
  onAddClub: () -> Unit,
  onDeleteClub: (String) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val uid = dashboard.account.userId
  val myClubs =
    remember(dashboard.publicClubs, uid) {
      dashboard.publicClubs.filter { it.ownerUserId == uid || it.memberUserIds.contains(uid) }
    }

  Box(
    modifier = Modifier.fillMaxSize().background(ProfileThemeTokens.PitchSurface),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
      HubScreenTopBar(
        title = "Club",
        subtitle = "${myClubs.size} club(s) created or joined",
        onBack = onBack,
        backTestTag = "profile_clubs_back_button",
      )

      LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("profile_clubs_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          Button(
            onClick = onAddClub,
            enabled = !isBusy && !dashboard.isGuest,
            colors = ButtonDefaults.buttonColors(containerColor = ProfileThemeTokens.NeonLime, contentColor = ProfileThemeTokens.OnNeonLime),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("profile_add_club_button"),
          ) {
            Icon(Icons.Filled.AddBusiness, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Add New Club", fontWeight = FontWeight.Bold)
          }
        }

        if (myClubs.isEmpty()) {
          item {
            HubEmptyStateCard(
              icon = Icons.Filled.Shield,
              title = "No clubs created yet",
              description = "Tap Add New Club to register your cricket academy or community club.",
            )
          }
        } else {
          items(myClubs, key = { it.id.ifBlank { it.name } }) { club ->
            val associatedTeams =
              remember(dashboard.publicTeams, club) {
                dashboard.publicTeams.filter { team ->
                  team.ownerUserId == club.ownerUserId ||
                    (club.city.isNotBlank() && team.city.equals(club.city, ignoreCase = true))
                }
              }
            ClubProfileCard(
              club = club,
              associatedTeamNames = associatedTeams.map { it.name },
              isOwner = club.ownerUserId == uid,
              isBusy = isBusy,
              onDelete = { onDeleteClub(club.id) },
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ClubProfileCard(
  club: ClubRecord,
  associatedTeamNames: List<String>,
  isOwner: Boolean,
  isBusy: Boolean,
  onDelete: () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth().testTag("profile_club_card_${club.id}"),
    colors = CardDefaults.cardColors(containerColor = ProfileThemeTokens.CharcoalCard),
    border = BorderStroke(1.dp, ProfileThemeTokens.CardStroke),
    shape = RoundedCornerShape(18.dp),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier
              .size(48.dp)
              .clip(CircleShape)
              .background(ProfileThemeTokens.NeonLime.copy(alpha = 0.16f)),
        ) {
          Text(
            text = club.shortCode.ifBlank { "CLB" },
            style = WicketXScoreTypography.ScoreSm,
            fontWeight = FontWeight.Bold,
            color = ProfileThemeTokens.NeonLime,
          )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(club.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ProfileThemeTokens.WhiteText)
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = ProfileThemeTokens.MutedText, modifier = Modifier.size(14.dp))
            Text(
              text = "${club.category} · ${club.city.ifBlank { "City TBD" }} · ${club.homeGround.ifBlank { "Home Ground TBD" }}",
              style = MaterialTheme.typography.labelSmall,
              color = ProfileThemeTokens.MutedText,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        if (isOwner) {
          IconButton(onClick = onDelete, enabled = !isBusy, modifier = Modifier.size(48.dp)) {
            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete club", tint = ProfileThemeTokens.MutedText)
          }
        }
      }

      if (club.description.isNotBlank()) {
        Text(club.description, style = MaterialTheme.typography.bodySmall, color = ProfileThemeTokens.WhiteText)
      }

      HorizontalDivider(color = ProfileThemeTokens.CardStroke)

      Text(
        text = "Members: ${club.memberUserIds.size} · Lead: ${club.ownerName.ifBlank { "Owner" }}",
        style = MaterialTheme.typography.labelMedium,
        color = ProfileThemeTokens.NeonLime,
      )

      if (associatedTeamNames.isNotEmpty()) {
        Text("Associated Teams", style = MaterialTheme.typography.labelSmall, color = ProfileThemeTokens.MutedText)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          associatedTeamNames.forEach { teamName -> MemberBadgeChip(teamName) }
        }
      }
    }
  }
}
