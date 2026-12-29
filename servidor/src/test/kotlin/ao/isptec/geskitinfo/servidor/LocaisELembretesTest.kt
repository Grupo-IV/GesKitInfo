package ao.isptec.geskitinfo.servidor

import org.junit.jupiter.api.Test
import java.time.Duration
import kotlin.test.*

/** F8 e F4. */
class LocaisELembretesTest : TesteHttp() {
    @Test
    fun `F8 ciclo completo de um local`() {
        val (t, ana) = manuel() to ana()
        val sala = mapOf("nome" to "Sala 12", "lat" to -8.9190, "lng" to 13.2040, "raio" to 20)
        chamar("POST", "/locais", ana, sala).exigir(403, "PERFIL")
        val id = chamar("POST", "/locais", t, sala).exigir(201).dados["id"].asString()
        assertTrue(chamar("GET", "/locais", ana).exigir(200).dados.any { it["id"].asString() == id })
        val alterado = chamar("PUT", "/locais/$id", t, mapOf("nome" to "Sala 13", "ssids" to listOf("SALA-13", "BLE-13"))).exigir(200).dados
        assertEquals(alterado, chamar("GET", "/locais/$id", ana).dados)
        chamar("DELETE", "/locais/$id", t).exigir(204)
        chamar("GET", "/locais/$id", ana).exigir(404, "LOCAL_INEXISTENTE")
    }

    @Test
    fun `M7 devolve o DTI, que nao pode ser eliminado`() {
        val t = manuel()
        val dti = chamar("GET", "/locais?tipo=DTI", t).exigir(200).dados
        assertEquals(1, dti.size())
        assertEquals("ISPTEC-DTI", dti[0]["ssids"][0].asString())
        chamar("DELETE", "/locais/${dti[0]["id"].asString()}", t).exigir(409, "LOCAL_PROTEGIDO")
        chamar("POST", "/locais", t, mapOf("nome" to "Mau", "lat" to 95.0, "lng" to 1.0)).exigir(400, "DADOS_INVALIDOS")
        chamar("POST", "/locais", t, mapOf("nome" to "Vazio")).exigir(400, "DADOS_INVALIDOS")
    }

    private fun niveis(sid: String, consulta: String) = chamar("GET", "/lembretes?$consulta", sid).exigir(200).dados["lembretes"].values().map { it["nivel"].asString() }

    @Test
    fun `F4 lembra dentro do ISPTEC e, fora dele, so os atrasados`() {
        val ana = ana()
        pedidoLevantado(manuel(), ana)
        assertEquals(listOf("INFO"), niveis(ana, CONSULTA_DTI))
        assertEquals(listOf("INFO"), niveis(ana, "ssids=ISPTEC-EST-01"))
        assertEquals(emptyList(), niveis(ana, CONSULTA_LONGE))
        relogio.avancar(Duration.ofHours(4)); niveis(ana, "")
        relogio.avancar(Duration.ofHours(4) + Duration.ofMinutes(1))
        assertEquals(listOf("ATRASADA"), niveis(ana, CONSULTA_LONGE))
    }

    @Test
    fun `F4 avisa o responsavel e o DTI uma vez por periodo enquanto durar o atraso`() {
        pedidoLevantado(manuel(), ana())
        assertEquals(0, manutencao.avisarAtrasos())
        relogio.avancar(Duration.ofHours(9))
        assertEquals(1, manutencao.avisarAtrasos())
        assertEquals(0, manutencao.avisarAtrasos())
        relogio.avancar(Duration.ofHours(24))
        assertEquals(1, manutencao.avisarAtrasos())
        assertEquals(listOf("ana.ramos@isptec.co.ao", "dti@isptec.co.ao"), correio.enviados[0].para)
        assertTrue("EQ-0412" in correio.enviados[0].texto)
        assertTrue("16/12/2026 às 18:17" in correio.enviados[0].texto)
    }
}
