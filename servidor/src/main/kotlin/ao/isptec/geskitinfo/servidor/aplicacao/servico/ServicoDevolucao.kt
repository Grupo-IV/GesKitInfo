package ao.isptec.geskitinfo.servidor.aplicacao.servico

import ao.isptec.geskitinfo.servidor.aplicacao.porta.entrada.*
import ao.isptec.geskitinfo.servidor.aplicacao.porta.saida.*
import ao.isptec.geskitinfo.servidor.dominio.*
import java.time.Clock

/** F3, recepção no DTI (M15): o técnico lê o código, confere e regista a devolução. */
class ServicoDevolucao(
    private val pedidos: RepositorioPedidos,
    private val equipamentos: RepositorioEquipamentos,
    private val repasses: RepositorioRepasses,
    private val ajudas: RepositorioAjudas,
    private val notificador: NotificadorPedidos,
    private val transaccao: Transaccao,
    private val posicoes: GuardaPosicao,
    private val rasto: Rasto,
    private val vistas: Vistas,
    private val politica: Politica,
    private val relogio: Clock,
) : ReceberDevolucao {

    override fun conferir(ctx: Contexto, codigo: String): PedidoDetalhado {
        politica.exigirQuemEmpresta(ctx)
        val p = pedidos.porCodigo(codigo.trim()) ?: throw Erros.codigoInvalido()
        p.exigirEmprestado()
        return vistas.detalhe(p)
    }

    override fun receber(ctx: Contexto, pedidoId: String, versao: Int, posicao: Posicao) = transaccao.executar {
        politica.exigirQuemEmpresta(ctx)
        val p = (pedidos.bloquear(pedidoId) ?: throw Erros.pedidoInexistente()).devolvido(versao, ctx.utilizador.id, relogio.instant())
        posicoes.exigirNoDti(posicao)
        equipamentos.mudarEstado(p.itens, EstadoEquipamento.DISPONIVEL)
        pedidos.actualizar(p)
        repasses.activoDoPedido(pedidoId)?.let { repasses.mudarEstado(it.codigo, EstadoRepasse.CANCELADO) }
        val ajuda = ajudas.activaDoPedido(pedidoId)
        val entregue = ajuda?.estado == EstadoAjuda.ACEITE
        ajuda?.let { ajudas.actualizar(it.copy(estado = if (entregue) EstadoAjuda.ENTREGUE_DTI else EstadoAjuda.CANCELADA)) }
        rasto.evento(
            pedidoId, TipoEvento.DEVOLVIDO, "Recepção realizada",
            if (entregue) "${vistas.utilizador(ajuda.ajudadorId).nome} entregou em nome de ${vistas.utilizador(ajuda.solicitanteId).nome}; recebido por ${ctx.utilizador.nome}"
            else "Recebido por ${ctx.utilizador.nome} no DTI",
        )
        rasto.acto(ctx, pedidoId, TipoActo.DEVOLUCAO, posicao)
        notificador.pedidoAlterado(pedidoId)
        vistas.detalhe(p)
    }
}
