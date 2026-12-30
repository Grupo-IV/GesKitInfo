package ao.isptec.geskitinfo.features.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.SyncAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ao.isptec.geskitinfo.core.di.sl
import ao.isptec.geskitinfo.core.navigation.AppRoute
import ao.isptec.geskitinfo.core.navigation.LocalNavigator
import ao.isptec.geskitinfo.core.navigation.ScanMode
import ao.isptec.geskitinfo.core.navigation.rememberRetained
import ao.isptec.geskitinfo.core.theme.AppColors
import ao.isptec.geskitinfo.core.theme.AppType
import ao.isptec.geskitinfo.core.ui.ChipStyles
import ao.isptec.geskitinfo.core.ui.GkHeaderAction
import ao.isptec.geskitinfo.core.ui.GkIconBox
import ao.isptec.geskitinfo.core.ui.GkScreenScaffold
import ao.isptec.geskitinfo.core.ui.GkSectionTitle
import ao.isptec.geskitinfo.core.ui.GkStatusChip
import ao.isptec.geskitinfo.core.ui.LoadContent
import ao.isptec.geskitinfo.core.ui.rememberLoad
import ao.isptec.geskitinfo.core.utils.AppClock
import ao.isptec.geskitinfo.data.models.DeliveryStatus
import ao.isptec.geskitinfo.data.models.HelpStatus
import ao.isptec.geskitinfo.data.models.LoanRequest
import ao.isptec.geskitinfo.data.repositories.HelpRepository
import ao.isptec.geskitinfo.data.repositories.RequestRepository
import ao.isptec.geskitinfo.features.common.isMine
import ao.isptec.geskitinfo.features.shell.ShellTab
import ao.isptec.geskitinfo.services.LocationService
import ao.isptec.geskitinfo.services.NotificationService
import ao.isptec.geskitinfo.state.LocalAppState
import ao.isptec.geskitinfo.state.SimLocation

private class HomeData(val pending: List<LoanRequest>, val helpsToDo: Int)

/** Guarda o último local para o qual já se mostrou o lembrete F4 (evita repetir). */
private class ReminderMemo { var lastLocation: SimLocation? = null }

