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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CricketMatch
import com.example.data.model.EntitlementFeature
import com.example.data.model.NewsArticle
import com.example.data.model.PlayerProfile
import com.example.data.model.PlayerProfileRecord
import com.example.data.model.TournamentRecord
import com.example.data.repository.CricketCatalogData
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
  onOpenPlayer: (PlayerProfile) -> Unit,
  onOpenArticle: (NewsArticle) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val colors = WicketXThemeTokens.colors
  val q = query.trim().lowercase()
  var inspectedPublicPlayer by remember { mutableStateOf<PlayerProfileRecord?>(null) }

  if (inspectedPublicPlayer != null) {
    val p = inspectedPublicPlayer!!
    AlertDialog(
      onDismissRequest = { inspectedPublicPlayer = null },
      containerColor = colors.surfaceContainer,
      title = {
        Column {
          Text(p.displayName, color = MaterialTheme.colorScheme.onSurface)
          Text("${p.playerUniqueId} · ${p.roleLabel}", style = MaterialTheme.typography.labelLarge, color = colors.neonGreen)
        }
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Matches: ${p.matchesPlayed} · Runs: ${p.totalRuns} · High: ${p.highScore}", style = WicketXScoreTypography.ScoreSm)
          Text("Avg: ${p.averageDisplay()} · SR: ${p.strikeRateDisplay()} · 4s/6s: ${p.fours}/${p.sixes}", style = WicketXScoreTypography.ScoreSm)
          Text("Wickets: ${p.wickets} · Bowling Economy: ${p.bowlingEconomyDisplay()}", style = WicketXScoreTypography.ScoreSm, color = colors.neonGreen)
          if (p.lastTournamentName.isNotBlank()) {
            Text("Last Tournament: ${p.lastTournamentName}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { inspectedPublicPlayer = null }) { Text("Close", color = colors.neonGreen) }
      },
    )
  }

  val matchedFixtures =
    CricketCatalogData.matches.filter {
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
  val matchedPlayers =
    CricketCatalogData.trendingPlayers.filter {
      q.isEmpty() || it.name.lowercase().contains(q) || it.teamName.lowercase().contains(q)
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
              onClick = { inspectedPublicPlayer = profile },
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
        if (matchedPlayers.isNotEmpty()) {
          item { Text("Featured Stars", style = MaterialTheme.typography.titleLarge, color = colors.neonGreen) }
          items(matchedPlayers, key = { "search_p_${it.id}" }) { player ->
            Card(
              onClick = { onOpenPlayer(player) },
              modifier = Modifier.fillMaxWidth(),
              colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
              border = BorderStroke(1.dp, colors.outlineVariant),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column {
                  Text(player.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                  Text("${player.teamName} · ${player.role}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
                Text(player.liveHighlight, style = WicketXScoreTypography.ScoreSm, color = colors.neonGreen)
              }
            }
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
          matchedPlayers.isEmpty() &&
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
  onOpenUpgrade: () -> Unit,
  onDismiss: () -> Unit,
) {
  val colors = WicketXThemeTokens.colors
  val hasProAlerts = dashboard.hasFeature(EntitlementFeature.CUSTOM_ALERTS)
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
        Text("Live Broadcast Feed", style = MaterialTheme.typography.titleMedium, color = colors.neonGreen)
        Text("• IND vs AUS 3rd T20I: Final 15 balls underway at MCG", style = MaterialTheme.typography.bodySmall)
        Text("• IPL 2026 Match 24: MI need 72 off 44 balls in Chennai", style = MaterialTheme.typography.bodySmall)
        if (dashboard.account.reminderMatchIds.isNotEmpty()) {
          Text(
            text = "Saved Match Reminders: ${dashboard.account.reminderMatchIds.size} fixture(s)",
            style = MaterialTheme.typography.labelLarge,
            color = colors.warning,
          )
        }
        HorizontalDivider(color = colors.outlineVariant)
        if (!hasProAlerts) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Filled.Lock, contentDescription = null, tint = colors.warning, modifier = Modifier.size(16.dp))
            Text(
              text = "Custom wicket & milestone alerts require WicketX Pro.",
              style = MaterialTheme.typography.bodySmall,
              color = colors.onSurfaceVariant,
            )
          }
        } else {
          Text("Pro Custom Alerts: Enabled", style = MaterialTheme.typography.labelLarge, color = colors.neonGreen)
        }
      }
    },
    confirmButton = {
      if (!hasProAlerts) {
        Button(
          onClick = {
            onDismiss()
            onOpenUpgrade()
          },
          colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
        ) {
          Text("Unlock Pro Alerts")
        }
      } else {
        TextButton(onClick = onDismiss) { Text("Close") }
      }
    },
    dismissButton = {
      if (!hasProAlerts) {
        TextButton(onClick = onDismiss) { Text("Close") }
      }
    },
  )
}

@Composable
fun PlayerDetailDialog(
  player: PlayerProfile,
  isFollowed: Boolean,
  hasPremiumComparison: Boolean,
  onToggleFollow: () -> Unit,
  onOpenUpgrade: () -> Unit,
  onDismiss: () -> Unit,
) {
  val colors = WicketXThemeTokens.colors
  var compareMode by remember { mutableStateOf(false) }
  val comparisonPlayer =
    CricketCatalogData.trendingPlayers.firstOrNull { it.id != player.id } ?: player

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = colors.surfaceContainer,
    title = {
      Column {
        Text(player.name, color = MaterialTheme.colorScheme.onSurface)
        Text("${player.teamName} · ${player.role}", style = MaterialTheme.typography.bodySmall, color = colors.neonGreen)
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Column {
            Text("Matches", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            Text("${player.matches}", style = WicketXScoreTypography.ScoreMd)
          }
          Column {
            Text("Runs", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            Text("${player.runs}", style = WicketXScoreTypography.ScoreMd)
          }
          Column {
            Text("Avg / SR", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            Text("${player.average} / ${player.strikeRate}", style = WicketXScoreTypography.ScoreSm, color = colors.neonGreen)
          }
        }
        Text(
          text = "Recent Form: ${player.recentScores.joinToString(" · ")}",
          style = WicketXScoreTypography.ScoreSm,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(player.vsOpponentsNote, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)

        HorizontalDivider(color = colors.outlineVariant)

        if (compareMode) {
          if (hasPremiumComparison) {
            Text(
              text = "Premium Deep Comparison vs ${comparisonPlayer.name}",
              style = MaterialTheme.typography.titleMedium,
              color = colors.premiumGold,
            )
            Text(
              text = "${player.name}: Avg ${player.average} · SR ${player.strikeRate}\n${comparisonPlayer.name}: Avg ${comparisonPlayer.average} · SR ${comparisonPlayer.strikeRate}",
              style = WicketXScoreTypography.ScoreSm,
              color = MaterialTheme.colorScheme.onSurface,
            )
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
