package ao.isptec.geskitinfo.core.navigation

/**
 * Rotas do GesKitInfo com argumentos **tipados** (em vez de mapas soltos).
 *
 * Cada rota indica o [code] da tela no protótipo (ver docs/mapa-de-telas.md).
 * As variantes (ex.: S7-0119) são a mesma rota com argumentos diferentes (D6).
 */
sealed interface AppRoute {
    val code: String

    // ----- Acesso (F1, F2) -----
    data object Login : AppRoute { override val code = "A1" }
    data object Registo : AppRoute { override val code = "A2" }
    data object Google : AppRoute { override val code = "A3" }

    // ----- Shells por perfil -----
    data object SolicitanteShell : AppRoute { override val code = "S1" }
    data object TecnicoShell : AppRoute { override val code = "T1" }

    // ----- Leitura de código (C1a/C1a-rep/C1b/C1c) -----
    /** [demoCode]: código devolvido por "Simular leitura" (ex.: próximo equipamento ainda não lido). */
    data class Scan(val mode: ScanMode, val demoCode: String? = null) : AppRoute { override val code = mode.code }

    // ----- Levantamento do solicitante (F3) -----
    data class ConfirmarLevantamento(val requestId: String) : AppRoute { override val code = "S2" }
    data class DetalheEquipamento(val args: EquipmentArgs) : AppRoute {
        override val code = when {
            args.consulta -> "S3c"
            args.technicianView -> "S3t"
            else -> "S3"
        }
    }
    data class RelatarProblema(val args: ProblemArgs) : AppRoute { override val code = if (args.technicianView) "S4t" else "S4" }
    data class LevantamentoConcluido(val requestId: String) : AppRoute { override val code = "S5" }

    // ----- Técnico: compor e registar pedido (F3) -----
    /** [requestId]: pedido ainda por levantar a editar; omisso = pedido novo. */
    data class ComporPedido(val requestId: String? = null) : AppRoute { override val code = "T2" }
    data class PedidoRegistado(val requestId: String) : AppRoute { override val code = "T3" }
    data class Comprovativo(val requestId: String, val emNomeProprio: Boolean = false) : AppRoute {
        override val code = if (emNomeProprio) "T4m" else "T4"
    }

    // ----- Recepção -----
    data class ConferirDevolucao(val requestId: String) : AppRoute { override val code = "T5" }
    data class RecepcaoConcluida(val requestId: String) : AppRoute { override val code = "T6" }

    // ----- Pedidos, detalhe e devolução (F6, F7) -----
    data object MeusPedidos : AppRoute { override val code = "S6" }
    data class DetalhePedido(val requestId: String) : AppRoute { override val code = "S7" }
    data class Devolver(val requestId: String) : AppRoute { override val code = "S8" }
    data class DevolucaoRegistada(val requestId: String) : AppRoute { override val code = "S11" }

    // ----- Repasse (F5) -----
    data class Repassar(val requestId: String) : AppRoute { override val code = "S9" }
    data class WifiDirect(val args: TransferArgs) : AppRoute { override val code = "S12" }
    data class CodigoRepasse(val args: TransferArgs) : AppRoute {
        override val code = if (args.mode == TransferNavMode.OFFLINE) "S10off" else "S10on"
    }
    data class RepasseConcluido(val requestId: String) : AppRoute { override val code = "S13" }
    data class ConfirmarRepasse(val transferCode: String) : AppRoute { override val code = "S2r" }
    data class RepasseRecebido(val requestId: String) : AppRoute { override val code = "S5r" }

    // ----- Locais (F8) -----
    data object Locais : AppRoute { override val code = "L1" }
    data class DetalheLocal(val locationId: String) : AppRoute { override val code = "L2" }
    data object RegistarLocal : AppRoute { override val code = "L3" }

    // ----- Lembretes (F4), erros e perfil -----
    data object Lembretes : AppRoute { override val code = "X1" }
    data object Erros : AppRoute { override val code = "X3" }
    data object Perfil : AppRoute { override val code = "P1" }

    // ----- Ajuda / roteamento de retransmissão (avançada) -----
    data class PedirAjuda(val requestId: String) : AppRoute { override val code = "R1" }
    data object PainelAjudador : AppRoute { override val code = "R0" }
    data class AjudaRecebida(val requestId: String) : AppRoute { override val code = "R2" }
    data class EntregaEmNome(val args: HelpDeliveryArgs) : AppRoute {
        override val code = if (args.target == DeliveryTarget.DTI) "R3" else "R3s"
    }
    data class AjudaConcluida(val args: HelpDeliveryArgs) : AppRoute {
        override val code = if (args.target == DeliveryTarget.DTI) "R4" else "R4s"
    }
}

/** Modo de leitura de código da tela de leitura. */
enum class ScanMode(val code: String) {
    /** C1a — solicitante lê o código do pedido para levantar. */
    LEVANTAR("C1a"),

    /** C1a-rep — destinatário lê o código de repasse. */
    REPASSE("C1a-rep"),

    /** C1b — técnico lê o código do pedido para receber a devolução. */
    RECEBER("C1b"),

    /** C1c — técnico lê o código de um equipamento ao compor o pedido (devolve o código). */
    EQUIPAMENTO("C1c"),
}

/** Detalhe de equipamento. [consulta] = só leitura; [technicianView] = vista do técnico (recepção). */
data class EquipmentArgs(
    val code: String,
    val requestId: String? = null,
    val consulta: Boolean = false,
    val technicianView: Boolean = false,
)

/** Relatar problema sobre um equipamento. */
data class ProblemArgs(val code: String, val requestId: String? = null, val technicianView: Boolean = false)

/** Modo de repasse (F5): online (servidor) ou offline (Wi-Fi Direct). */
enum class TransferNavMode { ONLINE, OFFLINE }

data class TransferArgs(
    val requestId: String,
    val mode: TransferNavMode = TransferNavMode.ONLINE,
    /** Destinatário do repasse (quando já escolhido). */
    val toUser: String? = null,
    val toUserId: String? = null,
)

/** Entrega em nome (R3/R3s): ao DTI ou de volta ao solicitante. */
enum class DeliveryTarget { DTI, SOLICITANTE }

data class HelpDeliveryArgs(val requestId: String, val target: DeliveryTarget = DeliveryTarget.DTI)
