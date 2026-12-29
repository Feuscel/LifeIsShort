package dev.feuscel.lifeisshort

/** Retain only a short-lived navigation transition, never conversation data. */
internal class TikTokDm {
    private var inChat = false
    private var leftAt: Long? = null
    private var openingAt: Long? = null
    private var detail = false

    fun reset() {
        inChat = false
        leftAt = null
        openingAt = null
        detail = false
    }

    fun shouldReturn(
        now: Long, chat: Boolean, click: Boolean, activity: String?,
        video: Boolean, actionRail: Boolean
    ): Boolean {
        val detailOpened = activity == "DetailActivity" || activity == "VideoDetailActivity"
        if (activity != null && !detailOpened) reset()
        if (chat && !detailOpened) {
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
        // Click delivery can lag behind the screen transition.
        if (click || detailOpened) openingAt = now
        if (detailOpened) detail = true
        val opened = openingAt ?: return false
        if (now - opened !in 0L..2500L || !actionRail || (!video && !detail)) return false
        reset()
        return true
    }
}
