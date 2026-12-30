package ao.isptec.geskitinfo.services

import ao.isptec.geskitinfo.state.AppState
import ao.isptec.geskitinfo.state.SimLocation
import kotlinx.coroutines.delay

/** Localização simulada: deriva do local escolhido no painel de simulação. */
class FakeLocationService(private val state: AppState) : LocationService {
    override fun currentLabel(): String = state.simLocation.label
    override val isInsideIsptec: Boolean get() = state.simLocation.noIsptec
    override val isAtDti: Boolean get() = state.simLocation.noDti

    override fun position(): Position = when (state.simLocation) {
        SimLocation.DTI_CENTRAL -> Position(ssids = listOf("ISPTEC-DTI"))
        SimLocation.SALA_PROFESSORES -> Position(latitude = -8.9190, longitude = 13.2040, accuracyMeters = 10.0)
        SimLocation.FORA_ISPTEC -> Position()
    }
}

/** Scanner simulado: devolve o código esperado após um breve atraso. */
class FakeScannerService : ScannerService {
    override suspend fun simulateScan(expectedCode: String): String {
        delay(600)
        return expectedCode
    }
}

/** Descoberta de pares simulada para o repasse offline (S12). */
class FakeWifiDirectService : P2pService {
    override suspend fun discoverPeers(): List<P2pPeer> {
        delay(1200)
        return listOf(
            P2pPeer(name = "Carlos Silva", device = "Pixel-7 • Wi-Fi Direct"),
            P2pPeer(name = "Mariana Lopes", device = "Galaxy-A54 • Wi-Fi Direct"),
            P2pPeer(name = "Pedro Afonso", device = "Redmi-Note • Wi-Fi Direct"),
        )
    }
}

/** Conectividade simulada: deriva das flags do painel de simulação. */
class FakeConnectivityService(private val state: AppState) : ConnectivityService {
    override val isOnline: Boolean get() = state.online
    override val isSessionExpired: Boolean get() = state.sessionExpired
}

/** Lembretes mostrados como SnackBar (simulação de notificação). */
class FakeNotificationService(private val messenger: UiMessenger) : NotificationService {
    override fun showReminder(message: String) = messenger.show("🔔 $message")
}
