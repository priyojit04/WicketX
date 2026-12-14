package com.example.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AccessRole
import com.example.data.model.ClubRecord
import com.example.data.model.EntitlementFeature
import com.example.data.model.GlobalFeedStats
import com.example.data.model.LocalMatchRecord
import com.example.data.model.MatchCategory
import com.example.data.model.MatchPlayerSlot
import com.example.data.model.ModerationReport
import com.example.data.model.PaginatedLiveMatches
import com.example.data.model.PaymentTransaction
import com.example.data.model.PlayerIdCodec
import com.example.data.model.PlayerProfileRecord
import com.example.data.model.SubscriptionBadge
import com.example.data.model.SubscriptionCatalog
import com.example.data.model.SubscriptionHistoryEntry
import com.example.data.model.SubscriptionPlanId
import com.example.data.model.SubscriptionStatusKey
import com.example.data.model.SubscriptionStatusSummary
import com.example.data.model.SupportTicket
import com.example.data.model.TeamRecord
import com.example.data.model.TournamentRecord
import com.example.data.model.UserAccount
import com.example.data.model.UserSubscription
import com.example.data.repository.WicketXRepository
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}

data class WicketXUserDashboard(
  val accessRole: AccessRole = AccessRole.GUEST,
  val account: UserAccount,
  val playerProfile: PlayerProfileRecord? = null,
  val managedPlayerProfiles: List<PlayerProfileRecord> = emptyList(),
  val publicMatches: List<LocalMatchRecord> = emptyList(),
  val publicTournaments: List<TournamentRecord> = emptyList(),
  val publicTeams: List<TeamRecord> = emptyList(),
  val publicClubs: List<ClubRecord> = emptyList(),
  val publicPlayers: List<PlayerProfileRecord> = emptyList(),
  val moderationReports: List<ModerationReport> = emptyList(),
  val supportTickets: List<SupportTicket> = emptyList(),
  val subscriptions: List<UserSubscription> = emptyList(),
  val transactions: List<PaymentTransaction> = emptyList(),
  val history: List<SubscriptionHistoryEntry> = emptyList(),
  val localMatches: List<LocalMatchRecord> = emptyList(),
  val statusSummary: SubscriptionStatusSummary,
  val globalStats: GlobalFeedStats =
    GlobalFeedStats.from(
      matches = publicMatches,
      tournaments = publicTournaments,
      teams = publicTeams,
      players = publicPlayers,
    ),
) {
  val isGuest: Boolean
    get() = accessRole == AccessRole.GUEST

  val isAuthenticated: Boolean
    get() = accessRole != AccessRole.GUEST

  val isAdmin: Boolean
    get() = accessRole == AccessRole.ADMIN

  fun canManageTournament(tournament: TournamentRecord): Boolean =
    isAdmin || (!isGuest && tournament.organizerUid == account.userId)

  fun canManageTeam(team: TeamRecord): Boolean =
    isAdmin || (!isGuest && team.ownerUserId == account.userId)

  fun canManageClub(club: ClubRecord): Boolean =
    isAdmin || (!isGuest && club.ownerUserId == account.userId)

  fun canManageMatch(match: LocalMatchRecord): Boolean =
    isAdmin || (!isGuest && match.userId == account.userId)

  fun hasFeature(feature: EntitlementFeature): Boolean =
    statusSummary.planId.tierRank >= feature.requiredTierRank

  companion object {
    fun guestDashboard(
      publicMatches: List<LocalMatchRecord> = emptyList(),
      publicTournaments: List<TournamentRecord> = emptyList(),
      publicTeams: List<TeamRecord> = emptyList(),
      publicClubs: List<ClubRecord> = emptyList(),
      publicPlayers: List<PlayerProfileRecord> = emptyList(),
    ): WicketXUserDashboard {
      val freeSpec = SubscriptionCatalog.findPlan(SubscriptionPlanId.FREE)
      return WicketXUserDashboard(
        accessRole = AccessRole.GUEST,
        account =
          UserAccount(
            userId = "",
            fullName = "Guest Explorer",
            role = "guest",
            activePlanId = SubscriptionPlanId.FREE.wireId,
            favoriteTeams = listOf("India", "RCB", "Australia"),
            favoritePlayers = emptyList(),
            reminderMatchIds = emptyList(),
            customAlertWickets = false,
            customAlertMilestones = false,
            customAlertPowerplay = false,
          ),
        publicMatches = publicMatches,
        publicTournaments = publicTournaments,
        publicTeams = publicTeams,
        publicClubs = publicClubs,
        publicPlayers = publicPlayers,
        statusSummary =
          SubscriptionStatusSummary(
            planId = SubscriptionPlanId.FREE,
            planName = freeSpec.name,
            badge = SubscriptionBadge("GUEST", "guest"),
            statusKey = SubscriptionStatusKey.NONE,
            statusMessage = "Browsing in read-only Guest Mode. Sign in to create or save.",
            priceDisplay = freeSpec.priceDisplay,
            startedAtMs = 0L,
            expiresAtMs = 0L,
            cancelAtPeriodEnd = false,
            unlockedFeatures =
              EntitlementFeature.entries
                .filter { it.requiredTierRank == 0 }
                .map { it.label },
            demoMode = false,
            activeSubscriptionDocId = null,
          ),
      )
    }
  }
}

