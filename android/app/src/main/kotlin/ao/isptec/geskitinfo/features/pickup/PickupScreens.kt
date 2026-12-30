package ao.isptec.geskitinfo.features.pickup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ReportGmailerrorred
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ao.isptec.geskitinfo.core.di.sl
import ao.isptec.geskitinfo.core.navigation.AppRoute
import ao.isptec.geskitinfo.core.navigation.EquipmentArgs
import ao.isptec.geskitinfo.core.navigation.LocalNavigator
import ao.isptec.geskitinfo.core.navigation.ProblemArgs
import ao.isptec.geskitinfo.core.theme.AppColors
import ao.isptec.geskitinfo.core.theme.AppType
import ao.isptec.geskitinfo.core.ui.GkBanner
import ao.isptec.geskitinfo.core.ui.GkBannerTone
import ao.isptec.geskitinfo.core.ui.GkButton
import ao.isptec.geskitinfo.core.ui.GkButtonVariant
import ao.isptec.geskitinfo.core.ui.GkCard
import ao.isptec.geskitinfo.core.ui.GkDetailSection
import ao.isptec.geskitinfo.core.ui.GkDivider
import ao.isptec.geskitinfo.core.ui.GkDropdown
import ao.isptec.geskitinfo.core.ui.GkEquipmentTile
import ao.isptec.geskitinfo.core.ui.GkErrorText
import ao.isptec.geskitinfo.core.ui.GkHeader
import ao.isptec.geskitinfo.core.ui.GkIconBox
import ao.isptec.geskitinfo.core.ui.GkInfoRow
import ao.isptec.geskitinfo.core.ui.GkNote
import ao.isptec.geskitinfo.core.ui.GkScreenScaffold
import ao.isptec.geskitinfo.core.ui.GkSuccessView
import ao.isptec.geskitinfo.core.ui.GkTextField
import ao.isptec.geskitinfo.core.ui.LoadContent
import ao.isptec.geskitinfo.core.ui.rememberLoad
import ao.isptec.geskitinfo.core.utils.AppClock
import ao.isptec.geskitinfo.core.utils.DatePt
import ao.isptec.geskitinfo.data.models.Equipment
import ao.isptec.geskitinfo.data.models.LoanRequest
import ao.isptec.geskitinfo.data.models.ProblemReport
import ao.isptec.geskitinfo.data.models.ProblemType
import ao.isptec.geskitinfo.data.repositories.EquipmentRepository
import ao.isptec.geskitinfo.data.repositories.RequestRepository
import ao.isptec.geskitinfo.features.common.equipmentsOf
import ao.isptec.geskitinfo.features.common.shellRoute
import ao.isptec.geskitinfo.features.common.vector
import ao.isptec.geskitinfo.services.LocalMessenger
import ao.isptec.geskitinfo.state.LocalAppState
import kotlinx.coroutines.launch

/** Lista de equipamentos com toque para o detalhe (S2, S2r, T5). */
@Composable
internal fun EquipmentList(eqs: List<Equipment>, modifier: Modifier = Modifier, onOpen: ((Equipment) -> Unit)? = null) {
    LazyColumn(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(eqs, key = { it.code }) { eq ->
            GkEquipmentTile(
                name = eq.name,
                code = eq.code,
                icon = eq.icon.vector,
                subtitle = eq.category,
                onClick = onOpen?.let { { it(eq) } },
                trailing = if (onOpen != null) ({ Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = AppColors.inkMuted) }) else null,
            )
        }
    }
}

