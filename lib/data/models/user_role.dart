import '../../state/app_state.dart';

/// Perfil de um utilizador no sistema.
enum UserRole {
  solicitante,
  tecnico;

  AppProfile get profile =>
      this == UserRole.tecnico ? AppProfile.tecnico : AppProfile.solicitante;

  String get label =>
      this == UserRole.tecnico ? 'Técnico DTI' : 'Solicitante';
}