class WicketXViewModel(
  private val repository: WicketXRepository,
  private val currentUserId: String?,
  private val currentUser: FirebaseUser?,
  private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
) : ViewModel() {

  private val _selectedTeamFilter =
    MutableStateFlow(savedStateHandle.get<String>(KEY_TEAM_FILTER) ?: "All")
  val selectedTeamFilter: StateFlow<String> = _selectedTeamFilter.asStateFlow()

  private val _selectedLiveCategory =
    MutableStateFlow(
      savedStateHandle.get<String>(KEY_LIVE_CATEGORY)
        ?.let { stored -> MatchCategory.entries.firstOrNull { it.name == stored } }
        ?: MatchCategory.ALL
    )
  val selectedLiveCategory: StateFlow<MatchCategory> = _selectedLiveCategory.asStateFlow()

  private val _searchQuery =
    MutableStateFlow(savedStateHandle.get<String>(KEY_SEARCH_QUERY) ?: "")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _actionMessage = MutableStateFlow<String?>(null)
  val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

  private val _isActionBusy = MutableStateFlow(false)
  val isActionBusy: StateFlow<Boolean> = _isActionBusy.asStateFlow()

  private val _lastReceipt = MutableStateFlow<PaymentTransaction?>(null)
  val lastReceipt: StateFlow<PaymentTransaction?> = _lastReceipt.asStateFlow()

  private val autoDowngradedSubIds = mutableSetOf<String>()

  private val _secondarySyncEnabled = MutableStateFlow(false)

  fun startSecondarySync() {
    if (!_secondarySyncEnabled.value) {
      _secondarySyncEnabled.value = true
    }
  }

  init {
    viewModelScope.launch {
      if (currentUser != null) {
        repository.ensureUserInitialized(currentUser).onFailure { err ->
          _actionMessage.value =
            err.localizedMessage?.takeIf { it.isNotBlank() }
              ?: "Account signed in, but failed to sync player profile. Please check your internet connection."
        }
      }
    }
  }

  private fun isVerifiedAdmin(account: UserAccount?): Boolean {
    if (currentUser == null || currentUserId.isNullOrBlank()) return false
    val isVerifiedOwnerEmail =
      currentUser.email?.equals(WicketXRepository.VERIFIED_ADMIN_EMAIL, ignoreCase = true) == true &&
        currentUser.isEmailVerified
    return isVerifiedOwnerEmail || account?.role == "admin"
  }

  fun autoDowngradeExpiredIfNeeded(subscriptions: List<UserSubscription>) {
    if (currentUserId.isNullOrBlank()) return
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

  private data class PublicDirectoryBundle(
    val matches: List<LocalMatchRecord>,
    val tournaments: List<TournamentRecord>,
    val teams: List<TeamRecord>,
    val clubs: List<ClubRecord>,
    val players: List<PlayerProfileRecord>,
  )

  private val _liveMatchesPageLimit = MutableStateFlow(20L)

  @OptIn(ExperimentalCoroutinesApi::class)
  val allLiveMatches: StateFlow<PaginatedLiveMatches> =
    _liveMatchesPageLimit
      .flatMapLatest { limit -> repository.observeLiveMatchesPaginated(limit) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = PaginatedLiveMatches(),
      )

  fun loadMoreLiveMatches() {
    val current = _liveMatchesPageLimit.value
    if (current < 500L) {
      _liveMatchesPageLimit.value = (current + 20L).coerceAtMost(500L)
    }
  }

  @OptIn(ExperimentalCoroutinesApi::class)
  private fun <T> deferredStream(
    defaultValue: T,
    provider: () -> Flow<T>,
  ): Flow<T> =
    _secondarySyncEnabled.flatMapLatest { enabled ->
      if (enabled) provider().onStart { emit(defaultValue) } else flowOf(defaultValue)
    }

  private val publicDirectoryFlow =
    combine(
      repository.observePublicMatches().onStart { emit(emptyList()) },
      repository.observePublicTournaments().onStart { emit(emptyList()) },
      deferredStream(emptyList()) { repository.observePublicTeams() },
      deferredStream(emptyList()) { repository.observePublicClubs() },
      deferredStream(emptyList()) { repository.observePublicPlayers() },
    ) { matches, tournaments, teams, clubs, players ->
      PublicDirectoryBundle(
        matches = matches,
        tournaments = tournaments,
        teams = teams,
        clubs = clubs,
        players = players,
      )
    }

  private fun buildInitialDashboard(): UiState<WicketXUserDashboard> {
    if (currentUserId.isNullOrBlank()) {
      return UiState.Success(WicketXUserDashboard.guestDashboard())
    }
    val initialAccount =
      UserAccount(
        userId = currentUserId,
        email = currentUser?.email ?: "",
        phoneNumber = currentUser?.phoneNumber ?: "",
        fullName = currentUser?.displayName?.takeIf { it.isNotBlank() }
          ?: currentUser?.phoneNumber?.takeLast(4)?.let { "Player $it" }
          ?: "Cricket Fan",
      )
    val summary = WicketXRepository.resolveStatusSummary(initialAccount, emptyList())
    val role = if (isVerifiedAdmin(initialAccount)) AccessRole.ADMIN else AccessRole.USER
    return UiState.Success(
      WicketXUserDashboard(
        accessRole = role,
        account = initialAccount,
        statusSummary = summary,
      )
    )
  }

  @OptIn(ExperimentalCoroutinesApi::class)
  private val authenticatedDashboardFlow: Flow<UiState<WicketXUserDashboard>> =
    if (currentUserId.isNullOrBlank()) {
      publicDirectoryFlow.map { pub ->
        UiState.Success(
          WicketXUserDashboard.guestDashboard(
            publicMatches = pub.matches,
            publicTournaments = pub.tournaments,
            publicTeams = pub.teams,
            publicClubs = pub.clubs,
            publicPlayers = pub.players,
          )
        )
      }
    } else {
      val uid = currentUserId
      val accountAndProfileFlow =
        repository.observeUserAccount(uid)
          .onStart { emit(null) }
          .flatMapLatest { account ->
            val uniqueId = account?.playerUniqueId.orEmpty()
            val isAdmin = isVerifiedAdmin(account)
            combine(
              deferredStream<PlayerProfileRecord?>(null) { repository.observePlayerProfile(uniqueId) },
              if (isAdmin) deferredStream(emptyList()) { repository.observeModerationReports() } else flowOf(emptyList()),
              deferredStream(emptyList()) { repository.observeUserSupportTickets(uid) },
            ) { profile, reports, tickets ->
              AccountMetadataTriple(account, profile, reports, tickets)
            }
          }

      val privateBundlesFlow =
        combine(
          accountAndProfileFlow,
          repository.observeSubscriptions(uid).onStart { emit(emptyList()) },
          deferredStream(emptyList()) { repository.observeTransactions(uid) },
          deferredStream(emptyList()) { repository.observeHistory(uid) },
          deferredStream(emptyList()) { repository.observeOwnedPlayerProfiles(uid) },
        ) { accountMeta, subs, txs, hist, ownedProfiles ->
          PrivateUserBundle(accountMeta, subs, txs, hist, ownedProfiles)
        }

      combine(privateBundlesFlow, publicDirectoryFlow) { priv, pub ->
        val (account, playerProfile, reports, tickets) = priv.accountMeta
        val resolvedAccount =
          account ?: UserAccount(
            userId = uid,
            email = currentUser?.email ?: "",
            phoneNumber = currentUser?.phoneNumber ?: "",
            fullName = currentUser?.displayName?.takeIf { it.isNotBlank() }
              ?: currentUser?.phoneNumber?.takeLast(4)?.let { "Player $it" }
              ?: "Cricket Fan",
          )
        val summary = WicketXRepository.resolveStatusSummary(resolvedAccount, priv.subs)
        val role = if (isVerifiedAdmin(resolvedAccount)) AccessRole.ADMIN else AccessRole.USER
        val manageableMatches =
          if (role == AccessRole.ADMIN) pub.matches
          else pub.matches.filter { it.userId == uid }
        UiState.Success(
          WicketXUserDashboard(
            accessRole = role,
            account = resolvedAccount,
            playerProfile = playerProfile,
            managedPlayerProfiles = priv.ownedProfiles,
            publicMatches = pub.matches,
            publicTournaments = pub.tournaments,
            publicTeams = pub.teams,
            publicClubs = pub.clubs,
            publicPlayers = pub.players,
            moderationReports = reports,
            supportTickets = tickets,
            subscriptions = priv.subs,
            transactions = priv.txs,
            history = priv.hist,
            localMatches = manageableMatches,
            statusSummary = summary,
          )
        )
      }
    }

  private data class AccountMetadataTriple(
    val account: UserAccount?,
    val playerProfile: PlayerProfileRecord?,
    val reports: List<ModerationReport>,
    val tickets: List<SupportTicket>,
  )

  private data class PrivateUserBundle(
    val accountMeta: AccountMetadataTriple,
    val subs: List<UserSubscription>,
    val txs: List<PaymentTransaction>,
    val hist: List<SubscriptionHistoryEntry>,
    val ownedProfiles: List<PlayerProfileRecord>,
  )

  val dashboardState: StateFlow<UiState<WicketXUserDashboard>> =
    authenticatedDashboardFlow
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
        started = SharingStarted.Eagerly,
        initialValue = buildInitialDashboard(),
      )

  fun setTeamFilter(team: String) {
    _selectedTeamFilter.value = team
    savedStateHandle[KEY_TEAM_FILTER] = team
  }

  fun setLiveCategory(category: MatchCategory) {
    _selectedLiveCategory.value = category
    savedStateHandle[KEY_LIVE_CATEGORY] = category.name
  }

  fun setSearchQuery(query: String) {
    _searchQuery.value = query
    savedStateHandle[KEY_SEARCH_QUERY] = query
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
      } else {
        _actionMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Sign in to follow players"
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
      } else {
        _actionMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Sign in to set reminders"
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

  fun syncPinnedMatch(matchId: String) {
    if (currentUserId.isNullOrBlank()) return
    viewModelScope.launch {
      repository.updatePinnedMatch(matchId)
    }
  }

  fun syncFavoriteTeamsQuiet(teams: List<String>) {
    if (currentUserId.isNullOrBlank()) return
    viewModelScope.launch {
      repository.updateFavoriteTeams(teams)
    }
  }

  fun unpinMatch() {
    val currentPinned = (dashboardState.value as? UiState.Success)?.data?.account?.pinnedMatchId ?: ""
    if (currentPinned.isEmpty() || currentUserId.isNullOrBlank()) return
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

  fun updateAccountName(fullName: String) {
    viewModelScope.launch {
      _isActionBusy.value = true
      val res = repository.updateUserFullName(fullName)
      _isActionBusy.value = false
      _actionMessage.value =
        if (res.isSuccess) "Account name updated"
        else res.exceptionOrNull()?.localizedMessage ?: "Could not update name"
    }
  }

  fun claimPlayerUniqueId(rawId: String, onCompleted: () -> Unit = {}) {
    viewModelScope.launch {
      _isActionBusy.value = true
      val res = repository.claimAndLinkPlayerProfile(rawId)
      _isActionBusy.value = false
      res.fold(
        onSuccess = { profile ->
          _actionMessage.value = "Linked Player Profile ${profile.playerUniqueId} to your account"
          onCompleted()
        },
        onFailure = { e ->
          _actionMessage.value = e.localizedMessage ?: "Could not claim Player Unique ID"
        },
      )
    }
  }

  fun createTournament(
    name: String,
    formatTag: String,
    venue: String,
    seasonSummary: String,
    maxTeams: Int,
    onCreated: () -> Unit = {},
  ) {
    val dash = (dashboardState.value as? UiState.Success)?.data ?: return
    viewModelScope.launch {
      _isActionBusy.value = true
      val res =
        repository.createTournament(
          name = name,
          formatTag = formatTag,
          venue = venue,
          seasonSummary = seasonSummary,
          maxTeams = maxTeams,
          organizerName = dash.account.fullName.ifBlank { "WicketX Organizer" },
        )
      _isActionBusy.value = false
      res.fold(
        onSuccess = {
          _actionMessage.value = "Tournament \"$name\" published!"
          onCreated()
        },
        onFailure = { e ->
          _actionMessage.value = e.localizedMessage ?: "Could not create tournament"
        },
      )
    }
  }

  fun updateTournamentStatus(tournamentId: String, status: String) {
    viewModelScope.launch {
      _isActionBusy.value = true
      val res = repository.updateTournamentStatus(tournamentId, status)
      _isActionBusy.value = false
      _actionMessage.value =
        if (res.isSuccess) "Tournament status updated to ${status.uppercase()}"
        else res.exceptionOrNull()?.localizedMessage ?: "Failed to update tournament"
    }
  }

  fun deleteTournament(tournamentId: String) {
    viewModelScope.launch {
      _isActionBusy.value = true
      val res = repository.deleteTournament(tournamentId)
      _isActionBusy.value = false
      _actionMessage.value =
        if (res.isSuccess) "Tournament removed"
        else res.exceptionOrNull()?.localizedMessage ?: "Failed to delete tournament"
    }
  }

  fun createTeam(
    name: String,
    shortCode: String,
    city: String,
    captainName: String,
    onCreated: () -> Unit = {},
  ) {
    val dash = (dashboardState.value as? UiState.Success)?.data
    val myPlayerId = dash?.account?.playerUniqueId?.takeIf { it.isNotBlank() }
    viewModelScope.launch {
      _isActionBusy.value = true
      val res =
        repository.createTeam(
          name = name,
          shortCode = shortCode,
          city = city,
          captainName = captainName,
          initialRosterIds = listOfNotNull(myPlayerId),
        )
      _isActionBusy.value = false
      res.fold(
        onSuccess = {
          _actionMessage.value = "Team \"$name\" created!"
          onCreated()
        },
        onFailure = { e ->
          _actionMessage.value = e.localizedMessage ?: "Could not create team"
        },
      )
    }
  }

  fun registerTeamInTournament(tournamentId: String, team: TeamRecord) {
    viewModelScope.launch {
      _isActionBusy.value = true
      val res = repository.registerTeamInTournament(tournamentId, team)
      _isActionBusy.value = false
      _actionMessage.value =
        if (res.isSuccess) "${team.name} registered in tournament!"
        else res.exceptionOrNull()?.localizedMessage ?: "Registration failed"
    }
  }

  fun submitModerationReport(
    targetType: String,
    targetId: String,
    targetName: String,
    reason: String,
  ) {
    viewModelScope.launch {
      _isActionBusy.value = true
      val res = repository.submitModerationReport(targetType, targetId, targetName, reason)
      _isActionBusy.value = false
      _actionMessage.value =
        if (res.isSuccess) "Report submitted for administrator review"
        else res.exceptionOrNull()?.localizedMessage ?: "Could not submit report"
    }
  }

  fun adminModerateTournament(tournamentId: String, suspend: Boolean, note: String) {
    viewModelScope.launch {
      _isActionBusy.value = true
      val res = repository.adminModerateTournament(tournamentId, suspend, note)
      _isActionBusy.value = false
      _actionMessage.value =
        if (res.isSuccess) {
          if (suspend) "Tournament suspended by admin" else "Tournament restored by admin"
        } else {
          res.exceptionOrNull()?.localizedMessage ?: "Admin action failed"
        }
    }
  }

  fun adminDeleteTeam(teamId: String) {
    viewModelScope.launch {
      _isActionBusy.value = true
      val res = repository.adminDeleteTeam(teamId)
      _isActionBusy.value = false
      _actionMessage.value =
        if (res.isSuccess) "Team removed by administrator"
        else res.exceptionOrNull()?.localizedMessage ?: "Admin delete failed"
    }
  }

  fun adminResolveReport(reportId: String, status: String, note: String) {
    viewModelScope.launch {
      _isActionBusy.value = true
      val res = repository.adminResolveModerationReport(reportId, status, note)
      _isActionBusy.value = false
      _actionMessage.value =
        if (res.isSuccess) "Report marked $status"
        else res.exceptionOrNull()?.localizedMessage ?: "Failed to update report"
    }
  }

  fun refreshSubscriptionStatus() {
    if (currentUserId.isNullOrBlank()) return
    viewModelScope.launch {
      _isActionBusy.value = true
      val res = repository.refreshSubscriptionStatus()
      _isActionBusy.value = false
      res.fold(
        onSuccess = { summary ->
          _actionMessage.value = "Subscription synced: ${summary.planName} (${summary.badge.label})"
        },
        onFailure = { e ->
          _actionMessage.value = e.localizedMessage ?: "Failed to sync subscription status"
        },
      )
    }
  }

  fun verifyBackendPayment(
    planId: SubscriptionPlanId,
    provider: String,
    paymentToken: String,
    orderId: String? = null,
    signature: String? = null,
    verificationEndpointUrl: String = "",
  ) {
    if (currentUserId.isNullOrBlank()) return
    viewModelScope.launch {
      _isActionBusy.value = true
      val res =
        repository.verifyBackendPayment(
          planId = planId,
          provider = provider,
          paymentToken = paymentToken,
          orderId = orderId,
          signature = signature,
          verificationEndpointUrl = verificationEndpointUrl,
        )
      _isActionBusy.value = false
      res.fold(
        onSuccess = { summary ->
          _actionMessage.value = "Verified ${summary.planName} membership"
        },
        onFailure = { e ->
          _actionMessage.value = e.localizedMessage ?: "Payment verification unavailable"
        },
      )
    }
  }

  fun adminGrantPlan(
    targetPlanId: SubscriptionPlanId,
    customDays: Int? = null,
    notesOverride: String? = null,
  ) {
    val dash = (dashboardState.value as? UiState.Success)?.data ?: return
    if (!dash.isAdmin) {
      _actionMessage.value = "Administrator privileges required"
      return
    }
    val activeSub =
      dash.subscriptions.firstOrNull {
        it.status != "expired" && it.planId != SubscriptionPlanId.FREE.wireId
      }
    viewModelScope.launch {
      _isActionBusy.value = true
      val res =
        repository.adminGrantSubscription(
          currentPlanId = dash.statusSummary.planId,
          existingActiveSub = activeSub,
          targetPlanId = targetPlanId,
          idempotencyKey = UUID.randomUUID().toString(),
          customDurationDays = customDays,
          notesOverride = notesOverride,
        )
      _isActionBusy.value = false
      res.fold(
        onSuccess = { tx ->
          _lastReceipt.value = tx
          _actionMessage.value = "Granted ${SubscriptionCatalog.findPlan(targetPlanId).name}"
        },
        onFailure = { e ->
          _actionMessage.value = e.localizedMessage ?: "Admin subscription grant failed"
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

  fun revokePaidPlanToFree(isAutoExpiry: Boolean = false) {
    val dash = (dashboardState.value as? UiState.Success)?.data ?: return
    if (!isAutoExpiry && !dash.isAdmin) {
      _actionMessage.value = "Administrator privileges required"
      return
    }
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
      val res = repository.createAdditionalPlayerProfile(displayName, roleLabel, claimedByCreator = false)
      _isActionBusy.value = false
      res.fold(
        onSuccess = { profile ->
          _actionMessage.value = "Created claimable Player ID ${profile.playerUniqueId} for ${profile.displayName}"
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

  fun updateOwnPlayerBio(
    playerUniqueId: String,
    displayName: String,
    roleLabel: String,
    nationality: String,
    battingStyle: String,
    bowlingStyle: String,
    photoUrl: String,
  ) {
    viewModelScope.launch {
      _isActionBusy.value = true
      val res =
        repository.updatePlayerBio(
          playerUniqueId = playerUniqueId,
          displayName = displayName,
          roleLabel = roleLabel,
          nationality = nationality,
          battingStyle = battingStyle,
          bowlingStyle = bowlingStyle,
          photoUrl = photoUrl,
          syncAccountName = true,
        )
      _isActionBusy.value = false
      _actionMessage.value =
        if (res.isSuccess) "Player profile updated"
        else res.exceptionOrNull()?.localizedMessage ?: "Could not update player profile"
    }
  }

  fun createLocalClubMatch(
    title: String = "Metro Titans vs Strikers",
    tournamentName: String = "",
    tournamentId: String = "",
    venue: String = "Oval Ground 2",
    overs: Int = 20,
    teamA: String = "Metro Titans",
    teamB: String = "Strikers",
    rosterPlayers: List<MatchPlayerSlot> = emptyList(),
    initialStatus: String = "live",
    onCreated: (String) -> Unit = {},
  ) {
    val creatorName = (dashboardState.value as? UiState.Success)?.data?.account?.fullName.orEmpty()
    viewModelScope.launch {
      _isActionBusy.value = true
      val res =
        repository.createLocalMatch(
          matchTitle = title,
          tournamentName = tournamentName,
          tournamentId = tournamentId,
          venue = venue,
          totalOvers = overs,
          teamAName = teamA,
          teamBName = teamB,
          rosterPlayers = rosterPlayers,
          creatorName = creatorName,
          initialStatus = initialStatus,
        )
      _isActionBusy.value = false
      res.fold(
        onSuccess = { id ->
          val linked = rosterPlayers.count { PlayerIdCodec.isLinkedSlot(it) }
          val guests = rosterPlayers.count { !PlayerIdCodec.isLinkedSlot(it) }
          _actionMessage.value =
            when {
              initialStatus == "upcoming" -> "Upcoming fixture scheduled in global feed"
              rosterPlayers.isEmpty() -> "Match scoring started"
              else -> "Match started · $linked ID-linked (stats saved), $guests Guest (not saved)"
            }
          onCreated(id)
        },
        onFailure = { e ->
          _actionMessage.value = e.localizedMessage ?: "Could not start match"
        },
      )
    }
  }

  fun startUpcomingMatch(record: LocalMatchRecord) {
    if (record.status != "upcoming") return
    val started =
      record.copy(
        status = "live",
        resultText =
          if (record.inningsNumber == 2L) "${record.teamBName} chasing ${record.teamARuns + 1}"
          else "1st innings in progress",
      )
    viewModelScope.launch {
      val res = repository.updateLocalMatch(started)
      _actionMessage.value =
        if (res.isSuccess) "Match is now LIVE!"
        else res.exceptionOrNull()?.localizedMessage ?: "Failed to start match"
    }
  }

  fun addPlayerSlotToMatch(record: LocalMatchRecord, newSlot: MatchPlayerSlot) {
    if (record.status == "completed" || record.status == "abandoned") return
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
    if (record.status == "completed" || record.status == "abandoned") return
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
    if (record.status == "completed" || record.status == "abandoned") return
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
          status = "live",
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
    if (record.status == "completed" || record.status == "abandoned" || record.inningsNumber == 2L) return
    val updated =
      record.copy(
        status = "live",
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
    if (record.status == "completed" || record.status == "abandoned") return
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

  fun abandonLocalMatch(
    record: LocalMatchRecord,
    reason: String = "Match abandoned",
  ) {
    if (record.status == "completed" || record.status == "abandoned") return
    val abandoned =
      record.copy(
        status = "abandoned",
        resultText = reason.trim().ifEmpty { "Match abandoned" }.take(140),
      )
    viewModelScope.launch {
      val res = repository.updateLocalMatch(abandoned)
      _actionMessage.value =
        if (res.isSuccess) "Match marked as Abandoned"
        else res.exceptionOrNull()?.localizedMessage ?: "Failed to mark match as abandoned"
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

  fun deleteTeam(teamId: String) {
    viewModelScope.launch {
      _isActionBusy.value = true
      val res = repository.deleteTeam(teamId)
      _isActionBusy.value = false
      _actionMessage.value =
        if (res.isSuccess) "Team removed"
        else res.exceptionOrNull()?.localizedMessage ?: "Failed to remove team"
    }
  }

  fun registerClub(
    name: String,
    shortCode: String,
    city: String,
    homeGround: String,
    category: String,
    description: String,
    onRegistered: () -> Unit = {},
  ) {
    val dash = (dashboardState.value as? UiState.Success)?.data
    val ownerName = dash?.account?.fullName?.ifBlank { "Club Admin" } ?: "Club Admin"
    viewModelScope.launch {
      _isActionBusy.value = true
      val res =
        repository.registerClub(
          name = name,
          shortCode = shortCode,
          city = city,
          homeGround = homeGround,
          category = category,
          description = description,
          ownerName = ownerName,
        )
      _isActionBusy.value = false
      res.fold(
        onSuccess = {
          _actionMessage.value = "Club \"$name\" registered!"
          onRegistered()
        },
        onFailure = { e ->
          _actionMessage.value = e.localizedMessage ?: "Could not register club"
        },
      )
    }
  }

  fun deleteClub(clubId: String) {
    viewModelScope.launch {
      _isActionBusy.value = true
      val res = repository.deleteClub(clubId)
      _isActionBusy.value = false
      _actionMessage.value =
        if (res.isSuccess) "Club removed"
        else res.exceptionOrNull()?.localizedMessage ?: "Failed to remove club"
    }
  }

  fun toggleFollowClub(clubId: String, clubName: String = "club") {
    val current = (dashboardState.value as? UiState.Success)?.data?.account?.followedClubIds ?: emptyList()
    viewModelScope.launch {
      val res = repository.toggleFollowClub(clubId, current)
      if (res.isSuccess) {
        val added = !current.contains(clubId)
        _actionMessage.value = if (added) "Following $clubName" else "Unfollowed $clubName"
      } else {
        _actionMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Sign in to follow clubs"
      }
    }
  }

  fun submitSupportTicket(
    category: String,
    subject: String,
    message: String,
    onSubmitted: () -> Unit = {},
  ) {
    val dash = (dashboardState.value as? UiState.Success)?.data
    val userName = dash?.account?.fullName?.ifBlank { "WicketX Member" } ?: "WicketX Member"
    viewModelScope.launch {
      _isActionBusy.value = true
      val res =
        repository.submitSupportTicket(
          userName = userName,
          category = category,
          subject = subject,
          message = message,
        )
      _isActionBusy.value = false
      res.fold(
        onSuccess = {
          _actionMessage.value = "Support request submitted"
          onSubmitted()
        },
        onFailure = { e ->
          _actionMessage.value = e.localizedMessage ?: "Could not submit support request"
        },
      )
    }
  }

  companion object {
    private const val KEY_TEAM_FILTER = "wicketx_team_filter"
    private const val KEY_LIVE_CATEGORY = "wicketx_live_category"
    private const val KEY_SEARCH_QUERY = "wicketx_search_query"
  }
}
