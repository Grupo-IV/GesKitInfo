import '../../core/utils/app_clock.dart';
import '../../core/utils/result.dart';
import '../mock/mock_database.dart';
import '../models/loan_request.dart';
import '../models/problem_report.dart';
import '../models/request_status.dart';
import '../models/tracking_event.dart';
import '../repositories/request_repository.dart';
import 'mock_delay.dart';

class MockRequestRepository implements RequestRepository {
  MockRequestRepository(this._db);
  final MockDatabase _db;

  @override
  Future<List<LoanRequest>> listForResponsible(String name) async {
    await serverDelay();
    return _db.requestsFor(name);
  }

  @override
  Future<Result<LoanRequest>> byId(String id) async {
    await serverDelay();
    final r = _db.requestById(id);
    return r == null ? Err('Pedido "$id" não encontrado.') : Ok(r);
  }

  @override
  Future<LoanRequest> registerNew({
    required String requesterName,
    required String requesterDepartment,
    required String technicianName,
    required List<String> equipmentCodes,
    required String summary,
    bool ownName = false,
  }) async {
    await serverDelay();
    final id = _db.nextRequestId();
    final now = AppClock.now();
    final request = LoanRequest(
      id: id,
      requesterName: requesterName,
      requesterDepartment: requesterDepartment,
      technicianName: technicianName,
      equipmentCodes: List.of(equipmentCodes),
      summary: summary,
      createdAt: now,
      dueAt: now.add(const Duration(hours: 8)),
      status: RequestStatus.pendente,
      pickedUp: false,
      byTechnicianOwnName: ownName,
      events: [
        TrackingEvent(
          kind: TrackingKind.registado,
          title: 'Pedido registado',
          description: ownName ? '$technicianName em nome próprio' : 'Por $technicianName no balcão do DTI',
          timestamp: now,
        ),
      ],
    );
    _db.upsertRequest(request);
    return request;
  }

  @override
  Future<Result<LoanRequest>> confirmPickup(String id) async {
    await serverDelay();
    final r = _db.requestById(id);
    if (r == null) return Err('Pedido "$id" não encontrado.');
    final updated = r.copyWith(
      pickedUp: true,
      status: RequestStatus.pendente,
      events: [
        ...r.events,
        TrackingEvent(
          kind: TrackingKind.levantado,
          title: 'Levantamento confirmado',
          description: 'Assinado por ${r.responsible} (não-repúdio)',
          timestamp: AppClock.now(),
        ),
      ],
    );
    _db.upsertRequest(updated);
    return Ok(updated);
  }

  @override
  Future<Result<LoanRequest>> receiveReturn(String id, {required String technicianName}) async {
    await serverDelay();
    final r = _db.requestById(id);
    if (r == null) return Err('Pedido "$id" não encontrado.');
    final newStatus = r.status == RequestStatus.repassado
        ? RequestStatus.arquivado
        : RequestStatus.devolvido;
    final updated = r.copyWith(
      status: newStatus,
      receivedBy: technicianName,
      returnedAt: AppClock.now(),
      events: [
        ...r.events,
        TrackingEvent(
          kind: TrackingKind.devolvido,
          title: 'Recepção realizada',
          description: 'Recebido por $technicianName no DTI',
          timestamp: AppClock.now(),
        ),
      ],
    );
    _db.upsertRequest(updated);
    return Ok(updated);
  }

  @override
  Future<Result<LoanRequest>> reportProblem(String id, ProblemReport report) async {
    await serverDelay();
    final r = _db.requestById(id);
    if (r == null) return Err('Pedido "$id" não encontrado.');
    final updated = r.copyWith(
      problems: [...r.problems, report],
      events: [
        ...r.events,
        TrackingEvent(
          kind: TrackingKind.problema,
          title: 'Problema relatado',
          description: '${report.equipmentCode}: ${report.type.label}',
          timestamp: report.reportedAt,
        ),
      ],
    );
    _db.upsertRequest(updated);
    return Ok(updated);
  }
}
