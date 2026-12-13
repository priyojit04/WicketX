package com.example.data.preferences

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class LiveScoreSettingsState(
  val autoLiveScoreEnabled: Boolean = true,
  val autoFollowTeamsEnabled: Boolean = true,
  val autoFollowTournamentsEnabled: Boolean = true,
  val manualPinEnabled: Boolean = true,
  val followedTeams: Set<String> = emptySet(),
  val followedTournaments: Set<String> = emptySet(),
  val manuallyPinnedMatchIds: List<String> = emptyList(),
  val dismissedMatchIds: Set<String> = emptySet(),
  val completedStoppedMatchIds: Set<String> = emptySet(),
  val knownMatchStatuses: Map<String, String> = emptyMap(),
  val activeSelectedMatchId: String = "",
)

interface LiveScorePreferencesStore {
  val settingsState: StateFlow<LiveScoreSettingsState>

  fun currentState(): LiveScoreSettingsState = settingsState.value

  fun setAutoLiveScoreEnabled(enabled: Boolean)

  fun setAutoFollowTeamsEnabled(enabled: Boolean)

  fun setAutoFollowTournamentsEnabled(enabled: Boolean)

  fun setManualPinEnabled(enabled: Boolean)

  fun toggleFollowTeam(teamIdentifier: String): Boolean

  fun setFollowedTeams(teams: Collection<String>)

  fun toggleFollowTournament(tournamentIdentifier: String): Boolean

  fun setFollowedTournaments(tournaments: Collection<String>)

  fun pinMatch(matchId: String)

  fun unpinMatch(matchId: String)

  fun togglePinMatch(matchId: String): Boolean

  fun dismissMatchNotification(matchId: String)

  fun markMatchesCompletedStopped(matchIds: Collection<String>)

  fun updateKnownMatchStatuses(statuses: Map<String, String>)

  fun selectActiveMatch(matchId: String)

  fun clearAllPinnedAndStopActive(activeMatchIds: Collection<String> = emptyList())
}

