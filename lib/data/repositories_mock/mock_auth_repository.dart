import '../../core/utils/result.dart';
import '../mock/mock_database.dart';
import '../mock/mock_seed.dart';
import '../models/session.dart';
import '../models/user.dart';
import '../models/user_role.dart';
import '../repositories/auth_repository.dart';
import 'mock_delay.dart';

class MockAuthRepository implements AuthRepository {
  MockAuthRepository(this._db);
  final MockDatabase _db;

  int _sessionSeq = 0;

  Session _newSession(User user) =>
      Session(sessionId: 'sess-${++_sessionSeq}-${DateTime.now().millisecondsSinceEpoch}', user: user);

  @override
  Future<Result<Session>> login(String email, String password) async {
    await serverDelay();
    final user = _db.userByEmail(email);
    if (user == null) {
      return const Err('Utilizador não encontrado. Verifique o email institucional.');
    }
    if (user.password != password) {
      return const Err('Palavra-passe incorrecta.');
    }
    return Ok(_newSession(user));
  }

  @override
  Future<Result<Session>> register({
    required String email,
    required String department,
    required String password,
  }) async {
    await serverDelay();
    if (_db.userByEmail(email) != null) {
      return const Err('Já existe uma conta com este email.');
    }
    final name = _nameFromEmail(email);
    final user = User(
      id: 'u-${email.hashCode}',
      name: name,
      email: email,
      department: department,
      role: UserRole.solicitante, // perfil atribuído pelo servidor
      password: password,
    );
    _db.users.add(user);
    return Ok(_newSession(user));
  }

  @override
  Future<Result<Session>> loginWithGoogle() async {
    await serverDelay();
    return Ok(_newSession(MockSeed.ana));
  }

  @override
  Future<Result<Session>> loginAsDemo(UserRole role) async {
    await serverDelay();
    final user = role == UserRole.tecnico ? MockSeed.manuel : MockSeed.ana;
    return Ok(_newSession(user));
  }

  @override
  Future<void> logout() async {
    await serverDelay();
  }

  String _nameFromEmail(String email) {
    final local = email.split('@').first;
    return local
        .split(RegExp(r'[._]'))
        .where((p) => p.isNotEmpty)
        .map((p) => p[0].toUpperCase() + p.substring(1))
        .join(' ');
  }
}
