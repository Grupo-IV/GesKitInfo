package ao.isptec.geskitinfo.features.scan

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Tag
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import ao.isptec.geskitinfo.core.di.sl
import ao.isptec.geskitinfo.core.navigation.AppRoute
import ao.isptec.geskitinfo.core.navigation.LocalNavigator
import ao.isptec.geskitinfo.core.navigation.ScanMode
import ao.isptec.geskitinfo.core.theme.AppType
import ao.isptec.geskitinfo.core.ui.GkBanner
import ao.isptec.geskitinfo.core.ui.GkBannerTone
import ao.isptec.geskitinfo.core.ui.GkButton
import ao.isptec.geskitinfo.core.ui.GkButtonVariant
import ao.isptec.geskitinfo.core.ui.GkHeader
import ao.isptec.geskitinfo.core.ui.GkLoading
import ao.isptec.geskitinfo.core.ui.GkOrDivider
import ao.isptec.geskitinfo.core.ui.GkScreenScaffold
import ao.isptec.geskitinfo.core.ui.GkTextField
import ao.isptec.geskitinfo.core.ui.ScanFrame
import ao.isptec.geskitinfo.core.utils.GkResult
import ao.isptec.geskitinfo.data.repositories.EquipmentRepository
import ao.isptec.geskitinfo.data.repositories.RequestRepository
import ao.isptec.geskitinfo.data.repositories.TransferRepository
import ao.isptec.geskitinfo.services.ScannerService
import ao.isptec.geskitinfo.state.AppState
import ao.isptec.geskitinfo.state.LocalAppState
import kotlinx.coroutines.launch

private data class ScanCfg(val title: String, val subtitle: String, val label: String, val hint: String)

/** Os códigos do servidor têm 6 algarismos; os dos dados de exemplo têm 4. */
private fun cfgFor(mode: ScanMode, simulated: Boolean) = when (mode) {
    ScanMode.LEVANTAR -> ScanCfg("Ler código do pedido", "Levantamento (C1a)", "Número do pedido", if (simulated) "Ex.: 0124" else "Ex.: 012345")
    ScanMode.REPASSE -> ScanCfg("Ler código de repasse", "Receber repasse (C1a-rep)", "Código de repasse", if (simulated) "Ex.: RP-0123" else "Ex.: RP-012345")
    ScanMode.RECEBER -> ScanCfg("Receber equipamento", "Recepção (C1b)", "Número do pedido", if (simulated) "Ex.: 0123" else "Ex.: 012345")
    ScanMode.EQUIPAMENTO -> ScanCfg("Ler equipamento", "Compor pedido (C1c)", "Código do equipamento", "Ex.: EQ-0412")
}

/**
 * C1a / C1a-rep / C1b / C1c · Leitura de código (QR/numérico) simulada.
 *
 * Valida o código lido antes de avançar (pedido de outra pessoa, já levantado,
 * já devolvido, repasse inexistente…), em vez de abrir uma tela inconsistente.
 * Em [ScanMode.EQUIPAMENTO] devolve o código lido a quem abriu a tela.
 */