open class InMemoryLiveScorePreferencesStore(
  initialState: LiveScoreSettingsState = LiveScoreSettingsState(),
) : LiveScorePreferencesStore {
  private val _settingsState = MutableStateFlow(initialState)
  override val settingsState: StateFlow<LiveScoreSettingsState> = _settingsState.asStateFlow()

  private val stateLock = Any()

  protected open fun persist(state: LiveScoreSettingsState) = Unit

  protected fun replaceState(newState: LiveScoreSettingsState) {
    synchronized(stateLock) {
      _settingsState.value = newState
    }
  }

  private fun mutate(transform: (LiveScoreSettingsState) -> LiveScoreSettingsState) {
    val next =
      synchronized(stateLock) {
        val updated = transform(_settingsState.value)
        _settingsState.value = updated
        updated
      }
    persist(next)
  }

  override fun setAutoLiveScoreEnabled(enabled: Boolean) {
    mutate { it.copy(autoLiveScoreEnabled = enabled) }
  }

  override fun setAutoFollowTeamsEnabled(enabled: Boolean) {
    mutate { it.copy(autoFollowTeamsEnabled = enabled) }
  }

  override fun setAutoFollowTournamentsEnabled(enabled: Boolean) {
    mutate { it.copy(autoFollowTournamentsEnabled = enabled) }
  }

  override fun setManualPinEnabled(enabled: Boolean) {
    mutate { it.copy(manualPinEnabled = enabled) }
  }

  override fun toggleFollowTeam(teamIdentifier: String): Boolean {
    val clean = teamIdentifier.trim()
    if (clean.isEmpty()) return false
    var added = false
    mutate { current ->
      val existing = current.followedTeams.firstOrNull { it.equals(clean, ignoreCase = true) }
      val nextTeams =
        if (existing != null) {
          added = false
          current.followedTeams - existing
        } else {
          added = true
          current.followedTeams + clean
        }
      current.copy(followedTeams = nextTeams)
    }
    return added
  }

  override fun setFollowedTeams(teams: Collection<String>) {
    val cleaned = teams.map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    mutate { it.copy(followedTeams = cleaned) }
  }

  override fun toggleFollowTournament(tournamentIdentifier: String): Boolean {
    val clean = tournamentIdentifier.trim()
    if (clean.isEmpty()) return false
    var added = false
    mutate { current ->
      val existing = current.followedTournaments.firstOrNull { it.equals(clean, ignoreCase = true) }
      val nextTournaments =
        if (existing != null) {
          added = false
          current.followedTournaments - existing
        } else {
          added = true
          current.followedTournaments + clean
        }
      current.copy(followedTournaments = nextTournaments)
    }
    return added
  }

  override fun setFollowedTournaments(tournaments: Collection<String>) {
    val cleaned = tournaments.map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    mutate { it.copy(followedTournaments = cleaned) }
  }

  override fun pinMatch(matchId: String) {
    val normalized = normalizeMatchId(matchId)
    if (normalized.isEmpty()) return
    mutate { current ->
      val nextPinned = listOf(normalized) + current.manuallyPinnedMatchIds.filterNot { it == normalized }
      current.copy(
        manuallyPinnedMatchIds = nextPinned,
        dismissedMatchIds = current.dismissedMatchIds - normalized,
        completedStoppedMatchIds = current.completedStoppedMatchIds - normalized,
        activeSelectedMatchId = normalized,
      )
    }
  }

  override fun unpinMatch(matchId: String) {
    val normalized = normalizeMatchId(matchId)
    if (normalized.isEmpty()) return
    mutate { current ->
      val nextPinned = current.manuallyPinnedMatchIds.filterNot { it == normalized }
      val nextSelected =
        if (current.activeSelectedMatchId == normalized) nextPinned.firstOrNull().orEmpty()
        else current.activeSelectedMatchId
      current.copy(
        manuallyPinnedMatchIds = nextPinned,
        activeSelectedMatchId = nextSelected,
      )
    }
  }

  override fun togglePinMatch(matchId: String): Boolean {
    val normalized = normalizeMatchId(matchId)
    if (normalized.isEmpty()) return false
    val currentlyPinned = currentState().manuallyPinnedMatchIds.contains(normalized)
    if (currentlyPinned) {
      unpinMatch(normalized)
      return false
    } else {
      pinMatch(normalized)
      return true
    }
  }

  override fun dismissMatchNotification(matchId: String) {
    val normalized = normalizeMatchId(matchId)
    if (normalized.isEmpty()) return
    mutate { current ->
      val nextPinned = current.manuallyPinnedMatchIds.filterNot { it == normalized }
      val nextSelected =
        if (current.activeSelectedMatchId == normalized) nextPinned.firstOrNull().orEmpty()
        else current.activeSelectedMatchId
      current.copy(
        manuallyPinnedMatchIds = nextPinned,
        dismissedMatchIds = current.dismissedMatchIds + normalized,
        activeSelectedMatchId = nextSelected,
      )
    }
  }

  override fun markMatchesCompletedStopped(matchIds: Collection<String>) {
    val normalized = matchIds.map { normalizeMatchId(it) }.filter { it.isNotEmpty() }.toSet()
    if (normalized.isEmpty()) return
    mutate { current ->
      val nextPinned = current.manuallyPinnedMatchIds.filterNot { normalized.contains(it) }
      val nextSelected =
        if (normalized.contains(current.activeSelectedMatchId)) nextPinned.firstOrNull().orEmpty()
        else current.activeSelectedMatchId
      current.copy(
        manuallyPinnedMatchIds = nextPinned,
        completedStoppedMatchIds = current.completedStoppedMatchIds + normalized,
        dismissedMatchIds = current.dismissedMatchIds - normalized,
        activeSelectedMatchId = nextSelected,
      )
    }
  }

  override fun updateKnownMatchStatuses(statuses: Map<String, String>) {
    val normalized =
      statuses.entries
        .mapNotNull { (id, status) ->
          val cleanId = normalizeMatchId(id)
          if (cleanId.isEmpty()) null else cleanId to status.trim().lowercase()
        }.toMap()
    if (normalized == currentState().knownMatchStatuses) return
    mutate { current -> current.copy(knownMatchStatuses = normalized) }
  }

  override fun selectActiveMatch(matchId: String) {
    val normalized = normalizeMatchId(matchId)
    mutate { current -> current.copy(activeSelectedMatchId = normalized) }
  }

  override fun clearAllPinnedAndStopActive(activeMatchIds: Collection<String>) {
    val normalizedActive = activeMatchIds.map { normalizeMatchId(it) }.filter { it.isNotEmpty() }
    mutate { current ->
      current.copy(
        manuallyPinnedMatchIds = emptyList(),
        dismissedMatchIds = current.dismissedMatchIds + normalizedActive,
        activeSelectedMatchId = "",
      )
    }
  }

  companion object {
    fun normalizeMatchId(raw: String): String = raw.trim().removePrefix("local:")
  }
}

