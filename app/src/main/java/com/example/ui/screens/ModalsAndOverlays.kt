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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CricketMatch
import com.example.data.model.EntitlementFeature
import com.example.data.model.NewsArticle
import com.example.data.model.PlayerProfileRecord
import com.example.data.model.TournamentRecord
import com.example.data.repository.CricketCatalogData
import com.example.data.update.AppUpdateState
import com.example.ui.components.MatchCard
import com.example.ui.theme.WicketXScoreTypography
import com.example.ui.theme.WicketXThemeTokens
import com.example.ui.viewmodel.WicketXUserDashboard

@Composable
fun SignInRequiredDialog(
  actionLabel: String?,
  onSignIn: () -> Unit,
  onCreateAccount: () -> Unit,
  onDismiss: () -> Unit,
) {
  val colors = WicketXThemeTokens.colors
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = colors.surfaceContainer,
    icon = {
      Icon(
        imageVector = Icons.Filled.Lock,
        contentDescription = null,
        tint = colors.neonGreen,
        modifier = Modifier.size(28.dp),
      )
    },
    title = {
      Text(
        text = stringResource(id = R.string.auth_prompt_title),
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.testTag("auth_prompt_title"),
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (!actionLabel.isNullOrBlank()) {
          Surface(
            color = colors.primaryContainer.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.45f)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "Action requires account: $actionLabel",
              style = MaterialTheme.typography.labelLarge,
              color = colors.neonGreen,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            )
          }
        }
        Text(
          text = stringResource(id = R.string.auth_prompt_message),
          style = MaterialTheme.typography.bodyMedium,
          color = colors.onSurfaceVariant,
        )
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Button(
            onClick = onSignIn,
            colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("auth_prompt_sign_in_button"),
          ) {
            Text(
              text = stringResource(id = R.string.auth_prompt_sign_in),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
          }
          OutlinedButton(
            onClick = onCreateAccount,
            border = BorderStroke(1.dp, colors.neonGreen),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("auth_prompt_create_account_button"),
          ) {
            Text(
              text = stringResource(id = R.string.auth_prompt_create_account),
              style = MaterialTheme.typography.titleSmall,
              color = colors.neonGreen,
            )
          }
        }
      }
    },
    confirmButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.testTag("auth_prompt_dismiss_button"),
      ) {
        Text("Keep Exploring as Guest", color = colors.onSurfaceVariant)
      }
    },
  )
}

