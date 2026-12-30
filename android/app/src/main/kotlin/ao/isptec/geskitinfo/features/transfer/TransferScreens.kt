package ao.isptec.geskitinfo.features.transfer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.SyncAlt
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ao.isptec.geskitinfo.core.di.sl
import ao.isptec.geskitinfo.core.navigation.AppRoute
import ao.isptec.geskitinfo.core.navigation.LocalNavigator
import ao.isptec.geskitinfo.core.navigation.TransferArgs
import ao.isptec.geskitinfo.core.navigation.TransferNavMode
import ao.isptec.geskitinfo.core.theme.AppColors
import ao.isptec.geskitinfo.core.theme.AppType
import ao.isptec.geskitinfo.core.ui.GkBanner
import ao.isptec.geskitinfo.core.ui.GkBannerTone
import ao.isptec.geskitinfo.core.ui.GkButton
import ao.isptec.geskitinfo.core.ui.GkButtonVariant
import ao.isptec.geskitinfo.core.ui.GkCard
import ao.isptec.geskitinfo.core.ui.GkCodeBadge
import ao.isptec.geskitinfo.core.ui.GkDetailSection
import ao.isptec.geskitinfo.core.ui.GkDivider
import ao.isptec.geskitinfo.core.ui.GkDropdown
import ao.isptec.geskitinfo.core.ui.GkHeader
import ao.isptec.geskitinfo.core.ui.GkIconBox
import ao.isptec.geskitinfo.core.ui.GkInfoRow
import ao.isptec.geskitinfo.core.ui.GkLoading
import ao.isptec.geskitinfo.core.ui.GkScreenScaffold
import ao.isptec.geskitinfo.core.ui.GkSuccessView
import ao.isptec.geskitinfo.core.ui.LoadContent
import ao.isptec.geskitinfo.core.ui.rememberLoad
import ao.isptec.geskitinfo.core.utils.AppClock
import ao.isptec.geskitinfo.core.utils.DatePt
import ao.isptec.geskitinfo.data.models.LoanRequest
import ao.isptec.geskitinfo.data.models.TransferMode
import ao.isptec.geskitinfo.data.repositories.RequestRepository
import ao.isptec.geskitinfo.data.repositories.TransferRepository
import ao.isptec.geskitinfo.data.repositories.UserRepository
import ao.isptec.geskitinfo.features.common.equipmentsOf
import ao.isptec.geskitinfo.features.common.shellRoute
import ao.isptec.geskitinfo.features.pickup.EquipmentList
import ao.isptec.geskitinfo.services.LocationService
import ao.isptec.geskitinfo.services.P2pService
import ao.isptec.geskitinfo.state.LocalAppState
import kotlinx.coroutines.launch

