package com.example.data.preferences

import android.content.Context
import android.content.SharedPreferences

interface OnboardingStorage {
  fun isOnboardingCompleted(): Boolean
  fun markOnboardingCompleted()
  fun resetOnboarding()
}

class OnboardingPreferences(
  private val prefs: SharedPreferences,
) : OnboardingStorage {

  constructor(context: Context) : this(
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
  )

  override fun isOnboardingCompleted(): Boolean =
    prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false)

  override fun markOnboardingCompleted() {
    prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, true).commit()
  }

  override fun resetOnboarding() {
    prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, false).commit()
  }

  companion object {
    const val PREFS_NAME = "wicketx_onboarding_prefs"
    const val KEY_ONBOARDING_COMPLETED = "onboarding_v4_completed"
  }
}
