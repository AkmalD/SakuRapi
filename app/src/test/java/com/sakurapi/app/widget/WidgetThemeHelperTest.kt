package com.sakurapi.app.widget

import org.junit.Assert.assertEquals
import org.junit.Test

class WidgetThemeHelperTest {

    @Test
    fun resolveSizeBucket_mapsHeightsToSmallMediumLarge() {
        assertEquals(WidgetSizeBucket.SMALL, WidgetThemeHelper.resolveSizeBucket(90))
        assertEquals(WidgetSizeBucket.SMALL, WidgetThemeHelper.resolveSizeBucket(144))
        assertEquals(WidgetSizeBucket.MEDIUM, WidgetThemeHelper.resolveSizeBucket(145))
        assertEquals(WidgetSizeBucket.MEDIUM, WidgetThemeHelper.resolveSizeBucket(234))
        assertEquals(WidgetSizeBucket.LARGE, WidgetThemeHelper.resolveSizeBucket(235))
        assertEquals(WidgetSizeBucket.LARGE, WidgetThemeHelper.resolveSizeBucket(320))
    }

    @Test
    fun paletteFor_returnsExactLightAndDarkColors() {
        assertEquals(0xFF2F6B52.toInt(), WidgetThemeHelper.paletteFor(isDarkMode = false).primary)
        assertEquals(0xFFFFFFFF.toInt(), WidgetThemeHelper.paletteFor(isDarkMode = false).surfaceContainerLowest)
        assertEquals(0xFF84B59A.toInt(), WidgetThemeHelper.paletteFor(isDarkMode = true).primary)
        assertEquals(0xFF181E1A.toInt(), WidgetThemeHelper.paletteFor(isDarkMode = true).surfaceContainerLowest)
    }

    @Test
    fun opacityToAlpha_clampsAndConvertsAccurately() {
        assertEquals(51, WidgetThemeHelper.opacityToAlpha(0.0f))
        assertEquals(51, WidgetThemeHelper.opacityToAlpha(0.20f))
        assertEquals(128, WidgetThemeHelper.opacityToAlpha(0.50f))
        assertEquals(255, WidgetThemeHelper.opacityToAlpha(1.0f))
        assertEquals(255, WidgetThemeHelper.opacityToAlpha(1.5f))
    }
}
