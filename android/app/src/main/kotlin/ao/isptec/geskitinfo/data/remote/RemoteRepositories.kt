package ao.isptec.geskitinfo.data.remote

import ao.isptec.geskitinfo.core.utils.GkResult
import ao.isptec.geskitinfo.data.models.Equipment
import ao.isptec.geskitinfo.data.models.HelpDelegation
import ao.isptec.geskitinfo.data.models.HelpStatus
import ao.isptec.geskitinfo.data.models.LoanRequest
import ao.isptec.geskitinfo.data.models.LocationKind
import ao.isptec.geskitinfo.data.models.LocationZone
import ao.isptec.geskitinfo.data.models.ProblemReport
import ao.isptec.geskitinfo.data.models.RequestStatus
import ao.isptec.geskitinfo.data.models.Transfer
import ao.isptec.geskitinfo.data.models.TransferMode
import ao.isptec.geskitinfo.data.models.User
import ao.isptec.geskitinfo.data.models.UserRole
import ao.isptec.geskitinfo.data.repositories.EquipmentRepository
import ao.isptec.geskitinfo.data.repositories.HelpRepository
import ao.isptec.geskitinfo.data.repositories.LocationRepository
import ao.isptec.geskitinfo.data.repositories.RequestRepository
import ao.isptec.geskitinfo.data.repositories.TransferRepository
import ao.isptec.geskitinfo.data.repositories.UserRepository
import ao.isptec.geskitinfo.services.LocationService
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap

/** Intervalo entre consultas quando se espera por uma acção da outra parte. */
private const val POLL_MS = 3_000L

/** Nomes das áreas: o servidor identifica-as só pelo id nas restantes mensagens. */
class Areas(private val api: ApiClient) {
    @Volatile
    private var cache: Map<String, String> = emptyMap()

    suspend fun names(): Map<String, String> {
        if (cache.isEmpty()) {
            api.call("GET", "/areas") { r -> r.data.list("areas").associate { it.getString("id") to it.getString("nome") } }
                .valueOrNull?.let { cache = it }
        }
        return cache
    }
}

/** Colegas (M26). */
class RemoteUserRepository(private val api: ApiClient, private val areas: Areas) : UserRepository {
    override suspend fun colleagues(exceptName: String): List<User> {
        val names = areas.names()
        return api.call("GET", "/utilizadores") { r ->
            r.dataList.map {
                val area = it.getString("area")
                User(it.getString("id"), it.getString("nome"), email = "", department = names[area] ?: area, role = UserRole.SOLICITANTE, password = "")
            }
        }.getOrThrow()
    }
}

/**
 * Equipamentos (M8). O servidor só devolve por código os que estão disponíveis;
 * os que já se viram num pedido ficam em memória para o ecrã de detalhe.
 */
class RemoteEquipmentRepository(private val api: ApiClient) : EquipmentRepository {
    private val seen = ConcurrentHashMap<String, Equipment>()

    internal fun remember(equipments: List<Equipment>) = equipments.forEach { seen[it.code] = it }

    /** Id que o servidor espera em `itens` e `equipId`. */
    internal fun idOf(code: String): String = seen[code]?.id ?: code

    override suspend fun all(): List<Equipment> = seen.values.toList()

    override suspend fun byCode(code: String): GkResult<Equipment> =
        api.call("GET", "/equipamentos/" + code.trim().uppercase().urlEncoded()) { r -> r.data.toEquipment().also { remember(listOf(it)) } }

    override suspend fun details(code: String): GkResult<Equipment> = seen[code]?.let { GkResult.Ok(it) } ?: byCode(code)
}

