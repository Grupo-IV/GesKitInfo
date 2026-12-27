package ao.isptec.geskitinfo.data.repositories

import ao.isptec.geskitinfo.core.utils.GkResult
import ao.isptec.geskitinfo.data.models.Equipment
import ao.isptec.geskitinfo.data.models.HelpDelegation
import ao.isptec.geskitinfo.data.models.LoanRequest
import ao.isptec.geskitinfo.data.models.LocationZone
import ao.isptec.geskitinfo.data.models.ProblemReport
import ao.isptec.geskitinfo.data.models.Reminder
import ao.isptec.geskitinfo.data.models.Session
import ao.isptec.geskitinfo.data.models.Transfer
import ao.isptec.geskitinfo.data.models.TransferMode
import ao.isptec.geskitinfo.data.models.User
import ao.isptec.geskitinfo.data.models.UserRole

/** Autenticação (F1, F2). Implementação real virá na Etapa 3. */
interface AuthRepository {
    suspend fun login(email: String, password: String): GkResult<Session>
    suspend fun register(email: String, department: String, password: String): GkResult<Session>

    /** Registo/login via Google Credential Manager (simulado) — A3. */
    suspend fun loginWithGoogle(): GkResult<Session>

    /** Atalho de demonstração: entrar como um perfil pré-definido. */
    suspend fun loginAsDemo(role: UserRole): GkResult<Session>
    suspend fun logout()
}

/** Utilizadores conhecidos pelo servidor (colegas para repasse/ajuda, solicitantes). */
interface UserRepository {
    /** Outros utilizadores com perfil Solicitante (exclui [exceptName]). */
    suspend fun colleagues(exceptName: String): List<User>
}

/** Catálogo de equipamentos. */
interface EquipmentRepository {
    suspend fun all(): List<Equipment>
    suspend fun byCode(code: String): GkResult<Equipment>
}

/** Pedidos de empréstimo (F3, F6, F7). */
interface RequestRepository {
    suspend fun listForResponsible(name: String): List<LoanRequest>

    /** Pedidos registados por um técnico (balcão do DTI), mais recentes primeiro. */
    suspend fun listRegisteredBy(technicianName: String): List<LoanRequest>
    suspend fun byId(id: String): GkResult<LoanRequest>

    /** Técnico regista um novo pedido → gera novo código. */
    suspend fun registerNew(
        requesterName: String,
        requesterDepartment: String,
        technicianName: String,
        equipmentCodes: List<String>,
        summary: String,
        ownName: Boolean = false,
    ): LoanRequest

    /** Enquanto não houver levantamento, o técnico pode alterar os equipamentos (T3 → T2). */
    suspend fun updateEquipment(id: String, equipmentCodes: List<String>, summary: String): GkResult<LoanRequest>

    /** Enquanto não houver levantamento, o técnico pode ficar com o pedido em nome próprio (T3 → T4m). */
    suspend fun takeOverOwnName(id: String, technicianName: String, department: String): GkResult<LoanRequest>

    /** Solicitante confirma o levantamento → PENDENTE. */
    suspend fun confirmPickup(id: String): GkResult<LoanRequest>

    /** Técnico regista a recepção da devolução → DEVOLVIDO (ou ARQUIVADO). */
    suspend fun receiveReturn(id: String, technicianName: String): GkResult<LoanRequest>

    /** Relata um problema num equipamento do pedido. */
    suspend fun reportProblem(id: String, report: ProblemReport): GkResult<LoanRequest>
    suspend fun cancel (id: String ): GkResult<LoanRequest>
}

/** Locais do ISPTEC (F8). */
interface LocationRepository {
    suspend fun all(): List<LocationZone>
    suspend fun byId(id: String): GkResult<LocationZone>
    suspend fun add(zone: LocationZone): LocationZone
    suspend fun remove(id: String)
}

/** Repasse de pedido (F5). */
interface TransferRepository {
    /** O Passante gera o código de repasse vinculado ao pedido. */
    suspend fun createTransfer(requestId: String, toUser: String, mode: TransferMode, location: String): GkResult<Transfer>
    suspend fun byCode(code: String): GkResult<Transfer>

    /** O destinatário confirma o levantamento → original REPASSADO. */
    suspend fun confirmTransfer(code: String): GkResult<LoanRequest>

    /** Qualquer das partes cancela antes da confirmação. */
    suspend fun cancelTransfer(code: String)
}

/** Roteamento de retransmissão / Ajudador (funcionalidade avançada). */
interface HelpRepository {
    /** Solicitante delega a devolução a um Ajudador (máx. 1 activo por pedido). */
    suspend fun delegate(requestId: String, solicitante: String, ajudador: String): GkResult<HelpDelegation>
    suspend fun forRequest(requestId: String): HelpDelegation?

    /** Pedidos de ajuda recebidos por um Ajudador (painel do Ajudador). */
    suspend fun forAjudador(name: String): List<HelpDelegation>

    /** O Ajudador aceita o pedido de ajuda. */
    suspend fun accept(requestId: String): GkResult<HelpDelegation>

    /** O Ajudador recusa o pedido de ajuda (o lugar de Ajudador fica livre). */
    suspend fun decline(requestId: String): GkResult<HelpDelegation>

    /** Ajudador entrega ao DTI em nome do solicitante → DEVOLVIDO. */
    suspend fun deliverToDti(requestId: String, technicianName: String): GkResult<LoanRequest>

    /** Ajudador devolve ao solicitante (não conseguiu entregar ao DTI). */
    suspend fun returnToSolicitante(requestId: String): GkResult<HelpDelegation>
}

/** Lembretes de devolução (F4). */
interface ReminderRepository {
    suspend fun all(): List<Reminder>
}
