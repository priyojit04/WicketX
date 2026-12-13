package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.preferences.OnboardingPreferences
import com.example.ui.screens.WelcomeAndOnboardingFlow
import com.example.ui.theme.WicketXTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WelcomeOnboardingUiTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun welcomeTransitionsToThreeOnboardingSlidesAndMarksCompletion() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = OnboardingPreferences(context)
    prefs.resetOnboarding()
    assertFalse(prefs.isOnboardingCompleted())

    var completed = false
    composeTestRule.setContent {
      WicketXTheme {
        WelcomeAndOnboardingFlow(
          onComplete = {
            prefs.markOnboardingCompleted()
            completed = true
          },
        )
      }
    }

    // Welcome screen is visible and tagline renders cleanly
    composeTestRule.onNodeWithTag("welcome_showcase_screen").assertIsDisplayed()
    composeTestRule.onNodeWithTag("welcome_tagline_text").assertIsDisplayed()

    // Advance past Welcome animation sequence into Onboarding Slide 1
    composeTestRule.mainClock.advanceTimeBy(5500L)
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("onboarding_pager_screen").assertIsDisplayed()
    composeTestRule.onNodeWithTag("onboarding_slide_01_title").assertIsDisplayed()
    composeTestRule.onNodeWithTag("onboarding_next_button").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("onboarding_slide_02_title").assertIsDisplayed()
    composeTestRule.onNodeWithTag("onboarding_next_button").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("onboarding_slide_03_title").assertIsDisplayed()
    composeTestRule.onNodeWithTag("onboarding_get_started_button").performClick()
    composeTestRule.waitForIdle()

    assertTrue(completed)
    assertTrue(prefs.isOnboardingCompleted())
  }
}
