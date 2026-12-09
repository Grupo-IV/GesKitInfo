import '../../core/utils/result.dart';
import '../models/session.dart';
import '../models/user_role.dart';

/// Autenticação (F1, F2). Implementação real virá na Etapa 3.
abstract interface class AuthRepository {
  Future<Result<Session>> login(String email, String password);

  Future<Result<Session>> register({
    required String email,
    required String department,
    required String password,
  });

  /// Registo/login via Google Credential Manager (simulado) — A3.
  Future<Result<Session>> loginWithGoogle();

  /// Atalho de demonstração: entrar como um perfil pré-definido.
  Future<Result<Session>> loginAsDemo(UserRole role);

  Future<void> logout();
}
