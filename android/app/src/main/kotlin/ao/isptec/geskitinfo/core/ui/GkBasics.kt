package ao.isptec.geskitinfo.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ao.isptec.geskitinfo.core.theme.AppColors
import ao.isptec.geskitinfo.core.theme.AppRadius
import ao.isptec.geskitinfo.core.theme.AppType

// ---------------------------------------------------------------- GkButton

enum class GkButtonVariant {
    /** Roxo, texto branco. */
    PRIMARY,

    /** Lima, texto escuro. */
    ACCENT,

    /** Superfície suave, texto escuro, borda. */
    NEUTRAL,

    /** Só texto roxo. */
    TEXT,

    /** Só texto vermelho (acções destrutivas). */
    DANGER,
}

/** Botão pill padrão (altura ≥ 48). `onClick = null` desactiva-o. */
@Composable
fun GkButton(
    label: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    variant: GkButtonVariant = GkButtonVariant.PRIMARY,
    icon: ImageVector? = null,
    expand: Boolean = true,
) {
    val (bg, fg, border) = when (variant) {
        GkButtonVariant.PRIMARY -> Triple(AppColors.primary, Color.White, null)
        GkButtonVariant.ACCENT -> Triple(AppColors.accent, AppColors.ink, null)
        GkButtonVariant.NEUTRAL -> Triple(AppColors.surfaceAlt, AppColors.ink, AppColors.border)
        GkButtonVariant.TEXT -> Triple(Color.Transparent, AppColors.primary, null)
        GkButtonVariant.DANGER -> Triple(Color.Transparent, AppColors.danger, null)
    }
    val enabled = onClick != null
    Surface(
        onClick = { onClick?.invoke() },
        enabled = enabled,
        shape = AppRadius.chip,
        color = bg,
        contentColor = fg,
        border = border?.let { BorderStroke(1.dp, it) },
        modifier = modifier
            .then(if (expand) Modifier.fillMaxWidth() else Modifier)
            .alpha(if (enabled) 1f else 0.5f),
    ) {
        Row(
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(label, style = AppType.button.copy(color = fg), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

// ---------------------------------------------------------------- GkCard

/** Cartão padrão: superfície suave, borda fina, raio ~20. */
@Composable
fun GkCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    padding: PaddingValues = PaddingValues(14.dp),
    color: Color = AppColors.surfaceAlt,
    borderColor: Color = AppColors.border,
    radius: Dp = AppRadius.card,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(radius)
    if (onClick != null) {
        Surface(onClick = onClick, shape = shape, color = color, border = BorderStroke(1.dp, borderColor), modifier = modifier.fillMaxWidth()) {
            Column(Modifier.padding(padding), content = content)
        }
    } else {
        Surface(shape = shape, color = color, border = BorderStroke(1.dp, borderColor), modifier = modifier.fillMaxWidth()) {
            Column(Modifier.padding(padding), content = content)
        }
    }
}

/** Divisória fina usada dentro dos cartões. */
@Composable
fun GkDivider(vertical: Dp = 9.dp) {
    HorizontalDivider(Modifier.padding(vertical = vertical), thickness = 1.dp, color = AppColors.border)
}

// ---------------------------------------------------------------- GkAvatar

/** Avatar circular com iniciais (ex.: "AR" para Ana Ramos). */
@Composable
fun GkAvatar(
    initials: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    background: Color = AppColors.primarySoft,
    foreground: Color = AppColors.primary,
) {
    Box(
        modifier = modifier.size(size).background(background, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(initials.ifBlank { "?" }, style = AppType.label.copy(color = foreground, fontSize = (size.value * 0.35f).sp, lineHeight = (size.value * 0.42f).sp))
    }
}

/** Quadrado arredondado com um ícone (padrão das listas do protótipo). */
@Composable
fun GkIconBox(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp,
    radius: Dp = 12.dp,
    background: Color = AppColors.primarySoft,
    tint: Color = AppColors.primary,
) {
    Box(modifier.size(size).background(background, RoundedCornerShape(radius)), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(iconSize))
    }
}

// ---------------------------------------------------------------- GkBanner

enum class GkBannerTone { INFO, SUCCESS, WARNING, DANGER, DARK }

/** Faixa informativa (ícone + título + mensagem) com tons semânticos. */
@Composable
fun GkBanner(
    message: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    icon: ImageVector? = null,
    tone: GkBannerTone = GkBannerTone.INFO,
    action: (@Composable () -> Unit)? = null,
) {
    val (bg, fg, defIcon) = when (tone) {
        GkBannerTone.INFO -> Triple(AppColors.primarySoft, AppColors.primaryDark, Icons.Outlined.Info)
        GkBannerTone.SUCCESS -> Triple(AppColors.successSoft, AppColors.success, Icons.Outlined.CheckCircle)
        GkBannerTone.WARNING -> Triple(AppColors.warningSoft, AppColors.warning, Icons.Outlined.WarningAmber)
        GkBannerTone.DANGER -> Triple(AppColors.dangerSoft, AppColors.danger, Icons.Outlined.ErrorOutline)
        GkBannerTone.DARK -> Triple(AppColors.primaryDark, Color.White, Icons.Outlined.NotificationsActive)
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(bg, RoundedCornerShape(16.dp))
            .padding(14.dp),
    ) {
        Icon(icon ?: defIcon, contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            if (title != null) {
                Text(title, style = AppType.label.copy(color = fg, fontSize = 14.sp, lineHeight = 20.sp))
                Spacer(Modifier.height(2.dp))
            }
            Text(message, style = AppType.caption.copy(color = fg))
            if (action != null) {
                Spacer(Modifier.height(10.dp))
                action()
            }
        }
    }
}

// ---------------------------------------------------------------- GkStatusChip

/** Estilo visual de um chip de estado. */
data class ChipStyle(val label: String, val foreground: Color, val background: Color)

/** Estilos pré-definidos (mapeados a partir dos estados dos modelos). */
object ChipStyles {
    val PENDENTE = ChipStyle("PENDENTE", AppColors.primaryDark, AppColors.primarySoft)
    val DEVOLVIDO = ChipStyle("DEVOLVIDO", AppColors.success, AppColors.successSoft)
    val REPASSADO = ChipStyle("REPASSADO", AppColors.warning, AppColors.warningSoft)
    val ARQUIVADO = ChipStyle("ARQUIVADO", AppColors.inkMuted, AppColors.border)
    val NORMAL = ChipStyle("NORMAL", AppColors.success, AppColors.successSoft)
    val ATRASADA = ChipStyle("ATRASADA", AppColors.danger, AppColors.dangerSoft)
}

/** Chip de estado (pill com fundo suave e texto forte). */
@Composable
fun GkStatusChip(style: ChipStyle, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    Row(
        modifier = modifier
            .background(style.background, AppRadius.chip)
            .padding(horizontal = 10.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = style.foreground, modifier = Modifier.size(12.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(
            style.label,
            style = AppType.caption.copy(color = style.foreground, fontWeight = FontWeight.W600, fontSize = 11.sp, lineHeight = 14.sp, letterSpacing = 0.2.sp),
            maxLines = 1,
        )
    }
}

// ---------------------------------------------------------------- GkChoiceChip

/** Chip seleccionável (filtros, painel de simulação). */
@Composable
fun GkChoiceChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        shape = AppRadius.chip,
        color = if (selected) AppColors.primary else AppColors.surfaceAlt,
        border = BorderStroke(1.dp, if (selected) AppColors.primary else AppColors.border),
        modifier = modifier,
    ) {
        Text(
            label,
            style = AppType.caption.copy(color = if (selected) Color.White else AppColors.ink, fontWeight = FontWeight.W600),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}

// ---------------------------------------------------------------- Títulos, linhas, estados

/** Título de secção, com acção opcional à direita (ex.: "Ver todos"). */
@Composable
fun GkSectionTitle(title: String, modifier: Modifier = Modifier, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = AppType.h2.copy(fontSize = 16.sp, lineHeight = 22.sp), modifier = Modifier.weight(1f))
        if (actionLabel != null && onAction != null) {
            Text(
                actionLabel,
                style = AppType.label.copy(color = AppColors.primary),
                modifier = Modifier
                    .clickableRole(Role.Button, onAction)
                    .padding(vertical = 6.dp, horizontal = 4.dp),
            )
        }
    }
}

/** Linha "rótulo → valor" para painéis de detalhe. */
@Composable
fun GkInfoRow(label: String, value: String, modifier: Modifier = Modifier, icon: ImageVector? = null, valueColor: Color = AppColors.ink) {
    Row(modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = AppColors.inkMuted, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
        }
        Text(label, style = AppType.caption, modifier = Modifier.weight(4f))
        Spacer(Modifier.width(12.dp))
        Text(value, style = AppType.captionStrong.copy(fontSize = 13.sp, color = valueColor), textAlign = TextAlign.End, modifier = Modifier.weight(5f))
    }
}

/** Indicador de carregamento (simula a espera pelo "servidor" nos mocks). */
@Composable
fun GkLoading(modifier: Modifier = Modifier, message: String? = null, color: Color = AppColors.primary) {
    Column(modifier.fillMaxWidth().padding(vertical = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        CircularProgressIndicator(color = color, strokeWidth = 3.dp, modifier = Modifier.size(32.dp))
        if (message != null) {
            Spacer(Modifier.height(12.dp))
            Text(message, style = AppType.caption)
        }
    }
}

/** Estado vazio: ícone suave, título e descrição centrados. */
@Composable
fun GkEmptyState(
    title: String,
    modifier: Modifier = Modifier,
    message: String? = null,
    icon: ImageVector = Icons.Outlined.Inbox,
    action: (@Composable () -> Unit)? = null,
) {
    Column(modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(72.dp).background(AppColors.primarySoft, CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = AppColors.primary, modifier = Modifier.size(32.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(title, style = AppType.h2.copy(fontSize = 16.sp), textAlign = TextAlign.Center)
        if (message != null) {
            Spacer(Modifier.height(6.dp))
            Text(message, style = AppType.caption, textAlign = TextAlign.Center)
        }
        if (action != null) {
            Spacer(Modifier.height(16.dp))
            action()
        }
    }
}

/** Texto de erro de validação de formulário. */
@Composable
fun GkErrorText(message: String, modifier: Modifier = Modifier) {
    Text(message, style = AppType.caption.copy(color = AppColors.danger, fontWeight = FontWeight.W600), modifier = modifier)
}

/** Linha "— ou —" entre opções. */
@Composable
fun GkOrDivider(text: String = "ou") {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(Modifier.weight(1f), color = AppColors.border)
        Text(text, style = AppType.caption, modifier = Modifier.padding(horizontal = 12.dp))
        HorizontalDivider(Modifier.weight(1f), color = AppColors.border)
    }
}

/** Moldura tracejada/neutra para notas (ex.: "Registo assinado digitalmente"). */
@Composable
fun GkNote(text: String, icon: ImageVector, iconTint: Color = AppColors.success, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .border(1.dp, AppColors.borderStrong, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, style = AppType.caption, modifier = Modifier.weight(1f))
    }
}
