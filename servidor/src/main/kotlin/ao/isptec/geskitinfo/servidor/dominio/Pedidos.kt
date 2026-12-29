package ao.isptec.geskitinfo.servidor.dominio

import java.time.Duration
import java.time.Instant

enum class EstadoEquipamento { DISPONIVEL, RESERVADO, EMPRESTADO, INDISPONIVEL }

data class Equipamento(
    val id: String,
    val codigo: String,
    val nome: String,
    val tipo: String,
    val categoria: String,
    val descricao: String,
    val numeroSerie: String,
    val estado: EstadoEquipamento,
)

enum class EstadoPedido(val activo: Boolean, val levantado: Boolean) {
    AGUARDA_LEVANTAMENTO(true, false),
    PENDENTE(true, true),
    REPASSADO(true, true),
    CANCELADO(false, false),
    RECUSADO(false, false),
    EXPIRADO(false, false),
    DEVOLVIDO(false, true),
    ARQUIVADO(false, true),
}

/**
 * Pedido de empréstimo e a sua máquina de estados (Figura 17 do relatório).
 * Cada transição valida estado e versão e devolve um novo pedido com `versao + 1`.
 */
data class Pedido(
    val id: String,
    val tecnicoId: String,
    /** Quem levantou; nulo até ao levantamento. */
    val solicitanteId: String? = null,
    /** Quem responde agora pelos equipamentos (muda com o repasse). */
    val responsavelId: String? = null,
    val responsavelDesde: Instant? = null,
    val estado: EstadoPedido = EstadoPedido.AGUARDA_LEVANTAMENTO,
    val versao: Int = 1,
    val codigo: String,
    val hashQrToken: String,
    val criadoEm: Instant,
    val expiraEm: Instant,
    val dataDevolucao: Instant,
    val localId: String,
    val nomeProprio: Boolean = false,
    val recebidoPorId: String? = null,
    val devolvidoEm: Instant? = null,
    val ultimoAvisoAtraso: Instant? = null,
    val itens: List<String>,
) {
    fun atrasado(agora: Instant) = estado.activo && estado.levantado && dataDevolucao < agora

    /** Exige um pedido ainda por levantar. O estado verifica-se antes da versão (Figura 19c). */
    fun exigirPorLevantar(agora: Instant) {
        when (estado) {
            EstadoPedido.AGUARDA_LEVANTAMENTO -> if (agora >= expiraEm) throw Erros.expirado()
            EstadoPedido.CANCELADO -> throw Erros.pedidoCancelado()
            EstadoPedido.RECUSADO -> throw Erros.pedidoRecusado()
            EstadoPedido.EXPIRADO -> throw Erros.expirado()
            else -> throw Erros.jaLevantado()
        }
    }

    /** Exige um pedido levantado e ainda por devolver. */
    fun exigirEmprestado() {
        if (!estado.levantado) throw Erros.naoLevantado()
        if (!estado.activo) throw Erros.jaDevolvido()
    }

    fun exigirVersao(v: Int) {
        if (v != versao) throw Erros.pedidoAlterado(versao)
    }

    private fun porLevantar(v: Int, agora: Instant): Pedido {
        exigirPorLevantar(agora)
        exigirVersao(v)
        return copy(versao = versao + 1)
    }

    /** M10 */
    fun comItens(novos: List<String>, v: Int, agora: Instant) = porLevantar(v, agora).copy(itens = novos)

    /** M11 */
    fun cancelado(v: Int, agora: Instant) = porLevantar(v, agora).copy(estado = EstadoPedido.CANCELADO)

    /** M18 */
    fun recusado(v: Int, agora: Instant) = porLevantar(v, agora).copy(estado = EstadoPedido.RECUSADO)

    /** M17 (por um solicitante) ou M13 ([proprio], pelo técnico). */
    fun levantadoPor(utilizadorId: String, v: Int, agora: Instant, proprio: Boolean = false) = porLevantar(v, agora).copy(
        estado = EstadoPedido.PENDENTE,
        solicitanteId = utilizadorId,
        responsavelId = utilizadorId,
        responsavelDesde = agora,
        nomeProprio = proprio,
    )

    /** Código sem uso durante o prazo de validade. */
    fun caducado(): Pedido {
        check(estado == EstadoPedido.AGUARDA_LEVANTAMENTO)
        return copy(estado = EstadoPedido.EXPIRADO, versao = versao + 1)
    }

    /** M15: PENDENTE → DEVOLVIDO; REPASSADO → ARQUIVADO. */
    fun devolvido(v: Int, tecnicoId: String, agora: Instant): Pedido {
        exigirEmprestado()
        exigirVersao(v)
        return copy(
            estado = if (estado == EstadoPedido.REPASSADO) EstadoPedido.ARQUIVADO else EstadoPedido.DEVOLVIDO,
            versao = versao + 1,
            recebidoPorId = tecnicoId,
            devolvidoEm = agora,
        )
    }

    /** F5: a responsabilidade passa para [destinatarioId] a partir de [desde]. */
    fun repassadoA(destinatarioId: String, desde: Instant): Pedido {
        exigirEmprestado()
        return copy(estado = EstadoPedido.REPASSADO, versao = versao + 1, responsavelId = destinatarioId, responsavelDesde = desde)
    }

    companion object {
        val VALIDADE_CODIGO: Duration = Duration.ofMinutes(15)
    }
}

enum class TipoEvento { REGISTADO, ALTERADO, LEVANTADO, CANCELADO, RECUSADO, EXPIRADO, REPASSADO, AJUDA, DEVOLVIDO, PROBLEMA }

/** Entrada da linha de rastreio do pedido (F7). */
data class Evento(val pedidoId: String, val tipo: TipoEvento, val titulo: String, val descricao: String, val dataHora: Instant)

enum class TipoProblema { ECRA, BATERIA, CABOS, FISICO, LIGACAO, OUTRO }

data class RelatoProblema(
    val id: String,
    val pedidoId: String,
    val equipamentoId: String,
    val autorId: String,
    val tipo: TipoProblema,
    val descricao: String,
    val dataHora: Instant,
)

// ----- Actos de responsabilidade (não-repúdio) -----

enum class TipoActo { REGISTO, LEVANTAMENTO, PROPRIO, REPASSE, REPASSE_CONFIRMADO, AJUDA, AJUDA_ACEITE, AJUDA_DEVOLVIDA, DEVOLUCAO }

/** Assinatura de um pedido HTTP, já verificada. [mensagem] é exactamente o texto que foi assinado. */
data class ProvaAssinatura(val chaveId: String, val mensagem: String, val assinatura: String)

/**
 * Registo imutável de quem assumiu a responsabilidade. Os actos de um pedido formam
 * uma cadeia de hashes: alterar ou apagar um deles invalida todos os seguintes.
 */
data class ActoResponsabilidade(
    val pedidoId: String,
    val ordem: Int,
    val utilizadorId: String,
    val tipo: TipoActo,
    val dataHora: Instant,
    val dispositivo: String,
    val lat: Double?,
    val lng: Double?,
    val prova: ProvaAssinatura?,
    val hashAnterior: String,
    val hash: String = "",
) {
    fun calcularHash(): String = sha256(
        listOf(
            hashAnterior, pedidoId, ordem, utilizadorId, tipo, dataHora.toEpochMilli(), dispositivo, lat, lng,
            prova?.chaveId, prova?.mensagem, prova?.assinatura,
        ).joinToString("\u001f"),
    )

    fun selado() = copy(hash = calcularHash())
}
