package ao.isptec.geskitinfo.servidor.adaptador.saida.persistencia

import ao.isptec.geskitinfo.servidor.aplicacao.porta.saida.*
import ao.isptec.geskitinfo.servidor.dominio.*
import org.springframework.dao.DuplicateKeyException
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.time.Instant

@Repository
class ContasJdbc(private val db: JdbcClient) : RepositorioContas {
    private fun ler(rs: ResultSet) = Utilizador(
        rs.getString("id"), rs.getString("email"), rs.getString("nome"), rs.getString("area_id"), rs.enumeracao("perfil"),
        rs.getString("hash_palavra_passe"), rs.getString("google_sub"), rs.getInt("falhas_login"),
        rs.instante("bloqueado_ate"), rs.instante("criado_em")!!,
    )

    override fun areas() = db.com("SELECT id, nome FROM area ORDER BY nome").lista { Area(it.getString("id"), it.getString("nome")) }
    override fun porId(id: String) = db.com("SELECT * FROM utilizador WHERE id = :id", "id" to id).primeiro(::ler)
    override fun porEmail(email: String) = db.com("SELECT * FROM utilizador WHERE email = :e", "e" to email).primeiro(::ler)
    override fun bloquearPorEmail(email: String) =
        db.com("SELECT * FROM utilizador WHERE email = :e FOR UPDATE", "e" to email).primeiro(::ler)
    override fun porGoogleSub(sub: String) = db.com("SELECT * FROM utilizador WHERE google_sub = :s", "s" to sub).primeiro(::ler)
    override fun todos() = db.com("SELECT * FROM utilizador ORDER BY nome").lista(::ler)

    override fun criar(u: Utilizador): Boolean = try {
        db.com(
            """INSERT INTO utilizador (id, email, nome, area_id, perfil, hash_palavra_passe, google_sub, criado_em)
               VALUES (:id, :email, :nome, :area, :perfil, :hash, :sub, :criado)""",
            "id" to u.id, "email" to u.email, "nome" to u.nome, "area" to u.areaId, "perfil" to u.perfil,
            "hash" to u.hashPalavraPasse, "sub" to u.googleSub, "criado" to u.criadoEm,
        ).update()
        true
    } catch (_: DuplicateKeyException) {
        false
    }

    override fun actualizar(u: Utilizador) {
        db.com(
            "UPDATE utilizador SET google_sub = :sub, falhas_login = :falhas, bloqueado_ate = :ate WHERE id = :id",
            "sub" to u.googleSub, "falhas" to u.falhasLogin, "ate" to u.bloqueadoAte, "id" to u.id,
        ).update()
    }
}

@Repository
class SessoesJdbc(private val db: JdbcClient, private val transaccao: Transaccao) : RepositorioSessoes {
    override fun criar(s: Sessao) {
        db.com(
            "INSERT INTO sessao (hash_sid, utilizador_id, dispositivo, criada_em, expira_em) VALUES (:h, :u, :d, :c, :e)",
            "h" to s.hashSid, "u" to s.utilizadorId, "d" to s.dispositivo, "c" to s.criadaEm, "e" to s.expiraEm,
        ).update()
    }

    override fun porHash(hashSid: String) = db.com("SELECT * FROM sessao WHERE hash_sid = :h", "h" to hashSid).primeiro {
        Sessao(it.getString("hash_sid"), it.getString("utilizador_id"), it.getString("dispositivo"), it.instante("criada_em")!!, it.instante("expira_em")!!)
    }

    override fun renovar(hashSid: String, expiraEm: Instant) {
        db.com("UPDATE sessao SET expira_em = :e WHERE hash_sid = :h", "e" to expiraEm, "h" to hashSid).update()
    }

    override fun apagar(hashSid: String) {
        db.com("DELETE FROM sessao WHERE hash_sid = :h", "h" to hashSid).update()
    }

    override fun apagarExpiradas(agora: Instant) {
        db.com("DELETE FROM sessao WHERE expira_em <= :a", "a" to agora).update()
    }

    override fun contarTentativaCodigo(hashSid: String, agora: Instant): Int = transaccao.executar {
        // A linha da sessão serve de fecho: tentativas simultâneas contam-se uma a uma.
        db.com("SELECT hash_sid FROM sessao WHERE hash_sid = :h FOR UPDATE", "h" to hashSid).primeiro { it.getString(1) }
        val inicio = db.com("SELECT janela_inicio FROM tentativas_codigo WHERE hash_sid = :h", "h" to hashSid).primeiro { it.instante("janela_inicio")!! }
        if (inicio == null || inicio <= agora.minusSeconds(60)) {
            db.com("MERGE INTO tentativas_codigo (hash_sid, janela_inicio, contagem) VALUES (:h, :a, 1)", "h" to hashSid, "a" to agora).update()
        } else {
            db.com("UPDATE tentativas_codigo SET contagem = contagem + 1 WHERE hash_sid = :h", "h" to hashSid).update()
        }
        checkNotNull(db.com("SELECT contagem FROM tentativas_codigo WHERE hash_sid = :h", "h" to hashSid).primeiro { it.getInt(1) })
    }
}

@Repository
class ChavesJdbc(private val db: JdbcClient) : RepositorioChaves {
    override fun criar(c: ChavePublica) {
        db.com(
            "INSERT INTO chave_publica (id, utilizador_id, chave, dispositivo, criada_em) VALUES (:id, :u, :c, :d, :em)",
            "id" to c.id, "u" to c.utilizadorId, "c" to c.chave, "d" to c.dispositivo, "em" to c.criadaEm,
        ).update()
    }

    override fun porId(id: String) = db.com("SELECT * FROM chave_publica WHERE id = :id", "id" to id).primeiro {
        ChavePublica(it.getString("id"), it.getString("utilizador_id"), it.getString("chave"), it.getString("dispositivo"), it.instante("criada_em")!!, it.instante("revogada_em"))
    }

    override fun revogar(id: String, agora: Instant) {
        db.com("UPDATE chave_publica SET revogada_em = :a WHERE id = :id AND revogada_em IS NULL", "a" to agora, "id" to id).update()
    }
}
