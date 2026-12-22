package ao.isptec.geskitinfo.features.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ao.isptec.geskitinfo.core.theme.AppColors
import ao.isptec.geskitinfo.core.theme.AppType
import ao.isptec.geskitinfo.core.ui.GkAvatar

/** Cabeçalho das telas de Início: ícone + rótulo do local, acções, saudação. */
@Composable
internal fun HomeHeader(
    icon: ImageVector,
    overline: String,
    locationLabel: String,
    greeting: String,
    subtitle: String,
    initials: String,
    onAvatar: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Column(Modifier.fillMaxWidth().padding(start = 16.dp, top = 18.dp, end = 16.dp, bottom = 22.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(36.dp).background(AppColors.onPrimarySoft, CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(overline, style = AppType.caption.copy(color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp, fontWeight = FontWeight.W600))
                Text(locationLabel, style = AppType.label.copy(color = Color.White, fontSize = 14.sp, lineHeight = 20.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            actions()
            GkAvatar(
                initials = initials,
                background = Color.White.copy(alpha = 0.18f),
                foreground = Color.White,
                modifier = Modifier.clip(CircleShape).clickable(role = Role.Button, onClick = onAvatar),
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(greeting, style = AppType.h1.copy(color = Color.White, fontSize = 24.sp, lineHeight = 30.sp, letterSpacing = (-0.25).sp))
        Text(subtitle, style = AppType.caption.copy(color = Color.White.copy(alpha = 0.9f)))
    }
}

/** Botão de "Acções rápidas" (ícone + rótulo em cartão). */
@Composable
internal fun RowScope.QuickAction(icon: ImageVector, label: String, onClick: () -> Unit, badge: Int = 0) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = AppColors.surfaceAlt,
        border = BorderStroke(1.dp, AppColors.border),
        modifier = Modifier.weight(1f).fillMaxHeight(),
    ) {
        Column(Modifier.padding(vertical = 12.dp, horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box {
                Icon(icon, contentDescription = null, tint = AppColors.primary, modifier = Modifier.size(22.dp))
                if (badge > 0) {
                    Box(
                        Modifier.align(Alignment.TopEnd).padding(start = 14.dp).size(16.dp).background(AppColors.danger, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) { Text("$badge", style = AppType.caption.copy(color = Color.White, fontSize = 10.sp, lineHeight = 12.sp, fontWeight = FontWeight.W700)) }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                label,
                textAlign = TextAlign.Center,
                style = AppType.caption.copy(fontWeight = FontWeight.W600, color = AppColors.ink, fontSize = 11.sp, lineHeight = 14.sp),
                maxLines = 2,
            )
        }
    }
}
