// Argumentos tipados passados às rotas (em vez de mapas soltos).

/// Modo de leitura de código da [ScanScreen].
enum ScanMode {
  /// C1a — solicitante lê o código do pedido para levantar.
  levantar,

  /// C1a-rep — solicitante lê o código de repasse.
  repasse,

  /// C1b — técnico lê o código do pedido para receber a devolução.
  receber,

  /// C1c — técnico lê o código de um equipamento ao compor o pedido.
  equipamento,
}

class ScanArgs {
  const ScanArgs({required this.mode});
  final ScanMode mode;
}

/// Argumento comum: identifica um pedido pelo seu código (ex.: "0123").
class RequestArgs {
  const RequestArgs(this.requestId);
  final String requestId;
}

/// Detalhe de equipamento. [consulta] = só leitura; [technicianView] = vista do
/// técnico (recepção).
class EquipmentArgs {
  const EquipmentArgs(
    this.code, {
    this.requestId,
    this.consulta = false,
    this.technicianView = false,
  });

  final String code;
  final String? requestId;
  final bool consulta;
  final bool technicianView;
}

/// Relatar problema sobre um equipamento.
class ProblemArgs {
  const ProblemArgs(this.code, {this.requestId, this.technicianView = false});
  final String code;
  final String? requestId;
  final bool technicianView;
}

/// Detalhe de local pelo seu id.
class LocationArgs {
  const LocationArgs(this.locationId);
  final String locationId;
}

/// Modo de repasse (F5): online (servidor) ou offline (Wi-Fi Direct).
enum TransferNavMode { online, offline }

class TransferArgs {
  const TransferArgs(this.requestId, {this.mode = TransferNavMode.online, this.toUser});
  final String requestId;
  final TransferNavMode mode;

  /// Destinatário do repasse (quando já escolhido).
  final String? toUser;
}

/// Comprovativo do técnico (T4/T4m): em nome próprio ou de um solicitante.
class ComprovativoArgs {
  const ComprovativoArgs(this.requestId, {this.emNomeProprio = false});
  final String requestId;
  final bool emNomeProprio;
}

/// Entrega em nome (R3/R3s): ao DTI ou de volta ao solicitante.
enum DeliveryTarget { dti, solicitante }

class HelpDeliveryArgs {
  const HelpDeliveryArgs(this.requestId, {this.target = DeliveryTarget.dti});
  final String requestId;
  final DeliveryTarget target;
}
