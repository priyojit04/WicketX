package com.example.data.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.MutableContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CredentialOption
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialCustomException
import androidx.credentials.exceptions.GetCredentialInterruptedException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.gms.common.api.ApiException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import java.security.MessageDigest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

const val REGISTERED_DEBUG_SHA1 = "8F:AB:31:43:9A:83:A4:C1:56:04:76:03:29:3A:1E:80:E9:04:96:90"
val REGISTERED_SHA1_FINGERPRINTS =
  setOf(
    REGISTERED_DEBUG_SHA1,
    "0D:E4:EE:2F:4F:AB:D4:C7:1B:91:74:74:4B:13:DB:AA:07:A1:DD:72",
    "3D:38:D6:4A:CD:8F:EC:1D:75:A6:45:F9:89:DD:E2:DF:15:4B:98:D6",
    "12:39:C8:BA:63:B0:1D:81:10:9C:5F:55:36:C9:FE:CE:6D:CF:5B:DB",
  )

data class AuthErrorDetail(
  val message: String,
  val copyableSha1: String? = null,
  val technicalDetail: String? = null,
  val isManualCancellation: Boolean = false,
)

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

private fun resolveWebClientId(context: Context): String? =
  runCatching { context.getString(R.string.default_web_client_id) }
    .getOrNull()
    ?.takeIf { it.isNotBlank() }

@Suppress("DEPRECATION")
fun getInstalledAppSigningSha1(context: Context): String? {
  return runCatching {
    val pm = context.packageManager
    val certBytes: ByteArray? =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val pkgInfo = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
        val signingInfo = pkgInfo.signingInfo
        val sig =
          if (signingInfo?.hasMultipleSigners() == true) {
            signingInfo.apkContentsSigners?.firstOrNull()
          } else {
            signingInfo?.signingCertificateHistory?.firstOrNull()
          }
        sig?.toByteArray()
      } else {
        val pkgInfo = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES)
        pkgInfo.signatures?.firstOrNull()?.toByteArray()
      }
    if (certBytes == null) return null
    val digest = MessageDigest.getInstance("SHA-1").digest(certBytes)
    digest.joinToString(":") { byte -> "%02X".format(byte) }
  }.getOrNull()
}

private fun extractErrorChainMessages(error: Throwable): String =
  generateSequence(error) { it.cause }
    .mapNotNull { it.message?.trim() }
    .filter { it.isNotEmpty() }
    .distinct()
    .joinToString(" | ")

fun isUserManualCancellation(error: Throwable): Boolean {
  if (error !is GetCredentialCancellationException) return false
  val lower = extractErrorChainMessages(error).lowercase()
  if (lower.isBlank()) return true
  val hasNonManualFailureSignal =
    lower.contains("reauth") ||
      lower.contains("16:") ||
      lower.contains("[16]") ||
      lower.contains("28444") ||
      lower.contains("developer") ||
      lower.contains("sha-1") ||
      lower.contains("fingerprint") ||
      lower.contains("no credential") ||
      lower.contains("cannot find") ||
      lower.contains("caller not") ||
      lower.contains("network") ||
      lower.contains("timed out")
  if (hasNonManualFailureSignal) return false
  return lower.contains("activity is cancelled by the user") ||
    lower.contains("cancelled by the user") ||
    lower.contains("canceled by the user") ||
    lower.contains("cancelled by user") ||
    lower.contains("canceled by user") ||
    lower.contains("user cancelled") ||
    lower.contains("user canceled") ||
    lower == "activity is cancelled"
}

fun shouldFallbackToGoogleIdOption(error: Throwable): Boolean =
  error is NoCredentialException ||
    error is GetCredentialProviderConfigurationException ||
    error is GetCredentialUnsupportedException ||
    error is GetCredentialCustomException ||
    error is GetCredentialInterruptedException ||
    (error is GetCredentialCancellationException && !isUserManualCancellation(error))