/** Pedidos: registo, levantamento, devolução e histórico (M9 a M20). */
class RemoteRequestRepository(
    private val api: ApiClient,
    private val areas: Areas,
    private val equipments: RemoteEquipmentRepository,
    private val location: LocationService,
) : RequestRepository {
    /** Última versão de cada pedido mostrada ao utilizador; o servidor recusa acções sobre uma versão antiga. */
    private val versions = ConcurrentHashMap<String, Int>()

    /**
     * Pedido lido pelo código e ainda por levantar. Até o levantar, o solicitante
     * não é parte no pedido e o servidor não lho mostra por id (M20).
     */
    private data class Review(val sessionId: String?, val code: String, val request: LoanRequest, val outdated: Boolean = false)

    private val reviews = ConcurrentHashMap<String, Review>()

    private fun review(id: String) = reviews[id]?.takeIf { it.sessionId == api.sessionId }

    private fun LoanRequest.seen(): LoanRequest = also {
        versions[id] = version
        this@RemoteRequestRepository.equipments.remember(equipments)
    }

    internal suspend fun version(id: String): Int = versions[id] ?: byId(id).valueOrNull?.version ?: 0

    internal suspend fun order(method: String, path: String, body: JSONObject? = null): GkResult<LoanRequest> {
        val names = areas.names()
        return api.call(method, path, body) { it.data.toOrder(names).seen() }
    }

    private suspend fun orders(path: String): List<LoanRequest> {
        val names = areas.names()
        return api.call("GET", path) { r -> r.dataList.map { it.toOrder(names).seen() } }.getOrThrow()
    }

    private suspend fun versioned(id: String) = JSONObject().put("versao", version(id))
    private fun JSONObject.here() = put("localizacao", location.position().toJson())
    private fun itemsJson(codes: List<String>) = JSONArray(codes.map(equipments::idOf))

    override suspend fun listForResponsible(name: String) = orders("/pedidos")
    override suspend fun listRegisteredBy(technicianName: String) = orders("/pedidos?papel=TECNICO")

    override suspend fun byId(id: String): GkResult<LoanRequest> {
        val r = review(id) ?: return order("GET", "/pedidos/${id.urlEncoded()}")
        return if (r.outdated) findForPickup(r.code) else GkResult.Ok(r.request)
    }

    override suspend fun findForPickup(code: String): GkResult<LoanRequest> {
        val c = code.trim().removePrefix("#")
        return api.call("GET", "/pedidos?codigo=${c.urlEncoded()}&${location.position().toQuery()}") { r ->
            r.data.toReview().seen().also { reviews[it.id] = Review(api.sessionId, c, it) }
        }
    }

    override suspend fun findForReturn(code: String) = order("GET", "/devolucoes?codigo=" + code.trim().removePrefix("#").urlEncoded())

    override suspend fun registerNew(
        requesterName: String,
        requesterDepartment: String,
        technicianName: String,
        equipmentCodes: List<String>,
        summary: String,
        ownName: Boolean,
    ): GkResult<LoanRequest> {
        val created = api.call("POST", "/pedidos", JSONObject().put("itens", itemsJson(equipmentCodes)).here()) { it.data.getString("pedidoId") }
        return when (created) {
            is GkResult.Err -> created
            is GkResult.Ok -> byId(created.value)
        }
    }

    override suspend fun updateEquipment(id: String, equipmentCodes: List<String>, summary: String): GkResult<LoanRequest> {
        val body = versioned(id).put("itens", itemsJson(equipmentCodes))
        return when (val r = api.call("PUT", "/pedidos/$id/itens", body) { }) {
            is GkResult.Err -> r
            is GkResult.Ok -> byId(id)
        }
    }

    override suspend fun takeOverOwnName(id: String, technicianName: String, department: String) =
        order("POST", "/pedidos/$id/levantamento-proprio", versioned(id).here())

    override suspend fun confirmPickup(id: String): GkResult<LoanRequest> = onReview(id, "levantamento", versioned(id).here()) {
        it.copy(pickedUp = true, status = RequestStatus.PENDENTE)
    }

    override suspend fun cancel(id: String): GkResult<LoanRequest> = onReview(id, "recusa", versioned(id)) {
        it.copy(status = RequestStatus.RECUSADO)
    }

    /** Conclui (confirma ou recusa) um pedido lido pelo código. */
    private suspend fun onReview(id: String, action: String, body: JSONObject, change: (LoanRequest) -> LoanRequest): GkResult<LoanRequest> {
        val r = review(id) ?: return GkResult.Err("Leia primeiro o código do pedido no ecrã do técnico.")
        return when (val res = api.call("POST", "/pedidos/$id/$action", body) { }) {
            is GkResult.Ok -> {
                reviews.remove(id)
                // A própria acção criou uma versão nova; a próxima acção tem de a ir buscar.
                versions.remove(id)
                GkResult.Ok(change(r.request))
            }
            is GkResult.Err -> {
                // O técnico mudou o pedido: a próxima leitura tem de trazer a lista nova.
                if (res.code == "PEDIDO_ALTERADO") reviews[id] = r.copy(outdated = true)
                res
            }
        }
    }

    override suspend fun receiveReturn(id: String, technicianName: String) = order("POST", "/pedidos/$id/devolucao", versioned(id).here())

    override suspend fun reportProblem(id: String, report: ProblemReport): GkResult<LoanRequest> {
        val body = JSONObject().put("equipId", equipments.idOf(report.equipmentCode)).put("tipo", report.type.name).put("descricao", report.description)
        return when (val res = api.call("POST", "/pedidos/$id/problemas", body) { }) {
            is GkResult.Err -> res
            is GkResult.Ok -> {
                val r = review(id) ?: return byId(id)
                val updated = r.request.copy(problems = r.request.problems + report)
                reviews[id] = r.copy(request = updated)
                GkResult.Ok(updated)
            }
        }
    }

    /** Long polling (M12): o servidor só responde quando o pedido mudar ou ao fim de 25 s. */
    override suspend fun awaitPickup(id: String): GkResult<LoanRequest> {
        while (true) {
            val path = "/pedidos/$id/estado?versao=${version(id)}"
            when (val r = api.call("GET", path, readTimeoutMs = 35_000) { it.has("dados") }) {
                is GkResult.Ok -> if (r.value) return byId(id)
                is GkResult.Err -> if (r.code == ApiClient.NETWORK_ERROR) delay(POLL_MS) else return r
            }
        }
    }

    override suspend fun awaitReturn(id: String): GkResult<LoanRequest> {
        while (true) {
            delay(POLL_MS)
            val r = byId(id)
            if (r is GkResult.Err && r.code != ApiClient.NETWORK_ERROR || r.valueOrNull?.isActive == false) return r
        }
    }
}

