package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.filled.SportsScore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CricketMatch
import com.example.data.model.EntitlementFeature
import com.example.data.model.LocalMatchRecord
import com.example.data.model.MatchCategory
import com.example.data.model.MatchStatus
import com.example.data.model.PaginatedLiveMatches
import com.example.data.model.TeamTintKey
import com.example.data.model.TournamentRecord
import com.example.ui.components.BallOutcomeChip
import com.example.ui.components.LiveBadge
import com.example.ui.components.ManhattanChartCard
import com.example.ui.components.PinScoreButton
import com.example.ui.components.ProAnalyticsGateCard
import com.example.ui.components.RunRatePill
import com.example.ui.components.TeamCrestBadge
import com.example.ui.components.TeamScoreRow
import com.example.ui.components.ViewTournamentActionButton
import com.example.ui.components.WagonWheelCard
import com.example.ui.components.WormAndMomentumCard
import com.example.ui.theme.WicketXScoreTypography
import com.example.ui.theme.WicketXThemeTokens
import com.example.ui.viewmodel.WicketXUserDashboard

@Composable
fun MatchesTabScreen(
  dashboard: WicketXUserDashboard,
  onOpenMatchCentre: (CricketMatch) -> Unit,
  onToggleReminder: (String) -> Unit,
  onTogglePin: (String) -> Unit,
  onOpenLocalScorer: (String?) -> Unit,
  onDeleteLocalMatch: (String) -> Unit,
  onViewTournament: (TournamentRecord) -> Unit = {},
  pinnedMatchIds: Set<String> = emptySet(),
) {
  val colors = WicketXThemeTokens.colors
  var filterIndex by rememberSaveable { mutableIntStateOf(0) }
  var selectedCategory by remember { mutableStateOf(MatchCategory.ALL) }
  val filterTabs = listOf("Live", "All", "Upcoming", "Completed", "Abandoned", "My Club")

  val publicMatches = remember(dashboard.publicMatches) { dashboard.publicMatches.distinctBy { it.id } }
  val totalLiveCount = remember(publicMatches) { publicMatches.count { it.status == "live" } }

  val displayedMatches =
    remember(publicMatches, filterIndex, selectedCategory, dashboard.account.userId, dashboard.accessRole) {
      when (filterIndex) {
        0 -> {
          val live = publicMatches.filter { it.status == "live" }
          if (selectedCategory == MatchCategory.ALL || selectedCategory == MatchCategory.DOMESTIC) {
            live
          } else {
            emptyList()
          }
        }
        1 -> publicMatches
        2 -> publicMatches.filter { it.status == "upcoming" }
        3 -> publicMatches.filter { it.status == "completed" }
        4 -> publicMatches.filter { it.status == "abandoned" }
        else -> publicMatches.filter { dashboard.canManageMatch(it) }
      }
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
          .testTag("live_cricket_matches_list"),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
          border = BorderStroke(1.dp, colors.outlineVariant),
          shape = MaterialTheme.shapes.large,
        ) {
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .background(
                  Brush.horizontalGradient(
                    listOf(
                      colors.primaryContainer.copy(alpha = 0.45f),
                      colors.surfaceContainer,
                    )
                  )
                )
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                LiveBadge(stringResource(id = R.string.live_now_count, totalLiveCount))
                Surface(
                  color = colors.pitchBlack,
                  shape = RoundedCornerShape(6.dp),
                ) {
                  Text(
                    text = "${dashboard.globalStats.totalMatches} TOTAL",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp).testTag("matches_total_count_badge"),
                  )
                }
              }
              Text(
                text = stringResource(id = R.string.live_cricket_matches_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = stringResource(id = R.string.live_matches_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Button(
              onClick = { onOpenLocalScorer(null) },
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = colors.neonGreen,
                  contentColor = colors.onNeonGreen,
                ),
              shape = MaterialTheme.shapes.small,
              modifier =
                Modifier
                  .minimumInteractiveComponentSize()
                  .testTag("matches_new_club_score_button"),
            ) {
              Icon(imageVector = Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Score", style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }

      item {
        LazyRow(
          modifier = Modifier.testTag("matches_filter_row"),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(filterTabs.indices.toList()) { index ->
            val selected = filterIndex == index
            FilterChip(
              selected = selected,
              onClick = { filterIndex = index },
              label = { Text(filterTabs[index], style = MaterialTheme.typography.labelLarge) },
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
              modifier = Modifier.testTag("matches_filter_${filterTabs[index]}"),
            )
          }
        }
      }

      if (filterIndex == 0) {
        item {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(MatchCategory.entries) { category ->
              val selected = selectedCategory == category
              FilterChip(
                selected = selected,
                onClick = { selectedCategory = category },
                label = { Text(category.label, style = MaterialTheme.typography.labelLarge) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = colors.primaryContainer,
                    selectedLabelColor = colors.onPrimaryContainer,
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
                modifier = Modifier.testTag("live_category_chip_${category.name}"),
              )
            }
          }
        }
      }

      if (displayedMatches.isNotEmpty()) {
        item {
          Text(
            text =
              when (filterIndex) {
                0 -> "Global Live Matches (${displayedMatches.size})"
                1 -> "All Global Matches (${displayedMatches.size})"
                2 -> "Upcoming Matches (${displayedMatches.size})"
                3 -> "Completed Matches (${displayedMatches.size})"
                4 -> "Abandoned Matches (${displayedMatches.size})"
                else -> "My Scored Matches (${displayedMatches.size})"
              },
            style = MaterialTheme.typography.titleLarge,
            color = colors.neonGreen,
          )
        }
        items(displayedMatches, key = { it.id }) { matchRecord ->
          val canManage = dashboard.canManageMatch(matchRecord)
          val isPinned =
            pinnedMatchIds.contains(matchRecord.id) ||
              dashboard.account.pinnedMatchId == matchRecord.id ||
              dashboard.account.pinnedMatchId == "local:${matchRecord.id}"
          val associatedTournament =
            remember(matchRecord.id, matchRecord.tournamentId, matchRecord.tournamentName, dashboard.publicTournaments) {
              matchRecord.resolveAssociatedTournament(dashboard.publicTournaments)
            }
          LocalClubMatchRowCard(
            record = matchRecord,
            canManage = canManage,
            isPinned = isPinned,
            onTogglePin = { onTogglePin(matchRecord.id) },
            onOpen = { onOpenMatchCentre(matchRecord.toCricketMatch()) },
            onScore = { onOpenLocalScorer(matchRecord.id) },
            onDelete = { onDeleteLocalMatch(matchRecord.id) },
            associatedTournament = associatedTournament,
            onViewTournament = onViewTournament,
          )
        }
      } else {
        item {
          Card(
            modifier = Modifier.fillMaxWidth().testTag("live_matches_empty_card"),
            colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
            border = BorderStroke(1.dp, colors.outlineVariant),
            shape = MaterialTheme.shapes.large,
          ) {
            Column(
              modifier = Modifier.padding(20.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.SportsCricket,
                contentDescription = null,
                tint = colors.neonGreen,
                modifier = Modifier.size(32.dp),
              )
              Text(
                text =
                  when {
                    filterIndex == 0 && publicMatches.isEmpty() -> "0 live matches in the global feed"
                    filterIndex == 0 && selectedCategory != MatchCategory.ALL ->
                      stringResource(id = R.string.no_live_matches_category, selectedCategory.label)
                    filterIndex == 0 -> "0 live matches right now (${publicMatches.size} total in All)"
                    filterIndex == 1 -> "0 matches in the global database"
                    filterIndex == 2 -> "0 upcoming matches"
                    filterIndex == 3 -> "0 completed matches yet"
                    filterIndex == 4 -> "0 abandoned matches"
                    else -> "You haven't created any matches yet"
                  },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              if (filterIndex == 5 && publicMatches.isNotEmpty()) {
                Text(
                  text = "${publicMatches.size} public match(es) from other scorers are available in the All tab.",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.onSurfaceVariant,
                )
              }
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (filterIndex == 0 && selectedCategory != MatchCategory.ALL) {
                  OutlinedButton(
                    onClick = { selectedCategory = MatchCategory.ALL },
                    border = BorderStroke(1.dp, colors.neonGreen),
                    modifier = Modifier.testTag("reset_live_category_button"),
                  ) {
                    Text(
                      text = stringResource(id = R.string.show_all_live),
                      color = colors.neonGreen,
                    )
                  }
                } else {
                  Button(
                    onClick = { onOpenLocalScorer(null) },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
                    modifier = Modifier.testTag("empty_matches_score_cta"),
                  ) {
                    Icon(Icons.Filled.SportsScore, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Score Match")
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
fun AllLiveMatchesScreen(
  paginatedLiveMatches: PaginatedLiveMatches,
  dashboard: WicketXUserDashboard,
  onLoadMore: () -> Unit,
  onOpenMatchCentre: (CricketMatch) -> Unit,
  onTogglePin: (String) -> Unit,
  onOpenLocalScorer: (String?) -> Unit,
  onDeleteLocalMatch: (String) -> Unit,
  onViewTournament: (TournamentRecord) -> Unit = {},
  onBack: () -> Unit,
  pinnedMatchIds: Set<String> = emptySet(),
) {
  BackHandler(onBack = onBack)

  val colors = WicketXThemeTokens.colors
  var selectedCategory by remember { mutableStateOf(MatchCategory.ALL) }
  val listState = rememberLazyListState()

  val activeLiveRecords =
    remember(paginatedLiveMatches.matches) {
      paginatedLiveMatches.matches
        .filter { it.status == "live" }
        .distinctBy { it.id }
    }
  val displayedRecords =
    remember(activeLiveRecords, selectedCategory) {
      if (selectedCategory == MatchCategory.ALL || selectedCategory == MatchCategory.DOMESTIC) {
        activeLiveRecords
      } else {
        emptyList()
      }
    }

  LaunchedEffect(listState, paginatedLiveMatches.hasMore, displayedRecords.size) {
    snapshotFlow {
      val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
      val total = listState.layoutInfo.totalItemsCount
      lastVisible to total
    }.collect { (lastVisible, total) ->
      if (paginatedLiveMatches.hasMore && total > 0 && lastVisible >= total - 3) {
        onLoadMore()
      }
    }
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
              modifier = Modifier.size(48.dp).testTag("all_live_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(id = R.string.cd_back),
                tint = MaterialTheme.colorScheme.onSurface,
              )
            }
            Column {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = stringResource(id = R.string.all_live_matches_title),
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                LiveBadge(stringResource(id = R.string.live_now_count, activeLiveRecords.size))
              }
              Text(
                text = "Live Matches: ${activeLiveRecords.size}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.testTag("all_live_count_text"),
              )
            }
          }
          Spacer(modifier = Modifier.width(8.dp))
          Button(
            onClick = { onOpenLocalScorer(null) },
            colors =
              ButtonDefaults.buttonColors(
                containerColor = colors.neonGreen,
                contentColor = colors.onNeonGreen,
              ),
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("all_live_score_button"),
          ) {
            Icon(imageVector = Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Score", style = MaterialTheme.typography.labelLarge)
          }
        }
      }

      LazyColumn(
        state = listState,
        modifier =
          Modifier
            .fillMaxSize()
            .testTag("all_live_matches_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          LazyRow(
            modifier = Modifier.testTag("all_live_category_row"),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(MatchCategory.entries) { category ->
              val selected = selectedCategory == category
              FilterChip(
                selected = selected,
                onClick = { selectedCategory = category },
                label = { Text(category.label, style = MaterialTheme.typography.labelLarge) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = colors.primaryContainer,
                    selectedLabelColor = colors.onPrimaryContainer,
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
                modifier = Modifier.testTag("all_live_category_chip_${category.name}"),
              )
            }
          }
        }

        if (displayedRecords.isEmpty()) {
          item {
            Card(
              modifier = Modifier.fillMaxWidth().testTag("all_live_matches_empty_card"),
              colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
              border = BorderStroke(1.dp, colors.outlineVariant),
              shape = MaterialTheme.shapes.large,
            ) {
              Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.SportsCricket,
                  contentDescription = null,
                  tint = colors.neonGreen,
                  modifier = Modifier.size(34.dp),
                )
                Text(
                  text = "Live Matches: 0",
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text =
                    if (activeLiveRecords.isEmpty()) {
                      "No real matches are currently live in the global database. New live scores stream here automatically."
                    } else {
                      stringResource(id = R.string.no_live_matches_category, selectedCategory.label)
                    },
                  style = MaterialTheme.typography.bodyMedium,
                  color = colors.onSurfaceVariant,
                )
                if (activeLiveRecords.isNotEmpty() && selectedCategory != MatchCategory.ALL) {
                  OutlinedButton(
                    onClick = { selectedCategory = MatchCategory.ALL },
                    border = BorderStroke(1.dp, colors.neonGreen),
                    modifier = Modifier.testTag("all_live_reset_category_button"),
                  ) {
                    Text(
                      text = stringResource(id = R.string.show_all_live),
                      color = colors.neonGreen,
                    )
                  }
                } else {
                  Button(
                    onClick = { onOpenLocalScorer(null) },
                    colors =
                      ButtonDefaults.buttonColors(
                        containerColor = colors.neonGreen,
                        contentColor = colors.onNeonGreen,
                      ),
                    modifier = Modifier.testTag("all_live_empty_score_button"),
                  ) {
                    Icon(Icons.Filled.SportsScore, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(id = R.string.score_match))
                  }
                }
              }
            }
          }
        } else {
          items(displayedRecords, key = { it.id }) { matchRecord ->
            val canManage = dashboard.canManageMatch(matchRecord)
            val isPinned =
              pinnedMatchIds.contains(matchRecord.id) ||
                dashboard.account.pinnedMatchId == matchRecord.id ||
                dashboard.account.pinnedMatchId == "local:${matchRecord.id}"
            val associatedTournament =
              remember(matchRecord.id, matchRecord.tournamentId, matchRecord.tournamentName, dashboard.publicTournaments) {
                matchRecord.resolveAssociatedTournament(dashboard.publicTournaments)
              }
            LocalClubMatchRowCard(
              record = matchRecord,
              canManage = canManage,
              isPinned = isPinned,
              onTogglePin = { onTogglePin(matchRecord.id) },
              onOpen = { onOpenMatchCentre(matchRecord.toCricketMatch()) },
              onScore = { onOpenLocalScorer(matchRecord.id) },
              onDelete = { onDeleteLocalMatch(matchRecord.id) },
              associatedTournament = associatedTournament,
              onViewTournament = onViewTournament,
            )
          }

          if (paginatedLiveMatches.hasMore) {
            item {
              OutlinedButton(
                onClick = onLoadMore,
                border = BorderStroke(1.dp, colors.neonGreen),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth().testTag("all_live_load_more_button"),
              ) {
                Text(
                  text = stringResource(id = R.string.load_more_live_matches),
                  style = MaterialTheme.typography.labelLarge,
                  color = colors.neonGreen,
                  fontWeight = FontWeight.Bold,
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
private fun LocalClubMatchRowCard(
  record: LocalMatchRecord,
  canManage: Boolean,
  isPinned: Boolean,
  onTogglePin: () -> Unit,
  onOpen: () -> Unit,
  onScore: () -> Unit,
  onDelete: () -> Unit,
  associatedTournament: TournamentRecord? = null,
  onViewTournament: ((TournamentRecord) -> Unit)? = null,
) {
  val colors = WicketXThemeTokens.colors
  val isLive = record.status == "live"
  val crr = record.activeCrr()
  val rrr = record.chaseRrr()
  Card(
    onClick = onOpen,
    modifier =
      Modifier
        .fillMaxWidth()
        .testTag("local_match_card_${record.id}"),
    colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
    border = BorderStroke(1.dp, if (isPinned) colors.neonGreen.copy(alpha = 0.7f) else colors.outlineVariant),
    shape = MaterialTheme.shapes.large,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = record.matchTitle,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          val subtitleText =
            listOfNotNull(
              record.venue.takeIf { it.isNotBlank() },
              record.tournamentName.takeIf { it.isNotBlank() },
              record.creatorName.takeIf { it.isNotBlank() }?.let { "By $it" },
            ).joinToString(" · ")
          if (subtitleText.isNotBlank()) {
            Text(
              text = subtitleText,
              style = MaterialTheme.typography.bodySmall,
              color = colors.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          if (isLive) {
            PinScoreButton(
              isPinned = isPinned,
              onClick = onTogglePin,
              testTag = "pin_local_match_${record.id}",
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
          if (canManage) {
            IconButton(
              onClick = onDelete,
              modifier = Modifier.size(48.dp).testTag("delete_local_match_${record.id}"),
            ) {
              Icon(
                imageVector = Icons.Filled.Delete,
                contentDescription = "Delete match",
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }

      LocalTeamScoreLine(
        name = record.teamAName,
        shortCode = record.teamAName.take(3).uppercase(),
        runs = record.teamARuns,
        wickets = record.teamAWickets,
        overs = record.oversDisplay(record.teamABalls),
        yetToBat = record.status == "upcoming",
        isActiveBatting = isLive && record.battingTeamIndex == 1L,
        tintKey = TeamTintKey.CLUB,
      )
      LocalTeamScoreLine(
        name = record.teamBName,
        shortCode = record.teamBName.take(3).uppercase(),
        runs = record.teamBRuns,
        wickets = record.teamBWickets,
        overs = record.oversDisplay(record.teamBBalls),
        yetToBat = record.status == "upcoming" || (record.inningsNumber < 2L && record.teamBBalls == 0L && record.teamBRuns == 0L),
        isActiveBatting = isLive && record.battingTeamIndex == 2L,
        tintKey = TeamTintKey.RCB,
      )

      if (isLive) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          RunRatePill(
            label = stringResource(id = R.string.crr_short),
            value = crr,
            accentColor = colors.neonGreen,
          )
          if (rrr != null) {
            RunRatePill(
              label = stringResource(id = R.string.rrr_short),
              value = rrr,
              accentColor = colors.warning,
            )
          }
          Spacer(modifier = Modifier.weight(1f))
          Surface(
            color = colors.surfaceContainerHigh,
            shape = RoundedCornerShape(6.dp),
          ) {
            Text(
              text = "${record.totalOvers} OV",
              style = MaterialTheme.typography.labelSmall,
              color = colors.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = record.resultText,
          style = MaterialTheme.typography.bodySmall,
          color =
            when (record.status) {
              "abandoned" -> colors.warning
              "upcoming" -> colors.onSurfaceVariant
              else -> colors.neonGreen
            },
          modifier = Modifier.weight(1f),
        )
        if (canManage && (isLive || record.status == "upcoming")) {
          OutlinedButton(
            onClick = onScore,
            border = BorderStroke(1.dp, colors.neonGreen),
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.testTag("score_local_match_${record.id}"),
          ) {
            Text(
              text = if (record.status == "upcoming") "Start" else "Score",
              style = MaterialTheme.typography.labelLarge,
              color = colors.neonGreen,
            )
          }
        }
      }

      if (isLive && record.recentBalls.isNotEmpty()) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = stringResource(id = R.string.recent_label),
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
          )
          record.recentBalls.takeLast(6).forEach { ball ->
            BallOutcomeChip(token = ball)
          }
        }
      }

      if (isLive && associatedTournament != null && onViewTournament != null) {
        HorizontalDivider(color = colors.outlineVariant)
        ViewTournamentActionButton(
          tournamentName = associatedTournament.name,
          onClick = { onViewTournament(associatedTournament) },
          testTag = "view_tournament_button_${record.id}",
        )
      }
    }
  }
}

@Composable
private fun LocalTeamScoreLine(
  name: String,
  shortCode: String,
  runs: Long,
  wickets: Long,
  overs: String,
  yetToBat: Boolean,
  isActiveBatting: Boolean,
  tintKey: TeamTintKey,
) {
  val colors = WicketXThemeTokens.colors
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.weight(1f),
    ) {
      TeamCrestBadge(shortCode = shortCode, tintKey = tintKey)
      Text(
        text = name,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = if (isActiveBatting) FontWeight.Bold else FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    if (yetToBat) {
      Text(
        text = "Yet to bat",
        style = MaterialTheme.typography.bodySmall,
        color = colors.onSurfaceVariant,
      )
    } else {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = "$runs/$wickets",
          style = if (isActiveBatting) WicketXScoreTypography.ScoreMd else WicketXScoreTypography.ScoreSm,
          color = if (isActiveBatting) colors.neonGreen else MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = stringResource(id = R.string.overs_format, overs),
          style = WicketXScoreTypography.ScoreSm,
          color = colors.onSurfaceVariant,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchCentreScreen(
  match: CricketMatch,
  dashboard: WicketXUserDashboard,
  onTogglePin: (String) -> Unit,
  onBack: () -> Unit,
  onOpenUpgrade: () -> Unit,
  onViewTournament: (TournamentRecord) -> Unit = {},
  pinnedMatchIds: Set<String> = emptySet(),
) {
  BackHandler(onBack = onBack)

  val colors = WicketXThemeTokens.colors
  var selectedTab by rememberSaveable { mutableIntStateOf(0) }
  val tabs = listOf("Scorecard", "Commentary", "Pro Analytics", "H2H")

  val hasPro = dashboard.hasFeature(EntitlementFeature.WAGON_WHEEL)
  val hasPremium = dashboard.hasFeature(EntitlementFeature.ADVANCED_H2H)
  val associatedTournament =
    remember(match.id, match.tournamentId, match.seriesName, dashboard.publicMatches, dashboard.publicTournaments) {
      val dbRecord = dashboard.publicMatches.firstOrNull { it.id == match.id }
      if (dbRecord != null) {
        dbRecord.resolveAssociatedTournament(dashboard.publicTournaments)
      } else {
        val cleanId = match.tournamentId.trim()
        val cleanSeries = match.seriesName.trim()
        when {
          cleanId.isNotEmpty() -> dashboard.publicTournaments.firstOrNull { it.id == cleanId }
          cleanSeries.isNotEmpty() -> dashboard.publicTournaments.firstOrNull { it.name.trim().equals(cleanSeries, ignoreCase = true) }
          else -> null
        }
      }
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
      // Match Header Bar
      Surface(color = colors.pitchBlack) {
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 10.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            IconButton(
              onClick = onBack,
              modifier = Modifier.size(44.dp).testTag("match_centre_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(id = R.string.cd_back),
                tint = MaterialTheme.colorScheme.onSurface,
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = match.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "${match.seriesName} · ${match.venue}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              when (match.status) {
                MatchStatus.LIVE -> {
                  val isMatchPinned =
                    pinnedMatchIds.contains(match.id) ||
                      dashboard.account.pinnedMatchId == match.id ||
                      dashboard.account.pinnedMatchId == "local:${match.id}"
                  PinScoreButton(
                    isPinned = isMatchPinned,
                    onClick = { onTogglePin(match.id) },
                    testTag = "match_centre_pin_button",
                    labelOverride =
                      stringResource(
                        id = if (isMatchPinned) R.string.pinned_to_notifications_cta else R.string.pin_live_score_cta,
                      ),
                  )
                  LiveBadge(match.statusBadge)
                }
                MatchStatus.UPCOMING -> {
                  Surface(color = colors.surfaceContainerHigh, shape = RoundedCornerShape(6.dp)) {
                    Text(
                      text = match.statusBadge,
                      style = MaterialTheme.typography.labelSmall,
                      color = colors.warning,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                  }
                }
                MatchStatus.COMPLETED -> {
                  Surface(color = colors.primaryContainer, shape = RoundedCornerShape(6.dp)) {
                    Text(
                      text = match.statusBadge,
                      style = MaterialTheme.typography.labelSmall,
                      color = colors.onPrimaryContainer,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                  }
                }
                MatchStatus.ABANDONED -> {
                  Surface(color = colors.error.copy(alpha = 0.2f), shape = RoundedCornerShape(6.dp)) {
                    Text(
                      text = match.statusBadge,
                      style = MaterialTheme.typography.labelSmall,
                      color = colors.liveDot,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                  }
                }
              }
            }
          }

          TeamScoreRow(team = match.teamA, isPrimaryScore = true)
          TeamScoreRow(team = match.teamB, isPrimaryScore = true)
          Text(
            text = match.summaryLine,
            style = MaterialTheme.typography.titleMedium,
            color = colors.neonGreen,
          )
          if (match.recentBalls.isNotEmpty()) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              match.recentBalls.take(6).forEach { BallOutcomeChip(it) }
            }
          }
          if (match.status == MatchStatus.LIVE && associatedTournament != null) {
            ViewTournamentActionButton(
              tournamentName = associatedTournament.name,
              onClick = { onViewTournament(associatedTournament) },
              testTag = "match_centre_view_tournament_button",
            )
          }
        }
      }

      SecondaryTabRow(
        selectedTabIndex = selectedTab,
        containerColor = colors.pitchBlack,
        contentColor = colors.neonGreen,
      ) {
        tabs.forEachIndexed { idx, title ->
          Tab(
            selected = selectedTab == idx,
            onClick = { selectedTab = idx },
            text = {
              Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            },
            modifier = Modifier.testTag("match_centre_tab_${title.lowercase().replace(' ', '_')}"),
          )
        }
      }

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        when (selectedTab) {
          0 -> {
            item {
              Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
                border = BorderStroke(1.dp, colors.outlineVariant),
                shape = MaterialTheme.shapes.large,
              ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Text(
                    text = "${match.teamA.name} Batting",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Row(modifier = Modifier.fillMaxWidth()) {
                    Text("Batter", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, modifier = Modifier.weight(2.2f))
                    Text("R", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, modifier = Modifier.weight(0.6f))
                    Text("B", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, modifier = Modifier.weight(0.6f))
                    Text("4s", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, modifier = Modifier.weight(0.5f))
                    Text("6s", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, modifier = Modifier.weight(0.5f))
                    Text("SR", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, modifier = Modifier.weight(0.9f))
                  }
                  HorizontalDivider(color = colors.outlineVariant)
                  if (match.battingCard.isEmpty()) {
                    Text(
                      text = "Full scorecard updates when play begins.",
                      style = MaterialTheme.typography.bodyMedium,
                      color = colors.onSurfaceVariant,
                    )
                  } else {
                    match.battingCard.forEach { batter ->
                      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                          Text(
                            text = batter.name + if (batter.isNotOut) "*" else "",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (batter.isNotOut) colors.neonGreen else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(2.2f),
                          )
                          Text("${batter.runs}", style = WicketXScoreTypography.ScoreSm, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(0.6f))
                          Text("${batter.balls}", style = WicketXScoreTypography.ScoreSm, color = colors.onSurfaceVariant, modifier = Modifier.weight(0.6f))
                          Text("${batter.fours}", style = WicketXScoreTypography.ScoreSm, color = colors.onSurfaceVariant, modifier = Modifier.weight(0.5f))
                          Text("${batter.sixes}", style = WicketXScoreTypography.ScoreSm, color = colors.onSurfaceVariant, modifier = Modifier.weight(0.5f))
                          Text(batter.strikeRate, style = WicketXScoreTypography.ScoreSm, color = colors.onSurfaceVariant, modifier = Modifier.weight(0.9f))
                        }
                        Text(
                          text = batter.dismissal,
                          style = MaterialTheme.typography.bodySmall,
                          color = colors.onSurfaceVariant,
                        )
                      }
                      HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
                    }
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
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Text(
                    text = "${match.teamB.name} Bowling",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Row(modifier = Modifier.fillMaxWidth()) {
                    Text("Bowler", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, modifier = Modifier.weight(2.2f))
                    Text("O", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, modifier = Modifier.weight(0.7f))
                    Text("R", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, modifier = Modifier.weight(0.7f))
                    Text("W", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, modifier = Modifier.weight(0.6f))
                    Text("ECO", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, modifier = Modifier.weight(0.9f))
                  }
                  HorizontalDivider(color = colors.outlineVariant)
                  if (match.bowlingCard.isEmpty()) {
                    Text(
                      text = "Bowling figures will appear here during play.",
                      style = MaterialTheme.typography.bodyMedium,
                      color = colors.onSurfaceVariant,
                    )
                  } else {
                    match.bowlingCard.forEach { bowler ->
                      Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(bowler.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(2.2f))
                        Text(bowler.overs, style = WicketXScoreTypography.ScoreSm, color = colors.onSurfaceVariant, modifier = Modifier.weight(0.7f))
                        Text("${bowler.runs}", style = WicketXScoreTypography.ScoreSm, color = colors.onSurfaceVariant, modifier = Modifier.weight(0.7f))
                        Text("${bowler.wickets}", style = WicketXScoreTypography.ScoreSm, color = colors.neonGreen, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.6f))
                        Text(bowler.economy, style = WicketXScoreTypography.ScoreSm, color = colors.onSurfaceVariant, modifier = Modifier.weight(0.9f))
                      }
                      HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
                    }
                  }
                }
              }
            }
          }

          1 -> {
            if (match.commentary.isEmpty()) {
              item {
                Card(
                  modifier = Modifier.fillMaxWidth(),
                  colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
                  border = BorderStroke(1.dp, colors.outlineVariant),
                ) {
                  Text(
                    text = "Ball-by-ball commentary opens shortly before the first delivery.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                  )
                }
              }
            } else {
              items(match.commentary) { ball ->
                Card(
                  modifier = Modifier.fillMaxWidth(),
                  colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
                  border = BorderStroke(1.dp, colors.outlineVariant),
                ) {
                  Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top,
                  ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                      Text(
                        text = ball.overBall,
                        style = WicketXScoreTypography.ScoreSm,
                        color = colors.onSurfaceVariant,
                      )
                      BallOutcomeChip(ball.badge)
                    }
                    Text(
                      text = ball.summary,
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                      modifier = Modifier.weight(1f),
                    )
                  }
                }
              }
            }
          }

          2 -> {
            val analytics = match.analytics
            if (!hasPro) {
              item {
                ProAnalyticsGateCard(
                  title = "WicketX Pro Analytics Locked",
                  requiredTierLabel = "WicketX Pro (₹11/mo or ₹99/yr)",
                  description = "Upgrade to WicketX Pro to unlock Wagon Wheel, Manhattan Chart, Worm Chart, and Match Momentum Graphs for live fixtures.",
                  onUpgradeClick = onOpenUpgrade,
                )
              }
            } else if (analytics == null) {
              item {
                Card(
                  modifier = Modifier.fillMaxWidth(),
                  colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
                  border = BorderStroke(1.dp, colors.outlineVariant),
                ) {
                  Text(
                    text = "Pro visual charts generate once first-innings ball tracking data is available.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                  )
                }
              }
            } else {
              item { WagonWheelCard(shots = analytics.wagonWheelShots) }
              item { ManhattanChartCard(overs = analytics.manhattanOvers) }
              item {
                WormAndMomentumCard(
                  wormA = analytics.wormTeamA,
                  wormB = analytics.wormTeamB,
                  momentum = analytics.momentumByOver,
                  teamALabel = match.teamA.code,
                  teamBLabel = match.teamB.code,
                )
              }
            }
          }

          3 -> {
            val h2h = match.analytics?.h2hSummary
            if (!hasPremium) {
              item {
                ProAnalyticsGateCard(
                  title = "WicketX Premium H2H & Deep Insights",
                  requiredTierLabel = "WicketX Premium (₹399/yr)",
                  description = "Unlock advanced head-to-head series breakdown, historical win probability curves, deep player comparison, and priority support.",
                  onUpgradeClick = onOpenUpgrade,
                )
              }
            } else if (h2h == null) {
              item {
                Card(
                  modifier = Modifier.fillMaxWidth(),
                  colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
                  border = BorderStroke(1.dp, colors.outlineVariant),
                ) {
                  Text(
                    text = "Historical Head-to-Head breakdown is available for bilateral international and IPL fixtures.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                  )
                }
              }
            } else {
              item {
                Card(
                  modifier = Modifier.fillMaxWidth(),
                  colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
                  border = BorderStroke(1.dp, colors.premiumGold.copy(alpha = 0.6f)),
                  shape = MaterialTheme.shapes.large,
                ) {
                  Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                      text = "Premium Head-to-Head · ${h2h.teamACode} vs ${h2h.teamBCode}",
                      style = MaterialTheme.typography.headlineMedium,
                      color = colors.premiumGold,
                    )
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Column {
                        Text("Played", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                        Text("${h2h.totalMatches}", style = WicketXScoreTypography.ScoreLg, color = MaterialTheme.colorScheme.onSurface)
                      }
                      Column {
                        Text("${h2h.teamACode} Wins", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                        Text("${h2h.teamAWins}", style = WicketXScoreTypography.ScoreLg, color = colors.neonGreen)
                      }
                      Column {
                        Text("${h2h.teamBCode} Wins", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                        Text("${h2h.teamBWins}", style = WicketXScoreTypography.ScoreLg, color = colors.warning)
                      }
                    }
                    HorizontalDivider(color = colors.outlineVariant)
                    Text(
                      text = "Avg 1st Innings: ${h2h.avgFirstInningsScore} · Highest Chase: ${h2h.highestChase}",
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = h2h.momentumNote,
                      style = MaterialTheme.typography.bodyMedium,
                      color = colors.onPrimaryContainer,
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
}
