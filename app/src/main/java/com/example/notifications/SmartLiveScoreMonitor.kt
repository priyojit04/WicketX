package com.example.notifications

import android.content.Context
import com.example.data.model.LocalMatchRecord
import com.example.data.model.TeamRecord
import com.example.data.model.TournamentRecord
import com.example.data.preferences.InMemoryLiveScorePreferencesStore
import com.example.data.preferences.LiveScorePreferencesStore
import com.example.data.preferences.LiveScoreSettingsState

enum class LiveMatchTrackingSource(val priority: Int, val badgeLabel: String) {
  MANUAL_PIN(0, "PINNED"),
  FOLLOWED_TEAM(1, "FOLLOWED TEAM"),
  FOLLOWED_TOURNAMENT(2, "FOLLOWED TOURNAMENT"),
}

data class PopularTournamentPreset(
  val id: String,
  val displayName: String,
  val formatTag: String,
  val aliases: Set<String>,
)

object CricketFollowCatalog {
  val popularTournaments: List<PopularTournamentPreset> =
    listOf(
      PopularTournamentPreset(
        id = "IPL",
        displayName = "IPL",
        formatTag = "T20",
        aliases = setOf("ipl", "indian premier league", "tata ipl"),
      ),
      PopularTournamentPreset(
        id = "ICC World Cup",
        displayName = "ICC World Cup",
        formatTag = "ODI",
        aliases = setOf("icc world cup", "icc cricket world cup", "odi world cup", "world cup"),
      ),
      PopularTournamentPreset(
        id = "T20 World Cup",
        displayName = "T20 World Cup",
        formatTag = "T20I",
        aliases = setOf("t20 world cup", "icc t20 world cup", "men's t20 world cup", "wt20"),
      ),
      PopularTournamentPreset(
        id = "Asia Cup",
        displayName = "Asia Cup",
        formatTag = "T20I/ODI",
        aliases = setOf("asia cup", "acc asia cup"),
      ),
      PopularTournamentPreset(
        id = "BBL",
        displayName = "BBL",
        formatTag = "T20",
        aliases = setOf("bbl", "big bash league", "kfc bbl"),
      ),
    )

  private val teamAliasGroups: List<Set<String>> =
    listOf(
      setOf("india", "ind"),
      setOf("australia", "aus"),
      setOf("england", "eng"),
      setOf("south africa", "sa", "rsa"),
      setOf("new zealand", "nz"),
      setOf("pakistan", "pak"),
      setOf("sri lanka", "sl"),
      setOf("bangladesh", "ban"),
      setOf("west indies", "wi"),
      setOf("afghanistan", "afg"),
      setOf("royal challengers bengaluru", "royal challengers bangalore", "rcb"),
      setOf("chennai super kings", "csk"),
      setOf("mumbai indians", "mi"),
      setOf("kolkata knight riders", "kkr"),
      setOf("delhi capitals", "dc"),
      setOf("rajasthan royals", "rr"),
      setOf("sunrisers hyderabad", "srh"),
      setOf("punjab kings", "pbks"),
      setOf("gujarat titans", "gt"),
      setOf("lucknow super giants", "lsg"),
    )

  fun normalizeToken(value: String): String =
    value.trim().lowercase().replace(Regex("\\s+"), " ")

  fun teamAliasesFor(
    teamIdentifier: String,
    publicTeams: List<TeamRecord> = emptyList(),
  ): Set<String> {
    val norm = normalizeToken(teamIdentifier)
    if (norm.isEmpty()) return emptySet()
    val result = mutableSetOf(norm)
    teamAliasGroups.filter { group -> group.contains(norm) }.forEach { result.addAll(it) }
    publicTeams.forEach { record ->
      val rName = normalizeToken(record.name)
      val rCode = normalizeToken(record.shortCode)
      if (rName == norm || rCode == norm || record.id == teamIdentifier.trim()) {
        if (rName.isNotEmpty()) result.add(rName)
        if (rCode.isNotEmpty()) result.add(rCode)
      }
    }
    return result
  }