@Composable
fun ScanScreen(mode: ScanMode, demoCode: String?) {
    val nav = LocalNavigator.current
    val state = LocalAppState.current
    val scope = rememberCoroutineScope()
    val scanner = remember { sl<ScannerService>() }
    val cfg = cfgFor(mode, state.simulated)

    var code by rememberSaveable { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    // Leitura real com a câmara (F3 · #43). No modo simulado mantém-se o "Simular leitura".
    val context = LocalContext.current
    val useCamera = !state.simulated
    var hasCamera by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED,
        )
    }
    var lastScanned by remember { mutableStateOf<String?>(null) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { hasCamera = it }
    LaunchedEffect(useCamera) { if (useCamera && !hasCamera) permission.launch(Manifest.permission.CAMERA) }

    fun submit(raw: String) {
        val c = raw.trim()
        if (c.isEmpty()) {
            error = "Introduza ou leia um código."
            return
        }
        busy = true
        error = null
        scope.launch {
            when (val outcome = resolve(mode, c, state)) {
                is GkResult.Ok -> outcome.value.let { target ->
                    if (target is ScanTarget.Equipment) nav.pop(target.code) else nav.replace((target as ScanTarget.Route).route)
                }
                is GkResult.Err -> error = outcome.message
            }
            busy = false
        }
    }

    fun simulate() {
        busy = true
        error = null
        scope.launch {
            val expected = demoCode ?: defaultDemo(mode, state)
            val read = scanner.simulateScan(expected)
            code = read
            busy = false
            submit(read)
        }
    }

    GkScreenScaffold(header = { GkHeader(cfg.title, cfg.subtitle) }) {
        BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            val frame = maxWidth * 0.7f
            if (useCamera && hasCamera) {
                QrCameraScanner(Modifier.size(frame).clip(RoundedCornerShape(24.dp))) { scanned ->
                    if (!busy && scanned != lastScanned) {
                        lastScanned = scanned
                        code = scanned
                        submit(scanned)
                    }
                }
            } else {
                ScanFrame(size = frame)
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            when {
                state.simulated -> "Aponte a câmara ao QR do código. Nesta etapa, a leitura é simulada."
                hasCamera -> "Aponte a câmara ao QR do pedido. Sem QR à mão, introduza o código em baixo."
                else -> "Sem acesso à câmara. Conceda a permissão ou introduza o código em baixo."
            },
            textAlign = TextAlign.Center,
            style = AppType.caption,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(16.dp))
        if (busy) {
            GkLoading(message = "A ler…")
        } else if (state.simulated) {
            GkButton("Simular leitura", icon = Icons.Rounded.QrCode2, variant = GkButtonVariant.ACCENT, onClick = ::simulate)
        } else if (!hasCamera) {
            GkButton("Permitir câmara", icon = Icons.Rounded.CameraAlt, variant = GkButtonVariant.ACCENT, onClick = { permission.launch(Manifest.permission.CAMERA) })
        }
        Spacer(Modifier.height(20.dp))
        GkOrDivider("ou introduza manualmente")
        Spacer(Modifier.height(16.dp))
        GkTextField(label = cfg.label, value = code, onValueChange = { code = it; error = null }, hint = cfg.hint, icon = Icons.Rounded.Tag)
        error?.let {
            Spacer(Modifier.height(12.dp))
            GkBanner(message = it, tone = GkBannerTone.DANGER)
        }
        Spacer(Modifier.height(16.dp))
        GkButton("Confirmar código", onClick = if (busy) null else ({ submit(code) }))
    }
}

private sealed interface ScanTarget {
    data class Route(val route: AppRoute) : ScanTarget
    data class Equipment(val code: String) : ScanTarget
}

/** Código usado por "Simular leitura": o mais útil para o utilizador actual. */
private suspend fun defaultDemo(mode: ScanMode, state: AppState): String = when (mode) {
    ScanMode.LEVANTAR -> sl<RequestRepository>().listForResponsible(state.displayName)
        .firstOrNull { it.isActive && !it.pickedUp }?.id ?: "0123"
    ScanMode.REPASSE -> "RP-0123"
    ScanMode.RECEBER -> "0123"
    ScanMode.EQUIPAMENTO -> "EQ-0412"
}

private suspend fun resolve(mode: ScanMode, code: String, state: AppState): GkResult<ScanTarget> {
    val me = state.displayName
    return when (mode) {
        ScanMode.EQUIPAMENTO -> sl<EquipmentRepository>().byCode(code).fold(
            ok = { GkResult.Ok(ScanTarget.Equipment(it.code)) },
            err = { GkResult.Err(it) },
        )
        ScanMode.LEVANTAR -> sl<RequestRepository>().findForPickup(code).fold(
            ok = { r ->
                when {
                    !r.isActive -> GkResult.Err("O pedido ${r.code} já foi encerrado (${r.status.label}).")
                    r.pickedUp -> GkResult.Err("O levantamento do pedido ${r.code} já foi confirmado. Consulte-o em \"Meus pedidos\".")
                    state.simulated && r.requesterName != me -> GkResult.Err("O pedido ${r.code} foi registado para ${r.requesterName}. Só o solicitante o pode levantar.")
                    else -> GkResult.Ok(ScanTarget.Route(AppRoute.ConfirmarLevantamento(r.id)))
                }
            },
            err = { GkResult.Err(it) },
        )
        ScanMode.RECEBER -> sl<RequestRepository>().findForReturn(code).fold(
            ok = { r ->
                when {
                    !r.isActive -> GkResult.Err("O pedido ${r.code} já foi devolvido (${r.status.label}).")
                    !r.pickedUp -> GkResult.Err("O pedido ${r.code} ainda não foi levantado pelo solicitante.")
                    else -> GkResult.Ok(ScanTarget.Route(AppRoute.ConferirDevolucao(r.id)))
                }
            },
            err = { GkResult.Err(it) },
        )
        ScanMode.REPASSE -> sl<TransferRepository>().byCode(code).fold(
            ok = { t ->
                when {
                    t.toUserId != state.userId && t.fromUser == me -> GkResult.Err("Este código foi gerado por si. Quem o lê é o destinatário (${t.toUser}).")
                    (if (t.toUserId != null) t.toUserId != state.userId else t.toUser != me) -> GkResult.Err("Este repasse destina-se a ${t.toUser}, não a si.")
                    else -> GkResult.Ok(ScanTarget.Route(AppRoute.ConfirmarRepasse(t.code)))
                }
            },
            err = { GkResult.Err(it) },
        )
    }
}