fun classifyGoogleAuthErrorDetail(
  error: Throwable,
  installedSha1: String? = null,
): AuthErrorDetail {
  val chain = generateSequence(error) { it.cause }.toList()
  val combinedMessage = extractErrorChainMessages(error)
  val lower = combinedMessage.lowercase()

  val apiCode = chain.filterIsInstance<ApiException>().firstOrNull()?.statusCode
  val firebaseAuthError = chain.filterIsInstance<FirebaseAuthException>().firstOrNull()
  val techSummary =
    buildString {
      append(error::class.java.simpleName)
      if (apiCode != null) append(" ($apiCode)")
      if (firebaseAuthError != null) append(" [${firebaseAuthError.errorCode}]")
      if (combinedMessage.isNotBlank()) {
        append(": ")
        append(combinedMessage.take(140))
      }
    }

  val isSigningMismatch =
    !installedSha1.isNullOrBlank() &&
      REGISTERED_SHA1_FINGERPRINTS.none { it.equals(installedSha1, ignoreCase = true) }

  return when {
    firebaseAuthError != null -> {
      val msg =
        when (firebaseAuthError.errorCode) {
          "ERROR_OPERATION_NOT_ALLOWED" ->
            "Google Sign-In provider is not enabled in Firebase Authentication for project gen-lang-client-0220854198."
          "ERROR_USER_DISABLED" ->
            "This Google account has been disabled in Firebase Authentication."
          "ERROR_INVALID_CREDENTIAL" ->
            "The Google sign-in token was rejected or expired. Tap Retry to sign in again."
          else ->
            firebaseAuthError.localizedMessage?.takeIf { it.isNotBlank() }
              ?: "Firebase Authentication failed. Tap Retry to try again."
        }
      AuthErrorDetail(message = msg, technicalDetail = techSummary)
    }

    apiCode == 10 ||
      lower.contains("28444") ||
      lower.contains("developer_error") ||
      lower.contains("developer console") ||
      lower.contains("sha-1") ||
      lower.contains("fingerprint") ||
      apiCode == 12500 -> {
      val shaMessage =
        when {
          isSigningMismatch ->
            "This APK's signing SHA-1 ($installedSha1) is not registered in Firebase Console (project gen-lang-client-0220854198). Add this SHA-1 to Android app com.aistudio.wicketx.k7m9xp in Firebase Console, or install WicketX-debug.apk."
          !installedSha1.isNullOrBlank() ->
            "Google Sign-In developer configuration mismatch for com.aistudio.wicketx.k7m9xp (installed SHA-1: $installedSha1). Verify the Android OAuth client in Firebase Console (gen-lang-client-0220854198)."
          else ->
            "Google Sign-In configuration mismatch (SHA-1). Add your release keystore SHA-1 in Firebase Console (gen-lang-client-0220854198) or install WicketX-debug.apk."
        }
      AuthErrorDetail(
        message = shaMessage,
        copyableSha1 = installedSha1,
        technicalDetail = techSummary,
      )
    }

    apiCode == 16 || lower.contains("reauth failed") || lower.contains("[16]") || lower.contains("16:") -> {
      val reauthMsg =
        if (isSigningMismatch) {
          "Google Play Services returned Account reauth failed [16] because this APK's signing SHA-1 ($installedSha1) is not registered in Firebase Console (gen-lang-client-0220854198). Add this SHA-1 in Firebase Console or install WicketX-debug.apk."
        } else {
          "Google Play Services returned Account reauth failed [16]. Refresh your Google account session in Android Settings > Google (or remove & re-add the Google account), then tap Retry."
        }
      AuthErrorDetail(
        message = reauthMsg,
        copyableSha1 = installedSha1,
        technicalDetail = techSummary,
      )
    }

    chain.any { it is NoCredentialException } ||
      lower.contains("no credential") ||
      lower.contains("cannot find a matching credential") ->
      AuthErrorDetail(
        message = "No Google account is signed in on this device. Add a Google account in Android Settings and tap Retry.",
        technicalDetail = techSummary,
      )

    chain.any { it is GetCredentialProviderConfigurationException || it is GetCredentialUnsupportedException } ->
      AuthErrorDetail(
        message = "Google Play Services Credential Manager is unavailable on this device. Update Google Play Services and tap Retry.",
        technicalDetail = techSummary,
      )

    chain.any { it is FirebaseNetworkException || it is GetCredentialInterruptedException } ||
      lower.contains("network") ||
      lower.contains("unable to resolve host") ||
      lower.contains("timed out") ->
      AuthErrorDetail(
        message = "Network connection error during Google Sign-In. Check your internet connection and tap Retry.",
        technicalDetail = techSummary,
      )

    isUserManualCancellation(error) ->
      AuthErrorDetail(
        message = "Google Sign-In was cancelled. Tap Continue with Google to try again.",
        technicalDetail = techSummary,
        isManualCancellation = true,
      )

    chain.any { it is GetCredentialCancellationException } ->
      AuthErrorDetail(
        message = "Google Sign-In did not complete. Make sure a Google account is active on this device and tap Retry.",
        copyableSha1 = if (isSigningMismatch) installedSha1 else null,
        technicalDetail = techSummary,
      )

    else ->
      AuthErrorDetail(
        message = error.localizedMessage?.takeIf { it.isNotBlank() } ?: "Google Sign-In failed. Tap Retry to try again.",
        technicalDetail = techSummary,
      )
  }
}

