package ao.isptec.geskitinfo.features.technician_order

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import ao.isptec.geskitinfo.core.navigation.ScanMode
import ao.isptec.geskitinfo.core.navigation.rememberRetained
import ao.isptec.geskitinfo.core.theme.AppColors
import ao.isptec.geskitinfo.core.theme.AppType
import ao.isptec.geskitinfo.core.ui.GkBanner
import ao.isptec.geskitinfo.core.ui.GkBannerTone
import ao.isptec.geskitinfo.core.ui.GkButton
import ao.isptec.geskitinfo.core.ui.GkButtonVariant
import ao.isptec.geskitinfo.core.ui.GkDetailSection
import ao.isptec.geskitinfo.core.ui.GkDropdown
import ao.isptec.geskitinfo.core.ui.GkEmptyState
import ao.isptec.geskitinfo.core.ui.GkEquipmentTile
import ao.isptec.geskitinfo.core.ui.GkHeader
import ao.isptec.geskitinfo.core.ui.GkScreenScaffold
import ao.isptec.geskitinfo.core.ui.GkSuccessView
import ao.isptec.geskitinfo.core.ui.LoadContent
import ao.isptec.geskitinfo.core.ui.QrCodeView
import ao.isptec.geskitinfo.core.ui.rememberLoad
import ao.isptec.geskitinfo.core.utils.DatePt
import ao.isptec.geskitinfo.data.models.LoanRequest
import ao.isptec.geskitinfo.data.repositories.EquipmentRepository
import ao.isptec.geskitinfo.data.repositories.RequestRepository
import ao.isptec.geskitinfo.data.repositories.UserRepository
import ao.isptec.geskitinfo.features.common.equipmentsOf
import ao.isptec.geskitinfo.features.common.vector
import ao.isptec.geskitinfo.services.LocalMessenger
import ao.isptec.geskitinfo.state.LocalAppState
import kotlinx.coroutines.launch

/**
 * T2 / T2b · Compor pedido (F3). Com [requestId], abre um pedido já registado
 * e ainda por levantar para o editar (S7 → T2).
 */
