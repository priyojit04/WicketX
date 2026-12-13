package com.example.data.auth

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

object PendingAuthProfile {
  @Volatile
  var preferredRole: String = "All-Rounder"
}

tailrec fun Context?.findActivity(): Activity? =
  when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
  }

fun normalizePhoneNumber(countryCodeRaw: String, phoneRaw: String): String? {
  val trimmed = phoneRaw.trim()
  if (trimmed.isEmpty()) return null
  if (trimmed.startsWith("+")) {
    val digits = trimmed.drop(1).filter { it.isDigit() }
    return if (digits.length in 8..15) "+$digits" else null
  }
  val codeDigits = countryCodeRaw.trim().removePrefix("+").filter { it.isDigit() }.ifEmpty { "91" }
  val localDigits = trimmed.filter { it.isDigit() }.trimStart('0')
  val combined = "$codeDigits$localDigits"
  return if (combined.length in 8..15) "+$combined" else null
}

fun sendPhoneOtp(
  context: Context,
  formattedE164Phone: String,
  resendToken: PhoneAuthProvider.ForceResendingToken? = null,
  playerDisplayName: String = "",
  scope: CoroutineScope,
  onCodeSent: (verificationId: String, token: PhoneAuthProvider.ForceResendingToken) -> Unit,
  onAutoVerified: () -> Unit,
  onError: (String) -> Unit,
) {
  val activity = context.findActivity() ?: run {
    onError("Unable to start OTP verification without an Activity context.")
    return
  }

  val callbacks =
    object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
      override fun onVerificationCompleted(credential: PhoneAuthCredential) {
        scope.launch {
          try {
            val result = Firebase.auth.signInWithCredential(credential).await()
            val cleanName = playerDisplayName.trim()
            if (cleanName.isNotEmpty() && result.user != null) {
              runCatching {
                result.user?.updateProfile(userProfileChangeRequest { displayName = cleanName })?.await()
              }
            }
            onAutoVerified()
          } catch (e: CancellationException) {
            throw e
          } catch (e: Exception) {
            Log.e("Auth", "Auto phone verification sign-in failed", e)
            onError(e.localizedMessage ?: "OTP verification failed.")
          }
        }
      }

      override fun onVerificationFailed(e: FirebaseException) {
        Log.e("Auth", "Phone OTP verification failed", e)
        val rawMsg = e.localizedMessage ?: e.message ?: "Unable to send OTP."
        val friendlyMsg =
          when {
            e is FirebaseAuthInvalidCredentialsException ->
              "Invalid mobile number format. Include country code (e.g. +91)."
            rawMsg.contains("operation-not-allowed", ignoreCase = true) ||
              rawMsg.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true) ||
              rawMsg.contains("not authorized", ignoreCase = true) ||
              rawMsg.contains("17006", ignoreCase = true) ||
              rawMsg.contains("17499", ignoreCase = true) ->
              "Phone OTP is not yet enabled or APK SHA-1 is missing in Firebase Console (Authentication -> Sign-in method -> Phone). ($rawMsg)"
            else -> rawMsg
          }
        onError(friendlyMsg)
      }

      override fun onCodeSent(
        verificationId: String,
        token: PhoneAuthProvider.ForceResendingToken,
      ) {
        onCodeSent(verificationId, token)
      }
    }

  val builder =
    PhoneAuthOptions.newBuilder(Firebase.auth)
      .setPhoneNumber(formattedE164Phone)
      .setTimeout(60L, TimeUnit.SECONDS)
      .setActivity(activity)
      .setCallbacks(callbacks)
  if (resendToken != null) {
    builder.setForceResendingToken(resendToken)
  }
  PhoneAuthProvider.verifyPhoneNumber(builder.build())
}

fun verifyPhoneOtpCode(
  verificationId: String,
  otpCode: String,
  playerDisplayName: String,
  scope: CoroutineScope,
  onSuccess: () -> Unit,
  onError: (String) -> Unit,
) {
  val cleanOtp = otpCode.filter { it.isDigit() }
  if (cleanOtp.length < 6) {
    onError("Enter the 6-digit OTP code sent to your mobile number.")
    return
  }
  scope.launch {
    try {
      val credential = PhoneAuthProvider.getCredential(verificationId, cleanOtp)
      val result = Firebase.auth.signInWithCredential(credential).await()
      val cleanName = playerDisplayName.trim()
      if (cleanName.isNotEmpty() && result.user != null) {
        runCatching {
          result.user?.updateProfile(userProfileChangeRequest { displayName = cleanName })?.await()
        }
      }
      onSuccess()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.e("Auth", "OTP code verification failed", e)
      onError(e.localizedMessage ?: "Invalid or expired OTP code.")
    }
  }
}

@SuppressLint("DiscouragedApi")
private fun resolveWebClientId(context: Context): String? {
  val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
  if (resId == 0) return null
  return runCatching { context.getString(resId) }.getOrNull()?.takeIf { it.isNotBlank() }
}

fun attemptAutoSignIn(
  context: Context,
  credentialManager: CredentialManager,
  onAuthSuccess: () -> Unit,
  onUnauthenticated: () -> Unit,
  scope: CoroutineScope,
) {
  if (Firebase.auth.currentUser != null) {
    onAuthSuccess()
    return
  }
  val activity = context.findActivity() ?: run {
    onUnauthenticated()
    return
  }
  val clientId =
    resolveWebClientId(context) ?: run {
      onUnauthenticated()
      return
    }
  val googleIdOption =
    GetGoogleIdOption.Builder()
      .setFilterByAuthorizedAccounts(true)
      .setServerClientId(clientId)
      .setAutoSelectEnabled(true)
      .build()
  val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()
  scope.launch {
    try {
      val cred = credentialManager.getCredential(activity, request).credential
      if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
        Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
        onAuthSuccess()
      } else {
        onUnauthenticated()
      }
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      onUnauthenticated()
    }
  }
}

fun onGoogleSignInClicked(
  context: Context,
  credentialManager: CredentialManager,
  onAuthSuccess: () -> Unit,
  onAuthError: (String) -> Unit,
  scope: CoroutineScope,
  onAuthCancelled: () -> Unit = {},
) {
  val activity = context.findActivity() ?: run {
    onAuthError("Unable to launch Google Sign-In without an Activity context")
    return
  }
  val clientId =
    resolveWebClientId(context) ?: run {
      onAuthError("Google Sign-In configuration missing: default_web_client_id not found")
      return
    }
  val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
  val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()
  scope.launch {
    try {
      val cred = credentialManager.getCredential(activity, request).credential
      if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
        Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
        onAuthSuccess()
      } else {
        onAuthError("Unexpected credential type")
      }
    } catch (e: GetCredentialCancellationException) {
      Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
      onAuthCancelled()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.e("Auth", "Google Sign-In failed", e)
      onAuthError(e.localizedMessage ?: "Sign in failed")
    }
  }
}

fun signOut(
  credentialManager: CredentialManager,
  scope: CoroutineScope,
  onSignOutComplete: () -> Unit = {},
) {
  scope.launch {
    withContext(NonCancellable) {
      try {
        credentialManager.clearCredentialState(ClearCredentialStateRequest())
      } catch (e: Exception) {
        Log.w("Auth", "Failed to clear credential state: ${e.message}")
      } finally {
        PendingAuthProfile.preferredRole = "All-Rounder"
        Firebase.auth.signOut()
        onSignOutComplete()
      }
    }
  }
}
