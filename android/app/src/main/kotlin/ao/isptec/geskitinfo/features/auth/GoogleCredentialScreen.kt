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
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.PersonAddAlt1
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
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
import ao.isptec.geskitinfo.core.ui.GkDropdown
import ao.isptec.geskitinfo.core.ui.GkHeader
import ao.isptec.geskitinfo.core.ui.GkLoading
import ao.isptec.geskitinfo.core.ui.GkScreenScaffold
import ao.isptec.geskitinfo.core.ui.Load
import ao.isptec.geskitinfo.core.ui.rememberLoad
import ao.isptec.geskitinfo.core.utils.GkResult
import ao.isptec.geskitinfo.data.repositories.AuthRepository
import ao.isptec.geskitinfo.services.GoogleAccounts
import ao.isptec.geskitinfo.services.LocalMessenger
import ao.isptec.geskitinfo.state.LocalAppState
import kotlinx.coroutines.launch

/** A3 · Entrar ou registar-se com Google: conta real com servidor, contas de demonstração sem ele. */
@Composable
fun GoogleCredentialScreen() {
    if (LocalAppState.current.simulated) SimulatedGoogleScreen() else RealGoogleScreen()
}

/** Escolhe a conta no Credential Manager; no primeiro acesso pede a área antes de criar a conta. */
@Composable
private fun RealGoogleScreen() {
    val nav = LocalNavigator.current
    val state = LocalAppState.current
    val context = LocalContext.current
    val messenger = LocalMessenger.current
    val auth = remember { sl<AuthRepository>() }
    val accounts = remember { sl<GoogleAccounts>() }
    val scope = rememberCoroutineScope()
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    // Preenchido quando a conta Google é válida mas ainda não existe no GesKitInfo.
    var newAccountToken by remember { mutableStateOf<String?>(null) }

    fun chooseAccount() {
        if (loading) return
        loading = true
        error = null
        newAccountToken = null
        scope.launch {
            when (val token = accounts.idToken(context)) {
                is GkResult.Err -> if (token.code != GoogleAccounts.CANCELLED) error = token.message
                is GkResult.Ok -> when (val session = auth.loginWithGoogle(token.value)) {
                    is GkResult.Ok -> enterSession(nav, state, session.value)
                    is GkResult.Err ->
                        if (session.code == "CONTA_INEXISTENTE") newAccountToken = token.value else error = session.message
                }
            }
            loading = false
        }
    }

    fun register(token: String, areaId: String) {
        loading = true
        error = null
        scope.launch {
            when (val session = auth.registerWithGoogle(token, areaId)) {
                is GkResult.Ok -> {
                    enterSession(nav, state, session.value)
                    messenger.show("Conta criada com sucesso.")
                }
                is GkResult.Err -> {
                    error = session.message
                    // O token dura cerca de uma hora; se expirou, é preciso escolher a conta outra vez.
                    if (session.code == "TOKEN_INVALIDO") newAccountToken = null
                }
            }
            loading = false
        }
    }

    LaunchedEffect(Unit) { chooseAccount() }

    GkScreenScaffold(header = { GkHeader("Continuar com Google", "Conta institucional ISPTEC") }) {
        val token = newAccountToken
        if (token != null) {
            Text("Primeiro acesso", style = AppType.h2)
            Spacer(Modifier.height(8.dp))
            Text("Escolha a sua área para criar a conta.", style = AppType.body13)
            Spacer(Modifier.height(16.dp))
            AreaForm(auth, loading) { register(token, it) }
        } else if (loading) {
            GkLoading()
        } else {
            GkButton("Escolher conta Google", onClick = ::chooseAccount)
        }
        error?.let {
            Spacer(Modifier.height(12.dp))
            GkBanner(message = it, tone = GkBannerTone.DANGER)
        }
        Spacer(Modifier.height(10.dp))
        if (!loading) {
            if (token != null) {
                GkButton("Usar outra conta Google", variant = GkButtonVariant.NEUTRAL, onClick = ::chooseAccount)
                Spacer(Modifier.height(10.dp))
            }
            GkButton("Cancelar", variant = GkButtonVariant.TEXT, onClick = { nav.pop() })
        }
        Spacer(Modifier.height(16.dp))
        InstitutionalOnlyBanner()
    }
}

@Composable
private fun AreaForm(auth: AuthRepository, loading: Boolean, onSubmit: (String) -> Unit) {
    var attempt by remember { mutableIntStateOf(0) }
    var areaId by remember { mutableStateOf<String?>(null) }
    val areas by rememberLoad(attempt) { auth.departments().getOrThrow() }
    when (val a = areas) {
        is Load.Loading -> GkLoading(message = "A carregar os departamentos…")
        is Load.Failed -> {
            GkBanner(message = a.message, tone = GkBannerTone.DANGER)
            Spacer(Modifier.height(8.dp))
            GkButton("Tentar novamente", variant = GkButtonVariant.NEUTRAL, onClick = { attempt++ })
        }
        is Load.Ready -> {
            GkDropdown(
                label = "Área / Departamento",
                items = a.value,
                value = a.value.firstOrNull { it.id == areaId },
                onSelect = { areaId = it.id },
                hint = "Seleccione o departamento",
                icon = Icons.Outlined.Apartment,
                itemLabel = { it.name },
            )
            Spacer(Modifier.height(16.dp))
            if (loading) GkLoading() else GkButton("Criar conta", onClick = areaId?.let { id -> { onSubmit(id) } })
        }
    }
}

@Composable
private fun InstitutionalOnlyBanner() = GkBanner(
    tone = GkBannerTone.INFO,
    message = "Só são aceites contas institucionais @isptec.co.ao. O perfil é dado pelo servidor.",
)

/** Sem servidor: escolher uma das contas de demonstração. */
@Composable
private fun SimulatedGoogleScreen() {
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
                        auth.loginWithGoogle(acc.email).fold(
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
        InstitutionalOnlyBanner()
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
