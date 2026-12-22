package ao.isptec.geskitinfo.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Tema central do GesKitInfo. Toda a configuração visual vive aqui. */
@Composable
fun GesKitInfoTheme(content: @Composable () -> Unit) {
    val colorScheme = lightColorScheme(
        primary = AppColors.primary,
        onPrimary = Color.White,
        primaryContainer = AppColors.primarySoft,
        onPrimaryContainer = AppColors.primaryDark,
        secondary = AppColors.accent,
        onSecondary = AppColors.ink,
        background = AppColors.surface,
        onBackground = AppColors.ink,
        surface = AppColors.surface,
        onSurface = AppColors.ink,
        surfaceVariant = AppColors.surfaceAlt,
        onSurfaceVariant = AppColors.inkMuted,
        surfaceContainer = AppColors.surface,
        surfaceContainerHigh = AppColors.surface,
        surfaceContainerLow = AppColors.surfaceAlt,
        error = AppColors.danger,
        onError = Color.White,
        outline = AppColors.border,
        outlineVariant = AppColors.borderStrong,
    )
    val typography = Typography(
        headlineSmall = AppType.h1,
        titleLarge = AppType.h2,
        titleMedium = AppType.sectionTitle,
        labelLarge = AppType.label,
        bodyLarge = AppType.body14,
        bodyMedium = AppType.body13,
        bodySmall = AppType.caption,
    )
    MaterialTheme(colorScheme = colorScheme, typography = typography, content = content)
}
