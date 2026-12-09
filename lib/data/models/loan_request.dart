import 'delivery_status.dart';
import 'problem_report.dart';
import 'request_status.dart';
import 'tracking_event.dart';

/// Pedido de empréstimo (F3/F6/F7). Agrega equipamentos, estado, rastreio e
/// problemas relatados.
class LoanRequest {
  const LoanRequest({
    required this.id,
    required this.requesterName,
    required this.requesterDepartment,
    required this.technicianName,
    required this.equipmentCodes,
    required this.summary,
    required this.createdAt,
    required this.dueAt,
    required this.status,
    this.pickedUp = false,
    this.ownerName,
    this.transferredToName,
    this.receivedBy,
    this.returnedAt,
    this.transferredAt,
    this.byTechnicianOwnName = false,
    this.events = const [],
    this.problems = const [],
  });

  /// Código do pedido (ex.: "0123"); apresentado como "#0123".
  final String id;
  final String requesterName;
  final String requesterDepartment;
  final String technicianName;
  final List<String> equipmentCodes;
  final String summary;
  final DateTime createdAt;
  final DateTime dueAt;
  final RequestStatus status;

  /// Levantamento confirmado pelo solicitante.
  final bool pickedUp;

  /// Responsável actual (muda com o repasse). Omisso = requesterName.
  final String? ownerName;

  final String? transferredToName;
  final String? receivedBy;
  final DateTime? returnedAt;
  final DateTime? transferredAt;

  /// Técnico levantou em seu próprio nome (#0121).
  final bool byTechnicianOwnName;

  final List<TrackingEvent> events;
  final List<ProblemReport> problems;

  String get code => '#$id';
  String get responsible => ownerName ?? requesterName;

  /// Está activo (ainda sob responsabilidade de alguém)?
  bool get isActive =>
      status == RequestStatus.pendente || status == RequestStatus.repassado;

  /// Estado de entrega face a um "agora" simulado.
  DeliveryStatus deliveryStatusAt(DateTime now) =>
      dueAt.isBefore(now) ? DeliveryStatus.atrasada : DeliveryStatus.normal;

  LoanRequest copyWith({
    RequestStatus? status,
    bool? pickedUp,
    String? ownerName,
    String? transferredToName,
    String? receivedBy,
    DateTime? returnedAt,
    DateTime? transferredAt,
    List<TrackingEvent>? events,
    List<ProblemReport>? problems,
  }) {
    return LoanRequest(
      id: id,
      requesterName: requesterName,
      requesterDepartment: requesterDepartment,
      technicianName: technicianName,
      equipmentCodes: equipmentCodes,
      summary: summary,
      createdAt: createdAt,
      dueAt: dueAt,
      status: status ?? this.status,
      pickedUp: pickedUp ?? this.pickedUp,
      ownerName: ownerName ?? this.ownerName,
      transferredToName: transferredToName ?? this.transferredToName,
      receivedBy: receivedBy ?? this.receivedBy,
      returnedAt: returnedAt ?? this.returnedAt,
      transferredAt: transferredAt ?? this.transferredAt,
      byTechnicianOwnName: byTechnicianOwnName,
      events: events ?? this.events,
      problems: problems ?? this.problems,
    );
  }
}