/** S9 · Repassar pedido (F5): escolher modo de entrega e destinatário. */
@Composable
fun RepassarScreen(requestId: String) {
    val nav = LocalNavigator.current
    val state = LocalAppState.current
    var mode by rememberSaveable { mutableStateOf(TransferNavMode.ONLINE) }
    var destId by rememberSaveable { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val load by rememberLoad(requestId) {
        sl<RequestRepository>().byId(requestId).getOrThrow() to sl<UserRepository>().colleagues(exceptName = state.displayName)
    }

    GkScreenScaffold(header = { GkHeader("Repassar pedido", "Escolha o modo de entrega (F5)") }) {
        LoadContent(load) { (r, colegas) ->
            if (!r.isActive) {
                GkBanner(tone = GkBannerTone.WARNING, message = "O pedido ${r.code} já foi encerrado e não pode ser repassado.")
                return@LoadContent
            }
            Text("Modo de entrega", style = AppType.label)
            Spacer(Modifier.height(8.dp))
            ModeTile("Online (servidor central)", "Gera o código via Internet. O servidor regista e valida a transferência.", Icons.Outlined.Cloud, mode == TransferNavMode.ONLINE) {
                mode = TransferNavMode.ONLINE; error = null
            }
            Spacer(Modifier.height(10.dp))
            if (state.simulated) ModeTile("Offline (Wi-Fi Direct)", "Ligação directa entre dispositivos, sem servidor. Sincroniza quando houver rede.", Icons.Rounded.WifiTethering, mode == TransferNavMode.OFFLINE) {
                mode = TransferNavMode.OFFLINE; error = null
            }
            if (!state.online && mode == TransferNavMode.ONLINE) {
                Spacer(Modifier.height(10.dp))
                GkBanner(tone = GkBannerTone.WARNING, title = "Sem ligação", message = "O modo online precisa do servidor. Use o modo offline (Wi-Fi Direct).")
            }
            Spacer(Modifier.height(16.dp))
            GkDropdown(
                label = "Destinatário",
                items = colegas,
                value = colegas.firstOrNull { it.id == destId },
                onSelect = { destId = it.id; error = null },
                hint = "Escolha o colega",
                icon = Icons.Outlined.Person,
                itemLabel = { "${it.name} • ${it.department}" },
            )
            Spacer(Modifier.height(16.dp))
            GkCard {
                GkInfoRow("Pedido", r.code)
                GkDivider()
                GkInfoRow("Equipamentos", "${r.equipmentCodes.size}")
                GkDivider()
                GkInfoRow("Prazo mantém-se", DatePt.dateTime(r.dueAt))
            }
            Spacer(Modifier.height(14.dp))
            GkBanner(tone = GkBannerTone.INFO, message = "O código fica associado à data/hora e ao local actual. Ambos podem cancelar antes da confirmação.")
            error?.let {
                Spacer(Modifier.height(12.dp))
                GkBanner(message = it, tone = GkBannerTone.DANGER)
            }
            Spacer(Modifier.height(16.dp))
            GkButton("Gerar código de repasse", onClick = {
                val dest = colegas.firstOrNull { it.id == destId }
                error = when {
                    dest == null -> "Escolha o destinatário."
                    mode == TransferNavMode.ONLINE && !state.online -> "Sem ligação ao servidor: escolha o modo offline."
                    else -> null
                }
                if (error == null && dest != null) {
                    val args = TransferArgs(r.id, mode, dest.name, dest.id)
                    nav.replace(if (mode == TransferNavMode.OFFLINE) AppRoute.WifiDirect(args) else AppRoute.CodigoRepasse(args))
                }
            })
            Spacer(Modifier.height(10.dp))
            GkButton("Cancelar", variant = GkButtonVariant.TEXT, onClick = { nav.pop() })
        }
    }
}

@Composable
private fun ModeTile(title: String, subtitle: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) AppColors.primarySoft else AppColors.surfaceAlt,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) AppColors.primary else AppColors.border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = AppColors.primary, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = AppType.label.copy(fontSize = 14.sp))
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = AppType.caption)
            }
            Icon(
                if (selected) Icons.Rounded.RadioButtonChecked else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = if (selected) "Seleccionado" else null,
                tint = if (selected) AppColors.primary else AppColors.inkMuted,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/** S12 · Rede Wi-Fi Direct (offline): descoberta de dispositivos próximos. */
@Composable
fun WifiDirectScreen(args: TransferArgs) {
    val nav = LocalNavigator.current
    val state = LocalAppState.current
    val peers by rememberLoad(args) { sl<P2pService>().discoverPeers() }
    val list = peers.readyValue

    GkScreenScaffold(header = { GkHeader("Rede Wi-Fi Direct", "Repasse offline • sem servidor") }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (list == null) CircularProgressIndicator(strokeWidth = 2.dp, color = AppColors.primary, modifier = Modifier.size(18.dp))
            else Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = AppColors.success, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                if (list == null) "A procurar dispositivos próximos…" else "Seleccione o dispositivo de ${args.toUser ?: "destinatário"} para ligar",
                style = AppType.caption,
            )
        }
        Spacer(Modifier.height(16.dp))
        Text("Dispositivos disponíveis", style = AppType.label)
        Spacer(Modifier.height(10.dp))
        if (list == null) {
            GkLoading()
        } else {
            list.forEach { peer ->
                val chosen = peer.name == args.toUser
                GkCard(onClick = { nav.replace(AppRoute.CodigoRepasse(args.copy(mode = TransferNavMode.OFFLINE, toUser = peer.name))) }, radius = 16.dp, borderColor = if (chosen) AppColors.primary else AppColors.border) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GkIconBox(Icons.Rounded.Smartphone)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(peer.name, style = AppType.label.copy(fontSize = 14.sp))
                            Spacer(Modifier.height(2.dp))
                            Text(if (chosen) "${peer.device} • destinatário escolhido" else peer.device, style = AppType.caption)
                        }
                        Icon(Icons.Rounded.Link, contentDescription = "Ligar", tint = AppColors.primary)
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
        GkButton(
            "Wi-Fi Direct indisponível? Usar modo online",
            variant = GkButtonVariant.NEUTRAL,
            onClick = if (!state.online) null else ({ nav.replace(AppRoute.CodigoRepasse(args.copy(mode = TransferNavMode.ONLINE))) }),
        )
        if (!state.online) {
            Spacer(Modifier.height(8.dp))
            Text("Modo online indisponível: está sem ligação.", style = AppType.caption)
        }
    }
}

