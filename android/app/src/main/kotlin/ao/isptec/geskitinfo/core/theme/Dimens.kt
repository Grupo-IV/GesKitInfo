package ao.isptec.geskitinfo.core.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** Raios de canto padrão, extraídos do protótipo. */
object AppRadius {
    val chip = RoundedCornerShape(percent = 50) // pill
    val field = RoundedCornerShape(16.dp) // campos de formulário
    val card = 20.dp // cartões
    val sheet = 24.dp // conteúdo branco sobre o header
    val sheetLarge = 28.dp

    val sheetTop = RoundedCornerShape(topStart = sheet, topEnd = sheet)
}

/** Espaçamentos padrão (múltiplos de 4), extraídos do protótipo. */
object AppSpacing {
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val xxxl = 32.dp

    /** Margem horizontal padrão do conteúdo das telas. */
    val screenH = 16.dp

    /** Espaço reservado por baixo do conteúdo para a barra de navegação flutuante. */
    val bottomNavReserve = 92.dp
}
