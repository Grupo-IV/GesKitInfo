import 'user.dart';

/// Sessão activa: associa um ID de sessão ao utilizador autenticado (F2).
class Session {
  const Session({required this.sessionId, required this.user});

  final String sessionId;
  final User user;
}
