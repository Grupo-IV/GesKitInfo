package ao.isptec.geskitinfo.servidor.aplicacao.servico

import ao.isptec.geskitinfo.servidor.aplicacao.porta.entrada.*
import ao.isptec.geskitinfo.servidor.aplicacao.porta.saida.*
import ao.isptec.geskitinfo.servidor.dominio.*
import java.time.Clock

/** F3, lado do técnico: composição, registo, alteração, cancelamento e nome próprio (Figuras 10 a 13). */
class ServicoRegistoPedido(
    private val pedidos: RepositorioPedidos,
    private val equipamentos: RepositorioEquipamentos,
    private val contas: RepositorioContas,
    private val segredos: GeradorSegredos,
    private val notificador: NotificadorPedidos,
    private val transaccao: Transaccao,
    private val posicoes: GuardaPosicao,
    private val rasto: Rasto,
    private val vistas: Vistas,
    private val politica: Politica,
    private val relogio: Clock,
) : RegistarPedido {

    override fun equipamento(codigo: String): Equipamento {
        val e = equipamentos.porCodigo(codigo.trim().uppercase()) ?: throw Erros.equipInexistente(listOf(codigo))
        if (e.estado != EstadoEquipamento.DISPONIVEL) throw Erros.equipIndisponivel(listOf(e.id))
        return e
    }

    override fun registar(ctx: Contexto, itens: List<String>, posicao: Posicao): PedidoRegistado = transaccao.executar {
        politica.exigirQuemEmpresta(ctx)
        val local = posicoes.exigirNoDti(posicao)
        val ids = exigirItens(itens)
        reservar(ids)
        val agora = relogio.instant()
        val qrToken = segredos.token()
        val pedido = Pedido(
            id = pedidos.proximoId(),
            tecnicoId = ctx.utilizador.id,
            codigo = generateSequence { segredos.seisDigitos() }.first { !pedidos.codigoEmUso(it) },
            hashQrToken = sha256(qrToken),
            criadoEm = agora,
            expiraEm = agora + Pedido.VALIDADE_CODIGO,
            dataDevolucao = agora + politica.prazoDevolucao,
            localId = local.id,
            itens = ids,
        )
        pedidos.criar(pedido)
        rasto.evento(pedido.id, TipoEvento.REGISTADO, "Pedido registado", "Por ${ctx.utilizador.nome} em ${local.nome}")
        rasto.acto(ctx, pedido.id, TipoActo.REGISTO, posicao)
        PedidoRegistado(pedido, qrToken)
    }

    override fun alterarItens(ctx: Contexto, pedidoId: String, itens: List<String>, versao: Int): Pedido = transaccao.executar {
        politica.exigirQuemEmpresta(ctx)
        val antes = pedidos.bloquear(pedidoId) ?: throw Erros.pedidoInexistente()
        val depois = antes.comItens(exigirItens(itens), versao, relogio.instant())
        val novos = depois.itens - antes.itens.toSet()
        val removidos = antes.itens - depois.itens.toSet()
        equipamentos.bloquear(novos + removidos)
        reservar(novos)
        equipamentos.mudarEstado(removidos, EstadoEquipamento.DISPONIVEL)
        pedidos.actualizar(depois)
        rasto.evento(
            pedidoId, TipoEvento.ALTERADO, "Equipamentos alterados",
            listOfNotNull(
                novos.takeIf { it.isNotEmpty() }?.joinToString(prefix = "Adicionados: "),
                removidos.takeIf { it.isNotEmpty() }?.joinToString(prefix = "Removidos: "),
            ).joinToString(" • ").ifEmpty { "Sem diferenças" },
        )
        notificador.pedidoAlterado(pedidoId)
        depois
    }

    private fun exigirItens(itens: List<String>): List<String> =
        itens.map { it.trim().uppercase() }.distinct().ifEmpty { throw Erros.dadosInvalidos("itens") }

    /** DISPONIVEL → RESERVADO para todos, ou nenhum (I1). */
    private fun reservar(ids: List<String>) {
        val encontrados = equipamentos.bloquear(ids)
        val emFalta = ids - encontrados.map { it.id }.toSet()
        if (emFalta.isNotEmpty()) throw Erros.equipInexistente(emFalta)
        val ocupados = encontrados.filter { it.estado != EstadoEquipamento.DISPONIVEL }
        if (ocupados.isNotEmpty()) throw Erros.equipIndisponivel(ocupados.map { it.id })
        equipamentos.mudarEstado(ids, EstadoEquipamento.RESERVADO)
    }

    override fun cancelar(ctx: Contexto, pedidoId: String, versao: Int): Pedido = transaccao.executar {
        politica.exigirQuemEmpresta(ctx)
        val p = (pedidos.bloquear(pedidoId) ?: throw Erros.pedidoInexistente()).cancelado(versao, relogio.instant())
        equipamentos.mudarEstado(p.itens, EstadoEquipamento.DISPONIVEL)
        pedidos.actualizar(p)
        rasto.evento(pedidoId, TipoEvento.CANCELADO, "Pedido cancelado", "Por ${ctx.utilizador.nome}")
        notificador.pedidoAlterado(pedidoId)
        p
    }

    override fun estadoSeMudou(ctx: Contexto, pedidoId: String, versaoConhecida: Int): EstadoActual? {
        politica.exigirQuemEmpresta(ctx)
        val p = pedidos.porId(pedidoId) ?: throw Erros.pedidoInexistente()
        return if (p.versao == versaoConhecida) null else EstadoActual(p, p.solicitanteId?.let(contas::porId))
    }

    override fun levantarEmNomeProprio(ctx: Contexto, pedidoId: String, versao: Int, posicao: Posicao) = transaccao.executar {
        if (ctx.utilizador.perfil !in politica.perfisNomeProprio) throw Erros.perfil()
        val p = (pedidos.bloquear(pedidoId) ?: throw Erros.pedidoInexistente())
            .levantadoPor(ctx.utilizador.id, versao, relogio.instant(), proprio = true)
        posicoes.exigirNoDti(posicao)
        equipamentos.mudarEstado(p.itens, EstadoEquipamento.EMPRESTADO)
        pedidos.actualizar(p)
        rasto.evento(pedidoId, TipoEvento.LEVANTADO, "Levantamento confirmado", "${ctx.utilizador.nome} em nome próprio")
        rasto.acto(ctx, pedidoId, TipoActo.PROPRIO, posicao)
        notificador.pedidoAlterado(pedidoId)
        vistas.detalhe(p)
    }
}
