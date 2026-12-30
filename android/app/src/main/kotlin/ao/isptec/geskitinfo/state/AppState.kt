package ao.isptec.geskitinfo.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

/** Perfil activo na sessão. */
enum class AppProfile { SOLICITANTE, TECNICO }

/** Local simulado do dispositivo (painel de simulação do Perfil). */
enum class SimLocation(val label: String) {
    DTI_CENTRAL("DTI • Bloco A (Wi-Fi)"),
    SALA_PROFESSORES("Sala dos Professores (GPS)"),
    FORA_ISPTEC("Fora do ISPTEC");

    /** Está dentro de um local registado do ISPTEC? */
    val noIsptec: Boolean get() = this != FORA_ISPTEC

    /** Está no balcão do DTI (onde se levanta/devolve)? */
    val noDti: Boolean get() = this == DTI_CENTRAL
}

/**
 * Estado global da aplicação: sessão, perfil activo e flags de simulação.
 *
 * Usa estado observável do Compose (`mutableStateOf`): qualquer tela que leia
 * estas propriedades recompõe-se quando mudam. Mantém apenas dados primitivos;
 * os modelos de domínio vivem na camada `data/` e chegam via repositórios.
 */
class AppState {
    /** Sem servidor: dados de demonstração e botões "Simular…". Definido no arranque. */
    var simulated by mutableStateOf(true)

    var userId by mutableStateOf("")
        private set
    var profile by mutableStateOf<AppProfile?>(null)
        private set
    var displayName by mutableStateOf("")
        private set
    var initials by mutableStateOf("")
        private set
    var email by mutableStateOf("")
        private set
    var department by mutableStateOf("")
        private set
    var sessionId by mutableStateOf("")
        private set

    // Painel de simulação
    var simLocation by mutableStateOf(SimLocation.DTI_CENTRAL)
    var online by mutableStateOf(true)
    var sessionExpired by mutableStateOf(false)
        private set

    val isLoggedIn: Boolean get() = profile != null
    val isTecnico: Boolean get() = profile == AppProfile.TECNICO

    fun login(
        profile: AppProfile,
        displayName: String,
        initials: String,
        email: String,
        department: String,
        sessionId: String,
        userId: String = "",
    ) {
        this.userId = userId
        this.profile = profile
        this.displayName = displayName
        this.initials = initials
        this.email = email
        this.department = department
        this.sessionId = sessionId
        sessionExpired = false
    }

    fun logout() {
        userId = ""
        profile = null
        displayName = ""
        initials = ""
        email = ""
        department = ""
        sessionId = ""
        sessionExpired = false
    }

    fun forceSessionExpired() {
        sessionExpired = true
    }

    fun clearSessionExpired() {
        sessionExpired = false
    }
}

/** Disponibiliza o [AppState] à árvore de composição (equivalente ao AppScope). */
val LocalAppState = staticCompositionLocalOf<AppState> { error("AppState não fornecido.") }
