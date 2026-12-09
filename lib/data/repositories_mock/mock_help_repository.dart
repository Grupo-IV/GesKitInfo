import '../../core/utils/app_clock.dart';
import '../../core/utils/result.dart';
import '../mock/mock_database.dart';
import '../models/help_delegation.dart';
import '../models/loan_request.dart';
import '../models/request_status.dart';
import '../models/tracking_event.dart';
import '../repositories/help_repository.dart';
import 'mock_delay.dart';

class MockHelpRepository implements HelpRepository {
  MockHelpRepository(this._db);
  final MockDatabase _db;

  @override
  Future<Result<HelpDelegation>> delegate({
    required String requestId,
    required String solicitante,
    required String ajudador,
  }) async {
    await serverDelay();
    final existing = _db.helps[requestId];
    if (existing != null &&
        existing.status != HelpStatus.devolvidoSolicitante &&
        existing.status != HelpStatus.entregueDti) {
      return const Err('Já existe um Ajudador activo para este pedido.');
    }
    final delegation = HelpDelegation(
      requestId: requestId,
      solicitante: solicitante,
      ajudador: ajudador,
      status: HelpStatus.aceite,
      createdAt: AppClock.now(),
    );
    _db.helps[requestId] = delegation;

    final req = _db.requestById(requestId);
    if (req != null) {
      _db.upsertRequest(req.copyWith(events: [
        ...req.events,
        TrackingEvent(
          kind: TrackingKind.ajuda,
          title: 'Ajuda delegada',
          description: '$solicitante pediu ajuda a $ajudador',
          timestamp: AppClock.now(),
        ),
      ]));
    }
    return Ok(delegation);
  }

  @override
  Future<HelpDelegation?> forRequest(String requestId) async {
    await serverDelay();
    return _db.helps[requestId];
  }

  @override
  Future<Result<LoanRequest>> deliverToDti(String requestId, {required String technicianName}) async {
    await serverDelay();
    final help = _db.helps[requestId];
    final req = _db.requestById(requestId);
    if (req == null) return Err('Pedido "$requestId" não encontrado.');
    if (help != null) {
      _db.helps[requestId] = help.copyWith(status: HelpStatus.entregueDti);
    }
    final newStatus = req.status == RequestStatus.repassado
        ? RequestStatus.arquivado
        : RequestStatus.devolvido;
    final updated = req.copyWith(
      status: newStatus,
      receivedBy: technicianName,
      returnedAt: AppClock.now(),
      events: [
        ...req.events,
        TrackingEvent(
          kind: TrackingKind.devolvido,
          title: 'Recepção realizada (via Ajudador)',
          description: '${help?.ajudador ?? 'Ajudador'} entregou ao DTI em nome de ${req.requesterName}',
          timestamp: AppClock.now(),
        ),
      ],
    );
    _db.upsertRequest(updated);
    return Ok(updated);
  }

  @override
  Future<Result<HelpDelegation>> returnToSolicitante(String requestId) async {
    await serverDelay();
    final help = _db.helps[requestId];
    if (help == null) return const Err('Não há delegação de ajuda para este pedido.');
    final updated = help.copyWith(status: HelpStatus.devolvidoSolicitante);
    _db.helps[requestId] = updated;

    final req = _db.requestById(requestId);
    if (req != null) {
      _db.upsertRequest(req.copyWith(events: [
        ...req.events,
        TrackingEvent(
          kind: TrackingKind.ajuda,
          title: 'Ajuda devolvida ao solicitante',
          description: '${help.ajudador} devolveu os equipamentos a ${help.solicitante}',
          timestamp: AppClock.now(),
        ),
      ]));
    }
    return Ok(updated);
  }
}
