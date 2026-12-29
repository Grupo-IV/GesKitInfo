package ao.isptec.geskitinfo.servidor.adaptador.saida.persistencia

import ao.isptec.geskitinfo.servidor.aplicacao.porta.saida.*
import ao.isptec.geskitinfo.servidor.dominio.*
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.sql.ResultSet

@Repository
class EquipamentosJdbc(private val db: JdbcClient) : RepositorioEquipamentos {
    private fun ler(rs: ResultSet) = Equipamento(
        rs.getString("id"), rs.getString("codigo"), rs.getString("nome"), rs.getString("tipo"), rs.getString("categoria"),
        rs.getString("descricao"), rs.getString("numero_serie"), rs.enumeracao("estado"),
    )

    override fun porCodigo(codigo: String) = db.com("SELECT * FROM equipamento WHERE codigo = :c", "c" to codigo).primeiro(::ler)

    override fun porIds(ids: Collection<String>) =
        if (ids.isEmpty()) emptyList() else db.com("SELECT * FROM equipamento WHERE id IN (:ids)", "ids" to ids).lista(::ler)

    override fun bloquear(ids: Collection<String>) = ids.sorted().mapNotNull {
        db.com("SELECT * FROM equipamento WHERE id = :id FOR UPDATE", "id" to it).primeiro(::ler)
    }

    override fun mudarEstado(ids: Collection<String>, estado: EstadoEquipamento) {
        if (ids.isEmpty()) return
        db.com("UPDATE equipamento SET estado = :e WHERE id IN (:ids)", "e" to estado, "ids" to ids).update()
    }
}

@Repository
class LocaisJdbc(private val db: JdbcClient, private val transaccao: Transaccao) : RepositorioLocais {
    private fun ler(rs: ResultSet) = Local(
        rs.getString("id"), rs.getString("nome"), rs.enumeracao("tipo"),
        rs.getObject("lat") as Double?, rs.getObject("lng") as Double?, rs.getObject("raio") as Int?,
        emptyList(), rs.getString("criado_por"),
    )

    private fun comSsids(locais: List<Local>): List<Local> {
        val ssids = db.com("SELECT local_id, ssid FROM local_ssid ORDER BY ssid").lista { it.getString(1) to it.getString(2) }.groupBy({ it.first }, { it.second })
        return locais.map { it.copy(ssids = ssids[it.id].orEmpty()) }
    }

    override fun todos(tipo: TipoLocal?) = comSsids(
        db.com("SELECT * FROM local_registado WHERE :t IS NULL OR tipo = :t ORDER BY tipo, nome", "t" to tipo).lista(::ler),
    )

    override fun porId(id: String) = comSsids(db.com("SELECT * FROM local_registado WHERE id = :id", "id" to id).lista(::ler)).firstOrNull()

    override fun gravar(l: Local) = transaccao.executar {
        db.com(
            "MERGE INTO local_registado (id, nome, tipo, lat, lng, raio, criado_por) VALUES (:id, :n, :t, :lat, :lng, :r, :c)",
            "id" to l.id, "n" to l.nome, "t" to l.tipo, "lat" to l.lat, "lng" to l.lng, "r" to l.raio, "c" to l.criadoPor,
        ).update()
        db.com("DELETE FROM local_ssid WHERE local_id = :id", "id" to l.id).update()
        l.ssids.forEach { db.com("INSERT INTO local_ssid (local_id, ssid) VALUES (:id, :s)", "id" to l.id, "s" to it).update() }
    }

    override fun apagar(id: String) {
        db.com("DELETE FROM local_registado WHERE id = :id", "id" to id).update()
    }
}
