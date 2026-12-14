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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.SportsBaseball
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.filled.SportsHandball
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.PlayerAchievement
import com.example.data.model.PlayerCareerAnalytics
import com.example.ui.screens.HubScreenTopBar
import com.example.ui.theme.WicketXScoreTypography
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayerProfileOverviewScreen(
  playerName: String,
  analytics: PlayerCareerAnalytics,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)

  Box(
    modifier = Modifier.fillMaxSize().background(ProfileThemeTokens.PitchSurface),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
      HubScreenTopBar(
        title = "Overview",
        subtitle = "$playerName · Career Snapshot",
        onBack = onBack,
        backTestTag = "profile_overview_back_button",
      )

      LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("profile_overview_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // 1. Batting Summary
        item {
          OverviewMetricSectionCard(
            title = "Batting Summary",
            icon = Icons.Filled.SportsCricket,
            accent = ProfileThemeTokens.NeonLime,
            testTag = "overview_batting_summary",
            metrics =
              listOf(
                "Matches" to analytics.batting.matches.toString(),
                "Runs" to analytics.batting.runs.toString(),
                "Average" to String.format(Locale.US, "%.1f", analytics.batting.average),
                "Strike Rate" to String.format(Locale.US, "%.1f", analytics.batting.strikeRate),
                "High Score" to analytics.batting.highScore.toString(),
                "4s / 6s" to "${analytics.batting.fours} / ${analytics.batting.sixes}",
                "50s / 100s" to "${analytics.batting.fifties} / ${analytics.batting.hundreds}",
                "Balls" to analytics.batting.balls.toString(),
              ),
          )
        }

        // 2. Bowling Summary
        item {
          OverviewMetricSectionCard(
            title = "Bowling Summary",
            icon = Icons.Filled.SportsBaseball,
            accent = ProfileThemeTokens.CyanAccent,
            testTag = "overview_bowling_summary",
            metrics =
              listOf(
                "Wickets" to analytics.bowling.wickets.toString(),
                "Overs" to analytics.bowling.oversDisplay,
                "Economy" to String.format(Locale.US, "%.2f", analytics.bowling.economy),
                "Bowl Avg" to String.format(Locale.US, "%.1f", analytics.bowling.average),
                "Bowl SR" to String.format(Locale.US, "%.1f", analytics.bowling.strikeRate),
                "Best" to analytics.bowling.bestFiguresDisplay,
                "Runs Conc." to analytics.bowling.runsConceded.toString(),
                "3W / 5W" to "${analytics.bowling.threeWicketHauls} / ${analytics.bowling.fiveWicketHauls}",
              ),
          )
        }

        // 3. Fielding Summary
        item {
          OverviewMetricSectionCard(
            title = "Fielding Summary",
            icon = Icons.Filled.SportsHandball,
            accent = ProfileThemeTokens.AmberAccent,
            testTag = "overview_fielding_summary",
            metrics =
              listOf(
                "Catches" to analytics.catches.toString(),
                "Matches" to analytics.batting.matches.toString(),
                "Catches/Match" to
                  if (analytics.batting.matches > 0L) {
                    String.format(Locale.US, "%.2f", analytics.catches.toDouble() / analytics.batting.matches)
                  } else {
                    "0.00"
                  },
              ),
          )
        }

        // 4. Recent Form
        item {
          OverviewSectionCard(
            title = "Recent Form",
            subtitle = "Last ${analytics.recentForm.size.coerceAtLeast(0)} ID-linked appearances",
            icon = Icons.Filled.SportsCricket,
            testTag = "overview_recent_form",
          ) {
            if (analytics.recentForm.isEmpty()) {
              OverviewEmptyHint("No ID-linked matches recorded yet. Score a match using your WicketX Player ID to track recent form.")
            } else {
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                analytics.recentForm.forEach { perf ->
                  Surface(
                    color = ProfileThemeTokens.PitchSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ProfileThemeTokens.CardStroke),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Row(
                      modifier = Modifier.padding(12.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                          text = "vs ${perf.opponentTeamName}",
                          style = MaterialTheme.typography.titleSmall,
                          color = ProfileThemeTokens.WhiteText,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                          text = "${perf.formatTag} · ${perf.dateLabel}",
                          style = MaterialTheme.typography.labelSmall,
                          color = ProfileThemeTokens.MutedText,
                        )
                      }
                      Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(horizontalAlignment = Alignment.End) {
                          Text("Bat", style = MaterialTheme.typography.labelSmall, color = ProfileThemeTokens.MutedText)
                          Text(
                            text = perf.battingLine(),
                            style = WicketXScoreTypography.ScoreSm,
                            color = ProfileThemeTokens.NeonLime,
                          )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                          Text("Bowl", style = MaterialTheme.typography.labelSmall, color = ProfileThemeTokens.MutedText)
                          Text(
                            text = perf.bowlingLine(),
                            style = WicketXScoreTypography.ScoreSm,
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
        }

        // 5. Yearly Overview
        item {
          OverviewSectionCard(
            title = "Yearly Overview",
            subtitle = "Season-by-season output from real match logs",
            icon = Icons.Filled.EmojiEvents,
            testTag = "overview_yearly_summary",
          ) {
            if (analytics.yearBreakdown.isEmpty()) {
              OverviewEmptyHint("Yearly splits appear once matches linked to your Player ID are saved.")
            } else {
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                analytics.yearBreakdown.forEach { row ->
                  Surface(
                    color = ProfileThemeTokens.PitchSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ProfileThemeTokens.CardStroke),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Row(
                      modifier = Modifier.padding(12.dp),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Column {
                        Text(row.yearLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ProfileThemeTokens.NeonLime)
                        Text("${row.matches} matches · HS ${row.highScore}", style = MaterialTheme.typography.labelSmall, color = ProfileThemeTokens.MutedText)
                      }
                      Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Column(horizontalAlignment = Alignment.End) {
                          Text("${row.runs} R", style = WicketXScoreTypography.ScoreSm, color = ProfileThemeTokens.WhiteText)
                          Text("SR ${String.format(Locale.US, "%.1f", row.battingStrikeRate)}", style = MaterialTheme.typography.labelSmall, color = ProfileThemeTokens.MutedText)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                          Text("${row.wickets} W", style = WicketXScoreTypography.ScoreSm, color = ProfileThemeTokens.CyanAccent)
                          Text("Econ ${String.format(Locale.US, "%.2f", row.bowlingEconomy)}", style = MaterialTheme.typography.labelSmall, color = ProfileThemeTokens.MutedText)
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }

        // 6. Best Against Team
        item {
          OverviewSectionCard(
            title = "Best Against Team",
            subtitle = "Top opponent matchups sorted by impact",
            icon = Icons.Filled.SportsCricket,
            testTag = "overview_best_against_team",
          ) {
            if (analytics.bestAgainstTeams.isEmpty()) {
              OverviewEmptyHint("Play against opponent teams with your WicketX ID to view head-to-head breakdowns.")
            } else {
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                analytics.bestAgainstTeams.take(5).forEach { opp ->
                  Surface(
                    color = ProfileThemeTokens.PitchSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ProfileThemeTokens.CardStroke),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Row(
                      modifier = Modifier.padding(12.dp),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Column(modifier = Modifier.weight(1f)) {
                        Text(
                          text = opp.opponentName,
                          style = MaterialTheme.typography.titleSmall,
                          color = ProfileThemeTokens.WhiteText,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                          text = "${opp.matches} match(es) · Best ${opp.highScore}",
                          style = MaterialTheme.typography.labelSmall,
                          color = ProfileThemeTokens.MutedText,
                        )
                      }
                      Text(
                        text = "${opp.runs} R · ${opp.wickets} W",
                        style = WicketXScoreTypography.ScoreSm,
                        color = ProfileThemeTokens.NeonLime,
                      )
                    }
                  }
                }
              }
            }
          }
        }

        // 7. Awards & Achievements
        item {
          OverviewSectionCard(
            title = "Awards & Achievements",
            subtitle = "Milestones unlocked strictly from verified WicketX stats",
            icon = Icons.Filled.MilitaryTech,
            testTag = "overview_achievements",
          ) {
            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
              maxItemsInEachRow = 2,
            ) {
              analytics.achievements.forEach { badge ->
                AchievementChipCard(
                  achievement = badge,
                  modifier = Modifier.weight(1f, fill = true),
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun OverviewMetricSectionCard(
  title: String,
  icon: ImageVector,
  accent: Color,
  testTag: String,
  metrics: List<Pair<String, String>>,
) {
  OverviewSectionCard(
    title = title,
    subtitle = null,
    icon = icon,
    accent = accent,
    testTag = testTag,
  ) {
    val rows = metrics.chunked(2)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      rows.forEach { pair ->
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          pair.forEach { (label, value) ->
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
          if (pair.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
          }
        }
      }
    }
  }
}

@Composable
private fun OverviewSectionCard(
  title: String,
  subtitle: String?,
  icon: ImageVector,
  accent: Color = ProfileThemeTokens.NeonLime,
  testTag: String,
  content: @Composable () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth().testTag(testTag),
    colors = CardDefaults.cardColors(containerColor = ProfileThemeTokens.CharcoalCard),
    border = BorderStroke(1.dp, ProfileThemeTokens.CardStroke),
    shape = RoundedCornerShape(18.dp),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(20.dp))
        Column {
          Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ProfileThemeTokens.WhiteText)
          if (!subtitle.isNullOrBlank()) {
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = ProfileThemeTokens.MutedText)
          }
        }
      }
      HorizontalDivider(color = ProfileThemeTokens.CardStroke)
      content()
    }
  }
}

@Composable
private fun AchievementChipCard(
  achievement: PlayerAchievement,
  modifier: Modifier = Modifier,
) {
  val borderColor = if (achievement.unlocked) ProfileThemeTokens.NeonLime.copy(alpha = 0.7f) else ProfileThemeTokens.CardStroke
  Surface(
    color = if (achievement.unlocked) ProfileThemeTokens.NeonLime.copy(alpha = 0.09f) else ProfileThemeTokens.PitchSurface,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, borderColor),
    modifier = modifier.testTag("achievement_card_${achievement.id}"),
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(
          imageVector = Icons.Filled.MilitaryTech,
          contentDescription = null,
          tint = if (achievement.unlocked) ProfileThemeTokens.NeonLime else ProfileThemeTokens.MutedText,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = achievement.title,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = if (achievement.unlocked) ProfileThemeTokens.NeonLime else ProfileThemeTokens.WhiteText,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Text(
        text = achievement.description,
        style = MaterialTheme.typography.bodySmall,
        color = ProfileThemeTokens.MutedText,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = if (achievement.unlocked) "Unlocked · ${achievement.progressLabel}" else achievement.progressLabel,
        style = MaterialTheme.typography.labelSmall,
        color = if (achievement.unlocked) ProfileThemeTokens.NeonLime else ProfileThemeTokens.MutedText,
      )
    }
  }
}

@Composable
private fun OverviewEmptyHint(text: String) {
  Text(
    text = text,
    style = MaterialTheme.typography.bodySmall,
    color = ProfileThemeTokens.MutedText,
  )
}
