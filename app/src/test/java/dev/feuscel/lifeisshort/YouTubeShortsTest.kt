package dev.feuscel.lifeisshort

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class YouTubeShortsTest {
    private val shorts = YouTubeShorts()
    private val player = "com.google.android.youtube:id/reel_watch_player"
    private val page = "com.google.android.youtube:id/reel_player_page_container"

    private fun visit(vararg ids: String, window: Int = 1) =
        shorts.shouldGoBack(window) { it in ids }

    @Test
    fun eitherViewerAnchorIsEnough() {
        assertTrue(visit(player))
        assertFalse(visit())
        assertTrue(visit(page))
    }

    @Test
    fun regularVideosShelvesAndUnrelatedPackagesStayOpen() {
        assertFalse(visit(
            "com.google.android.youtube:id/watch_player",
            "com.google.android.youtube:id/shorts_shelf",
            "com.google.android.youtube:id/reel_watch_player_thumbnail",
            "com.instagram.android:id/reel_watch_player"
        ))
    }

    @Test
    fun sendsBackOnlyOnceWhileViewerRemainsVisible() {
        assertTrue(visit(page, player))
        assertFalse(visit(player))
        assertFalse(visit(page))
        assertFalse(visit())
        assertTrue(visit(player))
    }

    @Test
    fun newWindowOrResetAllowsAnotherAttempt() {
        assertTrue(visit(player))
        assertTrue(visit(player, window = 2))
        shorts.reset()
        assertTrue(visit(player, window = 2))
    }
}
