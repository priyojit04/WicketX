package com.example

import android.content.SharedPreferences
import com.example.data.preferences.OnboardingPreferences
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingPreferencesTest {

  @Test
  fun firstLaunchShowsWelcomeAndOnboarding() {
    val backingStore = InMemorySharedPreferences()
    val prefs = OnboardingPreferences(backingStore)

    assertFalse(prefs.isOnboardingCompleted())
  }

  @Test
  fun completingOnboardingPersistsForReturningLaunches() {
    val backingStore = InMemorySharedPreferences()
    val firstLaunchPrefs = OnboardingPreferences(backingStore)

    assertFalse(firstLaunchPrefs.isOnboardingCompleted())
    firstLaunchPrefs.markOnboardingCompleted()
    assertTrue(firstLaunchPrefs.isOnboardingCompleted())

    // Simulate a fresh app launch reading from the same persistent storage
    val returningLaunchPrefs = OnboardingPreferences(backingStore)
    assertTrue(returningLaunchPrefs.isOnboardingCompleted())
  }

  @Test
  fun resettingOnboardingRestoresFirstLaunchState() {
    val backingStore = InMemorySharedPreferences()
    val prefs = OnboardingPreferences(backingStore)

    prefs.markOnboardingCompleted()
    assertTrue(prefs.isOnboardingCompleted())

    prefs.resetOnboarding()
    assertFalse(prefs.isOnboardingCompleted())
  }

  private class InMemorySharedPreferences : SharedPreferences {
    private val map = mutableMapOf<String, Any?>()
    private val listeners = mutableSetOf<SharedPreferences.OnSharedPreferenceChangeListener>()

    override fun getAll(): MutableMap<String, *> = map.toMutableMap()

    override fun getString(key: String?, defValue: String?): String? =
      (map[key] as? String) ?: defValue

    @Suppress("UNCHECKED_CAST")
    override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? =
      (map[key] as? MutableSet<String>) ?: defValues

    override fun getInt(key: String?, defValue: Int): Int =
      (map[key] as? Int) ?: defValue

    override fun getLong(key: String?, defValue: Long): Long =
      (map[key] as? Long) ?: defValue

    override fun getFloat(key: String?, defValue: Float): Float =
      (map[key] as? Float) ?: defValue

    override fun getBoolean(key: String?, defValue: Boolean): Boolean =
      (map[key] as? Boolean) ?: defValue

    override fun contains(key: String?): Boolean = map.containsKey(key)

    override fun edit(): SharedPreferences.Editor = Editor()

    override fun registerOnSharedPreferenceChangeListener(
      listener: SharedPreferences.OnSharedPreferenceChangeListener?,
    ) {
      if (listener != null) listeners.add(listener)
    }

    override fun unregisterOnSharedPreferenceChangeListener(
      listener: SharedPreferences.OnSharedPreferenceChangeListener?,
    ) {
      if (listener != null) listeners.remove(listener)
    }

    private inner class Editor : SharedPreferences.Editor {
      private val pending = mutableMapOf<String, Any?>()
      private var clearRequested = false

      override fun putString(key: String?, value: String?): SharedPreferences.Editor = apply {
        if (key != null) pending[key] = value
      }

      override fun putStringSet(key: String?, values: MutableSet<String>?): SharedPreferences.Editor =
        apply {
          if (key != null) pending[key] = values?.toMutableSet()
        }

      override fun putInt(key: String?, value: Int): SharedPreferences.Editor = apply {
        if (key != null) pending[key] = value
      }

      override fun putLong(key: String?, value: Long): SharedPreferences.Editor = apply {
        if (key != null) pending[key] = value
      }

      override fun putFloat(key: String?, value: Float): SharedPreferences.Editor = apply {
        if (key != null) pending[key] = value
      }

      override fun putBoolean(key: String?, value: Boolean): SharedPreferences.Editor = apply {
        if (key != null) pending[key] = value
      }

      override fun remove(key: String?): SharedPreferences.Editor = apply {
        if (key != null) pending[key] = null
      }

      override fun clear(): SharedPreferences.Editor = apply { clearRequested = true }

      override fun commit(): Boolean {
        applyChanges()
        return true
      }

      override fun apply() {
        applyChanges()
      }

      private fun applyChanges() {
        val changedKeys = mutableListOf<String>()
        if (clearRequested) {
          changedKeys.addAll(map.keys)
          map.clear()
        }
        for ((k, v) in pending) {
          if (v == null) {
            map.remove(k)
          } else {
            map[k] = v
          }
          changedKeys.add(k)
        }
        changedKeys.distinct().forEach { key ->
          listeners.forEach { it.onSharedPreferenceChanged(this@InMemorySharedPreferences, key) }
        }
      }
    }
  }
}
