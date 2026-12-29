package ao.isptec.geskitinfo.servidor.aplicacao.servico

import ao.isptec.geskitinfo.servidor.aplicacao.porta.entrada.*
import ao.isptec.geskitinfo.servidor.aplicacao.porta.saida.*
import ao.isptec.geskitinfo.servidor.dominio.*
import java.time.Clock
import java.time.Duration

/** F5: repasse mediado pelo servidor e reconciliação dos repasses feitos por Wi-Fi Direct. */
class ServicoRepasse(
    private val pedidos: RepositorioPedidos,
    private val repasses: RepositorioRepasses,
    private val ajudas: RepositorioAjudas,
    private val contas: RepositorioContas,
    private val segredos: GeradorSegredos,
    private val notificador: NotificadorPedidos,
    private val transaccao: Transaccao,
    private val rasto: Rasto,
    private val vistas: Vistas,
    private val relogio: Clock,
) : RepassarPedido {

    override fun iniciar(ctx: Contexto, pedidoId: String, destinatarioId: String, versao: Int, local: String?) = transaccao.executar {
        val p = pedidos.bloquear(pedidoId) ?: throw Erros.pedidoInexistente()
        if (p.responsavelId != null && p.responsavelId != ctx.utilizador.id) throw Erros.semPermissao("Só o responsável actual pode repassar.")
        p.exigirEmprestado()
        p.exigirVersao(versao)
        exigirDestinatario(ctx, destinatarioId)
        if (ajudas.activaDoPedido(pedidoId) != null) throw Erros.ajudaActiva()
        // Um novo código substitui o anterior.
        repasses.activoDoPedido(pedidoId)?.let { repasses.mudarEstado(it.codigo, EstadoRepasse.CANCELADO) }
        val r = Repasse(
            codigo = generateSequence { "RP-" + segredos.seisDigitos() }.first { repasses.porCodigo(it) == null },
            pedidoId = pedidoId, passanteId = ctx.utilizador.id, destinatarioId = destinatarioId,
            local = local?.trim()?.take(120), criadoEm = relogio.instant(),
        )
        repasses.criar(r)
        rasto.acto(ctx, pedidoId, TipoActo.REPASSE)
        detalhar(r)
    }

    private fun exigirDestinatario(ctx: Contexto, id: String) {
        if (id == ctx.utilizador.id || contas.porId(id) == null) throw Erros.dadosInvalidos("destinatarioId")
    }

    private fun activo(ctx: Contexto, codigo: String): Repasse {
        val r = repasses.porCodigo(codigo.trim().uppercase())?.takeIf { it.estado == EstadoRepasse.ACTIVO } ?: throw Erros.repasseInexistente()
        if (ctx.utilizador.id != r.passanteId && ctx.utilizador.id != r.destinatarioId) {
            throw Erros.semPermissao("Este repasse não se destina a si.")
        }
        return r
    }

    private fun detalhar(r: Repasse) = RepasseDetalhado(
        r, vistas.utilizador(r.passanteId), vistas.utilizador(r.destinatarioId), vistas.resumo(checkNotNull(pedidos.porId(r.pedidoId))),
    )

    override fun consultar(ctx: Contexto, codigo: String) = detalhar(activo(ctx, codigo))

    override fun confirmar(ctx: Contexto, codigo: String) = transaccao.executar {
        val p = checkNotNull(pedidos.bloquear(activo(ctx, codigo).pedidoId))
        val r = activo(ctx, codigo) // relido já com o pedido bloqueado: o código é de uso único
        if (ctx.utilizador.id != r.destinatarioId) throw Erros.semPermissao("Só o destinatário pode confirmar o repasse.")
        if (p.responsavelId != r.passanteId) throw Erros.repasseInexistente()
        val novo = p.repassadoA(r.destinatarioId, relogio.instant())
        repasses.mudarEstado(r.codigo, EstadoRepasse.CONFIRMADO)
        pedidos.actualizar(novo)
        eventoRepasse(r.pedidoId, r.passanteId, r.destinatarioId, "online")
        rasto.acto(ctx, r.pedidoId, TipoActo.REPASSE_CONFIRMADO)
        notificador.pedidoAlterado(r.pedidoId)
        vistas.detalhe(novo)
    }

    private fun eventoRepasse(pedidoId: String, de: String, para: String, modo: String) = rasto.evento(
        pedidoId, TipoEvento.REPASSADO, "Repasse concluído", "${vistas.utilizador(de).nome} → ${vistas.utilizador(para).nome} ($modo)",
    )

    override fun cancelar(ctx: Contexto, codigo: String) = transaccao.executar {
        pedidos.bloquear(activo(ctx, codigo).pedidoId)
        repasses.mudarEstado(activo(ctx, codigo).codigo, EstadoRepasse.CANCELADO)
    }

    override fun comunicarOffline(ctx: Contexto, metade: MetadeOffline): RepasseOffline = transaccao.executar {
        val eu = ctx.utilizador.id
        rasto.exigirProva(ctx.prova)
        if (metade.passanteId == metade.destinatarioId || contas.porId(metade.destinatarioId) == null || contas.porId(metade.passanteId) == null) {
            throw Erros.dadosInvalidos("passanteId", "destinatarioId")
        }
        if (metade.efectuadoEm > relogio.instant() + TOLERANCIA_RELOGIO) throw Erros.dadosInvalidos("efectuadoEm")
        if (eu != metade.passanteId && eu != metade.destinatarioId) throw Erros.semPermissao("Não é parte neste repasse.")

        pedidos.bloquear(metade.pedidoId) ?: throw Erros.pedidoInexistente()
        val existente = repasses.offline(metade.pedidoId, metade.codigo)
        if (existente != null && (existente.passanteId != metade.passanteId || existente.destinatarioId != metade.destinatarioId ||
                existente.efectuadoEm != metade.efectuadoEm)
        ) throw Erros.repasseDivergente()

        val base = existente ?: RepasseOffline(
            metade.codigo, metade.pedidoId, metade.passanteId, metade.destinatarioId, metade.efectuadoEm, metade.local, null, null,
        )
        if (base.estado == EstadoRepasseOffline.APLICADO || base.estado == EstadoRepasseOffline.CONFLITO) return@executar base
        val minha = ConfirmacaoOffline(ctx.dispositivo, ctx.prova)
        repasses.gravarOffline(if (eu == metade.passanteId) base.copy(passante = minha) else base.copy(destinatario = minha))
        reconciliar(metade.pedidoId)
        checkNotNull(repasses.offline(metade.pedidoId, metade.codigo))
    }

    /**
     * Aplica, por ordem cronológica, os repasses offline que já se encaixam no estado do servidor.
     * Assim uma cadeia A → B → C fica correcta mesmo que o segundo repasse chegue primeiro.
     */
    private fun reconciliar(pedidoId: String) {
        do {
            var aplicado = false
            for (r in repasses.offlineEmEspera(pedidoId).sortedBy { it.efectuadoEm }) {
                val p = checkNotNull(pedidos.porId(pedidoId))
                val estado = r.avaliar(p, ajudas.activaDoPedido(pedidoId) != null)
                if (estado != r.estado) repasses.gravarOffline(r.copy(estado = estado))
                if (estado == EstadoRepasseOffline.APLICADO) {
                    aplicar(p, r)
                    aplicado = true
                    break
                }
                if (estado == EstadoRepasseOffline.CONFLITO && r.passanteId == p.responsavelId) {
                    rasto.evento(pedidoId, TipoEvento.REPASSADO, "Repasse offline não aplicado", "${r.codigo}: em conflito com o estado do servidor")
                }
            }
        } while (aplicado)
    }

    private fun aplicar(p: Pedido, r: RepasseOffline) {
        pedidos.actualizar(p.repassadoA(r.destinatarioId, r.efectuadoEm))
        repasses.activoDoPedido(p.id)?.let { repasses.mudarEstado(it.codigo, EstadoRepasse.CANCELADO) }
        eventoRepasse(p.id, r.passanteId, r.destinatarioId, "offline")
        rasto.acto(p.id, TipoActo.REPASSE, r.passanteId, r.passante!!.dispositivo, r.passante.prova, null)
        rasto.acto(p.id, TipoActo.REPASSE_CONFIRMADO, r.destinatarioId, r.destinatario!!.dispositivo, r.destinatario.prova, null)
        notificador.pedidoAlterado(p.id)
    }

    private companion object {
        val TOLERANCIA_RELOGIO: Duration = Duration.ofMinutes(5)
    }
}
