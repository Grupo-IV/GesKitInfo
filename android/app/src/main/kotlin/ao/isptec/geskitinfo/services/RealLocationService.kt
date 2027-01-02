package ao.isptec.geskitinfo.services

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.wifi.WifiManager
import android.os.Bundle
import android.os.Looper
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
 * Pede **actualizações** de localização e guarda o último fix (no emulador e em
 * muitos dispositivos, `getLastKnownLocation` vem vazio até alguém pedir updates).
 * A posição é enviada ao servidor, que decide a presença (aceita ou recusa com
 * `FORA_DO_RAIO`). O rótulo local é calculado contra os locais do servidor, com a
 * mesma regra (distância de Haversine ≤ raio **ou** um SSID conhecido).
 */
class RealLocationService(
    context: Context,
    locations: LocationRepository,
) : LocationService {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(Dispatchers.Default)
    private val lm = appContext.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

    @Volatile private var zones: List<LocationZone> = emptyList()
    @Volatile private var lastFix: Location? = null
    @Volatile private var updatesStarted = false

    private val listener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            if (lastFix?.let { location.time >= it.time } != false) lastFix = location
        }
        // Necessários explicitamente: no Android 10 (API 29) não são métodos por omissão.
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
        override fun onProviderEnabled(provider: String) {}
        override fun onProviderDisabled(provider: String) {}
    }

    init {
        // Os locais registados no servidor, para dar nome ao local detectado.
        scope.launch { runCatching { zones = locations.all() } }
        startUpdates()
    }

    private fun hasPermission() =
        ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    private fun startUpdates() {
        val manager = lm ?: return
        if (updatesStarted || !hasPermission()) return
        runCatching {
            val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            for (p in providers) {
                if (manager.isProviderEnabled(p)) {
                    manager.requestLocationUpdates(p, 2_000L, 0f, listener, Looper.getMainLooper())
                    manager.getLastKnownLocation(p)?.let { listener.onLocationChanged(it) }
                }
            }
            updatesStarted = true
        }
    }

    override fun position(): Position {
        startUpdates() // caso a permissão só tenha sido concedida depois do arranque.
        if (!hasPermission()) return Position()
        val fix = lastFix
        return Position(
            latitude = fix?.latitude,
            longitude = fix?.longitude,
            accuracyMeters = fix?.accuracy?.toDouble(),
            ssids = readWifiSsids(),
        )
    }

    private fun readWifiSsids(): List<String> {
        val wm = appContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager ?: return emptyList()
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

    private fun inside(zone: LocationZone, lat: Double?, lng: Double?, ssids: List<String>): Boolean {
        if (zone.wifiIds.any { it in ssids }) return true
        val zLat = zone.latitude
        val zLng = zone.longitude
        val raio = zone.radiusMeters
        if (zLat == null || zLng == null || raio == null || lat == null || lng == null) return false
        return haversine(zLat, zLng, lat, lng) <= raio
    }

    /** Local em que o dispositivo se encontra (para o rótulo). Só usa o GPS na thread da UI. */
    private fun matched(): LocationZone? {
        val fix = lastFix ?: return null
        return zones.firstOrNull { inside(it, fix.latitude, fix.longitude, emptyList()) }
    }

    override fun currentLabel(): String {
        if (!hasPermission()) return "Localização indisponível"
        matched()?.let { return it.name }
        return if (lastFix != null) "Fora do ISPTEC" else "A localizar…"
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
