package ao.isptec.geskitinfo.servidor.dominio

import java.time.Instant

// ----- Repasse (F5) -----

enum class EstadoRepasse { ACTIVO, CONFIRMADO, CANCELADO }

/** Repasse mediado pelo servidor: código de uso único, ligado ao pedido e ao destinatário. */
data class Repasse(
    val codigo: String,
    val pedidoId: String,
    val passanteId: String,
    val destinatarioId: String,
    val local: String?,
    val criadoEm: Instant,
    val estado: EstadoRepasse = EstadoRepasse.ACTIVO,
)

enum class EstadoRepasseOffline { AGUARDA_OUTRA_PARTE, AGUARDA_ORDEM, APLICADO, CONFLITO }

/** Confirmação de uma das partes: de que dispositivo veio e, se assinada, a prova. */
data class ConfirmacaoOffline(val dispositivo: String, val prova: ProvaAssinatura?)

/**
 * Repasse feito por Wi-Fi Direct e comunicado depois ao servidor. Cada parte entrega a sua
 * metade; só com as duas coincidentes o servidor muda o responsável.
 */
data class RepasseOffline(
    val codigo: String,
    val pedidoId: String,
    val passanteId: String,
    val destinatarioId: String,
    val efectuadoEm: Instant,
    val local: String?,
    val passante: ConfirmacaoOffline?,
    val destinatario: ConfirmacaoOffline?,
    val estado: EstadoRepasseOffline = EstadoRepasseOffline.AGUARDA_OUTRA_PARTE,
) {
    val completo get() = passante != null && destinatario != null

    /** Política de conflitos: o estado do servidor prevalece sobre um repasse que já não se encaixa nele. */
    fun avaliar(pedido: Pedido, ajudaActiva: Boolean): EstadoRepasseOffline = when {
        !pedido.estado.activo || !pedido.estado.levantado -> EstadoRepasseOffline.CONFLITO
        pedido.responsavelDesde != null && efectuadoEm < pedido.responsavelDesde -> EstadoRepasseOffline.CONFLITO
        !completo -> EstadoRepasseOffline.AGUARDA_OUTRA_PARTE
        pedido.responsavelId != passanteId -> EstadoRepasseOffline.AGUARDA_ORDEM
        ajudaActiva -> EstadoRepasseOffline.CONFLITO
        else -> EstadoRepasseOffline.APLICADO
    }
}

// ----- Ajuda / roteamento de retransmissão -----

enum class EstadoAjuda(val activa: Boolean) {
    PENDENTE(true), ACEITE(true), RECUSADA(false), CANCELADA(false), ENTREGUE_DTI(false), DEVOLVIDO_SOLICITANTE(false)
}

/** Delegação da devolução num Ajudador. A responsabilidade continua a ser do solicitante. */
data class Ajuda(
    val id: String,
    val pedidoId: String,
    val solicitanteId: String,
    val ajudadorId: String,
    val estado: EstadoAjuda,
    val criadaEm: Instant,
) {
    fun passarA(novo: EstadoAjuda, exige: EstadoAjuda): Ajuda {
        if (estado != exige) throw Erros.ajudaEstado(estado)
        return copy(estado = novo)
    }
}
