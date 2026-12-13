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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsScore
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.LocalMatchRecord
import com.example.data.model.MatchPlayerSlot
import com.example.data.model.PlayerIdCodec
import com.example.data.model.PlayerProfileRecord
import com.example.ui.components.BallOutcomeChip
import com.example.ui.components.LiveBadge
import com.example.ui.components.PinScoreButton
import com.example.ui.theme.WicketXScoreTypography
import com.example.ui.theme.WicketXThemeTokens
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LocalMatchScorerScreen(
  localMatches: List<LocalMatchRecord>,
  initialMatchId: String?,
  initialTournamentName: String? = null,
  initialTournamentId: String? = null,
  pinnedMatchId: String,
  userPlayerProfile: PlayerProfileRecord? = null,
  isBusy: Boolean,
  onTogglePin: (String) -> Unit,
  onLookupPlayerById: (String, (Result<PlayerProfileRecord?>) -> Unit) -> Unit = { _, cb -> cb(Result.success(null)) },
  onCreateMatch: (
    title: String,
    tournamentName: String,
    tournamentId: String,
    venue: String,
    overs: Int,
    teamA: String,
    teamB: String,
    rosterPlayers: List<MatchPlayerSlot>,
    initialStatus: String,
  ) -> Unit,
  onAddPlayerSlot: (LocalMatchRecord, MatchPlayerSlot) -> Unit = { _, _ -> },
  onRemovePlayerSlot: (LocalMatchRecord, String) -> Unit = { _, _ -> },
  onRecordBall: (LocalMatchRecord, String, String?, String?) -> Unit,
  onSwitchInnings: (LocalMatchRecord) -> Unit,
  onFinishMatch: (LocalMatchRecord) -> Unit,
  onStartUpcomingMatch: (LocalMatchRecord) -> Unit = {},
  onAbandonMatch: (LocalMatchRecord, String) -> Unit = { _, _ -> },
  onBack: () -> Unit,
  pinnedMatchIds: Set<String> = emptySet(),
) {
  BackHandler(onBack = onBack)

  val colors = WicketXThemeTokens.colors
  var selectedMatchId by rememberSaveable(initialMatchId) {
    mutableStateOf(initialMatchId)
  }
  LaunchedEffect(localMatches) {
    if (selectedMatchId == null && localMatches.isNotEmpty()) {
      selectedMatchId = localMatches.first().id
    }
  }
  val activeRecord = localMatches.firstOrNull { it.id == selectedMatchId } ?: localMatches.firstOrNull()
  var showCreateForm by rememberSaveable(initialTournamentName) {
    mutableStateOf(initialTournamentName != null)
  }
  LaunchedEffect(activeRecord, initialTournamentName) {
    if (activeRecord == null && initialTournamentName == null) {
      showCreateForm = true
    }
  }

  var tournamentInput by remember(initialTournamentName) {
    mutableStateOf(initialTournamentName?.takeIf { it.isNotBlank() } ?: "")
  }
  var teamAInput by remember { mutableStateOf("Metro Titans") }
  var teamBInput by remember { mutableStateOf("Strikers") }
  var venueInput by remember { mutableStateOf("Oval Ground 2") }
  var oversInput by remember { mutableStateOf("20") }
  var initialStatus by remember { mutableStateOf("live") }
  var draftRoster by remember { mutableStateOf<List<MatchPlayerSlot>>(emptyList()) }

  var selectedStrikerSlotId by remember(activeRecord?.id, activeRecord?.battingTeamIndex) {
    mutableStateOf<String?>(null)
  }
  var selectedBowlerSlotId by remember(activeRecord?.id, activeRecord?.battingTeamIndex) {
    mutableStateOf<String?>(null)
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
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(
              onClick = onBack,
              modifier = Modifier.size(44.dp).testTag("scorer_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(id = R.string.cd_back),
                tint = MaterialTheme.colorScheme.onSurface,
              )
            }
            Column {
              Text(
                text = "Tournament & Club Scorer",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "ID-linked players save stats · Guests do not",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
              )
            }
          }
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            if (activeRecord != null && !showCreateForm && activeRecord.status == "live") {
              val localPinKey = "local:${activeRecord.id}"
              PinScoreButton(
                isPinned = pinnedMatchIds.contains(activeRecord.id) || pinnedMatchId == localPinKey || pinnedMatchId == activeRecord.id,
                onClick = { onTogglePin(activeRecord.id) },
                testTag = "scorer_pin_button",
                labelOverride =
                  if (pinnedMatchIds.contains(activeRecord.id) || pinnedMatchId == localPinKey || pinnedMatchId == activeRecord.id) {
                    stringResource(id = R.string.pinned_to_notifications_cta)
                  } else {
                    stringResource(id = R.string.pin_live_score_cta)
                  },
              )
            }
            OutlinedButton(
              onClick = { showCreateForm = !showCreateForm },
              border = BorderStroke(1.dp, colors.neonGreen),
              shape = MaterialTheme.shapes.small,
              modifier = Modifier.testTag("scorer_toggle_new_button"),
            ) {
              Icon(Icons.Filled.Add, contentDescription = null, tint = colors.neonGreen, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text(if (showCreateForm && activeRecord != null) "Scoreboard" else "New Match", color = colors.neonGreen)
            }
          }
        }
      }

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        if (showCreateForm || activeRecord == null) {
          item {
            Card(
              modifier = Modifier.fillMaxWidth(),
              colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
              border = BorderStroke(1.dp, colors.outlineVariant),
              shape = MaterialTheme.shapes.large,
            ) {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Text(
                  text = "Start Tournament / Club Match",
                  style = MaterialTheme.typography.headlineMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                OutlinedTextField(
                  value = tournamentInput,
                  onValueChange = { tournamentInput = it },
                  label = { Text("Tournament Name (Optional)") },
                  placeholder = { Text("Leave blank for independent match") },
                  singleLine = true,
                  modifier = Modifier.fillMaxWidth().testTag("scorer_tournament_input"),
                )
                OutlinedTextField(
                  value = teamAInput,
                  onValueChange = { teamAInput = it },
                  label = { Text("Batting First Team") },
                  singleLine = true,
                  modifier = Modifier.fillMaxWidth().testTag("scorer_team_a_input"),
                )
                OutlinedTextField(
                  value = teamBInput,
                  onValueChange = { teamBInput = it },
                  label = { Text("Bowling First Team") },
                  singleLine = true,
                  modifier = Modifier.fillMaxWidth().testTag("scorer_team_b_input"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                  OutlinedTextField(
                    value = venueInput,
                    onValueChange = { venueInput = it },
                    label = { Text("Ground / Venue") },
                    singleLine = true,
                    modifier = Modifier.weight(1.4f),
                  )
                  OutlinedTextField(
                    value = oversInput,
                    onValueChange = { oversInput = it.filter { ch -> ch.isDigit() }.take(2) },
                    label = { Text("Overs") },
                    singleLine = true,
                    modifier = Modifier.weight(0.6f),
                  )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Text(
                    text = "Match Status",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurfaceVariant,
                  )
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                      selected = initialStatus == "live",
                      onClick = { initialStatus = "live" },
                      label = { Text("Start Live") },
                      colors =
                        FilterChipDefaults.filterChipColors(
                          selectedContainerColor = colors.neonGreen,
                          selectedLabelColor = colors.onNeonGreen,
                          containerColor = colors.surfaceContainer,
                          labelColor = colors.onSurfaceVariant,
                        ),
                      modifier = Modifier.testTag("scorer_initial_status_live"),
                    )
                    FilterChip(
                      selected = initialStatus == "upcoming",
                      onClick = { initialStatus = "upcoming" },
                      label = { Text("Schedule Upcoming") },
                      colors =
                        FilterChipDefaults.filterChipColors(
                          selectedContainerColor = colors.warning,
                          selectedLabelColor = colors.pitchBlack,
                          containerColor = colors.surfaceContainer,
                          labelColor = colors.onSurfaceVariant,
                        ),
                      modifier = Modifier.testTag("scorer_initial_status_upcoming"),
                    )
                  }
                }

                HorizontalDivider(color = colors.outlineVariant)

                RosterAddSection(
                  teamAName = teamAInput.trim().ifEmpty { "Team A" },
                  teamBName = teamBInput.trim().ifEmpty { "Team B" },
                  existingRoster = draftRoster,
                  userPlayerProfile = userPlayerProfile,
                  isBusy = isBusy,
                  onLookupPlayerById = onLookupPlayerById,
                  onAddSlot = { slot ->
                    draftRoster = (draftRoster + slot).take(22)
                  },
                )

                if (draftRoster.isNotEmpty()) {
                  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                      text = "Match Squad (${draftRoster.size} players)",
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    draftRoster.forEach { slot ->
                      RosterPlayerRow(
                        slot = slot,
                        teamName = if (slot.teamSide == 1L) teamAInput.trim().ifEmpty { "Team A" } else teamBInput.trim().ifEmpty { "Team B" },
                        canRemove = true,
                        onRemove = { draftRoster = draftRoster.filterNot { it.slotId == slot.slotId } },
                      )
                    }
                  }
                }

                Button(
                  onClick = {
                    val overs = (oversInput.toIntOrNull() ?: 20).coerceIn(1, 50)
                    val tA = teamAInput.trim().ifEmpty { "Metro Titans" }
                    val tB = teamBInput.trim().ifEmpty { "Strikers" }
                    val v = venueInput.trim().ifEmpty { "Oval Ground 2" }
                    val tourney = tournamentInput.trim()
                    val resolvedTournamentId =
                      if (tourney.isNotEmpty() && tourney.equals(initialTournamentName.orEmpty().trim(), ignoreCase = true)) {
                        initialTournamentId.orEmpty()
                      } else {
                        ""
                      }
                    onCreateMatch("$tA vs $tB", tourney, resolvedTournamentId, v, overs, tA, tB, draftRoster, initialStatus)
                    draftRoster = emptyList()
                    initialStatus = "live"
                    showCreateForm = false
                  },
                  enabled = !isBusy,
                  colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
                  modifier = Modifier.fillMaxWidth().height(48.dp).testTag("start_scoring_button"),
                ) {
                  Icon(Icons.Filled.SportsScore, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(8.dp))
                  Text(
                    text = if (initialStatus == "upcoming") "Schedule Upcoming Match" else "Begin Live Scoring",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
            }
          }
        } else {
          val battingTeamSide = activeRecord.battingTeamIndex
          val bowlingTeamSide = if (battingTeamSide == 1L) 2L else 1L
          val battingPool =
            activeRecord.rosterPlayers.filter { it.teamSide == battingTeamSide }
              .ifEmpty { activeRecord.rosterPlayers }
          val bowlingPool =
            activeRecord.rosterPlayers.filter { it.teamSide == bowlingTeamSide }
              .ifEmpty { activeRecord.rosterPlayers }

          val effectiveStrikerId =
            selectedStrikerSlotId?.takeIf { id -> activeRecord.rosterPlayers.any { it.slotId == id } }
              ?: battingPool.firstOrNull()?.slotId
          val effectiveBowlerId =
            selectedBowlerSlotId?.takeIf { id -> activeRecord.rosterPlayers.any { it.slotId == id } }
              ?: bowlingPool.firstOrNull { it.slotId != effectiveStrikerId }?.slotId
              ?: bowlingPool.firstOrNull()?.slotId

          item {
            val isFirstInnings = activeRecord.battingTeamIndex == 1L
            val battingName = if (isFirstInnings) activeRecord.teamAName else activeRecord.teamBName
            val battingRuns = if (isFirstInnings) activeRecord.teamARuns else activeRecord.teamBRuns
            val battingWickets = if (isFirstInnings) activeRecord.teamAWickets else activeRecord.teamBWickets
            val battingBalls = if (isFirstInnings) activeRecord.teamABalls else activeRecord.teamBBalls
            val crr =
              if (battingBalls == 0L) "0.00"
              else String.format(Locale.US, "%.2f", (battingRuns * 6.0) / battingBalls)

            Card(
              modifier = Modifier.fillMaxWidth(),
              colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
              border = BorderStroke(1.dp, colors.outlineVariant),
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
                  Column(modifier = Modifier.weight(1f)) {
                    if (activeRecord.tournamentName.isNotBlank()) {
                      Text(
                        text = activeRecord.tournamentName.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.neonGreen,
                      )
                    }
                    Text(
                      text = "${activeRecord.matchTitle} · ${activeRecord.venue}",
                      style = MaterialTheme.typography.titleMedium,
                      color = colors.onSurfaceVariant,
                    )
                  }
                  when (activeRecord.status) {
                    "live" -> LiveBadge("SCORING")
                    "upcoming" -> Surface(color = colors.surfaceContainerHigh, shape = RoundedCornerShape(6.dp)) {
                      Text(
                        text = "UPCOMING",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.warning,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                      )
                    }
                    "abandoned" -> Surface(color = colors.error.copy(alpha = 0.2f), shape = RoundedCornerShape(6.dp)) {
                      Text(
                        text = "ABANDONED",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.liveDot,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                      )
                    }
                    else -> Surface(color = colors.primaryContainer, shape = RoundedCornerShape(6.dp)) {
                      Text(
                        text = "COMPLETED",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                      )
                    }
                  }
                }

                if (activeRecord.rosterPlayers.isNotEmpty()) {
                  Surface(
                    color = colors.pitchBlack,
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, colors.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Text(
                      text = "${activeRecord.linkedPlayerCount()} ID-linked (saved) · ${activeRecord.guestPlayerCount()} Guest (not saved)",
                      style = MaterialTheme.typography.labelMedium,
                      color = if (activeRecord.linkedPlayerCount() > 0) colors.neonGreen else colors.warning,
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                  }
                }

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.Bottom,
                ) {
                  Column {
                    Text(
                      text = "$battingName (Innings ${activeRecord.inningsNumber})",
                      style = MaterialTheme.typography.titleLarge,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = "$battingRuns/$battingWickets",
                      style = WicketXScoreTypography.ScoreLg,
                      color = colors.neonGreen,
                    )
                  }
                  Column(horizontalAlignment = Alignment.End) {
                    Text(
                      text = "${activeRecord.oversDisplay(battingBalls)} / ${activeRecord.totalOvers}.0 ov",
                      style = WicketXScoreTypography.ScoreMd,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = "CRR $crr",
                      style = WicketXScoreTypography.ScoreSm,
                      color = colors.onSurfaceVariant,
                    )
                  }
                }

                if (activeRecord.inningsNumber == 2L) {
                  Text(
                    text = "${activeRecord.teamAName}: ${activeRecord.teamARuns}/${activeRecord.teamAWickets} (${activeRecord.oversDisplay(activeRecord.teamABalls)} ov)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                  )
                }

                Text(
                  text = activeRecord.resultText,
                  style = MaterialTheme.typography.titleMedium,
                  color = colors.warning,
                )

                if (activeRecord.recentBalls.isNotEmpty()) {
                  FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    activeRecord.recentBalls.takeLast(12).forEach { token ->
                      BallOutcomeChip(token)
                    }
                  }
                }
              }
            }
          }

          if (activeRecord.status == "upcoming") {
            item {
              Card(
                modifier = Modifier.fillMaxWidth().testTag("scorer_upcoming_actions_card"),
                colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
                border = BorderStroke(1.dp, colors.warning.copy(alpha = 0.65f)),
                shape = MaterialTheme.shapes.large,
              ) {
                Column(
                  modifier = Modifier.padding(16.dp),
                  verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Text(
                    text = "Fixture Scheduled (Upcoming)",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.warning,
                  )
                  Text(
                    text = "Start this match when toss/play begins so it goes LIVE in the global feed for every user.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                  )
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Button(
                      onClick = { onStartUpcomingMatch(activeRecord) },
                      enabled = !isBusy,
                      colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
                      modifier = Modifier.weight(1f).height(48.dp).testTag("start_upcoming_match_button"),
                    ) {
                      Icon(Icons.Filled.SportsScore, contentDescription = null, modifier = Modifier.size(18.dp))
                      Spacer(Modifier.width(6.dp))
                      Text("Go Live")
                    }
                    OutlinedButton(
                      onClick = { onAbandonMatch(activeRecord, "Match abandoned before play") },
                      enabled = !isBusy,
                      border = BorderStroke(1.dp, colors.liveDot),
                      modifier = Modifier.weight(1f).height(48.dp).testTag("abandon_match_button"),
                    ) {
                      Text("Abandon", color = colors.liveDot)
                    }
                  }
                }
              }
            }
          }

          if (activeRecord.status == "abandoned") {
            item {
              Card(
                modifier = Modifier.fillMaxWidth().testTag("scorer_abandoned_card"),
                colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
                border = BorderStroke(1.dp, colors.liveDot.copy(alpha = 0.7f)),
                shape = MaterialTheme.shapes.large,
              ) {
                Column(
                  modifier = Modifier.padding(16.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text = "Match Abandoned",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.liveDot,
                  )
                  Text(
                    text = activeRecord.resultText.ifBlank { "Match was abandoned and removed from Live Matches." },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                  )
                }
              }
            }
          }

          if (activeRecord.status == "completed") {
            item {
              Card(
                modifier = Modifier.fillMaxWidth().testTag("scorer_sync_summary_card"),
                colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
                border = BorderStroke(1.dp, if (activeRecord.statsSynced) colors.neonGreen else colors.warning),
                shape = MaterialTheme.shapes.large,
              ) {
                Column(
                  modifier = Modifier.padding(16.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text =
                      if (activeRecord.statsSynced) {
                        "Tournament Stats Synced to Player Profiles"
                      } else {
                        "Match Completed — No Player IDs Synced"
                      },
                    style = MaterialTheme.typography.titleMedium,
                    color = if (activeRecord.statsSynced) colors.neonGreen else colors.warning,
                  )
                  Text(
                    text =
                      buildString {
                        if (activeRecord.linkedPlayerCount() > 0) {
                          append("${activeRecord.linkedPlayerCount()} player(s) with Player Unique ID saved their runs, boundaries, and wickets to their profile. ")
                        }
                        if (activeRecord.guestPlayerCount() > 0) {
                          append("${activeRecord.guestPlayerCount()} Guest player(s) without a Unique ID were NOT saved.")
                        }
                        if (activeRecord.rosterPlayers.isEmpty()) {
                          append("No players were added with a Player Unique ID in this fixture.")
                        }
                      },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                  )
                }
              }
            }
          }

          if (activeRecord.status == "live") {
            item {
              Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
                border = BorderStroke(1.dp, colors.outlineVariant),
                shape = MaterialTheme.shapes.large,
              ) {
                Column(
                  modifier = Modifier.padding(16.dp),
                  verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  if (activeRecord.rosterPlayers.isNotEmpty()) {
                    Text(
                      text = "Active Striker & Bowler",
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (battingPool.isNotEmpty()) {
                      Text("Striker", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                      FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                      ) {
                        battingPool.forEach { slot ->
                          val selected = effectiveStrikerId == slot.slotId
                          FilterChip(
                            selected = selected,
                            onClick = { selectedStrikerSlotId = slot.slotId },
                            label = {
                              val idTag = if (slot.qualifiesForProfileSync()) slot.playerUniqueId else "Guest"
                              Text("${slot.playerName} ($idTag)")
                            },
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
                    }
                    if (bowlingPool.isNotEmpty()) {
                      Text("Bowler (for Wickets)", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                      FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                      ) {
                        bowlingPool.forEach { slot ->
                          val selected = effectiveBowlerId == slot.slotId
                          FilterChip(
                            selected = selected,
                            onClick = { selectedBowlerSlotId = slot.slotId },
                            label = {
                              val idTag = if (slot.qualifiesForProfileSync()) slot.playerUniqueId else "Guest"
                              Text("${slot.playerName} ($idTag)")
                            },
                            colors =
                              FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.warning,
                                selectedLabelColor = colors.pitchBlack,
                                containerColor = colors.surfaceContainer,
                                labelColor = colors.onSurfaceVariant,
                              ),
                          )
                        }
                      }
                    }
                    HorizontalDivider(color = colors.outlineVariant)
                  }

                  Text(
                    text = "Tap Ball Outcome",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  val tokens = listOf("0", "1", "2", "3", "4", "6", "W", "WD", "NB")
                  FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    tokens.forEach { token ->
                      val isBoundary = token == "4" || token == "6"
                      val isWicket = token == "W"
                      Button(
                        onClick = { onRecordBall(activeRecord, token, effectiveStrikerId, effectiveBowlerId) },
                        colors =
                          ButtonDefaults.buttonColors(
                            containerColor =
                              when {
                                isBoundary -> colors.neonGreen
                                isWicket -> colors.live
                                else -> colors.surfaceContainerHigh
                              },
                            contentColor =
                              when {
                                isBoundary -> colors.onNeonGreen
                                else -> MaterialTheme.colorScheme.onSurface
                              },
                          ),
                        shape = MaterialTheme.shapes.small,
                        modifier =
                          Modifier
                            .size(width = 76.dp, height = 48.dp)
                            .testTag("scorer_btn_${token.lowercase()}"),
                      ) {
                        Text(token, style = WicketXScoreTypography.ScoreMd)
                      }
                    }
                  }

                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    if (activeRecord.inningsNumber == 1L) {
                      OutlinedButton(
                        onClick = { onSwitchInnings(activeRecord) },
                        border = BorderStroke(1.dp, colors.warning),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("switch_innings_button"),
                      ) {
                        Icon(Icons.Filled.SwapHoriz, contentDescription = null, tint = colors.warning, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("2nd Innings", color = colors.warning)
                      }
                    }
                    OutlinedButton(
                      onClick = { onFinishMatch(activeRecord) },
                      border = BorderStroke(1.dp, colors.neonGreen),
                      modifier = Modifier.weight(1f).height(48.dp).testTag("complete_match_button"),
                    ) {
                      Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = colors.neonGreen, modifier = Modifier.size(18.dp))
                      Spacer(Modifier.width(6.dp))
                      Text("Complete Match", color = colors.neonGreen)
                    }
                  }
                  OutlinedButton(
                    onClick = { onAbandonMatch(activeRecord, "Match abandoned") },
                    enabled = !isBusy,
                    border = BorderStroke(1.dp, colors.liveDot),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("abandon_match_button"),
                  ) {
                    Text("Mark Match Abandoned", color = colors.liveDot)
                  }
                }
              }
            }
          }

          // Tournament Roster & Live Player Stats Card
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
                  text = "Tournament Players (${activeRecord.rosterPlayers.size})",
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )

                if (activeRecord.rosterPlayers.isEmpty()) {
                  Text(
                    text = "No players added yet. Add a Player Unique ID to save stats to their profile, or add a Guest (stats won't save).",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                  )
                } else {
                  activeRecord.rosterPlayers.forEach { slot ->
                    RosterPlayerRow(
                      slot = slot,
                      teamName = if (slot.teamSide == 1L) activeRecord.teamAName else activeRecord.teamBName,
                      canRemove = activeRecord.status == "live" || activeRecord.status == "upcoming",
                      onRemove = { onRemovePlayerSlot(activeRecord, slot.slotId) },
                    )
                  }
                }

                if (activeRecord.status == "live" || activeRecord.status == "upcoming") {
                  HorizontalDivider(color = colors.outlineVariant)
                  RosterAddSection(
                    teamAName = activeRecord.teamAName,
                    teamBName = activeRecord.teamBName,
                    existingRoster = activeRecord.rosterPlayers,
                    userPlayerProfile = userPlayerProfile,
                    isBusy = isBusy,
                    onLookupPlayerById = onLookupPlayerById,
                    onAddSlot = { slot -> onAddPlayerSlot(activeRecord, slot) },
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
private fun RosterAddSection(
  teamAName: String,
  teamBName: String,
  existingRoster: List<MatchPlayerSlot>,
  userPlayerProfile: PlayerProfileRecord?,
  isBusy: Boolean,
  onLookupPlayerById: (String, (Result<PlayerProfileRecord?>) -> Unit) -> Unit,
  onAddSlot: (MatchPlayerSlot) -> Unit,
) {
  val colors = WicketXThemeTokens.colors
  var useIdMode by remember { mutableStateOf(true) }
  var selectedTeamSide by remember { mutableLongStateOf(1L) }
  var lookupIdInput by remember { mutableStateOf("") }
  var guestNameInput by remember { mutableStateOf("") }
  var feedbackMessage by remember { mutableStateOf<String?>(null) }

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(
      text = "Add Player to Match",
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )

    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      FilterChip(
        selected = useIdMode,
        onClick = {
          useIdMode = true
          feedbackMessage = null
        },
        leadingIcon = { Icon(Icons.Filled.Badge, contentDescription = null, modifier = Modifier.size(16.dp)) },
        label = { Text("Add via Unique ID (Saves)") },
        colors =
          FilterChipDefaults.filterChipColors(
            selectedContainerColor = colors.neonGreen,
            selectedLabelColor = colors.onNeonGreen,
            containerColor = colors.surfaceContainer,
            labelColor = colors.onSurfaceVariant,
          ),
        modifier = Modifier.testTag("roster_mode_id_tab"),
      )
      FilterChip(
        selected = !useIdMode,
        onClick = {
          useIdMode = false
          feedbackMessage = null
        },
        leadingIcon = { Icon(Icons.Filled.PersonOff, contentDescription = null, modifier = Modifier.size(16.dp)) },
        label = { Text("Plain Guest (Not Saved)") },
        colors =
          FilterChipDefaults.filterChipColors(
            selectedContainerColor = colors.warning,
            selectedLabelColor = colors.pitchBlack,
            containerColor = colors.surfaceContainer,
            labelColor = colors.onSurfaceVariant,
          ),
        modifier = Modifier.testTag("roster_mode_guest_tab"),
      )
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      FilterChip(
        selected = selectedTeamSide == 1L,
        onClick = { selectedTeamSide = 1L },
        label = { Text(teamAName) },
        colors =
          FilterChipDefaults.filterChipColors(
            selectedContainerColor = colors.primaryContainer,
            selectedLabelColor = colors.onPrimaryContainer,
            containerColor = colors.surfaceContainer,
            labelColor = colors.onSurfaceVariant,
          ),
      )
      FilterChip(
        selected = selectedTeamSide == 2L,
        onClick = { selectedTeamSide = 2L },
        label = { Text(teamBName) },
        colors =
          FilterChipDefaults.filterChipColors(
            selectedContainerColor = colors.primaryContainer,
            selectedLabelColor = colors.onPrimaryContainer,
            containerColor = colors.surfaceContainer,
            labelColor = colors.onSurfaceVariant,
          ),
      )
    }

    if (useIdMode) {
      if (userPlayerProfile != null) {
        val alreadyAdded =
          existingRoster.any {
            it.linkedById &&
              PlayerIdCodec.normalize(it.playerUniqueId) == PlayerIdCodec.normalize(userPlayerProfile.playerUniqueId)
          }
        OutlinedButton(
          onClick = {
            if (!alreadyAdded) {
              onAddSlot(
                MatchPlayerSlot(
                  slotId = UUID.randomUUID().toString().take(12),
                  playerName = userPlayerProfile.displayName,
                  playerUniqueId = userPlayerProfile.playerUniqueId,
                  linkedById = true,
                  teamSide = selectedTeamSide,
                )
              )
              feedbackMessage = "Added your ID (${userPlayerProfile.playerUniqueId}). Stats will save!"
            }
          },
          enabled = !alreadyAdded && !isBusy,
          border = BorderStroke(1.dp, if (alreadyAdded) colors.outlineVariant else colors.neonGreen),
          modifier = Modifier.testTag("add_my_player_id_button"),
        ) {
          Icon(Icons.Filled.Verified, contentDescription = null, tint = colors.neonGreen, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text(
            text =
              if (alreadyAdded) "Your ID (${userPlayerProfile.playerUniqueId}) Added"
              else "+ Add My ID (${userPlayerProfile.playerUniqueId})",
            color = if (alreadyAdded) colors.onSurfaceVariant else colors.neonGreen,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedTextField(
          value = lookupIdInput,
          onValueChange = { lookupIdInput = it.uppercase() },
          label = { Text("Player Unique ID (WX-...)") },
          singleLine = true,
          modifier = Modifier.weight(1f).testTag("roster_lookup_id_input"),
        )
        Button(
          onClick = {
            val normalized = PlayerIdCodec.normalize(lookupIdInput)
            if (existingRoster.any { it.linkedById && PlayerIdCodec.normalize(it.playerUniqueId) == normalized }) {
              feedbackMessage = "$normalized is already in the match."
              return@Button
            }
            feedbackMessage = null
            onLookupPlayerById(normalized) { res ->
              res.fold(
                onSuccess = { profile ->
                  if (profile == null) {
                    feedbackMessage = "No player found for $normalized. Check ID or add as Guest."
                  } else {
                    onAddSlot(
                      MatchPlayerSlot(
                        slotId = UUID.randomUUID().toString().take(12),
                        playerName = profile.displayName,
                        playerUniqueId = profile.playerUniqueId,
                        linkedById = true,
                        teamSide = selectedTeamSide,
                      )
                    )
                    lookupIdInput = ""
                    feedbackMessage = "Added ${profile.displayName} (${profile.playerUniqueId}) · Stats will save!"
                  }
                },
                onFailure = { e ->
                  feedbackMessage = e.localizedMessage ?: "Invalid Player Unique ID."
                },
              )
            }
          },
          enabled = !isBusy && lookupIdInput.isNotBlank(),
          colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
          modifier = Modifier.height(52.dp).testTag("roster_lookup_add_button"),
        ) {
          Icon(Icons.Filled.Search, contentDescription = "Lookup and add player")
          Spacer(Modifier.width(4.dp))
          Text("Add ID")
        }
      }
    } else {
      Surface(
        color = colors.warning.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, colors.warning.copy(alpha = 0.6f)),
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = stringResource(id = R.string.guest_no_save_notice),
          style = MaterialTheme.typography.bodySmall,
          color = colors.warning,
          modifier = Modifier.padding(10.dp),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedTextField(
          value = guestNameInput,
          onValueChange = { guestNameInput = it },
          label = { Text("Plain Player Name (No ID)") },
          singleLine = true,
          modifier = Modifier.weight(1f).testTag("roster_guest_name_input"),
        )
        OutlinedButton(
          onClick = {
            val clean = guestNameInput.trim()
            if (clean.isNotEmpty()) {
              onAddSlot(
                MatchPlayerSlot(
                  slotId = UUID.randomUUID().toString().take(12),
                  playerName = clean,
                  playerUniqueId = "",
                  linkedById = false,
                  teamSide = selectedTeamSide,
                )
              )
              guestNameInput = ""
              feedbackMessage = "Added $clean as Guest (stats will NOT be saved to any profile)."
            }
          },
          enabled = guestNameInput.isNotBlank() && !isBusy,
          border = BorderStroke(1.dp, colors.warning),
          modifier = Modifier.height(52.dp).testTag("roster_add_guest_button"),
        ) {
          Text("Add Guest", color = colors.warning)
        }
      }
    }

    if (feedbackMessage != null) {
      Text(
        text = feedbackMessage ?: "",
        style = MaterialTheme.typography.bodySmall,
        color = colors.neonGreen,
      )
    }
  }
}

@Composable
private fun RosterPlayerRow(
  slot: MatchPlayerSlot,
  teamName: String,
  canRemove: Boolean,
  onRemove: () -> Unit,
) {
  val colors = WicketXThemeTokens.colors
  val isLinked = slot.qualifiesForProfileSync()

  Surface(
    color = colors.surfaceContainer,
    border = BorderStroke(1.dp, if (isLinked) colors.neonGreen.copy(alpha = 0.4f) else colors.warning.copy(alpha = 0.35f)),
    shape = MaterialTheme.shapes.medium,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = slot.playerName,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Surface(
            color = if (isLinked) colors.primaryContainer else colors.warning.copy(alpha = 0.16f),
            shape = RoundedCornerShape(4.dp),
          ) {
            Text(
              text = if (isLinked) "${slot.playerUniqueId} · SAVED" else "GUEST · NOT SAVED",
              style = MaterialTheme.typography.labelSmall,
              color = if (isLinked) colors.neonGreen else colors.warning,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }
        }
        Text(
          text = "$teamName · ${slot.runs} (${slot.balls}) · ${slot.fours}×4 ${slot.sixes}×6 · ${slot.wickets}W",
          style = WicketXScoreTypography.ScoreSm,
          color = colors.onSurfaceVariant,
        )
      }
      if (canRemove) {
        IconButton(onClick = onRemove) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = "Remove player from roster",
            tint = colors.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}
