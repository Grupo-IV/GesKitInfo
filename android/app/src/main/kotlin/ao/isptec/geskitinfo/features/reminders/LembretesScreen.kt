package ao.isptec.geskitinfo.features.reminders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ao.isptec.geskitinfo.core.di.sl
import ao.isptec.geskitinfo.core.navigation.AppRoute
import ao.isptec.geskitinfo.core.navigation.LocalNavigator
import ao.isptec.geskitinfo.core.theme.AppColors
import ao.isptec.geskitinfo.core.theme.AppType
import ao.isptec.geskitinfo.core.ui.GkBanner
import ao.isptec.geskitinfo.core.ui.GkBannerTone
import ao.isptec.geskitinfo.core.ui.GkCard
import ao.isptec.geskitinfo.core.ui.GkEmptyState
import ao.isptec.geskitinfo.core.ui.GkHeader
import ao.isptec.geskitinfo.core.ui.GkIconBox
import ao.isptec.geskitinfo.core.ui.GkScreenScaffold
import ao.isptec.geskitinfo.core.ui.LoadContent
import ao.isptec.geskitinfo.core.ui.rememberLoad
import ao.isptec.geskitinfo.core.utils.AppClock
import ao.isptec.geskitinfo.core.utils.DatePt
import ao.isptec.geskitinfo.data.models.DeliveryStatus
import ao.isptec.geskitinfo.data.models.Reminder
import ao.isptec.geskitinfo.data.models.ReminderLevel
import ao.isptec.geskitinfo.data.repositories.ReminderRepository
import ao.isptec.geskitinfo.data.repositories.RequestRepository
import ao.isptec.geskitinfo.features.common.isMine
import ao.isptec.geskitinfo.services.LocationService
import ao.isptec.geskitinfo.state.LocalAppState

/**
 * X1 / X1t · Lembretes de devolução (F4).
 *
 * Mostra só os lembretes dos pedidos **activos sob a minha responsabilidade**
 * (antes apareciam também pedidos de outras pessoas ou já devolvidos) e aplica a
 * regra do enunciado: fora do ISPTEC só os pedidos ATRASADA geram lembrete.
 */
@Composable
fun LembretesScreen(inShell: Boolean = false) {
    val nav = LocalNavigator.current
    val state = LocalAppState.current
    val location = remember { sl<LocationService>() }
    val inside = location.isInsideIsptec

    val load by rememberLoad(state.displayName, state.simLocation) {
        val now = AppClock.now()
        val mine = sl<RequestRepository>().listForResponsible(state.displayName)
            .filter { it.isActive && it.isMine(state) }
        val seeded = sl<ReminderRepository>().all().associateBy { it.requestId }
        mine.map { r ->
            val atrasada = r.deliveryStatusAt(now) == DeliveryStatus.ATRASADA
            seeded[r.id]?.takeIf { (it.level == ReminderLevel.ATRASADA) == atrasada } ?: Reminder(
                id = "gen-${r.id}",
                requestId = r.id,
                title = if (atrasada) "Devolução em atraso — ${r.code}" else "Por devolver — ${r.code}",
                message = if (atrasada) "O prazo de ${r.summary} terminou a ${DatePt.dayMonth(r.dueAt)}. Devolva o quanto antes; foi enviado um email."
                else "${r.summary}: devolva no DTI até ${DatePt.dateTime(r.dueAt)}.",
                level = if (atrasada) ReminderLevel.ATRASADA else ReminderLevel.INFO,
                createdAt = now,
                viaEmail = atrasada,
            )
        }
            .filter { inside || it.level == ReminderLevel.ATRASADA }
            .sortedWith(compareByDescending<Reminder> { it.level == ReminderLevel.ATRASADA }.thenByDescending { it.createdAt })
    }

    GkScreenScaffold(
        reserveBottomSpace = inShell,
        scrollable = false,
        header = { GkHeader("Lembretes", if (state.isTecnico) "DTI — avisos (F4)" else "Devolução (F4)", showBack = !inShell) },
    ) {
        GkBanner(
            tone = if (inside) GkBannerTone.INFO else GkBannerTone.WARNING,
            title = "Local detectado: ${location.currentLabel()}",
            message = if (inside) "Está num local do ISPTEC. Os lembretes de devolução ficam activos."
            else "Fora do ISPTEC. Só pedidos ATRASADA geram lembretes (notificação + email).",
        )
        Spacer(Modifier.height(16.dp))
        LoadContent(load) { list ->
            Box(Modifier.weight(1f).fillMaxWidth()) {
                if (list.isEmpty()) {
                    GkEmptyState("Sem lembretes", message = "Não há devoluções a recordar.", icon = Icons.Rounded.NotificationsNone)
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(list, key = { it.id }) { r -> ReminderCard(r) { nav.push(AppRoute.DetalhePedido(r.requestId)) } }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReminderCard(reminder: Reminder, onClick: () -> Unit) {
    val atrasada = reminder.level == ReminderLevel.ATRASADA
    GkCard(onClick = onClick, radius = 16.dp) {
        Row(verticalAlignment = Alignment.Top) {
            GkIconBox(
                if (atrasada) Icons.Outlined.WarningAmber else Icons.Outlined.NotificationsActive,
                size = 40.dp,
                iconSize = 20.dp,
                background = if (atrasada) AppColors.dangerSoft else AppColors.primarySoft,
                tint = if (atrasada) AppColors.danger else AppColors.primaryDark,
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(reminder.title, style = AppType.label.copy(fontSize = 14.sp), modifier = Modifier.weight(1f))
                    if (reminder.viaEmail) Icon(Icons.Outlined.Mail, contentDescription = "Enviado por email", tint = AppColors.inkMuted, modifier = Modifier.size(16.dp))
                }
                Spacer(Modifier.height(4.dp))
                Text(reminder.message, style = AppType.caption)
                Spacer(Modifier.height(6.dp))
                Text(DatePt.dateTime(reminder.createdAt), style = AppType.caption)
            }
        }
    }
}
