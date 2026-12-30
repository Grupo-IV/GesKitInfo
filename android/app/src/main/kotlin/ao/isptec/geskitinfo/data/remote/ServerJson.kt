package ao.isptec.geskitinfo.data.remote

import ao.isptec.geskitinfo.core.utils.AppClock
import ao.isptec.geskitinfo.data.models.Equipment
import ao.isptec.geskitinfo.data.models.EquipmentIcon
import ao.isptec.geskitinfo.data.models.HelpDelegation
import ao.isptec.geskitinfo.data.models.HelpStatus
import ao.isptec.geskitinfo.data.models.LoanRequest
import ao.isptec.geskitinfo.data.models.LocationKind
import ao.isptec.geskitinfo.data.models.LocationZone
import ao.isptec.geskitinfo.data.models.ProblemReport
import ao.isptec.geskitinfo.data.models.ProblemType
import ao.isptec.geskitinfo.data.models.RequestStatus
import ao.isptec.geskitinfo.data.models.TrackingEvent
import ao.isptec.geskitinfo.data.models.TrackingKind
import ao.isptec.geskitinfo.data.models.Transfer
import ao.isptec.geskitinfo.data.models.TransferMode
import ao.isptec.geskitinfo.data.models.summaryOf
import ao.isptec.geskitinfo.services.Position
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.time.LocalDateTime
import java.time.OffsetDateTime

// Conversão entre o JSON do servidor (docs/api-servidor.md) e os modelos da app.

internal val JSONObject.data: JSONObject get() = getJSONObject("dados")
internal val JSONObject.dataList: List<JSONObject> get() = getJSONArray("dados").objects()

internal fun JSONArray.objects(): List<JSONObject> = List(length()) { getJSONObject(it) }
internal fun JSONObject.list(key: String): List<JSONObject> = optJSONArray(key)?.objects().orEmpty()
internal fun JSONObject.text(key: String): String? = if (isNull(key)) null else getString(key)
internal fun JSONObject.dateTime(key: String): LocalDateTime? =
    text(key)?.let { OffsetDateTime.parse(it).atZoneSameInstant(AppClock.LUANDA).toLocalDateTime() }

internal fun String.urlEncoded(): String = URLEncoder.encode(this, "UTF-8")

internal fun Position.toJson(): JSONObject =
    JSONObject().put("lat", latitude).put("lng", longitude).put("precisao", accuracyMeters).put("ssids", JSONArray(ssids))

internal fun Position.toQuery(): String = listOfNotNull(
    latitude?.let { "lat=$it" },
    longitude?.let { "lng=$it" },
    accuracyMeters?.let { "precisao=$it" },
    ssids.takeIf { it.isNotEmpty() }?.let { s -> "ssids=" + s.joinToString(",") { it.urlEncoded() } },
).joinToString("&")

internal fun JSONObject.toEquipment() = Equipment(
    code = getString("codigo"),
    name = getString("nome"),
    category = getString("categoria"),
    description = getString("descricao"),
    serial = getString("numeroSerie"),
    icon = EquipmentIcon.entries.firstOrNull { it.name == getString("tipo") } ?: EquipmentIcon.OTHER,
    id = getString("id"),
)

private fun JSONObject.toEvent(): TrackingEvent = TrackingEvent(
    kind = when (val t = getString("tipo")) {
        "ALTERADO" -> TrackingKind.REGISTADO
        "CANCELADO", "RECUSADO", "EXPIRADO" -> TrackingKind.ENCERRADO
        else -> TrackingKind.valueOf(t)
    },
    title = getString("titulo"),
    description = getString("descricao"),
    timestamp = dateTime("dataHora")!!,
)

/** Texto mostrado enquanto ninguém levantou: o servidor só conhece o solicitante no levantamento. */
private const val NOBODY_YET = "Por levantar"

/**
 * Converte um pedido, completo (M20) ou resumido (M19, repasse e ajuda): nos
 * resumos faltam o técnico, o solicitante e o rastreio. [areas]: id → nome.
 */
