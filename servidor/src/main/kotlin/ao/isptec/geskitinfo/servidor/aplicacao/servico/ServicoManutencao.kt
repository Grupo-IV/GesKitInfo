package ao.isptec.geskitinfo.servidor.aplicacao.servico

import ao.isptec.geskitinfo.servidor.aplicacao.porta.entrada.*
import ao.isptec.geskitinfo.servidor.aplicacao.porta.saida.*
import ao.isptec.geskitinfo.servidor.dominio.*
import java.time.Clock
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val DATA_LEGIVEL = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm").withZone(ZoneId.of("Africa/Luanda"))

/** Temporizadores do servidor: códigos caducados, avisos de atraso e limpeza. */
class ServicoManutencao(
    private val pedidos: RepositorioPedidos,
    private val equipamentos: RepositorioEquipamentos,
    private val sessoes: RepositorioSessoes,
    private val idempotencia: RepositorioIdempotencia,
    private val correio: Correio,
    private val notificador: NotificadorPedidos,
    private val transaccao: Transaccao,
    private val rasto: Rasto,
    private val vistas: Vistas,
    private val politica: Politica,
    private val relogio: Clock,
) : ManterPedidos {

    /** Pedidos por levantar há mais de 15 min: EXPIRADO, e os equipamentos ficam livres. */
    override fun expirarCodigos(): Int = pedidos.codigosCaducados(relogio.instant()).count { id ->
        transaccao.executar {
            val p = pedidos.bloquear(id)
            // Pode ter sido levantado entre a consulta e o bloqueio.
            if (p == null || p.estado != EstadoPedido.AGUARDA_LEVANTAMENTO) return@executar false
            pedidos.actualizar(p.caducado())
            equipamentos.mudarEstado(p.itens, EstadoEquipamento.DISPONIVEL)
            rasto.evento(id, TipoEvento.EXPIRADO, "Pedido expirado", "O código não foi usado a tempo")
            notificador.pedidoAlterado(id)
            true
        }
    }

    /** F4: enquanto durar o atraso, avisa periodicamente o responsável e o DTI. */
    override fun avisarAtrasos(): Int {
        val agora = relogio.instant()
        val atrasados = pedidos.atrasadosSemAvisoDesde(agora, agora - politica.intervaloAvisoAtraso)
        atrasados.forEach { p ->
            val responsavel = vistas.utilizador(checkNotNull(p.responsavelId))
            correio.enviar(
                listOf(responsavel.email, politica.emailDti).filter(String::isNotBlank),
                "Devolução em atraso: pedido ${p.id}",
                """
                O prazo de devolução do pedido ${p.id} terminou em ${DATA_LEGIVEL.format(p.dataDevolucao)}.

                Responsável: ${responsavel.nome} (${responsavel.email}, ${responsavel.areaId})
                Técnico que registou: ${vistas.utilizador(p.tecnicoId).nome}
                Equipamentos: ${vistas.itens(p).joinToString { "${it.codigo} ${it.nome}" }}
                """.trimIndent(),
            )
            pedidos.marcarAvisoAtraso(p.id, agora)
        }
        return atrasados.size
    }

    override fun limparDadosTemporarios() {
        val agora = relogio.instant()
        sessoes.apagarExpiradas(agora)
        idempotencia.apagarExpiradas(agora)
    }
}
