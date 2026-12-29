package dev.feuscel.lifeisshort

import android.view.ViewTreeObserver
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.RootMatchers.withDecorView
import androidx.test.espresso.matcher.ViewMatchers.hasDescendant
import androidx.test.espresso.matcher.ViewMatchers.isCompletelyDisplayed
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ScreenConsentTest {
    // The policy can open above the reminder. Pick the intended dialog even during
    // window transitions, when Espresso can otherwise select the underlying activity.
    private fun reminderDismissButton() = onView(withText(R.string.not_now))
        .inRoot(withDecorView(hasDescendant(withId(R.id.reminderPrivacy))))

    private fun settingsButton(id: Int) = onView(withId(id))
        .inRoot(withDecorView(hasDescendant(withId(R.id.main))))

    @Test
    fun dismissalSurvivesRecreationButNotAnotherVisit() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val previous = ScreenConsent.granted(context)
        try {
            ScreenConsent.set(context, false)
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                reminderDismissButton().perform(click())
                scenario.recreate()
                settingsButton(R.id.accessibilitySettingsButton).check(matches(isDisplayed()))

                scenario.moveToState(Lifecycle.State.CREATED)
                scenario.moveToState(Lifecycle.State.RESUMED)
                reminderDismissButton().check(matches(isDisplayed()))
                assertFalse(ScreenConsent.granted(context))
            }
        } finally {
            ScreenConsent.set(context, previous)
        }
    }

    @Test
    fun readingPolicyAndDecliningLeaveProcessingDisabled() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val previous = ScreenConsent.granted(context)
        try {
            ScreenConsent.set(context, false)
            ActivityScenario.launch(MainActivity::class.java).use {
                onView(withId(R.id.reminderPrivacy)).inRoot(isDialog()).perform(scrollTo(), click())
                val info = context.packageManager.getPackageInfo(context.packageName, 0)
                val code = androidx.core.content.pm.PackageInfoCompat.getLongVersionCode(info)
                onView(withId(R.id.installedVersion))
                    .inRoot(withDecorView(hasDescendant(withId(R.id.policyText))))
                    .check(matches(withText(context.getString(R.string.installed_version, info.versionName, code))))
                onView(withText(R.string.guide_close))
                    .inRoot(withDecorView(hasDescendant(withId(R.id.policyText))))
                    .perform(click())
                reminderDismissButton().check(matches(isDisplayed()))
                assertFalse(ScreenConsent.granted(context))
                reminderDismissButton().perform(click())
                settingsButton(R.id.accessibilitySettingsButton).check(matches(isDisplayed()))
                assertFalse(ScreenConsent.granted(context))
                settingsButton(R.id.accessibilitySettingsButton).perform(scrollTo(), click())
                reminderDismissButton().perform(click())
                settingsButton(R.id.accessibilitySettingsButton).check(matches(isDisplayed()))
                assertFalse(ScreenConsent.granted(context))
            }
        } finally {
            ScreenConsent.set(context, previous)
        }
    }

    @Test
    fun withdrawingFromSettingsRevokesConsent() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val previous = ScreenConsent.granted(context)
        try {
            ScreenConsent.set(context, true)
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                // Only an unbound service shows setup when consent is already granted.
                var needsSetup = false
                scenario.onActivity { needsSetup = it.findViewById<android.view.View>(R.id.setupGuideButton).isShown }
                if (needsSetup) reminderDismissButton().perform(click())
                assertTrue(ScreenConsent.granted(context))
                settingsButton(R.id.privacyButton).perform(scrollTo(), click())
                val withdraw = onView(withId(R.id.withdrawConsent))
                    .inRoot(withDecorView(hasDescendant(withId(R.id.policyText))))
                withdraw.check(matches(withText(R.string.withdraw)))
                    .check(matches(isCompletelyDisplayed()))

                // Watch the actual activity window while the policy dialog is dismissed.
                val focused = CountDownLatch(1)
                val listener = ViewTreeObserver.OnWindowFocusChangeListener { hasFocus ->
                    if (hasFocus) focused.countDown()
                }
                scenario.onActivity {
                    it.window.decorView.viewTreeObserver.addOnWindowFocusChangeListener(listener)
                }
                try {
                    withdraw.perform(click())
                    // A ScrollView can defer a tap beyond an idle main queue.
                    // Wait for dismissal after the single tap before sampling consent.
                    scenario.onActivity { if (it.hasWindowFocus()) focused.countDown() }
                    val dismissed = focused.await(10, TimeUnit.SECONDS)
                    assertFalse("Withdrawal must revoke screen access", ScreenConsent.granted(context))
                    assertTrue("Settings must regain focus", dismissed)
                    settingsButton(R.id.privacyButton).check(matches(isDisplayed()))
                } finally {
                    scenario.onActivity {
                        it.window.decorView.viewTreeObserver.removeOnWindowFocusChangeListener(listener)
                    }
                }
            }
        } finally {
            ScreenConsent.set(context, previous)
        }
    }
}
