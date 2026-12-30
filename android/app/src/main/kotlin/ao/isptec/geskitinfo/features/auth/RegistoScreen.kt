package ao.isptec.geskitinfo.features.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.rounded.GMobiledata
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ao.isptec.geskitinfo.core.di.sl
import ao.isptec.geskitinfo.core.navigation.AppRoute
import ao.isptec.geskitinfo.core.navigation.LocalNavigator
import ao.isptec.geskitinfo.core.ui.GkBanner
import ao.isptec.geskitinfo.core.ui.GkBannerTone
import ao.isptec.geskitinfo.core.ui.GkButton
import ao.isptec.geskitinfo.core.ui.GkButtonVariant
import ao.isptec.geskitinfo.core.ui.GkDropdown
import ao.isptec.geskitinfo.core.ui.GkHeader
import ao.isptec.geskitinfo.core.ui.GkLoading
import ao.isptec.geskitinfo.core.ui.GkScreenScaffold
import ao.isptec.geskitinfo.core.ui.GkTextField
import ao.isptec.geskitinfo.core.ui.Load
import ao.isptec.geskitinfo.core.ui.rememberLoad
import ao.isptec.geskitinfo.core.utils.Validators
import ao.isptec.geskitinfo.data.repositories.AuthRepository
import ao.isptec.geskitinfo.services.LocalMessenger
import ao.isptec.geskitinfo.state.LocalAppState
import kotlinx.coroutines.launch

/** A2 · Registo (F1). */
@Composable
fun RegistoScreen() {
    val nav = LocalNavigator.current
    val state = LocalAppState.current
    val auth = remember { sl<AuthRepository>() }
    val messenger = LocalMessenger.current
    val scope = rememberCoroutineScope()

    var email by rememberSaveable { mutableStateOf("") }
    var pass by rememberSaveable { mutableStateOf("") }
    var conf by rememberSaveable { mutableStateOf("") }
    var deptId by rememberSaveable { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var attempt by remember { mutableIntStateOf(0) }
    val areas by rememberLoad(attempt) { auth.departments().getOrThrow() }
    val dept = areas.readyValue?.firstOrNull { it.id == deptId }

    fun validate(): String? = when {
        !Validators.isEmail(email) -> "Introduza um email válido."
        !Validators.isInstitutionalEmail(email) -> "Só são aceites contas institucionais ${Validators.INSTITUTIONAL_DOMAIN}."
        dept == null -> "Seleccione o departamento."
        !Validators.isStrongPassword(pass) -> "A palavra-passe deve ter pelo menos 8 caracteres, com letras e números."
        pass != conf -> "As palavras-passe não coincidem."
        else -> null
    }

    fun submit() {
        error = validate()
        if (error != null) return
        loading = true
        scope.launch {
            auth.register(email.trim(), dept!!.id, pass).fold(
                ok = {
                    enterSession(nav, state, it)
                    messenger.show("Conta criada com sucesso.")
                },
                err = { error = it },
            )
            loading = false
        }
    }

    GkScreenScaffold(header = { GkHeader("Criar conta", "Registo de utilizador ISPTEC (F1)") }) {
        GkTextField(
            label = "Email institucional",
            value = email,
            onValueChange = { email = it; error = null },
            hint = "nome@isptec.co.ao",
            icon = Icons.Outlined.Mail,
            keyboardType = KeyboardType.Email,
        )
        Spacer(Modifier.height(14.dp))
        when (val a = areas) {
            is Load.Loading -> GkLoading(message = "A carregar os departamentos…")
            is Load.Failed -> {
                GkBanner(message = a.message, tone = GkBannerTone.DANGER)
                Spacer(Modifier.height(8.dp))
                GkButton("Tentar novamente", variant = GkButtonVariant.NEUTRAL, onClick = { attempt++ })
            }
            is Load.Ready -> GkDropdown(
                label = "Área / Departamento",
                items = a.value,
                value = dept,
                onSelect = { deptId = it.id; error = null },
                hint = "Seleccione o departamento",
                icon = Icons.Outlined.Apartment,
                itemLabel = { it.name },
            )
        }
        Spacer(Modifier.height(14.dp))
        GkTextField(
            label = "Palavra-passe",
            value = pass,
            onValueChange = { pass = it; error = null },
            hint = "Mínimo 8 caracteres, letras e números",
            icon = Icons.Outlined.Lock,
            obscure = true,
        )
        Spacer(Modifier.height(14.dp))
        GkTextField(
            label = "Confirmar palavra-passe",
            value = conf,
            onValueChange = { conf = it; error = null },
            hint = "Repetir palavra-passe",
            icon = Icons.Outlined.Lock,
            obscure = true,
        )
        error?.let {
            Spacer(Modifier.height(12.dp))
            GkBanner(message = it, tone = GkBannerTone.DANGER)
        }
        Spacer(Modifier.height(14.dp))
        GkBanner(
            tone = GkBannerTone.INFO,
            message = "O perfil (Solicitante ou Técnico DTI) é atribuído pelo servidor central. O email tem de ser único.",
        )
        Spacer(Modifier.height(16.dp))
        if (loading) GkLoading() else GkButton("Registar", onClick = ::submit)
        Spacer(Modifier.height(10.dp))
        GkButton(
            "Registar com Google",
            icon = Icons.Rounded.GMobiledata,
            variant = GkButtonVariant.NEUTRAL,
            onClick = if (loading) null else ({ nav.push(AppRoute.Google) }),
        )
    }
}
