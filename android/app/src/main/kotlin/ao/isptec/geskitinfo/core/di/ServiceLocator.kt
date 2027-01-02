package ao.isptec.geskitinfo.core.di

import android.content.Context
import android.os.Build
import ao.isptec.geskitinfo.BuildConfig
import ao.isptec.geskitinfo.core.utils.AppClock
import ao.isptec.geskitinfo.data.mock.MockDatabase
import ao.isptec.geskitinfo.data.remote.ApiClient
import ao.isptec.geskitinfo.data.remote.Areas
import ao.isptec.geskitinfo.data.remote.RemoteAuthRepository
import ao.isptec.geskitinfo.data.remote.RemoteEquipmentRepository
import ao.isptec.geskitinfo.data.remote.RemoteHelpRepository
import ao.isptec.geskitinfo.data.remote.RemoteLocationRepository
import ao.isptec.geskitinfo.data.remote.RemoteRequestRepository
import ao.isptec.geskitinfo.data.remote.RemoteTransferRepository
import ao.isptec.geskitinfo.data.remote.RemoteUserRepository
import ao.isptec.geskitinfo.data.repositories.AuthRepository
import ao.isptec.geskitinfo.data.repositories.EquipmentRepository
import ao.isptec.geskitinfo.data.repositories.HelpRepository
import ao.isptec.geskitinfo.data.repositories.LocationRepository
import ao.isptec.geskitinfo.data.repositories.ReminderRepository
import ao.isptec.geskitinfo.data.repositories.RequestRepository
import ao.isptec.geskitinfo.data.repositories.TransferRepository
import ao.isptec.geskitinfo.data.repositories.UserRepository
import ao.isptec.geskitinfo.data.repositories_mock.MockAuthRepository
import ao.isptec.geskitinfo.data.repositories_mock.MockEquipmentRepository
import ao.isptec.geskitinfo.data.repositories_mock.MockHelpRepository
import ao.isptec.geskitinfo.data.repositories_mock.MockLocationRepository
import ao.isptec.geskitinfo.data.repositories_mock.MockReminderRepository
import ao.isptec.geskitinfo.data.repositories_mock.MockRequestRepository
import ao.isptec.geskitinfo.data.repositories_mock.MockTransferRepository
import ao.isptec.geskitinfo.data.repositories_mock.MockUserRepository
import ao.isptec.geskitinfo.services.ConnectivityService
import ao.isptec.geskitinfo.services.CredentialManagerAccounts
import ao.isptec.geskitinfo.services.GoogleAccounts
import ao.isptec.geskitinfo.services.FakeConnectivityService
import ao.isptec.geskitinfo.services.FakeLocationService
import ao.isptec.geskitinfo.services.FakeNotificationService
import ao.isptec.geskitinfo.services.FakeScannerService
import ao.isptec.geskitinfo.services.FakeWifiDirectService
import ao.isptec.geskitinfo.services.LocationService
import ao.isptec.geskitinfo.services.NotificationService
import ao.isptec.geskitinfo.services.P2pService
import ao.isptec.geskitinfo.services.RealLocationService
import ao.isptec.geskitinfo.services.ScannerService
import ao.isptec.geskitinfo.services.UiMessenger
import ao.isptec.geskitinfo.state.AppState
import kotlin.reflect.KClass

/**
 * Registo de dependências muito simples (sem bibliotecas de injecção).
 *
 * Permite trocar as implementações *mock* por reais nas etapas seguintes,
 * alterando apenas o registo em [registerServices].
 */
object ServiceLocator {
    @PublishedApi
    internal val singletons = HashMap<KClass<*>, Any>()

    fun <T : Any> register(type: KClass<T>, service: T) {
        singletons[type] = service
    }

    inline fun <reified T : Any> register(service: T) = register(T::class, service)

    inline fun <reified T : Any> get(): T =
        singletons[T::class] as? T ?: error("Serviço não registado: ${T::class.simpleName}")

    fun isRegistered(type: KClass<*>) = singletons.containsKey(type)

    fun reset() = singletons.clear()
}

/** Atalho global de acesso: `sl<RequestRepository>()`. */
inline fun <reified T : Any> sl(): T = ServiceLocator.get()

/**
 * Regista os repositórios e serviços da app. Com servidor, todos os dados vêm
 * dele e a localização é real (GPS/Wi-Fi); a câmara e o Wi-Fi Direct do repasse
 * offline continuam simulados.
 */
fun registerServices(state: AppState, appContext: Context, messenger: UiMessenger) {
    registerMocks(state, messenger)
    state.simulated = BuildConfig.SERVIDOR_URL.isBlank()
    if (state.simulated) return
    AppClock.fixed = null
    val api = ApiClient(BuildConfig.SERVIDOR_URL)
    api.onSessionInvalid = state::forceSessionExpired
    val areas = Areas(api)
    val equipments = RemoteEquipmentRepository(api)
    val locationRepo = RemoteLocationRepository(api)
    ServiceLocator.register<LocationRepository>(locationRepo)
    // #42 — localização real do dispositivo, ANTES do repositório de pedidos (que a captura).
    ServiceLocator.register<LocationService>(RealLocationService(appContext, locationRepo))
    val requests = RemoteRequestRepository(api, areas, equipments, sl())
    ServiceLocator.register<AuthRepository>(RemoteAuthRepository(api, areas, device = "${Build.MANUFACTURER} ${Build.MODEL}"))
    ServiceLocator.register<UserRepository>(RemoteUserRepository(api, areas))
    ServiceLocator.register<GoogleAccounts>(CredentialManagerAccounts(BuildConfig.GOOGLE_CLIENT_ID))
    ServiceLocator.register<EquipmentRepository>(equipments)
    ServiceLocator.register<RequestRepository>(requests)
    ServiceLocator.register<TransferRepository>(RemoteTransferRepository(api, areas, requests))
    ServiceLocator.register<HelpRepository>(RemoteHelpRepository(api, requests))
}

/** Implementações **simuladas** de todos os repositórios e serviços. */
private fun registerMocks(state: AppState, messenger: UiMessenger) {
    ServiceLocator.reset()
    val db = MockDatabase()
    ServiceLocator.register(db)

    // Repositórios (interface → implementação mock)
    ServiceLocator.register<AuthRepository>(MockAuthRepository(db))
    ServiceLocator.register<UserRepository>(MockUserRepository(db))
    ServiceLocator.register<EquipmentRepository>(MockEquipmentRepository(db))
    ServiceLocator.register<RequestRepository>(MockRequestRepository(db))
    ServiceLocator.register<LocationRepository>(MockLocationRepository(db))
    ServiceLocator.register<TransferRepository>(MockTransferRepository(db))
    ServiceLocator.register<HelpRepository>(MockHelpRepository(db))
    ServiceLocator.register<ReminderRepository>(MockReminderRepository(db))

    // Serviços (hardware/rede simulados)
    ServiceLocator.register<LocationService>(FakeLocationService(state))
    ServiceLocator.register<ScannerService>(FakeScannerService())
    ServiceLocator.register<P2pService>(FakeWifiDirectService())
    ServiceLocator.register<ConnectivityService>(FakeConnectivityService(state))
    ServiceLocator.register<NotificationService>(FakeNotificationService(messenger))
}
