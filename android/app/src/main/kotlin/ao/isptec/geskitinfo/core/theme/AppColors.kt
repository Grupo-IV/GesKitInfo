package ao.isptec.geskitinfo.core.theme

import androidx.compose.ui.graphics.Color

/**
 * Paleta do GesKitInfo, extraída do protótipo (confirmada nos `code.html`).
 *
 * Nenhuma tela deve usar cores "mágicas": todas vêm daqui ou do MaterialTheme.
 */
object AppColors {
    // Roxo da marca
    val primary = Color(0xFF4524BD) // headers, botões, FAB
    val primaryDark = Color(0xFF241459) // banners escuros
    val primarySoft = Color(0xFFF1EDFF) // fundos de ícones, chips suaves

    // Acento lima — CTA secundário
    val accent = Color(0xFFE5F245)

    // Texto
    val ink = Color(0xFF17132B)
    val inkMuted = Color(0xFF5A5670)

    // Superfícies
    val surface = Color(0xFFFFFFFF)
    val surfaceAlt = Color(0xFFF6F5FA) // cartões
    val border = Color(0xFFEAE7F5)
    val borderStrong = Color(0xFFD5D0E6)

    // Estados
    val success = Color(0xFF15803D)
    val successSoft = Color(0xFFDCFCE7)
    val danger = Color(0xFFBA1A1A)
    val dangerSoft = Color(0xFFFFDAD6)
    val warning = Color(0xFFB45309)
    val warningSoft = Color(0xFFFEF3C7)

    // Logo "Ciclo"
    val logoBg = Color(0xFF232329)
    val logoArrow = Color(0xFFF59E0B)

    // Branco com opacidade (botões sobre o header roxo)
    val onPrimarySoft = Color(0x26FFFFFF) // ~15%
    val white = Color.White
}
