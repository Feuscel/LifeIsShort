package dev.feuscel.lifeisshort

import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo

/** Structural hints only. Skip conversation rows and never request labels or text. */
internal class TikTokDmWindow(private val root: AccessibilityNodeInfo) {
    private val bounds = Rect().also(root::getBoundsInScreen)
    private val rect = Rect()
    private var remaining = 900
    private var composer = false
    private var thread = false
    private var player = false
    private var playbackControl = false
    private val actions = mutableSetOf<Int>()

    fun inspect(
        dm: TikTokDm, now: Long, click: Boolean, activity: String?, debug: Boolean
    ): Boolean {
        if (bounds.isEmpty) return false
        visit(root, 0)
        if (remaining <= 0) {
            if (debug) TikTokDmTrace.add("X")
            dm.reset()
            return false
        }
        val rail = actions.size >= 3
        val chat = composer && thread && !player && !rail && !playbackControl
        val back = dm.shouldReturn(now, chat, click, activity, player, rail, playbackControl)
        if (debug) TikTokDmTrace.add(buildString {
            append("S")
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

    private fun visit(node: AccessibilityNodeInfo, depth: Int) {
        if (--remaining < 0 || depth > 48 || node.isPassword) return
        node.getBoundsInScreen(rect)
        val width = bounds.width()
        val height = bounds.height()
        if (node.isVisibleToUser && node.packageName == root.packageName &&
            bounds.contains(rect.centerX(), rect.centerY())
        ) {
            val type = node.className?.toString()?.substringAfterLast('.')
            if (node.isEditable || type == "EditText") {
                if (rect.centerY() > bounds.top + height * 2 / 3) composer = true
                return
            }
            if (type == "SeekBar" && rect.width() >= width / 2 &&
                rect.centerY() >= bounds.top + height / 2
            ) playbackControl = true
            if (rect.width() >= width * 3 / 4 && rect.height() >= height / 2) {
                if (type == "SurfaceView" || type == "TextureView" || type == "VideoView") {
                    player = true
                }
                if (type == "RecyclerView" || type == "ListView" || node.collectionInfo != null || node.isScrollable) {
                    if (rect.top < bounds.top + height / 4 && rect.bottom <= bounds.bottom - height / 25) {
                        thread = true
                        return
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
                visit(child, depth + 1)
            } finally {
                child.recycle()
            }
        }
    }
}

/** Debug-only, fixed flags for one test. No messages, labels, IDs or timestamps. */
internal object TikTokDmTrace {
    var code = ""
        private set

    fun add(flags: String) {
        for (flag in flags) if (flag !in code) code += flag
    }

    fun clear() { code = "" }
}
