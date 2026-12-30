package ao.isptec.geskitinfo.data.models

import ao.isptec.geskitinfo.core.utils.initialsOf
import ao.isptec.geskitinfo.state.AppProfile
import java.time.LocalDateTime

// ----- Utilizadores (F1, F2) -----

/** Perfil de um utilizador no sistema. */
enum class UserRole(val label: String) {
    SOLICITANTE("Solicitante"),
    TECNICO("Técnico DTI");

    val profile: AppProfile get() = if (this == TECNICO) AppProfile.TECNICO else AppProfile.SOLICITANTE
}

/** Utilizador do GesKitInfo (solicitante ou técnico DTI). */
data class User(
    val id: String,
    val name: String,
    val email: String,
    val department: String,
    val role: UserRole,
    val password: String,
) {
    /** Iniciais para o avatar (ex.: "Ana Ramos" → "AR"). */
    val initials: String get() = initialsOf(name)
}

/** Sessão activa: associa um ID de sessão ao utilizador autenticado (F2). */
data class Session(val sessionId: String, val user: User)

/** Departamento/área do ISPTEC a que um utilizador está afecto. */
data class Department(val id: String, val name: String) {
    override fun toString() = name
}

/** Departamentos disponíveis no registo (A2). */
object Departments {
    val detInformatica = Department("det-ei", "DET — Engenharia Informática")
    val detElectrotecnica = Department("det-ee", "DET — Engenharia Electrotécnica")
    val detCivil = Department("det-ec", "DET — Engenharia Civil")
    val dti = Department("dti", "DTI — Tecnologias de Informação")
    val dcsa = Department("dcsa", "DCSA — Ciências Sociais Aplicadas")
    val reitoria = Department("reitoria", "Reitoria e Serviços Administrativos")

    val all = listOf(detInformatica, detElectrotecnica, detCivil, dti, dcsa, reitoria)
}

// ----- Equipamentos -----

/** Tipo visual do equipamento (a UI escolhe o ícone; o modelo não depende do Compose). */
enum class EquipmentIcon { PROJECTOR, LAPTOP, CABLE, SWITCH, ROUTER, ETHERNET, OTHER }

/** Equipamento informático sob gestão do DTI. */
data class Equipment(
    /** Código de identificação (ex.: "EQ-0412"). */
    val code: String,
    val name: String,
    val category: String,
    val description: String = "",
    val serial: String = "",
    val condition: String = "Bom estado",
    val icon: EquipmentIcon = EquipmentIcon.OTHER,
    /** Identificador no servidor. */
    val id: String = code,
)

/** Resumo legível (ex.: "Projector + Portátil" ou "Projector + Portátil +1"). */
fun summaryOf(equipments: List<Equipment>): String {
    if (equipments.isEmpty()) return "Pedido sem equipamentos"
    val names = equipments.map { it.name.substringBefore(' ') }
    return if (names.size <= 2) names.joinToString(" + ") else names.take(2).joinToString(" + ") + " +${names.size - 2}"
}

// ----- Pedidos (F3, F6, F7) -----

/** Estado do pedido (F6). */
enum class RequestStatus(val label: String) {
    /** Registado pelo técnico; ninguém o levantou ainda. */
    AGUARDA_LEVANTAMENTO("POR LEVANTAR"),

    /** Solicitante está responsável pelos equipamentos. */
    PENDENTE("PENDENTE"),

    /** Equipamentos devolvidos ao DTI. */
    DEVOLVIDO("DEVOLVIDO"),

    /** Responsabilidade passada a outro funcionário. */
    REPASSADO("REPASSADO"),

    /** Pedido repassado que já foi devolvido ao DTI. */
    ARQUIVADO("ARQUIVADO"),

    // Terminados sem levantamento: pelo técnico, pelo solicitante ou por ninguém ler o código a tempo.
    CANCELADO("CANCELADO"),
    RECUSADO("RECUSADO"),
    EXPIRADO("EXPIRADO"),
}

