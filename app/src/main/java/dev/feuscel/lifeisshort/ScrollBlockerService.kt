package dev.feuscel.lifeisshort

import android.accessibilityservice.AccessibilityService
import android.content.pm.ApplicationInfo
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import dev.feuscel.lifeisshort.ScrollBlockerSettings.TargetApp

/** Routes supported foreground events to the enabled app only. */
class ScrollBlockerService : AccessibilityService() {

    private val navigation = InstagramNavigation()
    private val shorts = YouTubeShorts()
    private val tikTok = TikTokNavigation()
    private val dm = TikTokDm()
    private var dmPackage: String? = null
    private var lastSourceDiagnosticAt = 0L
    private var lastSourceDiagnosticContext = ScreenContext.UNKNOWN

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        if (!ScreenConsent.granted(this)) {
            onInterrupt()
            return
        }

        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED,
            AccessibilityEvent.TYPE_VIEW_SELECTED,
            AccessibilityEvent.TYPE_VIEW_CLICKED -> Unit
            else -> return
        }

        val packageName = event.packageName?.toString()
        if (packageName != dmPackage) dm.reset()
        val app = TargetApp.fromPackage(packageName)
        val windowChanged = event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
        if (windowChanged) {
            if (app != TargetApp.INSTAGRAM) navigation.reset()
            if (app != TargetApp.YOUTUBE) shorts.reset()
            if (app != TargetApp.TIKTOK) tikTok.reset()
        }
        if (app == null) return
        if (!ScrollBlockerSettings.isAppEnabled(this, app)) {
            reset(app)
            return
        }

        // Obtaining an active window can require a cross-process call. Skip it
        // entirely when the user has left the master switch on but cleared all feeds.
        when (app) {
            TargetApp.INSTAGRAM -> {
                val config = ScrollBlockerSettings.blockingConfiguration(this, app)
                if (!config.enabled || config.blockedSources.isEmpty()) return navigation.reset()
                withActiveRoot(app, packageName) { handleInstagram(it, windowChanged, config) }
            }
            TargetApp.TIKTOK -> {
                val blocked = ScrollBlockerSettings.tikTokFeeds(this)
                val blockDm = ScrollBlockerSettings.blockTikTokDmVideos(this)
                val debugDm = blockDm && applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
                if (!blockDm) dm.reset()
                if (blocked.isEmpty() && !blockDm) return reset(app)
                withActiveRoot(app, packageName) { root ->
                    var hasBar = false
                    TikTokWindow(root).inspect { screen, profile ->
                        hasBar = true
                        if (debugDm) TikTokDmTrace.add("N")
                        dm.reset()
                        if (blocked.isNotEmpty()) handleTikTok(root, blocked, screen, profile)
                    }
                    if (blockDm && !hasBar) {
                        dmPackage = packageName
                        val activity = if (windowChanged) event.className?.toString()
                            ?.substringAfterLast('.')?.takeIf { it.endsWith("Activity") } else null
                        if (TikTokDmWindow(root).inspect(dm, SystemClock.uptimeMillis(),
                                event.eventType == AccessibilityEvent.TYPE_VIEW_CLICKED, activity, debugDm)
                        ) goBack(root, app)
                    }
                }
            }
            TargetApp.YOUTUBE -> withActiveRoot(app, packageName) { root ->
                if (shorts.shouldGoBack(root.windowId) { id -> hasVisibleView(root, id) }) {
                    goBack(root, app)
                }
            }
        }
    }

    private inline fun withActiveRoot(
        app: TargetApp,
        packageName: String?,
        inspect: (AccessibilityNodeInfo) -> Unit
    ) {
        val root = rootInActiveWindow ?: return
        try {
            if (root.packageName?.toString() == packageName) inspect(root) else reset(app)
        } finally {
            root.recycle()
        }
    }

    private fun handleTikTok(
        root: AccessibilityNodeInfo, blocked: Set<TikTokFeed>,
        screen: TikTokScreen, profile: AccessibilityNodeInfo
    ) {
        if (!tikTok.shouldOpenProfile(screen, blocked, SystemClock.uptimeMillis())) return
        val active = rootInActiveWindow ?: return
        try {
            if (active.windowId == root.windowId && active.packageName?.toString() == root.packageName?.toString() &&
                profile.refresh() && profile.isVisibleToUser && profile.isClickable &&
                profile.isEnabled && !profile.isSelected && profile.windowId == active.windowId
            ) {
                profile.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            }
        } finally {
            active.recycle()
        }
    }

    private fun hasVisibleView(root: AccessibilityNodeInfo, id: String): Boolean {
        val matches = root.findAccessibilityNodeInfosByViewId(id)
        return try {
            matches.any { it.isVisibleToUser }
        } finally {
            matches.forEach { it.recycle() }
        }
    }

    private fun handleInstagram(
        root: AccessibilityNodeInfo,
        windowChanged: Boolean,
        configuration: BlockingConfiguration
    ) {
        val state = inspectInstagramWindow(root)
        val redirect = navigation.decide(
            configuration,
            state.screenContext,
            state.reelsViewerVisible,
            windowChanged,
            SystemClock.uptimeMillis()
        )
        when (redirect) {
            Redirect.NONE -> Unit
            Redirect.HOME -> if (!clickHomeTab(root) &&
                navigation.homeUnavailable(state.reelsViewerVisible) == Redirect.BACK
            ) {
                goBack(root, TargetApp.INSTAGRAM)
            }
            Redirect.BACK -> goBack(root, TargetApp.INSTAGRAM)
        }
    }

    private fun reset(app: TargetApp) = when (app) {
        TargetApp.INSTAGRAM -> navigation.reset()
        TargetApp.YOUTUBE -> shorts.reset()
        TargetApp.TIKTOK -> {
            dm.reset()
            tikTok.reset()
        }
    }

    /** Recheck focus before sending a system-wide action. */
    private fun goBack(root: AccessibilityNodeInfo, app: TargetApp) {
        val active = rootInActiveWindow
        try {
            if (active == null || active.windowId != root.windowId ||
                active.packageName?.toString() != root.packageName?.toString() ||
                TargetApp.fromPackage(active.packageName?.toString()) != app
            ) {
                reset(app)
            } else if (!performGlobalAction(GLOBAL_ACTION_BACK)) {
                when (app) {
                    TargetApp.INSTAGRAM -> navigation.backRejected()
                    TargetApp.YOUTUBE -> shorts.reset()
                    TargetApp.TIKTOK -> tikTok.reset()
                }
            }
        } finally {
            active?.recycle()
        }
    }

    /** Reads visible tab/view IDs and DM markers; never reads or logs message text. */
    private fun inspectInstagramWindow(root: AccessibilityNodeInfo): InstagramWindowState {
        var visitedNodes = 0
        var reelsViewerVisible = false
        var reelsTabSelected = false
        var homeTabSelected = false
        var directTabSelected = false
        var otherTabSelected = false
        var directMessageMarkerVisible = false
        val visibleResourceIds = if (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0) {
            mutableListOf<String>()
        } else null

        fun visit(node: AccessibilityNodeInfo, selectedAncestor: Boolean) {
            if (visitedNodes++ >= MAX_VISITED_NODES) return

            val selectedInPath = selectedAncestor || node.isSelected
            val fullId = node.viewIdResourceName.orEmpty()
            val id = fullId.substringAfterLast('/')

            if (node.isVisibleToUser) {
                if (id == REELS_VIEWER_ID) reelsViewerVisible = true
                if (id == REELS_TAB_ID && selectedInPath) reelsTabSelected = true
                if (id == HOME_TAB_ID && selectedInPath) homeTabSelected = true
                if (id in DIRECT_TAB_IDS && selectedInPath) directTabSelected = true
                if (selectedInPath && id.endsWith("_tab") &&
                    id != REELS_TAB_ID && id != HOME_TAB_ID && id !in DIRECT_TAB_IDS
                ) {
                    otherTabSelected = true
                }
                val normalizedId = id.lowercase()
                if (!directMessageMarkerVisible && DIRECT_MESSAGE_ID_MARKERS.any(normalizedId::contains)) {
                    directMessageMarkerVisible = true
                }
                if (visibleResourceIds != null && visibleResourceIds.size < MAX_DIAGNOSTIC_IDS &&
                    (normalizedId.contains("direct") || normalizedId.contains("thread") ||
                        normalizedId.contains("message") || normalizedId.contains("inbox") ||
                        id == HOME_TAB_ID || id == REELS_TAB_ID)
                ) {
                    visibleResourceIds += id
                }
            }

            for (index in 0 until node.childCount) {
                if (visitedNodes >= MAX_VISITED_NODES) break
                val child = node.getChild(index) ?: continue
                try {
                    visit(child, selectedInPath)
                } finally {
                    child.recycle()
                }
            }
        }

        visit(root, selectedAncestor = false)

        val context = when {
            reelsTabSelected -> ScreenContext.REELS_TAB
            directMessageMarkerVisible || directTabSelected -> ScreenContext.DIRECT_MESSAGES
            homeTabSelected -> ScreenContext.HOME_FEED
            otherTabSelected -> ScreenContext.OTHER
            else -> ScreenContext.UNKNOWN
        }
        if (visibleResourceIds != null) logSourceDiagnostics(context, reelsViewerVisible, visibleResourceIds)
        return InstagramWindowState(reelsViewerVisible, context)
    }

    /** Clicks the visible feed_tab node, or the nearest visible clickable ancestor. */
    private fun clickHomeTab(root: AccessibilityNodeInfo): Boolean {
        var visitedNodes = 0

        fun clickNodeOrClickableAncestor(node: AccessibilityNodeInfo): Boolean {
            if (node.isVisibleToUser && node.isClickable &&
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            ) {
                return true
            }

            var ancestor = node.parent
            repeat(MAX_CLICK_ANCESTORS) {
                val current = ancestor ?: return false
                if (current.isVisibleToUser && current.isClickable &&
                    current.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                ) {
                    current.recycle()
                    return true
                }
                val next = current.parent
                current.recycle()
                ancestor = next
            }
            ancestor?.recycle()
            return false
        }

        fun visit(node: AccessibilityNodeInfo): Boolean {
            if (visitedNodes++ >= MAX_VISITED_NODES) return false
            val id = node.viewIdResourceName.orEmpty().substringAfterLast('/')
            if (id == HOME_TAB_ID && node.isVisibleToUser && clickNodeOrClickableAncestor(node)) return true

            for (index in 0 until node.childCount) {
                if (visitedNodes >= MAX_VISITED_NODES) break
                val child = node.getChild(index) ?: continue
                val clicked = try {
                    visit(child)
                } finally {
                    child.recycle()
                }
                if (clicked) return true
            }
            return false
        }

        return visit(root)
    }

    /** Logs structural hints only in debug builds to help tune DM detection on-device. */
    private fun logSourceDiagnostics(
        context: ScreenContext,
        reelsViewerVisible: Boolean,
        visibleIds: List<String>
    ) {
        if (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE == 0) return
        val now = SystemClock.uptimeMillis()
        if (context == lastSourceDiagnosticContext &&
            now - lastSourceDiagnosticAt < SOURCE_DIAGNOSTIC_INTERVAL_MS
        ) {
            return
        }
        lastSourceDiagnosticAt = now
        lastSourceDiagnosticContext = context
        Log.d(
            TAG,
            "sourceContext=$context reelsViewer=$reelsViewerVisible visibleSourceIds=$visibleIds"
        )
    }

    override fun onInterrupt() {
        navigation.reset()
        shorts.reset()
        dm.reset()
        tikTok.reset()
    }

    private data class InstagramWindowState(
        val reelsViewerVisible: Boolean,
        val screenContext: ScreenContext
    )

    companion object {
        private const val TAG = "ScrollBlockerService"
        private const val REELS_VIEWER_ID = "clips_viewer_view_pager"
        private const val REELS_TAB_ID = "clips_tab"
        private const val HOME_TAB_ID = "feed_tab"
        private const val MAX_VISITED_NODES = 1_500
        private const val MAX_DIAGNOSTIC_IDS = 20
        private const val MAX_CLICK_ANCESTORS = 8
        private const val SOURCE_DIAGNOSTIC_INTERVAL_MS = 1_000L
        private val DIRECT_TAB_IDS = setOf("direct_tab", "inbox_tab")
        private val DIRECT_MESSAGE_ID_MARKERS = setOf(
            "direct_thread",
            "thread_message",
            "message_composer",
            "direct_inbox",
            "inbox_refreshable_thread_list_recyclerview"
        )
    }
}
