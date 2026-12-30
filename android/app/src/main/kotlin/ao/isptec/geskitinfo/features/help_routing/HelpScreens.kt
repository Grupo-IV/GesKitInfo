package ao.isptec.geskitinfo.features.help_routing

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ao.isptec.geskitinfo.core.di.sl
import ao.isptec.geskitinfo.core.navigation.AppRoute
import ao.isptec.geskitinfo.core.navigation.DeliveryTarget
import ao.isptec.geskitinfo.core.navigation.HelpDeliveryArgs
import ao.isptec.geskitinfo.core.navigation.LocalNavigator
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
import ao.isptec.geskitinfo.core.ui.GkInfoRow
import ao.isptec.geskitinfo.core.ui.GkLoading
import ao.isptec.geskitinfo.core.ui.GkScreenScaffold
import ao.isptec.geskitinfo.core.ui.GkStatusChip
import ao.isptec.geskitinfo.core.ui.GkSuccessView
import ao.isptec.geskitinfo.core.ui.LoadContent
import ao.isptec.geskitinfo.core.ui.rememberLoad
import ao.isptec.geskitinfo.core.utils.AppClock
import ao.isptec.geskitinfo.core.utils.DatePt
import ao.isptec.geskitinfo.data.models.HelpStatus
import ao.isptec.geskitinfo.data.repositories.HelpRepository
import ao.isptec.geskitinfo.data.repositories.RequestRepository
import ao.isptec.geskitinfo.data.repositories.UserRepository
import ao.isptec.geskitinfo.features.common.chip
import ao.isptec.geskitinfo.features.common.shellRoute
import ao.isptec.geskitinfo.services.LocalMessenger
import ao.isptec.geskitinfo.services.LocationService
import ao.isptec.geskitinfo.state.LocalAppState
import kotlinx.coroutines.launch

/**
 * R1 · Pedir ajuda para devolver (funcionalidade avançada).
 *
 * Mostra o formulário ou, se já houver um Ajudador activo, o estado do pedido
 * de ajuda (máx. 1 Ajudador por pedido).
 */
