package ao.isptec.geskitinfo.servidor

import org.junit.jupiter.api.Test
import java.time.Duration
import kotlin.test.*

/** F5 e roteamento de retransmissão. */
class RepasseEAjudaTest : TesteHttp() {
    private fun detalhe(sid: String, id: String) = chamar("GET", "/pedidos/$id", sid).exigir(200).dados
    private fun repassar(sid: String, id: String, para: String, versao: Int = 2) =
        chamar("POST", "/pedidos/$id/repasses", sid, mapOf("destinatarioId" to para, "versao" to versao, "local" to "Sala dos Professores"))

    @Test
    fun `repasse online muda o responsavel, fica no historico de ambos e acaba ARQUIVADO`() {
        val (t, ana, carlos) = Triple(manuel(), ana(), carlos())
        val p = pedidoLevantado(t, ana)
        repassar(carlos, p.id, "u-mariana").exigir(403, "SEM_PERMISSAO")
        repassar(ana, p.id, "u-ana").exigir(400, "DADOS_INVALIDOS")
        val codigo = repassar(ana, p.id, "u-carlos").exigir(201).dados["codigo"].asString()

        chamar("GET", "/repasses/$codigo", mariana()).exigir(403, "SEM_PERMISSAO")
        chamar("POST", "/repasses/$codigo/confirmacao", ana).exigir(403, "SEM_PERMISSAO")
        assertEquals("Ana Ramos", chamar("GET", "/repasses/$codigo", carlos).exigir(200).dados["passante"]["nome"].asString())
        assertEquals("REPASSADO", chamar("POST", "/repasses/$codigo/confirmacao", carlos).exigir(200).dados["estado"].asString())
        chamar("POST", "/repasses/$codigo/confirmacao", carlos).exigir(404, "REPASSE_INEXISTENTE")

        for (s in listOf(ana, carlos)) assertEquals(p.id, chamar("GET", "/pedidos", s).dados[0]["pedidoId"].asString())
        val fim = chamar("POST", "/pedidos/${p.id}/devolucao", t, mapOf("versao" to 3, "localizacao" to NO_DTI)).exigir(200).dados
        assertEquals("ARQUIVADO", fim["estado"].asString())
    }

    @Test
    fun `repasse cancelado por qualquer das partes, e um codigo novo substitui o anterior`() {
        val (ana, carlos) = ana() to carlos()
        val p = pedidoLevantado(manuel(), ana)
        val a = repassar(ana, p.id, "u-carlos").dados["codigo"].asString()
        val b = repassar(ana, p.id, "u-carlos").dados["codigo"].asString()
        chamar("GET", "/repasses/$a", carlos).exigir(404, "REPASSE_INEXISTENTE")
        chamar("DELETE", "/repasses/$b", carlos).exigir(204)
        chamar("POST", "/repasses/$b/confirmacao", carlos).exigir(404, "REPASSE_INEXISTENTE")
        assertEquals("PENDENTE", detalhe(ana, p.id)["estado"].asString())
    }

    private fun offline(sid: String, id: String, codigo: String, de: String, para: String, minutos: Long) = chamar(
        "POST", "/repasses/offline", sid,
        mapOf(
            "pedidoId" to id, "codigo" to codigo, "passanteId" to de, "destinatarioId" to para,
            "efectuadoEm" to RelogioDeTeste.INICIO.plus(Duration.ofMinutes(minutos)).toString(), "local" to "Biblioteca",
        ),
    )

    @Test
    fun `repasse offline so se aplica com a confirmacao das duas partes`() {
        val (ana, carlos) = ana() to carlos()
        val p = pedidoLevantado(manuel(), ana)
        relogio.avancar(Duration.ofHours(1))
        assertEquals("AGUARDA_OUTRA_PARTE", offline(ana, p.id, "W1", "u-ana", "u-carlos", 10).exigir(200).dados["estado"].asString())
        assertEquals("PENDENTE", detalhe(ana, p.id)["estado"].asString())
        offline(mariana(), p.id, "W1", "u-ana", "u-carlos", 10).exigir(403, "SEM_PERMISSAO")
        offline(carlos, p.id, "W1", "u-ana", "u-carlos", 11).exigir(409, "REPASSE_DIVERGENTE")
        assertEquals("APLICADO", offline(carlos, p.id, "W1", "u-ana", "u-carlos", 10).exigir(200).dados["estado"].asString())
        assertEquals("Carlos Silva", detalhe(ana, p.id)["responsavel"]["nome"].asString())
    }

