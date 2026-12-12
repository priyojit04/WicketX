package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.OverRuns
import com.example.data.model.WagonShot
import com.example.ui.theme.WicketXThemeTokens
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ProAnalyticsGateCard(
  title: String,
  requiredTierLabel: String,
  description: String,
  onUpgradeClick: () -> Unit,
) {
  val colors = WicketXThemeTokens.colors
  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
    border = BorderStroke(1.dp, colors.outlineVariant),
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
        Icon(
          imageVector = Icons.Filled.Lock,
          contentDescription = null,
          tint = colors.warning,
          modifier = Modifier.size(20.dp),
        )
        Text(
          text = title,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      Text(
        text = description,
        style = MaterialTheme.typography.bodyMedium,
        color = colors.onSurfaceVariant,
      )
      Button(
        onClick = onUpgradeClick,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = colors.neonGreen,
            contentColor = colors.onNeonGreen,
          ),
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.testTag("unlock_pro_analytics_button"),
      ) {
        Icon(
          imageVector = Icons.Filled.WorkspacePremium,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "Unlock with $requiredTierLabel",
          style = MaterialTheme.typography.labelLarge,
        )
      }
    }
  }
}

@Composable
fun WagonWheelCard(shots: List<WagonShot>) {
  val colors = WicketXThemeTokens.colors
  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
    border = BorderStroke(1.dp, colors.outlineVariant),
    shape = MaterialTheme.shapes.large,
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Text(
        text = "Wagon Wheel",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = "Neon green = 6s · Mint = 4s · Slate = 1-2s",
        style = MaterialTheme.typography.bodySmall,
        color = colors.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(12.dp))
      Canvas(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(190.dp)
      ) {
        val radius = size.minDimension * 0.44f
        val center = Offset(size.width / 2f, size.height / 2f)

        drawCircle(
          color = colors.surfaceContainerHigh,
          radius = radius,
          center = center,
        )
        drawCircle(
          color = colors.outline,
          radius = radius,
          center = center,
          style = Stroke(width = 2f),
        )
        drawCircle(
          color = colors.outlineVariant,
          radius = radius * 0.55f,
          center = center,
          style = Stroke(width = 1.5f),
        )
        // Pitch rectangle
        drawRoundRect(
          color = colors.warning.copy(alpha = 0.45f),
          topLeft = Offset(center.x - 5f, center.y - 16f),
          size = Size(10f, 32f),
          cornerRadius = CornerRadius(3f, 3f),
        )

        shots.forEach { shot ->
          val rad = Math.toRadians(shot.angleDeg.toDouble())
          val end =
            Offset(
              x = center.x + (radius * shot.distanceNorm * cos(rad)).toFloat(),
              y = center.y + (radius * shot.distanceNorm * sin(rad)).toFloat(),
            )
          val strokeColor =
            when (shot.runs) {
              6 -> colors.neonGreen
              4 -> colors.onPrimaryContainer
              else -> colors.onSurfaceVariant
            }
          drawLine(
            color = strokeColor,
            start = center,
            end = end,
            strokeWidth = if (shot.runs >= 4) 5f else 3f,
            cap = StrokeCap.Round,
          )
          drawCircle(color = strokeColor, radius = 5f, center = end)
        }
      }
    }
  }
}

