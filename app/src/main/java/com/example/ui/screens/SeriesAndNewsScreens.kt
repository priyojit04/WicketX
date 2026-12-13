package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.NewsArticle
import com.example.data.repository.CricketCatalogData
import com.example.ui.components.TeamCrestBadge
import com.example.ui.theme.WicketXScoreTypography
import com.example.ui.theme.WicketXThemeTokens

@Composable
fun SeriesTabScreen(
  initialSeriesId: String?,
  onPlayTournamentMatch: (tournamentName: String) -> Unit = {},
) {
  val colors = WicketXThemeTokens.colors
  var selectedId by remember(initialSeriesId) {
    mutableStateOf(initialSeriesId ?: CricketCatalogData.seriesList.first().id)
  }
  val activeSeries =
    CricketCatalogData.seriesList.firstOrNull { it.id == selectedId }
      ?: CricketCatalogData.seriesList.first()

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
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        Text(
          text = "Series & Points Tables",
          style = MaterialTheme.typography.headlineLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(CricketCatalogData.seriesList) { series ->
            val selected = series.id == activeSeries.id
            FilterChip(
              selected = selected,
              onClick = { selectedId = series.id },
              label = { Text("${series.name} (${series.formatTag})", style = MaterialTheme.typography.labelLarge) },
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
              modifier = Modifier.testTag("series_chip_${series.id}"),
            )
          }
        }
      }

      item {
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
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = activeSeries.name,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Surface(color = colors.primaryContainer, shape = RoundedCornerShape(6.dp)) {
                Text(
                  text = activeSeries.formatTag,
                  style = MaterialTheme.typography.labelSmall,
                  color = colors.onPrimaryContainer,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }
            Text(
              text = activeSeries.seasonSummary,
              style = MaterialTheme.typography.bodyMedium,
              color = colors.onSurfaceVariant,
            )
            Text(
              text = activeSeries.fixtureNote,
              style = MaterialTheme.typography.labelLarge,
              color = colors.neonGreen,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
              onClick = { onPlayTournamentMatch(activeSeries.name) },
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

      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
          border = BorderStroke(1.dp, colors.outlineVariant),
          shape = MaterialTheme.shapes.large,
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
              text = "Standings",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Row(modifier = Modifier.fillMaxWidth()) {
              Text("#", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, modifier = Modifier.weight(0.4f))
              Text("Team", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, modifier = Modifier.weight(1.8f))
              Text("P", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, modifier = Modifier.weight(0.5f))
              Text("W", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, modifier = Modifier.weight(0.5f))
              Text("L", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, modifier = Modifier.weight(0.5f))
              Text("Pts", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, modifier = Modifier.weight(0.6f))
              Text("NRR", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, modifier = Modifier.weight(1.0f))
            }
            HorizontalDivider(color = colors.outlineVariant)
            activeSeries.standings.forEach { row ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text("${row.position}", style = WicketXScoreTypography.ScoreSm, color = colors.onSurfaceVariant, modifier = Modifier.weight(0.4f))
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  modifier = Modifier.weight(1.8f),
                ) {
                  TeamCrestBadge(shortCode = row.teamCode, tintKey = row.tintKey, size = 24.dp)
                  Text(row.teamCode, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                }
                Text("${row.played}", style = WicketXScoreTypography.ScoreSm, color = colors.onSurfaceVariant, modifier = Modifier.weight(0.5f))
                Text("${row.won}", style = WicketXScoreTypography.ScoreSm, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(0.5f))
                Text("${row.lost}", style = WicketXScoreTypography.ScoreSm, color = colors.onSurfaceVariant, modifier = Modifier.weight(0.5f))
                Text("${row.points}", style = WicketXScoreTypography.ScoreSm, color = colors.neonGreen, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.6f))
                Text(row.nrr, style = WicketXScoreTypography.ScoreSm, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1.0f))
              }
              HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
            }
          }
        }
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
