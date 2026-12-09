import 'package:flutter/foundation.dart';

/// Perfil activo na sessão.
enum AppProfile { solicitante, tecnico }

/// Local simulado do dispositivo (painel de simulação do Perfil).
enum SimLocation {
  dtiCentral,
  salaProfessores,
  foraIsptec,
}

extension SimLocationX on SimLocation {
  String get label => switch (this) {
        SimLocation.dtiCentral => 'DTI • Bloco A (Wi-Fi)',
        SimLocation.salaProfessores => 'Sala dos Professores (GPS)',
        SimLocation.foraIsptec => 'Fora do ISPTEC',
      };

  /// Está dentro de um local registado do ISPTEC?
  bool get noIsptec => this != SimLocation.foraIsptec;

  /// Está no balcão do DTI (onde se levanta/devolve)?
  bool get noDti => this == SimLocation.dtiCentral;
}

/// Estado global da aplicação: sessão, perfil activo e flags de simulação.
///
/// Mantém apenas dados primitivos; os modelos de domínio vivem na camada
/// `data/` e são injectados via repositórios.
class AppState extends ChangeNotifier {
  AppProfile? _profile;
  String _displayName = '';
  String _initials = '';
  String _email = '';
  String _department = '';

  // Painel de simulação
  SimLocation _simLocation = SimLocation.dtiCentral;
  bool _online = true;
  bool _sessionExpired = false;

  AppProfile? get profile => _profile;
  String get displayName => _displayName;
  String get initials => _initials;
  String get email => _email;
  String get department => _department;
  bool get isLoggedIn => _profile != null;

  SimLocation get simLocation => _simLocation;
  bool get online => _online;
  bool get sessionExpired => _sessionExpired;

  void login({
    required AppProfile profile,
    required String displayName,
    required String initials,
    required String email,
    required String department,
  }) {
    _profile = profile;
    _displayName = displayName;
    _initials = initials;
    _email = email;
    _department = department;
    _sessionExpired = false;
    notifyListeners();
  }

  void logout() {
    _profile = null;
    _displayName = '';
    _initials = '';
    _email = '';
    _department = '';
    _sessionExpired = false;
    notifyListeners();
  }

  set simLocation(SimLocation value) {
    _simLocation = value;
    notifyListeners();
  }

  set online(bool value) {
    _online = value;
    notifyListeners();
  }

  void forceSessionExpired() {
    _sessionExpired = true;
    notifyListeners();
  }

  void clearSessionExpired() {
    _sessionExpired = false;
    notifyListeners();
  }
}
