import '../../../../core/widgets/gk_status_chip.dart';
import '../../../../data/models/delivery_status.dart';
import '../../../../data/models/loan_request.dart';
import '../../../../data/models/request_status.dart';

/// Mapeia o estado do pedido (modelo de dados) para o chip visual (núcleo),
/// mantendo o núcleo desacoplado dos modelos.
GkStatusChip statusChip(RequestStatus status) => switch (status) {
      RequestStatus.pendente => GkStatusChip.pendente(),
      RequestStatus.devolvido => GkStatusChip.devolvido(),
      RequestStatus.repassado => GkStatusChip.repassado(),
      RequestStatus.arquivado => GkStatusChip.arquivado(),
    };

/// Chip de entrega (NORMAL/ATRASADA) para um pedido activo, a um dado "agora".
GkStatusChip? deliveryChip(LoanRequest r, DateTime now) {
  if (!r.isActive) return null;
  return r.deliveryStatusAt(now) == DeliveryStatus.atrasada
      ? GkStatusChip.atrasada()
      : GkStatusChip.normal();
}