fun classifyGoogleAuthError(error: Throwable): String =
  classifyGoogleAuthErrorDetail(error).message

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
  val activityContext = MutableContextWrapper(activity)
  scope.launch {
    try {
      val cred = credentialManager.getCredential(activityContext, request).credential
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

private suspend fun requestGoogleIdCredential(
  activity: Activity,
  credentialManager: CredentialManager,
  option: CredentialOption,
): String? {
  // Strictly one option per GetCredentialRequest so API 36 Credential Manager stays responsive.
  val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
  val activityContext = MutableContextWrapper(activity)
  val cred = credentialManager.getCredential(activityContext, request).credential
  return if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
    GoogleIdTokenCredential.createFrom(cred.data).idToken
  } else {
    null
  }
}

fun onGoogleSignInClicked(
  context: Context,
  credentialManager: CredentialManager,
  onAuthSuccess: () -> Unit,
  onAuthError: (AuthErrorDetail) -> Unit,
  scope: CoroutineScope,
  onAuthCancelled: (AuthErrorDetail) -> Unit = {},
  clearExistingStateFirst: Boolean = false,
) {
  val activity = context.findActivity() ?: run {
    onAuthError(AuthErrorDetail("Unable to launch Google Sign-In without an Activity context"))
    return
  }
  val clientId =
    resolveWebClientId(context) ?: run {
      onAuthError(AuthErrorDetail("Google Sign-In configuration missing: default_web_client_id not found"))
      return
    }
  val installedSha1 = getInstalledAppSigningSha1(context)
  val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
  scope.launch {
    try {
      if (clearExistingStateFirst) {
        runCatching { credentialManager.clearCredentialState(ClearCredentialStateRequest()) }
      }
      val idToken =
        try {
          requestGoogleIdCredential(activity, credentialManager, signInOption)
        } catch (primaryError: Exception) {
          if (primaryError is CancellationException) {
            throw primaryError
          }
          if (!shouldFallbackToGoogleIdOption(primaryError)) {
            throw primaryError
          }
          Log.w(
            "Auth",
            "Primary GetSignInWithGoogleOption failed (${primaryError.javaClass.simpleName}: ${primaryError.message}); clearing credential state and trying GetGoogleIdOption fallback",
            primaryError,
          )
          runCatching { credentialManager.clearCredentialState(ClearCredentialStateRequest()) }
          val fallbackOption =
            GetGoogleIdOption.Builder()
              .setFilterByAuthorizedAccounts(false)
              .setAutoSelectEnabled(false)
              .setServerClientId(clientId)
              .build()
          try {
            requestGoogleIdCredential(activity, credentialManager, fallbackOption)
          } catch (fallbackError: Exception) {
            if (fallbackError is CancellationException) {
              throw fallbackError
            }
            if (fallbackError is NoCredentialException && !isUserManualCancellation(primaryError)) {
              throw primaryError
            }
            throw fallbackError
          }
        }

      if (!idToken.isNullOrBlank()) {
        Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await()
        onAuthSuccess()
      } else {
        onAuthError(AuthErrorDetail("Unexpected credential type returned by Google Sign-In."))
      }
    } catch (e: GetCredentialCancellationException) {
      Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
      val detail = classifyGoogleAuthErrorDetail(e, installedSha1)
      if (detail.isManualCancellation) {
        onAuthCancelled(detail)
      } else {
        onAuthError(detail)
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.e("Auth", "Google Sign-In failed", e)
      onAuthError(classifyGoogleAuthErrorDetail(e, installedSha1))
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
