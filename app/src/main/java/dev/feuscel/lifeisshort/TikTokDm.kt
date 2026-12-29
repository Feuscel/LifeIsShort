package dev.feuscel.lifeisshort

/** Retain only a short-lived navigation transition, never conversation data. */
internal class TikTokDm {
    companion object {
        private val chatActivities = setOf("ChatRoomActivity", "IMChatRoomActivity", "ChatRoomActivityV2")
        private val videoActivities = setOf("DetailActivity", "VideoDetailActivity", "AwemeDetailActivity")
    }

    private var inChat = false
    private var leftAt: Long? = null
    private var openingAt: Long? = null
    private var detail = false

    val hasChatOrigin get() = inChat || leftAt != null

    fun awaitingViewer(now: Long): Boolean {
        val opened = openingAt ?: return false
        return now - opened in 0L..2500L && (inChat || leftAt != null)
    }

    fun reset() {
        inChat = false
        leftAt = null
        openingAt = null
        detail = false
    }

    fun shouldReturn(
        now: Long, chat: Boolean, click: Boolean, activity: String?,
        video: Boolean, actionRail: Boolean, playbackControl: Boolean = false,
        fullScreenPager: Boolean = false, sharedViewer: Boolean = false
    ): Boolean {
        val detailOpened = activity in videoActivities
        val chatOpened = activity in chatActivities
        if (activity != null && !detailOpened && !chatOpened && !sharedViewer) {
            reset()
            if (!chat) return false
        }
        if (!sharedViewer && (chatOpened || (chat && !detailOpened))) {
            if (chatOpened || !inChat) openingAt = null
            inChat = true
            leftAt = null
            if (click) openingAt = now
            detail = false
            return false
        }
        // The user may spend several minutes reading the thread before tapping.
        // Start the transition timeout when the conversation disappears.
        if (inChat) {
            leftAt = now
            inChat = false
        }
        val left = leftAt ?: return false
        if (now - left !in 0L..2500L) {
            reset()
            return false
        }
        // Some viewers expose only a reply/reaction bar, header and action column.
        // This complete layout after a chat is sufficient even if Android coalesces the tap.
        if (sharedViewer) {
            reset()
            return true
        }
        // Click delivery can lag behind the screen transition.
        if (click || detailOpened) openingAt = now
        if (detailOpened) detail = true
        val opened = openingAt ?: return false
        // A DM viewer may expose a reply box and a seek bar but hide the video surface.
        val viewer = (actionRail && (video || detail || playbackControl || fullScreenPager)) ||
            (detail && (video || playbackControl))
        if (now - opened !in 0L..2500L || !viewer) return false
        reset()
        return true
    }
}