/** S10 · Código de repasse (online/offline). */
@Composable
fun CodigoRepasseScreen(args: TransferArgs) {
    val nav = LocalNavigator.current
    val state = LocalAppState.current
    val scope = rememberCoroutineScope()
    val repo = remember { sl<TransferRepository>() }
    val location = remember { sl<LocationService>() }
    val offline = args.mode == TransferNavMode.OFFLINE
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val load by rememberLoad(args) {
        repo.createTransfer(
            requestId = args.requestId,
            toUser = args.toUser ?: kotlin.error("Escolha o destinatário do repasse."),
            mode = if (offline) TransferMode.OFFLINE else TransferMode.ONLINE,
            location = location.currentLabel(),
            toUserId = args.toUserId,
        ).getOrThrow()
    }

    GkScreenScaffold(header = { GkHeader("Código de repasse", if (offline) "Offline • Wi-Fi Direct" else "Online • servidor central") }) {
        LoadContent(load) { t ->
            GkCodeBadge(t.code, label = if (offline) "Offline" else "Online")
            Spacer(Modifier.height(16.dp))
            GkCard {
                GkInfoRow("Destinatário", t.toUser)
                GkDivider()
                GkInfoRow("Data / hora", DatePt.dateTime(t.createdAt))
                GkDivider()
                GkInfoRow("Local", t.location)
                GkDivider()
                GkInfoRow("Modo", t.mode.label)
            }
            Spacer(Modifier.height(14.dp))
            GkBanner(
                tone = GkBannerTone.INFO,
                title = "Aguardando ${t.toUser}…",
                message = "O destinatário lê este código em \"Receber repasse\". Este ecrã avança sozinho quando confirmar.",
            )
            error?.let {
                Spacer(Modifier.height(12.dp))
                GkBanner(message = it, tone = GkBannerTone.DANGER)
            }
            Spacer(Modifier.height(16.dp))
            if (!state.simulated) {
                LaunchedEffect(t.code) {
                    repo.awaitConfirmation(t).fold(ok = { nav.replace(AppRoute.RepasseConcluido(t.requestId)) }, err = { error = it })
                }
            }
            if (state.simulated) GkButton(
                if (busy) "A confirmar…" else "Simular: destinatário confirmou",
                onClick = if (busy) null else ({
                    busy = true
                    scope.launch {
                        repo.confirmTransfer(t.code).fold(
                            ok = { nav.replace(AppRoute.RepasseConcluido(t.requestId)) },
                            err = { error = it },
                        )
                        busy = false
                    }
                }),
            )
            Spacer(Modifier.height(10.dp))
            GkButton("Manter código e voltar", variant = GkButtonVariant.NEUTRAL, onClick = if (busy) null else ({ nav.backToShell(state.shellRoute) }))
            Spacer(Modifier.height(10.dp))
            GkButton(
                "Cancelar repasse",
                variant = GkButtonVariant.DANGER,
                onClick = if (busy) null else ({
                    busy = true
                    scope.launch {
                        repo.cancelTransfer(t.code).fold(ok = { nav.pop() }, err = { error = it })
                        busy = false
                    }
                }),
            )
        }
    }
}

