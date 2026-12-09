import '../../core/utils/result.dart';
import '../models/help_delegation.dart';
import '../models/loan_request.dart';

/// Roteamento de retransmissão / Ajudador (funcionalidade avançada).
abstract interface class HelpRepository {
  /// Solicitante delega a devolução a um Ajudador (máx. 1 por pedido).
  Future<Result<HelpDelegation>> delegate({
    required String requestId,
    required String solicitante,
    required String ajudador,
  });

  Future<HelpDelegation?> forRequest(String requestId);

  /// Ajudador entrega ao DTI em nome do solicitante → DEVOLVIDO.
  Future<Result<LoanRequest>> deliverToDti(String requestId, {required String technicianName});

  /// Ajudador devolve ao solicitante (não conseguiu entregar ao DTI).
  Future<Result<HelpDelegation>> returnToSolicitante(String requestId);
}
