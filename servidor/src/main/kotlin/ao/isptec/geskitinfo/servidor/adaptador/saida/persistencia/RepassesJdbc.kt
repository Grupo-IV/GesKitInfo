package ao.isptec.geskitinfo.servidor.adaptador.saida.persistencia

import ao.isptec.geskitinfo.servidor.aplicacao.porta.saida.*
import ao.isptec.geskitinfo.servidor.dominio.*
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.sql.ResultSet

@Repository
class RepassesJdbc(private val db: JdbcClient) : RepositorioRepasses {
    private fun ler(rs: ResultSet) = Repasse(
        rs.getString("codigo"), rs.getString("pedido_id"), rs.getString("passante_id"), rs.getString("destinatario_id"),
        rs.getString("local_descricao"), rs.instante("criado_em")!!, rs.enumeracao("estado"),
    )

    override fun criar(r: Repasse) {
        db.com(
            """INSERT INTO repasse (codigo, pedido_id, passante_id, destinatario_id, local_descricao, criado_em, estado)
               VALUES (:c, :p, :de, :para, :l, :em, :e)""",
            "c" to r.codigo, "p" to r.pedidoId, "de" to r.passanteId, "para" to r.destinatarioId, "l" to r.local, "em" to r.criadoEm, "e" to r.estado,
        ).update()
    }

    override fun porCodigo(codigo: String) = db.com("SELECT * FROM repasse WHERE codigo = :c", "c" to codigo).primeiro(::ler)
    override fun activoDoPedido(pedidoId: String) =
        db.com("SELECT * FROM repasse WHERE pedido_id = :p AND estado = 'ACTIVO'", "p" to pedidoId).primeiro(::ler)

    override fun mudarEstado(codigo: String, estado: EstadoRepasse) {
        db.com("UPDATE repasse SET estado = :e WHERE codigo = :c", "e" to estado, "c" to codigo).update()
    }

    private fun lerOffline(rs: ResultSet): RepasseOffline {
        fun confirmacao(parte: String) = rs.getString("${parte}_dispositivo")?.let { ConfirmacaoOffline(it, lerProva(rs, "${parte}_")) }
        return RepasseOffline(
            rs.getString("codigo"), rs.getString("pedido_id"), rs.getString("passante_id"), rs.getString("destinatario_id"),
            rs.instante("efectuado_em")!!, rs.getString("local_descricao"), confirmacao("passante"), confirmacao("destinatario"), rs.enumeracao("estado"),
        )
    }

    override fun offline(pedidoId: String, codigo: String) =
        db.com("SELECT * FROM repasse_offline WHERE pedido_id = :p AND codigo = :c", "p" to pedidoId, "c" to codigo).primeiro(::lerOffline)

    override fun offlineEmEspera(pedidoId: String) = db.com(
        "SELECT * FROM repasse_offline WHERE pedido_id = :p AND estado IN ('AGUARDA_OUTRA_PARTE', 'AGUARDA_ORDEM')", "p" to pedidoId,
    ).lista(::lerOffline)

    override fun gravarOffline(r: RepasseOffline) {
        db.com(
            """MERGE INTO repasse_offline (pedido_id, codigo, passante_id, destinatario_id, efectuado_em, local_descricao,
                   passante_dispositivo, passante_chave_id, passante_mensagem, passante_assinatura,
                   destinatario_dispositivo, destinatario_chave_id, destinatario_mensagem, destinatario_assinatura, estado)
               VALUES (:p, :c, :de, :para, :em, :l, :pd, :pc, :pm, :pa, :dd, :dc, :dm, :da, :e)""",
            "p" to r.pedidoId, "c" to r.codigo, "de" to r.passanteId, "para" to r.destinatarioId, "em" to r.efectuadoEm, "l" to r.local,
            "pd" to r.passante?.dispositivo, "pc" to r.passante?.prova?.chaveId, "pm" to r.passante?.prova?.mensagem, "pa" to r.passante?.prova?.assinatura,
            "dd" to r.destinatario?.dispositivo, "dc" to r.destinatario?.prova?.chaveId, "dm" to r.destinatario?.prova?.mensagem,
            "da" to r.destinatario?.prova?.assinatura, "e" to r.estado,
        ).update()
    }
}

@Repository
class AjudasJdbc(private val db: JdbcClient) : RepositorioAjudas {
    private fun ler(rs: ResultSet) = Ajuda(
        rs.getString("id"), rs.getString("pedido_id"), rs.getString("solicitante_id"), rs.getString("ajudador_id"),
        rs.enumeracao("estado"), rs.instante("criada_em")!!,
    )

    override fun criar(a: Ajuda) {
        db.com(
            "INSERT INTO ajuda (id, pedido_id, solicitante_id, ajudador_id, estado, criada_em) VALUES (:id, :p, :s, :a, :e, :em)",
            "id" to a.id, "p" to a.pedidoId, "s" to a.solicitanteId, "a" to a.ajudadorId, "e" to a.estado, "em" to a.criadaEm,
        ).update()
    }

    override fun actualizar(a: Ajuda) {
        db.com("UPDATE ajuda SET estado = :e WHERE id = :id", "e" to a.estado, "id" to a.id).update()
    }

    override fun porId(id: String) = db.com("SELECT * FROM ajuda WHERE id = :id", "id" to id).primeiro(::ler)
    override fun ultimaDoPedido(pedidoId: String) =
        db.com("SELECT * FROM ajuda WHERE pedido_id = :p ORDER BY criada_em DESC LIMIT 1", "p" to pedidoId).primeiro(::ler)
    override fun activaDoPedido(pedidoId: String) =
        db.com("SELECT * FROM ajuda WHERE pedido_id = :p AND estado IN ('PENDENTE', 'ACEITE')", "p" to pedidoId).primeiro(::ler)
    override fun doAjudador(utilizadorId: String) =
        db.com("SELECT * FROM ajuda WHERE ajudador_id = :u ORDER BY criada_em DESC", "u" to utilizadorId).lista(::ler)
}
