package ao.isptec.geskitinfo.core.di

import ao.isptec.geskitinfo.data.mock.MockDatabase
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
import ao.isptec.geskitinfo.services.FakeConnectivityService
import ao.isptec.geskitinfo.services.FakeLocationService
import ao.isptec.geskitinfo.services.FakeNotificationService
import ao.isptec.geskitinfo.services.FakeScannerService
import ao.isptec.geskitinfo.services.FakeWifiDirectService
import ao.isptec.geskitinfo.services.LocationService
import ao.isptec.geskitinfo.services.NotificationService
import ao.isptec.geskitinfo.services.P2pService
import ao.isptec.geskitinfo.services.ScannerService
import ao.isptec.geskitinfo.services.UiMessenger
import ao.isptec.geskitinfo.state.AppState
import kotlin.reflect.KClass

/**
 * Registo de dependências muito simples (sem bibliotecas de injecção).
 *
 * Permite trocar as implementações *mock* por reais nas etapas seguintes,
 * alterando apenas o registo em [registerMocks].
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
 * Regista as implementações **simuladas**. Para passar aos serviços reais
 * (Etapas 3–5), basta trocar o que se regista aqui — as telas não mudam.
 */
fun registerMocks(state: AppState, messenger: UiMessenger) {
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
