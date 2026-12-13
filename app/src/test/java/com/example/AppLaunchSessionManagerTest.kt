package com.example

import android.content.SharedPreferences
import com.example.data.preferences.AppLaunchSessionManager
import com.example.data.preferences.LaunchDisposition
import com.example.data.preferences.OnboardingPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLaunchSessionManagerTest {

  @Test
  fun coldLaunchStartsFreshSequence() {
    val prefs = InMemorySharedPreferences()
    val holder = AppLaunchSessionManager.ProcessSessionHolder()
    val manager = AppLaunchSessionManager(prefs, holder)

    assertEquals(LaunchDisposition.FRESH_LAUNCH, manager.resolveLaunchDisposition(hasSavedInstanceState = false))
    assertFalse(manager.isSessionActiveInProcess())
  }

  @Test
  fun backgroundAndResumeWithinSameProcessRestoresWithoutOnboarding() {
    val prefs = InMemorySharedPreferences()
    val holder = AppLaunchSessionManager.ProcessSessionHolder()
    val manager = AppLaunchSessionManager(prefs, holder)

    manager.beginFreshLaunch()
    manager.markSessionStarted()

    assertTrue(manager.isSessionActiveInProcess())
    assertFalse(manager.wasExplicitlyExited())
    assertEquals(LaunchDisposition.RESTORE_EXISTING_SESSION, manager.resolveLaunchDisposition(hasSavedInstanceState = false))
    assertEquals(LaunchDisposition.RESTORE_EXISTING_SESSION, manager.resolveLaunchDisposition(hasSavedInstanceState = true))
  }

  @Test
  fun osProcessDeathWhileBackgroundedRestoresSessionFromSavedInstanceState() {
    val prefs = InMemorySharedPreferences()
    val initialProcess = AppLaunchSessionManager.ProcessSessionHolder()
    val initialManager = AppLaunchSessionManager(prefs, initialProcess)
    initialManager.beginFreshLaunch()
    initialManager.markSessionStarted()

    // OS kills backgrounded process -> new process holder starts with isActive = false,
    // while Android supplies a non-null savedInstanceState bundle when returning from Recents.
    val recreatedProcess = AppLaunchSessionManager.ProcessSessionHolder()
    val recreatedManager = AppLaunchSessionManager(prefs, recreatedProcess)

    assertEquals(
      LaunchDisposition.RESTORE_EXISTING_SESSION,
      recreatedManager.resolveLaunchDisposition(hasSavedInstanceState = true),
    )
    recreatedManager.restoreActiveSession()
    assertTrue(recreatedManager.isSessionActiveInProcess())
  }

  @Test
  fun explicitExitClearsSessionForNextLaunchWhilePreservingAppData() {
    val sessionPrefs = InMemorySharedPreferences()
    val onboardingPrefsStore = InMemorySharedPreferences()
    val onboardingPrefs = OnboardingPreferences(onboardingPrefsStore)
    val holder = AppLaunchSessionManager.ProcessSessionHolder()
    val manager = AppLaunchSessionManager(sessionPrefs, holder)

    onboardingPrefs.markOnboardingCompleted()
    manager.beginFreshLaunch()
    manager.markSessionStarted()

    // User explicitly closes the app (e.g., Back from root Home)
    manager.clearSessionOnExit()

    assertFalse(manager.isSessionActiveInProcess())
    assertTrue(manager.wasExplicitlyExited())
    // User/app preferences remain untouched
    assertTrue(onboardingPrefs.isOnboardingCompleted())

    // Next launch (even in the same cached process) must start fresh
    assertEquals(LaunchDisposition.FRESH_LAUNCH, manager.resolveLaunchDisposition(hasSavedInstanceState = false))
  }

  @Test
  fun swipeAwayOrForceStopStartsFreshOnNextLauncherOpen() {
    val prefs = InMemorySharedPreferences()
    val firstProcess = AppLaunchSessionManager.ProcessSessionHolder()
    val firstManager = AppLaunchSessionManager(prefs, firstProcess)
    firstManager.beginFreshLaunch()
    firstManager.markSessionStarted()

    // Task removed / force-stopped -> process terminated and launcher starts with savedInstanceState == null
    val newProcess = AppLaunchSessionManager.ProcessSessionHolder()
    val nextLaunchManager = AppLaunchSessionManager(prefs, newProcess)

    assertEquals(LaunchDisposition.FRESH_LAUNCH, nextLaunchManager.resolveLaunchDisposition(hasSavedInstanceState = false))
  }

  private class InMemorySharedPreferences : SharedPreferences {
    private val map = mutableMapOf<String, Any?>()

    override fun getAll(): MutableMap<String, *> = map.toMutableMap()
    override fun getString(key: String?, defValue: String?): String? = (map[key] as? String) ?: defValue
    @Suppress("UNCHECKED_CAST")
    override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? =
      (map[key] as? MutableSet<String>) ?: defValues
    override fun getInt(key: String?, defValue: Int): Int = (map[key] as? Int) ?: defValue
    override fun getLong(key: String?, defValue: Long): Long = (map[key] as? Long) ?: defValue
    override fun getFloat(key: String?, defValue: Float): Float = (map[key] as? Float) ?: defValue
    override fun getBoolean(key: String?, defValue: Boolean): Boolean = (map[key] as? Boolean) ?: defValue
    override fun contains(key: String?): Boolean = map.containsKey(key)
    override fun edit(): SharedPreferences.Editor = Editor()
    override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}
    override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}

    private inner class Editor : SharedPreferences.Editor {
      private val pending = mutableMapOf<String, Any?>()
      private var clearRequested = false
      override fun putString(key: String?, value: String?): SharedPreferences.Editor = apply { if (key != null) pending[key] = value }
      override fun putStringSet(key: String?, values: MutableSet<String>?): SharedPreferences.Editor = apply { if (key != null) pending[key] = values?.toMutableSet() }
      override fun putInt(key: String?, value: Int): SharedPreferences.Editor = apply { if (key != null) pending[key] = value }
      override fun putLong(key: String?, value: Long): SharedPreferences.Editor = apply { if (key != null) pending[key] = value }
      override fun putFloat(key: String?, value: Float): SharedPreferences.Editor = apply { if (key != null) pending[key] = value }
      override fun putBoolean(key: String?, value: Boolean): SharedPreferences.Editor = apply { if (key != null) pending[key] = value }
      override fun remove(key: String?): SharedPreferences.Editor = apply { if (key != null) pending[key] = null }
      override fun clear(): SharedPreferences.Editor = apply { clearRequested = true }
      override fun commit(): Boolean {
        apply()
        return true
      }
      override fun apply() {
        if (clearRequested) map.clear()
        for ((k, v) in pending) {
          if (v == null) map.remove(k) else map[k] = v
        }
      }
    }
  }
}