@Composable
fun PedirAjudaScreen(requestId: String) {
    val nav = LocalNavigator.current
    val state = LocalAppState.current
    val scope = rememberCoroutineScope()
    val helps = remember { sl<HelpRepository>() }
    var ajudadorId by rememberSaveable { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var refresh by remember { mutableIntStateOf(0) }

    val load by rememberLoad(requestId, refresh) {
        Triple(
            sl<RequestRepository>().byId(requestId).getOrThrow(),
            sl<UserRepository>().colleagues(exceptName = state.displayName),
            helps.forRequest(requestId),
        )
    }

    GkScreenScaffold(header = { GkHeader("Pedir ajuda", "Roteamento de retransmissão") }) {
        LoadContent(load) { (r, colegas, help) ->
            if (!r.isActive) {
                GkBanner(tone = GkBannerTone.WARNING, message = "O pedido ${r.code} já foi encerrado (${r.status.label}).")
                return@LoadContent
            }
            if (help != null && help.status.isActive) {
                // Já há um Ajudador: mostrar o estado em vez do formulário.
                GkCard {
                    GkInfoRow("Pedido", r.code)
                    GkDivider()
                    GkInfoRow("Ajudador", help.ajudador)
                    GkDivider()
                    GkInfoRow("Pedido em", DatePt.dateTime(help.createdAt))
                    GkDivider()
                    androidx.compose.foundation.layout.Row {
                        Text("Estado", style = AppType.caption, modifier = Modifier.weight(1f))
                        GkStatusChip(help.status.chip)
                    }
                }
                Spacer(Modifier.height(14.dp))
                GkBanner(
                    tone = if (help.status == HelpStatus.PENDENTE) GkBannerTone.WARNING else GkBannerTone.SUCCESS,
                    title = if (help.status == HelpStatus.PENDENTE) "Pedido enviado a ${help.ajudador}" else "${help.ajudador} aceitou ajudar",
                    message = if (help.status == HelpStatus.PENDENTE) "Aguarda aceitação no Painel do Ajudador de ${help.ajudador}."
                    else "O Ajudador vai entregar os equipamentos ao DTI ou devolvê-los a si. A responsabilidade continua sua.",
                )
                error?.let {
                    Spacer(Modifier.height(12.dp))
                    GkBanner(message = it, tone = GkBannerTone.DANGER)
                }
                Spacer(Modifier.height(16.dp))
                if (!state.simulated) {
                    if (help.status == HelpStatus.ACEITE) {
                        GkButton(
                            if (busy) "A registar…" else "Já me devolveu os equipamentos",
                            onClick = if (busy) null else ({
                                busy = true
                                error = null
                                scope.launch {
                                    helps.returnToSolicitante(r.id).fold(
                                        ok = { nav.replace(AppRoute.AjudaConcluida(HelpDeliveryArgs(r.id, DeliveryTarget.SOLICITANTE))) },
                                        err = { error = it },
                                    )
                                    busy = false
                                }
                            }),
                        )
                    } else {
                        GkButton("Verificar estado", variant = GkButtonVariant.NEUTRAL, onClick = { refresh++ })
                    }
                } else if (help.status == HelpStatus.PENDENTE) {
                    GkButton(
                        if (busy) "A aceitar…" else "Simular: Ajudador aceitou",
                        onClick = if (busy) null else ({
                            busy = true
                            scope.launch {
                                helps.accept(r.id).fold(
                                    ok = { nav.replace(AppRoute.AjudaRecebida(r.id)) },
                                    err = { error = it; refresh++ },
                                )
                                busy = false
                            }
                        }),
                    )
                } else {
                    GkButton("Abrir vista do Ajudador (simulação)", onClick = { nav.replace(AppRoute.AjudaRecebida(r.id)) })
                }
                Spacer(Modifier.height(10.dp))
                GkButton("Voltar ao pedido", variant = GkButtonVariant.TEXT, onClick = { nav.pop() })
                return@LoadContent
            }

            GkBanner(
                tone = GkBannerTone.INFO,
                title = "Ajudador",
                message = "Delegue a devolução de ${r.code} a um colega. No máximo 1 Ajudador por pedido. A responsabilidade continua sua.",
            )
            if (help?.status == HelpStatus.RECUSADA) {
                Spacer(Modifier.height(12.dp))
                GkBanner(tone = GkBannerTone.WARNING, message = "${help.ajudador} recusou o pedido anterior. Escolha outro colega.")
            }
            Spacer(Modifier.height(16.dp))
            GkDropdown(
                label = "Escolher Ajudador",
                items = colegas,
                value = colegas.firstOrNull { it.id == ajudadorId },
                onSelect = { ajudadorId = it.id; error = null },
                hint = "Colega que vai devolver",
                icon = Icons.Outlined.Handshake,
                itemLabel = { "${it.name} • ${it.department}" },
            )
            error?.let {
                Spacer(Modifier.height(12.dp))
                GkBanner(message = it, tone = GkBannerTone.DANGER)
            }
            Spacer(Modifier.height(16.dp))
            Text("O Ajudador pode entregar ao DTI ou devolver-lhe os equipamentos.", style = AppType.caption)
            Spacer(Modifier.height(16.dp))
            GkButton(
                if (busy) "A enviar…" else "Pedir ajuda",
                onClick = if (busy) null else ({
                    val who = colegas.firstOrNull { it.id == ajudadorId }
                    if (who == null) {
                        error = "Escolha um colega para ajudar."
                    } else {
                        busy = true
                        error = null
                        scope.launch {
                            helps.delegate(r.id, solicitante = state.displayName, ajudador = who.name, ajudadorId = who.id).fold(
                                ok = { refresh++ },
                                err = { error = it },
                            )
                            busy = false
                        }
                    }
                }),
            )
        }
    }
}

/** R2 · Ajuda recebida (vista do Ajudador): escolher como concluir. */
@Composable
fun AjudaRecebidaScreen(requestId: String) {
    val nav = LocalNavigator.current
    val load by rememberLoad(requestId) {
        sl<RequestRepository>().byId(requestId).getOrThrow() to sl<HelpRepository>().forRequest(requestId)
    }

    GkScreenScaffold(header = { GkHeader("Ajuda recebida", "É o Ajudador deste pedido") }) {
        LoadContent(load) { (r, help) ->
            if (help == null || help.status != HelpStatus.ACEITE || !r.isActive) {
                GkBanner(
                    tone = GkBannerTone.WARNING,
                    message = if (help == null) "Não há pedido de ajuda para ${r.code}." else "Esta ajuda já não está em curso (${help.status.label}).",
                )
                Spacer(Modifier.height(16.dp))
                GkButton("Painel do Ajudador", variant = GkButtonVariant.NEUTRAL, onClick = { nav.replace(AppRoute.PainelAjudador) })
                return@LoadContent
            }
            GkBanner(
                tone = GkBannerTone.INFO,
                title = "Pedido ${r.code}",
                message = "Aceitou ajudar ${help.solicitante} a devolver os equipamentos. Pode entregar ao DTI ou devolver ao solicitante.",
            )
            Spacer(Modifier.height(16.dp))
            GkCard {
                GkInfoRow("Solicitante", help.solicitante)
                GkDivider()
                GkInfoRow("Equipamentos", "${r.equipmentCodes.size}")
                GkDivider()
                GkInfoRow("Resumo", r.summary)
                GkDivider()
                GkInfoRow("Devolver até", DatePt.dateTime(r.dueAt))
            }
            Spacer(Modifier.height(16.dp))
            Text("Como pretende concluir a ajuda?", style = AppType.label)
            Spacer(Modifier.height(12.dp))
            GkButton("Entregar ao DTI", icon = Icons.Outlined.Business, onClick = { nav.push(AppRoute.EntregaEmNome(HelpDeliveryArgs(r.id, DeliveryTarget.DTI))) })
            Spacer(Modifier.height(10.dp))
            GkButton(
                "Devolver ao solicitante",
                icon = Icons.Rounded.PersonOutline,
                variant = GkButtonVariant.NEUTRAL,
                onClick = { nav.push(AppRoute.EntregaEmNome(HelpDeliveryArgs(r.id, DeliveryTarget.SOLICITANTE))) },
            )
        }
    }
}

/** R3 / R3s · Entrega em nome (ao DTI ou de volta ao solicitante). */
@Composable
fun EntregaEmNomeScreen(args: HelpDeliveryArgs) {
    val nav = LocalNavigator.current
    val state = LocalAppState.current
    val messenger = LocalMessenger.current
    val scope = rememberCoroutineScope()
    val helps = remember { sl<HelpRepository>() }
    val location = remember { sl<LocationService>() }
    val toDti = args.target == DeliveryTarget.DTI
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val load by rememberLoad(args) { sl<RequestRepository>().byId(args.requestId).getOrThrow() }

    GkScreenScaffold(header = { GkHeader(if (toDti) "Entregar ao DTI" else "Devolver ao solicitante", "Em nome do solicitante") }) {
        LoadContent(load) { r ->
            Spacer(Modifier.height(8.dp))
            GkCodeBadge(r.code, label = if (toDti) "Apresentar ao DTI" else "Confirmar com o solicitante")
            Spacer(Modifier.height(16.dp))
            GkBanner(
                tone = GkBannerTone.INFO,
                message = if (toDti) "Apresente este código ao técnico do DTI para a recepção em nome de ${r.responsible}."
                else "Não conseguiu entregar ao DTI? Devolva os equipamentos a ${r.responsible}.",
            )
            if (toDti && !location.isAtDti) {
                Spacer(Modifier.height(10.dp))
                GkBanner(tone = GkBannerTone.WARNING, message = "A entrega é presencial no balcão do DTI. Local actual: ${location.currentLabel()}.")
            }
            error?.let {
                Spacer(Modifier.height(12.dp))
                GkBanner(message = it, tone = GkBannerTone.DANGER)
            }
            Spacer(Modifier.height(16.dp))
            if (!state.simulated) {
                // Quem recebe é que confirma: o técnico (recepção) ou o solicitante (pedido de ajuda).
                LaunchedEffect(r.id) {
                    val end = helps.awaitConclusion(r.id)
                    messenger.show("Ajuda concluída: ${end.label.lowercase()}.")
                    nav.backToShellAndPush(state.shellRoute, AppRoute.PainelAjudador)
                }
                GkLoading(message = if (toDti) "À espera da recepção pelo técnico…" else "À espera que ${r.responsible} confirme…")
                return@LoadContent
            }
            Text("Para a demonstração, confirme a entrega:", style = AppType.caption)
            Spacer(Modifier.height(12.dp))
            GkButton(
                if (busy) "A registar…" else if (toDti) "Simular recepção pelo DTI" else "Confirmar devolução ao solicitante",
                onClick = if (busy) null else ({
                    busy = true
                    error = null
                    scope.launch {
                        val res = if (toDti) helps.deliverToDti(r.id, technicianName = r.technicianName).fold({ null }, { it })
                        else helps.returnToSolicitante(r.id).fold({ null }, { it })
                        if (res == null) nav.replace(AppRoute.AjudaConcluida(args)) else error = res
                        busy = false
                    }
                }),
            )
        }
    }
}

/** R4 / R4s · Ajuda concluída (DTI ou solicitante). */
@Composable
fun AjudaConcluidaScreen(args: HelpDeliveryArgs) {
    val nav = LocalNavigator.current
    val state = LocalAppState.current
    val toDti = args.target == DeliveryTarget.DTI
    val load by rememberLoad(args) {
        sl<RequestRepository>().byId(args.requestId).getOrThrow() to sl<HelpRepository>().forRequest(args.requestId)
    }
    val isAjudador = load.readyValue?.second?.ajudador == state.displayName
    GkSuccessView(
        title = if (toDti) "Entregue ao DTI" else "Devolvido ao solicitante",
        overline = "Sucesso • Ajuda",
        icon = Icons.Outlined.VolunteerActivism,
        actions = {
            GkButton("Concluir", onClick = { nav.backToShell(state.shellRoute) })
            if (isAjudador) {
                GkButton("Painel do Ajudador", variant = GkButtonVariant.TEXT, onClick = { nav.backToShellAndPush(state.shellRoute, AppRoute.PainelAjudador) })
            }
        },
    ) {
        LoadContent(load) { (r, help) ->
            GkDetailSection(
                listOf(
                    "Pedido" to r.code,
                    "Solicitante" to (help?.solicitante ?: r.requesterName),
                    "Ajudador" to (help?.ajudador ?: "—"),
                    (if (toDti) "Estado final" to r.status.label else "Estado" to "Devolvido ao solicitante"),
                    "Data / hora" to DatePt.dateTime(r.returnedAt ?: AppClock.now()),
                ),
            )
            Spacer(Modifier.height(14.dp))
            GkBanner(
                tone = GkBannerTone.SUCCESS,
                message = if (toDti) "O Ajudador entregou os equipamentos ao DTI em nome de ${help?.solicitante ?: r.requesterName}. Todos os eventos ficaram no rastreio."
                else "Os equipamentos voltaram a ${help?.solicitante ?: r.requesterName}. A responsabilidade sempre foi do solicitante.",
            )
        }
    }
}
