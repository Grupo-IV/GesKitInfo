/// Modo de entrega do repasse (F5).
enum TransferMode {
  /// Mediado pelo servidor central.
  online,

  /// Sem infraestrutura, via Wi-Fi Direct (simulado).
  offline;

  String get label => this == TransferMode.online ? 'Online (servidor)' : 'Offline (Wi-Fi Direct)';
}
