package dev.feuscel.lifeisshort

import org.junit.Assert.*
import org.junit.Test

class TikTokNavigationTest {
    private fun screen(active: TikTokTab?, lower: TikTokTab? = TikTokTab.HOME) =
        TikTokScreen().apply {
            for (tab in listOf(TikTokTab.HOME, TikTokTab.FRIENDS, TikTokTab.INBOX, TikTokTab.PROFILE)) {
                observe(tab, true, tab == lower)
            }
            for (tab in listOf(TikTokTab.FOR_YOU, TikTokTab.FOLLOWING, TikTokTab.FRIENDS)) {
                observe(tab, false, tab == active)
            }
        }

    @Test
    fun everyCombinationRespectsEachSwitch() {
        for (mask in 0..7) {
            val blocked = TikTokFeed.entries.filterIndexed { i, _ -> mask and (1 shl i) != 0 }.toSet()
            for ((tab, feed) in listOf(
                TikTokTab.FOR_YOU to TikTokFeed.FOR_YOU,
                TikTokTab.FOLLOWING to TikTokFeed.FOLLOWING,
                TikTokTab.FRIENDS to TikTokFeed.FRIENDS
            )) {
                assertEquals(feed in blocked, TikTokNavigation().shouldOpenProfile(screen(tab), blocked, 0))
            }
        }
    }

    @Test
    fun friendsCanBeItsOwnBottomTab() {
        assertEquals(TikTokFeed.FRIENDS, screen(null, TikTokTab.FRIENDS).feed())
        assertEquals(TikTokFeed.FOLLOWING, screen(TikTokTab.FOLLOWING, null).feed())
    }

    @Test
    fun protectedTabsAndAmbiguousSelectionsNeverRedirect() {
        assertNull(screen(TikTokTab.FOR_YOU, TikTokTab.PROFILE).feed())
        assertNull(screen(TikTokTab.FOR_YOU, TikTokTab.INBOX).feed())
        assertNull(screen(null).feed())
        val changing = screen(TikTokTab.FOLLOWING)
        changing.observe(TikTokTab.FOR_YOU, false, true)
        assertNull(changing.feed())
        val ambiguous = screen(null, TikTokTab.FRIENDS)
        ambiguous.observe(TikTokTab.PROFILE, true, true)
        assertNull(ambiguous.feed())
    }

    @Test
    fun matchingLabelsAloneAreInsufficient() {
        val missing = TikTokScreen()
        missing.observe(TikTokTab.FOR_YOU, false, true)
        missing.observe(TikTokTab.FOLLOWING, false, false)
        assertNull(missing.feed())
        assertNull(TikTokTab.match("Following a link"))
        assertNull(TikTokTab.match("Inbox preview"))
        assertEquals(TikTokTab.INBOX, TikTokTab.match("Inbox, 4 notifications"))
        assertEquals(TikTokTab.FOR_YOU, TikTokTab.match(" POUR TOI "))
        assertEquals(TikTokTab.FOLLOWING, TikTokTab.match("Abonnements"))
        assertEquals(TikTokTab.FRIENDS, TikTokTab.match("Amis"))
    }

    @Test
    fun accessibilitySelectionMarkersMustBeWholeWords() {
        assertTrue(TikTokTab.isSelectedLabel("For You, selected, tab 3 of 3"))
        assertTrue(TikTokTab.isSelectedLabel("Sélectionné, Pour toi"))
        assertEquals(TikTokTab.FOR_YOU, TikTokTab.match("Sélectionné, Pour toi"))
        assertFalse(TikTokTab.isSelectedLabel("Friends, not selected"))
        assertFalse(TikTokTab.isSelectedLabel(null))
    }

    @Test
    fun frenchHomeWithUnreadBadgeCanRedirectToProfile() {
        val screen = TikTokScreen()
        fun add(label: String, bottom: Boolean) {
            val tab = requireNotNull(TikTokTab.match(label))
            screen.observe(tab, bottom, TikTokTab.isSelectedLabel(label))
        }
        add("Onglet Profil, 5 sur 5", true)
        add("Accueil", true)
        add("Suivi", false)
        add("Pour toi, onglet sélectionné", false)
        assertNull(screen.feed())
        add("Accueil, sélectionné", true)
        assertEquals(TikTokFeed.FOR_YOU, screen.feed())
        add("Profil, sélectionné", true)
        assertNull(screen.feed())
        assertNull(TikTokTab.match("Voir le profil"))
        assertFalse(TikTokTab.isSelectedLabel("Amis, non sélectionné"))
    }

    @Test
    fun repeatedEventsAreThrottledUntilLeavingTheFeed() {
        val nav = TikTokNavigation()
        val blocked = setOf(TikTokFeed.FOR_YOU)
        val feed = screen(TikTokTab.FOR_YOU)
        assertTrue(nav.shouldOpenProfile(feed, blocked, 0))
        assertFalse(nav.shouldOpenProfile(feed, blocked, 250))
        assertTrue(nav.shouldOpenProfile(feed, blocked, 1000))
        assertFalse(nav.shouldOpenProfile(screen(null, TikTokTab.INBOX), blocked, 1010))
        assertTrue(nav.shouldOpenProfile(feed, blocked, 1050))
    }
}
