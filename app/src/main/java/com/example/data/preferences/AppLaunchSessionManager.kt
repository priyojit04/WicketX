package com.example.data.preferences

import android.content.Context
import android.content.SharedPreferences

enum class LaunchDisposition {
  FRESH_LAUNCH,
  RESTORE_EXISTING_SESSION,
}

interface AppLaunchSessionStore {
  fun resolveLaunchDisposition(hasSavedInstanceState: Boolean): LaunchDisposition
  fun beginFreshLaunch()
  fun markSessionStarted()
  fun restoreActiveSession()
  fun clearSessionOnExit()
  fun isSessionActiveInProcess(): Boolean
  fun wasExplicitlyExited(): Boolean
}

/**
 * Coordinates WicketX app-launch session state across Activity lifecycle transitions:
 * - Minimizing, switching apps, locking the screen, or OS background process recreation
 *   preserves the active session (`RESTORE_EXISTING_SESSION`) so the user returns directly
 *   to their last screen without replaying Welcome/Onboarding.
 * - Complete app closure (explicit Activity exit via Back/finish, swipe-away from Recents,
 *   or force-stop) resets the in-memory process session and/or records explicit exit so the
 *   next launch starts a fresh Welcome -> 3 Onboarding Slides -> Get Started sequence while
 *   preserving all user account, match, tournament, and auth data.
 */
class AppLaunchSessionManager(
  private val prefs: SharedPreferences,
  private val processState: ProcessSessionHolder = ProcessSessionState,
) : AppLaunchSessionStore {

  constructor(context: Context) : this(
    prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE),
    processState = ProcessSessionState,
  )

  override fun resolveLaunchDisposition(hasSavedInstanceState: Boolean): LaunchDisposition {
    val explicitExit = wasExplicitlyExited()
    if (explicitExit) {
      return LaunchDisposition.FRESH_LAUNCH
    }
    if (hasSavedInstanceState || processState.isActive) {
      return LaunchDisposition.RESTORE_EXISTING_SESSION
    }
    return LaunchDisposition.FRESH_LAUNCH
  }

  override fun beginFreshLaunch() {
    processState.isActive = false
    prefs.edit().putBoolean(KEY_EXPLICIT_EXIT, false).commit()
  }

  override fun markSessionStarted() {
    processState.isActive = true
    prefs.edit().putBoolean(KEY_EXPLICIT_EXIT, false).commit()
  }

  override fun restoreActiveSession() {
    processState.isActive = true
    prefs.edit().putBoolean(KEY_EXPLICIT_EXIT, false).commit()
  }

  override fun clearSessionOnExit() {
    processState.isActive = false
    prefs.edit().putBoolean(KEY_EXPLICIT_EXIT, true).commit()
  }

  override fun isSessionActiveInProcess(): Boolean = processState.isActive

  override fun wasExplicitlyExited(): Boolean = prefs.getBoolean(KEY_EXPLICIT_EXIT, false)

  open class ProcessSessionHolder {
    @Volatile
    var isActive: Boolean = false
  }

  companion object {
    const val PREFS_NAME = "wicketx_launch_session_prefs"
    const val KEY_EXPLICIT_EXIT = "explicit_exit"
    val ProcessSessionState = ProcessSessionHolder()
  }
}
