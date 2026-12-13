package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.EntitlementFeature
import com.example.data.model.LocalMatchRecord
import com.example.data.model.MatchCategory
import com.example.data.model.MatchPlayerSlot
import com.example.data.model.PaymentTransaction
import com.example.data.model.PlayerIdCodec
import com.example.data.model.PlayerProfileRecord
import com.example.data.model.SubscriptionHistoryEntry
import com.example.data.model.SubscriptionPlanId
import com.example.data.model.SubscriptionStatusSummary
import com.example.data.model.UserAccount
import com.example.data.model.UserSubscription
import com.example.data.repository.WicketXRepository
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}

data class WicketXUserDashboard(
  val account: UserAccount,
  val playerProfile: PlayerProfileRecord? = null,
  val managedPlayerProfiles: List<PlayerProfileRecord> = emptyList(),
  val subscriptions: List<UserSubscription>,
  val transactions: List<PaymentTransaction>,
  val history: List<SubscriptionHistoryEntry>,
  val localMatches: List<LocalMatchRecord>,
  val statusSummary: SubscriptionStatusSummary,
) {
  fun hasFeature(feature: EntitlementFeature): Boolean =
    statusSummary.planId.tierRank >= feature.requiredTierRank
}

class WicketXViewModel(
  private val repository: WicketXRepository,
  private val currentUserId: String,
  private val currentUser: FirebaseUser?,
) : ViewModel() {

  private val _selectedTeamFilter = MutableStateFlow("All")
  val selectedTeamFilter: StateFlow<String> = _selectedTeamFilter.asStateFlow()

  private val _selectedLiveCategory = MutableStateFlow(MatchCategory.ALL)
  val selectedLiveCategory: StateFlow<MatchCategory> = _selectedLiveCategory.asStateFlow()

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _actionMessage = MutableStateFlow<String?>(null)
  val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

  private val _isActionBusy = MutableStateFlow(false)
  val isActionBusy: StateFlow<Boolean> = _isActionBusy.asStateFlow()

  private val _lastReceipt = MutableStateFlow<PaymentTransaction?>(null)
  val lastReceipt: StateFlow<PaymentTransaction?> = _lastReceipt.asStateFlow()

  private val autoDowngradedSubIds = mutableSetOf<String>()

  init {
    viewModelScope.launch {
      if (currentUser != null) {
        repository.ensureUserInitialized(currentUser)
      }
    }
  }

  fun autoDowngradeExpiredIfNeeded(subscriptions: List<UserSubscription>) {
    val nowMs = System.currentTimeMillis()
    val expiredActive =
      subscriptions.filter {
        it.id.isNotBlank() &&
          it.status != "expired" &&
          it.planId != SubscriptionPlanId.FREE.wireId &&
          it.expiresAtMs in 1L..nowMs &&
          !autoDowngradedSubIds.contains(it.id)
      }
    if (expiredActive.isEmpty()) return
    expiredActive.forEach { sub ->
      autoDowngradedSubIds.add(sub.id)
      viewModelScope.launch {
        repository.expireOrRevokeToFree(sub, isAutoExpiry = true)
      }
    }
  }

  @OptIn(ExperimentalCoroutinesApi::class)
  private val accountAndProfileFlow =
    repository.observeUserAccount(currentUserId).flatMapLatest { account ->
      val uniqueId = account?.playerUniqueId.orEmpty()
      repository.observePlayerProfile(uniqueId).map { profile -> account to profile }
    }

  private val matchesAndManagedProfilesFlow =
    combine(
      repository.observeLocalMatches(currentUserId),
      repository.observeOwnedPlayerProfiles(currentUserId),
    ) { localMatches, ownedProfiles -> localMatches to ownedProfiles }

  val dashboardState: StateFlow<UiState<WicketXUserDashboard>> =
    combine(
      accountAndProfileFlow,
      repository.observeSubscriptions(currentUserId),
      repository.observeTransactions(currentUserId),
      repository.observeHistory(currentUserId),
      matchesAndManagedProfilesFlow,
    ) { accountPair, subs, txs, hist, matchesPair ->
      val (account, playerProfile) = accountPair
      val (localMatches, ownedProfiles) = matchesPair
      val resolvedAccount =
        account ?: UserAccount(
          userId = currentUserId,
          email = currentUser?.email ?: "",
          phoneNumber = currentUser?.phoneNumber ?: "",
          fullName = currentUser?.displayName?.takeIf { it.isNotBlank() }
            ?: currentUser?.phoneNumber?.takeLast(4)?.let { "Player $it" }
            ?: "Cricket Fan",
        )
      val summary = WicketXRepository.resolveStatusSummary(resolvedAccount, subs)
      val dashboard: UiState<WicketXUserDashboard> =
        UiState.Success(
          WicketXUserDashboard(
            account = resolvedAccount,
            playerProfile = playerProfile,
            managedPlayerProfiles = ownedProfiles,
            subscriptions = subs,
            transactions = txs,
            history = hist,
            localMatches = localMatches,
            statusSummary = summary,
          )
        )
      dashboard
    }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        emit(UiState.Error(rootError.localizedMessage ?: "Failed to sync WicketX profile"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = UiState.Loading,
      )

  fun setTeamFilter(team: String) {
    _selectedTeamFilter.value = team
  }

  fun setLiveCategory(category: MatchCategory) {
    _selectedLiveCategory.value = category
  }

  fun setSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun clearMessage() {
    _actionMessage.value = null
  }

  fun clearReceipt() {
    _lastReceipt.value = null
  }

  fun saveFavoriteTeams(teams: List<String>) {
    viewModelScope.launch {
      val result = repository.updateFavoriteTeams(teams)
      _actionMessage.value =
        if (result.isSuccess) "Favorite teams updated"
        else result.exceptionOrNull()?.localizedMessage ?: "Failed to update teams"
    }
  }

  fun toggleFavoritePlayer(playerName: String) {
    val current = (dashboardState.value as? UiState.Success)?.data?.account?.favoritePlayers ?: emptyList()
    viewModelScope.launch {
      val res = repository.toggleFavoritePlayer(playerName, current)
      if (res.isSuccess) {
        val added = !current.contains(playerName)
        _actionMessage.value = if (added) "Following $playerName" else "Unfollowed $playerName"
      }
    }
  }

  fun toggleReminder(matchId: String) {
    val current = (dashboardState.value as? UiState.Success)?.data?.account?.reminderMatchIds ?: emptyList()
    viewModelScope.launch {
      val res = repository.toggleMatchReminder(matchId, current)
      if (res.isSuccess) {
        val added = !current.contains(matchId)
        _actionMessage.value = if (added) "Match reminder set" else "Match reminder removed"
      }
    }
  }

  fun togglePinMatch(matchId: String): Boolean {
    val currentPinned = (dashboardState.value as? UiState.Success)?.data?.account?.pinnedMatchId ?: ""
    val nextPinned = if (currentPinned == matchId) "" else matchId
    viewModelScope.launch {
      val res = repository.updatePinnedMatch(nextPinned)
      _actionMessage.value =
        if (res.isSuccess) {
          if (nextPinned.isNotEmpty()) "Live score pinned to bar & notifications" else "Live score unpinned"
        } else {
          res.exceptionOrNull()?.localizedMessage ?: "Could not update pinned match"
        }
    }
    return nextPinned.isNotEmpty()
  }

  fun unpinMatch() {
    val currentPinned = (dashboardState.value as? UiState.Success)?.data?.account?.pinnedMatchId ?: ""
    if (currentPinned.isEmpty()) return
    viewModelScope.launch {
      val res = repository.updatePinnedMatch("")
      if (res.isSuccess) {
        _actionMessage.value = "Live score unpinned"
      }
    }
  }

  fun updateCustomAlerts(wickets: Boolean, milestones: Boolean, powerplay: Boolean) {
    viewModelScope.launch {
      val res = repository.updateCustomAlerts(wickets, milestones, powerplay)
      _actionMessage.value =
        if (res.isSuccess) "Alert preferences saved"
        else res.exceptionOrNull()?.localizedMessage ?: "Could not save alerts"
    }
  }

  fun activateDemoPlan(
    targetPlanId: SubscriptionPlanId,
    couponCode: String?,
    provider: String = "demo",
    customDays: Int? = null,
    actionOverride: String? = null,
    notesOverride: String? = null,
  ) {
    val dash = (dashboardState.value as? UiState.Success)?.data ?: return
    val activeSub =
      dash.subscriptions.firstOrNull {
        it.status != "expired" && it.planId != SubscriptionPlanId.FREE.wireId
      }
    viewModelScope.launch {
      _isActionBusy.value = true
      val res =
        repository.activateDemoPlan(
          currentPlanId = dash.statusSummary.planId,
          existingActiveSub = activeSub,
          targetPlanId = targetPlanId,
          couponCode = couponCode,
          idempotencyKey = UUID.randomUUID().toString(),
          customDurationDays = customDays,
          provider = provider,
          actionOverride = actionOverride,
          notesOverride = notesOverride,
        )
      _isActionBusy.value = false
      res.fold(
        onSuccess = { tx ->
          _lastReceipt.value = tx
          _actionMessage.value = "Activated ${targetPlanId.name.lowercase().replace('_', ' ')} (Demo Mode)"
        },
        onFailure = { e ->
          _actionMessage.value = e.localizedMessage ?: "Demo checkout failed"
        },
      )
    }
  }

  fun cancelAtPeriodEnd() {
    val dash = (dashboardState.value as? UiState.Success)?.data ?: return
    val subId = dash.statusSummary.activeSubscriptionDocId ?: return
    val sub = dash.subscriptions.firstOrNull { it.id == subId } ?: return
    viewModelScope.launch {
      _isActionBusy.value = true
      val res = repository.cancelSubscriptionAtPeriodEnd(sub)
      _isActionBusy.value = false
      _actionMessage.value =
        if (res.isSuccess) "Subscription cancelled at period end"
        else res.exceptionOrNull()?.localizedMessage ?: "Cancellation failed"
    }
  }

  fun simulateExpiringSoon() {
    val dash = (dashboardState.value as? UiState.Success)?.data ?: return
    val subId = dash.statusSummary.activeSubscriptionDocId ?: return
    val sub = dash.subscriptions.firstOrNull { it.id == subId } ?: return
    viewModelScope.launch {
      _isActionBusy.value = true
      val res = repository.simulateExpiringSoon(sub)
      _isActionBusy.value = false
      _actionMessage.value =
        if (res.isSuccess) "Simulated 4 days remaining (Expiring Soon)"
        else res.exceptionOrNull()?.localizedMessage ?: "Failed to update expiry"
    }
  }

  fun extendDemoSubscription(days: Int) {
    val dash = (dashboardState.value as? UiState.Success)?.data ?: return
    val subId = dash.statusSummary.activeSubscriptionDocId ?: return
    val sub = dash.subscriptions.firstOrNull { it.id == subId } ?: return
    viewModelScope.launch {
      _isActionBusy.value = true
      val res = repository.extendDemoDays(sub, days)
      _isActionBusy.value = false
      _actionMessage.value =
        if (res.isSuccess) "Extended subscription by $days days"
        else res.exceptionOrNull()?.localizedMessage ?: "Failed to extend subscription"
    }
  }

  fun simulateExpiredOrRevoke(isAutoExpiry: Boolean) {
    val dash = (dashboardState.value as? UiState.Success)?.data ?: return
    val subId = dash.statusSummary.activeSubscriptionDocId ?: return
    val sub = dash.subscriptions.firstOrNull { it.id == subId } ?: return
    viewModelScope.launch {
      _isActionBusy.value = true
      val res = repository.expireOrRevokeToFree(sub, isAutoExpiry)
      _isActionBusy.value = false
      _actionMessage.value =
        if (res.isSuccess) "Downgraded to Free Plan"
        else res.exceptionOrNull()?.localizedMessage ?: "Failed to downgrade plan"
    }
  }

  fun lookupPlayerByUniqueId(
    rawId: String,
    onResult: (Result<PlayerProfileRecord?>) -> Unit,
  ) {
    viewModelScope.launch {
      _isActionBusy.value = true
      val res = repository.lookupPlayerByUniqueId(rawId)
      _isActionBusy.value = false
      onResult(res)
    }
  }

  fun createTeammatePlayerId(
    displayName: String,
    roleLabel: String,
    onCreated: (PlayerProfileRecord) -> Unit = {},
  ) {
    viewModelScope.launch {
      _isActionBusy.value = true
      val res = repository.createAdditionalPlayerProfile(displayName, roleLabel)
      _isActionBusy.value = false
      res.fold(
        onSuccess = { profile ->
          _actionMessage.value = "Created Player ID ${profile.playerUniqueId} for ${profile.displayName}"
          onCreated(profile)
        },
        onFailure = { e ->
          _actionMessage.value = e.localizedMessage ?: "Could not create Player Unique ID"
        },
      )
    }
  }

  fun updateOwnPlayerRole(playerUniqueId: String, roleLabel: String) {
    viewModelScope.launch {
      val res = repository.updatePlayerRole(playerUniqueId, roleLabel)
      _actionMessage.value =
        if (res.isSuccess) "Player role updated to $roleLabel"
        else res.exceptionOrNull()?.localizedMessage ?: "Could not update player role"
    }
  }

  fun createLocalClubMatch(
    title: String = "Metro Titans vs Strikers",
    tournamentName: String = "WicketX Club Cup",
    venue: String = "Oval Ground 2",
    overs: Int = 20,
    teamA: String = "Metro Titans",
    teamB: String = "Strikers",
    rosterPlayers: List<MatchPlayerSlot> = emptyList(),
    onCreated: (String) -> Unit = {},
  ) {
    viewModelScope.launch {
      _isActionBusy.value = true
      val res =
        repository.createLocalMatch(
          matchTitle = title,
          tournamentName = tournamentName,
          venue = venue,
          totalOvers = overs,
          teamAName = teamA,
          teamBName = teamB,
          rosterPlayers = rosterPlayers,
        )
      _isActionBusy.value = false
      res.fold(
        onSuccess = { id ->
          val linked = rosterPlayers.count { PlayerIdCodec.isLinkedSlot(it) }
          val guests = rosterPlayers.count { !PlayerIdCodec.isLinkedSlot(it) }
          _actionMessage.value =
            if (rosterPlayers.isEmpty()) "Match scoring started"
            else "Match started · $linked ID-linked (stats saved), $guests Guest (not saved)"
          onCreated(id)
        },
        onFailure = { e ->
          _actionMessage.value = e.localizedMessage ?: "Could not start match"
        },
      )
    }
  }

  fun addPlayerSlotToMatch(record: LocalMatchRecord, newSlot: MatchPlayerSlot) {
    if (record.status == "completed") return
    val duplicateId =
      newSlot.linkedById &&
        record.rosterPlayers.any {
          it.linkedById &&
            PlayerIdCodec.normalize(it.playerUniqueId) == PlayerIdCodec.normalize(newSlot.playerUniqueId)
        }
    if (duplicateId) {
      _actionMessage.value = "Player ${newSlot.playerUniqueId} is already in this match"
      return
    }
    val updated = record.copy(rosterPlayers = (record.rosterPlayers + newSlot).take(22))
    viewModelScope.launch {
      val res = repository.updateLocalMatch(updated)
      if (res.isSuccess) {
        _actionMessage.value =
          if (PlayerIdCodec.isLinkedSlot(newSlot)) {
            "Added ${newSlot.playerName} (${newSlot.playerUniqueId}) · Stats will save to profile"
          } else {
            "Added ${newSlot.playerName} as Guest (No ID · Stats will NOT be saved)"
          }
      } else {
        _actionMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to add player"
      }
    }
  }

  fun removePlayerSlotFromMatch(record: LocalMatchRecord, slotId: String) {
    if (record.status == "completed") return
    val updated = record.copy(rosterPlayers = record.rosterPlayers.filterNot { it.slotId == slotId })
    viewModelScope.launch {
      repository.updateLocalMatch(updated)
    }
  }

  fun recordLocalBall(
    record: LocalMatchRecord,
    ballToken: String,
    strikerSlotId: String? = null,
    bowlerSlotId: String? = null,
  ) {
    if (record.status == "completed") return
    val isTeamA = record.battingTeamIndex == 1L
    val currentRuns = if (isTeamA) record.teamARuns else record.teamBRuns
    val currentWickets = if (isTeamA) record.teamAWickets else record.teamBWickets
    val currentBalls = if (isTeamA) record.teamABalls else record.teamBBalls

    val runsToAdd =
      when (ballToken) {
        "0", "W" -> 0L
        "1", "WD", "NB" -> 1L
        "2" -> 2L
        "3" -> 3L
        "4" -> 4L
        "6" -> 6L
        else -> 0L
      }
    val wicketToAdd = if (ballToken == "W" && currentWickets < 10L) 1L else 0L
    val legalBallToAdd = if (ballToken == "WD" || ballToken == "NB") 0L else 1L

    val nextRuns = currentRuns + runsToAdd
    val nextWickets = (currentWickets + wicketToAdd).coerceAtMost(10L)
    val nextBalls = currentBalls + legalBallToAdd
    val nextRecent = (record.recentBalls + ballToken).takeLast(18)
    val nextRoster =
      PlayerIdCodec.applyBallToRoster(
        roster = record.rosterPlayers,
        ballToken = ballToken,
        strikerSlotId = strikerSlotId,
        bowlerSlotId = bowlerSlotId,
      )

    val updated =
      if (isTeamA) {
        record.copy(
          teamARuns = nextRuns,
          teamAWickets = nextWickets,
          teamABalls = nextBalls,
          recentBalls = nextRecent,
          rosterPlayers = nextRoster,
          resultText = "${record.teamAName}: $nextRuns/$nextWickets (${record.oversDisplay(nextBalls)} ov)",
        )
      } else {
        val target = record.teamARuns + 1
        val chased = nextRuns >= target
        val maxBalls = record.totalOvers * 6L
        val inningsDone = chased || nextWickets >= 10L || nextBalls >= maxBalls
        val nextStatus = if (inningsDone) "completed" else "live"
        val resultMsg =
          when {
            chased -> "${record.teamBName} won by ${10 - nextWickets} wickets"
            inningsDone && record.teamARuns > nextRuns -> "${record.teamAName} won by ${record.teamARuns - nextRuns} runs"
            inningsDone && record.teamARuns == nextRuns -> "Match tied!"
            else -> "${record.teamBName} need ${target - nextRuns} runs"
          }
        record.copy(
          teamBRuns = nextRuns,
          teamBWickets = nextWickets,
          teamBBalls = nextBalls,
          recentBalls = nextRecent,
          rosterPlayers = nextRoster,
          status = nextStatus,
          resultText = resultMsg,
        )
      }

    viewModelScope.launch {
      persistAndSyncIfCompleted(record, updated)
    }
  }

  fun switchToSecondInnings(record: LocalMatchRecord) {
    if (record.status == "completed" || record.inningsNumber == 2L) return
    val updated =
      record.copy(
        battingTeamIndex = 2L,
        inningsNumber = 2L,
        recentBalls = emptyList(),
        resultText = "${record.teamBName} need ${record.teamARuns + 1} runs in ${record.totalOvers} overs",
      )
    viewModelScope.launch {
      repository.updateLocalMatch(updated)
    }
  }

  fun finishLocalMatch(record: LocalMatchRecord) {
    if (record.status == "completed") return
    val resultMsg =
      when {
        record.inningsNumber == 1L -> "${record.teamAName} finished at ${record.teamARuns}/${record.teamAWickets}"
        record.teamBRuns > record.teamARuns -> "${record.teamBName} won by ${10 - record.teamBWickets} wickets"
        record.teamARuns > record.teamBRuns -> "${record.teamAName} won by ${record.teamARuns - record.teamBRuns} runs"
        else -> "Match tied!"
      }
    val completed = record.copy(status = "completed", resultText = resultMsg)
    viewModelScope.launch {
      persistAndSyncIfCompleted(record, completed)
    }
  }

  private suspend fun persistAndSyncIfCompleted(
    previous: LocalMatchRecord,
    next: LocalMatchRecord,
  ) {
    if (next.status == "completed" && !previous.statsSynced) {
      val syncRes =
        repository.syncMatchPlayerStatsToProfiles(
          tournamentName = next.tournamentName,
          matchTitle = next.matchTitle,
          rosterPlayers = next.rosterPlayers,
        )
      val savedCount = syncRes.getOrDefault(0)
      val guestCount = next.guestPlayerCount()
      val finalRecord = next.copy(statsSynced = savedCount > 0)
      repository.updateLocalMatch(finalRecord)
      _actionMessage.value =
        when {
          savedCount > 0 && guestCount > 0 ->
            "Saved stats to $savedCount ID-linked profile(s). $guestCount guest(s) not saved."
          savedCount > 0 ->
            "Tournament stats saved to $savedCount Player Profile(s)!"
          guestCount > 0 ->
            "Match finished. Guest players (no Unique ID) were not saved to any profile."
          else ->
            "Match completed!"
        }
    } else {
      repository.updateLocalMatch(next)
    }
  }

  fun deleteLocalMatch(matchId: String) {
    viewModelScope.launch {
      repository.deleteLocalMatch(matchId)
    }
  }
}
