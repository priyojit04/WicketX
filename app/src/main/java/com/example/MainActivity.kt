package com.example

import android.Manifest
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.SportsCricket
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.util.Consumer
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.auth.findActivity
import com.example.data.auth.signOut
import com.example.data.model.CricketMatch
import com.example.data.model.EntitlementFeature
import com.example.data.model.NewsArticle
import com.example.data.model.SubscriptionPlanId
import com.example.data.preferences.AppLaunchSessionManager
import com.example.data.preferences.AppLaunchSessionStore
import com.example.data.preferences.InMemoryLiveScorePreferencesStore
import com.example.data.preferences.LaunchDisposition
import com.example.data.preferences.LiveScorePreferences
import com.example.data.preferences.OnboardingPreferences
import com.example.data.repository.CricketCatalogData
import com.example.data.repository.WicketXRepository
import com.example.data.update.AppUpdatePreferences
import com.example.data.update.AppUpdateRepository
import com.example.data.update.AppUpdateState
import com.example.notifications.CricketFollowCatalog
import com.example.notifications.LiveScoreBackgroundScheduler
import com.example.notifications.LiveScorePinNotifier
import com.example.notifications.SmartLiveScoreCoordinator
import com.example.notifications.TrackedLiveMatch
import com.example.ui.components.PinnedLiveScoreBar
import com.example.ui.components.WicketXTopBar
import com.example.ui.screens.AllLiveMatchesScreen
import com.example.ui.screens.AppUpdateDialog
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.FavoriteTeamsEditorDialog
import com.example.ui.screens.FollowingScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LocalMatchScorerScreen
import com.example.ui.screens.MatchCentreScreen
import com.example.ui.screens.MatchesTabScreen
import com.example.ui.screens.MoreMenuOption
import com.example.ui.screens.MyClubsScreen
import com.example.ui.screens.MyMatchesScreen
import com.example.ui.screens.MyTeamsScreen
import com.example.ui.screens.MyTournamentsScreen
import com.example.ui.screens.NewsArticleReaderScreen
import com.example.ui.screens.NewsTabScreen
import com.example.ui.screens.NotificationsDialog
import com.example.ui.screens.PublicPlayerDetailDialog
import com.example.ui.screens.RegisterClubScreen
import com.example.ui.screens.SearchModalScreen
import com.example.ui.screens.SeriesTabScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SignInRequiredDialog
import com.example.ui.screens.SubscriptionPlansScreen
import com.example.ui.screens.SupportScreen
import com.example.ui.screens.TournamentDetailsScreen
import com.example.ui.screens.WelcomeAndOnboardingFlow
import com.example.ui.screens.WicketXMoreMenuSheet
import com.example.ui.screens.profile.PlayerProfileHub
import com.example.ui.screens.profile.ProfileDashboardSection
import com.example.ui.theme.WicketXTheme
import com.example.ui.theme.WicketXThemeTokens
import com.example.ui.viewmodel.UiState
import com.example.ui.viewmodel.WicketXUserDashboard
import com.example.ui.viewmodel.WicketXViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch

