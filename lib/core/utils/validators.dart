/// Validações simples de formulário (registo/login).
abstract final class Validators {
  static final _emailRe = RegExp(r'^[\w.+-]+@[\w-]+\.[\w.-]+$');

  static bool isEmail(String v) => _emailRe.hasMatch(v.trim());

  /// Mínimo 8 caracteres com letras e números (A2).
  static bool isStrongPassword(String v) =>
      v.length >= 8 && RegExp(r'[A-Za-z]').hasMatch(v) && RegExp(r'\d').hasMatch(v);

  static bool isNotBlank(String v) => v.trim().isNotEmpty;
}