/** S2 · Confirmar levantamento (após ler o código do pedido). */
@Composable
fun ConfirmarLevantamentoScreen(requestId: String) {
    val nav = LocalNavigator.current
    val state = LocalAppState.current
    val scope = rememberCoroutineScope()
    val repo = remember { sl<RequestRepository>() }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var askCancel by remember { mutableStateOf(false) }
    var refresh by remember { mutableIntStateOf(0) }

    val load by rememberLoad(requestId, refresh) {
        val r = repo.byId(requestId).getOrThrow()
        r to equipmentsOf(r)
    }

    GkScreenScaffold(
        header = { GkHeader("Confirmar levantamento", "Verifique os equipamentos") },
        scrollable = false,
        footer = {
            val r = (load as? ao.isptec.geskitinfo.core.ui.Load.Ready)?.value?.first
            GkButton(
                if (busy) "A confirmar…" else "Confirmar levantamento",
                onClick = if (busy || r == null) null else ({
                    busy = true
                    error = null
                    scope.launch {
                        repo.confirmPickup(r.id).fold(
                            ok = { nav.backToShellAndPush(state.shellRoute, AppRoute.LevantamentoConcluido(r.id)) },
                            err = { error = it; refresh++ }, // o técnico pode ter alterado o pedido
                        )
                        busy = false
                    }
                }),
            )
            GkButton("Cancelar levantamento", variant = GkButtonVariant.DANGER, onClick = if (busy) null else ({ askCancel = true }))
        },
    ) {
        LoadContent(load) { (r, eqs) ->
            GkBanner(
                tone = GkBannerTone.INFO,
                title = "Pedido ${r.code}",
                message = "Registado por ${r.technicianName}. Confirme que recebeu todos os equipamentos — a confirmação é assinada (não-repúdio).",
            )
            error?.let {
                Spacer(Modifier.height(12.dp))
                GkBanner(message = it, tone = GkBannerTone.DANGER)
            }
            Spacer(Modifier.height(16.dp))
            Text("Equipamentos (${eqs.size})", style = AppType.h2.copy(fontSize = 16.sp))
            Spacer(Modifier.height(10.dp))
            EquipmentList(eqs, Modifier.weight(1f)) { nav.push(AppRoute.DetalheEquipamento(EquipmentArgs(it.code, requestId = r.id))) }
        }
    }

    if (askCancel) {
        val r = (load as? ao.isptec.geskitinfo.core.ui.Load.Ready)?.value?.first
        AlertDialog(

            onDismissRequest = { askCancel = false },
            title = { Text("Cancelar levantamento?") },
            text = { Text("pedido vai ser cancelado e isso não se pode desfazer") },
            confirmButton = { TextButton(onClick = { askCancel=false
                busy = true
                scope.launch{
                    repo.cancel(r?.id?:"").fold(
                        ok = { nav.backToShell(state.shellRoute
                        ) },
                        err = { error = it },
                    )
                    busy = false
                }}) { Text("Cancelar levantamento", color = AppColors.danger) } },
            dismissButton = { TextButton(onClick = { askCancel = false }) { Text("Voltar") } },
            containerColor = AppColors.surface,
        )
    }
}

/** S3 / S3c / S3t · Detalhe de equipamento (com os problemas já relatados no pedido). */
@Composable
fun DetalheEquipamentoScreen(args: EquipmentArgs) {
    val nav = LocalNavigator.current
    val load by rememberLoad(args) {
        val request = args.requestId?.let { sl<RequestRepository>().byId(it).valueOrNull }
        val eq = request?.equipments?.firstOrNull { it.code == args.code } ?: sl<EquipmentRepository>().details(args.code).getOrThrow()
        val problems = request?.problems.orEmpty().filter { it.equipmentCode == eq.code }
        eq to problems
    }

    GkScreenScaffold(
        header = { GkHeader("Detalhe do equipamento", if (args.consulta) "Consulta" else args.code) },
        footer = if (args.consulta) null else ({
            GkButton(
                "Relatar problema",
                icon = Icons.Outlined.ReportGmailerrorred,
                variant = GkButtonVariant.NEUTRAL,
                onClick = { nav.push(AppRoute.RelatarProblema(ProblemArgs(args.code, args.requestId, args.technicianView))) },
            )
        }),
    ) {
        LoadContent(load) { (eq, problems) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                GkIconBox(eq.icon.vector, size = 64.dp, iconSize = 32.dp, radius = 16.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(eq.name, style = AppType.h2)
                    Spacer(Modifier.height(4.dp))
                    Text("${eq.code} • ${eq.category}", style = AppType.code.copy(fontSize = 12.sp, color = AppColors.inkMuted))
                }
            }
            Spacer(Modifier.height(16.dp))
            GkCard {
                GkInfoRow("Código", eq.code)
                GkDivider()
                GkInfoRow("Categoria", eq.category)
                GkDivider()
                GkInfoRow("Nº de série", eq.serial.ifEmpty { "—" })
                GkDivider()
                GkInfoRow("Estado", if (problems.isEmpty()) eq.condition else "Com problema relatado", valueColor = if (problems.isEmpty()) AppColors.ink else AppColors.danger)
            }
            if (eq.description.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Text("Descrição", style = AppType.label)
                Spacer(Modifier.height(6.dp))
                Text(eq.description, style = AppType.body13)
            }
            if (problems.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Text("Problemas relatados (${problems.size})", style = AppType.label)
                problems.forEach { p ->
                    Spacer(Modifier.height(8.dp))
                    GkBanner(tone = GkBannerTone.WARNING, title = p.type.label, message = "${p.description}\n${DatePt.dateTime(p.reportedAt)}")
                }
            }
        }
    }
}

