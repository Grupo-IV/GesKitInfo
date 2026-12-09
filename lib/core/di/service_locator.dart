/// Registo de dependências muito simples (sem pacotes de terceiros).
///
/// Permite trocar as implementações *mock* por reais nas etapas seguintes,
/// alterando apenas o registo em `main.dart`.
class ServiceLocator {
  ServiceLocator._();
  static final ServiceLocator instance = ServiceLocator._();

  final Map<Type, Object> _singletons = {};

  void register<T extends Object>(T service) {
    _singletons[T] = service;
  }

  T get<T extends Object>() {
    final s = _singletons[T];
    if (s == null) {
      throw StateError('Serviço não registado: $T');
    }
    return s as T;
  }

  bool isRegistered<T extends Object>() => _singletons.containsKey(T);

  void reset() => _singletons.clear();
}

/// Atalho global de acesso.
ServiceLocator get sl => ServiceLocator.instance;
