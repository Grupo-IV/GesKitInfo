import '../../core/utils/result.dart';
import '../models/loan_request.dart';
import '../models/problem_report.dart';

/// Pedidos de empréstimo (F3, F6, F7).
abstract interface class RequestRepository {
  Future<List<LoanRequest>> listForResponsible(String name);
  Future<Result<LoanRequest>> byId(String id);

  /// Técnico regista um novo pedido → gera novo código.
  Future<LoanRequest> registerNew({
    required String requesterName,
    required String requesterDepartment,
    required String technicianName,
    required List<String> equipmentCodes,
    required String summary,
    bool ownName = false,
  });

  /// Solicitante confirma o levantamento → PENDENTE.
  Future<Result<LoanRequest>> confirmPickup(String id);

  /// Técnico regista a recepção da devolução → DEVOLVIDO (ou ARQUIVADO).
  Future<Result<LoanRequest>> receiveReturn(String id, {required String technicianName});

  /// Relata um problema num equipamento do pedido.
  Future<Result<LoanRequest>> reportProblem(String id, ProblemReport report);
}
