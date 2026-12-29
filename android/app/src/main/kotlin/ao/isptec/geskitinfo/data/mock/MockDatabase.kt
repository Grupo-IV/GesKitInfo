package ao.isptec.geskitinfo.data.mock

import ao.isptec.geskitinfo.data.models.Equipment
import ao.isptec.geskitinfo.data.models.HelpDelegation
import ao.isptec.geskitinfo.data.models.LoanRequest
import ao.isptec.geskitinfo.data.models.LocationZone
import ao.isptec.geskitinfo.data.models.Reminder
import ao.isptec.geskitinfo.data.models.Transfer
import ao.isptec.geskitinfo.data.models.User

/**
 * Base de dados em memória que simula o servidor central.
 *
 * Guardada num único sítio; as telas nunca lhe acedem directamente — passam
 * sempre pelos repositórios (interfaces).
 */
class MockDatabase {
    lateinit var users: MutableList<User>
    lateinit var equipments: MutableList<Equipment>
    lateinit var locations: MutableList<LocationZone>
    lateinit var requests: MutableMap<String, LoanRequest>
    lateinit var reminders: MutableList<Reminder>
    lateinit var transfers: MutableMap<String, Transfer>
    lateinit var helps: MutableMap<String, HelpDelegation>

    private var requestCounter = 123

    init {
        reset()
    }

    /** Repõe os dados de origem (usado pelo painel de simulação). */
    fun reset() {
        users = MockSeed.users().toMutableList()
        equipments = MockSeed.equipments().toMutableList()
        locations = MockSeed.locations().toMutableList()
        requests = MockSeed.requests().associateBy { it.id }.toMutableMap()
        reminders = MockSeed.reminders().toMutableList()
        transfers = mutableMapOf()
        helps = MockSeed.helps().associateBy { it.requestId }.toMutableMap()
        requestCounter = 123
    }

    // ----- Equipamentos -----
    fun equipmentByCode(code: String): Equipment? {
        val c = code.trim().uppercase()
        return equipments.firstOrNull { it.code.uppercase() == c }
    }

    // ----- Pedidos -----
    fun requestById(id: String): LoanRequest? = requests[normalizeId(id)]

    fun requestsFor(responsibleName: String): List<LoanRequest> = requests.values
        .filter { it.responsible == responsibleName || it.requesterName == responsibleName }
        .sortedByDescending { it.createdAt }

    fun upsertRequest(r: LoanRequest) {
        requests[r.id] = r
    }

    /** Gera o próximo código de pedido (#0124, #0125, …). */
    fun nextRequestId(): String {
        requestCounter++
        return requestCounter.toString().padStart(4, '0')
    }

    // ----- Utilizadores -----
    fun userByEmail(email: String): User? {
        val e = email.trim().lowercase()
        return users.firstOrNull { it.email.lowercase() == e }
    }

    companion object {
        /** Aceita "0123", "#0123" ou "123". */
        fun normalizeId(raw: String): String = raw.trim().removePrefix("#").padStart(4, '0')
    }
}
