package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CricketMatch
import com.example.data.model.LocalMatchRecord
import com.example.data.model.NewsArticle
import com.example.data.model.TeamRecord
import com.example.data.model.TournamentRecord
import com.example.data.repository.CricketCatalogData
import com.example.notifications.CricketFollowCatalog
import com.example.ui.components.FollowToggleButton
import com.example.ui.components.LiveBadge
import com.example.ui.components.PinScoreButton
import com.example.ui.components.TeamCrestBadge
import com.example.ui.theme.WicketXScoreTypography
import com.example.ui.theme.WicketXThemeTokens
import com.example.ui.viewmodel.WicketXUserDashboard

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SeriesTabScreen(
  dashboard: WicketXUserDashboard,
  initialSeriesId: String?,
  isBusy: Boolean = false,
  openCreateTournamentRequest: Boolean = false,
  onConsumeCreateTournamentRequest: () -> Unit = {},
  openCreateTeamRequest: Boolean = false,
  onConsumeCreateTeamRequest: () -> Unit = {},
  pendingRegisterTournamentId: String? = null,
  onConsumePendingRegisterTournament: () -> Unit = {},
  onAttemptCreateTournament: () -> Unit = {},
  onAttemptCreateTeam: () -> Unit = {},
  onAttemptRegisterTeam: (String) -> Unit = {},
  onAttemptReportTournament: (TournamentRecord, () -> Unit) -> Unit = { _, openDialog -> openDialog() },
  onSubmitReport: (TournamentRecord, String) -> Unit = { _, _ -> },
  onCreateTournament: (name: String, formatTag: String, venue: String, summary: String, maxTeams: Int) -> Unit = { _, _, _, _, _ -> },
  onUpdateTournamentStatus: (tournamentId: String, status: String) -> Unit = { _, _ -> },
  onDeleteTournament: (tournamentId: String) -> Unit = {},
  onCreateTeam: (name: String, shortCode: String, city: String, captainName: String) -> Unit = { _, _, _, _ -> },
  onRegisterTeamInTournament: (tournamentId: String, team: TeamRecord) -> Unit = { _, _ -> },
  onPlayTournamentMatch: (tournamentName: String, tournamentId: String) -> Unit = { _, _ -> },
  onOpenMatchCentre: (CricketMatch) -> Unit = {},
  followedTeams: Set<String> = emptySet(),
  followedTournaments: Set<String> = emptySet(),
  onToggleFollowTeam: (String) -> Unit = {},
  onToggleFollowTournament: (String) -> Unit = {},
  onOpenTournamentDetails: (TournamentRecord) -> Unit = {},
) {
  val colors = WicketXThemeTokens.colors
  var selectedId by rememberSaveable(initialSeriesId) {
    mutableStateOf(initialSeriesId)
  }
  val activeTournament =
    dashboard.publicTournaments.firstOrNull { it.id == selectedId }
      ?: dashboard.publicTournaments.firstOrNull()

  var showCreateTournamentDialog by remember { mutableStateOf(false) }
  var showCreateTeamDialog by remember { mutableStateOf(false) }
  var registerTargetTournament by remember { mutableStateOf<TournamentRecord?>(null) }
  var reportTargetTournament by remember { mutableStateOf<TournamentRecord?>(null) }

  LaunchedEffect(openCreateTournamentRequest) {
    if (openCreateTournamentRequest && !dashboard.isGuest) {
      showCreateTournamentDialog = true
      onConsumeCreateTournamentRequest()
    }
  }

  LaunchedEffect(openCreateTeamRequest) {
    if (openCreateTeamRequest && !dashboard.isGuest) {
      showCreateTeamDialog = true
      onConsumeCreateTeamRequest()
    }
  }

  LaunchedEffect(pendingRegisterTournamentId, dashboard.publicTournaments) {
    val targetId = pendingRegisterTournamentId
    if (!targetId.isNullOrBlank() && !dashboard.isGuest) {
      val match = dashboard.publicTournaments.firstOrNull { it.id == targetId }
      if (match != null) {
        registerTargetTournament = match
      }
      onConsumePendingRegisterTournament()
    }
  }

  if (showCreateTournamentDialog) {
    var tName by remember { mutableStateOf("") }
    var tFormat by remember { mutableStateOf("T20") }
    var tVenue by remember { mutableStateOf("") }
    var tSummary by remember { mutableStateOf("") }
    var tMaxTeams by remember { mutableIntStateOf(8) }

    AlertDialog(
      onDismissRequest = { showCreateTournamentDialog = false },
      containerColor = colors.surfaceContainer,
      title = { Text("Create Public Tournament", color = MaterialTheme.colorScheme.onSurface) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = tName,
            onValueChange = { tName = it },
            label = { Text("Tournament Name") },
            placeholder = { Text("Dhaka Premier Club Cup") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("create_tournament_name_input"),
          )
          OutlinedTextField(
            value = tVenue,
            onValueChange = { tVenue = it },
            label = { Text("City / Ground") },
            placeholder = { Text("Mirpur Oval") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("create_tournament_venue_input"),
          )
          OutlinedTextField(
            value = tSummary,
            onValueChange = { tSummary = it },
            label = { Text("Tournament Notes (Optional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          Text("Format", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("T20", "T10", "ODI", "TEST").forEach { fmt ->
              FilterChip(
                selected = tFormat == fmt,
                onClick = { tFormat = fmt },
                label = { Text(fmt) },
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
          Text("Max Teams", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(4, 8, 12, 16).forEach { count ->
              FilterChip(
                selected = tMaxTeams == count,
                onClick = { tMaxTeams = count },
                label = { Text("$count Teams") },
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
            if (tName.trim().length >= 3) {
              onCreateTournament(tName.trim(), tFormat, tVenue.trim(), tSummary.trim(), tMaxTeams)
              showCreateTournamentDialog = false
            }
          },
          enabled = !isBusy && tName.trim().length >= 3,
          colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
          modifier = Modifier.testTag("confirm_create_tournament_button"),
        ) {
          Text("Publish")
        }
      },
      dismissButton = {
        TextButton(onClick = { showCreateTournamentDialog = false }) { Text("Cancel") }
      },
    )
  }

  if (showCreateTeamDialog) {
    var teamName by remember { mutableStateOf("") }
    var shortCode by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var captainName by remember { mutableStateOf(dashboard.account.fullName) }

    AlertDialog(
      onDismissRequest = { showCreateTeamDialog = false },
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
            modifier = Modifier.fillMaxWidth().testTag("create_team_name_input"),
          )
          OutlinedTextField(
            value = shortCode,
            onValueChange = { shortCode = it.uppercase().take(4) },
            label = { Text("Short Code (2-4 letters)") },
            placeholder = { Text("BTX") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("create_team_code_input"),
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
              showCreateTeamDialog = false
            }
          },
          enabled = !isBusy && teamName.trim().length >= 2,
          colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
          modifier = Modifier.testTag("confirm_create_team_button"),
        ) {
          Text("Create Team")
        }
      },
      dismissButton = {
        TextButton(onClick = { showCreateTeamDialog = false }) { Text("Cancel") }
      },
    )
  }

  val regTarget = registerTargetTournament
  if (regTarget != null) {
    val ownedTeams = dashboard.publicTeams.filter { dashboard.canManageTeam(it) }
    AlertDialog(
      onDismissRequest = { registerTargetTournament = null },
      containerColor = colors.surfaceContainer,
      title = { Text("Register Team in ${regTarget.name}", color = MaterialTheme.colorScheme.onSurface) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          if (ownedTeams.isEmpty()) {
            Text(
              text = "You have not created a team yet. Create your cricket team first, then register it into this tournament.",
              style = MaterialTheme.typography.bodySmall,
              color = colors.onSurfaceVariant,
            )
            Button(
              onClick = {
                registerTargetTournament = null
                showCreateTeamDialog = true
              },
              colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text("Create Team Now")
            }
          } else {
            ownedTeams.forEach { team ->
              val alreadyJoined = regTarget.registeredTeamIds.contains(team.id)
              Card(
                colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
                border = BorderStroke(1.dp, if (alreadyJoined) colors.neonGreen else colors.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(10.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text("${team.name} (${team.shortCode})", style = MaterialTheme.typography.titleSmall)
                    Text(team.city.ifBlank { "Club Side" }, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                  }
                  if (alreadyJoined) {
                    Text("Joined", style = MaterialTheme.typography.labelLarge, color = colors.neonGreen)
                  } else {
                    Button(
                      onClick = {
                        onRegisterTeamInTournament(regTarget.id, team)
                        registerTargetTournament = null
                      },
                      enabled = !isBusy,
                      colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
                    ) {
                      Text("Join")
                    }
                  }
                }
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { registerTargetTournament = null }) { Text("Close") }
      },
    )
  }

  val repTarget = reportTargetTournament
  if (repTarget != null) {
    var reason by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { reportTargetTournament = null },
      containerColor = colors.surfaceContainer,
      title = { Text("Report ${repTarget.name}", color = MaterialTheme.colorScheme.onSurface) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Flag inappropriate content or spam for administrator moderation.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
          )
          OutlinedTextField(
            value = reason,
            onValueChange = { reason = it },
            label = { Text("Reason") },
            placeholder = { Text("Duplicate or inappropriate tournament name") },
            modifier = Modifier.fillMaxWidth().testTag("report_reason_input"),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (reason.trim().length >= 4) {
              onSubmitReport(repTarget, reason.trim())
              reportTargetTournament = null
            }
          },
          enabled = !isBusy && reason.trim().length >= 4,
          colors = ButtonDefaults.buttonColors(containerColor = colors.warning, contentColor = colors.pitchBlack),
          modifier = Modifier.testTag("confirm_submit_report_button"),
        ) {
          Text("Submit Report")
        }
      },
      dismissButton = {
        TextButton(onClick = { reportTargetTournament = null }) { Text("Cancel") }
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
          .fillMaxSize()
          .testTag("series_tab_list"),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = colors.neonGreen)
              Text(
                text = "Global Tournaments (${dashboard.publicTournaments.size})",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("series_tournaments_heading"),
              )
            }
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Button(
              onClick = onAttemptCreateTournament,
              colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
              modifier = Modifier.weight(1f).height(48.dp).testTag("create_tournament_button"),
            ) {
              Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("Create Tournament", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
              onClick = onAttemptCreateTeam,
              border = BorderStroke(1.dp, colors.neonGreen),
              modifier = Modifier.weight(1f).height(48.dp).testTag("create_team_button"),
            ) {
              Icon(Icons.Filled.Groups, contentDescription = null, tint = colors.neonGreen, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("Create Team", color = colors.neonGreen)
            }
          }
        }
      }

      if (activeTournament != null) {
        item {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(dashboard.publicTournaments, key = { "chip_${it.id}" }) { tournament ->
              val selected = tournament.id == activeTournament.id
              FilterChip(
                selected = selected,
                onClick = { selectedId = tournament.id },
                label = { Text("${tournament.name} (${tournament.formatTag})", style = MaterialTheme.typography.labelLarge) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = colors.neonGreen,
                    selectedLabelColor = colors.onNeonGreen,
                    containerColor = colors.pitchBlack,
                    labelColor = colors.onSurfaceVariant,
                  ),
                border =
                  FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = colors.outlineVariant,
                    selectedBorderColor = colors.neonGreen,
                  ),
                modifier = Modifier.testTag("series_chip_${tournament.id}"),
              )
            }
          }
        }

        item {
          val tournamentMatches =
            remember(dashboard.publicMatches, activeTournament.id, activeTournament.name) {
              dashboard.publicMatches.filter { it.belongsToTournament(activeTournament) }.distinctBy { it.id }
            }
          Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
            border = BorderStroke(1.dp, colors.outlineVariant),
            shape = MaterialTheme.shapes.large,
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              val isActiveTournamentFollowed =
                CricketFollowCatalog.isTournamentFollowed(
                  tournamentId = activeTournament.id,
                  tournamentName = activeTournament.name,
                  followedTournaments = followedTournaments,
                  publicTournaments = dashboard.publicTournaments,
                )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = activeTournament.name,
                  style = MaterialTheme.typography.headlineMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.weight(1f),
                )
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  FollowToggleButton(
                    isFollowed = isActiveTournamentFollowed,
                    onClick = { onToggleFollowTournament(activeTournament.name.ifBlank { activeTournament.id }) },
                    testTag = "series_active_tournament_follow_button",
                  )
                  Surface(color = colors.primaryContainer, shape = RoundedCornerShape(6.dp)) {
                    Text(
                      text = activeTournament.formatTag,
                      style = MaterialTheme.typography.labelSmall,
                      color = colors.onPrimaryContainer,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                  }
                }
              }
              Text(
                text = activeTournament.seasonSummary.ifBlank {
                  "${activeTournament.venue.ifBlank { "Open Ground" }} · ${activeTournament.registeredTeamIds.size}/${activeTournament.maxTeams} Teams"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
              )
              Text(
                text = "${tournamentMatches.size} match(es) played · Status: ${activeTournament.status.uppercase()}",
                style = MaterialTheme.typography.labelLarge,
                color = colors.neonGreen,
              )
              if (tournamentMatches.isNotEmpty()) {
                HorizontalDivider(color = colors.outlineVariant)
                tournamentMatches.forEach { match ->
                  TournamentAssociatedMatchRow(
                    record = match,
                    onClick = { onOpenMatchCentre(match.toCricketMatch()) },
                    modifier = Modifier.testTag("series_active_match_${match.id}"),
                  )
                }
              }
              if (activeTournament.status != "suspended" && !activeTournament.moderated) {
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                  onClick = { onPlayTournamentMatch(activeTournament.name, activeTournament.id) },
                  colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
                  modifier = Modifier.fillMaxWidth().height(48.dp).testTag("series_play_tournament_button"),
                ) {
                  Icon(Icons.Filled.SportsCricket, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(8.dp))
                  Text(
                    text = stringResource(id = R.string.play_tournament_match),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
            }
          }
        }
      }

      if (dashboard.publicTournaments.isEmpty()) {
        item {
          Card(
            modifier = Modifier.fillMaxWidth().testTag("series_empty_tournaments_card"),
            colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
            border = BorderStroke(1.dp, colors.outlineVariant),
          ) {
            Column(
              modifier = Modifier.padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "0 public tournaments in the database",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "No tournaments exist yet. Tap Create Tournament to publish a cup visible to every WicketX user.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
              )
            }
          }
        }
      } else {
        items(dashboard.publicTournaments, key = { "pub_tourn_${it.id}" }) { tournament ->
          val canManage = dashboard.canManageTournament(tournament)
          val isSuspended = tournament.moderated || tournament.status == "suspended"
          Card(
            modifier = Modifier.fillMaxWidth().testTag("public_tournament_card_${tournament.id}"),
            colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
            border = BorderStroke(1.dp, if (isSuspended) colors.warning else colors.outlineVariant),
            shape = MaterialTheme.shapes.large,
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(tournament.name, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                  Text(
                    text = "${tournament.formatTag} · ${tournament.venue.ifBlank { "Open Ground" }} · Host: ${tournament.organizerName.ifBlank { "WicketX Member" }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                  )
                }
                Surface(
                  color = if (isSuspended) colors.warning.copy(alpha = 0.2f) else colors.primaryContainer,
                  shape = RoundedCornerShape(6.dp),
                ) {
                  Text(
                    text = tournament.status.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSuspended) colors.warning else colors.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  )
                }
              }

              if (tournament.seasonSummary.isNotBlank()) {
                Text(tournament.seasonSummary, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
              }

              Text(
                text = "Teams Registered: ${tournament.registeredTeamIds.size}/${tournament.maxTeams}" +
                  if (tournament.registeredTeamNames.isNotEmpty()) " (${tournament.registeredTeamNames.joinToString(", ")})" else "",
                style = MaterialTheme.typography.labelLarge,
                color = colors.neonGreen,
              )

              val isTournamentFollowed =
                CricketFollowCatalog.isTournamentFollowed(
                  tournamentId = tournament.id,
                  tournamentName = tournament.name,
                  followedTournaments = followedTournaments,
                  publicTournaments = dashboard.publicTournaments,
                )
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                FollowToggleButton(
                  isFollowed = isTournamentFollowed,
                  onClick = { onToggleFollowTournament(tournament.name.ifBlank { tournament.id }) },
                  testTag = "tournament_follow_button_${tournament.id}",
                )
                OutlinedButton(
                  onClick = { onOpenTournamentDetails(tournament) },
                  border = BorderStroke(1.dp, colors.outline),
                  modifier = Modifier.height(40.dp).testTag("series_view_tournament_${tournament.id}"),
                ) {
                  Text("Details", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelLarge)
                }
                if (!isSuspended) {
                  Button(
                    onClick = { onPlayTournamentMatch(tournament.name, tournament.id) },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
                    modifier = Modifier.height(40.dp),
                  ) {
                    Text("Score Match", style = MaterialTheme.typography.labelLarge)
                  }
                  OutlinedButton(
                    onClick = { onAttemptRegisterTeam(tournament.id) },
                    border = BorderStroke(1.dp, colors.neonGreen),
                    modifier = Modifier.height(40.dp).testTag("register_team_button_${tournament.id}"),
                  ) {
                    Text("Register Team", color = colors.neonGreen, style = MaterialTheme.typography.labelLarge)
                  }
                }
                if (canManage) {
                  val nextStatus = if (tournament.status == "open") "live" else "completed"
                  if (tournament.status != "completed" && !isSuspended) {
                    OutlinedButton(
                      onClick = { onUpdateTournamentStatus(tournament.id, nextStatus) },
                      border = BorderStroke(1.dp, colors.outline),
                      modifier = Modifier.height(40.dp),
                    ) {
                      Text(if (nextStatus == "live") "Go Live" else "Complete")
                    }
                  }
                  IconButton(
                    onClick = { onDeleteTournament(tournament.id) },
                    modifier = Modifier.size(40.dp),
                  ) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete tournament", tint = colors.onSurfaceVariant)
                  }
                } else {
                  TextButton(
                    onClick = {
                      onAttemptReportTournament(tournament) {
                        reportTargetTournament = tournament
                      }
                    },
                    modifier = Modifier.height(40.dp),
                  ) {
                    Icon(Icons.Filled.Flag, contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Report", color = colors.onSurfaceVariant)
                  }
                }
              }
            }
          }
        }
      }

      if (dashboard.publicTeams.isNotEmpty()) {
        item {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.Groups, contentDescription = null, tint = colors.neonGreen)
            Text(
              text = "Public Cricket Teams (${dashboard.publicTeams.size})",
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
        items(dashboard.publicTeams, key = { "pub_team_${it.id}" }) { team ->
          val isTeamFollowed =
            CricketFollowCatalog.isTeamRecordFollowed(
              team = team,
              followedTeams = followedTeams,
              publicTeams = dashboard.publicTeams,
            )
          Card(
            modifier = Modifier.fillMaxWidth().testTag("public_team_card_${team.id}"),
            colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
            border = BorderStroke(1.dp, if (isTeamFollowed) colors.neonGreen.copy(alpha = 0.65f) else colors.outlineVariant),
            shape = MaterialTheme.shapes.large,
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("${team.name} (${team.shortCode})", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(
                  text = "${team.city.ifBlank { "Club Side" }} · Captain: ${team.captainName.ifBlank { "TBA" }}",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.onSurfaceVariant,
                )
                Text(
                  text = "${team.tournamentIds.size} Cup(s)",
                  style = MaterialTheme.typography.labelSmall,
                  color = colors.neonGreen,
                )
              }
              Spacer(Modifier.width(8.dp))
              FollowToggleButton(
                isFollowed = isTeamFollowed,
                onClick = { onToggleFollowTeam(team.name.ifBlank { team.shortCode }) },
                testTag = "team_follow_button_${team.id}",
              )
            }
          }
        }
      }

      // Quick Auto-Live Follow Directory (Major Tournaments & Cricket Teams)
      item {
        Card(
          modifier = Modifier.fillMaxWidth().testTag("series_auto_follow_directory_card"),
          colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
          border = BorderStroke(1.dp, colors.outlineVariant),
          shape = MaterialTheme.shapes.large,
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
              text = "Auto-Live Follow: Tournaments",
              style = MaterialTheme.typography.titleMedium,
              color = colors.neonGreen,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              CricketFollowCatalog.popularTournaments.forEach { preset ->
                val isFollowed =
                  CricketFollowCatalog.isTournamentFollowed(
                    tournamentId = preset.id,
                    tournamentName = preset.displayName,
                    followedTournaments = followedTournaments,
                    publicTournaments = dashboard.publicTournaments,
                  )
                FilterChip(
                  selected = isFollowed,
                  onClick = { onToggleFollowTournament(preset.displayName) },
                  label = {
                    Text(if (isFollowed) "✓ ${preset.displayName}" else "+ ${preset.displayName}")
                  },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = colors.primaryContainer,
                      selectedLabelColor = colors.onPrimaryContainer,
                      containerColor = colors.pitchBlack,
                      labelColor = MaterialTheme.colorScheme.onSurface,
                    ),
                  border =
                    FilterChipDefaults.filterChipBorder(
                      enabled = true,
                      selected = isFollowed,
                      borderColor = colors.outlineVariant,
                      selectedBorderColor = colors.neonGreen,
                    ),
                  modifier = Modifier.testTag("series_follow_preset_tournament_${preset.id}"),
                )
              }
            }

            HorizontalDivider(color = colors.outlineVariant)
            Text(
              text = "Auto-Live Follow: Teams",
              style = MaterialTheme.typography.titleMedium,
              color = colors.neonGreen,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              CricketCatalogData.availableTeams.forEach { teamName ->
                val isFollowed =
                  CricketFollowCatalog.isTeamFollowed(
                    teamName = teamName,
                    followedTeams = followedTeams,
                    publicTeams = dashboard.publicTeams,
                  )
                FilterChip(
                  selected = isFollowed,
                  onClick = { onToggleFollowTeam(teamName) },
                  label = {
                    Text(if (isFollowed) "✓ $teamName" else "+ $teamName")
                  },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = colors.primaryContainer,
                      selectedLabelColor = colors.onPrimaryContainer,
                      containerColor = colors.pitchBlack,
                      labelColor = MaterialTheme.colorScheme.onSurface,
                    ),
                  border =
                    FilterChipDefaults.filterChipBorder(
                      enabled = true,
                      selected = isFollowed,
                      borderColor = colors.outlineVariant,
                      selectedBorderColor = colors.neonGreen,
                    ),
                  modifier = Modifier.testTag("series_follow_preset_team_$teamName"),
                )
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
fun TournamentDetailsScreen(
  tournament: TournamentRecord,
  dashboard: WicketXUserDashboard,
  onOpenMatchCentre: (CricketMatch) -> Unit,
  onTogglePin: (String) -> Unit = {},
  onPlayTournamentMatch: (String, String) -> Unit = { _, _ -> },
  onAttemptRegisterTeam: (String) -> Unit = {},
  onBack: () -> Unit,
  isTournamentFollowed: Boolean = false,
  pinnedMatchIds: Set<String> = emptySet(),
  onToggleFollowTournament: () -> Unit = {},
) {
  BackHandler(onBack = onBack)

  val colors = WicketXThemeTokens.colors
  val isSuspended = tournament.moderated || tournament.status == "suspended"
  val associatedMatches =
    remember(dashboard.publicMatches, tournament.id, tournament.name) {
      dashboard.publicMatches
        .filter { it.belongsToTournament(tournament) }
        .distinctBy { it.id }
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
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f),
          ) {
            IconButton(
              onClick = onBack,
              modifier = Modifier.size(48.dp).testTag("tournament_details_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(id = R.string.cd_back),
                tint = MaterialTheme.colorScheme.onSurface,
              )
            }
            Column {
              Text(
                text = stringResource(id = R.string.tournament_details_title),
                style = MaterialTheme.typography.labelMedium,
                color = colors.neonGreen,
              )
              Text(
                text = tournament.name,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("tournament_details_title_text"),
              )
            }
          }
          Spacer(modifier = Modifier.width(8.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Surface(color = colors.surfaceContainerHigh, shape = RoundedCornerShape(6.dp)) {
              Text(
                text = tournament.formatTag,
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
            Surface(
              color = if (isSuspended) colors.warning.copy(alpha = 0.2f) else colors.primaryContainer,
              shape = RoundedCornerShape(6.dp),
            ) {
              Text(
                text = tournament.status.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = if (isSuspended) colors.warning else colors.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
          }
        }
      }

      LazyColumn(
        modifier =
          Modifier
            .fillMaxSize()
            .testTag("tournament_details_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        item {
          Card(
            modifier = Modifier.fillMaxWidth().testTag("tournament_details_info_card"),
            colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
            border = BorderStroke(1.dp, if (isSuspended) colors.warning else colors.outlineVariant),
            shape = MaterialTheme.shapes.large,
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = colors.neonGreen)
                Text(
                  text = tournament.name,
                  style = MaterialTheme.typography.headlineMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }

              if (tournament.seasonSummary.isNotBlank()) {
                Text(
                  text = tournament.seasonSummary,
                  style = MaterialTheme.typography.bodyMedium,
                  color = colors.onSurfaceVariant,
                )
              }

              HorizontalDivider(color = colors.outlineVariant)

              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(Icons.Filled.Person, contentDescription = null, tint = colors.neonGreen, modifier = Modifier.size(16.dp))
                Text(
                  text = "Organizer: ${tournament.organizerName.ifBlank { "WicketX Member" }}",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }

              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = colors.neonGreen, modifier = Modifier.size(16.dp))
                Text(
                  text = "Venue: ${tournament.venue.ifBlank { "Open Ground" }}",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }

              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(Icons.Filled.Groups, contentDescription = null, tint = colors.neonGreen, modifier = Modifier.size(16.dp))
                Text(
                  text = "Teams Registered: ${tournament.registeredTeamIds.size}/${tournament.maxTeams}",
                  style = MaterialTheme.typography.bodyMedium,
                  color = colors.neonGreen,
                  fontWeight = FontWeight.SemiBold,
                )
              }

              if (tournament.registeredTeamNames.isNotEmpty()) {
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  tournament.registeredTeamNames.forEach { teamName ->
                    Surface(
                      color = colors.pitchBlack,
                      border = BorderStroke(1.dp, colors.outlineVariant),
                      shape = RoundedCornerShape(8.dp),
                    ) {
                      Text(
                        text = teamName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                      )
                    }
                  }
                }
              }

              HorizontalDivider(color = colors.outlineVariant)
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                FollowToggleButton(
                  isFollowed = isTournamentFollowed,
                  onClick = onToggleFollowTournament,
                  testTag = "tournament_details_follow_button",
                )
                if (!isSuspended) {
                  Button(
                    onClick = { onPlayTournamentMatch(tournament.name, tournament.id) },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
                    modifier = Modifier.height(48.dp).testTag("tournament_details_play_match_button"),
                  ) {
                    Icon(Icons.Filled.SportsCricket, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(id = R.string.play_tournament_match), fontWeight = FontWeight.Bold)
                  }
                  OutlinedButton(
                    onClick = { onAttemptRegisterTeam(tournament.id) },
                    border = BorderStroke(1.dp, colors.neonGreen),
                    modifier = Modifier.height(48.dp).testTag("tournament_details_register_team_button"),
                  ) {
                    Text("Register Team", color = colors.neonGreen, style = MaterialTheme.typography.labelLarge)
                  }
                }
              }
            }
          }
        }

        item {
          Text(
            text = "${stringResource(id = R.string.tournament_matches_heading)} (${associatedMatches.size})",
            style = MaterialTheme.typography.titleLarge,
            color = colors.neonGreen,
            modifier = Modifier.testTag("tournament_details_matches_heading"),
          )
        }

        if (associatedMatches.isEmpty()) {
          item {
            Card(
              modifier = Modifier.fillMaxWidth().testTag("tournament_details_empty_matches"),
              colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
              border = BorderStroke(1.dp, colors.outlineVariant),
              shape = MaterialTheme.shapes.large,
            ) {
              Text(
                text = "0 matches played in this tournament yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(16.dp),
              )
            }
          }
        } else {
          items(associatedMatches, key = { it.id }) { matchRecord ->
            val isPinned =
              pinnedMatchIds.contains(matchRecord.id) ||
                dashboard.account.pinnedMatchId == matchRecord.id ||
                dashboard.account.pinnedMatchId == "local:${matchRecord.id}"
            TournamentMatchDetailCard(
              record = matchRecord,
              isPinned = isPinned,
              onTogglePin = { onTogglePin(matchRecord.id) },
              onOpen = { onOpenMatchCentre(matchRecord.toCricketMatch()) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun TournamentAssociatedMatchRow(
  record: LocalMatchRecord,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = WicketXThemeTokens.colors
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .clickable(onClick = onClick)
        .padding(vertical = 6.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = record.matchTitle.ifBlank { "${record.teamAName} vs ${record.teamBName}" },
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = "${record.teamAName} ${record.teamARuns}/${record.teamAWickets} · ${record.teamBName} ${record.teamBRuns}/${record.teamBWickets}",
        style = MaterialTheme.typography.bodySmall,
        color = colors.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Spacer(modifier = Modifier.width(8.dp))
    if (record.status == "live") {
      LiveBadge("LIVE")
    } else {
      Text(
        text = record.status.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = if (record.status == "upcoming") colors.warning else colors.neonGreen,
      )
    }
  }
}

@Composable
private fun TournamentMatchDetailCard(
  record: LocalMatchRecord,
  isPinned: Boolean,
  onTogglePin: () -> Unit,
  onOpen: () -> Unit,
) {
  val colors = WicketXThemeTokens.colors
  val isLive = record.status == "live"
  Card(
    onClick = onOpen,
    modifier = Modifier.fillMaxWidth().testTag("tournament_match_card_${record.id}"),
    colors = CardDefaults.cardColors(containerColor = if (isLive) colors.surfaceContainer else colors.pitchBlack),
    border = BorderStroke(1.dp, if (isPinned) colors.neonGreen.copy(alpha = 0.7f) else colors.outlineVariant),
    shape = MaterialTheme.shapes.large,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = record.matchTitle.ifBlank { "${record.teamAName} vs ${record.teamBName}" },
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (record.venue.isNotBlank()) {
            Text(
              text = "${record.venue} · ${record.totalOvers} OV",
              style = MaterialTheme.typography.bodySmall,
              color = colors.onSurfaceVariant,
            )
          }
        }
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          if (isLive) {
            PinScoreButton(
              isPinned = isPinned,
              onClick = onTogglePin,
              testTag = "tournament_pin_match_${record.id}",
            )
            LiveBadge("LIVE")
          } else {
            val (badgeBg, badgeFg, badgeLabel) =
              when (record.status) {
                "upcoming" -> Triple(colors.surfaceContainerHigh, colors.warning, "UPCOMING")
                "abandoned" -> Triple(colors.error.copy(alpha = 0.2f), colors.liveDot, "ABANDONED")
                else -> Triple(colors.primaryContainer, colors.onPrimaryContainer, "COMPLETED")
              }
            Surface(color = badgeBg, shape = RoundedCornerShape(6.dp)) {
              Text(
                text = badgeLabel,
                style = MaterialTheme.typography.labelSmall,
                color = badgeFg,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = record.teamAName,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text =
            if (record.status == "upcoming") "Yet to bat"
            else "${record.teamARuns}/${record.teamAWickets} (${record.oversDisplay(record.teamABalls)})",
          style = WicketXScoreTypography.ScoreSm,
          color = if (isLive && record.battingTeamIndex == 1L) colors.neonGreen else MaterialTheme.colorScheme.onSurface,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = record.teamBName,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text =
            if (record.status == "upcoming" || (record.inningsNumber < 2L && record.teamBBalls == 0L && record.teamBRuns == 0L)) {
              "Yet to bat"
            } else {
              "${record.teamBRuns}/${record.teamBWickets} (${record.oversDisplay(record.teamBBalls)})"
            },
          style = WicketXScoreTypography.ScoreSm,
          color = if (isLive && record.battingTeamIndex == 2L) colors.neonGreen else MaterialTheme.colorScheme.onSurface,
        )
      }

      if (record.resultText.isNotBlank()) {
        Text(
          text = record.resultText,
          style = MaterialTheme.typography.bodySmall,
          color = if (record.status == "abandoned") colors.warning else colors.neonGreen,
        )
      }
    }
  }
}

@Composable
fun NewsTabScreen(onOpenArticle: (NewsArticle) -> Unit) {
  val colors = WicketXThemeTokens.colors
  var selectedCategory by remember { mutableStateOf("All") }
  val categories = listOf("All", "MATCH PREVIEW", "IPL UPDATES", "TEST CRICKET")
  val filtered =
    if (selectedCategory == "All") CricketCatalogData.newsArticles
    else CricketCatalogData.newsArticles.filter { it.categoryTag == selectedCategory }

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
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Text(
          text = "Cricket News & Pitch Reports",
          style = MaterialTheme.typography.headlineLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(categories) { cat ->
            val selected = selectedCategory == cat
            FilterChip(
              selected = selected,
              onClick = { selectedCategory = cat },
              label = { Text(cat, style = MaterialTheme.typography.labelLarge) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = colors.neonGreen,
                  selectedLabelColor = colors.onNeonGreen,
                  containerColor = colors.pitchBlack,
                  labelColor = colors.onSurfaceVariant,
                ),
              border =
                FilterChipDefaults.filterChipBorder(
                  enabled = true,
                  selected = selected,
                  borderColor = colors.outlineVariant,
                  selectedBorderColor = colors.neonGreen,
                ),
            )
          }
        }
      }
      items(filtered, key = { it.id }) { article ->
        NewsHeadlineCard(article = article, onClick = { onOpenArticle(article) })
      }
      item { Spacer(modifier = Modifier.height(8.dp)) }
    }
  }
}
