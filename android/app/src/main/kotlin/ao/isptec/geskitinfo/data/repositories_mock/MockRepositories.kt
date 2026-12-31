package ao.isptec.geskitinfo.data.repositories_mock

import ao.isptec.geskitinfo.core.utils.AppClock
import ao.isptec.geskitinfo.core.utils.GkResult
import ao.isptec.geskitinfo.data.mock.MockDatabase
import ao.isptec.geskitinfo.data.models.Department
import ao.isptec.geskitinfo.data.models.Departments
import ao.isptec.geskitinfo.data.models.Equipment
import ao.isptec.geskitinfo.data.models.HelpDelegation
import ao.isptec.geskitinfo.data.models.HelpStatus
import ao.isptec.geskitinfo.data.models.LoanRequest
import ao.isptec.geskitinfo.data.models.LocationZone
import ao.isptec.geskitinfo.data.models.ProblemReport
import ao.isptec.geskitinfo.data.models.Reminder
import ao.isptec.geskitinfo.data.models.RequestStatus
import ao.isptec.geskitinfo.data.models.Session
import ao.isptec.geskitinfo.data.models.TrackingEvent
import ao.isptec.geskitinfo.data.models.TrackingKind
import ao.isptec.geskitinfo.data.models.Transfer
import ao.isptec.geskitinfo.data.models.TransferMode
import ao.isptec.geskitinfo.data.models.User
import ao.isptec.geskitinfo.data.models.UserRole
import ao.isptec.geskitinfo.data.repositories.AuthRepository
import ao.isptec.geskitinfo.data.repositories.EquipmentRepository
import ao.isptec.geskitinfo.data.repositories.HelpRepository
import ao.isptec.geskitinfo.data.repositories.LocationRepository
import ao.isptec.geskitinfo.data.repositories.ReminderRepository
import ao.isptec.geskitinfo.data.repositories.RequestRepository
import ao.isptec.geskitinfo.data.repositories.TransferRepository
import ao.isptec.geskitinfo.data.repositories.UserRepository
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay

/** Atraso que simula a ida ao servidor central (~400 ms). Os testes põem-no a zero. */
var mockServerDelayMs: Long = 400

internal suspend fun serverDelay() = delay(mockServerDelayMs)

class MockAuthRepository(private val db: MockDatabase) : AuthRepository {
    private var sessionSeq = 0

    private fun newSession(user: User): Session {
        val suffix = (System.currentTimeMillis() and 0xFFFFF).toString(16).uppercase().padStart(5, '0')
        return Session(sessionId = "#${++sessionSeq}$suffix-VALID", user = user)
    }

    override suspend fun login(email: String, password: String): GkResult<Session> {
        serverDelay()
        if (email.isBlank() || password.isBlank()) return GkResult.Err("Preencha o email e a palavra-passe.")
        val user = db.userByEmail(email) ?: return GkResult.Err("Utilizador não encontrado. Verifique o email institucional.")
        if (user.password != password) return GkResult.Err("Palavra-passe incorrecta.")
        return GkResult.Ok(newSession(user))
    }

    override suspend fun register(email: String, departmentId: String, password: String): GkResult<Session> {
        serverDelay()
        if (db.userByEmail(email) != null) return GkResult.Err("Já existe uma conta com este email.")
        val user = User(
            id = "u-${email.trim().lowercase().hashCode()}",
            name = nameFromEmail(email),
            email = email.trim().lowercase(),
            department = Departments.all.firstOrNull { it.id == departmentId }?.name ?: departmentId,
            role = UserRole.SOLICITANTE, // perfil atribuído pelo servidor
            password = password,
        )
        db.users.add(user)
        return GkResult.Ok(newSession(user))
    }

    // Simulado: o "ID token" é o próprio email da conta escolhida.
    override suspend fun loginWithGoogle(idToken: String): GkResult<Session> {
        serverDelay()
        val user = db.userByEmail(idToken) ?: return GkResult.Err("Conta ainda não registada.", "CONTA_INEXISTENTE")
        return GkResult.Ok(newSession(user))
    }

