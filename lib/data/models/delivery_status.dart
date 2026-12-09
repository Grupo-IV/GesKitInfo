/// Estado de entrega/devolução, calculado face ao prazo.
enum DeliveryStatus {
  normal,
  atrasada;

  String get label => this == DeliveryStatus.atrasada ? 'ATRASADA' : 'NORMAL';
}
