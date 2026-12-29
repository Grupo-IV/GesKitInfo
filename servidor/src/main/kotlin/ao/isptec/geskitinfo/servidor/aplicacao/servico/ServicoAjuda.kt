package ao.isptec.geskitinfo.servidor.aplicacao.servico

import ao.isptec.geskitinfo.servidor.aplicacao.porta.entrada.*
import ao.isptec.geskitinfo.servidor.aplicacao.porta.saida.*
import ao.isptec.geskitinfo.servidor.dominio.*
import java.time.Clock

/** Roteamento de retransmissão: um Ajudador, no máximo, por pedido em cada instante. */
class ServicoAjuda(
    private val pedidos: RepositorioPedidos,
    private val repasses: RepositorioRepasses,
    private val ajudas: RepositorioAjudas,
    private val contas: RepositorioContas,
    private val segredos: GeradorSegredos,
    private val transaccao: Transaccao,
    private val rasto: Rasto,
    private val vistas: Vistas,
    private val relogio: Clock,
) : PedirAjuda {

    override fun pedir(ctx: Contexto, pedidoId: String, ajudadorId: String) = transaccao.executar {
        val p = pedidos.bloquear(pedidoId) ?: throw Erros.pedidoInexistente()
        // O Ajudador nunca é o responsável; logo, não pode delegar por sua vez.
        if (p.responsavelId != null && p.responsavelId != ctx.utilizador.id) throw Erros.semPermissao("Só o responsável pode pedir ajuda.")
        p.exigirEmprestado()
        if (ajudadorId == ctx.utilizador.id || contas.porId(ajudadorId) == null) throw Erros.dadosInvalidos("ajudadorId")
        if (ajudas.activaDoPedido(pedidoId) != null) throw Erros.ajudaActiva()
        if (repasses.activoDoPedido(pedidoId) != null) throw Erros.repasseActivo()
        val a = Ajuda(segredos.id("aj"), pedidoId, ctx.utilizador.id, ajudadorId, EstadoAjuda.PENDENTE, relogio.instant())
        ajudas.criar(a)
        registar(ctx, a, "Ajuda pedida", TipoActo.AJUDA)
    }

    override fun recebidas(ctx: Contexto) = ajudas.doAjudador(ctx.utilizador.id)
        .map { AjudaRecebida(vistas.ajuda(it), vistas.resumo(checkNotNull(pedidos.porId(it.pedidoId)))) }

    override fun aceitar(ctx: Contexto, ajudaId: String) =
        mudar(ctx, ajudaId, Ajuda::ajudadorId, EstadoAjuda.PENDENTE, EstadoAjuda.ACEITE, "Ajuda aceite", TipoActo.AJUDA_ACEITE)

    override fun recusar(ctx: Contexto, ajudaId: String) =
        mudar(ctx, ajudaId, Ajuda::ajudadorId, EstadoAjuda.PENDENTE, EstadoAjuda.RECUSADA, "Ajuda recusada", null)

    override fun cancelar(ctx: Contexto, ajudaId: String) =
        mudar(ctx, ajudaId, Ajuda::solicitanteId, EstadoAjuda.PENDENTE, EstadoAjuda.CANCELADA, "Pedido de ajuda cancelado", null)

    override fun confirmarDevolucao(ctx: Contexto, ajudaId: String) = mudar(
        ctx, ajudaId, Ajuda::solicitanteId, EstadoAjuda.ACEITE, EstadoAjuda.DEVOLVIDO_SOLICITANTE,
        "Equipamentos devolvidos ao solicitante", TipoActo.AJUDA_DEVOLVIDA,
    )

    private fun mudar(
        ctx: Contexto, id: String, quem: (Ajuda) -> String, de: EstadoAjuda, para: EstadoAjuda, titulo: String, acto: TipoActo?,
    ) = transaccao.executar {
        val pedidoId = (ajudas.porId(id) ?: throw Erros.ajudaInexistente()).pedidoId
        pedidos.bloquear(pedidoId)
        val a = checkNotNull(ajudas.porId(id))
        if (quem(a) != ctx.utilizador.id) throw Erros.semPermissao("Esta operação cabe à outra parte.")
        val nova = a.passarA(para, exige = de)
        ajudas.actualizar(nova)
        registar(ctx, nova, titulo, acto)
    }

    private fun registar(ctx: Contexto, a: Ajuda, titulo: String, acto: TipoActo?): AjudaDetalhada {
        val d = vistas.ajuda(a)
        rasto.evento(a.pedidoId, TipoEvento.AJUDA, titulo, "Solicitante: ${d.solicitante.nome} • Ajudador: ${d.ajudador.nome}")
        acto?.let { rasto.acto(ctx, a.pedidoId, it) }
        return d
    }
}