    override suspend fun registerWithGoogle(idToken: String, departmentId: String) = register(idToken, departmentId, password = "")

    override suspend fun departments(): GkResult<List<Department>> {
        serverDelay()
        return GkResult.Ok(Departments.all)
    }

    override suspend fun logout() = serverDelay()

    private fun nameFromEmail(email: String): String = email.trim().substringBefore('@')
        .split('.', '_')
        .filter { it.isNotEmpty() }
        .joinToString(" ") { p -> p.replaceFirstChar { it.uppercase() } }
}

class MockUserRepository(private val db: MockDatabase) : UserRepository {
    override suspend fun colleagues(exceptName: String): List<User> {
        serverDelay()
        return db.users.filter { it.role == UserRole.SOLICITANTE && it.name != exceptName }
    }
}

class MockEquipmentRepository(private val db: MockDatabase) : EquipmentRepository {
    override suspend fun all(): List<Equipment> {
        serverDelay()
        return db.equipments.toList()
    }

    override suspend fun byCode(code: String): GkResult<Equipment> {
        serverDelay()
        val eq = db.equipmentByCode(code) ?: return GkResult.Err("Equipamento \"${code.trim()}\" não encontrado.")
        return GkResult.Ok(eq)
    }
}

class MockRequestRepository(private val db: MockDatabase) : RequestRepository {
    override suspend fun listForResponsible(name: String): List<LoanRequest> {
        serverDelay()
        return db.requestsFor(name)
    }

    override suspend fun listRegisteredBy(technicianName: String): List<LoanRequest> {
        serverDelay()
        return db.requests.values.filter { it.technicianName == technicianName }.sortedByDescending { it.createdAt }
    }

    override suspend fun byId(id: String): GkResult<LoanRequest> {
        serverDelay()
        val r = db.requestById(id) ?: return GkResult.Err("Pedido \"${id.trim()}\" não encontrado.")
        return GkResult.Ok(r)
    }

    override suspend fun registerNew(
        requesterName: String,
        requesterDepartment: String,
        technicianName: String,
        equipmentCodes: List<String>,
        summary: String,
        ownName: Boolean,
    ): GkResult<LoanRequest> {
        serverDelay()
        val now = AppClock.now()
        val request = LoanRequest(
            id = db.nextRequestId(),
            requesterName = requesterName,
            requesterDepartment = requesterDepartment,
            technicianName = technicianName,
            equipmentCodes = equipmentCodes.toList(),
            summary = summary,
            createdAt = now,
            dueAt = now.plusHours(8),
            status = RequestStatus.PENDENTE,
            pickedUp = false,
            byTechnicianOwnName = ownName,
            events = listOf(
                TrackingEvent(
                    TrackingKind.REGISTADO, "Pedido registado",
                    if (ownName) "$technicianName em nome próprio" else "Por $technicianName no balcão do DTI", now,
                ),
            ),
        )
        db.upsertRequest(request)
        return GkResult.Ok(request)
    }

    override suspend fun updateEquipment(id: String, equipmentCodes: List<String>, summary: String): GkResult<LoanRequest> {
        serverDelay()
        val r = db.requestById(id) ?: return GkResult.Err("Pedido \"$id\" não encontrado.")
        if (r.pickedUp) return GkResult.Err("O levantamento já foi confirmado; o pedido não pode ser alterado.")
        val updated = r.copy(equipmentCodes = equipmentCodes.toList(), summary = summary)
        db.upsertRequest(updated)
        return GkResult.Ok(updated)
    }

    override suspend fun takeOverOwnName(id: String, technicianName: String, department: String): GkResult<LoanRequest> {
        serverDelay()
        val r = db.requestById(id) ?: return GkResult.Err("Pedido \"$id\" não encontrado.")
        if (r.pickedUp) return GkResult.Err("O solicitante já confirmou o levantamento.")
        val updated = r.copy(
            requesterName = technicianName,
            requesterDepartment = department,
            byTechnicianOwnName = true,
            pickedUp = true,
            events = r.events + TrackingEvent(TrackingKind.LEVANTADO, "Levantamento confirmado", "$technicianName em nome próprio", AppClock.now()),
        )
        db.upsertRequest(updated)
        return GkResult.Ok(updated)
    }

