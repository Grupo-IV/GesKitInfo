package ao.isptec.geskitinfo.services

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.wifi.WifiManager
import android.os.SystemClock
import androidx.core.content.ContextCompat
import ao.isptec.geskitinfo.data.models.LocationZone
import ao.isptec.geskitinfo.data.repositories.LocationRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Localização real do dispositivo (#42), só com o SDK do Android (sem terceiros):
 * GPS via [LocationManager] e SSIDs de Wi-Fi visíveis via [WifiManager].
 *
 * A posição é enviada ao servidor, que é quem decide a presença (aceita ou recusa
 * com `FORA_DO_RAIO`). O rótulo local é calculado contra os locais do servidor,
 * com a mesma regra (distância de Haversine ≤ raio **ou** um SSID conhecido).
 */
class RealLocationService(
    private val context: Context,
    locations: LocationRepository,
) : LocationService {

    @Volatile private var zones: List<LocationZone> = emptyList()
    @Volatile private var cached: Position = Position()
    private var cachedAt = 0L

    init {
        // Os locais registados no servidor, para dar nome ao local detectado.
        CoroutineScope(Dispatchers.Default).launch {
            runCatching { zones = locations.all() }
        }
    }

    private fun hasPermission() =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    /** Lê a última posição conhecida (GPS/rede) e os SSIDs de Wi-Fi visíveis. */
    private fun read(): Position {
        if (!hasPermission()) return Position()
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val fix = listOfNotNull(
            runCatching { lm?.getLastKnownLocation(LocationManager.GPS_PROVIDER) }.getOrNull(),
            runCatching { lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER) }.getOrNull(),
        ).maxByOrNull { it.time }
        return Position(
            latitude = fix?.latitude,
            longitude = fix?.longitude,
            accuracyMeters = fix?.accuracy?.toDouble(),
            ssids = readWifiSsids(),
        )
    }

    private fun readWifiSsids(): List<String> {
        val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager ?: return emptyList()
        val out = LinkedHashSet<String>()
        // SSIDs visíveis na última pesquisa (restrito no Android 9+; best-effort).
        runCatching {
            @Suppress("DEPRECATION")
            wm.scanResults?.forEach { r -> r.SSID?.trim('"')?.takeIf { it.isNotBlank() }?.let(out::add) }
        }
        // SSID da rede ligada.
        runCatching {
            @Suppress("DEPRECATION")
            wm.connectionInfo?.ssid?.trim('"')?.takeIf { it.isNotBlank() && it != "<unknown ssid>" }?.let(out::add)
        }
        return out.toList()
    }

    override fun position(): Position = read().also {
        cached = it
        cachedAt = SystemClock.elapsedRealtime()
    }

    /** Posição com cache curta, para os getters síncronos não lerem o hardware a cada recomposição. */
    private fun current(): Position {
        if (SystemClock.elapsedRealtime() - cachedAt > 3_000) position()
        return cached
    }

    private fun inside(zone: LocationZone, p: Position): Boolean {
        if (zone.wifiIds.any { it in p.ssids }) return true
        val zLat = zone.latitude
        val zLng = zone.longitude
        val raio = zone.radiusMeters
        if (zLat == null || zLng == null || raio == null || p.latitude == null || p.longitude == null) return false
        return haversine(zLat, zLng, p.latitude, p.longitude) <= raio
    }

    private fun matched(): LocationZone? {
        val p = current()
        if (p.latitude == null && p.ssids.isEmpty()) return null
        return zones.firstOrNull { inside(it, p) }
    }

    override fun currentLabel(): String {
        if (!hasPermission()) return "Localização indisponível"
        matched()?.let { return it.name }
        val p = current()
        return if (p.latitude != null || p.ssids.isNotEmpty()) "Fora do ISPTEC" else "A localizar…"
    }

    override val isInsideIsptec: Boolean get() = matched() != null

    override val isAtDti: Boolean
        get() = matched()?.let { it.isDti || it.name.contains("DTI", ignoreCase = true) } ?: false
}

/** Distância de Haversine em metros (igual à regra do servidor). */
private fun haversine(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
    val raioTerra = 6_371_000.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLng = Math.toRadians(lng2 - lng1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLng / 2) * sin(dLng / 2)
    return 2 * raioTerra * asin(sqrt(a.coerceAtMost(1.0)))
}
