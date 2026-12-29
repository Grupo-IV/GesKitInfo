package ao.isptec.geskitinfo.servidor.dominio

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

enum class TipoLocal { DTI, OUTRO }

/** Posição lida pelo dispositivo no momento da operação; nunca é guardada fora dos actos. */
data class Posicao(val lat: Double?, val lng: Double?, val precisao: Double? = null, val ssids: List<String> = emptyList())

/** Local registado pelo DTI: um círculo GPS e/ou um conjunto de identificadores Wi-Fi/BLE. */
data class Local(
    val id: String,
    val nome: String,
    val tipo: TipoLocal,
    val lat: Double?,
    val lng: Double?,
    val raio: Int?,
    val ssids: List<String>,
    val criadoPor: String?,
) {
    /** Dentro do local se a distância de Haversine ≤ raio ou se vê um SSID conhecido. */
    fun contem(p: Posicao): Boolean {
        if (p.ssids.any { it in ssids }) return true
        if (lat == null || lng == null || raio == null || p.lat == null || p.lng == null) return false
        return haversine(lat, lng, p.lat, p.lng) <= raio
    }

    /** Campos inválidos (vazio = local válido). */
    fun camposInvalidos(): List<String> = buildList {
        if (nome.isBlank() || nome.length > 120) add("nome")
        val temGps = lat != null || lng != null || raio != null
        if (temGps) {
            if (lat == null || lat !in -90.0..90.0) add("lat")
            if (lng == null || lng !in -180.0..180.0) add("lng")
            if (raio == null || raio !in 1..5000) add("raio")
        }
        if (ssids.any { it.isBlank() || it.length > 64 } || (!temGps && ssids.isEmpty())) add("ssids")
    }
}

/** Distância em metros entre dois pontos da superfície terrestre. */
fun haversine(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
    val raioTerra = 6_371_000.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLng = Math.toRadians(lng2 - lng1)
    val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLng / 2).pow(2)
    return 2 * raioTerra * asin(sqrt(a.coerceAtMost(1.0)))
}
