package ao.isptec.geskitinfo.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ao.isptec.geskitinfo.core.navigation.LocalNavigator
import ao.isptec.geskitinfo.core.theme.AppColors
import ao.isptec.geskitinfo.core.theme.AppRadius
import ao.isptec.geskitinfo.core.theme.AppSpacing
import ao.isptec.geskitinfo.core.theme.AppType

/** Atalho para `clickable` com papel semântico. */
fun Modifier.clickableRole(role: Role, onClick: () -> Unit): Modifier = clickable(role = role, onClick = onClick)

/**
 * Estrutura base de uma tela do GesKitInfo.
 *
 * Fundo roxo com [header] no topo e um painel branco de cantos superiores
 * arredondados. Opcionalmente um rodapé fixo ([footer]) e espaço reservado para
 * a barra de navegação flutuante do shell ([reserveBottomSpace]) — aplicado
 * também ao rodapé, para que a barra nunca o tape.
 */
@Composable
fun GkScreenScaffold(
    header: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    scrollable: Boolean = true,
    reserveBottomSpace: Boolean = false,
    bodyPadding: PaddingValues = PaddingValues(start = 16.dp, top = 20.dp, end = 16.dp, bottom = 24.dp),
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val navReserve = if (reserveBottomSpace) AppSpacing.bottomNavReserve else 0.dp
    Column(
        modifier
            .fillMaxSize()
            .background(AppColors.primary)
            .statusBarsPadding(),
    ) {
        header()
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(AppRadius.sheetTop)
                .background(AppColors.surface)
                .imePadding(),
        ) {
            val bodyModifier = Modifier.weight(1f).fillMaxWidth()
            if (scrollable) {
                Column(bodyModifier.verticalScroll(rememberScrollState()).padding(bodyPadding)) {
                    content()
                    if (footer == null) Spacer(Modifier.height(navReserve).navigationBarsPadding())
                }
            } else {
                Column(
                    bodyModifier
                        .padding(bodyPadding)
                        .then(if (footer == null) Modifier.padding(bottom = navReserve).navigationBarsPadding() else Modifier),
                ) { content() }
            }
            if (footer != null) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 16.dp + navReserve)
                        .navigationBarsPadding(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    content = footer,
                )
            }
        }
    }
}

/**
 * Cabeçalho roxo padrão: botão de voltar circular + título + subtítulo.
 * Usado pelas telas com navegação hierárquica.
 */
@Composable
fun GkHeader(
    title: String,
    subtitle: String? = null,
    showBack: Boolean = true,
    onBack: (() -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    val navigator = LocalNavigator.current
    Row(
        Modifier.fillMaxWidth().padding(start = 16.dp, top = 18.dp, end = 16.dp, bottom = 22.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showBack) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(AppColors.onPrimarySoft)
                    .clickable(role = Role.Button) { onBack?.invoke() ?: navigator.pop() }
                    .semantics { contentDescription = "Voltar" },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = AppType.h1.copy(color = Color.White), maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = AppType.caption.copy(color = Color.White.copy(alpha = 0.9f)),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
        if (actions != null) {
            Spacer(Modifier.width(8.dp))
            actions()
        }
    }
}

/** Botão circular de acção no cabeçalho (ícone branco sobre fundo roxo). */
@Composable
fun GkHeaderAction(icon: ImageVector, description: String, onClick: () -> Unit, showDot: Boolean = false) {
    Box(
        Modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
        if (showDot) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 9.dp, end = 9.dp)
                    .size(10.dp)
                    .background(AppColors.accent, CircleShape)
                    .border(2.dp, AppColors.primary, CircleShape),
            )
        }
    }
}

/**
 * Tela de sucesso: cabeçalho centrado (ícone em círculo, sobretítulo e título)
 * sobre o painel branco com o corpo e as [actions] no fundo.
 * Usada por S5, S11, S13, T4, T6, R4…
 */
