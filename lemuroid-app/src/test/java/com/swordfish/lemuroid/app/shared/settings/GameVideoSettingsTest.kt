package com.swordfish.lemuroid.app.shared.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GameVideoSettingsTest {
    private val auto = GameVideoSettings(false, "auto", null, false)
    private val performance = auto.copy(performanceMode = true)

    @Test
    fun automaticFilterOnlySimplifiesOnConstrainedDevices() {
        assertEquals("smooth", auto.resolve(lowRam = true, glesVersion = 3).screenFilter)
        assertEquals("smooth", auto.resolve(lowRam = false, glesVersion = 2).screenFilter)
        assertEquals(auto, auto.resolve(lowRam = false, glesVersion = 3))
    }

    @Test
    fun explicitFiltersAndBackgroundArePreserved() {
        for (filter in listOf("lcd", "crt", "sharp", "smooth")) {
            val custom = auto.copy(screenFilter = filter, immersiveMode = true)
            assertEquals(custom, custom.resolve(lowRam = true, glesVersion = 2))
        }
    }

    @Test
    fun hdQualityStillRespectsGlesSupport() {
        val hd = auto.copy(hdQuality = HDModeQuality.HIGH)
        assertEquals(hd, hd.resolve(lowRam = true, glesVersion = 3))
        assertEquals(HDModeQuality.LOW, hd.resolve(lowRam = false, glesVersion = 2).hdQuality)
    }

    @Test
    fun performanceModeTemporarilyOverridesEffects() {
        val custom = GameVideoSettings(false, "crt", HDModeQuality.HIGH, true)
        val fast = custom.copy(performanceMode = true).resolve(lowRam = false, glesVersion = 3)
        assertEquals(performance.copy(screenFilter = "smooth"), fast)
        assertEquals(custom, custom.resolve(lowRam = false, glesVersion = 3))
    }

    @Test
    fun surfaceFits720pInBothOrientationsWithoutStretching() {
        assertEquals(1280 to 720, performance.fixedSurfaceSize(1920, 1080))
        assertEquals(720 to 1280, performance.fixedSurfaceSize(2160, 3840))
        assertEquals(1280 to 576, performance.fixedSurfaceSize(2400, 1080))
        assertEquals(960 to 720, performance.fixedSurfaceSize(1600, 1200))
        assertEquals(720 to 720, performance.fixedSurfaceSize(1024, 1024))
    }

    @Test
    fun smallerWindowsAndNormalModeUseLayoutSize() {
        assertNull(auto.fixedSurfaceSize(3840, 2160))
        assertNull(performance.fixedSurfaceSize(1280, 720))
        assertNull(performance.fixedSurfaceSize(480, 640))
        assertNull(performance.fixedSurfaceSize(0, 1080))
        assertNull(performance.fixedSurfaceSize(1920, 0))
    }
}
