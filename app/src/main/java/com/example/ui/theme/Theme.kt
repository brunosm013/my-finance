package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val MyFinanceLightColorScheme = lightColorScheme(
  primary = OrbitBlue,
  onPrimary = OnPrimary,
  primaryContainer = PrimaryContainer,
  onPrimaryContainer = OnPrimaryContainer,
  secondary = PositiveInflowGreen,
  onSecondary = OnPrimary,
  secondaryContainer = InflowGreenContainer,
  onSecondaryContainer = OnInflowGreenContainer,
  tertiary = SavingsReserveTeal,
  onTertiary = OnPrimary,
  tertiaryContainer = ReserveCyanContainer,
  onTertiaryContainer = OnReserveCyanContainer,
  background = SurfaceCanvas,
  onBackground = OnSurface,
  surface = SurfaceCanvas,
  onSurface = OnSurface,
  surfaceVariant = SurfaceContainerHighest,
  onSurfaceVariant = OnSurfaceVariant,
  surfaceContainer = SurfaceContainer,
  surfaceContainerLow = SurfaceContainerLow,
  surfaceContainerLowest = SurfaceContainerLowest,
  surfaceContainerHigh = SurfaceContainerHigh,
  surfaceContainerHighest = SurfaceContainerHighest,
  outline = OutlineColor,
  outlineVariant = OutlineVariantColor,
  error = OutflowCoral,
  errorContainer = OutflowCoralContainer,
  onErrorContainer = OnOutflowCoralContainer
)

private val MyFinanceDarkColorScheme = darkColorScheme(
  primary = OrbitBlueLight,
  onPrimary = DarkSurfaceCanvas,
  primaryContainer = OrbitBlueDark,
  onPrimaryContainer = OrbitBlueLight,
  secondary = EmeraldGreen,
  onSecondary = DarkSurfaceCanvas,
  secondaryContainer = Color(0xFF00382B),
  onSecondaryContainer = InflowGreenContainer,
  tertiary = SavingsReserveCyan,
  onTertiary = DarkSurfaceCanvas,
  tertiaryContainer = Color(0xFF003640),
  onTertiaryContainer = ReserveCyanContainer,
  background = DarkSurfaceCanvas,
  onBackground = DarkOnSurface,
  surface = DarkSurfaceCanvas,
  onSurface = DarkOnSurface,
  surfaceVariant = DarkSurfaceContainerHighest,
  onSurfaceVariant = DarkOnSurfaceVariant,
  surfaceContainer = DarkSurfaceContainer,
  surfaceContainerLow = DarkSurfaceContainerLow,
  surfaceContainerLowest = DarkSurfaceContainerLowest,
  surfaceContainerHigh = DarkSurfaceContainerHigh,
  surfaceContainerHighest = DarkSurfaceContainerHighest,
  outline = DarkOutline,
  outlineVariant = DarkCardBorder,
  error = Color(0xFFFF858D),
  onError = DarkSurfaceCanvas,
  errorContainer = Color(0xFF5D0008),
  onErrorContainer = OutflowCoralContainer
)

@Composable
fun MyFinanceTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit
) {
  val colorScheme = if (darkTheme) MyFinanceDarkColorScheme else MyFinanceLightColorScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = OrbitaTypography,
    content = content
  )
}