/** Estado de entrega/devolução, calculado face ao prazo. */
enum class DeliveryStatus(val label: String) { NORMAL("NORMAL"), ATRASADA("ATRASADA") }

/** Tipo de evento no rastreio de um pedido (F7). */
enum class TrackingKind { REGISTADO, LEVANTADO, REPASSADO, AJUDA, DEVOLVIDO, PROBLEMA, ENCERRADO }

/** Um evento na linha temporal de rastreio do pedido. */
data class TrackingEvent(
    val kind: TrackingKind,
    val title: String,
    val description: String,
    val timestamp: LocalDateTime,
)

/** Tipos de problema que podem ser relatados num equipamento (S4). */
enum class ProblemType(val label: String) {
    ECRA("Ecrã / imagem"),
    BATERIA("Bateria / energia"),
    CABOS("Cabos / acessórios em falta"),
    FISICO("Dano físico"),
    LIGACAO("Não liga / avaria"),
    OUTRO("Outro"),
}

/** Problema relatado sobre um equipamento de um pedido. */
data class ProblemReport(
    val equipmentCode: String,
    val type: ProblemType,
    val description: String,
    val reportedAt: LocalDateTime,
)

/**
 * Pedido de empréstimo (F3/F6/F7). Agrega equipamentos, estado, rastreio e
 * problemas relatados.
 */
data class LoanRequest(
    /** Código do pedido (ex.: "0123"); apresentado como "#0123". */
    val id: String,
    val requesterName: String,
    val requesterDepartment: String,
    val technicianName: String,
    val equipmentCodes: List<String>,
    val summary: String,
    val createdAt: LocalDateTime,
    val dueAt: LocalDateTime,
    val status: RequestStatus,
    /** Levantamento confirmado pelo solicitante. */
    val pickedUp: Boolean = false,
    /** Responsável actual (muda com o repasse). Omisso = requesterName. */
    val ownerName: String? = null,
    val transferredToName: String? = null,
    val receivedBy: String? = null,
    val returnedAt: LocalDateTime? = null,
    val transferredAt: LocalDateTime? = null,
    /** Técnico levantou em seu próprio nome (#0121). */
    val byTechnicianOwnName: Boolean = false,
    val events: List<TrackingEvent> = emptyList(),
    val problems: List<ProblemReport> = emptyList(),
    /** Código que se lê ao levantar e devolver, quando é diferente do [id]. */
    val shortCode: String? = null,
    /** Versão do pedido no servidor (controlo de concorrência). */
    val version: Int = 1,
    /** Equipamentos completos, quando vêm com o pedido. */
    val equipments: List<Equipment> = emptyList(),
    val ownerId: String? = null,
    /** Local de levantamento e devolução. */
    val place: String? = null,
    val help: HelpDelegation? = null,
) {
    val code: String get() = "#${shortCode ?: id}"
    val responsible: String get() = ownerName ?: requesterName

    /** Está activo (ainda sob responsabilidade de alguém)? */
    val isActive: Boolean
        get() = status == RequestStatus.AGUARDA_LEVANTAMENTO || status == RequestStatus.PENDENTE || status == RequestStatus.REPASSADO

    /** É [name] (com o id [userId]) quem responde agora pelos equipamentos? */
    fun isResponsible(userId: String, name: String): Boolean = if (ownerId != null) ownerId == userId else responsible == name

    /** Estado de entrega face a um "agora" simulado. */
    fun deliveryStatusAt(now: LocalDateTime): DeliveryStatus =
        if (dueAt.isBefore(now)) DeliveryStatus.ATRASADA else DeliveryStatus.NORMAL
}

// ----- Repasse (F5) -----

/** Modo de entrega do repasse (F5). */
enum class TransferMode(val label: String) {
    /** Mediado pelo servidor central. */
    ONLINE("Online (servidor)"),