enum class WicketXTab(
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
) {
  HOME(R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
  MATCHES(R.string.nav_matches, Icons.Filled.SportsCricket, Icons.Outlined.SportsCricket, "nav_matches"),
  SERIES(R.string.nav_series, Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_series"),
  NEWS(R.string.nav_news, Icons.Filled.Newspaper, Icons.Outlined.Newspaper, "nav_news"),
  MORE(R.string.nav_more, Icons.Filled.Menu, Icons.Outlined.Menu, "nav_more"),
}

sealed interface WicketXOverlay {
  data object AllLiveMatches : WicketXOverlay
  data class MatchCentre(val matchId: String, val returnToOverlayKey: String? = null) : WicketXOverlay
  data class TournamentDetails(val tournamentId: String, val returnToOverlayKey: String? = null) : WicketXOverlay
  data class LocalScorer(
    val matchId: String?,
    val tournamentName: String? = null,
    val tournamentId: String? = null,
  ) : WicketXOverlay
  data object SubscriptionPlans : WicketXOverlay
  data object Search : WicketXOverlay
  data class NewsReader(val articleId: String) : WicketXOverlay
  data object Profile : WicketXOverlay
  data object MyProfile : WicketXOverlay
  data object MyMatches : WicketXOverlay
  data object MyTournaments : WicketXOverlay
  data object MyTeams : WicketXOverlay
  data object MyClubs : WicketXOverlay
  data object RegisterClub : WicketXOverlay
  data object Following : WicketXOverlay
  data object Settings : WicketXOverlay
  data object Support : WicketXOverlay
}

enum class AuthModalMode {
  SIGN_IN,
  CREATE_ACCOUNT,
}

sealed interface PendingAuthAction {
  val label: String

  data object CreateTournament : PendingAuthAction {
    override val label = "Create Tournament"
  }

  data object CreateTeam : PendingAuthAction {
    override val label = "Create Cricket Team"
  }

  data class RegisterTeam(val tournamentId: String) : PendingAuthAction {
    override val label = "Register Team in Tournament"
  }

  data object ReportTournament : PendingAuthAction {
    override val label = "Submit Moderation Report"
  }

  data class OpenLocalScorer(
    val matchId: String?,
    val tournamentName: String? = null,
    val tournamentId: String? = null,
  ) : PendingAuthAction {
    override val label = "Score a Live Match"
  }

  data class DeleteLocalMatch(val matchId: String) : PendingAuthAction {
    override val label = "Delete Club Match"
  }

  data object EditFavoriteTeams : PendingAuthAction {
    override val label = "Save Favorite Teams"
  }

  data class ToggleFavoritePlayer(val playerName: String) : PendingAuthAction {
    override val label = "Follow Player"
  }

  data class ToggleReminder(val matchId: String) : PendingAuthAction {
    override val label = "Set Match Reminder"
  }

  data class TogglePinMatch(val matchId: String) : PendingAuthAction {
    override val label = "Pin Live Score"
  }

  data object OpenSubscriptionPlans : PendingAuthAction {
    override val label = "Manage Membership Plans"
  }

  data object ClaimPlayerId : PendingAuthAction {
    override val label = "Claim or Link Player Unique ID"
  }

  data object CreateTeammatePlayerId : PendingAuthAction {
    override val label = "Create Squad Player Unique ID"
  }

  data class UpdatePlayerRole(val uniqueId: String, val role: String) : PendingAuthAction {
    override val label = "Update Player Profile Role"
  }

  data object EditAccountName : PendingAuthAction {
    override val label = "Edit Account Name"
  }

  data object OpenMyProfile : PendingAuthAction {
    override val label = "View My Profile"
  }

  data object OpenMyMatches : PendingAuthAction {
    override val label = "View My Matches"
  }

  data object OpenMyTournaments : PendingAuthAction {
    override val label = "View My Tournaments"
  }

  data object OpenMyTeams : PendingAuthAction {
    override val label = "View My Teams"
  }

  data object OpenMyClubs : PendingAuthAction {
    override val label = "View My Clubs"
  }

  data object RegisterClub : PendingAuthAction {
    override val label = "Register As Club"
  }

  data object OpenFollowing : PendingAuthAction {
    override val label = "View Following"
  }

  data class ToggleFollowClub(val clubId: String, val clubName: String) : PendingAuthAction {
    override val label = "Follow Club"
  }
}

private val WicketXOverlaySaver: Saver<WicketXOverlay?, Any> =
  listSaver(
    save = { overlay ->
      when (overlay) {
        null -> emptyList()
        WicketXOverlay.AllLiveMatches -> listOf("all_live_matches")
        is WicketXOverlay.MatchCentre -> listOf("match_centre", overlay.matchId, overlay.returnToOverlayKey.orEmpty())
        is WicketXOverlay.TournamentDetails ->
          listOf("tournament_details", overlay.tournamentId, overlay.returnToOverlayKey.orEmpty())
        is WicketXOverlay.LocalScorer ->
          listOf(
            "local_scorer",
            if (overlay.matchId == null) "0" else "1",
            overlay.matchId.orEmpty(),
            if (overlay.tournamentName == null) "0" else "1",
            overlay.tournamentName.orEmpty(),
            if (overlay.tournamentId == null) "0" else "1",
            overlay.tournamentId.orEmpty(),
          )
        WicketXOverlay.SubscriptionPlans -> listOf("subscription_plans")
        WicketXOverlay.Search -> listOf("search")
        is WicketXOverlay.NewsReader -> listOf("news_reader", overlay.articleId)
        WicketXOverlay.Profile -> listOf("profile")
        WicketXOverlay.MyProfile -> listOf("my_profile")
        WicketXOverlay.MyMatches -> listOf("my_matches")
        WicketXOverlay.MyTournaments -> listOf("my_tournaments")
        WicketXOverlay.MyTeams -> listOf("my_teams")
        WicketXOverlay.MyClubs -> listOf("my_clubs")
        WicketXOverlay.RegisterClub -> listOf("register_club")
        WicketXOverlay.Following -> listOf("following")
        WicketXOverlay.Settings -> listOf("settings")
        WicketXOverlay.Support -> listOf("support")
      }
    },
    restore = { saved ->
      val values = saved.filterIsInstance<String>()
      when (values.firstOrNull()) {
        "all_live_matches" -> WicketXOverlay.AllLiveMatches
        "match_centre" -> {
          val mid = values.getOrNull(1)
          val returnKey = values.getOrNull(2)?.takeIf { it.isNotBlank() }
          mid?.let { WicketXOverlay.MatchCentre(it, returnKey) }
        }
        "tournament_details" -> {
          val tid = values.getOrNull(1)
          val returnKey = values.getOrNull(2)?.takeIf { it.isNotBlank() }
          tid?.let { WicketXOverlay.TournamentDetails(it, returnKey) }
        }
        "local_scorer" -> {
          val hasMatchId = values.getOrNull(1) == "1"
          val matchId = if (hasMatchId) values.getOrNull(2) else null
          val hasTournament = values.getOrNull(3) == "1"
          val tournamentName = if (hasTournament) values.getOrNull(4) else null
          val hasTournamentId = values.getOrNull(5) == "1"
          val tournamentId = if (hasTournamentId) values.getOrNull(6) else null
          WicketXOverlay.LocalScorer(matchId = matchId, tournamentName = tournamentName, tournamentId = tournamentId)
        }
        "subscription_plans" -> WicketXOverlay.SubscriptionPlans
        "search" -> WicketXOverlay.Search
        "news_reader" -> values.getOrNull(1)?.let { WicketXOverlay.NewsReader(it) }
        "profile" -> WicketXOverlay.Profile
        "my_profile" -> WicketXOverlay.MyProfile
        "my_matches" -> WicketXOverlay.MyMatches
        "my_tournaments" -> WicketXOverlay.MyTournaments
        "my_teams" -> WicketXOverlay.MyTeams
        "my_clubs" -> WicketXOverlay.MyClubs
        "register_club" -> WicketXOverlay.RegisterClub
        "following" -> WicketXOverlay.Following
        "settings" -> WicketXOverlay.Settings
        "support" -> WicketXOverlay.Support
        else -> null
      }
    },
  )

private val PendingAuthActionSaver: Saver<PendingAuthAction?, Any> =
  listSaver(
    save = { action ->
      when (action) {
        null -> emptyList()
        PendingAuthAction.CreateTournament -> listOf("create_tournament")
        PendingAuthAction.CreateTeam -> listOf("create_team")
        is PendingAuthAction.RegisterTeam -> listOf("register_team", action.tournamentId)
        PendingAuthAction.ReportTournament -> listOf("report_tournament")
        is PendingAuthAction.OpenLocalScorer ->
          listOf(
            "open_local_scorer",
            if (action.matchId == null) "0" else "1",
            action.matchId.orEmpty(),
            if (action.tournamentName == null) "0" else "1",
            action.tournamentName.orEmpty(),
            if (action.tournamentId == null) "0" else "1",
            action.tournamentId.orEmpty(),
          )
        is PendingAuthAction.DeleteLocalMatch -> listOf("delete_local_match", action.matchId)
        PendingAuthAction.EditFavoriteTeams -> listOf("edit_favorite_teams")
        is PendingAuthAction.ToggleFavoritePlayer -> listOf("toggle_favorite_player", action.playerName)
        is PendingAuthAction.ToggleReminder -> listOf("toggle_reminder", action.matchId)
        is PendingAuthAction.TogglePinMatch -> listOf("toggle_pin_match", action.matchId)
        PendingAuthAction.OpenSubscriptionPlans -> listOf("open_subscription_plans")
        PendingAuthAction.ClaimPlayerId -> listOf("claim_player_id")
        PendingAuthAction.CreateTeammatePlayerId -> listOf("create_teammate_player_id")
        is PendingAuthAction.UpdatePlayerRole -> listOf("update_player_role", action.uniqueId, action.role)
        PendingAuthAction.EditAccountName -> listOf("edit_account_name")
        PendingAuthAction.OpenMyProfile -> listOf("open_my_profile")
        PendingAuthAction.OpenMyMatches -> listOf("open_my_matches")
        PendingAuthAction.OpenMyTournaments -> listOf("open_my_tournaments")
        PendingAuthAction.OpenMyTeams -> listOf("open_my_teams")
        PendingAuthAction.OpenMyClubs -> listOf("open_my_clubs")
        PendingAuthAction.RegisterClub -> listOf("register_club")
        PendingAuthAction.OpenFollowing -> listOf("open_following")
        is PendingAuthAction.ToggleFollowClub -> listOf("toggle_follow_club", action.clubId, action.clubName)
      }
    },
    restore = { saved ->
      val values = saved.filterIsInstance<String>()
      when (values.firstOrNull()) {
        "create_tournament" -> PendingAuthAction.CreateTournament
        "create_team" -> PendingAuthAction.CreateTeam
        "register_team" -> values.getOrNull(1)?.let { PendingAuthAction.RegisterTeam(it) }
        "report_tournament" -> PendingAuthAction.ReportTournament
        "open_local_scorer" -> {
          val matchId = if (values.getOrNull(1) == "1") values.getOrNull(2) else null
          val tournamentName = if (values.getOrNull(3) == "1") values.getOrNull(4) else null
          val tournamentId = if (values.getOrNull(5) == "1") values.getOrNull(6) else null
          PendingAuthAction.OpenLocalScorer(matchId = matchId, tournamentName = tournamentName, tournamentId = tournamentId)
        }
        "delete_local_match" -> values.getOrNull(1)?.let { PendingAuthAction.DeleteLocalMatch(it) }
        "edit_favorite_teams" -> PendingAuthAction.EditFavoriteTeams
        "toggle_favorite_player" -> values.getOrNull(1)?.let { PendingAuthAction.ToggleFavoritePlayer(it) }
        "toggle_reminder" -> values.getOrNull(1)?.let { PendingAuthAction.ToggleReminder(it) }
        "toggle_pin_match" -> values.getOrNull(1)?.let { PendingAuthAction.TogglePinMatch(it) }
        "open_subscription_plans" -> PendingAuthAction.OpenSubscriptionPlans
        "claim_player_id" -> PendingAuthAction.ClaimPlayerId
        "create_teammate_player_id" -> PendingAuthAction.CreateTeammatePlayerId
        "update_player_role" -> {
          val uniqueId = values.getOrNull(1)
          val role = values.getOrNull(2)
          if (uniqueId != null && role != null) PendingAuthAction.UpdatePlayerRole(uniqueId, role) else null
        }
        "edit_account_name" -> PendingAuthAction.EditAccountName
        "open_my_profile" -> PendingAuthAction.OpenMyProfile
        "open_my_matches" -> PendingAuthAction.OpenMyMatches
        "open_my_tournaments" -> PendingAuthAction.OpenMyTournaments
        "open_my_teams" -> PendingAuthAction.OpenMyTeams
        "open_my_clubs" -> PendingAuthAction.OpenMyClubs
        "register_club" -> PendingAuthAction.RegisterClub
        "open_following" -> PendingAuthAction.OpenFollowing
        "toggle_follow_club" -> {
          val clubId = values.getOrNull(1)
          val clubName = values.getOrNull(2) ?: "club"
          clubId?.let { PendingAuthAction.ToggleFollowClub(it, clubName) }
        }
        else -> null
      }
    },
  )

class MainActivity : ComponentActivity() {
  private lateinit var launchSessionManager: AppLaunchSessionManager

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    launchSessionManager = AppLaunchSessionManager(applicationContext)
    val disposition =
      launchSessionManager.resolveLaunchDisposition(hasSavedInstanceState = savedInstanceState != null)
    val isFreshLaunch = disposition == LaunchDisposition.FRESH_LAUNCH
    if (isFreshLaunch) {
      launchSessionManager.beginFreshLaunch()
    } else if (savedInstanceState != null) {
      launchSessionManager.restoreActiveSession()
    }

    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
    )
    val initialOpenMatchId = intent?.getStringExtra(LiveScorePinNotifier.EXTRA_OPEN_MATCH_ID)
    setContent {
      WicketXTheme {
        WicketXRootApp(
          initialOpenMatchId = initialOpenMatchId,
          initialShowIntro = isFreshLaunch,
          sessionStore = launchSessionManager,
          onExplicitExit = {
            launchSessionManager.clearSessionOnExit()
            finish()
          },
        )
      }
    }
  }

  override fun onDestroy() {
    if (isFinishing && !isChangingConfigurations && ::launchSessionManager.isInitialized) {
      launchSessionManager.clearSessionOnExit()
    }
    super.onDestroy()
  }
}

@Composable
private fun authStateFlow() = remember {
  callbackFlow {
    val auth = Firebase.auth
    val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
      trySend(firebaseAuth.currentUser)
    }
    auth.addAuthStateListener(listener)
    awaitClose { auth.removeAuthStateListener(listener) }
  }
}

@Composable
fun WicketXRootApp(
  initialOpenMatchId: String? = null,
  initialShowIntro: Boolean = true,
  sessionStore: AppLaunchSessionStore? = null,
  onExplicitExit: () -> Unit = {},
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }
  val onboardingPrefs = remember(context) { OnboardingPreferences(context) }
  val effectiveSessionStore = sessionStore ?: remember(context) { AppLaunchSessionManager(context) }
  val currentUser by authStateFlow().collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

  var showIntroFlow by rememberSaveable {
    mutableStateOf(initialShowIntro)
  }
  LaunchedEffect(showIntroFlow) {
    if (!showIntroFlow) {
      effectiveSessionStore.markSessionStarted()
    }
  }

  var pendingOpenMatchId by rememberSaveable { mutableStateOf(initialOpenMatchId) }
  val activity = context.findActivity() as? ComponentActivity
  DisposableEffect(activity) {
    val listener =
      Consumer<Intent> { newIntent ->
        val openId = newIntent.getStringExtra(LiveScorePinNotifier.EXTRA_OPEN_MATCH_ID)
        if (!openId.isNullOrBlank()) {
          pendingOpenMatchId = openId
        }
      }
    activity?.addOnNewIntentListener(listener)
    onDispose { activity?.removeOnNewIntentListener(listener) }
  }

  val sessionKey = currentUser?.uid ?: "guest"
  val viewModel: WicketXViewModel =
    viewModel(
      key = sessionKey,
      factory = viewModelFactory {
        initializer {
          val app = checkNotNull(this[APPLICATION_KEY])
          val savedStateHandle = createSavedStateHandle()
          val dbId = app.getString(R.string.firestore_database_id)
          val firestore = FirebaseFirestore.getInstance(dbId)
          WicketXViewModel(
            repository = WicketXRepository(firestore),
            currentUserId = currentUser?.uid,
            currentUser = currentUser,
            savedStateHandle = savedStateHandle,
          )
        }
      },
    )

  Surface(
    modifier = Modifier.fillMaxSize(),
    color = MaterialTheme.colorScheme.background,
  ) {
    if (showIntroFlow) {
      WelcomeAndOnboardingFlow(
        onComplete = {
          onboardingPrefs.markOnboardingCompleted()
          effectiveSessionStore.markSessionStarted()
          showIntroFlow = false
        },
      )
    } else {
      WicketXMainShell(
        viewModel = viewModel,
        sessionKey = sessionKey,
        currentUser = currentUser,
        pendingOpenMatchId = pendingOpenMatchId,
        onConsumedOpenMatch = { pendingOpenMatchId = null },
        onReplayOnboarding = { showIntroFlow = true },
        onExplicitExit = onExplicitExit,
        onSignOut = {
          LiveScorePinNotifier.cancelPinnedNotification(context)
          signOut(
            credentialManager = credentialManager,
            scope = scope,
          )
        },
      )
    }
  }
}

