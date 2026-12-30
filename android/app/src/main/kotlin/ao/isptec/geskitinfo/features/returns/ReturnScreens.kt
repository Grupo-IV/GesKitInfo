package ao.isptec.geskitinfo.features.returns

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ao.isptec.geskitinfo.core.di.sl
import ao.isptec.geskitinfo.core.navigation.AppRoute
import ao.isptec.geskitinfo.core.navigation.LocalNavigator
import ao.isptec.geskitinfo.core.theme.AppType
import ao.isptec.geskitinfo.core.ui.GkBanner
import ao.isptec.geskitinfo.core.ui.GkBannerTone
import ao.isptec.geskitinfo.core.ui.GkButton
import ao.isptec.geskitinfo.core.ui.GkButtonVariant
import ao.isptec.geskitinfo.core.ui.GkDetailSection
import ao.isptec.geskitinfo.core.ui.GkHeader
import ao.isptec.geskitinfo.core.ui.GkLoading
import ao.isptec.geskitinfo.core.ui.GkScreenScaffold
import ao.isptec.geskitinfo.core.ui.GkSuccessView
import ao.isptec.geskitinfo.core.ui.LoadContent
import ao.isptec.geskitinfo.core.ui.QrCodeView
import ao.isptec.geskitinfo.core.ui.rememberLoad
import ao.isptec.geskitinfo.core.utils.AppClock
import ao.isptec.geskitinfo.core.utils.DatePt
import ao.isptec.geskitinfo.data.models.LoanRequest
import ao.isptec.geskitinfo.data.models.RequestStatus
import ao.isptec.geskitinfo.data.repositories.RequestRepository
import ao.isptec.geskitinfo.features.common.shellRoute
import ao.isptec.geskitinfo.services.LocationService
import ao.isptec.geskitinfo.state.LocalAppState
import kotlinx.coroutines.launch

/** S8 · Devolver — disponibiliza o código do pedido para o DTI ler. */
@Composable
fun DevolverScreen(requestId: String) {
    val nav = LocalNavigator.current
    val state = LocalAppState.current
    val scope = rememberCoroutineScope()
    val repo = remember { sl<RequestRepository>() }
    val location = remember { sl<LocationService>() }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val load by rememberLoad(requestId) { repo.byId(requestId).getOrThrow() }

    GkScreenScaffold(header = { GkHeader("Devolver", "Apresente o código ao DTI") }) {
        LoadContent(load) { r: LoanRequest ->
            Spacer(Modifier.height(8.dp))
            QrCodeView(data = r.code, caption = "O técnico lê este código para receber", modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(20.dp))
            if (!r.isActive) {
                GkBanner(tone = GkBannerTone.WARNING, message = "Este pedido já foi devolvido (${r.status.label}).")
                return@LoadContent
            }
            GkBanner(
                tone = if (location.isAtDti) GkBannerTone.INFO else GkBannerTone.WARNING,
                message = if (location.isAtDti) "Está no DTI. Apresente este código ao técnico para a recepção."
                else "A devolução é presencial no balcão do DTI (Bloco A). Local actual: ${location.currentLabel()}.",
            )
            error?.let {
                Spacer(Modifier.height(12.dp))
                GkBanner(message = it, tone = GkBannerTone.DANGER)
            }
            Spacer(Modifier.height(16.dp))
            if (!state.simulated) {
                LaunchedEffect(r.id) {
                    repo.awaitReturn(r.id).fold(ok = { nav.replace(AppRoute.DevolucaoRegistada(it.id)) }, err = { error = it })
                }
                GkLoading(message = "À espera da recepção pelo técnico…")
                return@LoadContent
            }
            Text("Para a demonstração, pode simular a recepção pelo técnico:", style = AppType.caption)
            Spacer(Modifier.height(12.dp))
            GkButton(
                if (busy) "A registar…" else "Simular recepção pelo DTI",
                onClick = if (busy) null else ({
                    busy = true
                    error = null
                    scope.launch {
                        repo.receiveReturn(r.id, technicianName = r.technicianName).fold(
                            ok = { nav.replace(AppRoute.DevolucaoRegistada(r.id)) },
                            err = { error = it },
                        )
                        busy = false
                    }
                }),
            )
        }
    }
}

/** S11 · Devolução registada. */
@Composable
fun DevolucaoRegistadaScreen(requestId: String) {
    val nav = LocalNavigator.current
    val state = LocalAppState.current
    val load by rememberLoad(requestId) { sl<RequestRepository>().byId(requestId).getOrThrow() }
    GkSuccessView(
        title = "Devolução registada",
        actions = {
            GkButton("Ver os meus pedidos", onClick = { nav.backToShellAndPush(state.shellRoute, AppRoute.MeusPedidos) })
            GkButton("Voltar ao início", variant = GkButtonVariant.TEXT, onClick = { nav.backToShell(state.shellRoute) })
        },
    ) {
        LoadContent(load) { r: LoanRequest ->
            GkDetailSection(
                listOf(
                    "Código do pedido" to r.code,
                    "Recebido por" to (r.receivedBy ?: r.technicianName),
                    "Data/hora" to DatePt.dateTime(r.returnedAt ?: AppClock.now()),
                    "Estado final" to r.status.label,
                ),
            )
            Spacer(Modifier.height(14.dp))
            GkBanner(
                tone = GkBannerTone.SUCCESS,
                message = if (r.status == RequestStatus.ARQUIVADO) "Pedido repassado devolvido ao DTI: passou a ARQUIVADO. Registo assinado (não-repúdio)."
                else "Os equipamentos foram devolvidos ao DTI. Registo assinado (não-repúdio).",
            )
        }
    }
}
