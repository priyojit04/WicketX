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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.auth.PendingAuthProfile
import com.example.data.auth.normalizePhoneNumber
import com.example.data.auth.onGoogleSignInClicked
import com.example.data.auth.sendPhoneOtp
import com.example.data.auth.verifyPhoneOtpCode
import com.example.ui.theme.WicketXScoreTypography
import com.example.ui.theme.WicketXThemeTokens
import com.google.firebase.Firebase
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay

private enum class AuthFlowStep {
  WELCOME,
  LOGIN_OR_SIGNUP,
}

@Composable
fun AuthScreen(
  initialSignUpMode: Boolean = false,
  skipWelcome: Boolean = false,
  pendingActionLabel: String? = null,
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

  var playerNameInput by rememberSaveable { mutableStateOf("") }
  var selectedRole by rememberSaveable { mutableStateOf("All-Rounder") }
  var countryCodeInput by rememberSaveable { mutableStateOf("+91") }
  var phoneInput by rememberSaveable { mutableStateOf("") }
  var otpInput by remember { mutableStateOf("") }
  var verificationId by remember { mutableStateOf<String?>(null) }
  var resendToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }
  var formattedTargetPhone by remember { mutableStateOf("") }
  var resendCountdown by remember { mutableIntStateOf(0) }

  var isLoading by remember { mutableStateOf(false) }
  var errorMessage by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(Unit) {
    if (Firebase.auth.currentUser != null) {
      onAuthSuccess()
    }
  }

  LaunchedEffect(resendCountdown) {
    if (resendCountdown > 0) {
      delay(1000L)
      resendCountdown -= 1
    }
  }

  if (flowStep == AuthFlowStep.LOGIN_OR_SIGNUP) {
    BackHandler(enabled = !isLoading) {
      if (skipWelcome && onDismissToGuest != null) {
        onDismissToGuest()
      } else {
        verificationId = null
        otpInput = ""
        errorMessage = null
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
                errorMessage = null
                verificationId = null
                otpInput = ""
                isSignUpMode = true
                flowStep = AuthFlowStep.LOGIN_OR_SIGNUP
              },
              onLogin = {
                errorMessage = null
                verificationId = null
                otpInput = ""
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
                errorMessage = null
              },
              onBackToWelcome = {
                if (skipWelcome && onDismissToGuest != null) {
                  onDismissToGuest()
                } else {
                  verificationId = null
                  otpInput = ""
                  errorMessage = null
                  flowStep = AuthFlowStep.WELCOME
                }
              },
              playerNameInput = playerNameInput,
              onPlayerNameChange = { playerNameInput = it },
              selectedRole = selectedRole,
              onSelectRole = {
                selectedRole = it
                PendingAuthProfile.preferredRole = it
              },
              countryCodeInput = countryCodeInput,
              onCountryCodeChange = { countryCodeInput = it },
              phoneInput = phoneInput,
              onPhoneInputChange = { phoneInput = it },
              otpInput = otpInput,
              onOtpInputChange = { otpInput = it },
              verificationId = verificationId,
              formattedTargetPhone = formattedTargetPhone,
              resendCountdown = resendCountdown,
              isLoading = isLoading,
              errorMessage = errorMessage,
              onSendOtp = { isResend ->
                errorMessage = null
                if (isSignUpMode && playerNameInput.trim().isEmpty()) {
                  errorMessage = "Please enter your Player Name to create your Player Unique ID."
                  return@LoginOrSignUpStepContent
                }
                val formatted =
                  if (isResend && formattedTargetPhone.isNotBlank()) formattedTargetPhone
                  else normalizePhoneNumber(countryCodeInput, phoneInput)
                if (formatted == null) {
                  errorMessage = "Enter a valid 8–15 digit mobile number."
                  return@LoginOrSignUpStepContent
                }
                PendingAuthProfile.preferredRole = if (isSignUpMode) selectedRole else "All-Rounder"
                formattedTargetPhone = formatted
                isLoading = true
                sendPhoneOtp(
                  context = context,
                  formattedE164Phone = formatted,
                  resendToken = if (isResend) resendToken else null,
                  playerDisplayName = if (isSignUpMode) playerNameInput else "",
                  scope = scope,
                  onCodeSent = { verId, token ->
                    isLoading = false
                    verificationId = verId
                    resendToken = token
                    resendCountdown = 45
                  },
                  onAutoVerified = {
                    isLoading = false
                    onAuthSuccess()
                  },
                  onError = { msg ->
                    isLoading = false
                    errorMessage = msg
                  },
                )
              },
              onVerifyOtp = {
                val verId = verificationId ?: return@LoginOrSignUpStepContent
                errorMessage = null
                PendingAuthProfile.preferredRole = if (isSignUpMode) selectedRole else "All-Rounder"
                isLoading = true
                verifyPhoneOtpCode(
                  verificationId = verId,
                  otpCode = otpInput,
                  playerDisplayName = if (isSignUpMode) playerNameInput else "",
                  scope = scope,
                  onSuccess = {
                    isLoading = false
                    onAuthSuccess()
                  },
                  onError = { msg ->
                    isLoading = false
                    errorMessage = msg
                  },
                )
              },
              onChangeNumber = {
                verificationId = null
                otpInput = ""
                errorMessage = null
              },
              onGoogleSignIn = {
                errorMessage = null
                PendingAuthProfile.preferredRole = if (isSignUpMode) selectedRole else "All-Rounder"
                isLoading = true
                onGoogleSignInClicked(
                  context = context,
                  credentialManager = credentialManager,
                  onAuthSuccess = {
                    isLoading = false
                    onAuthSuccess()
                  },
                  onAuthError = { msg ->
                    isLoading = false
                    errorMessage = msg
                  },
                  scope = scope,
                  onAuthCancelled = {
                    isLoading = false
                  },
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
        imageVector = Icons.Filled.PhoneAndroid,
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
  playerNameInput: String,
  onPlayerNameChange: (String) -> Unit,
  selectedRole: String,
  onSelectRole: (String) -> Unit,
  countryCodeInput: String,
  onCountryCodeChange: (String) -> Unit,
  phoneInput: String,
  onPhoneInputChange: (String) -> Unit,
  otpInput: String,
  onOtpInputChange: (String) -> Unit,
  verificationId: String?,
  formattedTargetPhone: String,
  resendCountdown: Int,
  isLoading: Boolean,
  errorMessage: String?,
  onSendOtp: (isResend: Boolean) -> Unit,
  onVerifyOtp: () -> Unit,
  onChangeNumber: () -> Unit,
  onGoogleSignIn: () -> Unit,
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
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.PhoneAndroid,
            contentDescription = null,
            tint = colors.neonGreen,
            modifier = Modifier.size(22.dp),
          )
          Column {
            Text(
              text = stringResource(id = R.string.phone_otp_title),
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text =
                if (isSignUpMode) "Creates your Player Unique ID automatically"
                else "Instant 6-digit SMS OTP verification",
              style = MaterialTheme.typography.bodySmall,
              color = colors.onSurfaceVariant,
            )
          }
        }

        if (verificationId == null) {
          if (isSignUpMode) {
            OutlinedTextField(
              value = playerNameInput,
              onValueChange = onPlayerNameChange,
              label = { Text("Your Player Name") },
              leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("auth_player_name_input"),
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                text = "Preferred Role",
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

          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            listOf("+91", "+880", "+1").forEach { code ->
              val selected = countryCodeInput == code
              FilterChip(
                selected = selected,
                onClick = { onCountryCodeChange(code) },
                label = { Text(code, style = MaterialTheme.typography.labelLarge) },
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

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedTextField(
              value = countryCodeInput,
              onValueChange = { input ->
                val cleaned = input.filter { it.isDigit() || it == '+' }.take(5)
                onCountryCodeChange(if (cleaned.startsWith("+")) cleaned else "+$cleaned")
              },
              label = { Text("Code") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
              singleLine = true,
              modifier = Modifier.weight(0.32f).testTag("auth_country_code_input"),
            )
            OutlinedTextField(
              value = phoneInput,
              onValueChange = { input ->
                onPhoneInputChange(input.filter { it.isDigit() || it == ' ' || it == '-' }.take(15))
              },
              label = { Text("Mobile Number") },
              placeholder = { Text("9876543210") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
              singleLine = true,
              modifier = Modifier.weight(0.68f).testTag("auth_phone_number_input"),
            )
          }

          Button(
            onClick = { onSendOtp(false) },
            enabled = !isLoading,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = colors.neonGreen,
                contentColor = colors.onNeonGreen,
              ),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("auth_send_otp_button"),
          ) {
            if (isLoading) {
              CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = colors.onNeonGreen,
                strokeWidth = 2.dp,
              )
              Spacer(Modifier.width(8.dp))
              Text("Sending OTP...", fontWeight = FontWeight.Bold)
            } else {
              Text(
                text = stringResource(id = R.string.send_otp),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        } else {
          Surface(
            color = colors.primaryContainer.copy(alpha = 0.55f),
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "6-digit OTP sent to $formattedTargetPhone",
              style = MaterialTheme.typography.labelLarge,
              color = colors.neonGreen,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            )
          }

          OutlinedTextField(
            value = otpInput,
            onValueChange = { onOtpInputChange(it.filter { ch -> ch.isDigit() }.take(6)) },
            label = { Text("Enter 6-Digit OTP") },
            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            singleLine = true,
            textStyle = WicketXScoreTypography.ScoreMd,
            modifier = Modifier.fillMaxWidth().testTag("auth_otp_code_input"),
          )

          Button(
            onClick = onVerifyOtp,
            enabled = !isLoading && otpInput.length == 6,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = colors.neonGreen,
                contentColor = colors.onNeonGreen,
              ),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("auth_verify_otp_button"),
          ) {
            if (isLoading) {
              CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = colors.onNeonGreen,
                strokeWidth = 2.dp,
              )
              Spacer(Modifier.width(8.dp))
              Text("Verifying OTP...", fontWeight = FontWeight.Bold)
            } else {
              Text(
                text = stringResource(id = R.string.verify_otp),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            TextButton(
              onClick = onChangeNumber,
              enabled = !isLoading,
              modifier = Modifier.testTag("auth_change_number_button"),
            ) {
              Text(stringResource(id = R.string.change_number), color = colors.onSurfaceVariant)
            }
            TextButton(
              onClick = { onSendOtp(true) },
              enabled = !isLoading && resendCountdown == 0,
              modifier = Modifier.testTag("auth_resend_otp_button"),
            ) {
              Text(
                text =
                  if (resendCountdown > 0) "Resend (${resendCountdown}s)"
                  else stringResource(id = R.string.resend_otp),
                color = if (resendCountdown == 0) colors.neonGreen else colors.onSurfaceVariant,
              )
            }
          }
        }
      }
    }

    if (errorMessage != null) {
      Spacer(modifier = Modifier.height(12.dp))
      Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colors.error.copy(alpha = 0.2f)),
        border = BorderStroke(1.dp, colors.error),
      ) {
        Text(
          text = errorMessage,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(12.dp),
        )
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      HorizontalDivider(modifier = Modifier.weight(1f), color = colors.outlineVariant)
      Text(
        text = "OR",
        style = MaterialTheme.typography.labelSmall,
        color = colors.onSurfaceVariant,
      )
      HorizontalDivider(modifier = Modifier.weight(1f), color = colors.outlineVariant)
    }

    Spacer(modifier = Modifier.height(12.dp))

    OutlinedButton(
      onClick = onGoogleSignIn,
      enabled = !isLoading,
      border = BorderStroke(1.dp, colors.outline),
      shape = MaterialTheme.shapes.medium,
      modifier =
        Modifier
          .fillMaxWidth()
          .height(48.dp)
          .testTag("google_sign_in_button"),
    ) {
      Text(
        text = stringResource(id = R.string.or_continue_with_google),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }

    if (onDismissToGuest != null) {
      Spacer(modifier = Modifier.height(8.dp))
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
