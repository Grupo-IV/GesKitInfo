package ao.isptec.geskitinfo.features.requests

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.AssignmentReturn
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.SyncAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ao.isptec.geskitinfo.core.di.sl
import ao.isptec.geskitinfo.core.navigation.AppRoute
import ao.isptec.geskitinfo.core.navigation.EquipmentArgs
import ao.isptec.geskitinfo.core.navigation.LocalNavigator
import ao.isptec.geskitinfo.core.theme.AppColors
import ao.isptec.geskitinfo.core.theme.AppFonts
import ao.isptec.geskitinfo.core.theme.AppType
import ao.isptec.geskitinfo.core.ui.GkBanner
import ao.isptec.geskitinfo.core.ui.GkBannerTone
import ao.isptec.geskitinfo.core.ui.GkButton
import ao.isptec.geskitinfo.core.ui.GkButtonVariant
import ao.isptec.geskitinfo.core.ui.GkCard
import ao.isptec.geskitinfo.core.ui.GkChoiceChip
import ao.isptec.geskitinfo.core.ui.GkDivider
import ao.isptec.geskitinfo.core.ui.GkEmptyState
import ao.isptec.geskitinfo.core.ui.GkEquipmentTile
import ao.isptec.geskitinfo.core.ui.GkHeader
import ao.isptec.geskitinfo.core.ui.GkIconBox
import ao.isptec.geskitinfo.core.ui.GkInfoRow
import ao.isptec.geskitinfo.core.ui.GkScreenScaffold
import ao.isptec.geskitinfo.core.ui.GkSectionTitle
import ao.isptec.geskitinfo.core.ui.GkStatusChip
import ao.isptec.geskitinfo.core.ui.GkTimeline
import ao.isptec.geskitinfo.core.ui.GkTimelineEntry
import ao.isptec.geskitinfo.core.ui.LoadContent
import ao.isptec.geskitinfo.core.ui.rememberLoad
import ao.isptec.geskitinfo.core.utils.AppClock
import ao.isptec.geskitinfo.core.utils.DatePt
import ao.isptec.geskitinfo.data.models.HelpStatus
import ao.isptec.geskitinfo.data.models.LoanRequest
import ao.isptec.geskitinfo.data.models.RequestStatus
import ao.isptec.geskitinfo.data.repositories.HelpRepository
import ao.isptec.geskitinfo.data.repositories.RequestRepository
import ao.isptec.geskitinfo.features.common.chip
import ao.isptec.geskitinfo.features.common.deliveryChip
import ao.isptec.geskitinfo.features.common.equipmentsOf
import ao.isptec.geskitinfo.features.common.isMine
import ao.isptec.geskitinfo.features.common.vector
import ao.isptec.geskitinfo.state.LocalAppState

private enum class Filtro(val label: String, val matches: (LoanRequest) -> Boolean) {
    TODOS("Todos", { true }),
    PENDENTES("Pendentes", { it.status == RequestStatus.PENDENTE }),
    REPASSADOS("Repassados", { it.status == RequestStatus.REPASSADO }),
    DEVOLVIDOS("Devolvidos", { it.status == RequestStatus.DEVOLVIDO || it.status == RequestStatus.ARQUIVADO }),
}

/** S6 / S6t · Meus pedidos (F6). */
@Composable
fun MeusPedidosScreen(inShell: Boolean = false) {
    val nav = LocalNavigator.current
    val state = LocalAppState.current
    var filtro by rememberSaveable { mutableStateOf(Filtro.TODOS) }
    val load by rememberLoad(state.displayName) { sl<RequestRepository>().listForResponsible(state.displayName) }

    GkScreenScaffold(
        reserveBottomSpace = inShell,
        scrollable = false,
        header = { GkHeader("Meus pedidos", if (state.isTecnico) "Técnico DTI (F6)" else "Histórico (F6)", showBack = !inShell) },
    ) {
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Filtro.entries.forEach { f -> GkChoiceChip(f.label, selected = filtro == f, onClick = { filtro = f }) }
        }
        Spacer(Modifier.height(12.dp))
        LoadContent(load) { all ->
            val list = all.filter(filtro.matches)
            Box(Modifier.weight(1f).fillMaxWidth()) {
                if (list.isEmpty()) {
                    GkEmptyState("Sem pedidos", message = "Não há pedidos neste filtro.")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(list, key = { it.id }) { r -> PedidoCard(r, mine = r.isMine(state)) { nav.push(AppRoute.DetalhePedido(r.id)) } }
                    }
                }
            }
        }
    }
}

@Composable
private fun PedidoCard(request: LoanRequest, mine: Boolean, onClick: () -> Unit) {
    val delivery = request.deliveryChip(AppClock.now())
    GkCard(onClick = onClick, radius = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GkIconBox(Icons.Outlined.Inventory2)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(request.summary, style = AppType.label.copy(fontSize = 14.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(3.dp))
                val extra = if (!mine) " • com ${request.responsible}" else ""
                Text("${request.code} • ${DatePt.date(request.createdAt)}$extra", style = AppType.caption, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                GkStatusChip(request.status.chip)
                if (delivery != null) {
                    Spacer(Modifier.height(4.dp))
                    GkStatusChip(delivery)
                }
            }
        }
    }
}

