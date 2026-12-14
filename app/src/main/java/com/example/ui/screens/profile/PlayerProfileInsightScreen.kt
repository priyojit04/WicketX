package com.example.ui.screens.profile

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SportsBaseball
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.PlayerCareerAnalytics
import com.example.ui.screens.HubScreenTopBar
import com.example.ui.theme.WicketXScoreTypography
import java.util.Locale

private enum class InsightMode(val label: String) {
  BATTING("Batting Insight"),
  BOWLING("Bowling Insight"),
}

@Composable
fun PlayerProfileInsightScreen(
  playerName: String,
  analytics: PlayerCareerAnalytics,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  var mode by remember { mutableStateOf(InsightMode.BATTING) }

  Box(
    modifier = Modifier.fillMaxSize().background(ProfileThemeTokens.PitchSurface),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
      HubScreenTopBar(
        title = "Insight",
        subtitle = "$playerName · Performance Analytics",
        onBack = onBack,
        backTestTag = "profile_insight_back_button",
      )

      // Separate Batting & Bowling Insight sections selector
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        InsightMode.entries.forEach { tab ->
          val active = mode == tab
          FilterChip(
            selected = active,
            onClick = { mode = tab },
            leadingIcon = {
              Icon(
                imageVector = if (tab == InsightMode.BATTING) Icons.Filled.SportsCricket else Icons.Filled.SportsBaseball,
                contentDescription = null,
              )
            },
            label = { Text(tab.label, fontWeight = FontWeight.SemiBold) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = ProfileThemeTokens.NeonLime,
                selectedLabelColor = ProfileThemeTokens.OnNeonLime,
                selectedLeadingIconColor = ProfileThemeTokens.OnNeonLime,
                containerColor = ProfileThemeTokens.CharcoalCard,
                labelColor = ProfileThemeTokens.MutedText,
              ),
            modifier = Modifier.weight(1f).testTag("insight_tab_${tab.name.lowercase()}"),
          )
        }
      }

      LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("profile_insight_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        if (mode == InsightMode.BATTING) {
          item { BattingInsightContent(analytics = analytics) }
        } else {
          item { BowlingInsightContent(analytics = analytics) }
        }
      }
    }
  }
}

