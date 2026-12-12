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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Public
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
import com.example.data.model.MatchCategory
import com.example.data.model.MatchStatus
import com.example.data.model.NewsArticle
import com.example.data.model.PlayerProfile
import com.example.data.model.TournamentSeries
import com.example.data.repository.CricketCatalogData
import com.example.ui.components.BallOutcomeChip
import com.example.ui.components.LiveBadge
import com.example.ui.components.MatchCard
import com.example.ui.components.PinScoreButton
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.TeamScoreRow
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
  onOpenSeries: (String?) -> Unit,
  onOpenPlayer: (PlayerProfile) -> Unit,
  onOpenNewsArticle: (NewsArticle) -> Unit,
  onOpenAllNews: () -> Unit,
  onOpenUpgrade: () -> Unit,
) {
  val colors = WicketXThemeTokens.colors
  val allMatches = CricketCatalogData.matches
  val favTeams = dashboard.account.favoriteTeams
  val reminders = dashboard.account.reminderMatchIds

  val teamFilteredMatches =
    if (selectedTeamFilter == "All") {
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

  val featuredMatch =
    teamFilteredMatches.firstOrNull { it.featured }
      ?: teamFilteredMatches.firstOrNull { it.status == MatchStatus.LIVE }
      ?: allMatches.first()

  val liveMatches =
    teamFilteredMatches.filter { m ->
      m.status == MatchStatus.LIVE &&
        (selectedLiveCategory == MatchCategory.ALL || m.categories.contains(selectedLiveCategory))
    }

  val upcomingMatches = teamFilteredMatches.filter { it.status == MatchStatus.UPCOMING }
  val recentMatches = teamFilteredMatches.filter { it.status == MatchStatus.COMPLETED }
  val isAdFree = dashboard.hasFeature(EntitlementFeature.AD_FREE)

  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier =
        Modifier
          .widthIn(max = 760.dp)
          .fillMaxSize(),
      contentPadding = PaddingValues(vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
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
          FeaturedLiveMatchCard(
            match = featuredMatch,
            isPinned = dashboard.account.pinnedMatchId == featuredMatch.id,
            onTogglePin = { onTogglePin(featuredMatch.id) },
            onOpenCentre = { onOpenMatchCentre(featuredMatch) },
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            val upcomingPeek = upcomingMatches.firstOrNull() ?: allMatches.first { it.status == MatchStatus.UPCOMING }
            val topSeries = CricketCatalogData.seriesList.first()
            MiniHighlightTile(
              badgeText = stringResource(id = R.string.upcoming_badge),
              title = upcomingPeek.title,
              subtitle = "Starts ${upcomingPeek.startTime}",
              isAccent = false,
              testTag = "mini_tile_upcoming",
              onClick = { onOpenMatchCentre(upcomingPeek) },
              modifier = Modifier.weight(1f),
            )
            MiniHighlightTile(
              badgeText = stringResource(id = R.string.tournament_badge),
              title = topSeries.name,
              subtitle = "Points & NRR",
              isAccent = true,
              testTag = "mini_tile_tournament",
              onClick = { onOpenSeries(topSeries.id) },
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

      // 3. Live Matches + Category Chips
      item {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Box(modifier = Modifier.padding(horizontal = 16.dp)) {
            SectionHeaderRow(
              title = stringResource(id = R.string.live_matches_title),
              actionLabel = stringResource(id = R.string.see_all),
              testTag = "home_live_see_all",
              onActionClick = onOpenAllMatches,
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
                  .padding(horizontal = 16.dp),
              colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
              border = BorderStroke(1.dp, colors.outlineVariant),
            ) {
              Text(
                text = "No live matches in ${selectedLiveCategory.label} right now. Check All or upcoming fixtures.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(16.dp),
              )
            }
          } else {
            Column(
              modifier = Modifier.padding(horizontal = 16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              liveMatches.forEach { match ->
                MatchCard(
                  match = match,
                  isReminded = reminders.contains(match.id),
                  onOpenCentre = onOpenMatchCentre,
                  onToggleReminder = onToggleReminder,
                  onScoreClubMatch = onScoreClubMatch,
                  isPinned = dashboard.account.pinnedMatchId == match.id,
                  onTogglePin = onTogglePin,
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
            title = stringResource(id = R.string.upcoming_matches_title),
            actionLabel = stringResource(id = R.string.schedule_label),
            testTag = "home_upcoming_schedule",
            onActionClick = onOpenAllMatches,
          )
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

      // 5. Recent Results
      item {
        Column(
          modifier = Modifier.padding(horizontal = 16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          SectionHeaderRow(
            title = stringResource(id = R.string.recent_results_title),
            actionLabel = stringResource(id = R.string.archive_label),
            testTag = "home_recent_archive",
            onActionClick = onOpenAllMatches,
          )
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

      // 6. Trending Now (Players)
      item {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Box(modifier = Modifier.padding(horizontal = 16.dp)) {
            SectionHeaderRow(
              title = stringResource(id = R.string.trending_now_title),
              actionLabel = stringResource(id = R.string.explore_label),
              testTag = "home_trending_explore",
              onActionClick = { onOpenPlayer(CricketCatalogData.trendingPlayers.first()) },
            )
          }
          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(CricketCatalogData.trendingPlayers) { player ->
              TrendingPlayerCard(
                player = player,
                isFollowed = dashboard.account.favoritePlayers.contains(player.name),
                onClick = { onOpenPlayer(player) },
              )
            }
          }
        }
      }

      // 7. Popular Tournaments
      item {
        Column(
          modifier = Modifier.padding(horizontal = 16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          SectionHeaderRow(
            title = stringResource(id = R.string.popular_tournaments_title),
            actionLabel = stringResource(id = R.string.all_series_label),
            testTag = "home_tournaments_all",
            onActionClick = { onOpenSeries(null) },
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            CricketCatalogData.seriesList.forEach { series ->
              TournamentHighlightCard(
                series = series,
                onClick = { onOpenSeries(series.id) },
                modifier = Modifier.weight(1f),
              )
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
private fun FeaturedLiveMatchCard(
  match: CricketMatch,
  isPinned: Boolean,
  onTogglePin: () -> Unit,
  onOpenCentre: () -> Unit,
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
          LiveBadge(match.statusBadge)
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
          PinScoreButton(
            isPinned = isPinned,
            onClick = onTogglePin,
            testTag = "featured_pin_button",
          )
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
        color = colors.neonGreen,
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
private fun TrendingPlayerCard(
  player: PlayerProfile,
  isFollowed: Boolean,
  onClick: () -> Unit,
) {
  val colors = WicketXThemeTokens.colors
  Card(
    onClick = onClick,
    modifier =
      Modifier
        .width(168.dp)
        .testTag("player_card_${player.id}"),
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
            text = player.initials,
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
        text = player.name,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = player.liveHighlight,
        style = WicketXScoreTypography.ScoreSm,
        color = colors.neonGreen,
      )
    }
  }
}

@Composable
private fun TournamentHighlightCard(
  series: TournamentSeries,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = WicketXThemeTokens.colors
  Card(
    onClick = onClick,
    modifier = modifier.testTag("tournament_card_${series.id}"),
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
          imageVector = if (series.formatTag == "T20") Icons.Filled.EmojiEvents else Icons.Filled.Public,
          contentDescription = null,
          tint = colors.neonGreen,
          modifier = Modifier.size(20.dp),
        )
        Surface(
          color = colors.surfaceContainerHigh,
          shape = RoundedCornerShape(6.dp),
        ) {
          Text(
            text = series.formatTag,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
          )
        }
      }
      Text(
        text = series.name,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = series.subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = colors.onSurfaceVariant,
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
