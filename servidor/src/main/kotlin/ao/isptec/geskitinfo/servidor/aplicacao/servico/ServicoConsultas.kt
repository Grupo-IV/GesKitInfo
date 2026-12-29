package ao.isptec.geskitinfo.servidor.aplicacao.servico

import ao.isptec.geskitinfo.servidor.aplicacao.porta.entrada.*
import ao.isptec.geskitinfo.servidor.aplicacao.porta.saida.*
import ao.isptec.geskitinfo.servidor.dominio.*

/** F6 (lista), F7 (detalhe e rastreio), F4 (lembretes) e auditoria dos actos. */
class ServicoConsultas(
    private val pedidos: RepositorioPedidos,
    private val ajudas: RepositorioAjudas,
    private val locais: RepositorioLocais,
    private val chaves: RepositorioChaves,
    private val verificador: VerificadorAssinatura,
    private val vistas: Vistas,
    private val politica: Politica,
) : ConsultarPedidos, ConsultarLembretes {

    override fun meus(ctx: Contexto) = pedidos.doUtilizador(ctx.utilizador.id).map(vistas::resumo)

    override fun registadosPorMim(ctx: Contexto): List<PedidoResumido> {
        politica.exigirQuemEmpresta(ctx)
        return pedidos.registadosPor(ctx.utilizador.id).map(vistas::resumo)
    }

    override fun detalhe(ctx: Contexto, pedidoId: String): PedidoDetalhado {
        val p = pedidos.porId(pedidoId) ?: throw Erros.pedidoInexistente()
        val eu = ctx.utilizador
        val pode = eu.perfil in politica.perfisQueEmprestam ||
            pedidos.doUtilizador(eu.id).any { it.id == pedidoId } ||
            ajudas.doAjudador(eu.id).any { it.pedidoId == pedidoId && it.estado.activa }
        if (!pode) throw Erros.semPermissao("Não é parte neste pedido.")
        return vistas.detalhe(p)
    }

    override fun actos(ctx: Contexto, pedidoId: String): List<ActoVerificado> {
        politica.exigirQuemEmpresta(ctx)
        if (pedidos.porId(pedidoId) == null) throw Erros.pedidoInexistente()
        var anterior = ""
        var integro = true
        return pedidos.actos(pedidoId).mapIndexed { i, a ->
            integro = integro && a.ordem == i + 1 && a.hashAnterior == anterior && a.hash == a.calcularHash()
            anterior = a.hash
            val assinatura = a.prova?.let { p ->
                chaves.porId(p.chaveId)?.let { it.utilizadorId == a.utilizadorId && verificador.confere(it.chave, p.mensagem, p.assinatura) } ?: false
            }
            ActoVerificado(a, vistas.utilizador(a.utilizadorId), integro, assinatura)
        }
    }

    /** Num local do ISPTEC lembra todos os pedidos por devolver; fora dele, só os atrasados. */
    override fun lembretes(ctx: Contexto, posicao: Posicao): Lembretes {
        val local = locais.todos().firstOrNull { it.contem(posicao) }
        val lista = pedidos.porResponsavel(ctx.utilizador.id).filter { it.estado.activo }.map(vistas::resumo)
            .filter { it.atrasado || local != null }
            .sortedBy { it.pedido.dataDevolucao }
            .map { r ->
                val itens = r.equipamentos.joinToString { it.nome }
                when {
                    r.atrasado -> Lembrete(r, "Devolução em atraso", "O prazo terminou. Devolva ao DTI: $itens.")
                    local?.tipo == TipoLocal.DTI -> Lembrete(r, "Está no DTI", "Aproveite para devolver: $itens.")
                    else -> Lembrete(r, "Equipamentos por devolver", "Tem consigo: $itens.")
                }
            }
        return Lembretes(local, lista)
    }
}
