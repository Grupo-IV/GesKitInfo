/// Estado de uma delegação de ajuda (roteamento de retransmissão, avançada).
enum HelpStatus {
  pendente,
  aceite,
  entregueDti,
  devolvidoSolicitante,
}

/// Delegação de ajuda: o solicitante delega a devolução a um Ajudador.
///
/// Regra (enunciado): no máximo 1 Ajudador por pedido num dado instante; o
/// Ajudador só pode entregar ao DTI ou devolver ao solicitante.
class HelpDelegation {
  const HelpDelegation({
    required this.requestId,
    required this.solicitante,
    required this.ajudador,
    required this.status,
    required this.createdAt,
  });

  final String requestId;
  final String solicitante;
  final String ajudador;
  final HelpStatus status;
  final DateTime createdAt;

  HelpDelegation copyWith({HelpStatus? status}) => HelpDelegation(
        requestId: requestId,
        solicitante: solicitante,
        ajudador: ajudador,
        status: status ?? this.status,
        createdAt: createdAt,
      );
}
