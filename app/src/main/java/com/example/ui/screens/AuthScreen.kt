package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.auth.AuthErrorDetail
import com.example.data.auth.PendingAuthProfile
import com.example.data.auth.onGoogleSignInClicked
import com.example.ui.theme.WicketXThemeTokens
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

private enum class AuthFlowStep {
  WELCOME,
  LOGIN_OR_SIGNUP,
}

@Composable
fun AuthScreen(
  initialSignUpMode: Boolean = false,
  skipWelcome: Boolean = false,
  pendingActionLabel: String? = null,
  initialErrorMessage: String? = null,
  onDismissToGuest: (() -> Unit)? = null,
  onAuthSuccess: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }
  val colors = WicketXThemeTokens.colors

  var flowStep by rememberSaveable(skipWelcome) {
    mutableStateOf(if (skipWelcome) AuthFlowStep.LOGIN_OR_SIGNUP else AuthFlowStep.WELCOME)
  }
  var isSignUpMode by rememberSaveable(initialSignUpMode) { mutableStateOf(initialSignUpMode) }
  var selectedRole by rememberSaveable { mutableStateOf("All-Rounder") }

  var isLoading by remember { mutableStateOf(false) }
  var errorDetail by remember(initialErrorMessage) {
    mutableStateOf(initialErrorMessage?.let { AuthErrorDetail(message = it) })
  }

  LaunchedEffect(Unit) {
    if (Firebase.auth.currentUser != null) {
      onAuthSuccess()
    }
  }

  if (flowStep == AuthFlowStep.LOGIN_OR_SIGNUP) {
    BackHandler(enabled = !isLoading) {
      if (skipWelcome && onDismissToGuest != null) {
        onDismissToGuest()
      } else {
        errorDetail = null
        flowStep = AuthFlowStep.WELCOME
      }
    }
  } else if (onDismissToGuest != null) {
    BackHandler(enabled = !isLoading) {
      onDismissToGuest()
    }
  }

  val stadiumBackdrop =
    Brush.verticalGradient(
      colors =
        listOf(
          colors.primaryContainer.copy(alpha = 0.55f),
          MaterialTheme.colorScheme.background,
          colors.pitchBlack,
        )
    )

  Surface(
    modifier = Modifier.fillMaxSize(),
    color = MaterialTheme.colorScheme.background,
  ) {
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .background(stadiumBackdrop)
          .statusBarsPadding()
          .navigationBarsPadding()
          .padding(horizontal = 20.dp, vertical = 20.dp),
      contentAlignment = Alignment.Center,
    ) {
      AnimatedContent(
        targetState = flowStep,
        transitionSpec = {
          if (targetState == AuthFlowStep.LOGIN_OR_SIGNUP) {
            (slideInHorizontally { it / 3 } + fadeIn()).togetherWith(slideOutHorizontally { -it / 3 } + fadeOut())
          } else {
            (slideInHorizontally { -it / 3 } + fadeIn()).togetherWith(slideOutHorizontally { it / 3 } + fadeOut())
          }
        },
        label = "auth_flow_transition",
      ) { step ->
        when (step) {
          AuthFlowStep.WELCOME -> {
            WelcomeStepContent(
              onGetStartedSignUp = {
                errorDetail = null
                isSignUpMode = true
                flowStep = AuthFlowStep.LOGIN_OR_SIGNUP
              },
              onLogin = {
                errorDetail = null
                isSignUpMode = false
                flowStep = AuthFlowStep.LOGIN_OR_SIGNUP
              },
              onContinueAsGuest = onDismissToGuest,
            )
          }

          AuthFlowStep.LOGIN_OR_SIGNUP -> {
            LoginOrSignUpStepContent(
              isSignUpMode = isSignUpMode,
              pendingActionLabel = pendingActionLabel,
              onDismissToGuest = onDismissToGuest,
              onToggleMode = { signUp ->
                isSignUpMode = signUp
                errorDetail = null
              },
              onBackToWelcome = {
                if (skipWelcome && onDismissToGuest != null) {
                  onDismissToGuest()
                } else {
                  errorDetail = null
                  flowStep = AuthFlowStep.WELCOME
                }
              },
              selectedRole = selectedRole,
              onSelectRole = {
                selectedRole = it
                PendingAuthProfile.preferredRole = it
              },
              isLoading = isLoading,
              errorDetail = errorDetail,
              onDismissError = { errorDetail = null },
              onGoogleSignIn = { clearStateFirst ->
                errorDetail = null
                PendingAuthProfile.preferredRole = if (isSignUpMode) selectedRole else "All-Rounder"
                isLoading = true
                onGoogleSignInClicked(
                  context = context,
                  credentialManager = credentialManager,
                  onAuthSuccess = {
                    isLoading = false
                    onAuthSuccess()
                  },
                  onAuthError = { detail ->
                    isLoading = false
                    errorDetail = detail
                  },
                  scope = scope,
                  onAuthCancelled = { detail ->
                    isLoading = false
                    errorDetail = detail
                  },
                  clearExistingStateFirst = clearStateFirst,
                )
              },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun WelcomeStepContent(
  onGetStartedSignUp: () -> Unit,
  onLogin: () -> Unit,
  onContinueAsGuest: (() -> Unit)? = null,
) {
  val colors = WicketXThemeTokens.colors
  Column(
    modifier =
      Modifier
        .widthIn(max = 460.dp)
        .fillMaxWidth()
        .verticalScroll(rememberScrollState()),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Surface(
      color = colors.primaryContainer,
      shape = RoundedCornerShape(999.dp),
      border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.5f)),
    ) {
      Text(
        text = "LIVE CRICKET & TOURNAMENT ID",
        style = MaterialTheme.typography.labelSmall,
        color = colors.neonGreen,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
      )
    }

    Spacer(modifier = Modifier.height(16.dp))

    Surface(
      shape = RoundedCornerShape(26.dp),
      border = BorderStroke(2.dp, colors.neonGreen.copy(alpha = 0.7f)),
      color = colors.pitchBlack,
      tonalElevation = 8.dp,
    ) {
      Image(
        painter = painterResource(id = R.drawable.wicketx_logo),
        contentDescription = stringResource(id = R.string.cd_brand_logo),
        contentScale = ContentScale.Crop,
        modifier =
          Modifier
            .size(120.dp)
            .clip(RoundedCornerShape(26.dp)),
      )
    }

    Spacer(modifier = Modifier.height(16.dp))
    Text(
      text = stringResource(id = R.string.app_name),
      style = MaterialTheme.typography.displayLarge,
      color = MaterialTheme.colorScheme.onSurface,
    )
    Text(
      text = stringResource(id = R.string.tagline),
      style = MaterialTheme.typography.titleLarge,
      color = colors.neonGreen,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = stringResource(id = R.string.welcome_headline),
      style = MaterialTheme.typography.headlineSmall,
      color = MaterialTheme.colorScheme.onSurface,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = stringResource(id = R.string.welcome_subtitle),
      style = MaterialTheme.typography.bodyMedium,
      color = colors.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )

    Spacer(modifier = Modifier.height(22.dp))

    Card(
      modifier = Modifier.fillMaxWidth(),
      colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
      border = BorderStroke(1.dp, colors.outlineVariant),
      shape = MaterialTheme.shapes.large,
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        AuthHighlightRow(
          icon = Icons.Filled.Bolt,
          title = "Live Cricket Matches & Scores",
          subtitle = "Real-time ball-by-ball scores, overs, CRR/RRR & pinned scorebar.",
        )
        AuthHighlightRow(
          icon = Icons.Filled.Badge,
          title = "Your Player Unique ID",
          subtitle = "Join tournaments with your Unique ID so runs & wickets save to your profile.",
        )
        AuthHighlightRow(
          icon = Icons.Filled.EmojiEvents,
          title = "Series Standings & Club Scorer",
          subtitle = "Track IPL 2026 & Champions Cup tables or score your own tournament.",
        )
      }
    }

    Spacer(modifier = Modifier.height(24.dp))

    Button(
      onClick = onGetStartedSignUp,
      colors =
        ButtonDefaults.buttonColors(
          containerColor = colors.neonGreen,
          contentColor = colors.onNeonGreen,
        ),
      shape = MaterialTheme.shapes.medium,
      modifier =
        Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("welcome_signup_button"),
    ) {
      Text(
        text = stringResource(id = R.string.get_started_signup),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
      Spacer(Modifier.width(8.dp))
      Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
    }

    Spacer(modifier = Modifier.height(10.dp))

    OutlinedButton(
      onClick = onLogin,
      border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.7f)),
      shape = MaterialTheme.shapes.medium,
      modifier =
        Modifier
          .fillMaxWidth()
          .height(50.dp)
          .testTag("welcome_login_button"),
    ) {
      Icon(
        imageVector = Icons.AutoMirrored.Filled.Login,
        contentDescription = null,
        tint = colors.neonGreen,
        modifier = Modifier.size(18.dp),
      )
      Spacer(Modifier.width(8.dp))
      Text(
        text = stringResource(id = R.string.login_cta),
        style = MaterialTheme.typography.titleSmall,
        color = colors.neonGreen,
      )
    }

    if (onContinueAsGuest != null) {
      Spacer(modifier = Modifier.height(6.dp))
      TextButton(
        onClick = onContinueAsGuest,
        modifier = Modifier.testTag("auth_continue_guest_button"),
      ) {
        Text(
          text = stringResource(id = R.string.continue_as_guest),
          style = MaterialTheme.typography.labelLarge,
          color = colors.onSurfaceVariant,
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LoginOrSignUpStepContent(
  isSignUpMode: Boolean,
  pendingActionLabel: String? = null,
  onDismissToGuest: (() -> Unit)? = null,
  onToggleMode: (Boolean) -> Unit,
  onBackToWelcome: () -> Unit,
  selectedRole: String,
  onSelectRole: (String) -> Unit,
  isLoading: Boolean,
  errorDetail: AuthErrorDetail?,
  onDismissError: () -> Unit,
  onGoogleSignIn: (clearStateFirst: Boolean) -> Unit,
) {
  val colors = WicketXThemeTokens.colors
  val clipboardManager = LocalClipboardManager.current
  var shaCopied by remember(errorDetail?.copyableSha1) { mutableStateOf(false) }
  Column(
    modifier =
      Modifier
        .widthIn(max = 460.dp)
        .fillMaxWidth()
        .verticalScroll(rememberScrollState()),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      IconButton(
        onClick = onBackToWelcome,
        enabled = !isLoading,
        modifier = Modifier.size(48.dp).testTag("auth_back_to_welcome_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowBack,
          contentDescription = stringResource(id = R.string.cd_back),
          tint = MaterialTheme.colorScheme.onSurface,
        )
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text =
            if (isSignUpMode) stringResource(id = R.string.signup_title)
            else stringResource(id = R.string.login_title),
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = stringResource(id = R.string.auth_subtitle),
          style = MaterialTheme.typography.bodySmall,
          color = colors.onSurfaceVariant,
        )
      }
    }

    if (!pendingActionLabel.isNullOrBlank()) {
      Spacer(modifier = Modifier.height(10.dp))
      Surface(
        color = colors.primaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.45f)),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth().testTag("auth_pending_action_banner"),
      ) {
        Text(
          text = "Sign in to continue: $pendingActionLabel",
          style = MaterialTheme.typography.labelLarge,
          color = colors.neonGreen,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Login / Sign Up Switcher
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      FilterChip(
        selected = !isSignUpMode,
        onClick = { onToggleMode(false) },
        label = { Text("Login", style = MaterialTheme.typography.titleSmall) },
        colors =
          FilterChipDefaults.filterChipColors(
            selectedContainerColor = colors.neonGreen,
            selectedLabelColor = colors.onNeonGreen,
            containerColor = colors.pitchBlack,
            labelColor = colors.onSurfaceVariant,
          ),
        modifier = Modifier.weight(1f).height(44.dp).testTag("auth_mode_login_tab"),
      )
      FilterChip(
        selected = isSignUpMode,
        onClick = { onToggleMode(true) },
        label = { Text("Sign Up", style = MaterialTheme.typography.titleSmall) },
        colors =
          FilterChipDefaults.filterChipColors(
            selectedContainerColor = colors.neonGreen,
            selectedLabelColor = colors.onNeonGreen,
            containerColor = colors.pitchBlack,
            labelColor = colors.onSurfaceVariant,
          ),
        modifier = Modifier.weight(1f).height(44.dp).testTag("auth_mode_signup_tab"),
      )
    }

    Spacer(modifier = Modifier.height(14.dp))

    Card(
      modifier = Modifier.fillMaxWidth(),
      colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
      border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.55f)),
      shape = MaterialTheme.shapes.large,
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.AccountCircle,
            contentDescription = null,
            tint = colors.neonGreen,
            modifier = Modifier.size(26.dp),
          )
          Column {
            Text(
              text = stringResource(id = R.string.google_auth_card_title),
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text =
                if (isSignUpMode) stringResource(id = R.string.google_signup_card_desc)
                else stringResource(id = R.string.google_login_card_desc),
              style = MaterialTheme.typography.bodySmall,
              color = colors.onSurfaceVariant,
            )
          }
        }

        if (isSignUpMode) {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = "Preferred Cricket Role",
              style = MaterialTheme.typography.labelMedium,
              color = colors.onSurfaceVariant,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              listOf("All-Rounder", "Batter", "Bowler", "Wicketkeeper").forEach { role ->
                val selected = selectedRole == role
                FilterChip(
                  selected = selected,
                  onClick = { onSelectRole(role) },
                  label = { Text(role, style = MaterialTheme.typography.labelMedium) },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = colors.neonGreen,
                      selectedLabelColor = colors.onNeonGreen,
                      containerColor = colors.pitchBlack,
                      labelColor = colors.onSurfaceVariant,
                    ),
                )
              }
            }
          }
        }

        if (errorDetail != null) {
          Card(
            modifier = Modifier.fillMaxWidth().testTag("auth_error_banner"),
            colors = CardDefaults.cardColors(containerColor = colors.error.copy(alpha = 0.18f)),
            border = BorderStroke(1.dp, colors.error),
            shape = MaterialTheme.shapes.medium,
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.ErrorOutline,
                  contentDescription = null,
                  tint = colors.error,
                  modifier = Modifier.size(18.dp).padding(top = 2.dp),
                )
                Column(
                  modifier = Modifier.weight(1f),
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Text(
                    text = errorDetail.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  if (!errorDetail.technicalDetail.isNullOrBlank()) {
                    Text(
                      text = errorDetail.technicalDetail,
                      style = MaterialTheme.typography.labelSmall,
                      color = colors.onSurfaceVariant,
                    )
                  }
                }
                IconButton(
                  onClick = onDismissError,
                  modifier = Modifier.size(28.dp).testTag("auth_error_dismiss_button"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Dismiss error",
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                  )
                }
              }
              val sha1 = errorDetail.copyableSha1
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                OutlinedButton(
                  onClick = { onGoogleSignIn(true) },
                  enabled = !isLoading,
                  border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.8f)),
                  shape = MaterialTheme.shapes.small,
                  modifier = Modifier.weight(1f).height(40.dp).testTag("auth_retry_button"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = null,
                    tint = colors.neonGreen,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(Modifier.width(6.dp))
                  Text(
                    text = "Retry",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.neonGreen,
                  )
                }
                if (!sha1.isNullOrBlank()) {
                  OutlinedButton(
                    onClick = {
                      clipboardManager.setText(AnnotatedString(sha1))
                      shaCopied = true
                    },
                    border = BorderStroke(1.dp, colors.outlineVariant),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.weight(1.4f).height(40.dp).testTag("copy_sha1_button"),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.ContentCopy,
                      contentDescription = null,
                      tint = colors.onSurfaceVariant,
                      modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                      text = if (shaCopied) "SHA-1 Copied" else "Copy SHA-1",
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }
            }
          }
        }

        Button(
          onClick = { onGoogleSignIn(false) },
          enabled = !isLoading,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = colors.neonGreen,
              contentColor = colors.onNeonGreen,
            ),
          shape = MaterialTheme.shapes.medium,
          modifier =
            Modifier
              .fillMaxWidth()
              .height(52.dp)
              .testTag("google_sign_in_button"),
        ) {
          if (isLoading) {
            CircularProgressIndicator(
              modifier = Modifier.size(20.dp),
              color = colors.onNeonGreen,
              strokeWidth = 2.dp,
            )
            Spacer(Modifier.width(10.dp))
            Text(
              text =
                if (isSignUpMode) stringResource(id = R.string.creating_account)
                else stringResource(id = R.string.signing_in),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
          } else {
            Icon(
              imageVector = Icons.Filled.AccountCircle,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text =
                if (isSignUpMode) stringResource(id = R.string.sign_up_with_google)
                else stringResource(id = R.string.sign_in_with_google),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        Surface(
          color = colors.pitchBlack,
          shape = MaterialTheme.shapes.medium,
          border = BorderStroke(1.dp, colors.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.VerifiedUser,
              contentDescription = null,
              tint = colors.neonGreen,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = stringResource(id = R.string.google_auth_free_note),
              style = MaterialTheme.typography.bodySmall,
              color = colors.onSurfaceVariant,
            )
          }
        }
      }
    }

    if (onDismissToGuest != null) {
      Spacer(modifier = Modifier.height(10.dp))
      TextButton(
        onClick = onDismissToGuest,
        enabled = !isLoading,
        modifier = Modifier.testTag("auth_login_continue_guest_button"),
      ) {
        Text(
          text = stringResource(id = R.string.continue_as_guest),
          style = MaterialTheme.typography.labelLarge,
          color = colors.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun AuthHighlightRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
) {
  val colors = WicketXThemeTokens.colors
  Row(
    verticalAlignment = Alignment.Top,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(10.dp),
      color = colors.primaryContainer,
      modifier = Modifier.size(34.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = colors.onPrimaryContainer,
          modifier = Modifier.size(18.dp),
        )
      }
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = colors.onSurfaceVariant,
      )
    }
  }
}
