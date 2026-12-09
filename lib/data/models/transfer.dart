import 'transfer_mode.dart';

/// Repasse de um pedido (F5): vincula o pedido ao destinatário, com código,
/// data/hora e local.
class Transfer {
  const Transfer({
    required this.code,
    required this.requestId,
    required this.fromUser,
    required this.toUser,
    required this.mode,
    required this.createdAt,
    required this.location,
  });

  /// Código de repasse (ex.: "RP-0123").
  final String code;
  final String requestId;
  final String fromUser;
  final String toUser;
  final TransferMode mode;
  final DateTime createdAt;
  final String location;
}
