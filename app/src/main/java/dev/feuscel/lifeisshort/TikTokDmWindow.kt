package dev.feuscel.lifeisshort

import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo

/** Only inspect geometry and control types. Never request labels or text. */
internal class TikTokDmWindow(private val root: AccessibilityNodeInfo) {
    private val bounds = Rect().also(root::getBoundsInScreen)
    private val rect = Rect()
    private val layout = TikTokDmLayout(bounds.width(), bounds.height())
    private var remaining = 900
    private var composer = false
    private var thread = false
    private var pager = false
    private var player = false
    private var playbackControl = false
    private val actions = mutableSetOf<Int>()

    fun inspect(
        dm: TikTokDm, now: Long, click: Boolean, activity: String?, debug: Boolean, behindNavigation: Boolean = false
    ): Boolean {
        if (bounds.isEmpty) return false
        // The video pager can also be exposed as a scrolling list. Only descend
        // into those containers while checking a tap from an established chat.
        val probing = dm.hasChatOrigin
        visit(root, 0, probing)
        if (remaining <= 0) {
            if (debug) TikTokDmTrace.add("X")
            dm.reset()
            return false
        }
        val rail = actions.size >= 3
        val chat = !layout.sharedViewer && composer && thread && !player && !rail && !playbackControl
        // Background tabs can remain in the tree behind a fullscreen overlay.
        // With tabs present, require the complete viewer layout before sending Back.
        val back = (!behindNavigation || layout.sharedViewer) && dm.shouldReturn(
            now, chat, click, activity, player, rail, playbackControl, pager, layout.sharedViewer
        )
        if (debug) TikTokDmTrace.add(buildString {
            append("S")
            if (layout.hasHeader) append("H")
            if (layout.replyBar) append("F")
            if (layout.actionColumn) append("D")
            if (pager) append("G")
            if (actions.isNotEmpty()) append(actions.size.coerceAtMost(3))
            if (composer) append("E")
            if (thread) append("L")
            if (chat) append("C")
            if (click) append("T")
            if (activity != null) append("A")
            if (player) append("V")
            if (playbackControl) append("P")
            if (rail) append("R")
            if (back) append("B")
        })
        return back
    }

    private fun visit(node: AccessibilityNodeInfo, depth: Int, probing: Boolean) {
        if (--remaining < 0 || depth > 48 || node.isPassword) return
        node.getBoundsInScreen(rect)
        val width = bounds.width()
        val height = bounds.height()
        if (node.isVisibleToUser && node.packageName == root.packageName &&
            bounds.contains(rect.centerX(), rect.centerY())
        ) {
            if (probing) layout.observe(
                rect.centerX() - bounds.left, rect.centerY() - bounds.top, rect.width(), rect.height()
            )
            val type = node.className?.toString()?.substringAfterLast('.')
            if (node.isEditable || type == "EditText") {
                if (rect.centerY() > bounds.top + height * 2 / 3) composer = true
                return
            }
            if ((type == "SeekBar" || node.rangeInfo != null) && rect.width() >= width / 2 &&
                rect.centerY() >= bounds.top + height / 2
            ) playbackControl = true
            if (rect.width() >= width * 3 / 4 && rect.height() >= height / 2) {
                if (type == "SurfaceView" || type == "TextureView" || type == "VideoView") {
                    player = true
                }
                if (type == "RecyclerView" || type == "ListView" || type == "ViewPager" ||
                    type == "ViewPager2" || node.collectionInfo != null || node.isScrollable) {
                    val nearTop = rect.top <= bounds.top + height / 10
                    if (nearTop && rect.height() >= height * 4 / 5 &&
                        (node.isScrollable || type == "ViewPager" || type == "ViewPager2")
                    ) pager = true
                    if (rect.top < bounds.top + height / 4 && rect.bottom <= bounds.bottom - height / 25) {
                        thread = true
                        if (!probing) return
                    }
                }
            }
            // Count distinct rows of the vertical video action bar.
            if ((node.isClickable || node.isFocusable) && rect.centerX() > bounds.right - width / 5 &&
                rect.width() in 1..(width / 4) && rect.height() in 1..(height / 7) &&
                rect.centerY() in (bounds.top + height / 4)..(bounds.bottom - height / 12)
            ) actions += (rect.centerY() - bounds.top) * 14 / height
        }
        for (i in 0 until node.childCount) {
            if (remaining <= 0) break
            val child = node.getChild(i) ?: continue
            try {
                visit(child, depth + 1, probing)
            } finally {
                child.recycle()
            }
        }
    }
}

/** Debug-only, fixed flags for one test. No messages, labels, IDs or timestamps. */
internal object TikTokDmTrace {
    private val frames = mutableListOf<String>()
    val code: String get() = frames.joinToString("·")

    fun add(flags: String) {
        if (frames.lastOrNull() == flags) return
        if (frames.size == 8) frames.removeAt(0)
        frames.add(flags)
    }

    fun clear() { frames.clear() }
}