  fun isTeamFollowed(
    teamName: String,
    followedTeams: Set<String>,
    publicTeams: List<TeamRecord> = emptyList(),
  ): Boolean {
    val normTeam = normalizeToken(teamName)
    if (normTeam.isEmpty() || followedTeams.isEmpty()) return false
    val teamAliases = teamAliasesFor(teamName, publicTeams)
    return followedTeams.any { followed ->
      val followedAliases = teamAliasesFor(followed, publicTeams)
      followedAliases.any { it in teamAliases } ||
        (normTeam.length >= 3 && followedAliases.any { alias -> alias.length >= 3 && (normTeam == alias || normTeam.contains(alias)) })
    }
  }

  fun isTeamRecordFollowed(
    team: TeamRecord,
    followedTeams: Set<String>,
    publicTeams: List<TeamRecord> = emptyList(),
  ): Boolean {
    return isTeamFollowed(team.name, followedTeams, publicTeams) ||
      (team.shortCode.isNotBlank() && isTeamFollowed(team.shortCode, followedTeams, publicTeams))
  }

  fun tournamentIdentifiers(tournament: TournamentRecord): Set<String> =
    buildSet {
      if (tournament.id.isNotBlank()) add(tournament.id.trim())
      if (tournament.name.isNotBlank()) add(tournament.name.trim())
    }

  fun isTournamentFollowed(
    tournamentId: String,
    tournamentName: String,
    followedTournaments: Set<String>,
    publicTournaments: List<TournamentRecord> = emptyList(),
    matchTitle: String = "",
  ): Boolean {
    if (followedTournaments.isEmpty()) return false
    val normId = normalizeToken(tournamentId)
    val normName = normalizeToken(tournamentName)
    val normTitle = normalizeToken(matchTitle)

    val linkedTournament =
      publicTournaments.firstOrNull { t ->
        (normId.isNotEmpty() && normalizeToken(t.id) == normId) ||
          (normName.isNotEmpty() && normalizeToken(t.name) == normName)
      }

    val matchTokens = mutableSetOf<String>()
    if (normId.isNotEmpty()) matchTokens.add(normId)
    if (normName.isNotEmpty()) matchTokens.add(normName)
    linkedTournament?.let { t ->
      if (t.id.isNotBlank()) matchTokens.add(normalizeToken(t.id))
      if (t.name.isNotBlank()) matchTokens.add(normalizeToken(t.name))
    }
    popularTournaments.forEach { preset ->
      if (matchTokens.any { token -> preset.aliases.any { alias -> token == alias || token.contains(alias) } } ||
        (normTitle.isNotEmpty() && preset.aliases.any { alias -> alias.length >= 3 && normTitle.contains(alias) })
      ) {
        matchTokens.add(normalizeToken(preset.id))
        matchTokens.addAll(preset.aliases)
      }
    }

    if (matchTokens.isEmpty()) return false

    return followedTournaments.any { followed ->
      val normFollowed = normalizeToken(followed)
      if (normFollowed.isEmpty()) return@any false
      val followedTokens = mutableSetOf(normFollowed)
      popularTournaments.firstOrNull { preset ->
        normalizeToken(preset.id) == normFollowed ||
          normalizeToken(preset.displayName) == normFollowed ||
          preset.aliases.contains(normFollowed)
      }?.let { preset ->
        followedTokens.add(normalizeToken(preset.id))
        followedTokens.addAll(preset.aliases)
      }
      publicTournaments.firstOrNull { t ->
        normalizeToken(t.id) == normFollowed || normalizeToken(t.name) == normFollowed
      }?.let { t ->
        followedTokens.add(normalizeToken(t.id))
        followedTokens.add(normalizeToken(t.name))
      }
      followedTokens.any { ft ->
        matchTokens.contains(ft) ||
          (ft.length >= 4 && matchTokens.any { mt -> mt.contains(ft) })
      }
    }
  }
}

data class TrackedLiveMatch(
  val matchId: String,
  val match: LocalMatchRecord,
  val summary: PinnedScoreSummary,
  val sources: Set<LiveMatchTrackingSource>,
  val priorityRank: Int,
  val isNewlyLive: Boolean,
  val matchedLabels: List<String>,
)

