/// Estado do pedido (F6).
enum RequestStatus {
  /// Solicitante está responsável pelos equipamentos.
  pendente,

  /// Equipamentos devolvidos ao DTI.
  devolvido,

  /// Responsabilidade passada a outro funcionário.
  repassado,

  /// Pedido repassado que já foi devolvido ao DTI.
  arquivado;

  String get label => switch (this) {
        RequestStatus.pendente => 'PENDENTE',
        RequestStatus.devolvido => 'DEVOLVIDO',
        RequestStatus.repassado => 'REPASSADO',
        RequestStatus.arquivado => 'ARQUIVADO',
      };
}
