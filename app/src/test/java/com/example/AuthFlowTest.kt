package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.NoCredentialException
import androidx.test.core.app.ApplicationProvider
import com.example.data.auth.PendingAuthProfile
import com.example.data.auth.classifyGoogleAuthError
import com.example.data.auth.classifyGoogleAuthErrorDetail
import com.example.data.auth.isUserManualCancellation
import com.example.data.auth.shouldFallbackToGoogleIdOption
import com.example.ui.screens.AuthScreen
import com.example.ui.theme.WicketXTheme
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseNetworkException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AuthFlowTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Before
  fun setUpFirebase() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    if (FirebaseApp.getApps(context).isEmpty()) {
      FirebaseApp.initializeApp(context)
    }
    PendingAuthProfile.preferredRole = "All-Rounder"
  }

  @Test
  fun accountReauthFailedTriggersFallbackWhileManualUserCancellationDoesNot() {
    val reauthCancellation = GetCredentialCancellationException("[16] Account reauth failed.")
    assertFalse(isUserManualCancellation(reauthCancellation))
    assertTrue(shouldFallbackToGoogleIdOption(reauthCancellation))

    val manualCancellation = GetCredentialCancellationException("activity is cancelled by the user.")
    assertTrue(isUserManualCancellation(manualCancellation))
    assertFalse(shouldFallbackToGoogleIdOption(manualCancellation))

    val noCredential = NoCredentialException("Cannot find a matching credential")
    assertFalse(isUserManualCancellation(noCredential))
    assertTrue(shouldFallbackToGoogleIdOption(noCredential))
  }

  @Test
  fun classifyGoogleAuthErrorMapsCommonCredentialAndSignatureFailures() {
    val noCredMsg = classifyGoogleAuthError(NoCredentialException("Cannot find a matching credential"))
    assertTrue(noCredMsg.contains("Google account", ignoreCase = true))

    val cancelDetail = classifyGoogleAuthErrorDetail(GetCredentialCancellationException("activity is cancelled by the user."))
    assertTrue(cancelDetail.isManualCancellation)
    assertTrue(cancelDetail.message.contains("cancelled", ignoreCase = true))

    val devErrorDetail =
      classifyGoogleAuthErrorDetail(
        ApiException(Status(10, "DEVELOPER_ERROR")),
        installedSha1 = "AA:BB:CC:DD:EE:FF:00:11:22:33:44:55:66:77:88:99:AA:BB:CC:DD",
      )
    assertTrue(devErrorDetail.message.contains("AA:BB:CC:DD"))
    assertEquals("AA:BB:CC:DD:EE:FF:00:11:22:33:44:55:66:77:88:99:AA:BB:CC:DD", devErrorDetail.copyableSha1)

    val code28444Msg = classifyGoogleAuthError(RuntimeException("[28444] Developer console is not set up correctly."))
    assertTrue(code28444Msg.contains("SHA-1", ignoreCase = true))

    val reauthDetail = classifyGoogleAuthErrorDetail(GetCredentialCancellationException("[16] Account reauth failed."))
    assertFalse(reauthDetail.isManualCancellation)
    assertTrue(reauthDetail.message.contains("reauth failed [16]", ignoreCase = true))
    assertNull(reauthDetail.copyableSha1)

    val registeredApkReauthDetail =
      classifyGoogleAuthErrorDetail(
        GetCredentialCancellationException("[16] Account reauth failed."),
        installedSha1 = "0D:E4:EE:2F:4F:AB:D4:C7:1B:91:74:74:4B:13:DB:AA:07:A1:DD:72",
      )
    assertFalse(registeredApkReauthDetail.message.contains("not registered", ignoreCase = true))

    val providerMissingMsg = classifyGoogleAuthError(GetCredentialProviderConfigurationException("Provider missing"))
    assertTrue(providerMissingMsg.contains("Google Play Services", ignoreCase = true))

    val networkMsg = classifyGoogleAuthError(FirebaseNetworkException("A network error occurred"))
    assertTrue(networkMsg.contains("Network", ignoreCase = true))
  }

  @Test
  fun authScreenSignUpModeDisplaysRoleSelectorVisibleErrorBannerWithRetryAndSwitchesToLogin() {
    val sampleError = "No Google account is signed in on this device."
    composeTestRule.setContent {
      WicketXTheme {
        AuthScreen(
          initialSignUpMode = true,
          skipWelcome = true,
          initialErrorMessage = sampleError,
          onDismissToGuest = {},
          onAuthSuccess = {},
        )
      }
    }

    composeTestRule.onNodeWithText("Create Player Account").assertIsDisplayed()
    composeTestRule.onNodeWithText("Preferred Cricket Role").assertIsDisplayed()
    composeTestRule.onNodeWithTag("auth_error_banner").assertIsDisplayed()
    composeTestRule.onNodeWithTag("auth_retry_button").assertIsDisplayed()
    composeTestRule.onNodeWithText(sampleError).assertIsDisplayed()
    composeTestRule.onNodeWithText("Sign up with Google").performScrollTo().assertIsDisplayed()

    // Selecting role updates PendingAuthProfile
    composeTestRule.onNodeWithText("Bowler").performClick()
    composeTestRule.waitForIdle()
    assertEquals("Bowler", PendingAuthProfile.preferredRole)

    // Dismissing error banner removes it
    composeTestRule.onNodeWithTag("auth_error_dismiss_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("auth_error_banner").assertDoesNotExist()

    // Switching to Login updates CTA copy
    composeTestRule.onNodeWithTag("auth_mode_login_tab").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Sign in to WicketX").assertIsDisplayed()
    composeTestRule.onNodeWithText("Continue with Google").assertIsDisplayed()
  }
}