class LiveScorePreferences(
  context: Context,
) : InMemoryLiveScorePreferencesStore(
    initialState = loadFromPrefs(context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)),
  ) {
  private val prefs: SharedPreferences =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private val prefChangeListener =
    SharedPreferences.OnSharedPreferenceChangeListener { sharedPrefs, _ ->
      val updated = loadFromPrefs(sharedPrefs)
      if (updated != currentState()) {
        replaceState(updated)
      }
    }

  private val inProcessListener: (LiveScoreSettingsState) -> Unit = { updated ->
    if (updated != currentState()) {
      replaceState(updated)
    }
  }

  init {
    prefs.registerOnSharedPreferenceChangeListener(prefChangeListener)
    activeListeners.add(inProcessListener)
  }

  override fun persist(state: LiveScoreSettingsState) {
    prefs.edit()
      .putBoolean(KEY_AUTO_LIVE_ENABLED, state.autoLiveScoreEnabled)
      .putBoolean(KEY_AUTO_TEAM_ENABLED, state.autoFollowTeamsEnabled)
      .putBoolean(KEY_AUTO_TOURNAMENT_ENABLED, state.autoFollowTournamentsEnabled)
      .putBoolean(KEY_MANUAL_PIN_ENABLED, state.manualPinEnabled)
      .putString(KEY_FOLLOWED_TEAMS, encodeStringList(state.followedTeams.toList()))
      .putString(KEY_FOLLOWED_TOURNAMENTS, encodeStringList(state.followedTournaments.toList()))
      .putString(KEY_MANUALLY_PINNED_IDS, encodeStringList(state.manuallyPinnedMatchIds))
      .putString(KEY_DISMISSED_IDS, encodeStringList(state.dismissedMatchIds.toList()))
      .putString(KEY_COMPLETED_STOPPED_IDS, encodeStringList(state.completedStoppedMatchIds.toList()))
      .putString(KEY_KNOWN_STATUSES, encodeStatusMap(state.knownMatchStatuses))
      .putString(KEY_ACTIVE_SELECTED_MATCH_ID, state.activeSelectedMatchId)
      .apply()
    activeListeners.forEach { listener -> listener(state) }
  }

  companion object {
    private const val PREFS_NAME = "wicketx_live_score_prefs"
    private val activeListeners = java.util.concurrent.CopyOnWriteArraySet<(LiveScoreSettingsState) -> Unit>()
    private const val KEY_AUTO_LIVE_ENABLED = "auto_live_score_enabled"
    private const val KEY_AUTO_TEAM_ENABLED = "auto_follow_teams_enabled"
    private const val KEY_AUTO_TOURNAMENT_ENABLED = "auto_follow_tournaments_enabled"
    private const val KEY_MANUAL_PIN_ENABLED = "manual_pin_enabled"
    private const val KEY_FOLLOWED_TEAMS = "followed_teams_json"
    private const val KEY_FOLLOWED_TOURNAMENTS = "followed_tournaments_json"
    private const val KEY_MANUALLY_PINNED_IDS = "manually_pinned_match_ids_json"
    private const val KEY_DISMISSED_IDS = "dismissed_match_ids_json"
    private const val KEY_COMPLETED_STOPPED_IDS = "completed_stopped_match_ids_json"
    private const val KEY_KNOWN_STATUSES = "known_match_statuses_json"
    private const val KEY_ACTIVE_SELECTED_MATCH_ID = "active_selected_match_id"

    private fun loadFromPrefs(prefs: SharedPreferences): LiveScoreSettingsState {
      return LiveScoreSettingsState(
        autoLiveScoreEnabled = prefs.getBoolean(KEY_AUTO_LIVE_ENABLED, true),
        autoFollowTeamsEnabled = prefs.getBoolean(KEY_AUTO_TEAM_ENABLED, true),
        autoFollowTournamentsEnabled = prefs.getBoolean(KEY_AUTO_TOURNAMENT_ENABLED, true),
        manualPinEnabled = prefs.getBoolean(KEY_MANUAL_PIN_ENABLED, true),
        followedTeams = decodeStringList(prefs.getString(KEY_FOLLOWED_TEAMS, null)).toSet(),
        followedTournaments = decodeStringList(prefs.getString(KEY_FOLLOWED_TOURNAMENTS, null)).toSet(),
        manuallyPinnedMatchIds = decodeStringList(prefs.getString(KEY_MANUALLY_PINNED_IDS, null)),
        dismissedMatchIds = decodeStringList(prefs.getString(KEY_DISMISSED_IDS, null)).toSet(),
        completedStoppedMatchIds = decodeStringList(prefs.getString(KEY_COMPLETED_STOPPED_IDS, null)).toSet(),
        knownMatchStatuses = decodeStatusMap(prefs.getString(KEY_KNOWN_STATUSES, null)),
        activeSelectedMatchId = prefs.getString(KEY_ACTIVE_SELECTED_MATCH_ID, "").orEmpty(),
      )
    }

    private fun encodeStringList(values: List<String>): String {
      val array = JSONArray()
      values.forEach { array.put(it) }
      return array.toString()
    }

    private fun decodeStringList(raw: String?): List<String> {
      if (raw.isNullOrBlank()) return emptyList()
      return runCatching {
        val array = JSONArray(raw)
        buildList {
          for (i in 0 until array.length()) {
            val value = array.optString(i).trim()
            if (value.isNotEmpty()) add(value)
          }
        }
      }.getOrDefault(emptyList())
    }

    private fun encodeStatusMap(map: Map<String, String>): String {
      val obj = JSONObject()
      map.forEach { (k, v) -> obj.put(k, v) }
      return obj.toString()
    }

    private fun decodeStatusMap(raw: String?): Map<String, String> {
      if (raw.isNullOrBlank()) return emptyMap()
      return runCatching {
        val obj = JSONObject(raw)
        buildMap {
          val keys = obj.keys()
          while (keys.hasNext()) {
            val key = keys.next()
            val value = obj.optString(key).trim()
            if (key.isNotBlank() && value.isNotBlank()) {
              put(key, value)
            }
          }
        }
      }.getOrDefault(emptyMap())
    }
  }
}
