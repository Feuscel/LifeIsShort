package dev.feuscel.lifeisshort

import androidx.lifecycle.ViewModel

/** A dismissal lasts for this foreground visit, including configuration changes. */
internal class AccessibilityReminder : ViewModel() {
    private var dismissed = false

    fun shouldShow(serviceEnabled: Boolean) = !serviceEnabled && !dismissed

    fun dismissForVisit() {
        dismissed = true
    }

    fun onStop(changingConfigurations: Boolean) {
        if (!changingConfigurations) dismissed = false
    }
}
