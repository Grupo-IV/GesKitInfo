package ao.isptec.geskitinfo.services

/** Onde está o dispositivo: coordenadas GPS e/ou identificadores Wi-Fi e BLE detectados. */
data class Position(
    val latitude: Double? = null,
    val longitude: Double? = null,
    val accuracyMeters: Double? = null,
    val ssids: List<String> = emptyList(),
)

/**
 * Localização do dispositivo (GPS/SSID/beacon). Interface limpa, pronta para a
 * implementação real (GPS/Wi-Fi) nas etapas seguintes.
 */
interface LocationService {
    /** Rótulo do local detectado (ex.: "DTI • Bloco A (Wi-Fi)"). */
    fun currentLabel(): String

    /** Está num local registado do ISPTEC? */
    val isInsideIsptec: Boolean

    /** Está no balcão do DTI (onde se levanta/devolve)? */
    val isAtDti: Boolean

    /** Posição a enviar ao servidor, que é quem decide se está no DTI. */
    fun position(): Position
}

/** Leitura de código (QR/numérico). A leitura real de câmara entra numa etapa posterior. */
interface ScannerService {
    /** Simula uma leitura bem-sucedida, devolvendo o código lido. */
    suspend fun simulateScan(expectedCode: String): String
}

/** Um par descoberto na rede sem infraestrutura (Wi-Fi Direct). */
data class P2pPeer(val name: String, val device: String)

/** Descoberta de pares por Wi-Fi Direct (F5 offline). O Termite/Wi-Fi Direct real entra na Etapa 4. */
interface P2pService {
    suspend fun discoverPeers(): List<P2pPeer>
}

/** Estado de ligação e de sessão. Interface limpa para a ligação real nas etapas seguintes. */
interface ConnectivityService {
    val isOnline: Boolean
    val isSessionExpired: Boolean
}

/**
 * Notificações/lembretes (F4). Na Etapa 2 mostram-se na própria UI; as
 * notificações push e emails reais entram nas etapas seguintes.
 */
interface NotificationService {
    fun showReminder(message: String)
}
