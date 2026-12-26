package com.sakurapi.app.widget

import kotlin.math.roundToInt

enum class WidgetSizeBucket {
    SMALL,
    MEDIUM,
    LARGE,
}

data class WidgetPalette(
    val primary: Int,
    val onPrimary: Int,
    val primaryContainer: Int,
    val onPrimaryContainer: Int,
    val primarySoft: Int,
    val onPrimarySoft: Int,
    val surfaceContainerLowest: Int,
    val surfaceContainerLow: Int,
    val onSurface: Int,
    val onSurfaceVariant: Int,
    val outlineVariant: Int,
    val success: Int,
    val error: Int,
    val errorContainer: Int,
    val onErrorContainer: Int,
)

object WidgetThemeHelper {

    val LightPalette = WidgetPalette(
        primary = 0xFF2F6B52.toInt(),
        onPrimary = 0xFFFFFFFF.toInt(),
        primaryContainer = 0xFF3B775E.toInt(),
        onPrimaryContainer = 0xFFFFFFFF.toInt(),
        primarySoft = 0xFFEBF2EE.toInt(),
        onPrimarySoft = 0xFF214D3B.toInt(),
        surfaceContainerLowest = 0xFFFFFFFF.toInt(),
        surfaceContainerLow = 0xFFF1F5EF.toInt(),
        onSurface = 0xFF181D19.toInt(),
        onSurfaceVariant = 0xFF3F4942.toInt(),
        outlineVariant = 0xFFDBE5DC.toInt(),
        success = 0xFF2F6B52.toInt(),
        error = 0xFFBA1A1A.toInt(),
        errorContainer = 0xFFFFDAD6.toInt(),
        onErrorContainer = 0xFF93000A.toInt(),
    )

    val DarkPalette = WidgetPalette(
        primary = 0xFF84B59A.toInt(),
        onPrimary = 0xFF0B2418.toInt(),
        primaryContainer = 0xFF1C3D2D.toInt(),
        onPrimaryContainer = 0xFFDDE8E0.toInt(),
        primarySoft = 0xFF1A2B22.toInt(),
        onPrimarySoft = 0xFF9CC4AE.toInt(),
        surfaceContainerLowest = 0xFF181E1A.toInt(),
        surfaceContainerLow = 0xFF1F2621.toInt(),
        onSurface = 0xFFE3E8E3.toInt(),
        onSurfaceVariant = 0xFFB9C4BB.toInt(),
        outlineVariant = 0xFF2E3730.toInt(),
        success = 0xFF84B59A.toInt(),
        error = 0xFFFFB4AB.toInt(),
        errorContainer = 0xFF5C1919.toInt(),
        onErrorContainer = 0xFFFFDAD6.toInt(),
    )

    fun paletteFor(isDarkMode: Boolean): WidgetPalette =
        if (isDarkMode) DarkPalette else LightPalette

    fun resolveSizeBucket(minHeightDp: Int): WidgetSizeBucket = when {
        minHeightDp < 145 -> WidgetSizeBucket.SMALL
        minHeightDp < 235 -> WidgetSizeBucket.MEDIUM
        else -> WidgetSizeBucket.LARGE
    }

    /** Konversi opacity 0.20..1.00 menjadi alpha 0..255 untuk background widget */
    fun opacityToAlpha(opacity: Float): Int =
        (opacity.coerceIn(0.20f, 1.00f) * 255f).roundToInt().coerceIn(51, 255)

    /** Opacity elemen dalam (input/chip) dibuat sedikit lebih solid agar teks tetap mudah dibaca */
    fun innerSurfaceAlpha(opacity: Float): Int {
        val boosted = (opacity.coerceIn(0.20f, 1.00f) + 0.15f).coerceAtMost(1.0f)
        return (boosted * 255f).roundToInt().coerceIn(89, 255)
    }
}
