package ao.isptec.geskitinfo.features.help_routing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ao.isptec.geskitinfo.core.di.sl
import ao.isptec.geskitinfo.core.navigation.AppRoute
import ao.isptec.geskitinfo.core.navigation.LocalNavigator
import ao.isptec.geskitinfo.core.theme.AppColors
import ao.isptec.geskitinfo.core.theme.AppType
import ao.isptec.geskitinfo.core.ui.GkAvatar
import ao.isptec.geskitinfo.core.ui.GkBanner
import ao.isptec.geskitinfo.core.ui.GkBannerTone
import ao.isptec.geskitinfo.core.ui.GkButton
import ao.isptec.geskitinfo.core.ui.GkButtonVariant
import ao.isptec.geskitinfo.core.ui.GkCard
import ao.isptec.geskitinfo.core.ui.GkDivider
import ao.isptec.geskitinfo.core.ui.GkEmptyState
import ao.isptec.geskitinfo.core.ui.GkHeader
import ao.isptec.geskitinfo.core.ui.GkInfoRow
import ao.isptec.geskitinfo.core.ui.GkScreenScaffold
import ao.isptec.geskitinfo.core.ui.GkSectionTitle
import ao.isptec.geskitinfo.core.ui.GkStatusChip
import ao.isptec.geskitinfo.core.ui.LoadContent
import ao.isptec.geskitinfo.core.ui.rememberLoad
import ao.isptec.geskitinfo.core.utils.AppClock
import ao.isptec.geskitinfo.core.utils.DatePt
import ao.isptec.geskitinfo.core.utils.initialsOf
import ao.isptec.geskitinfo.data.models.HelpDelegation
import ao.isptec.geskitinfo.data.models.HelpStatus
import ao.isptec.geskitinfo.data.models.LoanRequest
import ao.isptec.geskitinfo.data.repositories.HelpRepository
import ao.isptec.geskitinfo.data.repositories.RequestRepository
import ao.isptec.geskitinfo.features.common.chip
import ao.isptec.geskitinfo.features.common.deliveryChip
import ao.isptec.geskitinfo.services.LocalMessenger
import ao.isptec.geskitinfo.state.LocalAppState
import kotlinx.coroutines.launch

private data class HelpItem(val help: HelpDelegation, val request: LoanRequest?)

/**
 * R0 · Painel do Ajudador — os pedidos de ajuda que **eu** recebi.
 *
 * O Ajudador aceita ou recusa cada pedido; depois de aceitar, conclui a ajuda
 * entregando ao DTI ou devolvendo ao solicitante (R2 → R3 → R4). A
 * responsabilidade pelos equipamentos continua sempre do solicitante.
 */
