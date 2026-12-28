package dev.feuscel.lifeisshort

import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ScreenConsentTest {
    @Test
    fun dismissalSurvivesRecreationButNotAnotherVisit() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val previous = ScreenConsent.granted(context)
        try {
            ScreenConsent.set(context, false)
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                onView(withText(R.string.not_now)).perform(click())
                scenario.recreate()
                onView(withId(R.id.accessibilitySettingsButton)).check(matches(isDisplayed()))

                scenario.moveToState(Lifecycle.State.CREATED)
                scenario.moveToState(Lifecycle.State.RESUMED)
                onView(withText(R.string.not_now)).inRoot(isDialog()).check(matches(isDisplayed()))
                assertFalse(ScreenConsent.granted(context))
            }
        } finally {
            ScreenConsent.set(context, previous)
        }
    }

    @Test
    fun decliningAndWithdrawingLeaveProcessingDisabled() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val previous = ScreenConsent.granted(context)
        try {
            ScreenConsent.set(context, false)
            ActivityScenario.launch(MainActivity::class.java).use {
                onView(withId(R.id.reminderPrivacy)).perform(scrollTo(), click())
                onView(withText(R.string.guide_close)).perform(click())
                assertFalse(ScreenConsent.granted(context))
                onView(withText(R.string.not_now)).perform(click())
                assertFalse(ScreenConsent.granted(context))
                onView(withId(R.id.accessibilitySettingsButton)).perform(scrollTo(), click())
                onView(withText(R.string.not_now)).perform(click())
                assertFalse(ScreenConsent.granted(context))

                ScreenConsent.set(context, true)
                assertTrue(ScreenConsent.granted(context))
                onView(withId(R.id.privacyButton)).perform(scrollTo(), click())
                onView(withId(R.id.withdrawConsent))
                    .inRoot(isDialog())
                    .check(matches(withText(R.string.withdraw)))
                    .perform(scrollTo(), click())
                // Synchronize with the return to settings before reading consent off the UI thread.
                onView(withId(R.id.privacyButton)).check(matches(isDisplayed()))
                assertFalse("Withdrawal must revoke screen access", ScreenConsent.granted(context))
            }
        } finally {
            ScreenConsent.set(context, previous)
        }
    }
}
