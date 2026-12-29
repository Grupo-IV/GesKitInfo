package ao.isptec.geskitinfo.servidor.adaptador.saida.persistencia

import ao.isptec.geskitinfo.servidor.aplicacao.porta.saida.RepositorioPedidos
import ao.isptec.geskitinfo.servidor.dominio.*
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.time.Instant

@Repository
class PedidosJdbc(private val db: JdbcClient) : RepositorioPedidos {
    private fun ler(rs: ResultSet) = Pedido(
        id = rs.getString("id"),
        tecnicoId = rs.getString("tecnico_id"),
        solicitanteId = rs.getString("solicitante_id"),
        responsavelId = rs.getString("responsavel_id"),
        responsavelDesde = rs.instante("responsavel_desde"),
        estado = rs.enumeracao("estado"),
        versao = rs.getInt("versao"),
        codigo = rs.getString("codigo"),
        hashQrToken = rs.getString("hash_qr_token"),
        criadoEm = rs.instante("criado_em")!!,
        expiraEm = rs.instante("expira_em")!!,
        dataDevolucao = rs.instante("data_devolucao")!!,
        localId = rs.getString("local_id"),
        nomeProprio = rs.getBoolean("nome_proprio"),
        recebidoPorId = rs.getString("recebido_por_id"),
        devolvidoEm = rs.instante("devolvido_em"),
        ultimoAvisoAtraso = rs.instante("ultimo_aviso_atraso"),
        itens = emptyList(),
    )

    private fun pedidos(condicao: String, vararg parametros: Pair<String, Any?>): List<Pedido> =
        db.com("SELECT * FROM pedido p WHERE $condicao", *parametros).lista(::ler).map { p ->
            p.copy(itens = db.com("SELECT equipamento_id FROM item_pedido WHERE pedido_id = :p ORDER BY ordem", "p" to p.id).lista { it.getString(1) })
        }

    override fun proximoId(): String =
        "p-" + checkNotNull(db.com("SELECT NEXT VALUE FOR pedido_seq").primeiro { it.getLong(1) }).toString().padStart(4, '0')

    override fun criar(p: Pedido) {
        db.com(
            """INSERT INTO pedido (id, tecnico_id, estado, versao, codigo, codigo_activo, hash_qr_token, criado_em, expira_em,
                                   data_devolucao, local_id, nome_proprio)
               VALUES (:id, :tecnico, :estado, :versao, :codigo, :codigo, :qr, :criado, :expira, :devolucao, :local, FALSE)""",
            "id" to p.id, "tecnico" to p.tecnicoId, "estado" to p.estado, "versao" to p.versao, "codigo" to p.codigo, "qr" to p.hashQrToken,
            "criado" to p.criadoEm, "expira" to p.expiraEm, "devolucao" to p.dataDevolucao, "local" to p.localId,
        ).update()
        gravarItens(p)
    }

    private fun gravarItens(p: Pedido) = p.itens.forEachIndexed { i, e ->
        db.com("INSERT INTO item_pedido (pedido_id, equipamento_id, ordem) VALUES (:p, :e, :o)", "p" to p.id, "e" to e, "o" to i).update()
    }

    override fun actualizar(p: Pedido) {
        db.com(
            """UPDATE pedido SET solicitante_id = :solicitante, responsavel_id = :responsavel, responsavel_desde = :desde, estado = :estado,
                      versao = :versao, codigo_activo = :activo, nome_proprio = :proprio, recebido_por_id = :recebido, devolvido_em = :devolvido
               WHERE id = :id""",
            "solicitante" to p.solicitanteId, "responsavel" to p.responsavelId, "desde" to p.responsavelDesde, "estado" to p.estado,
            "versao" to p.versao, "activo" to p.codigo.takeIf { p.estado.activo }, "proprio" to p.nomeProprio,
            "recebido" to p.recebidoPorId, "devolvido" to p.devolvidoEm, "id" to p.id,
        ).update()
        if (p.estado == EstadoPedido.AGUARDA_LEVANTAMENTO) {
            db.com("DELETE FROM item_pedido WHERE pedido_id = :p", "p" to p.id).update()
            gravarItens(p)
        }
        p.responsavelId?.let {
            db.com("MERGE INTO pedido_responsavel (pedido_id, utilizador_id) VALUES (:p, :u)", "p" to p.id, "u" to it).update()
        }
    }

    override fun porId(id: String) = pedidos("id = :id", "id" to id).firstOrNull()
    override fun bloquear(id: String) = pedidos("id = :id FOR UPDATE", "id" to id).firstOrNull()
    override fun porCodigo(codigo: String) =
        pedidos("codigo = :c ORDER BY (codigo_activo IS NULL), criado_em DESC LIMIT 1", "c" to codigo).firstOrNull()
    override fun porHashQrToken(hash: String) = pedidos("hash_qr_token = :h", "h" to hash).firstOrNull()
    override fun codigoEmUso(codigo: String) =
        db.com("SELECT 1 FROM pedido WHERE codigo_activo = :c", "c" to codigo).primeiro { it.getInt(1) } != null

