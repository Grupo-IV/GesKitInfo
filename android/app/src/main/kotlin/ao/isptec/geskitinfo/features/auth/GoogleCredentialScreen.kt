package ao.isptec.geskitinfo.features.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PersonAddAlt1
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ao.isptec.geskitinfo.core.di.sl
import ao.isptec.geskitinfo.core.navigation.AppRoute
import ao.isptec.geskitinfo.core.navigation.LocalNavigator
import ao.isptec.geskitinfo.core.theme.AppColors
import ao.isptec.geskitinfo.core.theme.AppType
import ao.isptec.geskitinfo.core.ui.GkAvatar
import ao.isptec.geskitinfo.core.ui.GkBanner
import ao.isptec.geskitinfo.core.ui.GkBannerTone
import ao.isptec.geskitinfo.core.ui.GkButton
import ao.isptec.geskitinfo.core.ui.GkButtonVariant
import ao.isptec.geskitinfo.core.ui.GkHeader
import ao.isptec.geskitinfo.core.ui.GkLoading
import ao.isptec.geskitinfo.core.ui.GkScreenScaffold
import ao.isptec.geskitinfo.data.repositories.AuthRepository
import ao.isptec.geskitinfo.state.LocalAppState
import kotlinx.coroutines.launch

/** A3 · Google Credential Manager (simulado): escolher uma conta do dispositivo. */
@Composable
fun GoogleCredentialScreen() {
    val nav = LocalNavigator.current
    val state = LocalAppState.current
    val auth = remember { sl<AuthRepository>() }
    val scope = rememberCoroutineScope()
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    GkScreenScaffold(header = { GkHeader("Gestor de credenciais", "Continuar no GesKitInfo") }) {
        Text("Escolha a conta para continuar", style = AppType.h2)
        Spacer(Modifier.height(16.dp))
        if (loading) {
            GkLoading()
        } else {
            demoAccounts.forEach { acc ->
                AccountTile(acc) {
                    loading = true
                    scope.launch {
                        auth.login(acc.email, DEMO_PASSWORD).fold(
                            ok = { enterSession(nav, state, it) },
                            err = { error = it },
                        )
                        loading = false
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
            error?.let {
                GkBanner(message = it, tone = GkBannerTone.DANGER)
                Spacer(Modifier.height(10.dp))
            }
            Spacer(Modifier.height(6.dp))
            GkButton(
                "Usar outra conta (registo)",
                icon = Icons.Outlined.PersonAddAlt1,
                variant = GkButtonVariant.NEUTRAL,
                onClick = {
                    // Evita empilhar Registo → Google → Registo.
                    if (!nav.popUntil { it == AppRoute.Registo }) nav.replace(AppRoute.Registo)
                },
            )
            Spacer(Modifier.height(10.dp))
            GkButton("Cancelar", variant = GkButtonVariant.TEXT, onClick = { nav.pop() })
        }
        Spacer(Modifier.height(16.dp))
        GkBanner(
            tone = GkBannerTone.INFO,
            message = "Só são aceites contas institucionais @isptec.co.ao. O perfil é dado pelo servidor.",
        )
    }
}

@Composable
private fun AccountTile(acc: DemoAccount, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = AppColors.surfaceAlt,
        border = BorderStroke(1.dp, AppColors.border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            GkAvatar(acc.initials)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(acc.name, style = AppType.label.copy(fontSize = 14.sp))
                Spacer(Modifier.height(2.dp))
                Text("${acc.email} • ${acc.roleLabel}", style = AppType.caption, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = AppColors.inkMuted)
        }
    }
}
