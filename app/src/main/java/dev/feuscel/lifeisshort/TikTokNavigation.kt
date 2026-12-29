package dev.feuscel.lifeisshort

import java.util.Locale

internal enum class TikTokFeed(val key: String) {
    FOR_YOU("for_you"), FOLLOWING("following"), FRIENDS("friends")
}

internal enum class TikTokTab(vararg labels: String) {
    HOME("home", "accueil", "inicio", "início", "startseite"),
    INBOX("inbox", "boîte de réception", "boite de reception", "messages", "bandeja de entrada",
        "caixa de entrada", "posteingang", "posta in arrivo"),
    PROFILE("profile", "profil", "perfil", "profilo"),
    FOR_YOU("for you", "pour toi", "para ti", "para você", "für dich", "per te"),
    FOLLOWING("following", "suivis", "suivi", "abonnements", "siguiendo", "seguindo", "folge ich", "seguiti"),
    FRIENDS("friends", "amis", "amigos", "freunde", "amici");

    private val names = labels.toSet()

    companion object {
        private val byName = entries.flatMap { tab -> tab.names.map { it to tab } }.toMap()

        private val selectionMarkers = setOf(
            "selected", "onglet sélectionné", "sélectionné", "sélectionnée", "seleccionado", "seleccionada",
            "selecionado", "selecionada", "ausgewählt", "selezionato", "selezionata"
        )

        fun isSelectedLabel(label: CharSequence?): Boolean {
            if (label == null || label.length !in 3..96) return false
            return label.toString().lowercase(Locale.ROOT).split(',').any { it.trim() in selectionMarkers }
        }

        fun match(label: CharSequence?): TikTokTab? {
            // Accessibility descriptions can add a tab position or unread count after a comma.
            if (label == null || label.length !in 3..96) return null
            val value = label.toString().lowercase(Locale.ROOT)
            val first = value.substringBefore(',').trim().removePrefix("onglet ")
            return if (first in selectionMarkers) {
                byName[value.substringAfter(',').substringBefore(',').trim().removePrefix("onglet ")]
            } else byName[first]
        }
    }
}

/** Only navigation flags survive the scan. No node text is retained. */
internal class TikTokScreen {
    private companion object {
        val requiredTabs = setOf(TikTokTab.HOME, TikTokTab.PROFILE)
    }

    private val bottom = mutableSetOf<TikTokTab>()
    private val activeBottom = mutableSetOf<TikTokTab>()
    private val top = mutableSetOf<TikTokTab>()
    private val activeTop = mutableSetOf<TikTokTab>()

    fun observe(tab: TikTokTab, isBottom: Boolean, selected: Boolean) {
        if (isBottom) {
            bottom += tab
            if (selected) activeBottom += tab
        } else {
            top += tab
            if (selected) activeTop += tab
        }
    }

    // An unread badge can obscure the Inbox label. Without a selected bottom
    // tab, still require the full bar before trusting the upper feed strip.
    fun hasNavigation() = bottom.containsAll(requiredTabs) &&
        (TikTokTab.INBOX in bottom || activeBottom.size == 1)

    fun needsFeedTabs() = activeBottom.isEmpty() || activeBottom == setOf(TikTokTab.HOME)

    fun feed(): TikTokFeed? {
        if (!hasNavigation()) return null
        if (activeBottom.singleOrNull() == TikTokTab.FRIENDS) return TikTokFeed.FRIENDS
        if (!needsFeedTabs()) return null
        // Some versions expose selection only on the upper tab strip.
        if (TikTokTab.FOR_YOU !in top || TikTokTab.FOLLOWING !in top) return null
        return when (activeTop.singleOrNull()) {
            TikTokTab.FOR_YOU -> TikTokFeed.FOR_YOU
            TikTokTab.FOLLOWING -> TikTokFeed.FOLLOWING
            TikTokTab.FRIENDS -> TikTokFeed.FRIENDS
            else -> null
        }
    }
}

internal class TikTokNavigation {
    private var lastAttempt: Long? = null

    fun shouldOpenProfile(screen: TikTokScreen, blocked: Set<TikTokFeed>, now: Long): Boolean {
        val feed = screen.feed()
        if (feed == null || feed !in blocked) {
            reset()
            return false
        }
        val previous = lastAttempt
        if (previous != null && now - previous < 1000L) return false
        lastAttempt = now
        return true
    }

    fun reset() {
        lastAttempt = null
    }
}