    /** Sem infraestrutura, via Wi-Fi Direct (simulado). */
    OFFLINE("Offline (Wi-Fi Direct)"),
}

/** Repasse de um pedido (F5): vincula o pedido ao destinatário, com código, data/hora e local. */
data class Transfer(
    /** Código de repasse (ex.: "RP-0123"). */
    val code: String,
    val requestId: String,
    val fromUser: String,
    val toUser: String,
    val mode: TransferMode,
    val createdAt: LocalDateTime,
    val location: String,
    val toUserId: String? = null,
    /** Resumo do pedido: o destinatário ainda não o pode consultar por id. */
    val request: LoanRequest? = null,
)

// ----- Ajuda / roteamento de retransmissão (avançada) -----

/** Estado de uma delegação de ajuda. */
enum class HelpStatus(val label: String) {
    /** Enviada ao Ajudador, à espera de aceitação. */
    PENDENTE("AGUARDA ACEITAÇÃO"),

    /** O Ajudador aceitou e tem os equipamentos consigo. */
    ACEITE("EM CURSO"),

    /** O Ajudador recusou o pedido de ajuda. */
    RECUSADA("RECUSADA"),

    /** O solicitante desistiu, ou os equipamentos foram devolvidos antes de ser aceite. */
    CANCELADA("CANCELADA"),

    /** O Ajudador entregou ao DTI em nome do solicitante. */
    ENTREGUE_DTI("ENTREGUE AO DTI"),

    /** O Ajudador devolveu os equipamentos ao solicitante. */
    DEVOLVIDO_SOLICITANTE("DEVOLVIDA AO SOLICITANTE");

    /** Ocupa o "lugar" de Ajudador do pedido (máx. 1 activo). */
    val isActive: Boolean get() = this == PENDENTE || this == ACEITE
}

/**
 * Delegação de ajuda: o solicitante delega a devolução a um Ajudador.
 *
 * Regra (enunciado): no máximo 1 Ajudador por pedido num dado instante; o
 * Ajudador só pode entregar ao DTI ou devolver ao solicitante.
 */
data class HelpDelegation(
    val requestId: String,
    val solicitante: String,
    val ajudador: String,
    val status: HelpStatus,
    val createdAt: LocalDateTime,
    /** Identificador no servidor. */
    val id: String = "",
)

// ----- Locais (F8) -----

/** Tipo de coordenada de um local (F8). */
enum class LocationKind { GPS, WIFI_BLE }

/**
 * Local registado pelos técnicos do DTI: associa um nome legível a um conjunto
 * geográfico — coordenadas GPS (lat/lon/raio) **ou** IDs de Wi-Fi/BLE.
 */
data class LocationZone(
    val id: String,
    val name: String,
    val kind: LocationKind,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val radiusMeters: Int? = null,
    val wifiIds: List<String> = emptyList(),
    val createdBy: String = "DTI",
    /** É o balcão do DTI (onde se levanta/devolve). */
    val isDti: Boolean = false,
) {
    val coordinatesLabel: String
        get() = when (kind) {
            LocationKind.GPS -> "%.7f, %.7f • raio %d m".format(java.util.Locale.ROOT, latitude ?: 0.0, longitude ?: 0.0, radiusMeters ?: 0)
            LocationKind.WIFI_BLE -> wifiIds.joinToString(" • ")
        }
}

// ----- Lembretes (F4) -----

/** Severidade de um lembrete de devolução (F4). */
enum class ReminderLevel { INFO, ATRASADA }

/** Lembrete de devolução apresentado ao utilizador (F4). */
data class Reminder(
    val id: String,
    val requestId: String,
    val title: String,
    val message: String,
    val level: ReminderLevel,
    val createdAt: LocalDateTime,
    /** Para pedidos ATRASADA, o lembrete também é enviado por email (simulado). */
    val viaEmail: Boolean = false,
)
