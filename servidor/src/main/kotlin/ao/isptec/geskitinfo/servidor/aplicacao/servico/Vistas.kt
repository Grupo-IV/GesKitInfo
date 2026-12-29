package ao.isptec.geskitinfo.servidor.aplicacao.servico

import ao.isptec.geskitinfo.servidor.aplicacao.porta.entrada.*
import ao.isptec.geskitinfo.servidor.aplicacao.porta.saida.*
import ao.isptec.geskitinfo.servidor.dominio.*
import java.time.Clock

/** Junta a um pedido os dados que os ecrãs mostram. */
class Vistas(
    private val contas: RepositorioContas,
    private val equipamentos: RepositorioEquipamentos,
    private val locais: RepositorioLocais,
    private val pedidos: RepositorioPedidos,
    private val repasses: RepositorioRepasses,
    private val ajudas: RepositorioAjudas,
    private val relogio: Clock,
) {
    fun utilizador(id: String): Utilizador = checkNotNull(contas.porId(id)) { "Utilizador $id em falta" }

    fun itens(p: Pedido): List<Equipamento> {
        val porId = equipamentos.porIds(p.itens).associateBy { it.id }
        return p.itens.mapNotNull(porId::get)
    }

    fun resumo(p: Pedido) = PedidoResumido(p, p.responsavelId?.let(::utilizador), itens(p), p.atrasado(relogio.instant()))

    fun detalhe(p: Pedido) = PedidoDetalhado(
        pedido = p,
        tecnico = utilizador(p.tecnicoId),
        solicitante = p.solicitanteId?.let(::utilizador),
        responsavel = p.responsavelId?.let(::utilizador),
        recebidoPor = p.recebidoPorId?.let(::utilizador),
        local = locais.porId(p.localId),
        equipamentos = itens(p),
        atrasado = p.atrasado(relogio.instant()),
        eventos = pedidos.eventos(p.id),
        problemas = pedidos.problemas(p.id).map { ProblemaDetalhado(it, utilizador(it.autorId)) },
        ajuda = ajudas.ultimaDoPedido(p.id)?.let(::ajuda),
        repasse = repasses.activoDoPedido(p.id),
    )

    fun ajuda(a: Ajuda) = AjudaDetalhada(a, utilizador(a.solicitanteId), utilizador(a.ajudadorId))
}