/** Repasse mediado pelo servidor (M27 a M30). O modo offline depende do WiFi Direct. */
class RemoteTransferRepository(private val api: ApiClient, private val areas: Areas, private val orders: RemoteRequestRepository) : TransferRepository {
    override suspend fun createTransfer(requestId: String, toUser: String, mode: TransferMode, location: String, toUserId: String?): GkResult<Transfer> {
        if (mode == TransferMode.OFFLINE) return GkResult.Err("O repasse offline ainda não está disponível.")
        val body = JSONObject().put("destinatarioId", toUserId).put("versao", orders.version(requestId)).put("local", location)
        return transfer("POST", "/pedidos/$requestId/repasses", body)
    }

    override suspend fun byCode(code: String) = transfer("GET", path(code))
    override suspend fun confirmTransfer(code: String) = orders.order("POST", path(code) + "/confirmacao")
    override suspend fun cancelTransfer(code: String): GkResult<Unit> = api.call("DELETE", path(code)) { }

    override suspend fun awaitConfirmation(transfer: Transfer): GkResult<Unit> {
        while (true) {
            delay(POLL_MS)
            val r = byCode(transfer.code)
            if (r !is GkResult.Err || r.code == ApiClient.NETWORK_ERROR) continue
            // O código deixou de existir: foi usado pelo destinatário ou cancelado.
            val order = orders.byId(transfer.requestId).valueOrNull ?: continue
            return if (order.ownerId == transfer.toUserId) GkResult.Ok(Unit) else GkResult.Err("O repasse foi cancelado.", r.code)
        }
    }