@Composable
private fun WicketXMainShell(
  viewModel: WicketXViewModel,
  sessionKey: String,
  currentUser: FirebaseUser?,
  pendingOpenMatchId: String?,
  onConsumedOpenMatch: () -> Unit,
  onReplayOnboarding: () -> Unit,
  onExplicitExit: () -> Unit,
  onSignOut: () -> Unit,
) {
  val context = LocalContext.current
  val colors = WicketXThemeTokens.colors

  LaunchedEffect(viewModel) {
    viewModel.startSecondarySync()
  }

  val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
  val allLiveMatchesState by viewModel.allLiveMatches.collectAsStateWithLifecycle()
  val selectedTeamFilter by viewModel.selectedTeamFilter.collectAsStateWithLifecycle()
  val selectedLiveCategory by viewModel.selectedLiveCategory.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()
  val isActionBusy by viewModel.isActionBusy.collectAsStateWithLifecycle()
  val lastReceipt by viewModel.lastReceipt.collectAsStateWithLifecycle()

  var currentTab by rememberSaveable { mutableStateOf(WicketXTab.HOME) }
  var showMoreMenu by rememberSaveable { mutableStateOf(false) }
  var selectedSeriesId by rememberSaveable { mutableStateOf<String?>(null) }
  var activeOverlay by rememberSaveable(stateSaver = WicketXOverlaySaver) { mutableStateOf(null) }
  var showTeamsEditor by rememberSaveable { mutableStateOf(false) }
  var showNotificationsDialog by rememberSaveable { mutableStateOf(false) }
  var activePlayerDialogId by rememberSaveable { mutableStateOf<String?>(null) }

  // Guest-to-Auth action interception & intent preservation state
  var promptAction by rememberSaveable(stateSaver = PendingAuthActionSaver) { mutableStateOf(null) }
  var authModalMode by rememberSaveable { mutableStateOf<AuthModalMode?>(null) }
  var pendingAuthAction by rememberSaveable(stateSaver = PendingAuthActionSaver) { mutableStateOf(null) }

  var openCreateTournamentRequest by rememberSaveable { mutableStateOf(false) }
  var openCreateTeamRequest by rememberSaveable { mutableStateOf(false) }
  var pendingRegisterTournamentId by rememberSaveable { mutableStateOf<String?>(null) }
  var openClaimPlayerIdRequest by rememberSaveable { mutableStateOf(false) }
  var openCreateTeammateRequest by rememberSaveable { mutableStateOf(false) }
  var openEditNameRequest by rememberSaveable { mutableStateOf(false) }
  var profileSectionKey by rememberSaveable { mutableStateOf(ProfileDashboardSection.DASHBOARD.routeKey) }
  var subscriptionReturnOverlayKey by rememberSaveable { mutableStateOf<String?>(null) }
  var registerClubReturnOverlayKey by rememberSaveable { mutableStateOf<String?>(null) }

  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val lifecycleOwner = LocalLifecycleOwner.current
  val liveScorePrefs = remember(context) { LiveScorePreferences(context) }
  val liveSettings by liveScorePrefs.settingsState.collectAsStateWithLifecycle()
  val appUpdatePrefs = remember(context) { AppUpdatePreferences(context) }
  val updateSettings by appUpdatePrefs.settingsState.collectAsStateWithLifecycle()
  val smartCoordinator = remember(liveScorePrefs) { SmartLiveScoreCoordinator(liveScorePrefs) }
  var activeTrackedMatches by remember { mutableStateOf<List<TrackedLiveMatch>>(emptyList()) }
  var notificationPermissionVersion by remember { mutableIntStateOf(0) }
  var hasSeededAccountFavorites by rememberSaveable(sessionKey) { mutableStateOf(false) }
  var updateState by remember { mutableStateOf<AppUpdateState>(AppUpdateState.Idle) }
  var showUpdateDialog by rememberSaveable { mutableStateOf(false) }
  var didAutoCheckUpdates by rememberSaveable { mutableStateOf(false) }

  DisposableEffect(lifecycleOwner) {
    val observer =
      LifecycleEventObserver { _, event ->
        if (event == Lifecycle.Event.ON_RESUME) {
          notificationPermissionVersion++
        }
      }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  val showFeedback: (String) -> Unit = { message ->
    scope.launch { snackbarHostState.showSnackbar(message) }
  }

  val runUpdateCheck: (Boolean) -> Unit = { userInitiated ->
    if (updateState !is AppUpdateState.Checking) {
      scope.launch {
        updateState = AppUpdateState.Checking
        val result = AppUpdateRepository.checkForUpdate()
        updateState = result
        appUpdatePrefs.recordCheckedNow()
        when (result) {
          is AppUpdateState.UpdateAvailable -> {
            if (userInitiated || result.latestVersion != updateSettings.dismissedVersion) {
              showUpdateDialog = true
            }
          }
          is AppUpdateState.UpToDate -> {
            if (userInitiated) {
              showFeedback("WicketX v${result.currentVersion} is up to date")
            }
          }
          is AppUpdateState.Error -> {
            if (userInitiated) {
              showFeedback(result.message)
            }
          }
          AppUpdateState.Idle, AppUpdateState.Checking -> Unit
        }
      }
    }
  }

  val openUpdateUrl: (String) -> Unit = { url ->
    if (!AppUpdateRepository.openExternalUrl(context, url)) {
      showFeedback("Unable to open update link")
    }
  }

  val openReleasesOrStore: () -> Unit = {
    if (!AppUpdateRepository.openStoreOrReleasesPage(context)) {
      showFeedback("Unable to open store or releases page")
    }
  }

  LaunchedEffect(updateSettings.autoCheckOnLaunch) {
    if (updateSettings.autoCheckOnLaunch && !didAutoCheckUpdates) {
      didAutoCheckUpdates = true
      runUpdateCheck(false)
    }
  }

  val notificationPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      notificationPermissionVersion++
      if (!granted) {
        showFeedback("Notification permission is off. Live scores stay visible inside the app bar.")
      }
    }

  val requestNotifPermissionIfNeeded: () -> Unit = {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
      !LiveScorePinNotifier.canPostNotifications(context)
    ) {
      notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
  }

  val openAppNotificationSettings: () -> Unit = {
    val intent =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
          putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        }
      } else {
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
          data = Uri.fromParts("package", context.packageName, null)
        }
      }
    runCatching { context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
  }

  val openPromotedLiveUpdateSettings: () -> Unit = {
    val promotedIntent =
      Intent("android.settings.MANAGE_APP_PROMOTED_NOTIFICATIONS").apply {
        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        data = Uri.fromParts("package", context.packageName, null)
      }
    runCatching { context.startActivity(promotedIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
      .onFailure { openAppNotificationSettings() }
  }

  val triggerPinMatch: (String) -> Unit = { rawMatchId ->
    val cleanId = InMemoryLiveScorePreferencesStore.normalizeMatchId(rawMatchId)
    val nowPinned = liveScorePrefs.togglePinMatch(cleanId)
    if (!nowPinned) {
      LiveScorePinNotifier.cancelMatchNotification(context, cleanId)
    }
    if (currentUser != null) {
      viewModel.syncPinnedMatch(liveScorePrefs.currentState().manuallyPinnedMatchIds.firstOrNull().orEmpty())
    }
    showFeedback(
      if (nowPinned) "Live score pinned to notifications" else "Live score unpinned"
    )
    if (nowPinned) {
      requestNotifPermissionIfNeeded()
    }
  }

  val triggerToggleFollowTeam: (String) -> Unit = { teamName ->
    val added = liveScorePrefs.toggleFollowTeam(teamName)
    if (currentUser != null) {
      viewModel.syncFavoriteTeamsQuiet(liveScorePrefs.currentState().followedTeams.toList())
    }
    showFeedback(
      if (added) "Following $teamName — live matches will auto-show" else "Unfollowed $teamName"
    )
    if (added) {
      requestNotifPermissionIfNeeded()
    }
  }

  val triggerToggleFollowTournament: (String) -> Unit = { tournamentName ->
    val added = liveScorePrefs.toggleFollowTournament(tournamentName)
    showFeedback(
      if (added) "Following $tournamentName — live matches will auto-show" else "Unfollowed $tournamentName"
    )
    if (added) {
      requestNotifPermissionIfNeeded()
    }
  }

  val stopOrDismissTrackedMatch: (String) -> Unit = { rawMatchId ->
    val cleanId = InMemoryLiveScorePreferencesStore.normalizeMatchId(rawMatchId)
    liveScorePrefs.dismissMatchNotification(cleanId)
    LiveScorePinNotifier.cancelMatchNotification(context, cleanId)
    if (currentUser != null) {
      viewModel.syncPinnedMatch(liveScorePrefs.currentState().manuallyPinnedMatchIds.firstOrNull().orEmpty())
    }
    showFeedback("Stopped live score updates for this match")
  }

  val dispatchProtectedAction: (PendingAuthAction) -> Unit = { action ->
    when (action) {
      PendingAuthAction.CreateTournament -> {
        currentTab = WicketXTab.SERIES
        activeOverlay = null
        openCreateTournamentRequest = true
      }

      PendingAuthAction.CreateTeam -> {
        currentTab = WicketXTab.SERIES
        activeOverlay = null
        openCreateTeamRequest = true
      }

      is PendingAuthAction.RegisterTeam -> {
        currentTab = WicketXTab.SERIES
        activeOverlay = null
        pendingRegisterTournamentId = action.tournamentId
      }

      PendingAuthAction.ReportTournament -> {
        currentTab = WicketXTab.SERIES
        activeOverlay = null
      }

      is PendingAuthAction.OpenLocalScorer -> {
        activeOverlay = WicketXOverlay.LocalScorer(action.matchId, action.tournamentName, action.tournamentId)
      }

      is PendingAuthAction.DeleteLocalMatch -> {
        viewModel.deleteLocalMatch(action.matchId)
      }

      PendingAuthAction.EditFavoriteTeams -> {
        showTeamsEditor = true
      }

      is PendingAuthAction.ToggleFavoritePlayer -> {
        viewModel.toggleFavoritePlayer(action.playerName)
      }

      is PendingAuthAction.ToggleReminder -> {
        viewModel.toggleReminder(action.matchId)
      }

      is PendingAuthAction.TogglePinMatch -> {
        triggerPinMatch(action.matchId)
      }

      PendingAuthAction.OpenSubscriptionPlans -> {
        activeOverlay = WicketXOverlay.SubscriptionPlans
      }

      PendingAuthAction.ClaimPlayerId -> {
        activeOverlay = WicketXOverlay.Profile
        openClaimPlayerIdRequest = true
      }

      PendingAuthAction.CreateTeammatePlayerId -> {
        activeOverlay = WicketXOverlay.Profile
        openCreateTeammateRequest = true
      }

      is PendingAuthAction.UpdatePlayerRole -> {
        viewModel.updateOwnPlayerRole(action.uniqueId, action.role)
      }

      PendingAuthAction.EditAccountName -> {
        activeOverlay = WicketXOverlay.Profile
        openEditNameRequest = true
      }

      PendingAuthAction.OpenMyProfile -> {
        profileSectionKey = ProfileDashboardSection.DASHBOARD.routeKey
        activeOverlay = WicketXOverlay.MyProfile
      }

      PendingAuthAction.OpenMyMatches -> {
        activeOverlay = WicketXOverlay.MyMatches
      }

      PendingAuthAction.OpenMyTournaments -> {
        activeOverlay = WicketXOverlay.MyTournaments
      }

      PendingAuthAction.OpenMyTeams -> {
        activeOverlay = WicketXOverlay.MyTeams
      }

      PendingAuthAction.OpenMyClubs -> {
        activeOverlay = WicketXOverlay.MyClubs
      }

      PendingAuthAction.RegisterClub -> {
        activeOverlay = WicketXOverlay.RegisterClub
      }

      PendingAuthAction.OpenFollowing -> {
        activeOverlay = WicketXOverlay.Following
      }

      is PendingAuthAction.ToggleFollowClub -> {
        viewModel.toggleFollowClub(action.clubId, action.clubName)
      }
    }
  }

  val requireAuth: (PendingAuthAction) -> Unit = { action ->
    if (currentUser == null) {
      pendingAuthAction = action
      promptAction = action
    } else {
      dispatchProtectedAction(action)
    }
  }

  // After successful auth, close auth overlay and resume the original action automatically
  val isDashboardReady = dashboardState is UiState.Success
  LaunchedEffect(currentUser?.uid, isDashboardReady, pendingAuthAction) {
    if (currentUser != null) {
      authModalMode = null
      promptAction = null
      val action = pendingAuthAction
      if (action != null && isDashboardReady) {
        pendingAuthAction = null
        dispatchProtectedAction(action)
      }
    } else {
      val currentOverlay = activeOverlay
      if (currentOverlay is WicketXOverlay.LocalScorer ||
        currentOverlay is WicketXOverlay.SubscriptionPlans ||
        currentOverlay is WicketXOverlay.MyProfile ||
        currentOverlay is WicketXOverlay.MyMatches ||
        currentOverlay is WicketXOverlay.MyTournaments ||
        currentOverlay is WicketXOverlay.MyTeams ||
        currentOverlay is WicketXOverlay.MyClubs ||
        currentOverlay is WicketXOverlay.RegisterClub
      ) {
        activeOverlay = null
      }
    }
  }

  val openMatchOrScorer: (String) -> Unit = { matchId ->
    activeOverlay = WicketXOverlay.MatchCentre(matchId.removePrefix("local:"))
  }

  LaunchedEffect(pendingOpenMatchId) {
    if (!pendingOpenMatchId.isNullOrBlank()) {
      openMatchOrScorer(pendingOpenMatchId)
      onConsumedOpenMatch()
    }
  }

  LaunchedEffect(Unit) {
    LiveScorePinNotifier.unpinEvents.collect { rawId ->
      val cleanId = InMemoryLiveScorePreferencesStore.normalizeMatchId(rawId)
      if (cleanId.isNotEmpty()) {
        liveScorePrefs.dismissMatchNotification(cleanId)
      }
      val dashPinned =
        (dashboardState as? UiState.Success)?.data?.account?.pinnedMatchId?.let {
          InMemoryLiveScorePreferencesStore.normalizeMatchId(it)
        }.orEmpty()
      if (cleanId.isEmpty() || dashPinned == cleanId) {
        viewModel.unpinMatch()
      }
    }
  }

  LaunchedEffect(Unit) {
    LiveScorePinNotifier.dismissEvents.collect { rawId ->
      val cleanId = InMemoryLiveScorePreferencesStore.normalizeMatchId(rawId)
      if (cleanId.isNotEmpty()) {
        liveScorePrefs.dismissMatchNotification(cleanId)
      }
    }
  }

  LaunchedEffect(actionMessage) {
    val msg = actionMessage
    if (!msg.isNullOrBlank()) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearMessage()
    }
  }

  val activeAuthMode = authModalMode
  if (activeAuthMode != null && currentUser == null) {
    BackHandler {
      authModalMode = null
      pendingAuthAction = null
    }
    AuthScreen(
      initialSignUpMode = activeAuthMode == AuthModalMode.CREATE_ACCOUNT,
      skipWelcome = true,
      pendingActionLabel = pendingAuthAction?.label,
      onDismissToGuest = {
        authModalMode = null
        pendingAuthAction = null
      },
      onAuthSuccess = {
        authModalMode = null
      },
    )
    return
  }

  val pendingPrompt = promptAction
  if (pendingPrompt != null && currentUser == null) {
    SignInRequiredDialog(
      actionLabel = pendingPrompt.label,
      onSignIn = {
        promptAction = null
        authModalMode = AuthModalMode.SIGN_IN
      },
      onCreateAccount = {
        promptAction = null
        authModalMode = AuthModalMode.CREATE_ACCOUNT
      },
      onDismiss = {
        promptAction = null
        pendingAuthAction = null
      },
    )
  }

  when (val state = dashboardState) {
    is UiState.Error -> {
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
      ) {
        Card(
          modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
          colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
          border = BorderStroke(1.dp, colors.error),
          shape = MaterialTheme.shapes.large,
        ) {
          Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = "Unable to sync profile",
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = state.message,
              style = MaterialTheme.typography.bodyMedium,
              color = colors.onSurfaceVariant,
            )
            OutlinedButton(onClick = onSignOut) {
              Text("Continue as Guest", color = colors.neonGreen)
            }
          }
        }
      }
    }

    is UiState.Loading, is UiState.Success -> {
      val dashboard =
        (state as? UiState.Success)?.data ?: WicketXUserDashboard.guestDashboard()
      val pinnedMatchIds = remember(liveSettings.manuallyPinnedMatchIds) { liveSettings.manuallyPinnedMatchIds.toSet() }
      val canPostNotif =
        remember(notificationPermissionVersion, context) {
          LiveScorePinNotifier.canPostNotifications(context)
        }
      val canPostPromoted =
        remember(notificationPermissionVersion, context) {
          LiveScorePinNotifier.canPostPromotedLiveUpdates(context)
        }

      LaunchedEffect(dashboard.isGuest, dashboard.account.userId, dashboard.account.favoriteTeams, dashboard.account.pinnedMatchId) {
        if (!dashboard.isGuest && !hasSeededAccountFavorites) {
          hasSeededAccountFavorites = true
          if (liveSettings.followedTeams.isEmpty() && dashboard.account.favoriteTeams.isNotEmpty()) {
            liveScorePrefs.setFollowedTeams(dashboard.account.favoriteTeams)
          }
          val acctPinned = InMemoryLiveScorePreferencesStore.normalizeMatchId(dashboard.account.pinnedMatchId)
          if (acctPinned.isNotEmpty() &&
            !liveSettings.manuallyPinnedMatchIds.contains(acctPinned) &&
            !liveSettings.dismissedMatchIds.contains(acctPinned) &&
            !liveSettings.completedStoppedMatchIds.contains(acctPinned)
          ) {
            liveScorePrefs.pinMatch(acctPinned)
          }
        }
      }

      var lastScheduledPoll by remember { mutableStateOf<Boolean?>(null) }
      LaunchedEffect(
        liveSettings,
        dashboard.publicMatches,
        dashboard.publicTournaments,
        dashboard.publicTeams,
        notificationPermissionVersion,
      ) {
        val result =
          smartCoordinator.syncMatches(
            context = context,
            matches = dashboard.publicMatches,
            tournaments = dashboard.publicTournaments,
            teams = dashboard.publicTeams,
          )
        activeTrackedMatches = result.activeTrackedMatches
        val shouldPoll =
          (liveSettings.autoLiveScoreEnabled &&
            ((liveSettings.autoFollowTeamsEnabled && liveSettings.followedTeams.isNotEmpty()) ||
              (liveSettings.autoFollowTournamentsEnabled && liveSettings.followedTournaments.isNotEmpty()))) ||
            (liveSettings.manualPinEnabled && liveSettings.manuallyPinnedMatchIds.isNotEmpty())
        if (lastScheduledPoll != shouldPoll) {
          lastScheduledPoll = shouldPoll
          LiveScoreBackgroundScheduler.syncSchedule(context, shouldPollInBackground = shouldPoll)
        }
      }

      val activeTrackedMatch =
        remember(activeTrackedMatches, liveSettings.activeSelectedMatchId) {
          activeTrackedMatches.firstOrNull { it.matchId == liveSettings.activeSelectedMatchId }
            ?: activeTrackedMatches.firstOrNull()
        }

      LaunchedEffect(dashboard.subscriptions, currentUser?.uid) {
        if (currentUser != null) {
          viewModel.autoDowngradeExpiredIfNeeded(dashboard.subscriptions)
        }
      }

      if (showTeamsEditor) {
        FavoriteTeamsEditorDialog(
          currentTeams =
            if (liveSettings.followedTeams.isNotEmpty() || dashboard.isGuest) {
              liveSettings.followedTeams.toList()
            } else {
              dashboard.account.favoriteTeams
            },
          onSave = { selectedTeams ->
            liveScorePrefs.setFollowedTeams(selectedTeams)
            if (!dashboard.isGuest) {
              viewModel.saveFavoriteTeams(selectedTeams)
            } else {
              showFeedback("Followed teams updated for Auto Live Score")
            }
          },
          onDismiss = { showTeamsEditor = false },
        )
      }

      if (showNotificationsDialog) {
        NotificationsDialog(
          dashboard = dashboard,
          onOpenUpgrade = { requireAuth(PendingAuthAction.OpenSubscriptionPlans) },
          onDismiss = { showNotificationsDialog = false },
        )
      }

      val inspectedPlayer =
        remember(activePlayerDialogId, dashboard.publicPlayers) {
          activePlayerDialogId?.let { id ->
            dashboard.publicPlayers.firstOrNull { it.playerUniqueId == id || it.id == id }
          }
        }
      if (inspectedPlayer != null) {
        PublicPlayerDetailDialog(
          player = inspectedPlayer,
          comparisonCandidates = dashboard.publicPlayers,
          isFollowed = dashboard.account.favoritePlayers.contains(inspectedPlayer.displayName),
          hasPremiumComparison = dashboard.hasFeature(EntitlementFeature.DEEP_PLAYER_COMPARISON),
          onToggleFollow = { requireAuth(PendingAuthAction.ToggleFavoritePlayer(inspectedPlayer.displayName)) },
          onOpenUpgrade = { requireAuth(PendingAuthAction.OpenSubscriptionPlans) },
          onDismiss = { activePlayerDialogId = null },
        )
      }

      val availableUpdate = updateState as? AppUpdateState.UpdateAvailable
      if (showUpdateDialog && availableUpdate != null) {
        AppUpdateDialog(
          updateState = availableUpdate,
          onUpdateNow = { url ->
            showUpdateDialog = false
            openUpdateUrl(url)
          },
          onViewRelease = { url ->
            showUpdateDialog = false
            openUpdateUrl(url)
          },
          onDismiss = {
            showUpdateDialog = false
            appUpdatePrefs.dismissVersion(availableUpdate.latestVersion)
          },
        )
      }

      val overlay = activeOverlay
      if (overlay != null) {
        Scaffold(
          modifier = Modifier.fillMaxSize(),
          containerColor = MaterialTheme.colorScheme.background,
          contentWindowInsets = WindowInsets.safeDrawing,
          snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        ) { innerPadding ->
          Box(
            modifier =
              Modifier
                .fillMaxSize()
                .padding(innerPadding),
          ) {
            when (overlay) {
              WicketXOverlay.AllLiveMatches -> {
                AllLiveMatchesScreen(
                  paginatedLiveMatches = allLiveMatchesState,
                  dashboard = dashboard,
                  onLoadMore = { viewModel.loadMoreLiveMatches() },
                  onOpenMatchCentre = { match -> activeOverlay = WicketXOverlay.MatchCentre(match.id) },
                  onTogglePin = { id -> triggerPinMatch(id) },
                  onOpenLocalScorer = { localId -> requireAuth(PendingAuthAction.OpenLocalScorer(localId)) },
                  onDeleteLocalMatch = { localId -> requireAuth(PendingAuthAction.DeleteLocalMatch(localId)) },
                  onViewTournament = { tournament ->
                    activeOverlay = WicketXOverlay.TournamentDetails(tournament.id, returnToOverlayKey = "all_live_matches")
                  },
                  onBack = { activeOverlay = null },
                  pinnedMatchIds = pinnedMatchIds,
                )
              }

              is WicketXOverlay.MatchCentre -> {
                val returnFromMatchCentre: () -> Unit = {
                  val key = overlay.returnToOverlayKey
                  activeOverlay =
                    when (key) {
                      "profile_matches" -> {
                        profileSectionKey = ProfileDashboardSection.MATCHES.routeKey
                        WicketXOverlay.Profile
                      }
                      "my_profile_matches" -> {
                        profileSectionKey = ProfileDashboardSection.MATCHES.routeKey
                        WicketXOverlay.MyProfile
                      }
                      "profile_statistics" -> {
                        profileSectionKey = ProfileDashboardSection.STATISTICS.routeKey
                        WicketXOverlay.Profile
                      }
                      "my_profile_statistics" -> {
                        profileSectionKey = ProfileDashboardSection.STATISTICS.routeKey
                        WicketXOverlay.MyProfile
                      }
                      else -> null
                    }
                }
                val targetId = overlay.matchId.removePrefix("local:")
                val match =
                  dashboard.publicMatches
                    .firstOrNull { it.id == targetId || it.id == overlay.matchId }
                    ?.toCricketMatch()
                if (match != null) {
                  MatchCentreScreen(
                    match = match,
                    dashboard = dashboard,
                    onTogglePin = { id -> triggerPinMatch(id) },
                    onBack = returnFromMatchCentre,
                    onOpenUpgrade = { requireAuth(PendingAuthAction.OpenSubscriptionPlans) },
                    onViewTournament = { tournament ->
                      activeOverlay =
                        WicketXOverlay.TournamentDetails(
                          tournamentId = tournament.id,
                          returnToOverlayKey = "match_centre:${match.id}",
                        )
                    },
                    pinnedMatchIds = pinnedMatchIds,
                  )
                } else {
                  BackHandler(onBack = returnFromMatchCentre)
                  Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Card(
                      modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
                      colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
                      border = BorderStroke(1.dp, colors.outlineVariant),
                    ) {
                      Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                      ) {
                        Text(
                          text = "Match unavailable",
                          style = MaterialTheme.typography.headlineSmall,
                          color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                          text = "This match was removed or is no longer available in the database.",
                          style = MaterialTheme.typography.bodyMedium,
                          color = colors.onSurfaceVariant,
                        )
                        OutlinedButton(onClick = returnFromMatchCentre) {
                          Text("Back", color = colors.neonGreen)
                        }
                      }
                    }
                  }
                }
              }

              is WicketXOverlay.TournamentDetails -> {
                val returnOverlay: () -> Unit = {
                  val key = overlay.returnToOverlayKey
                  activeOverlay =
                    when {
                      key == "all_live_matches" -> WicketXOverlay.AllLiveMatches
                      key == "my_tournaments" -> WicketXOverlay.MyTournaments
                      key == "profile_tournament" -> {
                        profileSectionKey = ProfileDashboardSection.TOURNAMENT.routeKey
                        WicketXOverlay.Profile
                      }
                      key == "my_profile_tournament" -> {
                        profileSectionKey = ProfileDashboardSection.TOURNAMENT.routeKey
                        WicketXOverlay.MyProfile
                      }
                      key != null && key.startsWith("match_centre:") ->
                        WicketXOverlay.MatchCentre(key.removePrefix("match_centre:"))
                      else -> null
                    }
                }
                val tournament = dashboard.publicTournaments.firstOrNull { it.id == overlay.tournamentId }
                if (tournament != null) {
                  val isFollowed =
                    CricketFollowCatalog.isTournamentFollowed(
                      tournamentId = tournament.id,
                      tournamentName = tournament.name,
                      followedTournaments = liveSettings.followedTournaments,
                      publicTournaments = dashboard.publicTournaments,
                    )
                  TournamentDetailsScreen(
                    tournament = tournament,
                    dashboard = dashboard,
                    onOpenMatchCentre = { match -> activeOverlay = WicketXOverlay.MatchCentre(match.id) },
                    onTogglePin = { id -> triggerPinMatch(id) },
                    onPlayTournamentMatch = { tournamentName, tournamentId ->
                      requireAuth(PendingAuthAction.OpenLocalScorer(null, tournamentName, tournamentId))
                    },
                    onAttemptRegisterTeam = { tId -> requireAuth(PendingAuthAction.RegisterTeam(tId)) },
                    onBack = returnOverlay,
                    isTournamentFollowed = isFollowed,
                    pinnedMatchIds = pinnedMatchIds,
                    onToggleFollowTournament = { triggerToggleFollowTournament(tournament.name) },
                  )
                } else {
                  BackHandler(onBack = returnOverlay)
                  Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Card(
                      modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
                      colors = CardDefaults.cardColors(containerColor = colors.pitchBlack),
                      border = BorderStroke(1.dp, colors.outlineVariant),
                    ) {
                      Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                      ) {
                        Text(
                          text = "Tournament unavailable",
                          style = MaterialTheme.typography.headlineSmall,
                          color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                          text = "This tournament was removed or is no longer available in the database.",
                          style = MaterialTheme.typography.bodyMedium,
                          color = colors.onSurfaceVariant,
                        )
                        OutlinedButton(onClick = returnOverlay) {
                          Text("Back", color = colors.neonGreen)
                        }
                      }
                    }
                  }
                }
              }

              is WicketXOverlay.LocalScorer -> {
                LocalMatchScorerScreen(
                  localMatches = dashboard.localMatches,
                  initialMatchId = overlay.matchId,
                  initialTournamentName = overlay.tournamentName,
                  initialTournamentId = overlay.tournamentId,
                  pinnedMatchId = dashboard.account.pinnedMatchId,
                  userPlayerProfile = dashboard.playerProfile,
                  isBusy = isActionBusy,
                  onTogglePin = { id -> triggerPinMatch(id) },
                  pinnedMatchIds = pinnedMatchIds,
                  onLookupPlayerById = { rawId, cb -> viewModel.lookupPlayerByUniqueId(rawId, cb) },
                  onCreateMatch = { title, tournamentName, tournamentId, venue, overs, teamA, teamB, rosterPlayers, initialStatus ->
                    viewModel.createLocalClubMatch(
                      title = title,
                      tournamentName = tournamentName,
                      tournamentId = tournamentId,
                      venue = venue,
                      overs = overs,
                      teamA = teamA,
                      teamB = teamB,
                      rosterPlayers = rosterPlayers,
                      initialStatus = initialStatus,
                    )
                  },
                  onAddPlayerSlot = { record, slot -> viewModel.addPlayerSlotToMatch(record, slot) },
                  onRemovePlayerSlot = { record, slotId -> viewModel.removePlayerSlotFromMatch(record, slotId) },
                  onRecordBall = { record, token, strikerSlotId, bowlerSlotId ->
                    viewModel.recordLocalBall(record, token, strikerSlotId, bowlerSlotId)
                  },
                  onSwitchInnings = { record -> viewModel.switchToSecondInnings(record) },
                  onFinishMatch = { record -> viewModel.finishLocalMatch(record) },
                  onStartUpcomingMatch = { record -> viewModel.startUpcomingMatch(record) },
                  onAbandonMatch = { record, reason -> viewModel.abandonLocalMatch(record, reason) },
                  onBack = { activeOverlay = null },
                )
              }

              is WicketXOverlay.SubscriptionPlans -> {
                SubscriptionPlansScreen(
                  dashboard = dashboard,
                  isBusy = isActionBusy,
                  lastReceipt = lastReceipt,
                  onDismissReceipt = { viewModel.clearReceipt() },
                  onRefreshStatus = { viewModel.refreshSubscriptionStatus() },
                  onCancelSubscription = { viewModel.cancelAtPeriodEnd() },
                  onAdminGrantPlan = { planId -> viewModel.adminGrantPlan(planId) },
                  onOpenSupport = {
                    subscriptionReturnOverlayKey = null
                    activeOverlay = WicketXOverlay.Support
                  },
                  onBack = {
                    val returnKey = subscriptionReturnOverlayKey
                    subscriptionReturnOverlayKey = null
                    activeOverlay =
                      when (returnKey) {
                        "profile" -> {
                          profileSectionKey = ProfileDashboardSection.DASHBOARD.routeKey
                          WicketXOverlay.Profile
                        }
                        "my_profile" -> {
                          profileSectionKey = ProfileDashboardSection.DASHBOARD.routeKey
                          WicketXOverlay.MyProfile
                        }
                        else -> null
                      }
                  },
                )
              }

              is WicketXOverlay.Search -> {
                SearchModalScreen(
                  query = searchQuery,
                  onQueryChange = { viewModel.setSearchQuery(it) },
                  dashboard = dashboard,
                  onOpenMatch = { m -> activeOverlay = WicketXOverlay.MatchCentre(m.id) },
                  onToggleReminder = { matchId -> requireAuth(PendingAuthAction.ToggleReminder(matchId)) },
                  onScoreClubMatch = { requireAuth(PendingAuthAction.OpenLocalScorer(null)) },
                  onOpenTournament = {
                    currentTab = WicketXTab.SERIES
                    activeOverlay = null
                  },
                  onOpenPlayer = { p -> activePlayerDialogId = p.playerUniqueId.ifBlank { p.id } },
                  onOpenArticle = { a -> activeOverlay = WicketXOverlay.NewsReader(a.id) },
                  onBack = { activeOverlay = null },
                )
              }

              is WicketXOverlay.NewsReader -> {
                val article =
                  CricketCatalogData.newsArticles.firstOrNull { it.id == overlay.articleId }
                    ?: CricketCatalogData.newsArticles.first()
                NewsArticleReaderScreen(
                  article = article,
                  onBack = { activeOverlay = null },
                )
              }

              WicketXOverlay.Profile, WicketXOverlay.MyProfile -> {
                val currentSection =
                  ProfileDashboardSection.entries.firstOrNull { it.routeKey == profileSectionKey }
                    ?: ProfileDashboardSection.DASHBOARD
                val overlayTag = if (overlay == WicketXOverlay.MyProfile) "my_profile" else "profile"
                PlayerProfileHub(
                  dashboard = dashboard,
                  isBusy = isActionBusy,
                  currentSection = currentSection,
                  onSectionChange = { next -> profileSectionKey = next.routeKey },
                  openClaimPlayerIdRequest = openClaimPlayerIdRequest,
                  onConsumeClaimPlayerIdRequest = { openClaimPlayerIdRequest = false },
                  openCreateTeammateRequest = openCreateTeammateRequest,
                  onConsumeCreateTeammateRequest = { openCreateTeammateRequest = false },
                  openEditNameRequest = openEditNameRequest,
                  onConsumeEditNameRequest = { openEditNameRequest = false },
                  onRequestSignIn = { authModalMode = AuthModalMode.SIGN_IN },
                  onRequestCreateAccount = { authModalMode = AuthModalMode.CREATE_ACCOUNT },
                  onUpdatePlayerBio = { uniqueId, name, role, nat, bat, bowl, photo ->
                    viewModel.updateOwnPlayerBio(uniqueId, name, role, nat, bat, bowl, photo)
                  },
                  onClaimPlayerUniqueId = { rawId -> viewModel.claimPlayerUniqueId(rawId) },
                  onLookupPlayerById = { rawId, cb -> viewModel.lookupPlayerByUniqueId(rawId, cb) },
                  onCreateTeammatePlayerId = { name, role -> viewModel.createTeammatePlayerId(name, role) },
                  onOpenMatchCentre = { matchId ->
                    val sectionKey =
                      if (currentSection == ProfileDashboardSection.STATISTICS) "${overlayTag}_statistics"
                      else "${overlayTag}_matches"
                    activeOverlay = WicketXOverlay.MatchCentre(matchId, returnToOverlayKey = sectionKey)
                  },
                  onCreateTeam = { name, shortCode, city, captain ->
                    viewModel.createTeam(name, shortCode, city, captain)
                  },
                  onDeleteTeam = { teamId -> viewModel.deleteTeam(teamId) },
                  onCreateTournament = { name, formatTag, venue, summary, maxTeams ->
                    viewModel.createTournament(name, formatTag, venue, summary, maxTeams)
                  },
                  onViewTournament = { tournament ->
                    activeOverlay =
                      WicketXOverlay.TournamentDetails(
                        tournamentId = tournament.id,
                        returnToOverlayKey = "${overlayTag}_tournament",
                      )
                  },
                  onDeleteTournament = { id -> viewModel.deleteTournament(id) },
                  onAddClub = {
                    registerClubReturnOverlayKey = overlayTag
                    requireAuth(PendingAuthAction.RegisterClub)
                  },
                  onDeleteClub = { clubId -> viewModel.deleteClub(clubId) },
                  onOpenSubscription = {
                    subscriptionReturnOverlayKey = overlayTag
                    requireAuth(PendingAuthAction.OpenSubscriptionPlans)
                  },
                  onAdminModerateTournament = { id, suspend, note ->
                    viewModel.adminModerateTournament(id, suspend, note)
                  },
                  onAdminDeleteTeam = { id -> viewModel.adminDeleteTeam(id) },
                  onAdminResolveReport = { id, status, note ->
                    viewModel.adminResolveReport(id, status, note)
                  },
                  onReplayOnboarding = onReplayOnboarding,
                  onSignOut = {
                    profileSectionKey = ProfileDashboardSection.DASHBOARD.routeKey
                    activeOverlay = null
                    onSignOut()
                  },
                  onBackToApp = {
                    profileSectionKey = ProfileDashboardSection.DASHBOARD.routeKey
                    activeOverlay = null
                  },
                )
              }

              WicketXOverlay.MyMatches -> {
                MyMatchesScreen(
                  dashboard = dashboard,
                  onOpenMatchCentre = { match -> activeOverlay = WicketXOverlay.MatchCentre(match.id) },
                  onOpenScorer = { localId -> requireAuth(PendingAuthAction.OpenLocalScorer(localId)) },
                  onTogglePin = { id -> triggerPinMatch(id) },
                  onToggleReminder = { matchId -> requireAuth(PendingAuthAction.ToggleReminder(matchId)) },
                  onDeleteMatch = { localId -> requireAuth(PendingAuthAction.DeleteLocalMatch(localId)) },
                  onViewTournament = { tournament ->
                    activeOverlay = WicketXOverlay.TournamentDetails(tournament.id, returnToOverlayKey = "my_tournaments")
                  },
                  onBack = { activeOverlay = null },
                  pinnedMatchIds = pinnedMatchIds,
                )
              }

              WicketXOverlay.MyTournaments -> {
                MyTournamentsScreen(
                  dashboard = dashboard,
                  isBusy = isActionBusy,
                  onCreateTournament = { requireAuth(PendingAuthAction.CreateTournament) },
                  onViewTournament = { tournament ->
                    activeOverlay = WicketXOverlay.TournamentDetails(tournament.id, returnToOverlayKey = "my_tournaments")
                  },
                  onUpdateStatus = { id, status -> viewModel.updateTournamentStatus(id, status) },
                  onDeleteTournament = { id -> viewModel.deleteTournament(id) },
                  onScoreTournamentMatch = { tournament ->
                    requireAuth(PendingAuthAction.OpenLocalScorer(null, tournament.name, tournament.id))
                  },
                  onBack = { activeOverlay = null },
                )
              }

              WicketXOverlay.MyTeams -> {
                MyTeamsScreen(
                  dashboard = dashboard,
                  isBusy = isActionBusy,
                  onCreateTeam = { name, shortCode, city, captain ->
                    viewModel.createTeam(name, shortCode, city, captain)
                  },
                  onDeleteTeam = { teamId -> viewModel.deleteTeam(teamId) },
                  onBack = { activeOverlay = null },
                )
              }

              WicketXOverlay.MyClubs -> {
                MyClubsScreen(
                  dashboard = dashboard,
                  isBusy = isActionBusy,
                  onRegisterClub = { requireAuth(PendingAuthAction.RegisterClub) },
                  onToggleFollowClub = { club ->
                    requireAuth(PendingAuthAction.ToggleFollowClub(club.id, club.name))
                  },
                  onDeleteClub = { clubId -> viewModel.deleteClub(clubId) },
                  onBack = { activeOverlay = null },
                )
              }

              WicketXOverlay.RegisterClub -> {
                val returnFromClub: () -> Unit = {
                  val returnKey = registerClubReturnOverlayKey
                  registerClubReturnOverlayKey = null
                  activeOverlay =
                    when (returnKey) {
                      "profile" -> {
                        profileSectionKey = ProfileDashboardSection.CLUB.routeKey
                        WicketXOverlay.Profile
                      }
                      "my_profile" -> {
                        profileSectionKey = ProfileDashboardSection.CLUB.routeKey
                        WicketXOverlay.MyProfile
                      }
                      else -> WicketXOverlay.MyClubs
                    }
                }
                RegisterClubScreen(
                  isBusy = isActionBusy,
                  onSubmitClub = { name, code, city, ground, category, description ->
                    viewModel.registerClub(
                      name = name,
                      shortCode = code,
                      city = city,
                      homeGround = ground,
                      category = category,
                      description = description,
                      onRegistered = returnFromClub,
                    )
                  },
                  onBack = {
                    val returnKey = registerClubReturnOverlayKey
                    registerClubReturnOverlayKey = null
                    activeOverlay =
                      when (returnKey) {
                        "profile" -> {
                          profileSectionKey = ProfileDashboardSection.CLUB.routeKey
                          WicketXOverlay.Profile
                        }
                        "my_profile" -> {
                          profileSectionKey = ProfileDashboardSection.CLUB.routeKey
                          WicketXOverlay.MyProfile
                        }
                        else -> null
                      }
                  },
                )
              }

              WicketXOverlay.Following -> {
                FollowingScreen(
                  dashboard = dashboard,
                  isBusy = isActionBusy,
                  onToggleFollowPlayer = { playerName ->
                    requireAuth(PendingAuthAction.ToggleFavoritePlayer(playerName))
                  },
                  onOpenPlayer = { p -> activePlayerDialogId = p.playerUniqueId.ifBlank { p.id } },
                  onEditFavoriteTeams = { showTeamsEditor = true },
                  onToggleFollowClub = { club ->
                    requireAuth(PendingAuthAction.ToggleFollowClub(club.id, club.name))
                  },
                  onOpenMyClubs = { activeOverlay = WicketXOverlay.MyClubs },
                  onBack = { activeOverlay = null },
                  liveSettings = liveSettings,
                  onToggleFollowTeam = triggerToggleFollowTeam,
                  onToggleFollowTournament = triggerToggleFollowTournament,
                )
              }

              WicketXOverlay.Settings -> {
                SettingsScreen(
                  dashboard = dashboard,
                  canPostNotifications = canPostNotif,
                  onUpdateCustomAlerts = { w, m, p -> viewModel.updateCustomAlerts(w, m, p) },
                  onEditFavoriteTeams = { showTeamsEditor = true },
                  onUnpinMatch = {
                    liveScorePrefs.clearAllPinnedAndStopActive(activeTrackedMatches.map { it.matchId })
                    smartCoordinator.clearAllNotifications(context)
                    viewModel.unpinMatch()
                    showFeedback("Stopped all pinned live notifications")
                  },
                  onEditAccountName = { requireAuth(PendingAuthAction.EditAccountName) },
                  onOpenUpgradePlans = { requireAuth(PendingAuthAction.OpenSubscriptionPlans) },
                  onReplayOnboarding = onReplayOnboarding,
                  onRequestSignIn = { authModalMode = AuthModalMode.SIGN_IN },
                  onSignOut = {
                    smartCoordinator.clearAllNotifications(context)
                    activeOverlay = null
                    onSignOut()
                  },
                  onBack = { activeOverlay = null },
                  liveSettings = liveSettings,
                  activeTrackedMatches = activeTrackedMatches,
                  canPostPromotedLiveUpdates = canPostPromoted,
                  onRequestNotificationPermission = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                      notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                      openAppNotificationSettings()
                    }
                  },
                  onOpenPromotedNotificationSettings = openPromotedLiveUpdateSettings,
                  onToggleAutoLiveScore = { enabled ->
                    liveScorePrefs.setAutoLiveScoreEnabled(enabled)
                    if (enabled) requestNotifPermissionIfNeeded()
                  },
                  onToggleAutoFollowTeams = { enabled ->
                    liveScorePrefs.setAutoFollowTeamsEnabled(enabled)
                    if (enabled) requestNotifPermissionIfNeeded()
                  },
                  onToggleAutoFollowTournaments = { enabled ->
                    liveScorePrefs.setAutoFollowTournamentsEnabled(enabled)
                    if (enabled) requestNotifPermissionIfNeeded()
                  },
                  onToggleManualPin = { enabled ->
                    liveScorePrefs.setManualPinEnabled(enabled)
                    if (enabled) requestNotifPermissionIfNeeded()
                  },
                  onOpenMatchCentre = { matchId -> activeOverlay = WicketXOverlay.MatchCentre(matchId) },
                  onStopTrackedMatch = stopOrDismissTrackedMatch,
                  onStopAllTrackedMatches = {
                    liveScorePrefs.clearAllPinnedAndStopActive(activeTrackedMatches.map { it.matchId })
                    smartCoordinator.clearAllNotifications(context)
                    viewModel.unpinMatch()
                    showFeedback("Stopped all active live score notifications")
                  },
                  onOpenFollowing = { activeOverlay = WicketXOverlay.Following },
                  updateState = updateState,
                  autoCheckUpdatesOnLaunch = updateSettings.autoCheckOnLaunch,
                  lastUpdateCheckAtMs = updateSettings.lastCheckedAtMs,
                  onToggleAutoCheckUpdates = { enabled -> appUpdatePrefs.setAutoCheckOnLaunch(enabled) },
                  onCheckForUpdates = { runUpdateCheck(true) },
                  onOpenUpdateUrl = openUpdateUrl,
                  onOpenReleasesOrStore = openReleasesOrStore,
                )
              }

              WicketXOverlay.Support -> {
                SupportScreen(
                  dashboard = dashboard,
                  isBusy = isActionBusy,
                  onSubmitTicket = { category, subject, message, onSubmitted ->
                    viewModel.submitSupportTicket(category, subject, message, onSubmitted)
                  },
                  onOpenUpgradePlans = { requireAuth(PendingAuthAction.OpenSubscriptionPlans) },
                  onRequestSignIn = { authModalMode = AuthModalMode.SIGN_IN },
                  onBack = { activeOverlay = null },
                )
              }
            }
          }
        }
      } else {
        BackHandler {
          if (showMoreMenu) {
            showMoreMenu = false
          } else if (currentTab != WicketXTab.HOME) {
            currentTab = WicketXTab.HOME
          } else {
            onExplicitExit()
          }
        }
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
          val useNavigationRail = maxWidth >= 600.dp

          Row(modifier = Modifier.fillMaxSize()) {
            if (useNavigationRail) {
              NavigationRail(
                containerColor = colors.darkNavy,
                contentColor = colors.neonGreen,
                modifier = Modifier.fillMaxHeight().statusBarsPadding().navigationBarsPadding(),
              ) {
                Spacer(modifier = Modifier.height(12.dp))
                WicketXTab.entries.forEach { tab ->
                  val selected = if (tab == WicketXTab.MORE) showMoreMenu else !showMoreMenu && currentTab == tab
                  NavigationRailItem(
                    selected = selected,
                    onClick = {
                      if (tab == WicketXTab.MORE) {
                        showMoreMenu = !showMoreMenu
                      } else {
                        showMoreMenu = false
                        currentTab = tab
                      }
                    },
                    alwaysShowLabel = true,
                    icon = {
                      Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = stringResource(id = tab.labelRes),
                      )
                    },
                    label = {
                      Text(
                        text = stringResource(id = tab.labelRes),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        softWrap = false,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    },
                    colors =
                      NavigationRailItemDefaults.colors(
                        selectedIconColor = colors.onNeonGreen,
                        selectedTextColor = colors.neonGreen,
                        indicatorColor = colors.neonGreen,
                        unselectedIconColor = colors.onSurfaceVariant,
                        unselectedTextColor = colors.onSurfaceVariant,
                      ),
                    modifier = Modifier.testTag(tab.testTag),
                  )
                }
              }
            }

            Scaffold(
              modifier = Modifier.weight(1f).fillMaxHeight(),
              containerColor = MaterialTheme.colorScheme.background,
              snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
              topBar = {
                WicketXTopBar(
                  badge = dashboard.statusSummary.badge,
                  hasUnreadAlerts = dashboard.account.reminderMatchIds.isNotEmpty(),
                  onSearchClick = {
                    showMoreMenu = false
                    activeOverlay = WicketXOverlay.Search
                  },
                  onNotificationsClick = {
                    showMoreMenu = false
                    showNotificationsDialog = true
                  },
                  onProfileClick = {
                    showMoreMenu = false
                    profileSectionKey = ProfileDashboardSection.DASHBOARD.routeKey
                    activeOverlay = WicketXOverlay.Profile
                  },
                  onSettingsClick = {
                    showMoreMenu = false
                    activeOverlay = WicketXOverlay.Settings
                  },
                )
              },
              bottomBar = {
                if (!useNavigationRail) {
                  Column(modifier = Modifier.fillMaxWidth().testTag("wicketx_bottom_nav_container")) {
                    HorizontalDivider(color = colors.outlineVariant)
                    NavigationBar(
                      containerColor = colors.darkNavy,
                      contentColor = colors.neonGreen,
                      tonalElevation = 0.dp,
                      modifier = Modifier.fillMaxWidth().testTag("wicketx_bottom_nav"),
                    ) {
                      WicketXTab.entries.forEach { tab ->
                        val selected = if (tab == WicketXTab.MORE) showMoreMenu else !showMoreMenu && currentTab == tab
                        NavigationBarItem(
                          selected = selected,
                          onClick = {
                            if (tab == WicketXTab.MORE) {
                              showMoreMenu = !showMoreMenu
                            } else {
                              showMoreMenu = false
                              currentTab = tab
                            }
                          },
                          alwaysShowLabel = true,
                          icon = {
                            Icon(
                              imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                              contentDescription = stringResource(id = tab.labelRes),
                            )
                          },
                          label = {
                            Text(
                              text = stringResource(id = tab.labelRes),
                              style = MaterialTheme.typography.labelSmall,
                              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                              softWrap = false,
                              maxLines = 1,
                              overflow = TextOverflow.Ellipsis,
                            )
                          },
                          colors =
                            NavigationBarItemDefaults.colors(
                              selectedIconColor = colors.onNeonGreen,
                              selectedTextColor = colors.neonGreen,
                              indicatorColor = colors.neonGreen,
                              unselectedIconColor = colors.onSurfaceVariant,
                              unselectedTextColor = colors.onSurfaceVariant,
                            ),
                          modifier = Modifier.testTag(tab.testTag),
                        )
                      }
                    }
                  }
                }
              },
            ) { innerPadding ->
              Column(
                modifier =
                  Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(innerPadding),
              ) {
                AnimatedVisibility(
                  visible = activeTrackedMatch != null,
                  enter = expandVertically() + fadeIn(),
                  exit = shrinkVertically() + fadeOut(),
                ) {
                  if (activeTrackedMatch != null) {
                    val currentIndex =
                      activeTrackedMatches.indexOfFirst { it.matchId == activeTrackedMatch.matchId }.coerceAtLeast(0)
                    Box(
                      modifier = Modifier.fillMaxWidth(),
                      contentAlignment = Alignment.Center,
                    ) {
                      PinnedLiveScoreBar(
                        summary = activeTrackedMatch.summary,
                        onOpenPinned = { openMatchOrScorer(activeTrackedMatch.matchId) },
                        onUnpin = { stopOrDismissTrackedMatch(activeTrackedMatch.matchId) },
                        modifier = Modifier.widthIn(max = 760.dp),
                        trackedCount = activeTrackedMatches.size,
                        activeIndex = currentIndex,
                        onPreviousMatch =
                          if (activeTrackedMatches.size > 1) {
                            {
                              val prevIndex = (currentIndex - 1 + activeTrackedMatches.size) % activeTrackedMatches.size
                              liveScorePrefs.selectActiveMatch(activeTrackedMatches[prevIndex].matchId)
                            }
                          } else {
                            null
                          },
                        onNextMatch =
                          if (activeTrackedMatches.size > 1) {
                            {
                              val nextIndex = (currentIndex + 1) % activeTrackedMatches.size
                              liveScorePrefs.selectActiveMatch(activeTrackedMatches[nextIndex].matchId)
                            }
                          } else {
                            null
                          },
                      )
                    }
                  }
                }

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                  when (currentTab) {
                    WicketXTab.HOME -> {
                      HomeScreen(
                        dashboard = dashboard,
                        selectedTeamFilter = selectedTeamFilter,
                        selectedLiveCategory = selectedLiveCategory,
                        onSelectTeamFilter = { viewModel.setTeamFilter(it) },
                        onEditFavoriteTeams = { showTeamsEditor = true },
                        onSelectLiveCategory = { viewModel.setLiveCategory(it) },
                        onOpenMatchCentre = { match: CricketMatch ->
                          activeOverlay = WicketXOverlay.MatchCentre(match.id)
                        },
                        onToggleReminder = { matchId -> requireAuth(PendingAuthAction.ToggleReminder(matchId)) },
                        onTogglePin = { id -> triggerPinMatch(id) },
                        onScoreClubMatch = { requireAuth(PendingAuthAction.OpenLocalScorer(null)) },
                        onOpenAllMatches = { currentTab = WicketXTab.MATCHES },
                        onOpenAllLiveMatches = { activeOverlay = WicketXOverlay.AllLiveMatches },
                        onOpenSeries = { seriesId ->
                          selectedSeriesId = seriesId
                          currentTab = WicketXTab.SERIES
                        },
                        onViewTournament = { tournament ->
                          activeOverlay = WicketXOverlay.TournamentDetails(tournament.id)
                        },
                        onOpenPlayer = { player -> activePlayerDialogId = player.playerUniqueId.ifBlank { player.id } },
                        onOpenNewsArticle = { article: NewsArticle ->
                          activeOverlay = WicketXOverlay.NewsReader(article.id)
                        },
                        onOpenAllNews = { currentTab = WicketXTab.NEWS },
                        onOpenUpgrade = { requireAuth(PendingAuthAction.OpenSubscriptionPlans) },
                        pinnedMatchIds = pinnedMatchIds,
                      )
                    }

                    WicketXTab.MATCHES -> {
                      MatchesTabScreen(
                        dashboard = dashboard,
                        onOpenMatchCentre = { match -> activeOverlay = WicketXOverlay.MatchCentre(match.id) },
                        onToggleReminder = { matchId -> requireAuth(PendingAuthAction.ToggleReminder(matchId)) },
                        onTogglePin = { id -> triggerPinMatch(id) },
                        onOpenLocalScorer = { localId ->
                          requireAuth(PendingAuthAction.OpenLocalScorer(localId))
                        },
                        onDeleteLocalMatch = { localId ->
                          requireAuth(PendingAuthAction.DeleteLocalMatch(localId))
                        },
                        onViewTournament = { tournament ->
                          activeOverlay = WicketXOverlay.TournamentDetails(tournament.id)
                        },
                        pinnedMatchIds = pinnedMatchIds,
                      )
                    }

                    WicketXTab.SERIES -> {
                      SeriesTabScreen(
                        dashboard = dashboard,
                        initialSeriesId = selectedSeriesId,
                        isBusy = isActionBusy,
                        openCreateTournamentRequest = openCreateTournamentRequest,
                        onConsumeCreateTournamentRequest = { openCreateTournamentRequest = false },
                        openCreateTeamRequest = openCreateTeamRequest,
                        onConsumeCreateTeamRequest = { openCreateTeamRequest = false },
                        pendingRegisterTournamentId = pendingRegisterTournamentId,
                        onConsumePendingRegisterTournament = { pendingRegisterTournamentId = null },
                        onAttemptCreateTournament = { requireAuth(PendingAuthAction.CreateTournament) },
                        onAttemptCreateTeam = { requireAuth(PendingAuthAction.CreateTeam) },
                        onAttemptRegisterTeam = { tId -> requireAuth(PendingAuthAction.RegisterTeam(tId)) },
                        onAttemptReportTournament = { _, openDialog ->
                          if (dashboard.isGuest) {
                            requireAuth(PendingAuthAction.ReportTournament)
                          } else {
                            openDialog()
                          }
                        },
                        onSubmitReport = { tournament, reason ->
                          viewModel.submitModerationReport(
                            targetType = "tournament",
                            targetId = tournament.id,
                            targetName = tournament.name,
                            reason = reason,
                          )
                        },
                        onCreateTournament = { name, formatTag, venue, summary, maxTeams ->
                          viewModel.createTournament(name, formatTag, venue, summary, maxTeams)
                        },
                        onUpdateTournamentStatus = { id, status -> viewModel.updateTournamentStatus(id, status) },
                        onDeleteTournament = { id -> viewModel.deleteTournament(id) },
                        onCreateTeam = { name, shortCode, city, captainName ->
                          viewModel.createTeam(name, shortCode, city, captainName)
                        },
                        onRegisterTeamInTournament = { tournamentId, team ->
                          viewModel.registerTeamInTournament(tournamentId, team)
                        },
                        onPlayTournamentMatch = { tournamentName, tournamentId ->
                          requireAuth(PendingAuthAction.OpenLocalScorer(null, tournamentName, tournamentId))
                        },
                        onOpenMatchCentre = { match -> activeOverlay = WicketXOverlay.MatchCentre(match.id) },
                        followedTeams = liveSettings.followedTeams,
                        followedTournaments = liveSettings.followedTournaments,
                        onToggleFollowTeam = triggerToggleFollowTeam,
                        onToggleFollowTournament = triggerToggleFollowTournament,
                        onOpenTournamentDetails = { tournament ->
                          activeOverlay = WicketXOverlay.TournamentDetails(tournament.id)
                        },
                      )
                    }

                    WicketXTab.NEWS, WicketXTab.MORE -> {
                      NewsTabScreen(
                        onOpenArticle = { article ->
                          activeOverlay = WicketXOverlay.NewsReader(article.id)
                        },
                      )
                    }
                  }
                }
              }
            }
          }

          WicketXMoreMenuSheet(
            visible = showMoreMenu,
            userDisplayName = dashboard.account.fullName,
            isGuest = dashboard.isGuest,
            badge = dashboard.statusSummary.badge,
            availableUpdateVersion = availableUpdate?.latestVersion,
            onUpdateBadgeClick = {
              showMoreMenu = false
              showUpdateDialog = true
            },
            onOptionClick = { option ->
              showMoreMenu = false
              when (option) {
                MoreMenuOption.MY_PROFILE -> requireAuth(PendingAuthAction.OpenMyProfile)
                MoreMenuOption.MY_MATCHES -> requireAuth(PendingAuthAction.OpenMyMatches)
                MoreMenuOption.MY_TOURNAMENTS -> requireAuth(PendingAuthAction.OpenMyTournaments)
                MoreMenuOption.PROFILE -> {
                  profileSectionKey = ProfileDashboardSection.DASHBOARD.routeKey
                  activeOverlay = WicketXOverlay.Profile
                }
                MoreMenuOption.MY_TEAMS -> requireAuth(PendingAuthAction.OpenMyTeams)
                MoreMenuOption.MY_CLUBS -> requireAuth(PendingAuthAction.OpenMyClubs)
                MoreMenuOption.START_MATCH -> requireAuth(PendingAuthAction.OpenLocalScorer(null))
                MoreMenuOption.CREATE_TOURNAMENT -> requireAuth(PendingAuthAction.CreateTournament)
                MoreMenuOption.REGISTER_AS_CLUB -> requireAuth(PendingAuthAction.RegisterClub)
                MoreMenuOption.FOLLOWING -> activeOverlay = WicketXOverlay.Following
                MoreMenuOption.SETTINGS -> activeOverlay = WicketXOverlay.Settings
                MoreMenuOption.SUPPORT -> activeOverlay = WicketXOverlay.Support
              }
            },
            onDismiss = { showMoreMenu = false },
          )
        }
      }
    }
  }
}
