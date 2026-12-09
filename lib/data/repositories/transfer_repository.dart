import '../../core/utils/result.dart';
import '../models/loan_request.dart';
import '../models/transfer.dart';
import '../models/transfer_mode.dart';

/// Repasse de pedido (F5).
abstract interface class TransferRepository {
  /// O Passante gera o código de repasse vinculado ao pedido.
  Future<Result<Transfer>> createTransfer({
    required String requestId,
    required String toUser,
    required TransferMode mode,
    required String location,
  });

  Future<Result<Transfer>> byCode(String code);

  /// O destinatário confirma o levantamento → original REPASSADO.
  Future<Result<LoanRequest>> confirmTransfer(String code);
}
