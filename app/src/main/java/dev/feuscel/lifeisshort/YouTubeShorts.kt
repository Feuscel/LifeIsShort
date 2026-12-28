package dev.feuscel.lifeisshort

/** Only full viewer anchors qualify. Feed shelves and tab labels are intentionally ignored. */
internal class YouTubeShorts {
    private var dismissedWindow: Int? = null

    fun shouldGoBack(windowId: Int, visible: (String) -> Boolean): Boolean {
        if (viewerIds.none(visible)) {
            reset()
            return false
        }
        if (dismissedWindow == windowId) return false
        dismissedWindow = windowId
        return true
    }

    fun reset() {
        dismissedWindow = null
    }

    private companion object {
        val viewerIds = listOf("reel_watch_player", "reel_player_page_container").map {
            ScrollBlockerSettings.TargetApp.YOUTUBE.packageName + ":id/" + it
        }
    }
}
