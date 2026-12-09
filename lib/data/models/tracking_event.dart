/// Tipo de evento no rastreio de um pedido (F7).
enum TrackingKind {
  registado,
  levantado,
  repassado,
  ajuda,
  devolvido,
  problema,
}

/// Um evento na linha temporal de rastreio do pedido.
class TrackingEvent {
  const TrackingEvent({
    required this.kind,
    required this.title,
    required this.description,
    required this.timestamp,
  });

  final TrackingKind kind;
  final String title;
  final String description;
  final DateTime timestamp;
}