/** S1 · Início do solicitante. */
@Composable
fun InicioSolicitanteScreen(selectTab: (Int) -> Unit) {
    val nav = LocalNavigator.current
    val state = LocalAppState.current
    val location = remember { sl<LocationService>() }
    val notifications = remember { sl<NotificationService>() }
    val memo = rememberRetained("reminderMemo") { ReminderMemo() }
    val now = AppClock.now()

    val load by rememberLoad(state.displayName) {
        val all = sl<RequestRepository>().listForResponsible(state.displayName)
        val helps = sl<HelpRepository>().forAjudador(state.displayName)
        // Só conta como "pendente" o que está activo e sob a minha responsabilidade.
        HomeData(
            pending = all.filter { it.isActive && it.isMine(state) },
            helpsToDo = helps.count { it.status == HelpStatus.PENDENTE || it.status == HelpStatus.ACEITE },
        )
    }

    // F4 — lembrete simulado ao chegar a um local (uma vez por mudança de local).
    val data = (load as? ao.isptec.geskitinfo.core.ui.Load.Ready)?.value
    LaunchedEffect(state.simLocation, data) {
        if (data == null || memo.lastLocation == state.simLocation) return@LaunchedEffect
        memo.lastLocation = state.simLocation
        val atrasados = data.pending.filter { it.deliveryStatusAt(now) == DeliveryStatus.ATRASADA }
        when {
            location.isAtDti && data.pending.isNotEmpty() ->
                notifications.showReminder("Está no DTI: tem ${data.pending.size} pedido(s) por devolver.")
            !location.isInsideIsptec && atrasados.isNotEmpty() ->
                notifications.showReminder("Pedido ${atrasados.first().code} ATRASADA — enviámos-lhe também um email.")
        }
    }

    GkScreenScaffold(
        reserveBottomSpace = true,
        header = {
            HomeHeader(
                icon = Icons.Outlined.Place,
                overline = "Local detectado",
                locationLabel = location.currentLabel(),
                greeting = "Olá, ${state.displayName}",
                subtitle = "Equipamentos por devolver no seu nome",
                initials = state.initials,
                onAvatar = { selectTab(ShellTab.PERFIL) },
            ) {
                GkHeaderAction(Icons.Rounded.NotificationsNone, "Alertas", onClick = { selectTab(ShellTab.TERCEIRO) })
            }
        },
    ) {
        LoadContent(load) { d ->
            val atrasados = d.pending.filter { it.deliveryStatusAt(now) == DeliveryStatus.ATRASADA }
            if (location.isAtDti && d.pending.isNotEmpty()) {
                LembreteCard(onVerPedidos = { selectTab(ShellTab.PEDIDOS) })
                Spacer(Modifier.height(20.dp))
            }
            if (d.helpsToDo > 0) {
                AjudaCard(count = d.helpsToDo, onClick = { nav.push(AppRoute.PainelAjudador) })
                Spacer(Modifier.height(20.dp))
            }
            Text("Acções rápidas", style = AppType.h2.copy(fontSize = 16.sp))
            Spacer(Modifier.height(12.dp))
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickAction(Icons.Rounded.QrCodeScanner, "Levantar", { nav.push(AppRoute.Scan(ScanMode.LEVANTAR)) })
                QuickAction(Icons.AutoMirrored.Outlined.ReceiptLong, "Meus pedidos", { selectTab(ShellTab.PEDIDOS) })
                QuickAction(Icons.Rounded.SyncAlt, "Receber repasse", { nav.push(AppRoute.Scan(ScanMode.REPASSE)) })
                QuickAction(Icons.Outlined.VolunteerActivism, "Ajudar", { nav.push(AppRoute.PainelAjudador) }, badge = d.helpsToDo)
            }
            Spacer(Modifier.height(20.dp))
            atrasados.forEach { r ->
                AtrasadaCard(r) { nav.push(AppRoute.DetalhePedido(r.id)) }
                Spacer(Modifier.height(12.dp))
            }
            if (atrasados.isNotEmpty()) Spacer(Modifier.height(8.dp))
            GkSectionTitle("Pedidos pendentes", actionLabel = "Ver todos", onAction = { selectTab(ShellTab.PEDIDOS) })
            Spacer(Modifier.height(12.dp))
            if (d.pending.isEmpty()) {
                Text("Sem pedidos pendentes. Leia o código do pedido no DTI para levantar equipamentos.", style = AppType.caption)
            } else {
                d.pending.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEach { r ->
                            PendingCard(r, atrasada = r.deliveryStatusAt(now) == DeliveryStatus.ATRASADA, Modifier.weight(1f)) {
                                nav.push(AppRoute.DetalhePedido(r.id))
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun LembreteCard(onVerPedidos: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(AppColors.primary, RoundedCornerShape(16.dp)).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text("Lembrete F4 • Está no DTI", style = AppType.caption.copy(color = Color.White.copy(alpha = 0.9f), fontWeight = FontWeight.W600))
            Spacer(Modifier.height(6.dp))
            Text("Tem equipamentos por devolver", style = AppType.h2.copy(color = Color.White, fontSize = 16.sp))
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier
                    .clip(CircleShape)
                    .background(AppColors.accent)
                    .clickable(role = Role.Button, onClick = onVerPedidos)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.AutoMirrored.Rounded.Reply, contentDescription = null, tint = AppColors.ink, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Ver pedidos", style = AppType.label)
            }
        }
        GkIconBox(Icons.Outlined.Inventory2, size = 64.dp, iconSize = 32.dp, radius = 14.dp, background = Color.White.copy(alpha = 0.14f), tint = Color.White)
    }
}

@Composable
private fun AjudaCard(count: Int, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(16.dp), color = AppColors.warningSoft, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            GkIconBox(Icons.Outlined.VolunteerActivism, size = 40.dp, iconSize = 20.dp, background = Color.White, tint = AppColors.warning)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Painel do Ajudador", style = AppType.label.copy(color = AppColors.warning))
                Text(
                    if (count == 1) "Tem 1 pedido de ajuda para tratar" else "Tem $count pedidos de ajuda para tratar",
                    style = AppType.caption.copy(color = AppColors.ink),
                )
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = AppColors.warning)
        }
    }
}

@Composable
private fun AtrasadaCard(request: LoanRequest, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(16.dp), color = AppColors.primaryDark, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            GkIconBox(Icons.Outlined.WarningAmber, size = 40.dp, iconSize = 20.dp, background = AppColors.dangerSoft, tint = AppColors.danger)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Pedido ${request.code} • ATRASADA", style = AppType.label.copy(color = Color.White))
                Text(
                    "${request.summary} • toque para devolver",
                    style = AppType.caption.copy(color = Color.White.copy(alpha = 0.85f)),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(Modifier.size(32.dp).background(AppColors.primary, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun PendingCard(request: LoanRequest, atrasada: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = AppColors.surfaceAlt,
        border = BorderStroke(1.dp, AppColors.border),
        modifier = modifier,
    ) {
        Column(Modifier.padding(10.dp)) {
            Box(Modifier.fillMaxWidth().height(56.dp).background(AppColors.primarySoft, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.Inventory2, contentDescription = null, tint = AppColors.primary, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.height(8.dp))
            Text(request.summary, style = AppType.label.copy(fontSize = 14.sp, lineHeight = 20.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(request.code, style = AppType.code.copy(fontSize = 12.sp, color = AppColors.inkMuted), modifier = Modifier.weight(1f))
                GkStatusChip(if (atrasada) ChipStyles.ATRASADA else ChipStyles.PENDENTE)
            }
        }
    }
}