@Composable
fun ComporPedidoScreen(requestId: String? = null) {
    val nav = LocalNavigator.current
    val state = LocalAppState.current
    val messenger = LocalMessenger.current
    val scope = rememberCoroutineScope()
    val requests = remember { sl<RequestRepository>() }
    val c = rememberRetained("compor") { ComporPedidoController(sl<EquipmentRepository>()) }
    var busy by remember { mutableStateOf(false) }
    val solicitantes by rememberLoad(state.displayName) { if (state.simulated) sl<UserRepository>().colleagues(exceptName = state.displayName) else emptyList() }
    // Só da primeira vez: ao voltar da leitura (C1c) mantêm-se as alterações por gravar.
    val editing by rememberLoad(requestId) {
        if (requestId != null && c.pendingRequestId == null) {
            val r = requests.byId(requestId).getOrThrow()
            check(r.isActive && !r.pickedUp) { "O levantamento do pedido ${r.code} já foi confirmado; o pedido não pode ser alterado." }
            c.startEditing(r, equipmentsOf(r))
        }
    }
    val editingId = c.pendingRequestId ?: requestId
    val editingCode = c.pendingCode.orEmpty()
    // Com servidor, o solicitante é quem ler o código do pedido; não se escolhe aqui.
    val picksRequester = state.simulated
    val list = solicitantes.readyValue.orEmpty()
    val who = list.firstOrNull { it.name == c.solicitanteName } ?: if (editingId == null && c.solicitanteName == null) list.firstOrNull() else null

    // Processa o código devolvido pela leitura (C1c) quando a tela volta a ser mostrada.
    LaunchedEffect(c.scannedCode) {
        val code = c.scannedCode ?: return@LaunchedEffect
        c.addByCode(code)?.let(messenger::show)
        // Só no fim: mudar a chave antes cancelaria este próprio efeito a meio.
        c.scannedCode = null
    }

    fun register(ownName: Boolean) {
        if (c.isEmpty) return
        busy = true
        scope.launch {
          try {
            val pending = c.pendingRequestId
            if (ownName) {
                val r = if (pending != null) requests.updateEquipment(pending, c.codes, c.summary).getOrThrow()
                else requests.registerNew(state.displayName, state.department, state.displayName, c.codes, c.summary, ownName = true).getOrThrow()
                // Já ficou registado: se o passo seguinte falhar, não se cria outro pedido.
                c.markSaved(r)
                val id = requests.takeOverOwnName(r.id, state.displayName, state.department).getOrThrow().id
                nav.replace(AppRoute.Comprovativo(id, emNomeProprio = true))
            } else {
                val r = if (pending != null) {
                    requests.updateEquipment(pending, c.codes, c.summary).getOrThrow()
                } else {
                    check(!picksRequester || who != null) { "Escolha o solicitante do pedido." }
                    c.solicitanteName = who?.name
                    requests.registerNew(
                        requesterName = who?.name.orEmpty(),
                        requesterDepartment = who?.department.orEmpty(),
                        technicianName = state.displayName,
                        equipmentCodes = c.codes,
                        summary = c.summary,
                    ).getOrThrow()
                }
                c.markSaved(r)
                nav.push(AppRoute.PedidoRegistado(r.id))
            }
          } catch (e: IllegalStateException) {
            // Ex.: o solicitante confirmou entretanto. Mantém-se o pedido em edição:
            // esquecê-lo faria a tentativa seguinte criar um pedido duplicado.
            messenger.show(e.message ?: "Não foi possível registar o pedido.")
          }
            busy = false
        }
    }

    GkScreenScaffold(
        header = { GkHeader("Compor pedido", if (editingId != null) "A alterar o pedido $editingCode" else "Registo de levantamento (F3)") },
        scrollable = false,
        footer = {
            GkButton(
                if (busy) "A registar…" else if (editingId != null) "Actualizar pedido $editingCode" else "Registar levantamento",
                onClick = if (busy || c.isEmpty || (picksRequester && editingId == null && who == null)) null else ({ register(ownName = false) }),
            )
            GkButton("Levantar em nome próprio", variant = GkButtonVariant.NEUTRAL, onClick = if (busy || c.isEmpty) null else ({ register(ownName = true) }))
        },
    ) {
        LoadContent(editing) {
            GkBanner(tone = GkBannerTone.INFO, message = "Leia o código de cada equipamento pedido pelo solicitante. Pode adicionar, remover ou ver detalhes.")
            Spacer(Modifier.height(14.dp))
            if (picksRequester) GkDropdown(
                label = "Solicitante",
                items = list,
                value = who,
                hint = c.solicitanteName,
                onSelect = { c.solicitanteName = it.name },
                icon = Icons.Outlined.Person,
                itemLabel = { "${it.name} • ${it.department}" },
                enabled = editingId == null && !busy,
            )
            if (picksRequester) Spacer(Modifier.height(12.dp))
            GkButton(
                "+ Ler equipamento",
                icon = Icons.Rounded.QrCodeScanner,
                variant = GkButtonVariant.ACCENT,
                onClick = if (busy) null else ({
                    nav.pushForResult<String>(AppRoute.Scan(ScanMode.EQUIPAMENTO, demoCode = c.nextDemoCode())) { c.scannedCode = it }
                }),
            )
            Spacer(Modifier.height(16.dp))
            Text("Equipamentos (${c.items.size})", style = AppType.h2.copy(fontSize = 16.sp))
            Spacer(Modifier.height(10.dp))
            Box(Modifier.weight(1f).fillMaxWidth()) {
                if (c.isEmpty) {
                    GkEmptyState("Sem equipamentos", message = "Leia o primeiro código para começar a compor o pedido.", icon = Icons.Outlined.Inventory2)
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(c.items.toList(), key = { it.code }) { eq ->
                            GkEquipmentTile(
                                name = eq.name,
                                code = eq.code,
                                icon = eq.icon.vector,
                                subtitle = eq.category,
                                trailing = {
                                    Row {
                                        IconButton(onClick = { nav.push(AppRoute.DetalheEquipamento(EquipmentArgs(eq.code, consulta = true))) }) {
                                            Icon(Icons.Outlined.Info, contentDescription = "Detalhes", tint = AppColors.inkMuted)
                                        }
                                        IconButton(onClick = { c.remove(eq.code) }) {
                                            Icon(Icons.Outlined.Delete, contentDescription = "Remover", tint = AppColors.danger)
                                        }
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

/** T3 · Pedido registado (QR) — apresentar ao solicitante para leitura. */
@Composable
fun PedidoRegistadoScreen(requestId: String) {
    val nav = LocalNavigator.current
    val state = LocalAppState.current
    val scope = rememberCoroutineScope()
    val repo = remember { sl<RequestRepository>() }
    var refresh by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val load by rememberLoad(requestId, refresh) { repo.byId(requestId).getOrThrow() }

    GkScreenScaffold(header = { GkHeader("Pedido registado", "Apresente o código ao solicitante") }) {
        LoadContent(load) { r: LoanRequest ->
            Spacer(Modifier.height(8.dp))
            QrCodeView(data = r.code, caption = "Leitura ou introdução manual", modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(20.dp))
            if (r.pickedUp) {
                GkBanner(tone = GkBannerTone.SUCCESS, title = "Levantamento confirmado", message = "${r.requesterName} já confirmou o levantamento do pedido ${r.code}.")
                Spacer(Modifier.height(16.dp))
                GkButton("Ver comprovativo", onClick = { nav.backToShellAndPush(AppRoute.TecnicoShell, AppRoute.Comprovativo(r.id, r.byTechnicianOwnName)) })
                return@LoadContent
            }
            if (!r.isActive) {
                GkBanner(tone = GkBannerTone.WARNING, title = "Pedido ${r.status.label.lowercase()}", message = "O código já não é válido e os equipamentos ficaram disponíveis. Registe um pedido novo.")
                Spacer(Modifier.height(16.dp))
                GkButton("Voltar ao início", onClick = { nav.backToShell(AppRoute.TecnicoShell) })
                return@LoadContent
            }
            if (!state.simulated) {
                // Actualiza-se sozinho quando o solicitante confirmar (ou recusar, ou o código expirar).
                LaunchedEffect(r.version) {
                    repo.awaitPickup(r.id).fold(
                        ok = { if (it.pickedUp) nav.backToShellAndPush(AppRoute.TecnicoShell, AppRoute.Comprovativo(it.id, it.byTechnicianOwnName)) else refresh++ },
                        err = { error = it },
                    )
                }
            }
            GkBanner(
                tone = GkBannerTone.INFO,
                title = (if (state.simulated) "Para ${r.requesterName}" else "À espera do solicitante") + " • ${r.equipmentCodes.size} equipamento(s)",
                message = "O solicitante lê este código em \"Levantar\" para confirmar o levantamento.",
            )
            error?.let {
                Spacer(Modifier.height(12.dp))
                GkBanner(message = it, tone = GkBannerTone.DANGER)
            }
            Spacer(Modifier.height(16.dp))
            Text("Enquanto não houver registo de levantamento, pode ainda:", style = AppType.caption)
            Spacer(Modifier.height(12.dp))
            if (state.simulated) GkButton(
                "Simular: solicitante confirmou",
                onClick = if (busy) null else ({
                    busy = true
                    scope.launch {
                        repo.confirmPickup(r.id).fold(
                            ok = { nav.backToShellAndPush(AppRoute.TecnicoShell, AppRoute.Comprovativo(r.id)) },
                            err = { error = it; refresh++ },
                        )
                        busy = false
                    }
                }),
            )
            if (state.simulated) Spacer(Modifier.height(10.dp))
            GkButton("Adicionar mais equipamentos", variant = GkButtonVariant.NEUTRAL, onClick = if (busy) null else ({ nav.pop() }))
            Spacer(Modifier.height(10.dp))
            GkButton(
                "Levantar em nome próprio",
                variant = GkButtonVariant.NEUTRAL,
                onClick = if (busy) null else ({
                    busy = true
                    scope.launch {
                        repo.takeOverOwnName(r.id, state.displayName, state.department).fold(
                            ok = { nav.backToShellAndPush(AppRoute.TecnicoShell, AppRoute.Comprovativo(r.id, emNomeProprio = true)) },
                            err = { error = it; refresh++ },
                        )
                        busy = false
                    }
                }),
            )
            Spacer(Modifier.height(10.dp))
            GkButton("Verificar estado", icon = Icons.Rounded.Refresh, variant = GkButtonVariant.TEXT, onClick = { refresh++ })
        }
    }
}

/** T4 / T4m · Comprovativo de levantamento (do técnico). */
@Composable
fun ComprovativoScreen(requestId: String, emNomeProprio: Boolean) {
    val nav = LocalNavigator.current
    val load by rememberLoad(requestId) { sl<RequestRepository>().byId(requestId).getOrThrow() }
    GkSuccessView(
        title = if (emNomeProprio) "Levantamento em nome próprio" else "Comprovativo de levantamento",
        actions = { GkButton("Concluir", onClick = { nav.backToShell(AppRoute.TecnicoShell) }) },
    ) {
        LoadContent(load) { r: LoanRequest ->
            val pickup = r.events.lastOrNull { it.kind == ao.isptec.geskitinfo.data.models.TrackingKind.LEVANTADO }?.timestamp ?: r.createdAt
            GkDetailSection(
                listOf(
                    "Solicitante" to r.requesterName,
                    "Departamento" to r.requesterDepartment,
                    "Código do pedido" to r.code,
                    "Equipamentos" to "${r.equipmentCodes.size} • ${r.summary}",
                    "Data/hora" to DatePt.dateTime(pickup),
                    "Devolução prevista" to DatePt.dateTime(r.dueAt),
                ),
            )
            Spacer(Modifier.height(14.dp))
            GkBanner(
                tone = GkBannerTone.SUCCESS,
                message = if (emNomeProprio) "Os equipamentos foram levantados em nome próprio pelo técnico."
                else "O solicitante confirmou o levantamento. Responsabilidade registada (não-repúdio).",
            )
        }
    }
}
