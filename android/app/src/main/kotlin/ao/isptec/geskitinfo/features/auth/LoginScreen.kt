package ao.isptec.geskitinfo.features.auth

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Engineering
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.GMobiledata
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ao.isptec.geskitinfo.core.di.sl
import ao.isptec.geskitinfo.core.navigation.AppRoute
import ao.isptec.geskitinfo.core.navigation.LocalNavigator
import ao.isptec.geskitinfo.core.theme.AppColors
import ao.isptec.geskitinfo.core.theme.AppType
import ao.isptec.geskitinfo.core.ui.GkBanner
import ao.isptec.geskitinfo.core.ui.GkBannerTone
import ao.isptec.geskitinfo.core.ui.GkButton
import ao.isptec.geskitinfo.core.ui.GkButtonVariant
import ao.isptec.geskitinfo.core.ui.GkLoading
import ao.isptec.geskitinfo.core.ui.GkLogo
import ao.isptec.geskitinfo.core.ui.GkOrDivider
import ao.isptec.geskitinfo.core.ui.GkScreenScaffold
import ao.isptec.geskitinfo.core.ui.GkTextField
import ao.isptec.geskitinfo.core.utils.GkResult
import ao.isptec.geskitinfo.data.models.Session
import ao.isptec.geskitinfo.data.repositories.AuthRepository
import ao.isptec.geskitinfo.state.LocalAppState
import kotlinx.coroutines.launch

/** A1 · Login (F2). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen() {
    val nav = LocalNavigator.current
    val state = LocalAppState.current
    val auth = remember { sl<AuthRepository>() }
    val scope = rememberCoroutineScope()

    var email by rememberSaveable { mutableStateOf("") }
    var pass by rememberSaveable { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var showDemo by remember { mutableStateOf(false) }

    fun run(action: suspend () -> GkResult<Session>) {
        loading = true
        error = null
        scope.launch {
            action().fold(
                ok = { enterSession(nav, state, it) },
                err = { error = it },
            )
            loading = false
        }
    }

    GkScreenScaffold(
        header = {
            Column(Modifier.fillMaxWidth().padding(start = 16.dp, top = 40.dp, end = 16.dp, bottom = 30.dp)) {
                GkLogo(size = 52.dp)
                Spacer(Modifier.height(14.dp))
                Text("GesKitInfo", style = AppType.h1.copy(color = Color.White, fontSize = 28.sp, lineHeight = 34.sp, letterSpacing = (-0.4).sp))
                Spacer(Modifier.height(4.dp))
                Text("Gestão de Empréstimo de Equipamentos • DTI/ISPTEC", style = AppType.body14.copy(color = Color.White.copy(alpha = 0.9f)))
            }
        },
    ) {
        Text("Iniciar sessão", style = AppType.h1)
        Spacer(Modifier.height(16.dp))
        GkTextField(
            label = "Email institucional",
            value = email,
            onValueChange = { email = it; error = null },
            hint = "nome@isptec.co.ao",
            icon = Icons.Outlined.Mail,
            keyboardType = KeyboardType.Email,
        )
        Spacer(Modifier.height(14.dp))
        GkTextField(
            label = "Palavra-passe",
            value = pass,
            onValueChange = { pass = it; error = null },
            hint = "A sua palavra-passe",
            icon = Icons.Outlined.Lock,
            obscure = true,
        )
        error?.let {
            Spacer(Modifier.height(12.dp))
            GkBanner(message = it, tone = GkBannerTone.DANGER)
        }
        Spacer(Modifier.height(16.dp))
        if (loading) {
            GkLoading(Modifier.padding(vertical = 0.dp))
        } else {
            GkButton("Entrar", onClick = { run { auth.login(email.trim(), pass) } })
        }
        Spacer(Modifier.height(14.dp))
        GkOrDivider()
        Spacer(Modifier.height(14.dp))
        GkButton(
            "Entrar com Google",
            icon = Icons.Rounded.GMobiledata,
            variant = GkButtonVariant.NEUTRAL,
            onClick = if (loading) null else ({ nav.push(AppRoute.Google) }),
        )
        Spacer(Modifier.height(4.dp))
        TextButton(onClick = { showDemo = true }, enabled = !loading, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Entrar como…", style = AppType.caption.copy(color = AppColors.primary, fontWeight = FontWeight.W600))
        }
        HorizontalDivider(color = AppColors.border)
        Spacer(Modifier.height(8.dp))
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Ainda não tem conta institucional?", style = AppType.caption)
            TextButton(onClick = { nav.push(AppRoute.Registo) }, enabled = !loading) {
                Text("Criar conta", style = AppType.label.copy(color = AppColors.primary))
            }
        }
    }

    if (showDemo) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(onDismissRequest = { showDemo = false }, sheetState = sheetState, containerColor = Color.White) {
            Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 24.dp).navigationBarsPadding()) {
                Text("Entrar como…", style = AppType.h2)
                Spacer(Modifier.height(4.dp))
                Text("Contas de demonstração (palavra-passe $DEMO_PASSWORD).", style = AppType.caption)
                Spacer(Modifier.height(16.dp))
                val icons = listOf(Icons.Outlined.Person, Icons.Outlined.Engineering, Icons.Outlined.Handshake)
                demoAccounts.forEachIndexed { i, acc ->
                    if (i > 0) Spacer(Modifier.height(10.dp))
                    GkButton(
                        "${acc.roleLabel} — ${acc.name}",
                        icon = icons[i],
                        variant = if (i == 0) GkButtonVariant.PRIMARY else GkButtonVariant.NEUTRAL,
                        onClick = {
                            showDemo = false
                            run { auth.login(acc.email, DEMO_PASSWORD) }
                        },
                    )
                }
            }
        }
    }
}