/** S2r · Confirmar repasse (destinatário) — verificar equipamentos recebidos. */
@Composable
fun ConfirmarRepasseScreen(transferCode: String) {
    val nav = LocalNavigator.current
    val scope = rememberCoroutineScope()
    val repo = remember { sl<TransferRepository>() }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val load by rememberLoad(transferCode) {
        val t = repo.byCode(transferCode).getOrThrow()
        val r = t.request ?: sl<RequestRepository>().byId(t.requestId).getOrThrow()
        Triple(t, r, equipmentsOf(r))
    }
    val ready = load.readyValue

    GkScreenScaffold(
        header = { GkHeader("Confirmar repasse", "Destinatário") },
        scrollable = false,
        footer = {
            GkButton(
                if (busy) "A confirmar…" else "Confirmar levantamento",
                onClick = if (busy || ready == null) null else ({
                    busy = true
                    error = null
                    scope.launch {
                        repo.confirmTransfer(ready.first.code).fold(
                            ok = { nav.replace(AppRoute.RepasseRecebido(it.id)) },
                            err = { error = it },
                        )
                        busy = false
                    }
                }),
            )
            GkButton("Cancelar", variant = GkButtonVariant.TEXT, onClick = if (busy) null else ({ nav.pop() }))
        },
    ) {
        LoadContent(load) { (t, r, eqs) ->
            GkBanner(
                tone = GkBannerTone.INFO,
                title = "Pedido ${r.code} • de ${t.fromUser}",
                message = "Verifique se os equipamentos recebidos são exactamente os solicitados antes de confirmar. O prazo mantém-se: ${DatePt.dateTime(r.dueAt)}.",
            )
            error?.let {
                Spacer(Modifier.height(12.dp))
                GkBanner(message = it, tone = GkBannerTone.DANGER)
            }
            Spacer(Modifier.height(16.dp))
            Text("Equipamentos (${eqs.size})", style = AppType.h2.copy(fontSize = 16.sp))
            Spacer(Modifier.height(10.dp))
            EquipmentList(eqs, Modifier.weight(1f))
        }
    }
}

/** S13 · Repasse concluído (vista do Passante). */
@Composable
fun RepasseConcluidoScreen(requestId: String) {
    val nav = LocalNavigator.current
    val state = LocalAppState.current
    val load by rememberLoad(requestId) { sl<RequestRepository>().byId(requestId).getOrThrow() }
    GkSuccessView(
        title = "Repasse concluído",
        overline = "Sucesso • Repasse",
        icon = Icons.Rounded.SyncAlt,
        actions = {
            GkButton("Ver os meus pedidos", onClick = { nav.backToShellAndPush(state.shellRoute, AppRoute.MeusPedidos) })
            GkButton("Voltar ao início", variant = GkButtonVariant.TEXT, onClick = { nav.backToShell(state.shellRoute) })
        },
    ) {
        LoadContent(load) { r: LoanRequest ->
            GkDetailSection(
                listOf(
                    "Pedido" to r.code,
                    "Novo estado" to r.status.label,
                    "Recebido por" to (r.transferredToName ?: r.responsible),
                    "Data / hora" to DatePt.dateTime(r.transferredAt ?: AppClock.now()),
                ),
            )
            Spacer(Modifier.height(14.dp))
            GkBanner(
                tone = GkBannerTone.SUCCESS,
                message = "A responsabilidade de devolução foi transferida para ${r.responsible}. O pedido continua visível no seu histórico.",
            )
        }
    }
}

/** S5r · Repasse recebido (destinatário). */
@Composable
fun RepasseRecebidoScreen(requestId: String) {
    val nav = LocalNavigator.current
    val state = LocalAppState.current
    val load by rememberLoad(requestId) { sl<RequestRepository>().byId(requestId).getOrThrow() }
    GkSuccessView(
        title = "Repasse recebido",
        overline = "Sucesso • Levantamento",
        actions = {
            GkButton("Ver os meus pedidos", onClick = { nav.backToShellAndPush(state.shellRoute, AppRoute.MeusPedidos) })
        },
    ) {
        LoadContent(load) { r: LoanRequest ->
            GkDetailSection(
                listOf(
                    "Pedido" to r.code,
                    "Responsável agora" to r.responsible,
                    "Devolução prevista" to DatePt.dateTime(r.dueAt),
                    "Data / hora" to DatePt.dateTime(r.transferredAt ?: AppClock.now()),
                ),
            )
            Spacer(Modifier.height(14.dp))
            GkBanner(tone = GkBannerTone.SUCCESS, message = "Assumiu a responsabilidade de devolução dos equipamentos ao DTI.")
        }
    }
}