data class CompletedLiveMatchUpdate(
  val matchId: String,
  val match: LocalMatchRecord,
  val summary: PinnedScoreSummary,
)

data class LiveScoreEvaluationResult(
  val activeTrackedMatches: List<TrackedLiveMatch>,
  val completedMatchesToStop: List<CompletedLiveMatchUpdate>,
  val nextKnownStatuses: Map<String, String>,
  val newlyCompletedStoppedIds: Set<String>,
)

fun evaluateLiveScoreUpdates(
  matches: List<LocalMatchRecord>,
  tournaments: List<TournamentRecord>,
  teams: List<TeamRecord> = emptyList(),
  settings: LiveScoreSettingsState,
  previouslyActiveMatchIds: Set<String> = emptySet(),
): LiveScoreEvaluationResult {
  val deduplicatedMatches = matches.distinctBy { it.id }
  val manualPinOrder =
    settings.manuallyPinnedMatchIds
      .map { InMemoryLiveScorePreferencesStore.normalizeMatchId(it) }
      .filter { it.isNotEmpty() }

  val nextKnownStatuses = mutableMapOf<String, String>()
  val trackedMatches = mutableListOf<TrackedLiveMatch>()
  val completedToStop = mutableListOf<CompletedLiveMatchUpdate>()
  val newlyCompletedStopped = mutableSetOf<String>()

  for (record in deduplicatedMatches) {
    val cleanId = InMemoryLiveScorePreferencesStore.normalizeMatchId(record.id)
    if (cleanId.isEmpty()) continue
    val normalizedStatus = record.status.trim().lowercase()
    nextKnownStatuses[cleanId] = normalizedStatus
    val previousStatus = settings.knownMatchStatuses[cleanId]

    if (normalizedStatus == "live") {
      if (settings.dismissedMatchIds.contains(cleanId) || settings.completedStoppedMatchIds.contains(cleanId)) {
        continue
      }

      val sources = linkedSetOf<LiveMatchTrackingSource>()
      val reasons = mutableListOf<String>()

      val isManuallyPinned = settings.manualPinEnabled && manualPinOrder.contains(cleanId)
      if (isManuallyPinned) {
        sources.add(LiveMatchTrackingSource.MANUAL_PIN)
        reasons.add("Pinned")
      }

      if (settings.autoLiveScoreEnabled && settings.autoFollowTeamsEnabled) {
        val matchedTeams =
          listOf(record.teamAName, record.teamBName)
            .filter { teamName ->
              CricketFollowCatalog.isTeamFollowed(teamName, settings.followedTeams, teams)
            }.distinct()
        if (matchedTeams.isNotEmpty()) {
          sources.add(LiveMatchTrackingSource.FOLLOWED_TEAM)
          reasons.add("Team: ${matchedTeams.joinToString(" vs ")}")
        }
      }

      if (settings.autoLiveScoreEnabled && settings.autoFollowTournamentsEnabled) {
        val tournamentMatches =
          CricketFollowCatalog.isTournamentFollowed(
            tournamentId = record.tournamentId,
            tournamentName = record.tournamentName,
            followedTournaments = settings.followedTournaments,
            publicTournaments = tournaments,
            matchTitle = record.matchTitle,
          )
        if (tournamentMatches) {
          sources.add(LiveMatchTrackingSource.FOLLOWED_TOURNAMENT)
          val label = record.tournamentName.ifBlank { "Tournament" }
          reasons.add("Tournament: $label")
        }
      }

      if (sources.isEmpty()) continue

      val highestSource = sources.minByOrNull { it.priority } ?: LiveMatchTrackingSource.FOLLOWED_TOURNAMENT
      val summary =
        resolvePinnedScore(cleanId, listOf(record))
          ?.copy(
            trackingLabel = reasons.firstOrNull().orEmpty(),
            badgeText = highestSource.badgeLabel,
          )
          ?: continue

      val isNewlyLive = previousStatus == "upcoming" || previousStatus == null
      trackedMatches.add(
        TrackedLiveMatch(
          matchId = cleanId,
          match = record,
          summary = summary,
          sources = sources,
          priorityRank = highestSource.priority,
          isNewlyLive = isNewlyLive,
          matchedLabels = reasons,
        )
      )
    } else if (normalizedStatus == "completed" || normalizedStatus == "abandoned") {
      val wasActiveOrLive =
        previousStatus == "live" ||
          previouslyActiveMatchIds.contains(cleanId) ||
          manualPinOrder.contains(cleanId)

      if (wasActiveOrLive && !settings.completedStoppedMatchIds.contains(cleanId)) {
        val summary = resolvePinnedScore(cleanId, listOf(record))
        if (summary != null) {
          completedToStop.add(
            CompletedLiveMatchUpdate(
              matchId = cleanId,
              match = record,
              summary = summary,
            )
          )
        }
        newlyCompletedStopped.add(cleanId)
      }
    }
  }

  val sortedTracked =
    trackedMatches.sortedWith(
      compareBy<TrackedLiveMatch>(
        { it.priorityRank },
        {
          val idx = manualPinOrder.indexOf(it.matchId)
          if (idx >= 0) idx else Int.MAX_VALUE
        },
        { -(it.match.updatedAt?.toDate()?.time ?: 0L) },
      )
    )

  return LiveScoreEvaluationResult(
    activeTrackedMatches = sortedTracked,
    completedMatchesToStop = completedToStop,
    nextKnownStatuses = nextKnownStatuses,
    newlyCompletedStoppedIds = newlyCompletedStopped,
  )
}