    override suspend fun confirmPickup(id: String): GkResult<LoanRequest> {
        serverDelay()
        val r = db.requestById(id) ?: return GkResult.Err("Pedido \"$id\" não encontrado.")
        if (!r.isActive) return GkResult.Err("O pedido ${r.code} já foi encerrado (${r.status.label}).")
        if (r.pickedUp) return GkResult.Err("O levantamento do pedido ${r.code} já foi confirmado.")
        val updated = r.copy(
            pickedUp = true,
            status = RequestStatus.PENDENTE,
            events = r.events + TrackingEvent(
                TrackingKind.LEVANTADO, "Levantamento confirmado",
                if (r.byTechnicianOwnName) "Em nome próprio" else "Assinado por ${r.responsible} (não-repúdio)", AppClock.now(),
            ),
        )
        db.upsertRequest(updated)
        return GkResult.Ok(updated)
    }

    override suspend fun receiveReturn(id: String, technicianName: String): GkResult<LoanRequest> {
        serverDelay()
        val r = db.requestById(id) ?: return GkResult.Err("Pedido \"$id\" não encontrado.")
        if (!r.isActive) return GkResult.Err("O pedido ${r.code} já foi devolvido (${r.status.label}).")
        if (!r.pickedUp) return GkResult.Err("O pedido ${r.code} ainda não foi levantado.")
        val updated = r.copy(
            status = if (r.status == RequestStatus.REPASSADO) RequestStatus.ARQUIVADO else RequestStatus.DEVOLVIDO,
            receivedBy = technicianName,
            returnedAt = AppClock.now(),
            events = r.events + TrackingEvent(TrackingKind.DEVOLVIDO, "Recepção realizada", "Recebido por $technicianName no DTI", AppClock.now()),
        )
        db.upsertRequest(updated)
        // Uma ajuda em curso deixa de fazer sentido: os equipamentos já estão no DTI.
        db.helps[updated.id]?.let { h -> if (h.status.isActive) db.helps[updated.id] = h.copy(status = HelpStatus.ENTREGUE_DTI) }
        db.transfers.remove("RP-${updated.id}")
        return GkResult.Ok(updated)
    }

    override suspend fun reportProblem(id: String, report: ProblemReport): GkResult<LoanRequest> {
        serverDelay()
        val r = db.requestById(id) ?: return GkResult.Err("Pedido \"$id\" não encontrado.")
        val updated = r.copy(
            problems = r.problems + report,
            events = r.events + TrackingEvent(TrackingKind.PROBLEMA, "Problema relatado", "${report.equipmentCode}: ${report.type.label}", report.reportedAt),
        )
        db.upsertRequest(updated)
        return GkResult.Ok(updated)
    }

    override suspend fun cancel(id: String): GkResult<LoanRequest> {

        serverDelay()
        val r = db.requestById(id) ?: return GkResult.Err("Pedido $id não encontrado ")
        if (r.pickedUp){return GkResult.Err("Pedido $id já foi levantado ")}
        val novo = r.copy()
        db.requests.remove(r.id,r)
        return GkResult.Ok(novo)
    }

    // Só há um utilizador de cada vez: os botões "Simular" fazem o papel da outra parte.
    override suspend fun awaitPickup(id: String) = awaitCancellation()
    override suspend fun awaitReturn(id: String) = awaitCancellation()
}

class MockLocationRepository(private val db: MockDatabase) : LocationRepository {
    override suspend fun all(): List<LocationZone> {
        serverDelay()
        return db.locations.toList()
    }

    override suspend fun byId(id: String): GkResult<LocationZone> {
        serverDelay()
        val l = db.locations.firstOrNull { it.id == id } ?: return GkResult.Err("Local \"$id\" não encontrado.")
        return GkResult.Ok(l)
    }