/** S7 · Detalhe do pedido (F7) — todas as variantes de estado. */
@Composable
fun DetalhePedidoScreen(requestId: String) {
    val nav = LocalNavigator.current
    val state = LocalAppState.current
    val me = state.displayName
    val load by rememberLoad(requestId) {
        val r = sl<RequestRepository>().byId(requestId).getOrThrow()
        Triple(r, equipmentsOf(r), sl<HelpRepository>().forRequest(r.id))
    }

    GkScreenScaffold(header = { GkHeader("Detalhe do pedido", "Rastreio e estado (F7)") }) {
        LoadContent(load) { (r, eqs, help) ->
            val delivery = r.deliveryChip(AppClock.now())
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(r.code, style = AppType.h1.copy(fontFamily = AppFonts.mono, fontSize = 22.sp), modifier = Modifier.weight(1f))
                GkStatusChip(r.status.chip)
                if (delivery != null) {
                    Spacer(Modifier.width(6.dp))
                    GkStatusChip(delivery)
                }
            }
            Spacer(Modifier.height(14.dp))
            GkCard {
                GkInfoRow("Data/hora do pedido", DatePt.dateTime(r.createdAt))
                GkDivider()
                GkInfoRow("Solicitante", r.requesterName)
                GkDivider()
                GkInfoRow("Técnico que registou", r.technicianName)
                GkDivider()
                GkInfoRow("Responsável actual", r.responsible)
                GkDivider()
                GkInfoRow("Devolução prevista", DatePt.dateTime(r.dueAt))
                r.transferredToName?.let {
                    GkDivider()
                    GkInfoRow("Repassado a", it)
                }
                r.returnedAt?.let {
                    GkDivider()
                    GkInfoRow("Devolvido em", DatePt.dateTime(it))
                    GkDivider()
                    GkInfoRow("Recebido por", r.receivedBy ?: "—")
                }
            }
            if (help != null && (help.status.isActive || r.isActive)) {
                Spacer(Modifier.height(12.dp))
                GkBanner(
                    tone = if (help.status.isActive) GkBannerTone.INFO else GkBannerTone.WARNING,
                    title = "Ajudador: ${help.ajudador} • ${help.status.label}",
                    message = when (help.status) {
                        HelpStatus.PENDENTE -> "O pedido de ajuda aguarda aceitação no Painel do Ajudador."
                        HelpStatus.ACEITE -> "O Ajudador tem os equipamentos e vai entregá-los ao DTI ou devolvê-los. A responsabilidade continua de ${help.solicitante}."
                        HelpStatus.RECUSADA -> "O Ajudador recusou. Pode pedir ajuda a outro colega."
                        HelpStatus.DEVOLVIDO_SOLICITANTE -> "Os equipamentos voltaram a ${help.solicitante}."
                        HelpStatus.CANCELADA -> "O pedido de ajuda foi cancelado."
                        HelpStatus.ENTREGUE_DTI -> "Entregue ao DTI pelo Ajudador."
                    },
                )
            }
            if (r.pickedUp && r.isActive && !r.isMine(state) && r.requesterName == me) {
                Spacer(Modifier.height(12.dp))
                GkBanner(tone = GkBannerTone.INFO, message = "Este pedido foi repassado: a responsabilidade de devolução é agora de ${r.responsible}.")
            }
            Spacer(Modifier.height(20.dp))
            GkSectionTitle("Equipamentos (${eqs.size})")
            Spacer(Modifier.height(10.dp))
            eqs.forEach { eq ->
                val hasProblem = r.problems.any { it.equipmentCode == eq.code }
                GkEquipmentTile(
                    name = eq.name,
                    code = eq.code,
                    icon = eq.icon.vector,
                    subtitle = if (hasProblem) "Problema relatado" else eq.category,
                    onClick = { nav.push(AppRoute.DetalheEquipamento(EquipmentArgs(eq.code, requestId = r.id, // O servidor só aceita relatos no levantamento ou na recepção.
                        consulta = !(state.simulated && r.isActive && r.isMine(state))))) },
                    trailing = { Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = AppColors.inkMuted) },
                )
                Spacer(Modifier.height(10.dp))
            }
            Spacer(Modifier.height(10.dp))
            GkSectionTitle("Rastreio")
            Spacer(Modifier.height(12.dp))
            GkTimeline(
                r.events.mapIndexed { i, e ->
                    GkTimelineEntry(e.title, "${e.description}\n${DatePt.dateTime(e.timestamp)}", e.kind.vector, highlight = i == r.events.lastIndex)
                },
            )
            Spacer(Modifier.height(16.dp))
            Acoes(r, mine = r.isActive && r.isMine(state), isTecnico = state.isTecnico, helpActive = help?.status?.isActive == true)
        }
    }
}

@Composable
private fun Acoes(r: LoanRequest, mine: Boolean, isTecnico: Boolean, helpActive: Boolean) {
    val nav = LocalNavigator.current
    var any = false
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (isTecnico && r.isActive && !r.pickedUp) {
            any = true
            GkButton("Editar pedido", icon = Icons.Outlined.Edit, onClick = { nav.push(AppRoute.ComporPedido(r.id)) })
        }
        if (isTecnico && r.isActive && !mine && r.pickedUp) {
            any = true
            GkButton("Receber equipamento", icon = Icons.Outlined.Inbox, onClick = { nav.push(AppRoute.ConferirDevolucao(r.id)) })
        }
        if (mine && r.pickedUp) {
            any = true
            GkButton("Devolver", icon = Icons.AutoMirrored.Outlined.AssignmentReturn, onClick = { nav.push(AppRoute.Devolver(r.id)) })
            GkButton(
                "Repassar",
                icon = Icons.Rounded.SyncAlt,
                variant = GkButtonVariant.NEUTRAL,
                onClick = if (helpActive) null else ({ nav.push(AppRoute.Repassar(r.id)) }),
            )
            GkButton(
                if (helpActive) "Ver pedido de ajuda" else "Pedir ajuda para devolver",
                icon = Icons.Outlined.Handshake,
                variant = GkButtonVariant.NEUTRAL,
                onClick = { nav.push(AppRoute.PedirAjuda(r.id)) },
            )
        }
        if (!any) Text("Sem acções disponíveis para este estado.", style = AppType.caption)
    }
}

