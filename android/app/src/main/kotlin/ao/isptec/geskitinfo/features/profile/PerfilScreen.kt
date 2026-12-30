package ao.isptec.geskitinfo.features.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ao.isptec.geskitinfo.BuildConfig
import ao.isptec.geskitinfo.core.di.sl
import ao.isptec.geskitinfo.core.navigation.AppRoute
import ao.isptec.geskitinfo.core.navigation.LocalNavigator
import ao.isptec.geskitinfo.core.theme.AppColors
import ao.isptec.geskitinfo.core.theme.AppRadius
import ao.isptec.geskitinfo.core.theme.AppType
import ao.isptec.geskitinfo.core.ui.GkAvatar
import ao.isptec.geskitinfo.core.ui.GkButton
import ao.isptec.geskitinfo.core.ui.GkButtonVariant
import ao.isptec.geskitinfo.core.ui.GkCard
import ao.isptec.geskitinfo.core.ui.GkChoiceChip
import ao.isptec.geskitinfo.core.ui.GkDivider
import ao.isptec.geskitinfo.core.ui.GkHeader
import ao.isptec.geskitinfo.core.ui.GkIconBox
import ao.isptec.geskitinfo.core.ui.GkLoading
import ao.isptec.geskitinfo.core.ui.GkScreenScaffold
import ao.isptec.geskitinfo.core.ui.GkSectionTitle
import ao.isptec.geskitinfo.data.mock.MockDatabase
import ao.isptec.geskitinfo.data.repositories.AuthRepository
import ao.isptec.geskitinfo.services.LocalMessenger
import ao.isptec.geskitinfo.state.LocalAppState
import ao.isptec.geskitinfo.state.SimLocation
import kotlinx.coroutines.launch

/** P1 / P1t · Perfil (inclui logout e "Painel de simulação"). */
@Composable
fun PerfilScreen(inShell: Boolean = false) {
    val nav = LocalNavigator.current
    val state = LocalAppState.current
    val scope = rememberCoroutineScope()
    val isTecnico = state.isTecnico
    val roleLabel = if (isTecnico) "Técnico DTI" else "Solicitante"
    var askLogout by remember { mutableStateOf(false) }
    var leaving by remember { mutableStateOf(false) }

    GkScreenScaffold(
        reserveBottomSpace = inShell,
        header = { GkHeader("Perfil", roleLabel, showBack = !inShell) },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GkAvatar(state.initials, size = 56.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(state.displayName, style = AppType.h2)
                Spacer(Modifier.height(2.dp))
                Text(state.email, style = AppType.caption, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(6.dp))
                Text(
                    roleLabel,
                    style = AppType.caption.copy(color = AppColors.primaryDark, fontWeight = FontWeight.W600),
                    modifier = Modifier.background(AppColors.primarySoft, AppRadius.chip).padding(horizontal = 10.dp, vertical = 3.dp),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        GkCard {
            Kv("Área / Departamento", state.department)
            GkDivider()
            Kv("Perfil no servidor", roleLabel)
            GkDivider()
            Kv("Sessão activa", if (state.sessionId.isBlank()) "—" else state.sessionId.take(8) + "…") // o ID completo é secreto
        }
        Spacer(Modifier.height(20.dp))
        GkSectionTitle("Estado e segurança")
        Spacer(Modifier.height(10.dp))
        GkCard(padding = PaddingValues(0.dp)) {
            MenuRow(Icons.Rounded.NotificationsNone, "Lembretes de devolução (F4)", "GPS + Wi-Fi/BLE do campus") { nav.push(AppRoute.Lembretes) }
            GkDivider(0.dp)
            if (!isTecnico) {
                MenuRow(Icons.Outlined.VolunteerActivism, "Painel do Ajudador", "Pedidos de ajuda que recebeu") { nav.push(AppRoute.PainelAjudador) }
                GkDivider(0.dp)
            }
            MenuRow(
                Icons.Outlined.Place,
                "Localização",
                if (isTecnico) "Gerir locais registados pelo DTI" else "Detectar locais registados pelo DTI",
                onClick = if (isTecnico) ({ nav.push(AppRoute.Locais) }) else null,
            )
            GkDivider(0.dp)
            MenuRow(Icons.Rounded.WifiTethering, "Wi-Fi Direct (Termite)", if (state.simulated) "Pronto para repasse offline" else "Repasse offline ainda não disponível")
            GkDivider(0.dp)
            when {
                state.simulated -> MenuRow(Icons.Outlined.VerifiedUser, "Ligação segura", "TLS + chave de assinatura do dispositivo")
                BuildConfig.SERVIDOR_URL.startsWith("https") -> MenuRow(Icons.Outlined.VerifiedUser, "Ligação ao servidor", "Cifrada (TLS)")
                else -> MenuRow(Icons.Outlined.VerifiedUser, "Ligação ao servidor", "Sem cifra — só para desenvolvimento")
            }
        }
        Spacer(Modifier.height(20.dp))
        SimulationPanel()
        Spacer(Modifier.height(20.dp))
        if (leaving) {
            GkLoading(message = "A terminar a sessão…")
        } else {
            GkButton(
                "Terminar sessão",
                icon = Icons.AutoMirrored.Rounded.Logout,
                variant = GkButtonVariant.DANGER,
                onClick = { askLogout = true },
            )
        }
    }

    if (askLogout) {
        AlertDialog(
            onDismissRequest = { askLogout = false },
            title = { Text("Terminar sessão?") },
            text = { Text("Terá de voltar a introduzir a palavra-passe para entrar.") },
            confirmButton = {
                TextButton(onClick = {
                    askLogout = false
                    leaving = true
                    // Só sai da tela depois do pedido: ao sair, este scope é cancelado.
                    scope.launch {
                        sl<AuthRepository>().logout()
                        state.logout()
                        nav.resetTo(AppRoute.Login)
                    }
                }) { Text("Terminar sessão", color = AppColors.danger) }
            },
            dismissButton = { TextButton(onClick = { askLogout = false }) { Text("Cancelar") } },
            containerColor = AppColors.surface,
        )
    }
}

@Composable
private fun Kv(k: String, v: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(k, style = AppType.caption, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(12.dp))
        Text(v, style = AppType.label, textAlign = TextAlign.End, modifier = Modifier.weight(1.2f))
    }
}

@Composable
private fun MenuRow(icon: ImageVector, title: String, subtitle: String, onClick: (() -> Unit)? = null) {
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GkIconBox(icon, size = 40.dp, iconSize = 20.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = AppType.label.copy(fontSize = 14.sp))
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = AppType.caption)
        }
        if (onClick != null) Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = AppColors.inkMuted)
    }
}

