import '../../data/mock/mock_database.dart';
import '../../data/repositories/auth_repository.dart';
import '../../data/repositories/equipment_repository.dart';
import '../../data/repositories/help_repository.dart';
import '../../data/repositories/location_repository.dart';
import '../../data/repositories/reminder_repository.dart';
import '../../data/repositories/request_repository.dart';
import '../../data/repositories/transfer_repository.dart';
import '../../data/repositories_mock/mock_auth_repository.dart';
import '../../data/repositories_mock/mock_equipment_repository.dart';
import '../../data/repositories_mock/mock_help_repository.dart';
import '../../data/repositories_mock/mock_location_repository.dart';
import '../../data/repositories_mock/mock_reminder_repository.dart';
import '../../data/repositories_mock/mock_request_repository.dart';
import '../../data/repositories_mock/mock_transfer_repository.dart';
import '../../services/connectivity_service.dart';
import '../../services/fake_connectivity_service.dart';
import '../../services/fake_location_service.dart';
import '../../services/fake_notification_service.dart';
import '../../services/fake_scanner_service.dart';
import '../../services/fake_wifi_direct_service.dart';
import '../../services/location_service.dart';
import '../../services/notification_service.dart';
import '../../services/p2p_service.dart';
import '../../services/scanner_service.dart';
import '../../state/app_state.dart';
import 'service_locator.dart';

/// Regista as implementações **simuladas**. Para passar aos serviços reais
/// (Etapas 3–5), basta trocar o que se regista aqui — os ecrãs não mudam.
void registerMocks(AppState state) {
  final db = MockDatabase();
  sl.register<MockDatabase>(db);

  // Repositórios (interface → implementação mock)
  sl.register<AuthRepository>(MockAuthRepository(db));
  sl.register<EquipmentRepository>(MockEquipmentRepository(db));
  sl.register<RequestRepository>(MockRequestRepository(db));
  sl.register<LocationRepository>(MockLocationRepository(db));
  sl.register<TransferRepository>(MockTransferRepository(db));
  sl.register<HelpRepository>(MockHelpRepository(db));
  sl.register<ReminderRepository>(MockReminderRepository(db));

  // Serviços (hardware/rede simulados)
  sl.register<LocationService>(FakeLocationService(state));
  sl.register<ScannerService>(FakeScannerService());
  sl.register<P2pService>(FakeWifiDirectService());
  sl.register<ConnectivityService>(FakeConnectivityService(state));
  sl.register<NotificationService>(FakeNotificationService());
}
