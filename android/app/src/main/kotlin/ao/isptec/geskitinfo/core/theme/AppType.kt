@file:OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)

package ao.isptec.geskitinfo.core.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import ao.isptec.geskitinfo.R


/** Famílias tipográficas (fontes em `res/font`, licença OFL). */
object AppFonts {
    /** Plus Jakarta Sans — títulos e rótulos fortes. */
    val display = FontFamily(
        Font(R.font.plus_jakarta_sans_regular, FontWeight.W400),
        Font(R.font.plus_jakarta_sans_semibold, FontWeight.W600),
        Font(R.font.plus_jakarta_sans_bold, FontWeight.W700),
    )

    /** Inter (fonte variável) — corpo de texto; o peso mapeia para o eixo `wght`. */
    val body = FontFamily(
        listOf(400, 500, 600, 700).map { w ->
            Font(
                R.font.inter_variable,
                FontWeight(w),
                variationSettings = FontVariation.Settings(FontVariation.weight(w)),
            )
        },
    )

    /** JetBrains Mono — códigos (EQ-xxxx / #0123). */
    val mono = FontFamily(
        Font(R.font.jetbrains_mono_regular, FontWeight.W400),
        Font(R.font.jetbrains_mono_medium, FontWeight.W500),
        Font(R.font.jetbrains_mono_bold, FontWeight.W700),
    )
}

/** Estilos tipográficos do GesKitInfo. */
object AppType {
    // Títulos (Plus Jakarta Sans)
    val h1 = TextStyle(fontFamily = AppFonts.display, fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.W700, letterSpacing = (-0.2).sp, color = AppColors.ink)
    val h2 = TextStyle(fontFamily = AppFonts.display, fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.W700, letterSpacing = (-0.2).sp, color = AppColors.ink)
    val sectionTitle = TextStyle(fontFamily = AppFonts.display, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.W700, color = AppColors.ink)
    val label = TextStyle(fontFamily = AppFonts.display, fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.W700, color = AppColors.ink)
    val button = TextStyle(fontFamily = AppFonts.display, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.W700)

    // Corpo (Inter)
    val body14 = TextStyle(fontFamily = AppFonts.body, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.W400, color = AppColors.ink)
    val body13 = TextStyle(fontFamily = AppFonts.body, fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.W400, color = AppColors.ink)
    val caption = TextStyle(fontFamily = AppFonts.body, fontSize = 12.sp, lineHeight = 17.sp, fontWeight = FontWeight.W400, color = AppColors.inkMuted)
    val captionStrong = TextStyle(fontFamily = AppFonts.body, fontSize = 12.sp, lineHeight = 17.sp, fontWeight = FontWeight.W600, color = AppColors.ink)

    // Códigos (JetBrains Mono)
    val code = TextStyle(fontFamily = AppFonts.mono, fontSize = 14.sp, fontWeight = FontWeight.W500, color = AppColors.ink, letterSpacing = 0.5.sp)
    val codeLarge = TextStyle(fontFamily = AppFonts.mono, fontSize = 28.sp, fontWeight = FontWeight.W700, color = AppColors.ink, letterSpacing = 2.sp)
}