@Composable
fun SearchModalScreen(
  query: String,
  onQueryChange: (String) -> Unit,
  dashboard: WicketXUserDashboard,
  onOpenMatch: (CricketMatch) -> Unit,
  onToggleReminder: (String) -> Unit = {},
  onScoreClubMatch: () -> Unit = {},
  onOpenTournament: (TournamentRecord) -> Unit = {},
  onOpenPlayer: (PlayerProfileRecord) -> Unit,
  onOpenArticle: (NewsArticle) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val colors = WicketXThemeTokens.colors
  val q = query.trim().lowercase()

  val allPublicMatches =
    remember(dashboard.publicMatches) {
      dashboard.publicMatches.map { it.toCricketMatch() }
    }
  val matchedFixtures =
    allPublicMatches.filter {
      q.isEmpty() ||
        it.title.lowercase().contains(q) ||
        it.teamA.name.lowercase().contains(q) ||
        it.teamB.name.lowercase().contains(q) ||
        it.seriesName.lowercase().contains(q)
    }
  val matchedTournaments =
    dashboard.publicTournaments.filter {
      q.isEmpty() ||
        it.name.lowercase().contains(q) ||
        it.formatTag.lowercase().contains(q) ||
        it.venue.lowercase().contains(q) ||
        it.organizerName.lowercase().contains(q)
    }
  val matchedTeams =
    dashboard.publicTeams.filter {
      q.isEmpty() ||
        it.name.lowercase().contains(q) ||
        it.shortCode.lowercase().contains(q) ||
        it.city.lowercase().contains(q) ||
        it.captainName.lowercase().contains(q)
    }
  val matchedPublicPlayers =
    dashboard.publicPlayers.filter {
      q.isEmpty() ||
        it.displayName.lowercase().contains(q) ||
        it.playerUniqueId.lowercase().contains(q) ||
        it.roleLabel.lowercase().contains(q)
    }
  val matchedNews =
    CricketCatalogData.newsArticles.filter {
      q.isEmpty() || it.headline.lowercase().contains(q) || it.categoryTag.lowercase().contains(q)
    }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
      Surface(color = colors.pitchBlack) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          IconButton(onClick = onBack, modifier = Modifier.size(48.dp).testTag("search_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(id = R.string.cd_back), tint = MaterialTheme.colorScheme.onSurface)
          }
          OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Search tournaments, teams, players, matches...") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("search_query_input"),
          )
        }
      }

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        if (matchedTournaments.isNotEmpty()) {
          item { Text("Public Tournaments", style = MaterialTheme.typography.titleLarge, color = colors.neonGreen) }
          items(matchedTournaments, key = { "search_t_${it.id}" }) { tournament ->
            Card(
              onClick = { onOpenTournament(tournament) },
              modifier = Modifier.fillMaxWidth().testTag("search_tournament_${tournament.id}"),
              colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
              border = BorderStroke(1.dp, colors.outlineVariant),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = colors.neonGreen)
                  Column {
                    Text(tournament.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                      text = "${tournament.formatTag} · ${tournament.venue.ifBlank { "Open Venue" }} · ${tournament.registeredTeamIds.size}/${tournament.maxTeams} Teams",
                      style = MaterialTheme.typography.bodySmall,
                      color = colors.onSurfaceVariant,
                    )
                  }
                }
                Text(tournament.status.uppercase(), style = MaterialTheme.typography.labelSmall, color = colors.neonGreen)
              }
            }
          }
        }
        if (matchedTeams.isNotEmpty()) {
          item { Text("Public Teams", style = MaterialTheme.typography.titleLarge, color = colors.neonGreen) }
          items(matchedTeams, key = { "search_team_${it.id}" }) { team ->
            Card(
              onClick = {
                val firstTournament = dashboard.publicTournaments.firstOrNull { team.tournamentIds.contains(it.id) }
                if (firstTournament != null) {
                  onOpenTournament(firstTournament)
                }
              },
              modifier = Modifier.fillMaxWidth(),
              colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
              border = BorderStroke(1.dp, colors.outlineVariant),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  Icon(Icons.Filled.Groups, contentDescription = null, tint = colors.neonGreen)
                  Column {
                    Text("${team.name} (${team.shortCode})", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                      text = "${team.city.ifBlank { "Club Side" }} · Capt: ${team.captainName.ifBlank { "TBA" }}",
                      style = MaterialTheme.typography.bodySmall,
                      color = colors.onSurfaceVariant,
                    )
                  }
                }
                Text("${team.rosterPlayerIds.size} IDs", style = MaterialTheme.typography.labelSmall, color = colors.neonGreen)
              }
            }
          }
        }
        if (matchedPublicPlayers.isNotEmpty()) {
          item { Text("Registered Player Profiles", style = MaterialTheme.typography.titleLarge, color = colors.neonGreen) }
          items(matchedPublicPlayers, key = { "search_pub_p_${it.playerUniqueId}" }) { profile ->
            Card(
              onClick = { onOpenPlayer(profile) },
              modifier = Modifier.fillMaxWidth(),
              colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
              border = BorderStroke(1.dp, colors.outlineVariant),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  Icon(Icons.Filled.Badge, contentDescription = null, tint = colors.neonGreen)
                  Column {
                    Text(profile.displayName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text("${profile.playerUniqueId} · ${profile.roleLabel}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                  }
                }
                Text("${profile.totalRuns}R · ${profile.wickets}W", style = WicketXScoreTypography.ScoreSm, color = colors.neonGreen)
              }
            }
          }
        }
        if (matchedFixtures.isNotEmpty()) {
          item { Text("Matches", style = MaterialTheme.typography.titleLarge, color = colors.neonGreen) }
          items(matchedFixtures, key = { "search_${it.id}" }) { match ->
            MatchCard(
              match = match,
              isReminded = dashboard.account.reminderMatchIds.contains(match.id),
              onOpenCentre = onOpenMatch,
              onToggleReminder = onToggleReminder,
              onScoreClubMatch = onScoreClubMatch,
            )
          }
        }
        if (matchedNews.isNotEmpty()) {
          item { Text("News", style = MaterialTheme.typography.titleLarge, color = colors.neonGreen) }
          items(matchedNews, key = { "search_n_${it.id}" }) { article ->
            NewsHeadlineCard(article = article, onClick = { onOpenArticle(article) })
          }
        }
        if (
          matchedTournaments.isEmpty() &&
          matchedTeams.isEmpty() &&
          matchedPublicPlayers.isEmpty() &&
          matchedFixtures.isEmpty() &&
          matchedNews.isEmpty()
        ) {
          item {
            Card(
              modifier = Modifier.fillMaxWidth(),
              colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
              border = BorderStroke(1.dp, colors.outlineVariant),
            ) {
              Text(
                text = "No tournaments, teams, players, or matches found for \"$query\".",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(16.dp),
              )
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FavoriteTeamsEditorDialog(
  currentTeams: List<String>,
  onSave: (List<String>) -> Unit,
  onDismiss: () -> Unit,
) {
  val colors = WicketXThemeTokens.colors
  var selected by remember(currentTeams) { mutableStateOf(currentTeams) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = colors.surfaceContainer,
    title = { Text("Edit Favorite Teams", color = MaterialTheme.colorScheme.onSurface) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "Choose up to 10 teams to pin on your Home scoreboard strip.",
          style = MaterialTheme.typography.bodySmall,
          color = colors.onSurfaceVariant,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          CricketCatalogData.availableTeams.forEach { team ->
            val isOn = selected.contains(team)
            FilterChip(
              selected = isOn,
              onClick = {
                selected =
                  if (isOn) selected.filterNot { it == team }
                  else (selected + team).take(10)
              },
              label = { Text(team) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = colors.neonGreen,
                  selectedLabelColor = colors.onNeonGreen,
                  containerColor = colors.pitchBlack,
                  labelColor = MaterialTheme.colorScheme.onSurface,
                ),
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSave(selected.ifEmpty { listOf("India") })
          onDismiss()
        },
        colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
        modifier = Modifier.testTag("save_favorite_teams_button"),
      ) {
        Text("Save Teams")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}

@Composable
fun NotificationsDialog(
  dashboard: WicketXUserDashboard,
  onOpenUpgrade: () -> Unit = {},
  onDismiss: () -> Unit,
) {
  val colors = WicketXThemeTokens.colors
  val livePublicMatches = dashboard.publicMatches.filter { it.status == "live" }.take(3)
  val recentPublicMatches =
    if (livePublicMatches.isNotEmpty()) livePublicMatches
    else dashboard.publicMatches.take(3)

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = colors.surfaceContainer,
    title = {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = colors.neonGreen)
        Text("Match Alerts", color = MaterialTheme.colorScheme.onSurface)
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Global Live Feed", style = MaterialTheme.typography.titleMedium, color = colors.neonGreen)
        if (recentPublicMatches.isEmpty()) {
          Text(
            text = "• 0 live matches right now. Alerts appear automatically when matches are active.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
          )
        } else {
          recentPublicMatches.forEach { m ->
            Text(
              text = "• ${m.matchTitle}: ${m.resultText.ifBlank { "${m.teamARuns}/${m.teamAWickets}" }}",
              style = MaterialTheme.typography.bodySmall,
            )
          }
        }
        if (dashboard.account.reminderMatchIds.isNotEmpty()) {
          Text(
            text = "Saved Match Reminders: ${dashboard.account.reminderMatchIds.size} fixture(s)",
            style = MaterialTheme.typography.labelLarge,
            color = colors.warning,
          )
        }
        HorizontalDivider(color = colors.outlineVariant)
        Text(
          text = "Live Score Pin, Team/Tournament Auto-Follow & Match Alerts: Free for all users",
          style = MaterialTheme.typography.labelLarge,
          color = colors.neonGreen,
        )
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text("Close") }
    },
  )
}

@Composable
fun PublicPlayerDetailDialog(
  player: PlayerProfileRecord,
  comparisonCandidates: List<PlayerProfileRecord>,
  isFollowed: Boolean,
  hasPremiumComparison: Boolean,
  onToggleFollow: () -> Unit,
  onOpenUpgrade: () -> Unit,
  onDismiss: () -> Unit,
) {
  val colors = WicketXThemeTokens.colors
  var compareMode by remember { mutableStateOf(false) }
  val comparisonPlayer =
    comparisonCandidates.firstOrNull { it.playerUniqueId != player.playerUniqueId }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = colors.surfaceContainer,
    title = {
      Column {
        Text(player.displayName.ifBlank { player.playerUniqueId }, color = MaterialTheme.colorScheme.onSurface)
        Text("${player.playerUniqueId} · ${player.roleLabel}", style = MaterialTheme.typography.bodySmall, color = colors.neonGreen)
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Column {
            Text("Matches", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            Text("${player.matchesPlayed}", style = WicketXScoreTypography.ScoreMd)
          }
          Column {
            Text("Runs", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            Text("${player.totalRuns}", style = WicketXScoreTypography.ScoreMd)
          }
          Column {
            Text("Avg / SR", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            Text("${player.averageDisplay()} / ${player.strikeRateDisplay()}", style = WicketXScoreTypography.ScoreSm, color = colors.neonGreen)
          }
        }
        Text(
          text = "High Score: ${player.highScore} · 4s/6s: ${player.fours}/${player.sixes} · Wickets: ${player.wickets} (Eco ${player.bowlingEconomyDisplay()})",
          style = WicketXScoreTypography.ScoreSm,
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (player.lastTournamentName.isNotBlank()) {
          Text("Last Tournament: ${player.lastTournamentName}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }

        HorizontalDivider(color = colors.outlineVariant)

        if (compareMode) {
          if (hasPremiumComparison) {
            if (comparisonPlayer != null) {
              Text(
                text = "Premium Deep Comparison vs ${comparisonPlayer.displayName}",
                style = MaterialTheme.typography.titleMedium,
                color = colors.premiumGold,
              )
              Text(
                text = "${player.displayName}: Avg ${player.averageDisplay()} · SR ${player.strikeRateDisplay()}\n${comparisonPlayer.displayName}: Avg ${comparisonPlayer.averageDisplay()} · SR ${comparisonPlayer.strikeRateDisplay()}",
                style = WicketXScoreTypography.ScoreSm,
                color = MaterialTheme.colorScheme.onSurface,
              )
            } else {
              Text(
                text = "Need at least 2 registered players in the database to compare.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
              )
            }
          } else {
            Text(
              text = "Deep Player Comparison & Career Insights require WicketX Premium (₹399/year).",
              style = MaterialTheme.typography.bodySmall,
              color = colors.warning,
            )
            Button(
              onClick = {
                onDismiss()
                onOpenUpgrade()
              },
              colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
            ) {
              Text("Upgrade to Premium")
            }
          }
        } else {
          OutlinedButton(
            onClick = { compareMode = true },
            border = BorderStroke(1.dp, colors.outline),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Icon(Icons.AutoMirrored.Filled.CompareArrows, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Compare Career Insights")
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = onToggleFollow,
        colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
      ) {
        Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(if (isFollowed) "Following" else "Follow")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Close") }
    },
  )
}

@Composable
fun NewsArticleReaderScreen(
  article: NewsArticle,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val colors = WicketXThemeTokens.colors
  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
      Surface(color = colors.pitchBlack) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          IconButton(onClick = onBack, modifier = Modifier.size(44.dp).testTag("article_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(id = R.string.cd_back), tint = MaterialTheme.colorScheme.onSurface)
          }
          Text(
            text = "${article.categoryTag} · ${article.venueTag}",
            style = MaterialTheme.typography.titleMedium,
            color = colors.neonGreen,
          )
        }
      }
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        item {
          Text(
            text = article.headline,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        item {
          Text(
            text = "By ${article.author} · ${article.timeAgo}",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(4.dp))
          HorizontalDivider(color = colors.outlineVariant)
        }
        item {
          Text(
            text = article.summary,
            style = MaterialTheme.typography.titleLarge,
            color = colors.onPrimaryContainer,
          )
        }
        items(article.bodyParagraphs) { paragraph ->
          Text(
            text = paragraph,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }
  }
}

@Composable
fun AppUpdateDialog(
  updateState: AppUpdateState.UpdateAvailable,
  onUpdateNow: (String) -> Unit,
  onViewRelease: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val colors = WicketXThemeTokens.colors
  val targetUrl = updateState.downloadUrl ?: updateState.releaseUrl

  AlertDialog(
    onDismissRequest = onDismiss,
    modifier = Modifier.testTag("app_update_dialog"),
    containerColor = colors.darkNavy,
    titleContentColor = MaterialTheme.colorScheme.onSurface,
    textContentColor = colors.onSurfaceVariant,
    icon = {
      Icon(
        imageVector = Icons.Filled.SystemUpdate,
        contentDescription = null,
        tint = colors.neonGreen,
        modifier = Modifier.size(30.dp),
      )
    },
    title = {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "WicketX Update Available",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "v${updateState.currentVersion} → v${updateState.latestVersion}",
          style = WicketXScoreTypography.ScoreSm,
          color = colors.neonGreen,
          modifier = Modifier.testTag("app_update_version_diff"),
        )
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = updateState.releaseTitle,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Surface(
          color = colors.pitchBlack,
          border = BorderStroke(1.dp, colors.outlineVariant),
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier.fillMaxWidth().heightIn(max = 180.dp),
        ) {
          Column(
            modifier =
              Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
          ) {
            Text(
              text = updateState.releaseNotes,
              style = MaterialTheme.typography.bodySmall,
              color = colors.onSurfaceVariant,
            )
          }
        }
        Text(
          text = "Source: ${updateState.sourceLabel}",
          style = MaterialTheme.typography.labelSmall,
          color = colors.onSurfaceVariant,
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onUpdateNow(targetUrl) },
        colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
        modifier = Modifier.testTag("app_update_now_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.OpenInNew,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
          text = if (updateState.downloadUrl != null) "Download Update" else "Update Now",
          fontWeight = FontWeight.Bold,
        )
      }
    },
    dismissButton = {
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        if (updateState.downloadUrl != null) {
          TextButton(
            onClick = { onViewRelease(updateState.releaseUrl) },
            modifier = Modifier.testTag("app_update_release_notes_button"),
          ) {
            Text("Release Page", color = colors.neonGreen)
          }
        }
        TextButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("app_update_later_button"),
        ) {
          Text("Later", color = colors.onSurfaceVariant)
        }
      }
    },
  )
}

