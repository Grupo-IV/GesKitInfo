package ao.isptec.geskitinfo.data.repositories

import ao.isptec.geskitinfo.core.utils.GkResult
import ao.isptec.geskitinfo.data.models.Department
import ao.isptec.geskitinfo.data.models.Equipment
import ao.isptec.geskitinfo.data.models.HelpDelegation
import ao.isptec.geskitinfo.data.models.HelpStatus
import ao.isptec.geskitinfo.data.models.LoanRequest
import ao.isptec.geskitinfo.data.models.LocationZone
import ao.isptec.geskitinfo.data.models.ProblemReport
import ao.isptec.geskitinfo.data.models.Reminder
import ao.isptec.geskitinfo.data.models.Session
import ao.isptec.geskitinfo.data.models.Transfer
import ao.isptec.geskitinfo.data.models.TransferMode
import ao.isptec.geskitinfo.data.models.User

/** Autenticação (F1, F2). */
interface AuthRepository {
    suspend fun login(email: String, password: String): GkResult<Session>

    /** Cria a conta e entra logo com ela. */
    suspend fun register(email: String, departmentId: String, password: String): GkResult<Session>

    /** Entra com o ID token da Google; `CONTA_INEXISTENTE` se ainda falta registar-se. */
    suspend fun loginWithGoogle(idToken: String): GkResult<Session>

    /** Primeiro acesso com Google: cria a conta na área escolhida e entra logo com ela. */
    suspend fun registerWithGoogle(idToken: String, departmentId: String): GkResult<Session>

    /** Áreas do ISPTEC disponíveis no registo. */
    suspend fun departments(): GkResult<List<Department>>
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

    /** Equipamento lido pelo técnico, para juntar a um pedido. */
    suspend fun byCode(code: String): GkResult<Equipment>

    /** Só para consulta: serve também para equipamentos já emprestados. */
    suspend fun details(code: String): GkResult<Equipment> = byCode(code)
}

/** Pedidos de empréstimo (F3, F6, F7). */
interface RequestRepository {
    suspend fun listForResponsible(name: String): List<LoanRequest>

    /** Pedidos registados por um técnico (balcão do DTI), mais recentes primeiro. */
    suspend fun listRegisteredBy(technicianName: String): List<LoanRequest>
    suspend fun byId(id: String): GkResult<LoanRequest>

    /** Solicitante lê o código do pedido para o levantar. */
    suspend fun findForPickup(code: String): GkResult<LoanRequest> = byId(code)

    /** Técnico lê o código do pedido para receber a devolução. */
    suspend fun findForReturn(code: String): GkResult<LoanRequest> = byId(code)

    /** Técnico regista um novo pedido → gera novo código. */
    suspend fun registerNew(
        requesterName: String,
        requesterDepartment: String,
        technicianName: String,
        equipmentCodes: List<String>,
        summary: String,
        ownName: Boolean = false,
    ): GkResult<LoanRequest>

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

    /** Quem leu o código recusa o pedido antes de o levantar. */
    suspend fun cancel(id: String): GkResult<LoanRequest>

    /** Suspende até o pedido por levantar mudar (levantado, recusado ou expirado). */
    suspend fun awaitPickup(id: String): GkResult<LoanRequest>

    /** Suspende até o DTI registar a recepção. */
    suspend fun awaitReturn(id: String): GkResult<LoanRequest>
}

/** Locais do ISPTEC (F8). */
interface LocationRepository {
    suspend fun all(): List<LocationZone>
    suspend fun byId(id: String): GkResult<LocationZone>
    suspend fun add(zone: LocationZone): GkResult<LocationZone>
    suspend fun remove(id: String): GkResult<Unit>
}

/** Repasse de pedido (F5). */
interface TransferRepository {
    /** O Passante gera o código de repasse vinculado ao pedido. */
    suspend fun createTransfer(requestId: String, toUser: String, mode: TransferMode, location: String, toUserId: String? = null): GkResult<Transfer>
    suspend fun byCode(code: String): GkResult<Transfer>

    /** O destinatário confirma o levantamento → original REPASSADO. */
    suspend fun confirmTransfer(code: String): GkResult<LoanRequest>

    /** Qualquer das partes cancela antes da confirmação. */
    suspend fun cancelTransfer(code: String): GkResult<Unit>

    /** Suspende até o destinatário confirmar; erro se o repasse for cancelado. */
    suspend fun awaitConfirmation(transfer: Transfer): GkResult<Unit>
}

/** Roteamento de retransmissão / Ajudador (funcionalidade avançada). */
interface HelpRepository {
    /** Solicitante delega a devolução a um Ajudador (máx. 1 activo por pedido). */
    suspend fun delegate(requestId: String, solicitante: String, ajudador: String, ajudadorId: String? = null): GkResult<HelpDelegation>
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

    /** Suspende até a ajuda em curso terminar (entregue ao DTI ou devolvida). */
    suspend fun awaitConclusion(requestId: String): HelpStatus
}

/** Lembretes de devolução (F4). */
interface ReminderRepository {
    suspend fun all(): List<Reminder>
}
