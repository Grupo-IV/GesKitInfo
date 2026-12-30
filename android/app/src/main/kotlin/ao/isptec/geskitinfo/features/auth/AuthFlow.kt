package ao.isptec.geskitinfo.features.auth

import ao.isptec.geskitinfo.core.navigation.Navigator
import ao.isptec.geskitinfo.data.models.Session
import ao.isptec.geskitinfo.features.common.shellRoute
import ao.isptec.geskitinfo.state.AppState

/**
 * Após autenticar, actualiza o [AppState] e abre o shell do perfil, limpando a
 * pilha (o logout volta ao login).
 */
fun enterSession(navigator: Navigator, state: AppState, session: Session) {
    val u = session.user
    state.login(
        profile = u.role.profile,
        displayName = u.name,
        initials = u.initials,
        email = u.email,
        department = u.department,
        sessionId = session.sessionId,
        userId = u.id,
    )
    navigator.resetTo(state.shellRoute)
}

/** Contas de demonstração (palavra-passe 1234) — usadas no "Entrar como…" e no A3. */
data class DemoAccount(val name: String, val email: String, val roleLabel: String, val initials: String)

val demoAccounts = listOf(
    DemoAccount("Ana Ramos", "ana.ramos@isptec.co.ao", "Solicitante", "AR"),
    DemoAccount("Manuel Lopes", "manuel.lopes@isptec.co.ao", "Técnico DTI", "ML"),
    DemoAccount("Carlos Silva", "carlos.silva@isptec.co.ao", "Solicitante • Ajudador", "CS"),
)

const val DEMO_PASSWORD = "1234"
