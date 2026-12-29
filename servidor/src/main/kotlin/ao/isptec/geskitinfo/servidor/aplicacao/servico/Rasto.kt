package ao.isptec.geskitinfo.servidor.aplicacao.servico

import ao.isptec.geskitinfo.servidor.aplicacao.porta.entrada.*
import ao.isptec.geskitinfo.servidor.aplicacao.porta.saida.*
import ao.isptec.geskitinfo.servidor.dominio.*
import java.time.Clock

/** Linha de rastreio (F7) e actos de responsabilidade de um pedido. */
class Rasto(private val pedidos: RepositorioPedidos, private val politica: Politica, private val relogio: Clock) {

    fun evento(pedidoId: String, tipo: TipoEvento, titulo: String, descricao: String) =
        pedidos.acrescentarEvento(Evento(pedidoId, tipo, titulo, descricao, relogio.instant()))

    /** Acrescenta um acto à cadeia do pedido. A linha do pedido tem de estar bloqueada. */
    fun acto(ctx: Contexto, pedidoId: String, tipo: TipoActo, posicao: Posicao? = null) =
        acto(pedidoId, tipo, ctx.utilizador.id, ctx.dispositivo, ctx.prova, posicao)

    fun acto(pedidoId: String, tipo: TipoActo, utilizadorId: String, dispositivo: String, prova: ProvaAssinatura?, posicao: Posicao?) {
        exigirProva(prova)
        val anterior = pedidos.actos(pedidoId).lastOrNull()
        pedidos.acrescentarActo(
            ActoResponsabilidade(
                pedidoId, (anterior?.ordem ?: 0) + 1, utilizadorId, tipo, relogio.instant(), dispositivo,
                posicao?.lat, posicao?.lng, prova, anterior?.hash ?: "",
            ).selado(),
        )
    }

    fun exigirProva(prova: ProvaAssinatura?) {
        if (politica.exigirAssinatura && prova == null) throw Erros.assinaturaEmFalta()
    }
}

/** Confirma que quem pede está num local do tipo DTI e devolve esse local (I4). */
class GuardaPosicao(private val locais: RepositorioLocais) {
    fun exigirNoDti(p: Posicao): Local = locais.todos(TipoLocal.DTI).firstOrNull { it.contem(p) } ?: throw Erros.foraDoRaio()
}

internal fun Politica.exigirQuemEmpresta(ctx: Contexto) {
    if (ctx.utilizador.perfil !in perfisQueEmprestam) throw Erros.perfil()
}
