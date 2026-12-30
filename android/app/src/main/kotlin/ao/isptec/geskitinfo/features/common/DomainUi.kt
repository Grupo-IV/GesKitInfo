package ao.isptec.geskitinfo.features.common

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.outlined.Cable
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DevicesOther
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.HowToReg
import androidx.compose.material.icons.outlined.LaptopMac
import androidx.compose.material.icons.outlined.ReportGmailerrorred
import androidx.compose.material.icons.outlined.Router
import androidx.compose.material.icons.outlined.SettingsEthernet
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.WifiTethering
import androidx.compose.material.icons.rounded.SyncAlt
import androidx.compose.ui.graphics.vector.ImageVector
import ao.isptec.geskitinfo.core.di.sl
import ao.isptec.geskitinfo.core.navigation.AppRoute
import ao.isptec.geskitinfo.core.theme.AppColors
import ao.isptec.geskitinfo.core.ui.ChipStyle
import ao.isptec.geskitinfo.core.ui.ChipStyles
import ao.isptec.geskitinfo.data.models.DeliveryStatus
import ao.isptec.geskitinfo.data.models.Equipment
import ao.isptec.geskitinfo.data.models.EquipmentIcon
import ao.isptec.geskitinfo.data.models.HelpStatus
import ao.isptec.geskitinfo.data.models.LoanRequest
import ao.isptec.geskitinfo.data.models.RequestStatus
import ao.isptec.geskitinfo.data.models.TrackingKind
import ao.isptec.geskitinfo.data.repositories.EquipmentRepository
import ao.isptec.geskitinfo.state.AppState
import java.time.LocalDateTime

/** Ícone de cada tipo de equipamento (o modelo não depende do Compose). */
val EquipmentIcon.vector: ImageVector
    get() = when (this) {
        EquipmentIcon.PROJECTOR -> Icons.Outlined.Videocam
        EquipmentIcon.LAPTOP -> Icons.Outlined.LaptopMac
        EquipmentIcon.CABLE -> Icons.Outlined.Cable
        EquipmentIcon.SWITCH -> Icons.Outlined.Router
        EquipmentIcon.ROUTER -> Icons.Outlined.WifiTethering
        EquipmentIcon.ETHERNET -> Icons.Outlined.SettingsEthernet
        EquipmentIcon.OTHER -> Icons.Outlined.DevicesOther
    }

/** Ícone de cada evento de rastreio (F7). */
val TrackingKind.vector: ImageVector
    get() = when (this) {
        TrackingKind.REGISTADO -> Icons.AutoMirrored.Outlined.Assignment
        TrackingKind.LEVANTADO -> Icons.Outlined.HowToReg
        TrackingKind.REPASSADO -> Icons.Rounded.SyncAlt
        TrackingKind.AJUDA -> Icons.Outlined.Handshake
        TrackingKind.DEVOLVIDO -> Icons.Outlined.CheckCircle
        TrackingKind.PROBLEMA -> Icons.Outlined.ReportGmailerrorred
        TrackingKind.ENCERRADO -> Icons.Outlined.Cancel
    }

/** Mapeia o estado do pedido (modelo de dados) para o chip visual (núcleo). */
val RequestStatus.chip: ChipStyle
    get() = when (this) {
        RequestStatus.AGUARDA_LEVANTAMENTO -> ChipStyle(label, AppColors.warning, AppColors.warningSoft)
        RequestStatus.CANCELADO, RequestStatus.RECUSADO, RequestStatus.EXPIRADO -> ChipStyle(label, AppColors.inkMuted, AppColors.border)
        RequestStatus.PENDENTE -> ChipStyles.PENDENTE
        RequestStatus.DEVOLVIDO -> ChipStyles.DEVOLVIDO
        RequestStatus.REPASSADO -> ChipStyles.REPASSADO
        RequestStatus.ARQUIVADO -> ChipStyles.ARQUIVADO
    }

/** Chip de entrega (NORMAL/ATRASADA) para um pedido **activo**, a um dado "agora". */
fun LoanRequest.deliveryChip(now: LocalDateTime): ChipStyle? {
    if (!isActive || status == RequestStatus.AGUARDA_LEVANTAMENTO) return null
    return if (deliveryStatusAt(now) == DeliveryStatus.ATRASADA) ChipStyles.ATRASADA else ChipStyles.NORMAL
}

/** Chip do estado de uma ajuda (painel do Ajudador, detalhe do pedido). */
val HelpStatus.chip: ChipStyle
    get() = when (this) {
        HelpStatus.PENDENTE -> ChipStyle(label, AppColors.warning, AppColors.warningSoft)
        HelpStatus.ACEITE -> ChipStyle(label, AppColors.primaryDark, AppColors.primarySoft)
        HelpStatus.RECUSADA, HelpStatus.CANCELADA -> ChipStyle(label, AppColors.inkMuted, AppColors.border)
        HelpStatus.ENTREGUE_DTI -> ChipStyle(label, AppColors.success, AppColors.successSoft)
        HelpStatus.DEVOLVIDO_SOLICITANTE -> ChipStyle(label, AppColors.inkMuted, AppColors.border)
    }

/** Shell (Início) do perfil activo. */
val AppState.shellRoute: AppRoute
    get() = if (isTecnico) AppRoute.TecnicoShell else AppRoute.SolicitanteShell

/** O utilizador da sessão responde agora por este pedido? */
fun LoanRequest.isMine(state: AppState): Boolean = isResponsible(state.userId, state.displayName)

/**
 * Equipamentos de um pedido, pela ordem do pedido. Códigos desconhecidos
 * aparecem como um equipamento genérico (em vez de desaparecerem).
 */
suspend fun equipmentsOf(request: LoanRequest): List<Equipment> {
    if (request.equipments.isNotEmpty()) return request.equipments
    val all = sl<EquipmentRepository>().all().associateBy { it.code }
    return request.equipmentCodes.map { c -> all[c] ?: Equipment(code = c, name = c, category = "—") }
}