internal fun JSONObject.toOrder(areas: Map<String, String>): LoanRequest {
    val status = RequestStatus.valueOf(getString("estado"))
    val equipments = list("itens").map { it.toEquipment() }
    val owner = optJSONObject("responsavel")
    val requester = optJSONObject("solicitante") ?: owner
    val events = list("eventos").map { it.toEvent() }
    val transferred = status == RequestStatus.REPASSADO || status == RequestStatus.ARQUIVADO
    val area = requester?.getString("area")
    return LoanRequest(
        id = getString("pedidoId"),
        requesterName = requester?.getString("nome") ?: NOBODY_YET,
        requesterDepartment = area?.let { areas[it] ?: it } ?: "—",
        technicianName = optJSONObject("tecnico")?.getString("nome") ?: "—",
        equipmentCodes = equipments.map { it.code },
        summary = summaryOf(equipments),
        createdAt = dateTime("criadoEm")!!,
        dueAt = dateTime("dataDevolucao")!!,
        status = status,
        pickedUp = owner != null,
        ownerName = owner?.getString("nome"),
        transferredToName = if (transferred) owner?.getString("nome") else null,
        receivedBy = optJSONObject("recebidoPor")?.getString("nome"),
        returnedAt = dateTime("devolvidoEm"),
        transferredAt = events.lastOrNull { it.kind == TrackingKind.REPASSADO }?.timestamp,
        byTechnicianOwnName = optBoolean("nomeProprio"),
        events = events,
        problems = list("problemas").map { p ->
            ProblemReport(
                equipmentCode = equipments.firstOrNull { it.id == p.getString("equipId") }?.code ?: p.getString("equipId"),
                type = ProblemType.valueOf(p.getString("tipo")),
                description = p.getString("descricao"),
                reportedAt = p.dateTime("dataHora")!!,
            )
        },
        shortCode = text("codigo"),
        version = getInt("versao"),
        equipments = equipments,
        ownerId = owner?.getString("id"),
        place = text("local"),
        help = optJSONObject("ajuda")?.toHelp(),
    )
}

/** Pedido por levantar, tal como o solicitante o vê depois de ler o código (M14). */
internal fun JSONObject.toReview(): LoanRequest {
    val equipments = list("itens").map { it.toEquipment() }
    val back = getJSONObject("devolucao")
    return LoanRequest(
        id = getString("pedidoId"),
        requesterName = NOBODY_YET,
        requesterDepartment = "—",
        technicianName = getString("tecnico"),
        equipmentCodes = equipments.map { it.code },
        summary = summaryOf(equipments),
        createdAt = AppClock.now(),
        dueAt = back.dateTime("data")!!,
        status = RequestStatus.AGUARDA_LEVANTAMENTO,
        shortCode = getString("codigo"),
        version = getInt("versao"),
        equipments = equipments,
        place = back.text("local"),
    )
}

internal fun JSONObject.toHelp() = HelpDelegation(
    requestId = getString("pedidoId"),
    solicitante = getJSONObject("solicitante").getString("nome"),
    ajudador = getJSONObject("ajudador").getString("nome"),
    status = HelpStatus.valueOf(getString("estado")),
    createdAt = dateTime("criadaEm")!!,
    id = getString("id"),
)

internal fun JSONObject.toTransfer(areas: Map<String, String>): Transfer {
    val order = getJSONObject("pedido").toOrder(areas)
    return Transfer(
        code = getString("codigo"),
        requestId = order.id,
        fromUser = getJSONObject("passante").getString("nome"),
        toUser = getJSONObject("destinatario").getString("nome"),
        mode = TransferMode.ONLINE,
        createdAt = dateTime("criadoEm")!!,
        location = text("local") ?: "—",
        toUserId = getJSONObject("destinatario").getString("id"),
        request = order,
    )
}

internal fun JSONObject.toZone(): LocationZone {
    val gps = !isNull("lat")
    return LocationZone(
        id = getString("id"),
        name = getString("nome"),
        kind = if (gps) LocationKind.GPS else LocationKind.WIFI_BLE,
        latitude = if (gps) getDouble("lat") else null,
        longitude = if (gps) getDouble("lng") else null,
        radiusMeters = if (gps) getInt("raio") else null,
        wifiIds = getJSONArray("ssids").let { a -> List(a.length()) { a.getString(it) } },
        createdBy = text("criadoPor") ?: "DTI",
        isDti = getString("tipo") == "DTI",
    )
}
