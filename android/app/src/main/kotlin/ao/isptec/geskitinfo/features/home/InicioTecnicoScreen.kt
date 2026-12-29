package ao.isptec.geskitinfo.features.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ao.isptec.geskitinfo.core.di.sl
import ao.isptec.geskitinfo.core.navigation.AppRoute
import ao.isptec.geskitinfo.core.navigation.LocalNavigator
import ao.isptec.geskitinfo.core.navigation.ScanMode
import ao.isptec.geskitinfo.core.theme.AppColors
import ao.isptec.geskitinfo.core.theme.AppType
import ao.isptec.geskitinfo.core.ui.ChipStyle
import ao.isptec.geskitinfo.core.ui.ChipStyles
import ao.isptec.geskitinfo.core.ui.GkCard
import ao.isptec.geskitinfo.core.ui.GkIconBox
import ao.isptec.geskitinfo.core.ui.GkScreenScaffold
import ao.isptec.geskitinfo.core.ui.GkSectionTitle
import ao.isptec.geskitinfo.core.ui.GkStatusChip
import ao.isptec.geskitinfo.core.ui.LoadContent
import ao.isptec.geskitinfo.core.ui.rememberLoad
import ao.isptec.geskitinfo.core.utils.AppClock
import ao.isptec.geskitinfo.data.models.DeliveryStatus
import ao.isptec.geskitinfo.data.models.LoanRequest
import ao.isptec.geskitinfo.data.repositories.RequestRepository
import ao.isptec.geskitinfo.features.common.chip
import ao.isptec.geskitinfo.features.shell.ShellTab
import ao.isptec.geskitinfo.services.LocationService
import ao.isptec.geskitinfo.state.LocalAppState

/** T1 · Início do técnico DTI: pedidos registados no balcão por este técnico. */
@Composable
fun InicioTecnicoScreen(selectTab: (Int) -> Unit) {
    val nav = LocalNavigator.current
    val state = LocalAppState.current
    val location = remember { sl<LocationService>() }
    val now = AppClock.now()
    val load by rememberLoad(state.displayName) { sl<RequestRepository>().listRegisteredBy(state.displayName) }

    GkScreenScaffold(
        reserveBottomSpace = true,
        header = {
            HomeHeader(
                icon = Icons.Outlined.Badge,
                overline = "Balcão",
                locationLabel = location.currentLabel(),
                greeting = "Olá, ${state.displayName}",
                subtitle = "Atendimento no DTI",
                initials = state.initials,
                onAvatar = { selectTab(ShellTab.PERFIL) },
            )
        },
    ) {
        Text("Acções rápidas", style = AppType.h2.copy(fontSize = 16.sp))
        Spacer(Modifier.height(12.dp))
        Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickAction(Icons.Outlined.AddBox, "Registar pedido", { nav.push(AppRoute.ComporPedido()) })
            QuickAction(Icons.Outlined.Inbox, "Receber", { nav.push(AppRoute.Scan(ScanMode.RECEBER)) })
            QuickAction(Icons.Outlined.Place, "Locais", { selectTab(ShellTab.TERCEIRO) })
        }
        Spacer(Modifier.height(20.dp))
        LoadContent(load) { reqs ->
            val active = reqs.filter { it.isActive }
            val late = active.count { it.deliveryStatusAt(now) == DeliveryStatus.ATRASADA }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Counter("Activos", active.size, Modifier.weight(1f))
                Counter("Atrasados", late, Modifier.weight(1f), danger = late > 0)
                Counter("Registados", reqs.size, Modifier.weight(1f))
            }
            Spacer(Modifier.height(20.dp))
            GkSectionTitle("Pedidos registados no balcão")
            Spacer(Modifier.height(10.dp))
            if (reqs.isEmpty()) {
                Text("Sem pedidos registados.", style = AppType.caption)
            } else {
                reqs.forEach { r ->
                    RequestRow(r, now) { nav.push(AppRoute.DetalhePedido(r.id)) }
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun Counter(label: String, value: Int, modifier: Modifier, danger: Boolean = false) {
    GkCard(modifier = modifier, padding = androidx.compose.foundation.layout.PaddingValues(12.dp)) {
        Text("$value", style = AppType.h1.copy(color = if (danger) AppColors.danger else AppColors.primary))
        Text(label, style = AppType.caption)
    }
}

@Composable
internal fun RequestRow(request: LoanRequest, now: java.time.LocalDateTime, onClick: () -> Unit) {
    val atrasada = request.isActive && request.deliveryStatusAt(now) == DeliveryStatus.ATRASADA
    val chip: ChipStyle = if (atrasada) ChipStyles.ATRASADA else request.status.chip
    GkCard(onClick = onClick, radius = 16.dp, padding = androidx.compose.foundation.layout.PaddingValues(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GkIconBox(Icons.Outlined.Inventory2)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(request.summary, style = AppType.label.copy(fontSize = 14.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Text("${request.code} • ${request.responsible}", style = AppType.caption, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.width(8.dp))
            GkStatusChip(chip, Modifier.padding(start = 2.dp))
        }
    }
}