    override fun doUtilizador(utilizadorId: String) = pedidos(
        "EXISTS (SELECT 1 FROM pedido_responsavel r WHERE r.pedido_id = p.id AND r.utilizador_id = :u) ORDER BY criado_em DESC", "u" to utilizadorId,
    )
    override fun registadosPor(tecnicoId: String) = pedidos("tecnico_id = :t ORDER BY criado_em DESC", "t" to tecnicoId)
    override fun porResponsavel(utilizadorId: String) = pedidos("responsavel_id = :u", "u" to utilizadorId)

    override fun codigosCaducados(agora: Instant) =
        db.com("SELECT id FROM pedido WHERE estado = 'AGUARDA_LEVANTAMENTO' AND expira_em <= :a", "a" to agora).lista { it.getString(1) }

    override fun atrasadosSemAvisoDesde(agora: Instant, avisadosAntesDe: Instant) = pedidos(
        """estado IN ('PENDENTE', 'REPASSADO') AND data_devolucao < :agora
           AND (ultimo_aviso_atraso IS NULL OR ultimo_aviso_atraso <= :antes)""",
        "agora" to agora, "antes" to avisadosAntesDe,
    )

    override fun marcarAvisoAtraso(id: String, agora: Instant) {
        db.com("UPDATE pedido SET ultimo_aviso_atraso = :a WHERE id = :id", "a" to agora, "id" to id).update()
    }

    override fun registarLeitura(pedidoId: String, utilizadorId: String) {
        db.com("MERGE INTO leitura_codigo (pedido_id, utilizador_id) VALUES (:p, :u)", "p" to pedidoId, "u" to utilizadorId).update()
    }

    override fun leuCodigo(pedidoId: String, utilizadorId: String) =
        db.com("SELECT 1 FROM leitura_codigo WHERE pedido_id = :p AND utilizador_id = :u", "p" to pedidoId, "u" to utilizadorId).primeiro { it.getInt(1) } != null

    override fun acrescentarEvento(e: Evento) {
        db.com(
            "INSERT INTO evento (pedido_id, tipo, titulo, descricao, data_hora) VALUES (:p, :t, :titulo, :d, :em)",
            "p" to e.pedidoId, "t" to e.tipo, "titulo" to e.titulo, "d" to e.descricao, "em" to e.dataHora,
        ).update()
    }

    override fun eventos(pedidoId: String) = db.com("SELECT * FROM evento WHERE pedido_id = :p ORDER BY seq", "p" to pedidoId).lista {
        Evento(it.getString("pedido_id"), it.enumeracao("tipo"), it.getString("titulo"), it.getString("descricao"), it.instante("data_hora")!!)
    }

    override fun acrescentarProblema(r: RelatoProblema) {
        db.com(
            """INSERT INTO relato_problema (id, pedido_id, equipamento_id, autor_id, tipo, descricao, data_hora)
               VALUES (:id, :p, :e, :a, :t, :d, :em)""",
            "id" to r.id, "p" to r.pedidoId, "e" to r.equipamentoId, "a" to r.autorId, "t" to r.tipo, "d" to r.descricao, "em" to r.dataHora,
        ).update()
    }

    override fun problemas(pedidoId: String) =
        db.com("SELECT * FROM relato_problema WHERE pedido_id = :p ORDER BY data_hora", "p" to pedidoId).lista {
            RelatoProblema(
                it.getString("id"), it.getString("pedido_id"), it.getString("equipamento_id"), it.getString("autor_id"),
                it.enumeracao("tipo"), it.getString("descricao"), it.instante("data_hora")!!,
            )
        }

    override fun acrescentarActo(a: ActoResponsabilidade) {
        db.com(
            """INSERT INTO acto_responsabilidade (pedido_id, ordem, utilizador_id, tipo, data_hora, dispositivo, lat, lng,
                                                  chave_id, mensagem, assinatura, hash_anterior, hash)
               VALUES (:p, :o, :u, :t, :em, :d, :lat, :lng, :chave, :mensagem, :assinatura, :anterior, :hash)""",
            "p" to a.pedidoId, "o" to a.ordem, "u" to a.utilizadorId, "t" to a.tipo, "em" to a.dataHora, "d" to a.dispositivo,
            "lat" to a.lat, "lng" to a.lng, "chave" to a.prova?.chaveId, "mensagem" to a.prova?.mensagem,
            "assinatura" to a.prova?.assinatura, "anterior" to a.hashAnterior, "hash" to a.hash,
        ).update()
    }

    override fun actos(pedidoId: String) =
        db.com("SELECT * FROM acto_responsabilidade WHERE pedido_id = :p ORDER BY ordem", "p" to pedidoId).lista {
            ActoResponsabilidade(
                it.getString("pedido_id"), it.getInt("ordem"), it.getString("utilizador_id"), it.enumeracao("tipo"),
                it.instante("data_hora")!!, it.getString("dispositivo"), it.getObject("lat") as Double?, it.getObject("lng") as Double?,
                lerProva(it, ""), it.getString("hash_anterior"), it.getString("hash"),
            )
        }
}

/** Prova guardada nas colunas {prefixo}chave_id, {prefixo}mensagem e {prefixo}assinatura. */
internal fun lerProva(rs: ResultSet, prefixo: String): ProvaAssinatura? = rs.getString("${prefixo}chave_id")?.let {
    ProvaAssinatura(it, rs.getString("${prefixo}mensagem"), rs.getString("${prefixo}assinatura"))
}
