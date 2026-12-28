package dev.feuscel.lifeisshort

import dev.feuscel.lifeisshort.ScrollBlockerSettings.Source
import org.junit.Assert.assertEquals
import org.junit.Test

class InstagramNavigationTest {
    private val navigation = InstagramNavigation()
    private val all = BlockingConfiguration(true, Source.entries.toSet())
    private val dmOnly = BlockingConfiguration(true, setOf(Source.DIRECT_MESSAGES))

    @Test
    fun everyCombinationRespectsIndividualSourcesAndUnknownViewers() {
        for (mask in 0..7) {
            val sources = listOf(Source.HOME_FEED, Source.REELS_TAB, Source.DIRECT_MESSAGES)
                .filterIndexed { index, _ -> mask and (1 shl index) != 0 }.toSet()
            val config = BlockingConfiguration(true, sources)
            for (context in ScreenContext.entries) {
                navigation.reset()
                val expected = when (context) {
                    ScreenContext.HOME_FEED -> if (mask and 1 != 0) Redirect.BACK else Redirect.NONE
                    ScreenContext.REELS_TAB -> if (mask and 2 != 0) Redirect.HOME else Redirect.NONE
                    ScreenContext.DIRECT_MESSAGES -> if (mask and 4 != 0) Redirect.BACK else Redirect.NONE
                    else -> if (mask == 7) Redirect.BACK else Redirect.NONE
                }
                assertEquals("$sources at $context", expected,
                    navigation.decide(config, context, true, true, 0))
            }
        }
    }

    @Test
    fun retriesOnlyOnSelectedTabAndAllowsImmediateReentry() {
        fun visit(context: ScreenContext, now: Long) =
            navigation.decide(all, context, false, false, now)
        assertEquals(Redirect.HOME, visit(ScreenContext.REELS_TAB, 0))
        assertEquals(Redirect.NONE, visit(ScreenContext.REELS_TAB, 499))
        assertEquals(Redirect.HOME, visit(ScreenContext.REELS_TAB, 500))
        assertEquals(Redirect.NONE, visit(ScreenContext.OTHER, 1100))
        assertEquals(Redirect.NONE, visit(ScreenContext.DIRECT_MESSAGES, 1600))
        assertEquals(Redirect.HOME, visit(ScreenContext.REELS_TAB, 1601))
    }

    @Test
    fun dmOriginSurvivesContentChangesAndBackIsSentOncePerViewer() {
        fun open() = navigation.decide(dmOnly, ScreenContext.HOME_FEED, true, true, 0)
        navigation.decide(dmOnly, ScreenContext.DIRECT_MESSAGES, false, true, 0)
        navigation.decide(dmOnly, ScreenContext.UNKNOWN, false, false, 0)
        assertEquals(Redirect.BACK, open())
        assertEquals(Redirect.NONE, open())
        navigation.backRejected()
        assertEquals(Redirect.BACK, open())
        navigation.decide(dmOnly, ScreenContext.DIRECT_MESSAGES, false, true, 0)
        assertEquals(Redirect.BACK, open())
    }

    @Test
    fun leavingInstagramPausingOrChangingWindowsClearsDmOrigin() {
        for (transition in listOf("leave", "pause", "window")) {
            navigation.decide(dmOnly, ScreenContext.DIRECT_MESSAGES, false, true, 0)
            when (transition) {
                "leave" -> navigation.reset()
                "pause" -> navigation.decide(dmOnly.copy(enabled = false), ScreenContext.UNKNOWN, true, false, 1)
                "window" -> navigation.decide(dmOnly, ScreenContext.UNKNOWN, false, true, 1)
            }
            assertEquals(transition, Redirect.NONE,
                navigation.decide(dmOnly, ScreenContext.UNKNOWN, true, true, 2))
        }
    }

    @Test
    fun missingHomeButtonFallsBackOnceOnlyWithConfirmedViewer() {
        fun tab(now: Long, viewer: Boolean) =
            navigation.decide(all, ScreenContext.REELS_TAB, viewer, false, now)
        assertEquals(Redirect.HOME, tab(0, false))
        assertEquals(Redirect.NONE, navigation.homeUnavailable(false))
        assertEquals(Redirect.HOME, tab(500, true))
        assertEquals(Redirect.BACK, navigation.homeUnavailable(true))
        assertEquals(Redirect.NONE, tab(1000, true))
        assertEquals(Redirect.NONE, navigation.decide(all, ScreenContext.UNKNOWN, true, false, 1100))
    }
}
