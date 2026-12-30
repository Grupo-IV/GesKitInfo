package ao.isptec.geskitinfo.features.errors

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ao.isptec.geskitinfo.core.navigation.AppRoute
import ao.isptec.geskitinfo.core.navigation.LocalNavigator
import ao.isptec.geskitinfo.core.theme.AppType
import ao.isptec.geskitinfo.core.ui.GkBanner
import ao.isptec.geskitinfo.core.ui.GkBannerTone
import ao.isptec.geskitinfo.core.ui.GkButton
import ao.isptec.geskitinfo.core.ui.GkButtonVariant
import ao.isptec.geskitinfo.core.ui.GkHeader
import ao.isptec.geskitinfo.core.ui.GkScreenScaffold
import ao.isptec.geskitinfo.state.LocalAppState

/** X3 · Erros globais (sem ligação, sessão expirada, dados em cache). */
@Composable
fun ErrosScreen() {
    val nav = LocalNavigator.current
    val state = LocalAppState.current
    val offline = !state.online
    val expired = state.sessionExpired

    GkScreenScaffold(header = { GkHeader("Estado da ligação", "Erros globais (X3)") }) {
        if (expired) {
            GkBanner(tone = GkBannerTone.DANGER, title = "Sessão expirada", message = "A sua sessão terminou. Inicie sessão novamente para continuar.")
            Spacer(Modifier.height(12.dp))
        }
        if (offline) {
            GkBanner(tone = GkBannerTone.WARNING, title = "Sem ligação", message = "Está offline. Algumas acções (repasse online, sincronização) ficam indisponíveis.")
            Spacer(Modifier.height(12.dp))
        }
        if (expired && !state.simulated) {
            // Nada a acrescentar: basta voltar a entrar.
        } else if (offline || expired) {
            GkBanner(tone = GkBannerTone.INFO, title = "A mostrar dados em cache", message = "Os dados apresentados podem não estar actualizados até a ligação ser reposta.")
        } else {
            GkBanner(tone = GkBannerTone.SUCCESS, title = "Tudo em ordem", message = "Ligado ao servidor central e com sessão válida.")
        }
        Spacer(Modifier.height(20.dp))
        if (expired) {
            GkButton("Iniciar sessão", icon = Icons.AutoMirrored.Rounded.Login, onClick = {
                state.logout()
                nav.resetTo(AppRoute.Login)
            })
            Spacer(Modifier.height(10.dp))
        } else {
            GkButton("Tentar novamente", icon = Icons.Rounded.Refresh, variant = GkButtonVariant.NEUTRAL, onClick = {
                state.online = true
                nav.pop()
            })
        }
        Spacer(Modifier.height(16.dp))
        if (state.simulated) Text("Dica: use o Painel de simulação no Perfil para alternar online/offline e forçar uma sessão expirada.", style = AppType.caption)
    }
}
