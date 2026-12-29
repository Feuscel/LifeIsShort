package dev.feuscel.lifeisshort

import android.view.View
import android.view.ViewGroup
import android.widget.CompoundButton
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TikTokControlsTest {
    @Test fun bulkButtonFollowsAndTogglesAllFourOptions() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val app = ScrollBlockerSettings.TargetApp.TIKTOK
        val enabled = ScrollBlockerSettings.isAppEnabled(context, app)
        val feeds = ScrollBlockerSettings.tikTokFeeds(context)
        val dm = ScrollBlockerSettings.blockTikTokDmVideos(context)
        try {
            ScrollBlockerSettings.setAppEnabled(context, app, true)
            ScrollBlockerSettings.setTikTokFeeds(context, TikTokFeed.entries.toSet())
            ScrollBlockerSettings.setBlockTikTokDmVideos(context, false)
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                scenario.onActivity { activity ->
                    val panel = activity.findViewById<ViewGroup>(R.id.tiktokOptionsContainer)
                    val button = panel.findViewById<View>(R.id.allTikTokButton)
                    val switches = listOf(R.id.forYouSwitch, R.id.followingSwitch,
                        R.id.friendsSwitch, R.id.tiktokDmSwitch).map {
                        panel.findViewById<CompoundButton>(it)
                    }
                    assertTrue(switches.all { panel.indexOfChild(it) in 0 until panel.indexOfChild(button) })
                    for (expected in listOf(true, false)) {
                        button.performClick()
                        assertTrue(switches.all { it.isChecked == expected })
                        assertEquals(expected, ScrollBlockerSettings.blockTikTokDmVideos(context))
                    }
                }
            }
        } finally {
            ScrollBlockerSettings.setTikTokFeeds(context, feeds)
            ScrollBlockerSettings.setBlockTikTokDmVideos(context, dm)
            ScrollBlockerSettings.setAppEnabled(context, app, enabled)
        }
    }
}
