import '../state/app_state.dart';
import 'location_service.dart';

/// Localização simulada: deriva do local escolhido no painel de simulação
/// ([AppState.simLocation]).
class FakeLocationService implements LocationService {
  FakeLocationService(this._state);
  final AppState _state;

  @override
  String currentLabel() => _state.simLocation.label;

  @override
  bool get isInsideIsptec => _state.simLocation.noIsptec;

  @override
  bool get isAtDti => _state.simLocation.noDti;
}