    override suspend fun add(zone: LocationZone): GkResult<LocationZone> {
        serverDelay()
        db.locations.add(zone)
        return GkResult.Ok(zone)
    }

    override suspend fun remove(id: String): GkResult<Unit> {
        serverDelay()
        db.locations.removeAll { it.id == id }
        return GkResult.Ok(Unit)
    }
}

class MockTransferRepository(private val db: MockDatabase) : TransferRepository {
    override suspend fun createTransfer(requestId: String, toUser: String, mode: TransferMode, location: String, toUserId: String?): GkResult<Transfer> {
        serverDelay()
        val req = db.requestById(requestId) ?: return GkResult.Err("Pedido \"$requestId\" não encontrado.")
        if (!req.isActive) return GkResult.Err("O pedido ${req.code} já foi encerrado e não pode ser repassado.")
        if (toUser == req.responsible) return GkResult.Err("$toUser já é o responsável por este pedido.")
        if (db.helps[req.id]?.status?.isActive == true) {
            return GkResult.Err("Há uma ajuda em curso para este pedido. Conclua-a antes de repassar.")
        }
        val transfer = Transfer(
            code = "RP-${req.id}",
            requestId = req.id,
            fromUser = req.responsible,
            toUser = toUser,
            mode = mode,
            createdAt = AppClock.now(),
            location = location,
        )
        db.transfers[transfer.code] = transfer
        return GkResult.Ok(transfer)
    }

    override suspend fun byCode(code: String): GkResult<Transfer> {
        serverDelay()
        val t = db.transfers[normalize(code)]
            ?: return GkResult.Err("Código de repasse \"${code.trim()}\" inválido ou já utilizado. O Passante gera-o em \"Repassar\".")
        return GkResult.Ok(t)
    }

    override suspend fun confirmTransfer(code: String): GkResult<LoanRequest> {
        serverDelay()
        val t = db.transfers[normalize(code)] ?: return GkResult.Err("Código de repasse \"${code.trim()}\" inválido ou já utilizado.")
        val req = db.requestById(t.requestId) ?: return GkResult.Err("Pedido associado não encontrado.")
        if (!req.isActive) return GkResult.Err("O pedido ${req.code} já foi encerrado.")
        val updated = req.copy(
            status = RequestStatus.REPASSADO,
            ownerName = t.toUser,
            transferredToName = t.toUser,
            transferredAt = AppClock.now(),
            events = req.events + TrackingEvent(
                TrackingKind.REPASSADO, "Repasse concluído",
                "${t.fromUser} → ${t.toUser} (${if (t.mode == TransferMode.ONLINE) "online" else "offline"})", AppClock.now(),
            ),
        )
        db.upsertRequest(updated)
        db.transfers.remove(t.code) // o código é de uso único
        return GkResult.Ok(updated)
    }

    override suspend fun cancelTransfer(code: String): GkResult<Unit> {
        serverDelay()
        db.transfers.remove(normalize(code))
        return GkResult.Ok(Unit)
    }

    override suspend fun awaitConfirmation(transfer: Transfer) = awaitCancellation()

    /** Aceita "RP-0123", "rp-0123", "0123" ou "#0123". */
    private fun normalize(code: String): String =
        "RP-" + MockDatabase.normalizeId(code.trim().uppercase().removePrefix("RP-"))
}

class MockHelpRepository(private val db: MockDatabase) : HelpRepository {
    override suspend fun delegate(requestId: String, solicitante: String, ajudador: String, ajudadorId: String?): GkResult<HelpDelegation> {
        serverDelay()
        val req = db.requestById(requestId) ?: return GkResult.Err("Pedido \"$requestId\" não encontrado.")
        if (!req.isActive) return GkResult.Err("O pedido ${req.code} já foi encerrado.")
        if (ajudador == solicitante) return GkResult.Err("Escolha outro colega: não pode ser o seu próprio Ajudador.")
        val existing = db.helps[req.id]
        if (existing != null && existing.status.isActive) {
            return GkResult.Err("Já existe um Ajudador activo para este pedido (${existing.ajudador}).")
        }
        val delegation = HelpDelegation(req.id, solicitante, ajudador, HelpStatus.PENDENTE, AppClock.now())
        db.helps[req.id] = delegation
        db.upsertRequest(req.copy(events = req.events + TrackingEvent(TrackingKind.AJUDA, "Ajuda pedida", "$solicitante pediu ajuda a $ajudador", AppClock.now())))
        return GkResult.Ok(delegation)
    }