@Composable
fun PainelAjudadorScreen() {
    val nav = LocalNavigator.current
    val state = LocalAppState.current
    val messenger = LocalMessenger.current
    val scope = rememberCoroutineScope()
    val helps = remember { sl<HelpRepository>() }
    var refresh by remember { mutableIntStateOf(0) }
    var busyId by remember { mutableStateOf<String?>(null) }
    var toDecline by remember { mutableStateOf<HelpItem?>(null) }

    val load by rememberLoad(state.displayName, refresh) {
        val reqs = sl<RequestRepository>()
        helps.forAjudador(state.displayName).map { HelpItem(it, reqs.byId(it.requestId).valueOrNull) }
    }

    fun act(item: HelpItem, accept: Boolean) {
        busyId = item.help.requestId
        scope.launch {
            val res = if (accept) helps.accept(item.help.requestId) else helps.decline(item.help.requestId)
            res.fold(
                ok = {
                    messenger.show(if (accept) "Aceitou ajudar ${item.help.solicitante}." else "Pedido de ajuda recusado.")
                    if (accept) nav.push(AppRoute.AjudaRecebida(item.help.requestId)) else refresh++
                },
                err = { messenger.show(it); refresh++ },
            )
            busyId = null
        }
    }

    GkScreenScaffold(header = { GkHeader("Painel do Ajudador", "Pedidos de ajuda recebidos") }) {
        LoadContent(load) { items ->
            val pendentes = items.filter { it.help.status == HelpStatus.PENDENTE }
            val emCurso = items.filter { it.help.status == HelpStatus.ACEITE }
            val historico = items.filter { !it.help.status.isActive }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Counter("Por aceitar", pendentes.size, AppColors.warning, Modifier.weight(1f))
                Counter("Em curso", emCurso.size, AppColors.primary, Modifier.weight(1f))
                Counter("Concluídas", historico.size, AppColors.success, Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
            GkBanner(
                tone = GkBannerTone.INFO,
                title = "Como funciona",
                message = "Um colega pede-lhe para devolver os equipamentos dele. Só pode entregá-los ao DTI ou devolvê-los ao solicitante — a responsabilidade continua do solicitante.",
            )

            if (items.isEmpty()) {
                Spacer(Modifier.height(12.dp))
                GkEmptyState(
                    "Sem pedidos de ajuda",
                    message = "Quando um colega lhe pedir ajuda para devolver (Detalhe do pedido → \"Pedir ajuda\"), o pedido aparece aqui.",
                    icon = Icons.Outlined.VolunteerActivism,
                )
                return@LoadContent
            }

            if (pendentes.isNotEmpty()) {
                Spacer(Modifier.height(20.dp))
                GkSectionTitle("Por aceitar (${pendentes.size})")
                pendentes.forEach { item ->
                    Spacer(Modifier.height(10.dp))
                    HelpCard(item) {
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            GkButton(
                                if (busyId == item.help.requestId) "A enviar…" else "Aceitar",
                                icon = Icons.Rounded.Check,
                                onClick = if (busyId != null) null else ({ act(item, accept = true) }),
                                modifier = Modifier.weight(1f),
                            )
                            GkButton(
                                "Recusar",
                                icon = Icons.Rounded.Close,
                                variant = GkButtonVariant.NEUTRAL,
                                onClick = if (busyId != null) null else ({ toDecline = item }),
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
            if (emCurso.isNotEmpty()) {
                Spacer(Modifier.height(20.dp))
                GkSectionTitle("Em curso (${emCurso.size})")
                emCurso.forEach { item ->
                    Spacer(Modifier.height(10.dp))
                    HelpCard(item) {
                        Spacer(Modifier.height(12.dp))
                        GkButton(
                            "Concluir ajuda",
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            onClick = { nav.push(AppRoute.AjudaRecebida(item.help.requestId)) },
                        )
                    }
                }
            }
            if (historico.isNotEmpty()) {
                Spacer(Modifier.height(20.dp))
                GkSectionTitle("Histórico")
                historico.forEach { item ->
                    Spacer(Modifier.height(10.dp))
                    HelpCard(item)
                }
            }
        }
    }

    toDecline?.let { item ->
        AlertDialog(
            onDismissRequest = { toDecline = null },
            title = { Text("Recusar pedido de ajuda?") },
            text = { Text("${item.help.solicitante} poderá pedir ajuda a outro colega. O pedido ${item.request?.code ?: "#" + item.help.requestId} continua sob responsabilidade dele(a).") },
            confirmButton = {
                TextButton(onClick = { toDecline = null; act(item, accept = false) }) { Text("Recusar", color = AppColors.danger) }
            },
            dismissButton = { TextButton(onClick = { toDecline = null }) { Text("Voltar") } },
            containerColor = AppColors.surface,
        )
    }
}

@Composable
private fun Counter(label: String, value: Int, color: androidx.compose.ui.graphics.Color, modifier: Modifier) {
    GkCard(modifier = modifier, padding = PaddingValues(12.dp)) {
        Text("$value", style = AppType.h1.copy(color = color))
        Text(label, style = AppType.caption, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun HelpCard(item: HelpItem, actions: @Composable () -> Unit = {}) {
    val r = item.request
    GkCard(radius = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GkAvatar(initialsOf(item.help.solicitante))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(item.help.solicitante, style = AppType.label.copy(fontSize = 14.sp))
                Text(
                    "Pedido ${r?.code ?: "#" + item.help.requestId}${r?.let { " • " + it.summary } ?: ""}",
                    style = AppType.caption,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            GkStatusChip(item.help.status.chip)
        }
        if (r != null) {
            GkDivider(10.dp)
            GkInfoRow("Equipamentos", "${r.equipmentCodes.size}")
            if (item.help.status.isActive) GkInfoRow("Devolver até", DatePt.dateTime(r.dueAt))
            r.deliveryChip(AppClock.now())?.takeIf { item.help.status.isActive }?.let { chip ->
                Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Entrega", style = AppType.caption, modifier = Modifier.weight(1f))
                    GkStatusChip(chip)
                }
            }
            GkInfoRow("Pedido em", DatePt.dateTime(item.help.createdAt))
        }
        actions()
    }
}
