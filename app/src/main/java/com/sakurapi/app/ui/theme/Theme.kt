package com.sakurapi.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

object SakuRapiThemeTokens {
    val extendedColors: SakuRapiExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalSakuRapiExtendedColors.current

    val monoTypography: SakuRapiMonoTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalSakuRapiMonoTypography.current

    val spacing: SakuRapiSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalSakuRapiSpacing.current
}

@Composable
fun SakuRapiTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) SakuRapiDarkColorScheme else SakuRapiLightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(
        LocalSakuRapiExtendedColors provides extendedColors,
        LocalSakuRapiMonoTypography provides SakuRapiMonoTypography(),
        LocalSakuRapiSpacing provides SakuRapiSpacing(),
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SakuRapiTypography,
            shapes = SakuRapiShapes,
            content = content,
        )
    }
}