    private suspend fun transfer(method: String, path: String, body: JSONObject? = null): GkResult<Transfer> {
        val names = areas.names()
        return api.call(method, path, body) { it.data.toTransfer(names) }
    }

    /** Aceita "RP-123456" ou só os algarismos. */
    private fun path(code: String) = "/repasses/" + ("RP-" + code.trim().uppercase().removePrefix("RP-")).urlEncoded()
}

/** Ajuda para devolver (M32 a M36). */
class RemoteHelpRepository(private val api: ApiClient, private val orders: RemoteRequestRepository) : HelpRepository {
    override suspend fun delegate(requestId: String, solicitante: String, ajudador: String, ajudadorId: String?) =
        help("/pedidos/$requestId/ajudas", JSONObject().put("ajudadorId", ajudadorId))

    override suspend fun forRequest(requestId: String): HelpDelegation? = orders.byId(requestId).valueOrNull?.help

    override suspend fun forAjudador(name: String): List<HelpDelegation> =
        api.call("GET", "/ajudas") { r -> r.dataList.map { it.getJSONObject("ajuda").toHelp() } }.getOrThrow()

    override suspend fun accept(requestId: String) = act(requestId, "aceitacao")
    override suspend fun decline(requestId: String) = act(requestId, "recusa")

    /** É o solicitante quem confirma que recebeu os equipamentos de volta (M36). */
    override suspend fun returnToSolicitante(requestId: String) = act(requestId, "devolucao")

    override suspend fun deliverToDti(requestId: String, technicianName: String): GkResult<LoanRequest> =
        GkResult.Err("A recepção é registada pelo técnico do DTI, ao ler o código do pedido.")

    override suspend fun awaitConclusion(requestId: String): HelpStatus {
        while (true) {
            delay(POLL_MS)
            val helps = api.call("GET", "/ajudas") { r -> r.dataList.map { it.getJSONObject("ajuda").toHelp() } }.valueOrNull ?: continue
            val mine = helps.filter { it.requestId == requestId }
            if (mine.none { it.status.isActive }) return mine.maxByOrNull { it.createdAt }?.status ?: HelpStatus.CANCELADA
        }
    }

    private suspend fun act(requestId: String, action: String): GkResult<HelpDelegation> {
        val h = forRequest(requestId) ?: return GkResult.Err("Não há pedido de ajuda para este pedido.")
        return help("/ajudas/${h.id}/$action")
    }

    private suspend fun help(path: String, body: JSONObject? = null) = api.call("POST", path, body) { it.data.toHelp() }
}

/** Locais globais, partilhados por todos os clientes (M7, M21, M22 e M24). */
class RemoteLocationRepository(private val api: ApiClient) : LocationRepository {
    override suspend fun all() = api.call("GET", "/locais") { r -> r.dataList.map { it.toZone() } }.getOrThrow()
    override suspend fun byId(id: String) = api.call("GET", "/locais/${id.urlEncoded()}") { it.data.toZone() }
    override suspend fun remove(id: String): GkResult<Unit> = api.call("DELETE", "/locais/${id.urlEncoded()}") { }

    override suspend fun add(zone: LocationZone): GkResult<LocationZone> {
        val body = JSONObject().put("nome", zone.name)
        if (zone.kind == LocationKind.GPS) body.put("lat", zone.latitude).put("lng", zone.longitude).put("raio", zone.radiusMeters)
        else body.put("ssids", JSONArray(zone.wifiIds))
        return api.call("POST", "/locais", body) { it.data.toZone() }
    }
}
