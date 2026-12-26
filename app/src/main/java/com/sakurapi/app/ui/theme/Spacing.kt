package com.sakurapi.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class SakuRapiSpacing(
    val gutterXs: Dp = 4.dp,
    val gutterSm: Dp = 8.dp,
    val gutterMd: Dp = 12.dp,
    val gutterLg: Dp = 16.dp,
    val gutterXl: Dp = 24.dp,
    val section: Dp = 24.dp,
    val pageMargin: Dp = 16.dp,
)

val LocalSakuRapiSpacing = staticCompositionLocalOf { SakuRapiSpacing() }

object SakuRapiMotion {
    const val StateChangeDurationMs = 120
    const val SurfaceEnterDurationMs = 220
    const val SurfaceExitDurationMs = 150
}
