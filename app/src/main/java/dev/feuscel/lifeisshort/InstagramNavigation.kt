package dev.feuscel.lifeisshort

internal enum class Redirect { NONE, HOME, BACK }

/** One instance per active Instagram session. Only retry Home while Reels is selected. */
internal class InstagramNavigation {
    private var origin = ScreenContext.UNKNOWN
    private var backPending = false
    private var lastHomeAttempt: Long? = null

    /**
     * Consume one observation in event order. [context] describes the current UI,
     * which may differ from the screen that opened the viewer. Pass monotonic uptime
     * in milliseconds as [now] so repeated events cannot trigger rapid Home taps.
     */
    fun decide(
        configuration: BlockingConfiguration,
        context: ScreenContext,
        viewer: Boolean,
        windowChanged: Boolean,
        now: Long
    ): Redirect {
        if (!configuration.enabled || configuration.blockedSources.isEmpty()) {
            reset()
            return Redirect.NONE
        }
        if (context == ScreenContext.REELS_TAB) {
            origin = context
            if (!viewer) backPending = false
            if (!configuration.blocksSource(ScrollBlockerSettings.Source.REELS_TAB)) {
                lastHomeAttempt = null
                return Redirect.NONE
            }
            if (backPending) return Redirect.NONE
            val previous = lastHomeAttempt
            if (previous != null && now - previous < HOME_RETRY_MS) return Redirect.NONE
            lastHomeAttempt = now
            return Redirect.HOME
        }

        lastHomeAttempt = null
        if (!viewer) {
            backPending = false
            if (context != ScreenContext.UNKNOWN || windowChanged) origin = context
            return Redirect.NONE
        }

        // A viewer may show the underlying navigation bar after opening from a DM.
        if (origin == ScreenContext.UNKNOWN && context != ScreenContext.UNKNOWN) origin = context
        if (backPending || !configuration.blocksViewer(origin)) return Redirect.NONE
        backPending = true
        return Redirect.BACK
    }

    /** A missing Home button is safe to fall back from only with a confirmed viewer. */
    fun homeUnavailable(viewer: Boolean): Redirect {
        if (!viewer || backPending) return Redirect.NONE
        backPending = true
        return Redirect.BACK
    }

    fun backRejected() {
        backPending = false
    }

    fun reset() {
        origin = ScreenContext.UNKNOWN
        lastHomeAttempt = null
        backPending = false
    }

    private companion object {
        const val HOME_RETRY_MS = 500L
    }
}
