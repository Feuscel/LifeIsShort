package dev.feuscel.lifeisshort

import org.junit.Assert.*
import org.junit.Test

class TikTokDmTest {
    private val dm = TikTokDm()
    private fun chat(click: Boolean = false) =
        dm.shouldReturn(100, true, click, null, false, false)
    private fun viewer(now: Long, activity: String? = null) =
        dm.shouldReturn(now, false, false, activity, true, true)

    @Test fun oneBackForEachChatVideo() {
        assertFalse(chat(true))
        assertTrue(viewer(600))
        assertFalse(viewer(800))
        assertFalse(viewer(900, "DetailActivity"))
    }

    @Test fun idleConversationCanStillOpenAVideo() {
        assertFalse(chat())
        assertTrue(viewer(90000, "DetailActivity"))
    }

    @Test fun delayedViewerControls() {
        assertFalse(chat())
        assertFalse(dm.shouldReturn(300, false, false, "DetailActivity", false, false))
        assertTrue(dm.shouldReturn(600, false, false, null, false, true))
    }

    @Test fun profileLinksAndUnrelatedVideosStayOpen() {
        assertFalse(viewer(0, "DetailActivity"))
        assertFalse(chat(true))
        assertFalse(viewer(500, "UserProfileActivity"))
        assertFalse(viewer(800, "DetailActivity"))
    }

    @Test fun requireRecentTransitionAndVideoEvidence() {
        assertFalse(chat())
        assertFalse(viewer(200))
        assertFalse(chat(true))
        assertFalse(dm.shouldReturn(300, false, false, null, false, true))
        assertFalse(viewer(3000))
        assertFalse(viewer(5000, "DetailActivity"))
    }

    @Test fun replyViewerCanExposeOnlySeekBarAndActions() {
        chat(true)
        assertTrue(dm.shouldReturn(350, false, false, null, false, true, playbackControl = true))
        assertFalse(dm.shouldReturn(500, false, true, null, false, true, playbackControl = true))
    }

    @Test fun chatActivityWorksWithoutAnExposedEditor() {
        assertFalse(dm.shouldReturn(100, false, false, "ChatRoomActivity", false, false))
        assertTrue(dm.shouldReturn(400, false, false, "AwemeDetailActivity", true, false))
    }

    @Test fun ordinaryAudioControlAndUnknownActivityStayOpen() {
        chat(true)
        assertFalse(dm.shouldReturn(350, false, false, null, false, false, playbackControl = true))
        assertFalse(dm.shouldReturn(450, false, false, "PhotoActivity", true, true))
        assertFalse(viewer(500))
    }

    @Test fun delayedPagerWithActionsAfterChatTapReturnsOnlyOnce() {
        chat(true)
        assertTrue(dm.awaitingViewer(400))
        assertFalse(dm.shouldReturn(400, false, false, null, false, false, fullScreenPager = true))
        assertTrue(dm.shouldReturn(1050, false, false, null, false, true, fullScreenPager = true))
        assertFalse(dm.awaitingViewer(1100))
        assertFalse(dm.shouldReturn(1150, false, false, null, false, true, fullScreenPager = true))
    }

    @Test fun ordinaryListAndStaleOrUnrelatedTapsCannotDismissTheViewer() {
        chat()
        assertFalse(dm.awaitingViewer(200))
        assertFalse(dm.shouldReturn(250, false, false, null, false, true, fullScreenPager = true))
        dm.reset()
        chat(true)
        assertFalse(dm.shouldReturn(350, true, false, null, false, false))
        assertFalse(dm.awaitingViewer(3000))
        assertFalse(dm.shouldReturn(3000, false, false, null, false, true, fullScreenPager = true))
    }

    @Test fun navigationCancelsRechecks() {
        chat(true)
        dm.reset()
        assertFalse(dm.awaitingViewer(400))
        assertFalse(dm.shouldReturn(400, false, false, null, false, true, fullScreenPager = true))
    }

    @Test fun replyLayoutAfterConversationNeedsNoExposedPlayer() {
        fun overlay(now: Long) =
            dm.shouldReturn(now, false, false, null, false, false, sharedViewer = true)
        assertFalse(overlay(10))
        chat(true)
        assertTrue(overlay(400))
        assertFalse(overlay(700))
        chat()
        assertTrue(overlay(800))
    }

    @Test fun sharedViewerRequiresThreeIndependentRegionsAtDifferentScales() {
        for (scale in listOf(1, 2, 3)) {
            val layout = TikTokDmLayout(575 * scale, 1280 * scale)
            fun control(x: Int, y: Int, width: Int = 40) =
                layout.observe(x * scale, y * scale, width * scale, 44 * scale)
            control(28, 130)
            control(535, 130)
            control(173, 1220, 310)
            control(365, 1220)
            control(370, 1222)
            assertFalse(layout.replyBar)
            control(430, 1220)
            assertTrue(layout.replyBar)
            assertFalse(layout.sharedViewer)
            control(535, 820)
            control(537, 822)
            control(535, 902)
            assertFalse(layout.sharedViewer)
            control(535, 980)
            assertTrue(layout.sharedViewer)
        }
    }

    @Test fun resetCancelsPendingBack() {
        chat(true)
        dm.reset()
        assertFalse(viewer(350))
    }
}
