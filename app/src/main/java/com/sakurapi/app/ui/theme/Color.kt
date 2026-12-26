package com.sakurapi.app.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Light Palette
val LightPrimary = Color(0xFF2F6B52)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFF3B775E)
val LightOnPrimaryContainer = Color(0xFFFFFFFF)
val LightPrimarySoft = Color(0xFFEBF2EE)
val LightOnPrimarySoft = Color(0xFF214D3B)

val LightSecondary = Color(0xFF904D00)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFFFEDE3)
val LightOnSecondaryContainer = Color(0xFF4D2600)

val LightTertiary = Color(0xFF793339)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFFFEDEC)
val LightOnTertiaryContainer = Color(0xFF591B21)

val LightSuccess = Color(0xFF2F6B52)
val LightOnSuccess = Color(0xFFFFFFFF)
val LightSuccessContainer = Color(0xFFEBF2EE)
val LightOnSuccessContainer = Color(0xFF214D3B)

val LightError = Color(0xFFBA1A1A)
val LightOnError = Color(0xFFFFFFFF)
val LightErrorContainer = Color(0xFFFFDAD6)
val LightOnErrorContainer = Color(0xFF93000A)

val LightBackground = Color(0xFFF7FAF5)
val LightOnBackground = Color(0xFF181D19)
val LightSurface = Color(0xFFF7FAF5)
val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
val LightSurfaceContainerLow = Color(0xFFF1F5EF)
val LightSurfaceContainer = Color(0xFFEBEFE9)
val LightSurfaceContainerHigh = Color(0xFFE6E9E4)
val LightOnSurface = Color(0xFF181D19)
val LightOnSurfaceVariant = Color(0xFF3F4942)
val LightOutline = Color(0xFF6F7A72)
val LightOutlineVariant = Color(0xFFDBE5DC)

// Dark Palette
val DarkPrimary = Color(0xFF84B59A)
val DarkOnPrimary = Color(0xFF0B2418)
val DarkPrimaryContainer = Color(0xFF1C3D2D)
val DarkOnPrimaryContainer = Color(0xFFDDE8E0)
val DarkPrimarySoft = Color(0xFF1A2B22)
val DarkOnPrimarySoft = Color(0xFF9CC4AE)

val DarkSecondary = Color(0xFFFFB77C)
val DarkOnSecondary = Color(0xFF4D2600)
val DarkSecondaryContainer = Color(0xFF4A2B12)
val DarkOnSecondaryContainer = Color(0xFFFFDCC2)

val DarkTertiary = Color(0xFFFFB3B6)
val DarkOnTertiary = Color(0xFF591B21)
val DarkTertiaryContainer = Color(0xFF4D2227)
val DarkOnTertiaryContainer = Color(0xFFFFD9DB)

val DarkSuccess = Color(0xFF84B59A)
val DarkOnSuccess = Color(0xFF0B2418)
val DarkSuccessContainer = Color(0xFF1A2B22)
val DarkOnSuccessContainer = Color(0xFF9CC4AE)

val DarkError = Color(0xFFFFB4AB)
val DarkOnError = Color(0xFF690005)
val DarkErrorContainer = Color(0xFF5C1919)
val DarkOnErrorContainer = Color(0xFFFFDAD6)

val DarkBackground = Color(0xFF111613)
val DarkOnBackground = Color(0xFFE3E8E3)
val DarkSurface = Color(0xFF111613)
val DarkSurfaceContainerLowest = Color(0xFF181E1A)
val DarkSurfaceContainerLow = Color(0xFF1F2621)
val DarkSurfaceContainer = Color(0xFF262E28)
val DarkSurfaceContainerHigh = Color(0xFF2F3831)
val DarkOnSurface = Color(0xFFE3E8E3)
val DarkOnSurfaceVariant = Color(0xFFB9C4BB)
val DarkOutline = Color(0xFF848F86)
val DarkOutlineVariant = Color(0xFF2E3730)

val SakuRapiLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
)

val SakuRapiDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
)

@Immutable
data class SakuRapiExtendedColors(
    val primarySoft: Color,
    val onPrimarySoft: Color,
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
)

val LightExtendedColors = SakuRapiExtendedColors(
    primarySoft = LightPrimarySoft,
    onPrimarySoft = LightOnPrimarySoft,
    success = LightSuccess,
    onSuccess = LightOnSuccess,
    successContainer = LightSuccessContainer,
    onSuccessContainer = LightOnSuccessContainer,
)

val DarkExtendedColors = SakuRapiExtendedColors(
    primarySoft = DarkPrimarySoft,
    onPrimarySoft = DarkOnPrimarySoft,
    success = DarkSuccess,
    onSuccess = DarkOnSuccess,
    successContainer = DarkSuccessContainer,
    onSuccessContainer = DarkOnSuccessContainer,
)

val LocalSakuRapiExtendedColors = staticCompositionLocalOf { LightExtendedColors }