@Composable
private fun BattingInsightContent(analytics: PlayerCareerAnalytics) {
  Column(
    modifier = Modifier.fillMaxWidth().testTag("insight_batting_section"),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Key metrics: Average, Strike Rate, Boundary Stats
    InsightCard(title = "Batting Efficiency & Boundaries") {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        InsightStatBox("Batting Avg", String.format(Locale.US, "%.2f", analytics.batting.average), ProfileThemeTokens.NeonLime, Modifier.weight(1f))
        InsightStatBox("Strike Rate", String.format(Locale.US, "%.1f", analytics.batting.strikeRate), ProfileThemeTokens.CyanAccent, Modifier.weight(1f))
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        InsightStatBox("Fours / Sixes", "${analytics.batting.fours} / ${analytics.batting.sixes}", ProfileThemeTokens.WhiteText, Modifier.weight(1f))
        InsightStatBox("Boundary %", String.format(Locale.US, "%.1f%%", analytics.batting.boundaryRunsPercent), ProfileThemeTokens.AmberAccent, Modifier.weight(1f))
      }
      val bpb = if (analytics.batting.ballsPerBoundary > 0.0) String.format(Locale.US, "%.1f balls", analytics.batting.ballsPerBoundary) else "—"
      Text(
        text = "Balls per boundary: $bpb · Total Boundary Runs: ${analytics.batting.fours * 4L + analytics.batting.sixes * 6L}",
        style = MaterialTheme.typography.bodySmall,
        color = ProfileThemeTokens.MutedText,
      )
    }

    // Runs Progression Line Chart (from real chronological innings)
    InsightCard(title = "Runs Progression", testTag = "chart_runs_progression") {
      val series = analytics.battingProgressionChronological
      if (series.isEmpty()) {
        InsightEmptyState("Play matches linked with your Player ID to chart match-by-match runs progression.")
      } else {
        LineProgressionChart(
          values = series.map { it.runs.toFloat() },
          labels = series.map { it.opponentTeamName.take(6) },
          lineColor = ProfileThemeTokens.NeonLime,
          unitSuffix = "R",
        )
      }
    }

    // Recent Batting Form
    InsightCard(title = "Recent Batting Form") {
      val recentBat = analytics.recentForm
      if (recentBat.isEmpty()) {
        InsightEmptyState("No recent batting innings logged.")
      } else {
        MetricBarComparisonChart(
          bars =
            recentBat.reversed().map {
              (it.opponentTeamName.take(8)) to it.runs.toFloat()
            },
          barColor = ProfileThemeTokens.NeonLime,
          valueFormatter = { "${it.toInt()} R" },
        )
      }
    }

    // Format-wise Performance
    InsightCard(title = "Format-wise Batting Performance") {
      if (analytics.formatBreakdown.isEmpty()) {
        InsightEmptyState("No format-level batting records yet.")
      } else {
        MetricBarComparisonChart(
          bars = analytics.formatBreakdown.map { it.formatTag to it.runs.toFloat() },
          barColor = ProfileThemeTokens.CyanAccent,
          valueFormatter = { "${it.toInt()} R" },
        )
        analytics.formatBreakdown.forEach { fmt ->
          Text(
            text = "${fmt.formatTag}: ${fmt.runs} runs · Avg ${String.format(Locale.US, "%.1f", fmt.battingAverage)} · SR ${String.format(Locale.US, "%.1f", fmt.battingStrikeRate)}",
            style = MaterialTheme.typography.labelSmall,
            color = ProfileThemeTokens.MutedText,
          )
        }
      }
    }

    // Year-wise Performance
    InsightCard(title = "Year-wise Batting Performance") {
      if (analytics.yearBreakdown.isEmpty()) {
        InsightEmptyState("No yearly batting records yet.")
      } else {
        MetricBarComparisonChart(
          bars = analytics.yearBreakdown.reversed().map { it.yearLabel to it.runs.toFloat() },
          barColor = ProfileThemeTokens.AmberAccent,
          valueFormatter = { "${it.toInt()} R" },
        )
      }
    }
  }
}

