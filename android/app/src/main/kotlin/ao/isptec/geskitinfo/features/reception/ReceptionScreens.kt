package ao.isptec.geskitinfo.features.reception

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ao.isptec.geskitinfo.core.di.sl
import ao.isptec.geskitinfo.core.navigation.AppRoute
import ao.isptec.geskitinfo.core.navigation.EquipmentArgs
import ao.isptec.geskitinfo.core.navigation.LocalNavigator
import ao.isptec.geskitinfo.core.theme.AppType
import ao.isptec.geskitinfo.core.ui.ChipStyles
import ao.isptec.geskitinfo.core.ui.GkBanner
import ao.isptec.geskitinfo.core.ui.GkBannerTone
import ao.isptec.geskitinfo.core.ui.GkButton
import ao.isptec.geskitinfo.core.ui.GkCard
import ao.isptec.geskitinfo.core.ui.GkDetailSection
import ao.isptec.geskitinfo.core.ui.GkDivider
import ao.isptec.geskitinfo.core.ui.GkHeader
import ao.isptec.geskitinfo.core.ui.GkInfoRow
import ao.isptec.geskitinfo.core.ui.GkScreenScaffold
import ao.isptec.geskitinfo.core.ui.GkStatusChip
import ao.isptec.geskitinfo.core.ui.GkSuccessView
import ao.isptec.geskitinfo.core.ui.LoadContent
import ao.isptec.geskitinfo.core.ui.rememberLoad
import ao.isptec.geskitinfo.core.utils.AppClock
import ao.isptec.geskitinfo.core.utils.DatePt
import ao.isptec.geskitinfo.data.models.DeliveryStatus
import ao.isptec.geskitinfo.data.models.LoanRequest
import ao.isptec.geskitinfo.data.models.RequestStatus
import ao.isptec.geskitinfo.data.repositories.RequestRepository
import ao.isptec.geskitinfo.features.common.equipmentsOf
import ao.isptec.geskitinfo.features.pickup.EquipmentList
import ao.isptec.geskitinfo.state.LocalAppState
import kotlinx.coroutines.launch

/** T5 · Conferir devolução (NORMAL/ATRASADA) antes de registar a recepção. */
@Composable
fun ConferirDevolucaoScreen(requestId: String) {
    val nav = LocalNavigator.current
    val state = LocalAppState.current
    val scope = rememberCoroutineScope()
    val repo = remember { sl<RequestRepository>() }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val load by rememberLoad(requestId) {
        val r = repo.byId(requestId).getOrThrow()
        r to equipmentsOf(r)
    }
    val request = load.readyValue?.first

    GkScreenScaffold(
        header = { GkHeader("Conferir devolução", "Recepção de equipamentos") },
        scrollable = false,
        footer = {
            GkButton(
                if (busy) "A registar…" else "Registar recepção",
                onClick = if (busy || request == null || !request.isActive) null else ({
                    busy = true
                    error = null
                    scope.launch {
                        repo.receiveReturn(request.id, state.displayName).fold(
                            ok = { nav.replace(AppRoute.RecepcaoConcluida(request.id)) },
                            err = { error = it },
                        )
                        busy = false
                    }
                }),
            )
        },
    ) {
        LoadContent(load) { (r, eqs) ->
            val atrasada = r.deliveryStatusAt(AppClock.now()) == DeliveryStatus.ATRASADA
            GkCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Pedido ${r.code}", style = AppType.h2.copy(fontSize = 16.sp), modifier = Modifier.weight(1f))
                    GkStatusChip(if (atrasada) ChipStyles.ATRASADA else ChipStyles.NORMAL)
                }
                GkDivider(10.dp)
                GkInfoRow("Solicitante", r.requesterName)
                if (r.responsible != r.requesterName) {
                    GkDivider()
                    GkInfoRow("Responsável actual", r.responsible)
                }
                GkDivider()
                GkInfoRow("Departamento", r.requesterDepartment)
                GkDivider()
                GkInfoRow("Data/hora do pedido", DatePt.dateTime(r.createdAt))
                GkDivider()
                GkInfoRow("Devolução prevista", DatePt.dateTime(r.dueAt))
            }
            if (!r.isActive) {
                Spacer(Modifier.height(12.dp))
                GkBanner(tone = GkBannerTone.WARNING, message = "Este pedido já foi devolvido (${r.status.label}).")
            } else if (r.status == RequestStatus.REPASSADO) {
                Spacer(Modifier.height(12.dp))
                GkBanner(tone = GkBannerTone.INFO, message = "Pedido repassado a ${r.responsible}: ao registar a recepção passa a ARQUIVADO.")
            }
            error?.let {
                Spacer(Modifier.height(12.dp))
                GkBanner(message = it, tone = GkBannerTone.DANGER)
            }
            Spacer(Modifier.height(16.dp))
            Text("Equipamentos (${eqs.size}) — toque para relatar problemas", style = AppType.h2.copy(fontSize = 16.sp))
            Spacer(Modifier.height(10.dp))
            EquipmentList(eqs, Modifier.weight(1f)) {
                nav.push(AppRoute.DetalheEquipamento(EquipmentArgs(it.code, requestId = r.id, technicianView = true)))
            }
        }
    }
}

/** T6 · Recepção concluída — "Recepção realizada com sucesso." */
@Composable
fun RecepcaoConcluidaScreen(requestId: String) {
    val nav = LocalNavigator.current
    val load by rememberLoad(requestId) { sl<RequestRepository>().byId(requestId).getOrThrow() }
    GkSuccessView(
        title = "Recepção realizada com sucesso",
        actions = { GkButton("Concluir", onClick = { nav.backToShell(AppRoute.TecnicoShell) }) },
    ) {
        LoadContent(load) { r: LoanRequest ->
            GkDetailSection(
                listOf(
                    "Código do pedido" to r.code,
                    "Solicitante" to r.requesterName,
                    "Recebido por" to (r.receivedBy ?: "—"),
                    "Data/hora" to DatePt.dateTime(r.returnedAt ?: AppClock.now()),
                    "Estado final" to r.status.label,
                ),
            )
            Spacer(Modifier.height(14.dp))
            GkBanner(
                tone = GkBannerTone.SUCCESS,
                message = if (r.status == RequestStatus.ARQUIVADO) "O pedido tinha sido repassado: passou a ARQUIVADO."
                else "Equipamentos recebidos no DTI. O pedido passou a DEVOLVIDO.",
            )
            if (r.problems.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                GkBanner(tone = GkBannerTone.WARNING, message = "${r.problems.size} problema(s) relatado(s) neste pedido — ver o rastreio.")
            }
        }
    }
}
