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

    @Test fun resetCancelsPendingBack() {
        chat(true)
        dm.reset()
        assertFalse(viewer(350))
    }
}