@Composable
private fun BowlingInsightContent(analytics: PlayerCareerAnalytics) {
  Column(
    modifier = Modifier.fillMaxWidth().testTag("insight_bowling_section"),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    InsightCard(title = "Bowling Precision & Impact") {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        InsightStatBox("Economy Rate", String.format(Locale.US, "%.2f", analytics.bowling.economy), ProfileThemeTokens.NeonLime, Modifier.weight(1f))
        InsightStatBox("Bowling Avg", String.format(Locale.US, "%.1f", analytics.bowling.average), ProfileThemeTokens.CyanAccent, Modifier.weight(1f))
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        InsightStatBox("Bowl Strike Rate", String.format(Locale.US, "%.1f", analytics.bowling.strikeRate), ProfileThemeTokens.AmberAccent, Modifier.weight(1f))
        InsightStatBox("Best Figures", analytics.bowling.bestFiguresDisplay, ProfileThemeTokens.WhiteText, Modifier.weight(1f))
      }
    }

    // Wickets Progression
    InsightCard(title = "Wickets Progression", testTag = "chart_wickets_progression") {
      val series = analytics.bowlingProgressionChronological
      if (series.isEmpty()) {
        InsightEmptyState("Bowl overs in matches linked with your Player ID to chart wickets progression.")
      } else {
        LineProgressionChart(
          values = series.map { it.wickets.toFloat() },
          labels = series.map { it.opponentTeamName.take(6) },
          lineColor = ProfileThemeTokens.CyanAccent,
          unitSuffix = "W",
        )
      }
    }

    // Recent Bowling Form
    InsightCard(title = "Recent Bowling Form") {
      val bowlRecent = analytics.recentForm.filter { it.bowlingBalls > 0L || it.wickets > 0L || it.runsConceded > 0L }
      if (bowlRecent.isEmpty()) {
        InsightEmptyState("No recent bowling spells logged.")
      } else {
        MetricBarComparisonChart(
          bars = bowlRecent.reversed().map { it.opponentTeamName.take(8) to it.wickets.toFloat() },
          barColor = ProfileThemeTokens.CyanAccent,
          valueFormatter = { "${it.toInt()} W" },
        )
        bowlRecent.forEach { spell ->
          Text(
            text = "vs ${spell.opponentTeamName}: ${spell.bowlingLine()} · Econ ${String.format(Locale.US, "%.2f", spell.bowlingEconomy)}",
            style = MaterialTheme.typography.labelSmall,
            color = ProfileThemeTokens.MutedText,
          )
        }
      }
    }

    // Format-wise Bowling
    InsightCard(title = "Format-wise Bowling Performance") {
      val bowlFormats = analytics.formatBreakdown.filter { it.bowlingBalls > 0L || it.wickets > 0L }
      if (bowlFormats.isEmpty()) {
        InsightEmptyState("No format-level bowling spells yet.")
      } else {
        MetricBarComparisonChart(
          bars = bowlFormats.map { it.formatTag to it.wickets.toFloat() },
          barColor = ProfileThemeTokens.NeonLime,
          valueFormatter = { "${it.toInt()} W" },
        )
        bowlFormats.forEach { fmt ->
          Text(
            text = "${fmt.formatTag}: ${fmt.wickets} wkts · Econ ${String.format(Locale.US, "%.2f", fmt.bowlingEconomy)} · Avg ${String.format(Locale.US, "%.1f", fmt.bowlingAverage)}",
            style = MaterialTheme.typography.labelSmall,
            color = ProfileThemeTokens.MutedText,
          )
        }
      }
    }

    // Year-wise Bowling
    InsightCard(title = "Year-wise Bowling Performance") {
      val bowlYears = analytics.yearBreakdown.filter { it.bowlingBalls > 0L || it.wickets > 0L }
      if (bowlYears.isEmpty()) {
        InsightEmptyState("No yearly bowling spells yet.")
      } else {
        MetricBarComparisonChart(
          bars = bowlYears.reversed().map { it.yearLabel to it.wickets.toFloat() },
          barColor = ProfileThemeTokens.AmberAccent,
          valueFormatter = { "${it.toInt()} W" },
        )
      }
    }
  }
}

@Composable
private fun InsightCard(
  title: String,
  testTag: String? = null,
  content: @Composable () -> Unit,
) {
  Card(
    modifier = if (testTag != null) Modifier.fillMaxWidth().testTag(testTag) else Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = ProfileThemeTokens.CharcoalCard),
    border = BorderStroke(1.dp, ProfileThemeTokens.CardStroke),
    shape = RoundedCornerShape(18.dp),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ProfileThemeTokens.WhiteText)
      HorizontalDivider(color = ProfileThemeTokens.CardStroke)
      content()
    }
  }
}

@Composable
private fun InsightStatBox(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = ProfileThemeTokens.PitchSurface,
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(1.dp, ProfileThemeTokens.CardStroke),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(label, style = MaterialTheme.typography.labelSmall, color = ProfileThemeTokens.MutedText)
      Text(value, style = WicketXScoreTypography.ScoreMd, color = accent, fontWeight = FontWeight.Bold)
    }
  }
}

@Composable
private fun InsightEmptyState(message: String) {
  Text(
    text = message,
    style = MaterialTheme.typography.bodySmall,
    color = ProfileThemeTokens.MutedText,
  )
}

