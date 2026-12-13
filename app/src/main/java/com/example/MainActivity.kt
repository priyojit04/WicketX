package com.example

import android.Manifest
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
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
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsCricket
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.util.Consumer
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.auth.findActivity
import com.example.data.auth.signOut
import com.example.data.model.CricketMatch
import com.example.data.model.EntitlementFeature
import com.example.data.model.NewsArticle
import com.example.data.model.PlayerProfile
import com.example.data.model.SubscriptionPlanId
import com.example.data.repository.CricketCatalogData
import com.example.data.repository.WicketXRepository
import com.example.notifications.LiveScorePinNotifier
import com.example.notifications.resolvePinnedScore
import com.example.ui.components.PinnedLiveScoreBar
import com.example.ui.components.WicketXTopBar
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.FavoriteTeamsEditorDialog
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LocalMatchScorerScreen
import com.example.ui.screens.MatchCentreScreen
import com.example.ui.screens.MatchesTabScreen
import com.example.ui.screens.NewsArticleReaderScreen
import com.example.ui.screens.NewsTabScreen
import com.example.ui.screens.NotificationsDialog
import com.example.ui.screens.PlayerDetailDialog
import com.example.ui.screens.ProfileTabScreen
import com.example.ui.screens.SearchModalScreen
import com.example.ui.screens.SeriesTabScreen
import com.example.ui.screens.SubscriptionPlansScreen
import com.example.ui.theme.WicketXTheme
import com.example.ui.theme.WicketXThemeTokens
import com.example.ui.viewmodel.UiState
import com.example.ui.viewmodel.WicketXViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow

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
  PROFILE(R.string.nav_profile, Icons.Filled.Person, Icons.Outlined.Person, "nav_profile"),
}

