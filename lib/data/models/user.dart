import 'user_role.dart';

/// Utilizador do GesKitInfo (solicitante ou técnico DTI).
class User {
  const User({
    required this.id,
    required this.name,
    required this.email,
    required this.department,
    required this.role,
    required this.password,
  });

  final String id;
  final String name;
  final String email;
  final String department;
  final UserRole role;
  final String password;

  /// Iniciais para o avatar (ex.: "Ana Ramos" → "AR").
  String get initials {
    final parts = name.trim().split(RegExp(r'\s+')).where((p) => p.isNotEmpty).toList();
    if (parts.isEmpty) return '?';
    if (parts.length == 1) return parts.first.substring(0, 1).toUpperCase();
    return (parts.first.substring(0, 1) + parts.last.substring(0, 1)).toUpperCase();
  }
}
