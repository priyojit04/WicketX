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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.PlayerCareerAnalytics
import com.example.ui.screens.HubScreenTopBar
import com.example.ui.theme.WicketXScoreTypography
import java.util.Locale

private enum class StatsSectionFilter(val label: String) {
  ALL("All"),
  BATTING("Batting"),
  BOWLING("Bowling"),
  FIELDING("Fielding"),
  FORMAT("By Format"),
  YEAR("By Year"),
  MATCH("By Match"),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayerProfileStatisticsScreen(
  playerName: String,
  analytics: PlayerCareerAnalytics,
  onOpenMatchCentre: (String) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  var selectedFilter by remember { mutableStateOf(StatsSectionFilter.ALL) }

  Box(
    modifier = Modifier.fillMaxSize().background(ProfileThemeTokens.PitchSurface),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
      HubScreenTopBar(
        title = "Statistics",
        subtitle = "$playerName · Full Statistical Ledger",
        onBack = onBack,
        backTestTag = "profile_statistics_back_button",
      )

      FlowRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        StatsSectionFilter.entries.forEach { filter ->
          val active = selectedFilter == filter
          FilterChip(
            selected = active,
            onClick = { selectedFilter = filter },
            label = { Text(filter.label) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = ProfileThemeTokens.NeonLime,
                selectedLabelColor = ProfileThemeTokens.OnNeonLime,
                containerColor = ProfileThemeTokens.CharcoalCard,
                labelColor = ProfileThemeTokens.MutedText,
              ),
            modifier = Modifier.testTag("stats_filter_${filter.name.lowercase()}"),
          )
        }
      }

      LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("profile_statistics_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        if (selectedFilter == StatsSectionFilter.ALL || selectedFilter == StatsSectionFilter.BATTING) {
          item {
            StatsBlockCard(
              title = "Batting Statistics",
              accent = ProfileThemeTokens.NeonLime,
              testTag = "stats_batting_section",
              rows =
                listOf(
                  "Matches" to analytics.batting.matches.toString(),
                  "Innings" to analytics.batting.innings.toString(),
                  "Not Outs" to analytics.batting.notOuts.toString(),
                  "Runs Scored" to analytics.batting.runs.toString(),
                  "Balls Faced" to analytics.batting.balls.toString(),
                  "High Score" to analytics.batting.highScore.toString(),
                  "Batting Average" to String.format(Locale.US, "%.2f", analytics.batting.average),
                  "Strike Rate" to String.format(Locale.US, "%.2f", analytics.batting.strikeRate),
                  "Fours (4s)" to analytics.batting.fours.toString(),
                  "Sixes (6s)" to analytics.batting.sixes.toString(),
                  "30s / 50s / 100s" to "${analytics.batting.thirties} / ${analytics.batting.fifties} / ${analytics.batting.hundreds}",
                  "Boundary %" to String.format(Locale.US, "%.1f%%", analytics.batting.boundaryRunsPercent),
                ),
            )
          }
        }

        if (selectedFilter == StatsSectionFilter.ALL || selectedFilter == StatsSectionFilter.BOWLING) {
          item {
            StatsBlockCard(
              title = "Bowling Statistics",
              accent = ProfileThemeTokens.CyanAccent,
              testTag = "stats_bowling_section",
              rows =
                listOf(
                  "Matches" to analytics.bowling.matches.toString(),
                  "Bowling Innings" to analytics.bowling.innings.toString(),
                  "Overs Bowled" to analytics.bowling.oversDisplay,
                  "Balls Bowled" to analytics.bowling.balls.toString(),
                  "Runs Conceded" to analytics.bowling.runsConceded.toString(),
                  "Wickets" to analytics.bowling.wickets.toString(),
                  "Economy Rate" to String.format(Locale.US, "%.2f", analytics.bowling.economy),
                  "Bowling Average" to String.format(Locale.US, "%.2f", analytics.bowling.average),
                  "Bowling Strike Rate" to String.format(Locale.US, "%.1f", analytics.bowling.strikeRate),
                  "Best Figures" to analytics.bowling.bestFiguresDisplay,
                  "3-Wicket Hauls" to analytics.bowling.threeWicketHauls.toString(),
                  "5-Wicket Hauls" to analytics.bowling.fiveWicketHauls.toString(),
                ),
            )
          }
        }

        if (selectedFilter == StatsSectionFilter.ALL || selectedFilter == StatsSectionFilter.FIELDING) {
          item {
            StatsBlockCard(
              title = "Fielding Statistics",
              accent = ProfileThemeTokens.AmberAccent,
              testTag = "stats_fielding_section",
              rows =
                listOf(
                  "Matches Fielded" to analytics.batting.matches.toString(),
                  "Total Catches" to analytics.catches.toString(),
                  "Catches per Match" to
                    if (analytics.batting.matches > 0L) {
                      String.format(Locale.US, "%.2f", analytics.catches.toDouble() / analytics.batting.matches)
                    } else {
                      "0.00"
                    },
                ),
            )
          }
        }

        if (selectedFilter == StatsSectionFilter.ALL || selectedFilter == StatsSectionFilter.FORMAT) {
          item {
            Card(
              modifier = Modifier.fillMaxWidth().testTag("stats_format_section"),
              colors = CardDefaults.cardColors(containerColor = ProfileThemeTokens.CharcoalCard),
              border = BorderStroke(1.dp, ProfileThemeTokens.CardStroke),
              shape = RoundedCornerShape(18.dp),
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Format-wise Statistics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ProfileThemeTokens.WhiteText)
                HorizontalDivider(color = ProfileThemeTokens.CardStroke)
                if (analytics.formatBreakdown.isEmpty()) {
                  Text("No format-level innings logged yet.", style = MaterialTheme.typography.bodySmall, color = ProfileThemeTokens.MutedText)
                } else {
                  analytics.formatBreakdown.forEach { item ->
                    Surface(
                      color = ProfileThemeTokens.PitchSurface,
                      shape = RoundedCornerShape(12.dp),
                      border = BorderStroke(1.dp, ProfileThemeTokens.CardStroke),
                      modifier = Modifier.fillMaxWidth(),
                    ) {
                      Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                          Text(item.formatTag, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ProfileThemeTokens.NeonLime)
                          Text("${item.matches} matches · HS ${item.highScore}", style = MaterialTheme.typography.labelSmall, color = ProfileThemeTokens.MutedText)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                          Text("Bat: ${item.runs} R (${item.balls} B) · Avg ${String.format(Locale.US, "%.1f", item.battingAverage)} · SR ${String.format(Locale.US, "%.1f", item.battingStrikeRate)}", style = MaterialTheme.typography.bodySmall, color = ProfileThemeTokens.WhiteText)
                        }
                        Text("Bowl: ${item.wickets} W · Econ ${String.format(Locale.US, "%.2f", item.bowlingEconomy)} · 4s/6s ${item.fours}/${item.sixes}", style = MaterialTheme.typography.labelSmall, color = ProfileThemeTokens.CyanAccent)
                      }
                    }
                  }
                }
              }
            }
          }
        }

        if (selectedFilter == StatsSectionFilter.ALL || selectedFilter == StatsSectionFilter.YEAR) {
          item {
            Card(
              modifier = Modifier.fillMaxWidth().testTag("stats_year_section"),
              colors = CardDefaults.cardColors(containerColor = ProfileThemeTokens.CharcoalCard),
              border = BorderStroke(1.dp, ProfileThemeTokens.CardStroke),
              shape = RoundedCornerShape(18.dp),
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Year-wise Statistics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ProfileThemeTokens.WhiteText)
                HorizontalDivider(color = ProfileThemeTokens.CardStroke)
                if (analytics.yearBreakdown.isEmpty()) {
                  Text("No yearly match data recorded yet.", style = MaterialTheme.typography.bodySmall, color = ProfileThemeTokens.MutedText)
                } else {
                  analytics.yearBreakdown.forEach { yr ->
                    Surface(
                      color = ProfileThemeTokens.PitchSurface,
                      shape = RoundedCornerShape(12.dp),
                      border = BorderStroke(1.dp, ProfileThemeTokens.CardStroke),
                      modifier = Modifier.fillMaxWidth(),
                    ) {
                      Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                          Text(yr.yearLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ProfileThemeTokens.NeonLime)
                          Text("${yr.matches} matches · HS ${yr.highScore}", style = MaterialTheme.typography.labelSmall, color = ProfileThemeTokens.MutedText)
                        }
                        Text(
                          text = "Batting: ${yr.runs} R (${yr.balls} B) · Avg ${String.format(Locale.US, "%.1f", yr.battingAverage)} · SR ${String.format(Locale.US, "%.1f", yr.battingStrikeRate)}",
                          style = MaterialTheme.typography.bodySmall,
                          color = ProfileThemeTokens.WhiteText,
                        )
                        Text(
                          text = "Bowling: ${yr.wickets} W · Runs Conc ${yr.runsConceded} · Econ ${String.format(Locale.US, "%.2f", yr.bowlingEconomy)}",
                          style = MaterialTheme.typography.labelSmall,
                          color = ProfileThemeTokens.CyanAccent,
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }

        if (selectedFilter == StatsSectionFilter.ALL || selectedFilter == StatsSectionFilter.MATCH) {
          item {
            Card(
              modifier = Modifier.fillMaxWidth().testTag("stats_match_section"),
              colors = CardDefaults.cardColors(containerColor = ProfileThemeTokens.CharcoalCard),
              border = BorderStroke(1.dp, ProfileThemeTokens.CardStroke),
              shape = RoundedCornerShape(18.dp),
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Match-wise Statistics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ProfileThemeTokens.WhiteText)
                HorizontalDivider(color = ProfileThemeTokens.CardStroke)
                if (analytics.matchPerformances.isEmpty()) {
                  Text("No ID-linked match innings found yet.", style = MaterialTheme.typography.bodySmall, color = ProfileThemeTokens.MutedText)
                } else {
                  analytics.matchPerformances.forEach { perf ->
                    Surface(
                      onClick = { onOpenMatchCentre(perf.matchId) },
                      color = ProfileThemeTokens.PitchSurface,
                      shape = RoundedCornerShape(12.dp),
                      border = BorderStroke(1.dp, ProfileThemeTokens.CardStroke),
                      modifier = Modifier.fillMaxWidth().testTag("stats_match_row_${perf.matchId}"),
                    ) {
                      Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                          Text(
                            text = perf.matchTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = ProfileThemeTokens.WhiteText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                          )
                          Text(perf.formatTag, style = MaterialTheme.typography.labelSmall, color = ProfileThemeTokens.NeonLime)
                        }
                        Text(
                          text = "${perf.tournamentName} · ${perf.dateLabel}",
                          style = MaterialTheme.typography.labelSmall,
                          color = ProfileThemeTokens.MutedText,
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                          Text("Bat: ${perf.battingLine()} · 4s:${perf.fours} 6s:${perf.sixes}", style = MaterialTheme.typography.bodySmall, color = ProfileThemeTokens.NeonLime)
                          Text("Bowl: ${perf.bowlingLine()}", style = MaterialTheme.typography.bodySmall, color = ProfileThemeTokens.CyanAccent)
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
  }
}

@Composable
private fun StatsBlockCard(
  title: String,
  accent: Color,
  testTag: String,
  rows: List<Pair<String, String>>,
) {
  Card(
    modifier = Modifier.fillMaxWidth().testTag(testTag),
    colors = CardDefaults.cardColors(containerColor = ProfileThemeTokens.CharcoalCard),
    border = BorderStroke(1.dp, ProfileThemeTokens.CardStroke),
    shape = RoundedCornerShape(18.dp),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ProfileThemeTokens.WhiteText)
      HorizontalDivider(color = ProfileThemeTokens.CardStroke)
      val pairs = rows.chunked(2)
      pairs.forEach { chunk ->
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          chunk.forEach { (label, value) ->
            Surface(
              color = ProfileThemeTokens.PitchSurface,
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, ProfileThemeTokens.CardStroke),
              modifier = Modifier.weight(1f),
            ) {
              Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = ProfileThemeTokens.MutedText)
                Text(value, style = WicketXScoreTypography.ScoreMd, color = accent, fontWeight = FontWeight.Bold)
              }
            }
          }
          if (chunk.size == 1) Spacer(modifier = Modifier.weight(1f))
        }
      }
    }
  }
}
