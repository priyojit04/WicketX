package com.example

import android.content.Context
import android.os.Bundle
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.preferences.AppLaunchSessionManager
import com.example.data.preferences.LaunchDisposition
import com.example.ui.theme.WicketXTheme
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AppLaunchLifecycleTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private lateinit var context: Context

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    if (FirebaseApp.getApps(context).isEmpty()) {
      FirebaseApp.initializeApp(
        context,
        FirebaseOptions.Builder()
          .setApplicationId("1:987932603605:android:testwicketx")
          .setApiKey("AIzaSyTestWicketXKeyForRobolectric00000")
          .setProjectId("gen-lang-client-0097007008")
          .build(),
      )
    }
    context
      .getSharedPreferences(AppLaunchSessionManager.PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .clear()
      .commit()
    AppLaunchSessionManager.ProcessSessionState.isActive = false
  }

  @Test
  fun freshLaunchPlaysWelcomeAndThreeSlidesThenRestoresMainScreenOnBackgroundProcessRecreation() {
    val sessionManager = AppLaunchSessionManager(context)
    assertEquals(
      LaunchDisposition.FRESH_LAUNCH,
      sessionManager.resolveLaunchDisposition(hasSavedInstanceState = false),
    )

    val restorationTester = StateRestorationTester(composeTestRule)
    restorationTester.setContent {
      WicketXTheme {
        WicketXRootApp(
          initialShowIntro = true,
          sessionStore = sessionManager,
        )
      }
    }

    // 1. Fresh launch starts with Welcome Screen -> 3 Onboarding Slides -> Get Started -> Main App
    composeTestRule.onNodeWithTag("welcome_showcase_screen").assertIsDisplayed()
    composeTestRule.mainClock.advanceTimeBy(5500L)
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("onboarding_slide_01_title").assertIsDisplayed()
    composeTestRule.onNodeWithTag("onboarding_next_button").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("onboarding_slide_02_title").assertIsDisplayed()
    composeTestRule.onNodeWithTag("onboarding_next_button").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("onboarding_slide_03_title").assertIsDisplayed()
    composeTestRule.onNodeWithTag("onboarding_get_started_button").performClick()
    composeTestRule.waitForIdle()

    assertTrue(sessionManager.isSessionActiveInProcess())
    // Direct instant transition to Home without any loading screen or spinner delay
    composeTestRule.onNodeWithText("Loading WicketX Matchday...").assertDoesNotExist()
    composeTestRule.onNodeWithTag("home_feed_list").assertIsDisplayed()
    composeTestRule.onNodeWithTag("nav_matches").assertIsDisplayed()

    // 2. Navigate to News tab, open an editorial article overlay, and verify overlay survives recreation
    composeTestRule.onNodeWithTag("nav_news").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("news_card_melbourne_pitch_report").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("article_back_button").assertIsDisplayed()

    // 3. Simulate app backgrounding + OS process recreation via savedInstanceState
    restorationTester.emulateSavedInstanceStateRestore()
    composeTestRule.waitForIdle()

    // Must immediately restore NewsReader screen without showing Welcome or Onboarding again
    composeTestRule.onNodeWithTag("article_back_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("welcome_showcase_screen").assertDoesNotExist()
    composeTestRule.onNodeWithTag("onboarding_pager_screen").assertDoesNotExist()
  }

  @Test
  fun activityLifecycleDistinguishesBackgroundResumeConfigChangeAndExplicitExit() {
    val sessionManager = AppLaunchSessionManager(context)

    // Fresh start of MainActivity
    val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
    assertFalse(sessionManager.isSessionActiveInProcess())

    // Simulate user completing onboarding
    sessionManager.markSessionStarted()
    assertTrue(sessionManager.isSessionActiveInProcess())

    // 1. Minimize / background (pause -> stop -> saveInstanceState) and resume
    val savedState = Bundle()
    controller.pause().stop().saveInstanceState(savedState)
    assertTrue(sessionManager.isSessionActiveInProcess())
    assertFalse(sessionManager.wasExplicitlyExited())

    controller.restart().start().resume()
    assertTrue(sessionManager.isSessionActiveInProcess())

    // 2. Configuration change (recreate) must NOT clear session
    controller.recreate()
    assertTrue(sessionManager.isSessionActiveInProcess())
    assertFalse(sessionManager.wasExplicitlyExited())

    // 3. Explicit exit (finish -> destroy) clears launch session flag
    controller.get().finish()
    controller.pause().stop().destroy()

    assertFalse(sessionManager.isSessionActiveInProcess())
    assertTrue(sessionManager.wasExplicitlyExited())
    assertEquals(
      LaunchDisposition.FRESH_LAUNCH,
      sessionManager.resolveLaunchDisposition(hasSavedInstanceState = false),
    )

    // 4. Subsequent fresh launch resets explicit-exit marker and starts fresh again
    Robolectric.buildActivity(MainActivity::class.java).setup()
    assertFalse(sessionManager.isSessionActiveInProcess())
    assertFalse(sessionManager.wasExplicitlyExited())
  }

  @Test
  fun skippingOnboardingOpensHomeDirectlyWithZeroLoadingSpinnerOrBlankScreen() {
    val sessionManager = AppLaunchSessionManager(context)
    composeTestRule.setContent {
      WicketXTheme {
        WicketXRootApp(
          initialShowIntro = true,
          sessionStore = sessionManager,
        )
      }
    }

    composeTestRule.mainClock.advanceTimeBy(5500L)
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("onboarding_skip_button").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithText("Loading WicketX Matchday...").assertDoesNotExist()
    composeTestRule.onNodeWithTag("onboarding_pager_screen").assertDoesNotExist()
    composeTestRule.onNodeWithTag("home_feed_list").assertIsDisplayed()
  }
}
