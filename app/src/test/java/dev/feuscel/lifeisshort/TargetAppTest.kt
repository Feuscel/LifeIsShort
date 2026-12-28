package dev.feuscel.lifeisshort

import dev.feuscel.lifeisshort.ScrollBlockerSettings.TargetApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TargetAppTest {
    @Test
    fun mapsOnlySupportedPackages() {
        assertEquals(TargetApp.TIKTOK, TargetApp.fromPackage("com.zhiliaoapp.musically"))
        assertEquals(TargetApp.TIKTOK, TargetApp.fromPackage("com.ss.android.ugc.trill"))
        assertEquals(TargetApp.INSTAGRAM, TargetApp.fromPackage("com.instagram.android"))
        assertEquals(TargetApp.YOUTUBE, TargetApp.fromPackage("com.google.android.youtube"))
        assertNull(TargetApp.fromPackage("com.zhiliaoapp.musically.fake"))
        assertNull(TargetApp.fromPackage(null))
    }
}
