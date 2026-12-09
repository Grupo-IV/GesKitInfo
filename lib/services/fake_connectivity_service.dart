import '../state/app_state.dart';
import 'connectivity_service.dart';

/// Conectividade simulada: deriva das flags do painel de simulação.
class FakeConnectivityService implements ConnectivityService {
  FakeConnectivityService(this._state);
  final AppState _state;

  @override
  bool get isOnline => _state.online;

  @override
  bool get isSessionExpired => _state.sessionExpired;
}
