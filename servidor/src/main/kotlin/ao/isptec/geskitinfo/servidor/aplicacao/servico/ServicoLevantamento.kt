package ao.isptec.geskitinfo.servidor.aplicacao.servico

import ao.isptec.geskitinfo.servidor.aplicacao.porta.entrada.*
import ao.isptec.geskitinfo.servidor.aplicacao.porta.saida.*
import ao.isptec.geskitinfo.servidor.dominio.*
import java.time.Clock

/** F3, lado do solicitante: validar código, relatar problema, confirmar ou recusar (Figuras 14 a 16). */
class ServicoLevantamento(
    private val pedidos: RepositorioPedidos,
    private val equipamentos: RepositorioEquipamentos,
    private val sessoes: RepositorioSessoes,
    private val segredos: GeradorSegredos,
    private val notificador: NotificadorPedidos,
    private val transaccao: Transaccao,
    private val posicoes: GuardaPosicao,
    private val rasto: Rasto,
    private val vistas: Vistas,
    private val politica: Politica,
    private val relogio: Clock,
) : LevantarPedido {

    override fun validarCodigo(ctx: Contexto, codigo: String?, qrToken: String?, posicao: Posicao): PedidoDetalhado {
        val agora = relogio.instant()
        val p = if (qrToken != null) {
            pedidos.porHashQrToken(sha256(qrToken))
        } else {
            if (sessoes.contarTentativaCodigo(ctx.hashSid, agora) > CODIGOS_POR_MINUTO) throw Erros.tentativasExcedidas(60)
            pedidos.porCodigo(codigo.orEmpty().trim())
        } ?: throw Erros.codigoInvalido()
        p.exigirPorLevantar(agora)
        posicoes.exigirNoDti(posicao)
        pedidos.registarLeitura(p.id, ctx.utilizador.id)
        return vistas.detalhe(p)
    }

    override fun relatarProblema(
        ctx: Contexto, pedidoId: String, equipamentoId: String, tipo: TipoProblema, descricao: String,
    ): RelatoProblema = transaccao.executar {
        val p = pedidos.bloquear(pedidoId) ?: throw Erros.pedidoInexistente()
        // I6: só no levantamento (quem leu o código) ou na recepção (técnico).
        if (p.estado.levantado) {
            p.exigirEmprestado()
            politica.exigirQuemEmpresta(ctx)
        } else {
            p.exigirPorLevantar(relogio.instant())
            exigirLeitura(ctx, pedidoId)
        }
        if (equipamentoId !in p.itens) throw Erros.dadosInvalidos("equipId")
        val relato = RelatoProblema(segredos.id("rp"), pedidoId, equipamentoId, ctx.utilizador.id, tipo, descricao.trim(), relogio.instant())
        pedidos.acrescentarProblema(relato)
        rasto.evento(pedidoId, TipoEvento.PROBLEMA, "Problema relatado", "$equipamentoId: $tipo, por ${ctx.utilizador.nome}")
        relato
    }

    override fun confirmar(ctx: Contexto, pedidoId: String, versao: Int, posicao: Posicao) = transaccao.executar {
        val p = (pedidos.bloquear(pedidoId) ?: throw Erros.pedidoInexistente())
            .levantadoPor(ctx.utilizador.id, versao, relogio.instant())
        exigirLeitura(ctx, pedidoId)
        posicoes.exigirNoDti(posicao)
        equipamentos.mudarEstado(p.itens, EstadoEquipamento.EMPRESTADO)
        pedidos.actualizar(p)
        rasto.evento(pedidoId, TipoEvento.LEVANTADO, "Levantamento confirmado", "Por ${ctx.utilizador.nome}")
        rasto.acto(ctx, pedidoId, TipoActo.LEVANTAMENTO, posicao)
        notificador.pedidoAlterado(pedidoId)
        vistas.detalhe(p)
    }

    override fun recusar(ctx: Contexto, pedidoId: String, versao: Int, motivo: String?): Pedido = transaccao.executar {
        val p = (pedidos.bloquear(pedidoId) ?: throw Erros.pedidoInexistente()).recusado(versao, relogio.instant())
        exigirLeitura(ctx, pedidoId)
        equipamentos.mudarEstado(p.itens, EstadoEquipamento.DISPONIVEL)
        pedidos.actualizar(p)
        rasto.evento(
            pedidoId, TipoEvento.RECUSADO, "Pedido recusado",
            "Por ${ctx.utilizador.nome}" + motivo?.trim()?.takeIf(String::isNotEmpty)?.let { ": $it" }.orEmpty(),
        )
        notificador.pedidoAlterado(pedidoId)
        p
    }

    /** O id do pedido é previsível; só quem leu o código no ecrã do técnico pode agir sobre ele. */
    private fun exigirLeitura(ctx: Contexto, pedidoId: String) {
        if (!pedidos.leuCodigo(pedidoId, ctx.utilizador.id)) throw Erros.codigoNaoValidado()
    }

    private companion object {
        const val CODIGOS_POR_MINUTO = 5
    }
}
