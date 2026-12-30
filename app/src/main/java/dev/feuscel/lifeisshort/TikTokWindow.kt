package dev.feuscel.lifeisshort

import android.graphics.Rect
import android.os.Build
import android.view.accessibility.AccessibilityNodeInfo

/** Recognize the bottom navigation before checking the upper feed tabs. */
internal class TikTokWindow(private val root: AccessibilityNodeInfo) {
    private val bounds = Rect().also(root::getBoundsInScreen)
    private val rect = Rect()
    private val screen = TikTokScreen()
    private var remaining = 1500
    private var profile: AccessibilityNodeInfo? = null

    /**
     * Invoke [onScreen] only when navigation and the Profile control are present
     * within the traversal budget. The Profile node is valid only during the callback.
     */
    fun inspect(onScreen: (TikTokScreen, AccessibilityNodeInfo) -> Unit) {
        if (bounds.isEmpty) return
        try {
            visit(root, bottom = true)
            val button = profile ?: return
            if (!screen.hasNavigation()) return
            if (screen.needsFeedTabs()) visit(root, bottom = false)
            if (remaining > 0) onScreen(screen, button)
        } finally {
            profile?.recycle()
        }
    }

    private fun visit(
        node: AccessibilityNodeInfo,
        bottom: Boolean,
        ancestor: AccessibilityNodeInfo? = null,
        selectedParent: Boolean = false,
        depth: Int = 0
    ) {
        if (--remaining < 0 || depth > 64 || node.isEditable || node.isPassword) return
        // The bottom bar sits outside scrolling message and video lists.
        if (bottom && node.isScrollable && node.collectionInfo != null) return
        node.getBoundsInScreen(rect)
        val height = bounds.height()
        val edge = if (bottom) bounds.bottom - height / 6 else bounds.top + height / 5
        val outsideStrip = if (bottom) rect.bottom < edge else rect.top > edge
        if (!rect.isEmpty && outsideStrip) return

        val control = rect.height() in 1..(height / 4) &&
            rect.width() in 1..(bounds.width() / 2) &&
            bounds.contains(rect.centerX(), rect.centerY()) &&
            (if (bottom) rect.centerY() >= edge else rect.centerY() <= edge)
        val selected = selectedParent || (control &&
            (node.isSelected || node.isChecked || node.collectionItemInfo?.isSelected == true ||
                (Build.VERSION.SDK_INT >= 30 && TikTokTab.isSelectedLabel(node.stateDescription))))
        val click = if (control && node.isClickable && node.isEnabled && node.isVisibleToUser) {
            node
        } else ancestor

        if (control && node.isVisibleToUser && (click != null || selected) &&
            node.packageName == root.packageName
        ) {
            val description = node.contentDescription
            val tab = TikTokTab.match(description) ?: TikTokTab.match(node.text)
            if (tab != null) {
                screen.observe(tab, bottom, selected || TikTokTab.isSelectedLabel(description))
                if (bottom && tab == TikTokTab.PROFILE && click != null &&
                    profile == null && click.packageName == root.packageName
                ) {
                    profile = AccessibilityNodeInfo.obtain(click)
                }
            }
        }

        for (index in 0 until node.childCount) {
            if (remaining <= 0) break
            val child = node.getChild(index) ?: continue
            try {
                visit(child, bottom, click, selected, depth + 1)
            } finally {
                child.recycle()
            }
        }
    }
}