    override suspend fun forRequest(requestId: String): HelpDelegation? {
        serverDelay()
        return db.helps[MockDatabase.normalizeId(requestId)]
    }

    override suspend fun forAjudador(name: String): List<HelpDelegation> {
        serverDelay()
        return db.helps.values.filter { it.ajudador == name }.sortedByDescending { it.createdAt }
    }

    override suspend fun accept(requestId: String): GkResult<HelpDelegation> =
        transition(requestId, from = HelpStatus.PENDENTE, to = HelpStatus.ACEITE, title = "Ajuda aceite") { "${it.ajudador} aceitou ajudar ${it.solicitante}" }

    override suspend fun decline(requestId: String): GkResult<HelpDelegation> =
        transition(requestId, from = HelpStatus.PENDENTE, to = HelpStatus.RECUSADA, title = "Ajuda recusada") { "${it.ajudador} recusou o pedido de ajuda" }

    override suspend fun deliverToDti(requestId: String, technicianName: String): GkResult<LoanRequest> {
        serverDelay()
        val req = db.requestById(requestId) ?: return GkResult.Err("Pedido \"$requestId\" não encontrado.")
        val help = db.helps[req.id]
        if (help == null || help.status != HelpStatus.ACEITE) return GkResult.Err("Não há uma ajuda aceite para este pedido.")
        if (!req.isActive) return GkResult.Err("O pedido ${req.code} já foi encerrado.")
        db.helps[req.id] = help.copy(status = HelpStatus.ENTREGUE_DTI)
        val updated = req.copy(
            status = if (req.status == RequestStatus.REPASSADO) RequestStatus.ARQUIVADO else RequestStatus.DEVOLVIDO,
            receivedBy = technicianName,
            returnedAt = AppClock.now(),
            events = req.events + TrackingEvent(
                TrackingKind.DEVOLVIDO, "Recepção realizada (via Ajudador)",
                "${help.ajudador} entregou ao DTI em nome de ${req.responsible}", AppClock.now(),
            ),
        )
        db.upsertRequest(updated)
        return GkResult.Ok(updated)
    }

    override suspend fun returnToSolicitante(requestId: String): GkResult<HelpDelegation> =
        transition(requestId, from = HelpStatus.ACEITE, to = HelpStatus.DEVOLVIDO_SOLICITANTE, title = "Ajuda devolvida ao solicitante") {
            "${it.ajudador} devolveu os equipamentos a ${it.solicitante}"
        }

    override suspend fun awaitConclusion(requestId: String) = awaitCancellation()

    private suspend fun transition(
        requestId: String,
        from: HelpStatus,
        to: HelpStatus,
        title: String,
        description: (HelpDelegation) -> String,
    ): GkResult<HelpDelegation> {
        serverDelay()
        val id = MockDatabase.normalizeId(requestId)
        val help = db.helps[id] ?: return GkResult.Err("Não há delegação de ajuda para este pedido.")
        if (help.status != from) return GkResult.Err("Esta ajuda está em \"${help.status.label}\" e não pode passar a \"${to.label}\".")
        if (db.requestById(id)?.isActive == false) return GkResult.Err("O pedido já foi encerrado.")
        val updated = help.copy(status = to)
        db.helps[id] = updated
        db.requestById(id)?.let { req ->
            db.upsertRequest(req.copy(events = req.events + TrackingEvent(TrackingKind.AJUDA, title, description(help), AppClock.now())))
        }
        return GkResult.Ok(updated)
    }
}

class MockReminderRepository(private val db: MockDatabase) : ReminderRepository {
    override suspend fun all(): List<Reminder> {
        serverDelay()
        return db.reminders.toList()
    }
}
