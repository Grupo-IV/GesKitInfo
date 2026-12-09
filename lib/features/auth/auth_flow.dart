import 'package:flutter/material.dart';
import '../../core/routing/app_routes.dart';
import '../../data/models/session.dart';
import '../../data/models/user_role.dart';
import '../../state/app_scope.dart';

/// Após autenticar, actualiza o [AppState] e navega para o shell do perfil,
/// limpando a pilha (logout volta ao login).
void enterSession(BuildContext context, Session session) {
  final state = AppScope.read(context);
  final u = session.user;
  state.login(
    profile: u.role.profile,
    displayName: u.name,
    initials: u.initials,
    email: u.email,
    department: u.department,
  );
  final route = u.role == UserRole.tecnico
      ? AppRoutes.tecnicoShell
      : AppRoutes.solicitanteShell;
  Navigator.of(context).pushNamedAndRemoveUntil(route, (_) => false);
}