@Composable
fun ManhattanChartCard(overs: List<OverRuns>) {
  val colors = WicketXThemeTokens.colors
  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
    border = BorderStroke(1.dp, colors.outlineVariant),
    shape = MaterialTheme.shapes.large,
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Text(
        text = "Manhattan Chart",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = "Runs per over with red wicket markers",
        style = MaterialTheme.typography.bodySmall,
        color = colors.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(12.dp))
      Canvas(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(140.dp)
      ) {
        if (overs.isEmpty()) return@Canvas
        val maxRuns = (overs.maxOfOrNull { it.runs } ?: 15).coerceAtLeast(10)
        val slotW = size.width / overs.size
        val barW = (slotW * 0.62f).coerceAtLeast(4f)
        val baseline = size.height - 12f

        drawLine(
          color = colors.outlineVariant,
          start = Offset(0f, baseline),
          end = Offset(size.width, baseline),
          strokeWidth = 2f,
        )

        overs.forEachIndexed { idx, over ->
          val barH = ((over.runs.toFloat() / maxRuns) * (baseline - 18f)).coerceAtLeast(6f)
          val left = idx * slotW + (slotW - barW) / 2f
          val top = baseline - barH
          drawRoundRect(
            color = if (over.runs >= 12) colors.neonGreen else colors.secondaryGreen.copy(alpha = 0.72f),
            topLeft = Offset(left, top),
            size = Size(barW, barH),
            cornerRadius = CornerRadius(4f, 4f),
          )
          if (over.wickets > 0) {
            drawCircle(
              color = colors.liveDot,
              radius = 5f,
              center = Offset(left + barW / 2f, (top - 8f).coerceAtLeast(6f)),
            )
          }
        }
      }
    }
  }
}

@Composable
fun WormAndMomentumCard(
  wormA: List<Pair<Int, Int>>,
  wormB: List<Pair<Int, Int>>,
  momentum: List<Float>,
  teamALabel: String,
  teamBLabel: String,
) {
  val colors = WicketXThemeTokens.colors
  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
    border = BorderStroke(1.dp, colors.outlineVariant),
    shape = MaterialTheme.shapes.large,
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Column {
        Text(
          text = "Worm Chart & Match Momentum",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "$teamALabel (Neon Green) vs $teamBLabel (Amber)",
          style = MaterialTheme.typography.bodySmall,
          color = colors.onSurfaceVariant,
        )
      }

      Canvas(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(130.dp)
      ) {
        val maxOver =
          maxOf(wormA.maxOfOrNull { it.first } ?: 20, wormB.maxOfOrNull { it.first } ?: 20)
            .coerceAtLeast(1)
        val maxRuns =
          maxOf(wormA.maxOfOrNull { it.second } ?: 100, wormB.maxOfOrNull { it.second } ?: 100)
            .coerceAtLeast(20)

        drawLine(colors.outlineVariant, Offset(0f, size.height - 6f), Offset(size.width, size.height - 6f), 2f)

        fun drawWorm(points: List<Pair<Int, Int>>, lineColor: androidx.compose.ui.graphics.Color) {
          if (points.size < 2) return
          val path = Path()
          points.forEachIndexed { i, (ov, runs) ->
            val x = (ov.toFloat() / maxOver) * (size.width - 12f) + 6f
            val y = (size.height - 10f) - ((runs.toFloat() / maxRuns) * (size.height - 20f))
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
          }
          drawPath(path = path, color = lineColor, style = Stroke(width = 5f, cap = StrokeCap.Round))
        }

        drawWorm(wormB, colors.warning)
        drawWorm(wormA, colors.neonGreen)
      }

      if (momentum.isNotEmpty()) {
        Text(
          text = "Over-by-Over Momentum Swing",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Canvas(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(84.dp)
        ) {
          val midY = size.height / 2f
          drawLine(colors.outline, Offset(0f, midY), Offset(size.width, midY), 1.5f)
          val slotW = size.width / momentum.size
          val barW = (slotW * 0.6f).coerceAtLeast(4f)
          momentum.forEachIndexed { idx, value ->
            val clamped = value.coerceIn(-1f, 1f)
            val barH = kotlin.math.abs(clamped) * (midY - 6f)
            val left = idx * slotW + (slotW - barW) / 2f
            val top = if (clamped >= 0f) midY - barH else midY
            drawRoundRect(
              color = if (clamped >= 0f) colors.neonGreen else colors.liveDot,
              topLeft = Offset(left, top),
              size = Size(barW, barH.coerceAtLeast(4f)),
              cornerRadius = CornerRadius(3f, 3f),
            )
          }
        }
      }
    }
  }
}
