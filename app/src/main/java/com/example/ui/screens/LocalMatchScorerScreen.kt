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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.SportsScore
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.data.model.LocalMatchRecord
import com.example.ui.components.BallOutcomeChip
import com.example.ui.components.LiveBadge
import com.example.ui.components.PinScoreButton
import com.example.ui.theme.WicketXScoreTypography
import com.example.ui.theme.WicketXThemeTokens
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LocalMatchScorerScreen(
  localMatches: List<LocalMatchRecord>,
  initialMatchId: String?,
  pinnedMatchId: String,
  isBusy: Boolean,
  onTogglePin: (String) -> Unit,
  onCreateMatch: (title: String, venue: String, overs: Int, teamA: String, teamB: String) -> Unit,
  onRecordBall: (LocalMatchRecord, String) -> Unit,
  onSwitchInnings: (LocalMatchRecord) -> Unit,
  onFinishMatch: (LocalMatchRecord) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)

  val colors = WicketXThemeTokens.colors
  var selectedMatchId by remember(initialMatchId, localMatches) {
    mutableStateOf(initialMatchId ?: localMatches.firstOrNull()?.id)
  }
  val activeRecord = localMatches.firstOrNull { it.id == selectedMatchId } ?: localMatches.firstOrNull()
  var showCreateForm by remember(activeRecord) { mutableStateOf(activeRecord == null) }

  var teamAInput by remember { mutableStateOf("Metro Titans") }
  var teamBInput by remember { mutableStateOf("Strikers") }
  var venueInput by remember { mutableStateOf("Oval Ground 2") }
  var oversInput by remember { mutableStateOf("20") }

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
                text = "Local Club Scorer",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "Cloud-synced live ball-by-ball scoring",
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
                isPinned = pinnedMatchId == localPinKey,
                onClick = { onTogglePin(localPinKey) },
                testTag = "scorer_pin_button",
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
              Text(if (showCreateForm) "Scoreboard" else "New Match", color = colors.neonGreen)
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
                  text = "Start Club Fixture",
                  style = MaterialTheme.typography.headlineMedium,
                  color = MaterialTheme.colorScheme.onSurface,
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
                Button(
                  onClick = {
                    val overs = (oversInput.toIntOrNull() ?: 20).coerceIn(1, 50)
                    val tA = teamAInput.trim().ifEmpty { "Metro Titans" }
                    val tB = teamBInput.trim().ifEmpty { "Strikers" }
                    val v = venueInput.trim().ifEmpty { "Oval Ground 2" }
                    onCreateMatch("$tA vs $tB", v, overs, tA, tB)
                    showCreateForm = false
                  },
                  enabled = !isBusy,
                  colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
                  modifier = Modifier.fillMaxWidth().height(48.dp).testTag("start_scoring_button"),
                ) {
                  Icon(Icons.Filled.SportsScore, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(8.dp))
                  Text("Begin Live Scoring", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
              }
            }
          }
        } else {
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
                  Text(
                    text = "${activeRecord.matchTitle} · ${activeRecord.venue}",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                  )
                  if (activeRecord.status == "live") LiveBadge("SCORING")
                  else Surface(color = colors.primaryContainer, shape = RoundedCornerShape(6.dp)) {
                    Text(
                      text = "FINAL",
                      style = MaterialTheme.typography.labelSmall,
                      color = colors.onPrimaryContainer,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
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
                        onClick = { onRecordBall(activeRecord, token) },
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
                }
              }
            }
          }
        }
      }
    }
  }
}