class SmartLiveScoreCoordinator(
  private val preferencesStore: LiveScorePreferencesStore,
  private val maxActiveNotifications: Int = MAX_ACTIVE_NOTIFICATIONS,
) {
  private val postedMatchIds = linkedSetOf<String>()

  @Synchronized
  fun syncMatches(
    context: Context,
    matches: List<LocalMatchRecord>,
    tournaments: List<TournamentRecord>,
    teams: List<TeamRecord> = emptyList(),
  ): LiveScoreEvaluationResult {
    val currentSettings = preferencesStore.currentState()
    val result =
      evaluateLiveScoreUpdates(
        matches = matches,
        tournaments = tournaments,
        teams = teams,
        settings = currentSettings,
        previouslyActiveMatchIds = postedMatchIds.toSet(),
      )

    if (result.newlyCompletedStoppedIds.isNotEmpty()) {
      preferencesStore.markMatchesCompletedStopped(result.newlyCompletedStoppedIds)
    }
    preferencesStore.updateKnownMatchStatuses(result.nextKnownStatuses)

    val displayedTracked = result.activeTrackedMatches.take(maxActiveNotifications)
    val displayedIds = displayedTracked.map { it.matchId }.toSet()

    // Cancel any previously active notifications that no longer qualify or were replaced
    val completedIds = result.completedMatchesToStop.map { it.matchId }.toSet()
    val idsToCancel = postedMatchIds.filter { it !in displayedIds && it !in completedIds }
    idsToCancel.forEach { staleId ->
      LiveScorePinNotifier.cancelMatchNotification(context, staleId)
      postedMatchIds.remove(staleId)
    }

    // Stop continuous live updates and finalize/cancel completed matches
    result.completedMatchesToStop.forEach { completed ->
      LiveScorePinNotifier.finalizeCompletedMatchNotification(context, completed.summary)
      postedMatchIds.remove(completed.matchId)
    }

    // Post or quietly update ongoing notifications for currently qualifying live matches
    displayedTracked.forEach { tracked ->
      LiveScorePinNotifier.showOrUpdateLiveMatchNotification(context, tracked)
      postedMatchIds.add(tracked.matchId)
    }

    return result
  }

  @Synchronized
  fun clearAllNotifications(context: Context) {
    postedMatchIds.toList().forEach { id ->
      LiveScorePinNotifier.cancelMatchNotification(context, id)
    }
    LiveScorePinNotifier.cancelPinnedNotification(context)
    postedMatchIds.clear()
  }

  companion object {
    const val MAX_ACTIVE_NOTIFICATIONS = 4
  }
}
