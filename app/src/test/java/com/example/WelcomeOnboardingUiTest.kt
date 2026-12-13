package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.preferences.OnboardingPreferences
import com.example.ui.screens.OnboardingPagerScreen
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
  fun welcomeTransitionsToThreeOnboardingSlidesWithGetStartedNextLetsGoAndMarksCompletion() {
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

    // Screen 1: Welcome to WicketX + Live Scores, Contests, Community + Get Started
    composeTestRule.onNodeWithTag("onboarding_pager_screen").assertIsDisplayed()
    composeTestRule.onNodeWithTag("onboarding_pagination_indicators").assertIsDisplayed()
    composeTestRule.onNodeWithTag("onboarding_indicator_0").assertIsDisplayed()
    composeTestRule.onNodeWithTag("onboarding_indicator_1").assertIsDisplayed()
    composeTestRule.onNodeWithTag("onboarding_indicator_2").assertIsDisplayed()

    composeTestRule.onNodeWithTag("onboarding_slide_01_title")
      .assertIsDisplayed()
      .assertTextEquals("Welcome to WicketX")
    composeTestRule.onNodeWithText("Live Scores").assertIsDisplayed()
    composeTestRule.onNodeWithText("Contests").assertIsDisplayed()
    composeTestRule.onNodeWithText("Community").assertIsDisplayed()
    composeTestRule.onNodeWithTag("onboarding_next_button")
      .assertIsDisplayed()
      .assertTextEquals("Get Started")
      .performClick()
    composeTestRule.waitForIdle()

    // Screen 2: Play Smart + no team names/schedules + Next
    composeTestRule.onNodeWithTag("onboarding_slide_02_title")
      .assertIsDisplayed()
      .assertTextEquals("Play Smart")
    composeTestRule.onNodeWithText("Live Score & Ball-by-Ball Updates").assertIsDisplayed()
    composeTestRule.onNodeWithText("Player Statistics & Performance").assertIsDisplayed()
    composeTestRule.onNodeWithText("Match Insights & Analytics").assertIsDisplayed()
    composeTestRule.onNodeWithText("TITANS XI").assertDoesNotExist()
    composeTestRule.onNodeWithText("ROYALS XI").assertDoesNotExist()
    composeTestRule.onNodeWithText("STRIKERS").assertDoesNotExist()
    composeTestRule.onNodeWithTag("onboarding_next_button")
      .assertIsDisplayed()
      .assertTextEquals("Next")
      .performClick()
    composeTestRule.waitForIdle()

    // Screen 3: Be a Part of WicketX Community + Exciting Rewards, Fantasy Leagues, Active Community + Let's Go
    composeTestRule.onNodeWithTag("onboarding_slide_03_title")
      .assertIsDisplayed()
      .assertTextEquals("Be a Part of WicketX Community")
    composeTestRule.onNodeWithText("Exciting Rewards").assertIsDisplayed()
    composeTestRule.onNodeWithText("Fantasy Leagues").assertIsDisplayed()
    composeTestRule.onNodeWithText("Active Community").assertIsDisplayed()
    composeTestRule.onNodeWithTag("onboarding_get_started_button")
      .assertIsDisplayed()
      .assertTextEquals("Let's Go")
      .performClick()
    composeTestRule.waitForIdle()

    assertTrue(completed)
    assertTrue(prefs.isOnboardingCompleted())
  }

  @Test
  fun paginationIndicatorJumpsBetweenSlidesAndSkipCompletesOnboarding() {
    var completed = false
    composeTestRule.setContent {
      WicketXTheme {
        OnboardingPagerScreen(
          initialPage = 0,
          reducedMotion = true,
          onComplete = { completed = true },
        )
      }
    }

    composeTestRule.onNodeWithTag("onboarding_indicator_2").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("onboarding_slide_03_title")
      .assertIsDisplayed()
      .assertTextEquals("Be a Part of WicketX Community")

    composeTestRule.onNodeWithTag("onboarding_skip_button").performClick()
    composeTestRule.waitForIdle()
    assertTrue(completed)
  }
}
