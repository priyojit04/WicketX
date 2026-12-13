package com.example.data.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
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
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import java.security.MessageDigest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

const val REGISTERED_DEBUG_SHA1 = "ED:1C:1A:C5:A7:2A:14:90:5E:28:65:E2:63:A4:5A:1C:34:1B:53:02"

data class AuthErrorDetail(
  val message: String,
  val copyableSha1: String? = null,
  val technicalDetail: String? = null,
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

fun classifyGoogleAuthErrorDetail(
  error: Throwable,
  installedSha1: String? = null,
): AuthErrorDetail {
  val chain = generateSequence(error) { it.cause }.toList()
  val combinedMessage =
    chain.mapNotNull { it.message?.trim() }
      .filter { it.isNotEmpty() }
      .distinct()
      .joinToString(" | ")
  val lower = combinedMessage.lowercase()

  val apiCode = chain.filterIsInstance<ApiException>().firstOrNull()?.statusCode
  val techSummary =
    buildString {
      append(error::class.java.simpleName)
      if (apiCode != null) append(" ($apiCode)")
      if (combinedMessage.isNotBlank()) {
        append(": ")
        append(combinedMessage.take(140))
      }
    }

  return when {
    apiCode == 10 ||
      lower.contains("28444") ||
      lower.contains("developer_error") ||
      lower.contains("developer console") ||
      lower.contains("sha-1") ||
      lower.contains("fingerprint") ||
      apiCode == 12500 -> {
      val shaMessage =
        when {
          !installedSha1.isNullOrBlank() && !installedSha1.equals(REGISTERED_DEBUG_SHA1, ignoreCase = true) ->
            "This APK's signing SHA-1 ($installedSha1) is not registered in Firebase Console (project gen-lang-client-0769228953). Add this SHA-1 to Android app com.aistudio.wicketx.k7m9xp in Firebase Console, or install WicketX-debug.apk."
          !installedSha1.isNullOrBlank() ->
            "Google Sign-In developer configuration mismatch for com.aistudio.wicketx.k7m9xp (installed SHA-1: $installedSha1). Verify the Android OAuth client in Firebase Console (gen-lang-client-0769228953)."
          else ->
            "Google Sign-In configuration mismatch (SHA-1). Add your release keystore SHA-1 in Firebase Console (gen-lang-client-0769228953) or install WicketX-debug.apk."
        }
      AuthErrorDetail(
        message = shaMessage,
        copyableSha1 = installedSha1,
        technicalDetail = techSummary,
      )
    }

    apiCode == 16 || lower.contains("reauth failed") ->
      AuthErrorDetail(
        message = "Google account re-authentication is required on this device. Open Android Settings > Google, verify your account sign-in, and try again.",
        technicalDetail = techSummary,
      )

    chain.any { it is NoCredentialException } ||
      lower.contains("no credential") ||
      lower.contains("cannot find a matching credential") ->
      AuthErrorDetail(
        message = "No Google account is signed in on this device. Add a Google account in Android Settings and try again.",
        technicalDetail = techSummary,
      )

    chain.any { it is GetCredentialProviderConfigurationException || it is GetCredentialUnsupportedException } ->
      AuthErrorDetail(
        message = "Google Play Services Credential Manager is unavailable on this device. Update Google Play Services and try again.",
        technicalDetail = techSummary,
      )

    chain.any { it is FirebaseNetworkException || it is GetCredentialInterruptedException } ||
      lower.contains("network") ||
      lower.contains("unable to resolve host") ||
      lower.contains("timed out") ->
      AuthErrorDetail(
        message = "Network connection error during Google Sign-In. Check your internet connection and try again.",
        technicalDetail = techSummary,
      )

    chain.any { it is GetCredentialCancellationException } ->
      AuthErrorDetail(
        message = "Google Sign-In was cancelled before completing. Make sure a Google account is signed in on this device and try again.",
        technicalDetail = techSummary,
      )

    else ->
      AuthErrorDetail(
        message = error.localizedMessage?.takeIf { it.isNotBlank() } ?: "Google Sign-In failed. Please try again.",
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

private suspend fun requestGoogleIdCredential(
  activity: Activity,
  credentialManager: CredentialManager,
  option: CredentialOption,
): String? {
  // Strictly one option per GetCredentialRequest so API 36 Credential Manager stays responsive.
  val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
  val cred = credentialManager.getCredential(activity, request).credential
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
      val idToken =
        try {
          requestGoogleIdCredential(activity, credentialManager, signInOption)
        } catch (primaryError: Exception) {
          if (primaryError is CancellationException) throw primaryError
          val shouldTryGoogleIdFallback =
            primaryError is NoCredentialException ||
              primaryError is GetCredentialProviderConfigurationException ||
              primaryError is GetCredentialUnsupportedException ||
              primaryError is GetCredentialCustomException
          if (!shouldTryGoogleIdFallback) {
            throw primaryError
          }
          Log.w("Auth", "Primary GetSignInWithGoogleOption failed (${primaryError.javaClass.simpleName}), trying GetGoogleIdOption fallback", primaryError)
          val fallbackOption =
            GetGoogleIdOption.Builder()
              .setFilterByAuthorizedAccounts(false)
              .setAutoSelectEnabled(false)
              .setServerClientId(clientId)
              .build()
          requestGoogleIdCredential(activity, credentialManager, fallbackOption)
        }

      if (!idToken.isNullOrBlank()) {
        Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await()
        onAuthSuccess()
      } else {
        onAuthError(AuthErrorDetail("Unexpected credential type returned by Google Sign-In."))
      }
    } catch (e: GetCredentialCancellationException) {
      Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
      onAuthCancelled(classifyGoogleAuthErrorDetail(e, installedSha1))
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
