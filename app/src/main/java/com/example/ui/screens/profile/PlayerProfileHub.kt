package com.example.ui.screens.profile

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.PlayerAnalyticsEngine
import com.example.data.model.PlayerProfileRecord
import com.example.data.model.TournamentRecord
import com.example.ui.viewmodel.WicketXUserDashboard

@Composable
fun PlayerProfileHub(
  dashboard: WicketXUserDashboard,
  isBusy: Boolean,
  currentSection: ProfileDashboardSection,
  onSectionChange: (ProfileDashboardSection) -> Unit,
  openClaimPlayerIdRequest: Boolean = false,
  onConsumeClaimPlayerIdRequest: () -> Unit = {},
  openCreateTeammateRequest: Boolean = false,
  onConsumeCreateTeammateRequest: () -> Unit = {},
  openEditNameRequest: Boolean = false,
  onConsumeEditNameRequest: () -> Unit = {},
  onRequestSignIn: () -> Unit = {},
  onRequestCreateAccount: () -> Unit = {},
  onUpdatePlayerBio: (
    playerUniqueId: String,
    displayName: String,
    roleLabel: String,
    nationality: String,
    battingStyle: String,
    bowlingStyle: String,
    photoUrl: String,
  ) -> Unit,
  onClaimPlayerUniqueId: (String) -> Unit = {},
  onLookupPlayerById: (String, (Result<PlayerProfileRecord?>) -> Unit) -> Unit = { _, cb -> cb(Result.success(null)) },
  onCreateTeammatePlayerId: (String, String) -> Unit = { _, _ -> },
  onOpenMatchCentre: (matchId: String) -> Unit,
  onCreateTeam: (name: String, shortCode: String, city: String, captainName: String) -> Unit,
  onDeleteTeam: (String) -> Unit,
  onCreateTournament: (
    name: String,
    formatTag: String,
    venue: String,
    summary: String,
    maxTeams: Int,
  ) -> Unit,
  onViewTournament: (TournamentRecord) -> Unit,
  onDeleteTournament: (String) -> Unit,
  onAddClub: () -> Unit,
  onDeleteClub: (String) -> Unit,
  onOpenSubscription: () -> Unit,
  onAdminModerateTournament: (String, Boolean, String) -> Unit = { _, _, _ -> },
  onAdminDeleteTeam: (String) -> Unit = {},
  onAdminResolveReport: (String, String, String) -> Unit = { _, _, _ -> },
  onReplayOnboarding: () -> Unit = {},
  onSignOut: () -> Unit = {},
  onBackToApp: () -> Unit,
) {
  val ownId =
    dashboard.playerProfile?.playerUniqueId?.takeIf { it.isNotBlank() }
      ?: dashboard.account.playerUniqueId
  val playerName =
    dashboard.playerProfile?.displayName?.takeIf { it.isNotBlank() }
      ?: dashboard.account.fullName.ifBlank { "WicketX Player" }

  val analytics =
    remember(
      dashboard.account.userId,
      ownId,
      dashboard.playerProfile,
      dashboard.publicMatches,
      dashboard.publicTournaments,
      dashboard.publicTeams,
      dashboard.publicClubs,
    ) {
      PlayerAnalyticsEngine.compute(
        userId = dashboard.account.userId,
        playerUniqueId = ownId,
        profile = dashboard.playerProfile,
        publicMatches = dashboard.publicMatches,
        publicTournaments = dashboard.publicTournaments,
        publicTeams = dashboard.publicTeams,
        publicClubs = dashboard.publicClubs,
      )
    }

  var showAdminModerationDialog by remember { mutableStateOf(false) }

  if (showAdminModerationDialog && dashboard.isAdmin) {
    AlertDialog(
      onDismissRequest = { showAdminModerationDialog = false },
      containerColor = ProfileThemeTokens.CharcoalCard,
      title = {
        Text(
          text = "Administrator Moderation",
          color = ProfileThemeTokens.NeonLime,
          fontWeight = FontWeight.Bold,
        )
      },
      text = {
        Column(
          modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).testTag("admin_moderation_dialog"),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = "Open Reports: ${dashboard.moderationReports.count { it.status == "open" }} · Tournaments: ${dashboard.publicTournaments.size} · Teams: ${dashboard.publicTeams.size}",
            style = MaterialTheme.typography.bodySmall,
            color = ProfileThemeTokens.MutedText,
          )
          dashboard.moderationReports.take(5).forEach { report ->
            Surface(
              color = ProfileThemeTokens.PitchSurface,
              border = BorderStroke(1.dp, ProfileThemeTokens.CardStroke),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("${report.targetName} (${report.targetType}) · ${report.status.uppercase()}", style = MaterialTheme.typography.titleSmall, color = ProfileThemeTokens.WhiteText)
                Text(report.reason, style = MaterialTheme.typography.bodySmall, color = ProfileThemeTokens.MutedText)
                if (report.status == "open") {
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onAdminResolveReport(report.id, "resolved", "Reviewed by Admin") }, enabled = !isBusy) {
                      Text("Resolve", color = ProfileThemeTokens.NeonLime)
                    }
                    OutlinedButton(onClick = { onAdminResolveReport(report.id, "dismissed", "No violation") }, enabled = !isBusy) {
                      Text("Dismiss", color = ProfileThemeTokens.WhiteText)
                    }
                  }
                }
              }
            }
          }
          dashboard.publicTournaments.take(5).forEach { tournament ->
            val isSuspended = tournament.moderated || tournament.status == "suspended"
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(tournament.name, style = MaterialTheme.typography.titleSmall, color = ProfileThemeTokens.WhiteText)
                Text(tournament.status.uppercase(), style = MaterialTheme.typography.labelSmall, color = ProfileThemeTokens.MutedText)
              }
              OutlinedButton(
                onClick = {
                  onAdminModerateTournament(
                    tournament.id,
                    !isSuspended,
                    if (!isSuspended) "Suspended by WicketX Administrator" else "Restored by Administrator",
                  )
                },
                enabled = !isBusy,
              ) {
                Text(if (isSuspended) "Restore" else "Suspend", color = ProfileThemeTokens.NeonLime)
              }
            }
          }
          dashboard.publicTeams.take(4).forEach { team ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text("${team.name} (${team.shortCode})", style = MaterialTheme.typography.bodySmall, color = ProfileThemeTokens.WhiteText, modifier = Modifier.weight(1f))
              TextButton(onClick = { onAdminDeleteTeam(team.id) }, enabled = !isBusy) {
                Text("Remove", color = MaterialTheme.colorScheme.error)
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showAdminModerationDialog = false }) {
          Text("Done", color = ProfileThemeTokens.NeonLime)
        }
      },
    )
  }

  Crossfade(
    targetState = currentSection,
    label = "profile_section_transition",
  ) { section ->
    when (section) {
      ProfileDashboardSection.DASHBOARD -> {
        PlayerProfileDashboardScreen(
          dashboard = dashboard,
          analytics = analytics,
          isBusy = isBusy,
          openClaimPlayerIdRequest = openClaimPlayerIdRequest,
          onConsumeClaimPlayerIdRequest = onConsumeClaimPlayerIdRequest,
          openCreateTeammateRequest = openCreateTeammateRequest,
          onConsumeCreateTeammateRequest = onConsumeCreateTeammateRequest,
          openEditNameRequest = openEditNameRequest,
          onConsumeEditNameRequest = onConsumeEditNameRequest,
          onRequestSignIn = onRequestSignIn,
          onRequestCreateAccount = onRequestCreateAccount,
          onUpdatePlayerBio = onUpdatePlayerBio,
          onClaimPlayerUniqueId = onClaimPlayerUniqueId,
          onLookupPlayerById = onLookupPlayerById,
          onCreateTeammatePlayerId = onCreateTeammatePlayerId,
          onOpenSection = { next -> onSectionChange(next) },
          onOpenSubscription = onOpenSubscription,
          onOpenAdminPanel = if (dashboard.isAdmin) ({ showAdminModerationDialog = true }) else null,
          onReplayOnboarding = onReplayOnboarding,
          onSignOut = onSignOut,
          onBack = onBackToApp,
        )
      }

      ProfileDashboardSection.OVERVIEW -> {
        PlayerProfileOverviewScreen(
          playerName = playerName,
          analytics = analytics,
          onBack = { onSectionChange(ProfileDashboardSection.DASHBOARD) },
        )
      }

      ProfileDashboardSection.STATISTICS -> {
        PlayerProfileStatisticsScreen(
          playerName = playerName,
          analytics = analytics,
          onOpenMatchCentre = onOpenMatchCentre,
          onBack = { onSectionChange(ProfileDashboardSection.DASHBOARD) },
        )
      }

      ProfileDashboardSection.MATCHES -> {
        PlayerProfileMatchesScreen(
          dashboard = dashboard,
          analytics = analytics,
          onOpenMatchCentre = onOpenMatchCentre,
          onBack = { onSectionChange(ProfileDashboardSection.DASHBOARD) },
        )
      }

      ProfileDashboardSection.TEAM -> {
        PlayerProfileTeamsScreen(
          dashboard = dashboard,
          isBusy = isBusy,
          onCreateTeam = onCreateTeam,
          onDeleteTeam = onDeleteTeam,
          onBack = { onSectionChange(ProfileDashboardSection.DASHBOARD) },
        )
      }

      ProfileDashboardSection.TOURNAMENT -> {
        PlayerProfileTournamentsScreen(
          dashboard = dashboard,
          isBusy = isBusy,
          onCreateTournament = onCreateTournament,
          onViewTournament = onViewTournament,
          onDeleteTournament = onDeleteTournament,
          onBack = { onSectionChange(ProfileDashboardSection.DASHBOARD) },
        )
      }

      ProfileDashboardSection.CLUB -> {
        PlayerProfileClubsScreen(
          dashboard = dashboard,
          isBusy = isBusy,
          onAddClub = onAddClub,
          onDeleteClub = onDeleteClub,
          onBack = { onSectionChange(ProfileDashboardSection.DASHBOARD) },
        )
      }

      ProfileDashboardSection.INSIGHT -> {
        PlayerProfileInsightScreen(
          playerName = playerName,
          analytics = analytics,
          onBack = { onSectionChange(ProfileDashboardSection.DASHBOARD) },
        )
      }
    }
  }
}