/** S4 / S4t · Relatar problema num equipamento. */
@Composable
fun RelatarProblemaScreen(args: ProblemArgs) {
    val nav = LocalNavigator.current
    val messenger = LocalMessenger.current
    val scope = rememberCoroutineScope()
    var typeName by rememberSaveable { mutableStateOf<String?>(null) }
    var desc by rememberSaveable { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val type = typeName?.let { ProblemType.valueOf(it) }

    fun submit() {
        error = when {
            type == null -> "Seleccione o tipo de problema."
            desc.isBlank() -> "Descreva o problema detectado."
            args.requestId == null -> "Este equipamento não está associado a um pedido."
            else -> null
        }
        if (error != null) return
        busy = true
        scope.launch {
            val report = ProblemReport(args.code, type!!, desc.trim(), AppClock.now())
            sl<RequestRepository>().reportProblem(args.requestId!!, report).fold(
                ok = {
                    messenger.show("Problema relatado e registado no pedido ${it.code}.")
                    nav.pop()
                },
                err = { error = it },
            )
            busy = false
        }
    }

    GkScreenScaffold(header = { GkHeader("Relatar problema", args.code) }) {
        GkDropdown(
            label = "Tipo de problema",
            items = ProblemType.entries,
            value = type,
            onSelect = { typeName = it.name; error = null },
            hint = "Seleccione o tipo",
            icon = Icons.Outlined.ReportGmailerrorred,
            itemLabel = { it.label },
        )
        Spacer(Modifier.height(14.dp))
        GkTextField(
            label = "Descrição",
            value = desc,
            onValueChange = { desc = it; error = null },
            hint = "Descreva o problema detectado no equipamento",
            maxLines = 4,
        )
        error?.let {
            Spacer(Modifier.height(12.dp))
            GkErrorText(it)
        }
        Spacer(Modifier.height(16.dp))
        GkBanner(
            tone = GkBannerTone.INFO,
            message = if (args.technicianView) "O problema fica no rastreio do pedido e no estado do equipamento." else "O DTI é informado. Relatar no levantamento protege-o de responsabilidade por danos anteriores.",
        )
        Spacer(Modifier.height(16.dp))
        GkButton(if (busy) "A enviar…" else "Registar problema", onClick = if (busy) null else ::submit)
    }
}

/** S5 · Levantamento concluído. */
@Composable
fun LevantamentoConcluidoScreen(requestId: String) {
    val nav = LocalNavigator.current
    val state = LocalAppState.current
    val load by rememberLoad(requestId) { sl<RequestRepository>().byId(requestId).getOrThrow() }
    GkSuccessView(
        title = "Levantamento confirmado",
        actions = {
            GkButton("Ver os meus pedidos", onClick = { nav.backToShellAndPush(state.shellRoute, AppRoute.MeusPedidos) })
            GkButton("Voltar ao início", variant = GkButtonVariant.TEXT, onClick = { nav.backToShell(state.shellRoute) })
        },
    ) {
        LoadContent(load) { r: LoanRequest ->
            GkDetailSection(
                listOf(
                    "Código do pedido" to r.code,
                    "Devolução prevista" to DatePt.dateTime(r.dueAt),
                    "Local de devolução" to (r.place ?: "DTI • Bloco A, Piso 1"),
                    "Técnico DTI" to r.technicianName,
                ),
            )
            Spacer(Modifier.height(14.dp))
            GkBanner(
                tone = GkBannerTone.INFO,
                title = "Nota de cuidados",
                message = "Transporte os equipamentos na bolsa de protecção, evite humidade e calor, e devolva-os com todos os cabos e acessórios no balcão do DTI até ao prazo indicado.",
            )
            Spacer(Modifier.height(14.dp))
            GkNote("Registo assinado digitalmente (não-repúdio).", Icons.Outlined.VerifiedUser, modifier = Modifier.fillMaxWidth())
        }
    }
}
