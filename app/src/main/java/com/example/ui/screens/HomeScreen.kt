package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CricketMatch
import com.example.data.model.EntitlementFeature
import com.example.data.model.GlobalFeedStats
import com.example.data.model.MatchCategory
import com.example.data.model.MatchStatus
import com.example.data.model.NewsArticle
import com.example.data.model.PlayerProfileRecord
import com.example.data.model.TournamentRecord
import com.example.data.repository.CricketCatalogData
import com.example.ui.components.BallOutcomeChip
import com.example.ui.components.LiveBadge
import com.example.ui.components.MatchCard
import com.example.ui.components.PinScoreButton
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.TeamScoreRow
import com.example.ui.components.ViewTournamentActionButton
import com.example.ui.theme.WicketXScoreTypography
import com.example.ui.theme.WicketXThemeTokens
import com.example.ui.viewmodel.WicketXUserDashboard

@Composable
fun HomeScreen(
  dashboard: WicketXUserDashboard,
  selectedTeamFilter: String,
  selectedLiveCategory: MatchCategory,
  onSelectTeamFilter: (String) -> Unit,
  onEditFavoriteTeams: () -> Unit,
  onSelectLiveCategory: (MatchCategory) -> Unit,
  onOpenMatchCentre: (CricketMatch) -> Unit,
  onToggleReminder: (String) -> Unit,
  onTogglePin: (String) -> Unit,
  onScoreClubMatch: () -> Unit,
  onOpenAllMatches: () -> Unit,
  onOpenAllLiveMatches: () -> Unit = onOpenAllMatches,
  onOpenSeries: (String?) -> Unit,
  onViewTournament: (TournamentRecord) -> Unit = {},
  onOpenPlayer: (PlayerProfileRecord) -> Unit,
  onOpenNewsArticle: (NewsArticle) -> Unit,
  onOpenAllNews: () -> Unit,
  onOpenUpgrade: () -> Unit,
  pinnedMatchIds: Set<String> = emptySet(),
) {
  val colors = WicketXThemeTokens.colors
  val allMatches =
    remember(dashboard.publicMatches) {
      dashboard.publicMatches.map { it.toCricketMatch() }
    }
  val tournamentByMatchId =
    remember(dashboard.publicMatches, dashboard.publicTournaments) {
      dashboard.publicMatches.associate { match ->
        match.id to match.resolveAssociatedTournament(dashboard.publicTournaments)
      }
    }
  val stats = dashboard.globalStats
  val favTeams = dashboard.account.favoriteTeams
  val reminders = dashboard.account.reminderMatchIds

  val teamFilteredMatches =
    remember(allMatches, selectedTeamFilter) {
      if (selectedTeamFilter == "All" || allMatches.isEmpty()) {
        allMatches
      } else {
        val token = selectedTeamFilter.lowercase()
        allMatches.filter { m ->
          m.teamA.name.lowercase().contains(token) ||
            m.teamB.name.lowercase().contains(token) ||
            m.teamA.code.lowercase() == token ||
            m.teamB.code.lowercase() == token ||
            m.title.lowercase().contains(token)
        }.ifEmpty { allMatches }
      }
    }

  val featuredMatch =
    remember(teamFilteredMatches) {
      teamFilteredMatches.firstOrNull { it.featured }
        ?: teamFilteredMatches.firstOrNull { it.status == MatchStatus.LIVE }
        ?: teamFilteredMatches.firstOrNull()
    }

  val liveMatches =
    remember(teamFilteredMatches, selectedLiveCategory) {
      teamFilteredMatches.filter { m ->
        m.status == MatchStatus.LIVE &&
          (selectedLiveCategory == MatchCategory.ALL || m.categories.contains(selectedLiveCategory))
      }
    }
  val totalLiveCount = remember(allMatches) { allMatches.count { it.status == MatchStatus.LIVE } }
  val previewLiveMatches = remember(liveMatches) { liveMatches.take(3) }

  val upcomingMatches =
    remember(teamFilteredMatches) {
      teamFilteredMatches.filter { it.status == MatchStatus.UPCOMING }
    }
  val recentMatches =
    remember(teamFilteredMatches) {
      teamFilteredMatches.filter { it.status == MatchStatus.COMPLETED }
    }
  val isAdFree = dashboard.hasFeature(EntitlementFeature.AD_FREE)

  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier =
        Modifier
          .widthIn(max = 760.dp)
          .fillMaxSize()
          .testTag("home_feed_list"),
      contentPadding = PaddingValues(vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
      // 0. Centralized Global Feed Statistics Strip (visible only when at least one match is LIVE)
      if (stats.liveMatches > 0) {
        item(key = "global_matchday_stats") {
          GlobalStatsSummaryCard(
            stats = stats,
            modifier = Modifier.padding(horizontal = 16.dp),
          )
        }
      }

      // 1. Favorite Teams Quick-Filter Strip
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = stringResource(id = R.string.favorite_teams_title),
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = stringResource(id = R.string.edit_label),
              style = MaterialTheme.typography.labelLarge,
              color = colors.neonGreen,
              modifier =
                Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .clickable(onClick = onEditFavoriteTeams)
                  .padding(horizontal = 8.dp, vertical = 4.dp)
                  .testTag("edit_favorite_teams_button"),
            )
          }
          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            val chips = listOf("All") + favTeams
            items(chips) { team ->
              val selected = selectedTeamFilter == team
              FilterChip(
                selected = selected,
                onClick = { onSelectTeamFilter(team) },
                label = { Text(team, style = MaterialTheme.typography.labelLarge) },
                leadingIcon =
                  if (team != "All") {
                    {
                      Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                      )
                    }
                  } else {
                    null
                  },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = colors.neonGreen,
                    selectedLabelColor = colors.onNeonGreen,
                    selectedLeadingIconColor = colors.onNeonGreen,
                    containerColor = colors.pitchBlack,
                    labelColor = MaterialTheme.colorScheme.onSurface,
                    iconColor = colors.warning,
                  ),
                border =
                  FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = colors.outlineVariant,
                    selectedBorderColor = colors.neonGreen,
                  ),
                modifier = Modifier.testTag("fav_team_chip_$team"),
              )
            }
          }
        }
      }

      // 2. Featured Match Hero Card + 2-column Mini Tiles
      item {
        Column(
          modifier = Modifier.padding(horizontal = 16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = stringResource(id = R.string.featured_match_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          if (featuredMatch != null) {
            FeaturedLiveMatchCard(
              match = featuredMatch,
              isPinned = pinnedMatchIds.contains(featuredMatch.id) ||
                dashboard.account.pinnedMatchId == featuredMatch.id ||
                dashboard.account.pinnedMatchId == "local:${featuredMatch.id}",
              onTogglePin = { onTogglePin(featuredMatch.id) },
              onOpenCentre = { onOpenMatchCentre(featuredMatch) },
              associatedTournament = tournamentByMatchId[featuredMatch.id],
              onViewTournament = onViewTournament,
            )
          } else {
            Card(
              modifier = Modifier.fillMaxWidth().testTag("home_empty_matches_card"),
              colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
              border = BorderStroke(1.dp, colors.outlineVariant),
              shape = MaterialTheme.shapes.large,
            ) {
              Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.SportsCricket,
                    contentDescription = null,
                    tint = colors.neonGreen,
                  )
                  Text(
                    text = "0 Matches in Global Feed",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
                Text(
                  text = "No public matches exist in the database yet. Start scoring a match and it will appear live for all users.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = colors.onSurfaceVariant,
                )
                Button(
                  onClick = onScoreClubMatch,
                  colors =
                    ButtonDefaults.buttonColors(
                      containerColor = colors.neonGreen,
                      contentColor = colors.onNeonGreen,
                    ),
                  shape = MaterialTheme.shapes.small,
                  modifier = Modifier.testTag("home_empty_score_match_button"),
                ) {
                  Icon(imageVector = Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = stringResource(id = R.string.score_match),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            val upcomingPeek = upcomingMatches.firstOrNull()
            val topTournament = dashboard.publicTournaments.firstOrNull()
            MiniHighlightTile(
              badgeText = stringResource(id = R.string.upcoming_badge),
              title = upcomingPeek?.title ?: "0 Upcoming",
              subtitle =
                if (upcomingPeek != null) "Starts ${upcomingPeek.startTime.ifBlank { "Soon" }}"
                else "No scheduled fixtures",
              isAccent = false,
              testTag = "mini_tile_upcoming",
              onClick = {
                if (upcomingPeek != null) onOpenMatchCentre(upcomingPeek) else onOpenAllMatches()
              },
              modifier = Modifier.weight(1f),
            )
            MiniHighlightTile(
              badgeText = stringResource(id = R.string.tournament_badge),
              title = topTournament?.name ?: "0 Tournaments",
              subtitle =
                if (topTournament != null) {
                  "${topTournament.formatTag} · ${topTournament.registeredTeamIds.size}/${topTournament.maxTeams} Teams"
                } else {
                  "No active tournaments"
                },
              isAccent = true,
              testTag = "mini_tile_tournament",
              onClick = { onOpenSeries(topTournament?.id) },
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      // Free-tier non-intrusive Pro Banner (disappears automatically when Ad-Free Pro/Premium is active)
      if (!isAdFree) {
        item {
          Card(
            onClick = onOpenUpgrade,
            modifier =
              Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("ad_free_promo_card"),
            colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
            border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.45f)),
            shape = MaterialTheme.shapes.large,
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.WorkspacePremium,
                    contentDescription = null,
                    tint = colors.neonGreen,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text = "Go Ad-Free & Unlock Pro Charts",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
                Text(
                  text = "Wagon Wheel, Manhattan, Worm & Momentum graphs from ₹11/mo (Demo Mode).",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.onSurfaceVariant,
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = colors.neonGreen,
              )
            }
          }
        }
      }

      // 3. Live Matches + Category Chips (Limited Home Preview + All Live Matches CTA)
      item {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Box(modifier = Modifier.padding(horizontal = 16.dp)) {
            SectionHeaderRow(
              title = "Live Matches: ${liveMatches.size}",
              actionLabel = stringResource(id = R.string.all_live_matches_cta),
              testTag = "home_all_live_matches_link",
              onActionClick = onOpenAllLiveMatches,
            )
          }
          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(MatchCategory.entries) { category ->
              val selected = selectedLiveCategory == category
              FilterChip(
                selected = selected,
                onClick = { onSelectLiveCategory(category) },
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
                modifier = Modifier.testTag("category_chip_${category.name}"),
              )
            }
          }

          if (liveMatches.isEmpty()) {
            Card(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp)
                  .testTag("home_empty_live_matches_card"),
              colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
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
                    imageVector = Icons.Filled.SportsCricket,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = "Live Matches: 0",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
                Text(
                  text =
                    when {
                      totalLiveCount == 0 ->
                        "No matches are live right now. Real-time scores update automatically when play begins."
                      selectedLiveCategory != MatchCategory.ALL ->
                        "0 live matches in ${selectedLiveCategory.label} right now."
                      else ->
                        "0 live matches match your current team filter."
                    },
                  style = MaterialTheme.typography.bodyMedium,
                  color = colors.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  OutlinedButton(
                    onClick = onOpenAllLiveMatches,
                    border = BorderStroke(1.dp, colors.neonGreen),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.testTag("home_all_live_matches_button"),
                  ) {
                    Text(
                      text = stringResource(id = R.string.all_live_matches_cta),
                      style = MaterialTheme.typography.labelLarge,
                      color = colors.neonGreen,
                    )
                  }
                  if (selectedLiveCategory != MatchCategory.ALL && totalLiveCount > 0) {
                    OutlinedButton(
                      onClick = { onSelectLiveCategory(MatchCategory.ALL) },
                      border = BorderStroke(1.dp, colors.outlineVariant),
                      shape = MaterialTheme.shapes.small,
                    ) {
                      Text(
                        text = stringResource(id = R.string.show_all_live),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                    }
                  } else {
                    Button(
                      onClick = onScoreClubMatch,
                      colors =
                        ButtonDefaults.buttonColors(
                          containerColor = colors.neonGreen,
                          contentColor = colors.onNeonGreen,
                        ),
                      shape = MaterialTheme.shapes.small,
                      modifier = Modifier.testTag("home_live_empty_score_button"),
                    ) {
                      Icon(imageVector = Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(
                        text = stringResource(id = R.string.score_match),
                        style = MaterialTheme.typography.labelLarge,
                      )
                    }
                  }
                }
              }
            }
          } else {
            Column(
              modifier = Modifier.padding(horizontal = 16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              previewLiveMatches.forEach { match ->
                MatchCard(
                  match = match,
                  isReminded = reminders.contains(match.id),
                  onOpenCentre = onOpenMatchCentre,
                  onToggleReminder = onToggleReminder,
                  onScoreClubMatch = onScoreClubMatch,
                  isPinned = pinnedMatchIds.contains(match.id) ||
                    dashboard.account.pinnedMatchId == match.id ||
                    dashboard.account.pinnedMatchId == "local:${match.id}",
                  onTogglePin = onTogglePin,
                  associatedTournament = tournamentByMatchId[match.id],
                  onViewTournament = onViewTournament,
                )
              }
              if (liveMatches.size > previewLiveMatches.size) {
                Text(
                  text = "Showing ${previewLiveMatches.size} of ${liveMatches.size} live matches",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.onSurfaceVariant,
                  modifier = Modifier.testTag("home_live_preview_count_note"),
                )
              }
              OutlinedButton(
                onClick = onOpenAllLiveMatches,
                border = BorderStroke(1.dp, colors.neonGreen),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth().testTag("home_all_live_matches_button"),
              ) {
                Text(
                  text = "${stringResource(id = R.string.all_live_matches_cta)} ($totalLiveCount)",
                  style = MaterialTheme.typography.labelLarge,
                  color = colors.neonGreen,
                  fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                  contentDescription = null,
                  tint = colors.neonGreen,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
          }
        }
      }

      // 4. Upcoming Matches
      item {
        Column(
          modifier = Modifier.padding(horizontal = 16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          SectionHeaderRow(
            title = "${stringResource(id = R.string.upcoming_matches_title)} (${upcomingMatches.size})",
            actionLabel = stringResource(id = R.string.schedule_label),
            testTag = "home_upcoming_schedule",
            onActionClick = onOpenAllMatches,
          )
          if (upcomingMatches.isEmpty()) {
            Card(
              modifier = Modifier.fillMaxWidth(),
              colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
              border = BorderStroke(1.dp, colors.outlineVariant),
            ) {
              Text(
                text = "0 upcoming matches scheduled.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(16.dp),
              )
            }
          } else {
            upcomingMatches.forEach { match ->
              MatchCard(
                match = match,
                isReminded = reminders.contains(match.id),
                onOpenCentre = onOpenMatchCentre,
                onToggleReminder = onToggleReminder,
                onScoreClubMatch = onScoreClubMatch,
              )
            }
          }
        }
      }

      // 5. Recent Results
      item {
        Column(
          modifier = Modifier.padding(horizontal = 16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          SectionHeaderRow(
            title = "${stringResource(id = R.string.recent_results_title)} (${recentMatches.size})",
            actionLabel = stringResource(id = R.string.archive_label),
            testTag = "home_recent_archive",
            onActionClick = onOpenAllMatches,
          )
          if (recentMatches.isEmpty()) {
            Card(
              modifier = Modifier.fillMaxWidth(),
              colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
              border = BorderStroke(1.dp, colors.outlineVariant),
            ) {
              Text(
                text = "0 completed results recorded yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(16.dp),
              )
            }
          } else {
            recentMatches.forEach { match ->
              MatchCard(
                match = match,
                isReminded = false,
                onOpenCentre = onOpenMatchCentre,
                onToggleReminder = onToggleReminder,
                onScoreClubMatch = onScoreClubMatch,
              )
            }
          }
        }
      }

      // 6. Trending Now (Real Registered Players from Database)
      item {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Box(modifier = Modifier.padding(horizontal = 16.dp)) {
            SectionHeaderRow(
              title = "${stringResource(id = R.string.trending_now_title)} (${dashboard.publicPlayers.size})",
              actionLabel = stringResource(id = R.string.explore_label),
              testTag = "home_trending_explore",
              onActionClick = {
                val first = dashboard.publicPlayers.firstOrNull()
                if (first != null) onOpenPlayer(first) else onOpenAllMatches()
              },
            )
          }
          if (dashboard.publicPlayers.isEmpty()) {
            Card(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp)
                  .testTag("home_empty_players_card"),
              colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
              border = BorderStroke(1.dp, colors.outlineVariant),
            ) {
              Text(
                text = "0 registered players in the global directory yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(16.dp),
              )
            }
          } else {
            LazyRow(
              contentPadding = PaddingValues(horizontal = 16.dp),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              items(dashboard.publicPlayers, key = { it.playerUniqueId.ifBlank { it.id } }) { player ->
                TrendingPublicPlayerCard(
                  player = player,
                  isFollowed = dashboard.account.favoritePlayers.contains(player.displayName),
                  onClick = { onOpenPlayer(player) },
                )
              }
            }
          }
        }
      }

      // 7. Global Public Tournaments
      item {
        Column(
          modifier = Modifier.padding(horizontal = 16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          SectionHeaderRow(
            title = "${stringResource(id = R.string.popular_tournaments_title)} (${dashboard.publicTournaments.size})",
            actionLabel = stringResource(id = R.string.all_series_label),
            testTag = "home_tournaments_all",
            onActionClick = { onOpenSeries(null) },
          )
          if (dashboard.publicTournaments.isEmpty()) {
            Card(
              onClick = { onOpenSeries(null) },
              modifier = Modifier.fillMaxWidth().testTag("home_empty_tournaments_card"),
              colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
              border = BorderStroke(1.dp, colors.outlineVariant),
              shape = MaterialTheme.shapes.large,
            ) {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = "0 Public Tournaments",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "No tournaments created yet. Open Series to host a new public tournament.",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.onSurfaceVariant,
                )
              }
            }
          } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              dashboard.publicTournaments.take(4).chunked(2).forEach { rowItems ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  rowItems.forEach { tournament ->
                    PublicTournamentHighlightCard(
                      tournament = tournament,
                      onClick = { onOpenSeries(tournament.id) },
                      modifier = Modifier.weight(1f),
                    )
                  }
                  if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                  }
                }
              }
            }
          }
        }
      }

      // 8. Latest Cricket News
      item {
        Column(
          modifier = Modifier.padding(horizontal = 16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          SectionHeaderRow(
            title = stringResource(id = R.string.latest_news_title),
            actionLabel = stringResource(id = R.string.more_news_label),
            testTag = "home_more_news",
            onActionClick = onOpenAllNews,
          )
          CricketCatalogData.newsArticles.take(2).forEach { article ->
            NewsHeadlineCard(article = article, onClick = { onOpenNewsArticle(article) })
          }
        }
      }
    }
  }
}

@Composable
private fun GlobalStatsSummaryCard(
  stats: GlobalFeedStats,
  modifier: Modifier = Modifier,
) {
  val colors = WicketXThemeTokens.colors
  Card(
    modifier = modifier.fillMaxWidth().testTag("global_stats_card"),
    colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
    border = BorderStroke(1.dp, colors.outlineVariant),
    shape = MaterialTheme.shapes.large,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Global Matchday Stats",
          style = MaterialTheme.typography.titleMedium,
          color = colors.neonGreen,
        )
        Text(
          text = "${stats.totalTeams} Teams · ${stats.totalPlayers} Players",
          style = MaterialTheme.typography.labelSmall,
          color = colors.onSurfaceVariant,
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        GlobalStatCell(
          label = "Matches",
          value = "${stats.totalMatches}",
          testTag = "global_stat_matches",
          modifier = Modifier.weight(1f),
        )
        GlobalStatCell(
          label = "Live",
          value = "${stats.liveMatches}",
          testTag = "global_stat_live",
          highlight = stats.liveMatches > 0,
          modifier = Modifier.weight(1f),
        )
        GlobalStatCell(
          label = "Tournaments",
          value = "${stats.totalTournaments}",
          testTag = "global_stat_tournaments",
          modifier = Modifier.weight(1f),
        )
        GlobalStatCell(
          label = "Total Runs",
          value = "${stats.totalRuns}",
          testTag = "global_stat_runs",
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun GlobalStatCell(
  label: String,
  value: String,
  testTag: String,
  highlight: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val colors = WicketXThemeTokens.colors
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    Text(
      text = value,
      style = WicketXScoreTypography.ScoreMd,
      color = if (highlight) colors.neonGreen else MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.testTag(testTag),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = colors.onSurfaceVariant,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun FeaturedLiveMatchCard(
  match: CricketMatch,
  isPinned: Boolean,
  onTogglePin: () -> Unit,
  onOpenCentre: () -> Unit,
  associatedTournament: TournamentRecord? = null,
  onViewTournament: ((TournamentRecord) -> Unit)? = null,
) {
  val colors = WicketXThemeTokens.colors
  Card(
    onClick = onOpenCentre,
    modifier =
      Modifier
        .fillMaxWidth()
        .testTag("featured_match_card"),
    colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
    border = BorderStroke(1.dp, if (isPinned) colors.neonGreen.copy(alpha = 0.7f) else colors.outlineVariant),
    shape = MaterialTheme.shapes.large,
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f),
        ) {
          when (match.status) {
            MatchStatus.LIVE -> LiveBadge(match.statusBadge)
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
          Text(
            text = match.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          if (match.status == MatchStatus.LIVE) {
            PinScoreButton(
              isPinned = isPinned,
              onClick = onTogglePin,
              testTag = "featured_pin_button",
            )
          }
          Surface(
            color = colors.surfaceContainerHigh,
            shape = RoundedCornerShape(6.dp),
          ) {
            Text(
              text = match.formatLabel,
              style = MaterialTheme.typography.labelSmall,
              color = colors.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
      }

      TeamScoreRow(team = match.teamA, isPrimaryScore = true)
      TeamScoreRow(team = match.teamB, isPrimaryScore = true)

      Text(
        text = match.summaryLine,
        style = MaterialTheme.typography.titleMedium,
        color = if (match.status == MatchStatus.ABANDONED) colors.warning else colors.neonGreen,
      )

      if (match.crr.isNotBlank() || match.rrr.isNotBlank()) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (match.crr.isNotBlank()) {
            Surface(
              color = colors.pitchBlack,
              shape = RoundedCornerShape(8.dp),
            ) {
              Text(
                text = "CRR ${match.crr}",
                style = WicketXScoreTypography.ScoreSm,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
          }
          if (match.rrr.isNotBlank()) {
            Surface(
              color = colors.pitchBlack,
              shape = RoundedCornerShape(8.dp),
            ) {
              Text(
                text = "RRR ${match.rrr}",
                style = WicketXScoreTypography.ScoreSm,
                color = colors.warning,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
          }
        }
      }

      if (match.recentBalls.isNotEmpty()) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = "Recent:",
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
          )
          match.recentBalls.take(6).forEach { ball ->
            BallOutcomeChip(token = ball)
          }
        }
      }

      HorizontalDivider(color = colors.outlineVariant)

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = match.keyPerformers,
          style = MaterialTheme.typography.bodySmall,
          color = colors.onSurfaceVariant,
          modifier = Modifier.weight(1f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Button(
          onClick = onOpenCentre,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = colors.neonGreen,
              contentColor = colors.onNeonGreen,
            ),
          shape = MaterialTheme.shapes.small,
          modifier = Modifier.testTag("featured_match_centre_button"),
        ) {
          Text(
            text = stringResource(id = R.string.match_centre_cta),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
          )
        }
      }

      if (match.status == MatchStatus.LIVE && associatedTournament != null && onViewTournament != null) {
        ViewTournamentActionButton(
          tournamentName = associatedTournament.name,
          onClick = { onViewTournament(associatedTournament) },
          testTag = "view_tournament_featured_button",
        )
      }
    }
  }
}

@Composable
private fun MiniHighlightTile(
  badgeText: String,
  title: String,
  subtitle: String,
  isAccent: Boolean,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = WicketXThemeTokens.colors
  Card(
    onClick = onClick,
    modifier = modifier.testTag(testTag),
    colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
    border = BorderStroke(1.dp, colors.outlineVariant),
    shape = MaterialTheme.shapes.medium,
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Surface(
        color = if (isAccent) colors.primaryContainer else colors.surfaceContainerHigh,
        shape = RoundedCornerShape(6.dp),
      ) {
        Text(
          text = badgeText,
          style = MaterialTheme.typography.labelSmall,
          color = if (isAccent) colors.onPrimaryContainer else colors.warning,
          modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = colors.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun TrendingPublicPlayerCard(
  player: PlayerProfileRecord,
  isFollowed: Boolean,
  onClick: () -> Unit,
) {
  val colors = WicketXThemeTokens.colors
  val initials =
    player.displayName
      .trim()
      .split(" ")
      .filter { it.isNotBlank() }
      .take(2)
      .joinToString("") { it.first().uppercase() }
      .ifBlank { "WX" }
  Card(
    onClick = onClick,
    modifier =
      Modifier
        .width(168.dp)
        .testTag("player_card_${player.playerUniqueId.ifBlank { player.id }}"),
    colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
    border = BorderStroke(1.dp, if (isFollowed) colors.neonGreen else colors.outlineVariant),
    shape = MaterialTheme.shapes.large,
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier
              .size(38.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(colors.surfaceContainerHigh),
        ) {
          Text(
            text = initials,
            style = MaterialTheme.typography.titleMedium,
            color = colors.neonGreen,
            fontWeight = FontWeight.Bold,
          )
        }
        if (isFollowed) {
          Icon(
            imageVector = Icons.Filled.Star,
            contentDescription = null,
            tint = colors.warning,
            modifier = Modifier.size(16.dp),
          )
        }
      }
      Text(
        text = player.displayName.ifBlank { player.playerUniqueId },
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = "${player.totalRuns}R · ${player.wickets}W",
        style = WicketXScoreTypography.ScoreSm,
        color = colors.neonGreen,
      )
    }
  }
}

@Composable
private fun PublicTournamentHighlightCard(
  tournament: TournamentRecord,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = WicketXThemeTokens.colors
  Card(
    onClick = onClick,
    modifier = modifier.testTag("tournament_card_${tournament.id}"),
    colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
    border = BorderStroke(1.dp, colors.outlineVariant),
    shape = MaterialTheme.shapes.large,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Icon(
          imageVector = if (tournament.formatTag == "T20") Icons.Filled.EmojiEvents else Icons.Filled.Public,
          contentDescription = null,
          tint = colors.neonGreen,
          modifier = Modifier.size(20.dp),
        )
        Surface(
          color = colors.surfaceContainerHigh,
          shape = RoundedCornerShape(6.dp),
        ) {
          Text(
            text = tournament.formatTag,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
          )
        }
      }
      Text(
        text = tournament.name,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = "${tournament.venue.ifBlank { "Open Ground" }} · ${tournament.registeredTeamIds.size}/${tournament.maxTeams} Teams",
        style = MaterialTheme.typography.bodySmall,
        color = colors.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun NewsHeadlineCard(
  article: NewsArticle,
  onClick: () -> Unit,
) {
  val colors = WicketXThemeTokens.colors
  Card(
    onClick = onClick,
    modifier =
      Modifier
        .fillMaxWidth()
        .testTag("news_card_${article.id}"),
    colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
    border = BorderStroke(1.dp, colors.outlineVariant),
    shape = MaterialTheme.shapes.large,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Text(
        text = "${article.categoryTag} · ${article.timeAgo}",
        style = MaterialTheme.typography.labelSmall,
        color = colors.neonGreen,
      )
      Text(
        text = article.headline,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = article.summary,
        style = MaterialTheme.typography.bodyMedium,
        color = colors.onSurfaceVariant,
      )
    }
  }
}