@Composable
fun GkSuccessView(
    title: String,
    overline: String = "Operação realizada com sucesso",
    icon: ImageVector = Icons.Outlined.CheckCircle,
    iconBackground: Color = AppColors.accent,
    iconColor: Color = AppColors.ink,
    actions: (@Composable ColumnScope.() -> Unit)? = null,
    body: @Composable ColumnScope.() -> Unit,
) {
    GkScreenScaffold(
        header = {
            Column(Modifier.fillMaxWidth().padding(16.dp, 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(64.dp).background(iconBackground, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(34.dp))
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    overline.uppercase(),
                    textAlign = TextAlign.Center,
                    style = AppType.caption.copy(color = AppColors.accent, fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.W600, letterSpacing = 0.8.sp),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    title,
                    textAlign = TextAlign.Center,
                    style = AppType.h1.copy(color = Color.White, fontSize = 24.sp, lineHeight = 30.sp, letterSpacing = (-0.25).sp),
                )
            }
        },
        bodyPadding = PaddingValues(start = 16.dp, top = 20.dp, end = 16.dp, bottom = 16.dp),
        footer = actions,
        content = body,
    )
}

/** Secção de detalhe com linhas separadas por divisórias (telas de sucesso e detalhe). */
@Composable
fun GkDetailSection(rows: List<Pair<String, String>>, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .background(AppColors.surfaceAlt, RoundedCornerShape(16.dp))
            .border(1.dp, AppColors.border, RoundedCornerShape(16.dp))
            .padding(14.dp),
    ) {
        rows.forEachIndexed { i, (k, v) ->
            if (i > 0) HorizontalDivider(Modifier.padding(vertical = 11.dp), color = AppColors.border)
            Row(verticalAlignment = Alignment.Top) {
                Text(k, style = AppType.caption, modifier = Modifier.weight(4f))
                Spacer(Modifier.width(12.dp))
                Text(v, style = AppType.label.copy(fontSize = 14.sp, lineHeight = 20.sp), textAlign = TextAlign.End, modifier = Modifier.weight(5f))
            }
        }
    }
}

// ---------------------------------------------------------------- Barra de navegação flutuante

/** Item de navegação da barra flutuante. */
data class GkNavItem(val icon: ImageVector, val label: String, val badge: Boolean = false)

/**
 * Barra de navegação flutuante (pill, sombra), com botão central opcional
 * (leitura de código no solicitante, novo pedido no técnico).
 */
@Composable
fun GkBottomNav(
    items: List<GkNavItem>,
    currentIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    centerIcon: ImageVector? = null,
    centerDescription: String? = null,
    onCenter: (() -> Unit)? = null,
) {
    val half = if (centerIcon != null) (items.size + 1) / 2 else items.size
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 18.dp, shape = AppRadius.chip, ambientColor = AppColors.ink.copy(alpha = 0.2f), spotColor = AppColors.ink.copy(alpha = 0.25f)),
        shape = AppRadius.chip,
        color = AppColors.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, AppColors.border),
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { i, item ->
                if (centerIcon != null && i == half) {
                    Box(
                        Modifier
                            .padding(horizontal = 6.dp)
                            .size(52.dp)
                            .shadow(10.dp, CircleShape, spotColor = AppColors.primary)
                            .clip(CircleShape)
                            .background(AppColors.primary)
                            .clickable(role = Role.Button) { onCenter?.invoke() }
                            .semantics { if (centerDescription != null) contentDescription = centerDescription },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(centerIcon, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                }
                val selected = i == currentIndex
                val color = if (selected) AppColors.primary else AppColors.inkMuted
                Column(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(role = Role.Tab) { onSelect(i) }
                        .defaultMinSize(minHeight = 48.dp)
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box {
                        Icon(item.icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                        if (item.badge) {
                            Box(
                                Modifier
                                    .align(Alignment.TopEnd)
                                    .size(9.dp)
                                    .background(AppColors.danger, CircleShape)
                                    .border(1.5.dp, AppColors.surface, CircleShape),
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(item.label, style = AppType.caption.copy(color = color, fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.W600), maxLines = 1)
                }
            }
        }
    }
}