/** Painel de simulação: demonstra F4, X3 e o "Local detectado" sem hardware real. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SimulationPanel() {
    val nav = LocalNavigator.current
    val state = LocalAppState.current
    val messenger = LocalMessenger.current
    val db = remember { sl<MockDatabase>() }

    GkSectionTitle("Simulação")
    Spacer(Modifier.height(10.dp))
    GkCard {
        Text("Local actual", style = AppType.label)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SimLocation.entries.forEach { loc ->
                GkChoiceChip(loc.label, selected = state.simLocation == loc, onClick = { state.simLocation = loc })
            }
        }
        // O resto do painel só faz sentido sem servidor.
        if (!state.simulated) return@GkCard
        GkDivider(12.dp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Ligado à rede", style = AppType.label.copy(fontSize = 14.sp))
                Text(if (state.online) "Online (servidor disponível)" else "Offline", style = AppType.caption)
            }
            Switch(
                checked = state.online,
                onCheckedChange = { state.online = it },
                colors = SwitchDefaults.colors(checkedTrackColor = AppColors.primary),
            )
        }
        GkDivider(12.dp)
        GkButton(
            "Forçar sessão expirada",
            variant = GkButtonVariant.NEUTRAL,
            onClick = {
                state.forceSessionExpired()
                nav.push(AppRoute.Erros)
            },
        )
        Spacer(Modifier.height(10.dp))
        GkButton(
            "Repor dados de origem",
            icon = Icons.Rounded.RestartAlt,
            variant = GkButtonVariant.NEUTRAL,
            onClick = {
                db.reset()
                state.simLocation = SimLocation.DTI_CENTRAL
                state.online = true
                state.clearSessionExpired()
                messenger.show("Dados de simulação repostos.")
            },
        )
    }
}