    @Test
    fun `cadeia offline chega por ordem trocada e fica correcta`() {
        val (ana, carlos, mariana) = Triple(ana(), carlos(), mariana())
        val p = pedidoLevantado(manuel(), ana)
        relogio.avancar(Duration.ofHours(1))
        offline(carlos, p.id, "W2", "u-carlos", "u-mariana", 20)
        assertEquals("AGUARDA_ORDEM", offline(mariana, p.id, "W2", "u-carlos", "u-mariana", 20).exigir(200).dados["estado"].asString())
        offline(carlos, p.id, "W1", "u-ana", "u-carlos", 10)
        offline(ana, p.id, "W1", "u-ana", "u-carlos", 10).exigir(200)
        assertEquals("Mariana Lopes", detalhe(ana, p.id)["responsavel"]["nome"].asString())
        assertEquals("APLICADO", offline(mariana, p.id, "W2", "u-carlos", "u-mariana", 20).dados["estado"].asString())
    }

    @Test
    fun `repasse offline anterior ao estado do servidor e um conflito`() {
        val (t, ana, carlos) = Triple(manuel(), ana(), carlos())
        val p = pedidoLevantado(t, ana)
        relogio.avancar(Duration.ofHours(1))
        chamar("POST", "/pedidos/${p.id}/devolucao", t, mapOf("versao" to 2, "localizacao" to NO_DTI)).exigir(200)
        offline(ana, p.id, "W1", "u-ana", "u-carlos", 10)
        assertEquals("CONFLITO", offline(carlos, p.id, "W1", "u-ana", "u-carlos", 10).exigir(200).dados["estado"].asString())
        assertEquals("DEVOLVIDO", detalhe(ana, p.id)["estado"].asString())
    }

    private fun pedirAjuda(sid: String, id: String, a: String) = chamar("POST", "/pedidos/$id/ajudas", sid, mapOf("ajudadorId" to a))

    @Test
    fun `Ajudador entrega ao DTI e a responsabilidade continua do solicitante`() {
        val (t, ana, carlos) = Triple(manuel(), ana(), carlos())
        val p = pedidoLevantado(t, ana)
        val ajuda = pedirAjuda(ana, p.id, "u-carlos").exigir(201).dados["id"].asString()
        pedirAjuda(ana, p.id, "u-mariana").exigir(409, "AJUDA_ACTIVA")
        repassar(ana, p.id, "u-mariana").exigir(409, "AJUDA_ACTIVA")
        assertTrue(chamar("GET", "/ajudas", carlos).dados[0]["codigo"].isNull)
        chamar("POST", "/ajudas/$ajuda/aceitacao", ana).exigir(403, "SEM_PERMISSAO")
        chamar("POST", "/ajudas/$ajuda/aceitacao", carlos).exigir(200)
        assertEquals(p.codigo, chamar("GET", "/ajudas", carlos).dados[0]["codigo"].asString())
        pedirAjuda(carlos, p.id, "u-mariana").exigir(403, "SEM_PERMISSAO")
        assertEquals("Ana Ramos", detalhe(carlos, p.id)["responsavel"]["nome"].asString())

        val fim = chamar("POST", "/pedidos/${p.id}/devolucao", t, mapOf("versao" to 2, "localizacao" to NO_DTI)).exigir(200).dados
        assertEquals("DEVOLVIDO" to "ENTREGUE_DTI", fim["estado"].asString() to fim["ajuda"]["estado"].asString())
        assertTrue("Carlos Silva entregou em nome de Ana Ramos" in fim["eventos"].last()["descricao"].asString())
    }

    @Test
    fun `recusar ou devolver ao solicitante liberta o lugar de Ajudador`() {
        val (ana, carlos) = ana() to carlos()
        val p = pedidoLevantado(manuel(), ana)
        val a = pedirAjuda(ana, p.id, "u-carlos").dados["id"].asString()
        chamar("POST", "/ajudas/$a/recusa", carlos).exigir(200)
        chamar("POST", "/ajudas/$a/aceitacao", carlos).exigir(409, "AJUDA_ESTADO")
        val b = pedirAjuda(ana, p.id, "u-carlos").exigir(201).dados["id"].asString()
        chamar("POST", "/ajudas/$b/aceitacao", carlos).exigir(200)
        chamar("POST", "/ajudas/$b/devolucao", carlos).exigir(403, "SEM_PERMISSAO")
        assertEquals("DEVOLVIDO_SOLICITANTE", chamar("POST", "/ajudas/$b/devolucao", ana).exigir(200).dados["estado"].asString())
        val c = pedirAjuda(ana, p.id, "u-mariana").exigir(201).dados["id"].asString()
        chamar("DELETE", "/ajudas/$c", ana).exigir(200)
    }
}