@Composable
private fun LineProgressionChart(
  values: List<Float>,
  labels: List<String>,
  lineColor: Color,
  unitSuffix: String,
) {
  val safeMax = (values.maxOrNull() ?: 1f).coerceAtLeast(1f)
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Canvas(modifier = Modifier.fillMaxWidth().height(150.dp)) {
      val paddingX = 20f
      val paddingY = 18f
      val chartW = (size.width - paddingX * 2f).coerceAtLeast(1f)
      val chartH = (size.height - paddingY * 2f).coerceAtLeast(1f)

      // Horizontal guidelines
      for (i in 0..2) {
        val y = paddingY + (chartH / 2f) * i
        drawLine(
          color = Color(0xFF283142),
          start = Offset(paddingX, y),
          end = Offset(size.width - paddingX, y),
          strokeWidth = 1.5f,
        )
      }

      val points =
        if (values.size == 1) {
          listOf(Offset(paddingX + chartW / 2f, paddingY + chartH * (1f - values.first() / safeMax)))
        } else {
          values.mapIndexed { idx, v ->
            val x = paddingX + (chartW * idx / (values.size - 1).toFloat())
            val y = paddingY + chartH * (1f - (v / safeMax))
            Offset(x, y)
          }
        }

      if (points.size >= 2) {
        val fillPath = Path().apply {
          moveTo(points.first().x, paddingY + chartH)
          points.forEach { pt -> lineTo(pt.x, pt.y) }
          lineTo(points.last().x, paddingY + chartH)
          close()
        }
        drawPath(
          path = fillPath,
          brush = Brush.verticalGradient(listOf(lineColor.copy(alpha = 0.28f), Color.Transparent)),
        )

        val linePath = Path().apply {
          moveTo(points.first().x, points.first().y)
          points.drop(1).forEach { pt -> lineTo(pt.x, pt.y) }
        }
        drawPath(
          path = linePath,
          color = lineColor,
          style = Stroke(width = 5f, cap = StrokeCap.Round),
        )
      }

      points.forEach { pt ->
        drawCircle(color = ProfileThemeTokens.PitchSurface, radius = 9f, center = pt)
        drawCircle(color = lineColor, radius = 6f, center = pt)
      }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      labels.takeLast(6).zip(values.takeLast(6)).forEach { (lbl, v) ->
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("${v.toInt()}$unitSuffix", style = MaterialTheme.typography.labelSmall, color = lineColor, fontWeight = FontWeight.Bold)
          Text(lbl, style = MaterialTheme.typography.labelSmall, color = ProfileThemeTokens.MutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
      }
    }
  }
}

@Composable
private fun MetricBarComparisonChart(
  bars: List<Pair<String, Float>>,
  barColor: Color,
  valueFormatter: (Float) -> String,
) {
  val safeMax = (bars.maxOfOrNull { it.second } ?: 1f).coerceAtLeast(1f)
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    bars.forEach { (label, value) ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = ProfileThemeTokens.WhiteText,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.widthIn(min = 56.dp, max = 72.dp),
        )
        Canvas(modifier = Modifier.weight(1f).height(18.dp)) {
          drawRoundRect(
            color = Color(0xFF1C222E),
            topLeft = Offset.Zero,
            size = size,
            cornerRadius = CornerRadius(9f, 9f),
          )
          val ratio = (value / safeMax).coerceIn(0f, 1f)
          if (ratio > 0f) {
            drawRoundRect(
              color = barColor,
              topLeft = Offset.Zero,
              size = Size(width = (size.width * ratio).coerceAtLeast(8f), height = size.height),
              cornerRadius = CornerRadius(9f, 9f),
            )
          }
        }
        Text(
          text = valueFormatter(value),
          style = MaterialTheme.typography.labelMedium,
          color = barColor,
          fontWeight = FontWeight.Bold,
        )
      }
    }
    Spacer(modifier = Modifier.height(2.dp))
  }
}
