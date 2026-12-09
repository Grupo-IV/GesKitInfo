import '../../core/utils/app_clock.dart';
import '../../core/utils/result.dart';
import '../mock/mock_database.dart';
import '../models/loan_request.dart';
import '../models/request_status.dart';
import '../models/tracking_event.dart';
import '../models/transfer.dart';
import '../models/transfer_mode.dart';
import '../repositories/transfer_repository.dart';
import 'mock_delay.dart';

class MockTransferRepository implements TransferRepository {
  MockTransferRepository(this._db);
  final MockDatabase _db;

  @override
  Future<Result<Transfer>> createTransfer({
    required String requestId,
    required String toUser,
    required TransferMode mode,
    required String location,
  }) async {
    await serverDelay();
    final req = _db.requestById(requestId);
    if (req == null) return Err('Pedido "$requestId" não encontrado.');
    final code = 'RP-${req.id}';
    final transfer = Transfer(
      code: code,
      requestId: req.id,
      fromUser: req.responsible,
      toUser: toUser,
      mode: mode,
      createdAt: AppClock.now(),
      location: location,
    );
    _db.transfers[code] = transfer;
    return Ok(transfer);
  }

  @override
  Future<Result<Transfer>> byCode(String code) async {
    await serverDelay();
    final t = _db.transfers[code.toUpperCase().trim()];
    return t == null ? Err('Código de repasse "$code" inválido.') : Ok(t);
  }

  @override
  Future<Result<LoanRequest>> confirmTransfer(String code) async {
    await serverDelay();
    final t = _db.transfers[code.toUpperCase().trim()];
    if (t == null) return Err('Código de repasse "$code" inválido.');
    final req = _db.requestById(t.requestId);
    if (req == null) return Err('Pedido associado não encontrado.');
    final updated = req.copyWith(
      status: RequestStatus.repassado,
      ownerName: t.toUser,
      transferredToName: t.toUser,
      transferredAt: t.createdAt,
      events: [
        ...req.events,
        TrackingEvent(
          kind: TrackingKind.repassado,
          title: 'Repasse concluído',
          description: '${t.fromUser} → ${t.toUser} (${t.mode == TransferMode.online ? 'online' : 'offline'})',
          timestamp: t.createdAt,
        ),
      ],
    );
    _db.upsertRequest(updated);
    return Ok(updated);
  }
}
