package dev.feuscel.lifeisshort

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AccessibilityReminderTest {
    private val reminder = AccessibilityReminder()

    @Test
    fun checksServiceOnEveryVisit() {
        assertTrue(reminder.shouldShow(serviceEnabled = false))
        reminder.onStop(changingConfigurations = false)
        assertFalse(reminder.shouldShow(serviceEnabled = true))
        reminder.onStop(changingConfigurations = false)
        assertTrue(reminder.shouldShow(serviceEnabled = false))
    }

    @Test
    fun dismissalSurvivesRotationUntilAppIsReopened() {
        reminder.dismissForVisit()
        assertFalse(reminder.shouldShow(serviceEnabled = false))
        reminder.onStop(changingConfigurations = true)
        assertFalse(reminder.shouldShow(serviceEnabled = false))
        reminder.onStop(changingConfigurations = false)
        assertTrue(reminder.shouldShow(serviceEnabled = false))
    }
}