sealed interface WicketXOverlay {
  data class MatchCentre(val matchId: String) : WicketXOverlay
  data class LocalScorer(val matchId: String?, val tournamentName: String? = null) : WicketXOverlay
  data object SubscriptionPlans : WicketXOverlay
  data object Search : WicketXOverlay
  data class NewsReader(val articleId: String) : WicketXOverlay
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
    )
    val initialOpenMatchId = intent?.getStringExtra(LiveScorePinNotifier.EXTRA_OPEN_MATCH_ID)
    setContent {
      WicketXTheme {
        WicketXRootApp(initialOpenMatchId = initialOpenMatchId)
      }
    }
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
fun WicketXRootApp(initialOpenMatchId: String? = null) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }
  val currentUser by authStateFlow().collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

  var pendingOpenMatchId by remember { mutableStateOf(initialOpenMatchId) }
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

  Surface(
    modifier = Modifier.fillMaxSize(),
    color = MaterialTheme.colorScheme.background,
  ) {
    val user = currentUser
    if (user == null) {
      AuthScreen(onAuthSuccess = {})
    } else {
      key(user.uid) {
        WicketXMainShell(
          currentUser = user,
          pendingOpenMatchId = pendingOpenMatchId,
          onConsumedOpenMatch = { pendingOpenMatchId = null },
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
}

@Composable
private fun WicketXMainShell(
  currentUser: FirebaseUser,
  pendingOpenMatchId: String?,
  onConsumedOpenMatch: () -> Unit,
  onSignOut: () -> Unit,
) {
  val context = LocalContext.current
  val colors = WicketXThemeTokens.colors
  val viewModel: WicketXViewModel =
    viewModel(
      key = currentUser.uid,
      factory = viewModelFactory {
        initializer {
          val app = checkNotNull(this[APPLICATION_KEY])
          val dbId = app.getString(R.string.firestore_database_id)
          val firestore = FirebaseFirestore.getInstance(dbId)
          WicketXViewModel(
            repository = WicketXRepository(firestore),
            currentUserId = currentUser.uid,
            currentUser = currentUser,
          )
        }
      },
    )

  val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
  val selectedTeamFilter by viewModel.selectedTeamFilter.collectAsStateWithLifecycle()
  val selectedLiveCategory by viewModel.selectedLiveCategory.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()
  val isActionBusy by viewModel.isActionBusy.collectAsStateWithLifecycle()
  val lastReceipt by viewModel.lastReceipt.collectAsStateWithLifecycle()

  var currentTab by rememberSaveable { mutableStateOf(WicketXTab.HOME) }
  var selectedSeriesId by rememberSaveable { mutableStateOf<String?>(null) }
  var activeOverlay by remember { mutableStateOf<WicketXOverlay?>(null) }
  var showTeamsEditor by remember { mutableStateOf(false) }
  var showNotificationsDialog by remember { mutableStateOf(false) }
  var activePlayerDialog by remember { mutableStateOf<PlayerProfile?>(null) }

  val snackbarHostState = remember { SnackbarHostState() }

  val openMatchOrScorer: (String) -> Unit = { matchId ->
    activeOverlay =
      if (matchId.startsWith("local:")) {
        WicketXOverlay.LocalScorer(matchId.removePrefix("local:"))
      } else {
        WicketXOverlay.MatchCentre(matchId)
      }
  }

  LaunchedEffect(pendingOpenMatchId) {
    if (!pendingOpenMatchId.isNullOrBlank()) {
      openMatchOrScorer(pendingOpenMatchId)
      onConsumedOpenMatch()
    }
  }

  LaunchedEffect(Unit) {
    LiveScorePinNotifier.unpinEvents.collect {
      viewModel.unpinMatch()
    }
  }

  LaunchedEffect(actionMessage) {
    val msg = actionMessage
    if (!msg.isNullOrBlank()) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearMessage()
    }
  }

  when (val state = dashboardState) {
    is UiState.Loading -> {
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Image(
            painter = painterResource(id = R.drawable.wicketx_logo),
            contentDescription = stringResource(id = R.string.cd_brand_logo),
            contentScale = ContentScale.Crop,
            modifier =
              Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(16.dp)),
          )
          CircularProgressIndicator(color = colors.neonGreen)
          Text(
            text = "Loading WicketX Matchday...",
            style = MaterialTheme.typography.titleMedium,
            color = colors.onSurfaceVariant,
          )
        }
      }
    }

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
              Text("Sign out & retry", color = colors.neonGreen)
            }
          }
        }
      }
    }

    is UiState.Success -> {
      val dashboard = state.data
      val pinnedSummary =
        remember(dashboard.account.pinnedMatchId, dashboard.localMatches) {
          resolvePinnedScore(dashboard.account.pinnedMatchId, dashboard.localMatches)
        }

      val notificationPermissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
          if (granted && pinnedSummary != null) {
            LiveScorePinNotifier.showOrUpdatePinnedNotification(context, pinnedSummary)
          }
        }

      val handleTogglePin: (String) -> Unit = { matchId ->
        val nowPinned = viewModel.togglePinMatch(matchId)
        if (nowPinned &&
          Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
          !LiveScorePinNotifier.canPostNotifications(context)
        ) {
          notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
      }

      LaunchedEffect(pinnedSummary) {
        if (pinnedSummary != null) {
          LiveScorePinNotifier.showOrUpdatePinnedNotification(context, pinnedSummary)
        } else {
          LiveScorePinNotifier.cancelPinnedNotification(context)
        }
      }

      LaunchedEffect(dashboard.subscriptions) {
        viewModel.autoDowngradeExpiredIfNeeded(dashboard.subscriptions)
      }

      if (showTeamsEditor) {
        FavoriteTeamsEditorDialog(
          currentTeams = dashboard.account.favoriteTeams,
          onSave = { viewModel.saveFavoriteTeams(it) },
          onDismiss = { showTeamsEditor = false },
        )
      }

      if (showNotificationsDialog) {
        NotificationsDialog(
          dashboard = dashboard,
          onOpenUpgrade = { activeOverlay = WicketXOverlay.SubscriptionPlans },
          onDismiss = { showNotificationsDialog = false },
        )
      }

      val inspectedPlayer = activePlayerDialog
      if (inspectedPlayer != null) {
        PlayerDetailDialog(
          player = inspectedPlayer,
          isFollowed = dashboard.account.favoritePlayers.contains(inspectedPlayer.name),
          hasPremiumComparison = dashboard.hasFeature(EntitlementFeature.DEEP_PLAYER_COMPARISON),
          onToggleFollow = { viewModel.toggleFavoritePlayer(inspectedPlayer.name) },
          onOpenUpgrade = { activeOverlay = WicketXOverlay.SubscriptionPlans },
          onDismiss = { activePlayerDialog = null },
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
              is WicketXOverlay.MatchCentre -> {
                val match =
                  CricketCatalogData.matches.firstOrNull { it.id == overlay.matchId }
                    ?: CricketCatalogData.matches.first()
                MatchCentreScreen(
                  match = match,
                  dashboard = dashboard,
                  onTogglePin = handleTogglePin,
                  onBack = { activeOverlay = null },
                  onOpenUpgrade = { activeOverlay = WicketXOverlay.SubscriptionPlans },
                )
              }

              is WicketXOverlay.LocalScorer -> {
                LocalMatchScorerScreen(
                  localMatches = dashboard.localMatches,
                  initialMatchId = overlay.matchId,
                  initialTournamentName = overlay.tournamentName,
                  pinnedMatchId = dashboard.account.pinnedMatchId,
                  userPlayerProfile = dashboard.playerProfile,
                  isBusy = isActionBusy,
                  onTogglePin = handleTogglePin,
                  onLookupPlayerById = { rawId, cb -> viewModel.lookupPlayerByUniqueId(rawId, cb) },
                  onCreateMatch = { title, tournamentName, venue, overs, teamA, teamB, rosterPlayers ->
                    viewModel.createLocalClubMatch(
                      title = title,
                      tournamentName = tournamentName,
                      venue = venue,
                      overs = overs,
                      teamA = teamA,
                      teamB = teamB,
                      rosterPlayers = rosterPlayers,
                    )
                  },
                  onAddPlayerSlot = { record, slot -> viewModel.addPlayerSlotToMatch(record, slot) },
                  onRemovePlayerSlot = { record, slotId -> viewModel.removePlayerSlotFromMatch(record, slotId) },
                  onRecordBall = { record, token, strikerSlotId, bowlerSlotId ->
                    viewModel.recordLocalBall(record, token, strikerSlotId, bowlerSlotId)
                  },
                  onSwitchInnings = { record -> viewModel.switchToSecondInnings(record) },
                  onFinishMatch = { record -> viewModel.finishLocalMatch(record) },
                  onBack = { activeOverlay = null },
                )
              }

              is WicketXOverlay.SubscriptionPlans -> {
                SubscriptionPlansScreen(
                  currentPlanId = dashboard.statusSummary.planId,
                  isBusy = isActionBusy,
                  lastReceipt = lastReceipt,
                  onDismissReceipt = { viewModel.clearReceipt() },
                  onActivateDemoPlan = { planId, coupon ->
                    viewModel.activateDemoPlan(targetPlanId = planId, couponCode = coupon)
                  },
                  onBack = { activeOverlay = null },
                )
              }

              is WicketXOverlay.Search -> {
                SearchModalScreen(
                  query = searchQuery,
                  onQueryChange = { viewModel.setSearchQuery(it) },
                  dashboard = dashboard,
                  onOpenMatch = { m -> activeOverlay = WicketXOverlay.MatchCentre(m.id) },
                  onOpenPlayer = { p -> activePlayerDialog = p },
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
            }
          }
        }
      } else {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
          val useNavigationRail = maxWidth >= 600.dp

          Row(modifier = Modifier.fillMaxSize()) {
            if (useNavigationRail) {
              NavigationRail(
                containerColor = colors.pitchBlack,
                contentColor = colors.neonGreen,
                modifier = Modifier.fillMaxHeight().statusBarsPadding().navigationBarsPadding(),
              ) {
                Spacer(modifier = Modifier.height(12.dp))
                WicketXTab.entries.forEach { tab ->
                  val selected = currentTab == tab
                  NavigationRailItem(
                    selected = selected,
                    onClick = { currentTab = tab },
                    icon = {
                      Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = stringResource(id = tab.labelRes),
                      )
                    },
                    label = {
                      Text(
                        text = stringResource(id = tab.labelRes),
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
                  onSearchClick = { activeOverlay = WicketXOverlay.Search },
                  onNotificationsClick = { showNotificationsDialog = true },
                  onProfileClick = { currentTab = WicketXTab.PROFILE },
                  onSettingsClick = { currentTab = WicketXTab.PROFILE },
                )
              },
              bottomBar = {
                if (!useNavigationRail) {
                  NavigationBar(
                    containerColor = colors.pitchBlack,
                    contentColor = colors.neonGreen,
                  ) {
                    WicketXTab.entries.forEach { tab ->
                      val selected = currentTab == tab
                      NavigationBarItem(
                        selected = selected,
                        onClick = { currentTab = tab },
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
                  visible = pinnedSummary != null,
                  enter = expandVertically() + fadeIn(),
                  exit = shrinkVertically() + fadeOut(),
                ) {
                  if (pinnedSummary != null) {
                    Box(
                      modifier = Modifier.fillMaxWidth(),
                      contentAlignment = Alignment.Center,
                    ) {
                      PinnedLiveScoreBar(
                        summary = pinnedSummary,
                        onOpenPinned = { openMatchOrScorer(pinnedSummary.matchId) },
                        onUnpin = { viewModel.unpinMatch() },
                        modifier = Modifier.widthIn(max = 760.dp),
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
                        onToggleReminder = { matchId -> viewModel.toggleReminder(matchId) },
                        onTogglePin = handleTogglePin,
                        onScoreClubMatch = { activeOverlay = WicketXOverlay.LocalScorer(null) },
                        onOpenAllMatches = { currentTab = WicketXTab.MATCHES },
                        onOpenSeries = { seriesId ->
                          selectedSeriesId = seriesId
                          currentTab = WicketXTab.SERIES
                        },
                        onOpenPlayer = { player -> activePlayerDialog = player },
                        onOpenNewsArticle = { article: NewsArticle ->
                          activeOverlay = WicketXOverlay.NewsReader(article.id)
                        },
                        onOpenAllNews = { currentTab = WicketXTab.NEWS },
                        onOpenUpgrade = { activeOverlay = WicketXOverlay.SubscriptionPlans },
                      )
                    }

                    WicketXTab.MATCHES -> {
                      MatchesTabScreen(
                        dashboard = dashboard,
                        onOpenMatchCentre = { match -> activeOverlay = WicketXOverlay.MatchCentre(match.id) },
                        onToggleReminder = { matchId -> viewModel.toggleReminder(matchId) },
                        onTogglePin = handleTogglePin,
                        onOpenLocalScorer = { localId -> activeOverlay = WicketXOverlay.LocalScorer(localId) },
                        onDeleteLocalMatch = { localId -> viewModel.deleteLocalMatch(localId) },
                      )
                    }

                    WicketXTab.SERIES -> {
                      SeriesTabScreen(
                        initialSeriesId = selectedSeriesId,
                        onPlayTournamentMatch = { tournamentName ->
                          activeOverlay = WicketXOverlay.LocalScorer(null, tournamentName)
                        },
                      )
                    }

                    WicketXTab.NEWS -> {
                      NewsTabScreen(
                        onOpenArticle = { article ->
                          activeOverlay = WicketXOverlay.NewsReader(article.id)
                        },
                      )
                    }

                    WicketXTab.PROFILE -> {
                      ProfileTabScreen(
                        dashboard = dashboard,
                        isBusy = isActionBusy,
                        onOpenUpgradePlans = { activeOverlay = WicketXOverlay.SubscriptionPlans },
                        onCancelSubscription = { viewModel.cancelAtPeriodEnd() },
                        onUpdateCustomAlerts = { w, m, p -> viewModel.updateCustomAlerts(w, m, p) },
                        onEditFavoriteTeams = { showTeamsEditor = true },
                        onSimulateExpiringSoon = { viewModel.simulateExpiringSoon() },
                        onSimulateExpiryDowngrade = { viewModel.simulateExpiredOrRevoke(isAutoExpiry = true) },
                        onAdminExtendDays = { days -> viewModel.extendDemoSubscription(days) },
                        onAdminGrantPremium = {
                          viewModel.activateDemoPlan(
                            targetPlanId = SubscriptionPlanId.PREMIUM_YEARLY,
                            couponCode = null,
                            provider = "admin_manual",
                            actionOverride = "admin_granted",
                            notesOverride = "Demo admin manually granted WicketX Premium (365 days).",
                          )
                        },
                        onAdminRevokeFree = { viewModel.simulateExpiredOrRevoke(isAutoExpiry = false) },
                        onLookupPlayerById = { rawId, cb -> viewModel.lookupPlayerByUniqueId(rawId, cb) },
                        onCreateTeammatePlayerId = { name, role -> viewModel.createTeammatePlayerId(name, role) },
                        onUpdatePlayerRole = { uniqueId, role -> viewModel.updateOwnPlayerRole(uniqueId, role) },
                        onSignOut = onSignOut,
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
