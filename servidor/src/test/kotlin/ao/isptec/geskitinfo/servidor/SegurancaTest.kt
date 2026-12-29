package ao.isptec.geskitinfo.servidor

import ao.isptec.geskitinfo.servidor.dominio.sha256
import org.junit.jupiter.api.Test
import java.net.http.HttpResponse
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import java.util.Base64
import java.util.UUID
import kotlin.test.*

/** Não-repúdio e adversário simulado: alteração, injecção e repetição de mensagens. */
class SegurancaTest : TesteHttp() {
    private val par: KeyPair = KeyPairGenerator.getInstance("EC").apply { initialize(ECGenParameterSpec("secp256r1")) }.generateKeyPair()

    private fun registarChave(sid: String) = chamar("POST", "/chaves", sid, mapOf("chavePublica" to Base64.getEncoder().encodeToString(par.public.encoded)))
        .exigir(201).dados["chaveId"].asString()

    private fun assinar(mensagem: String) = Base64.getEncoder().encodeToString(
        Signature.getInstance("SHA256withECDSA").run { initSign(par.private); update(mensagem.toByteArray()); sign() },
    )

    private fun enviarAssinado(sid: String, chave: String, caminho: String, corpo: Any, id: String = UUID.randomUUID().toString(), adulterar: (String) -> String = { it }): Resposta {
        val texto = json.writeValueAsString(corpo)
        val assinatura = assinar("POST\n$caminho\n$id\n${sha256(texto)}")
        return http.send(
            construir("POST", caminho, sid, adulterar(texto), id, mapOf("X-Key-Id" to chave, "X-Signature" to assinatura)), HttpResponse.BodyHandlers.ofString(),
        ).ler()
    }

    @Test
    fun `acto assinado e verificavel na auditoria e a adulteracao da base de dados e detectada`() {
        val (t, ana) = manuel() to ana()
        val chave = registarChave(ana)
        val p = registarPedido(t)
        validarCodigo(ana, p.codigo).exigir(200)
        enviarAssinado(ana, chave, "/pedidos/${p.id}/levantamento", mapOf("versao" to 1, "localizacao" to NO_DTI)).exigir(200)

        chamar("GET", "/pedidos/${p.id}/actos", ana).exigir(403, "PERFIL")
        val actos = chamar("GET", "/pedidos/${p.id}/actos", t).exigir(200).dados
        assertEquals(listOf("REGISTO", "LEVANTAMENTO"), actos.values().map { it["tipo"].asString() })
        assertTrue(actos.all { it["integro"].asBoolean() })
        assertTrue(actos[1]["assinaturaValida"].asBoolean())

        db.sql("UPDATE acto_responsabilidade SET utilizador_id = 'u-carlos' WHERE ordem = 2").update()
        val depois = chamar("GET", "/pedidos/${p.id}/actos", t).dados
        assertEquals(listOf(true, false), depois.values().map { it["integro"].asBoolean() })
        assertFalse(depois[1]["assinaturaValida"].asBoolean())
    }

    @Test
    fun `mensagem alterada, chave alheia ou revogada sao recusadas`() {
        val (t, ana) = manuel() to ana()
        val chave = registarChave(t)
        val corpo = mapOf("itens" to listOf("EQ-0412"), "localizacao" to NO_DTI)
        enviarAssinado(t, chave, "/pedidos", corpo) { it.replace("EQ-0412", "EQ-0188") }.exigir(401, "ASSINATURA_INVALIDA")
        enviarAssinado(ana, chave, "/pedidos", corpo).exigir(401, "ASSINATURA_INVALIDA")
        chamar("DELETE", "/chaves/$chave", ana).exigir(403, "SEM_PERMISSAO")
        chamar("DELETE", "/chaves/$chave", t).exigir(204)
        enviarAssinado(t, chave, "/pedidos", corpo).exigir(401, "ASSINATURA_INVALIDA")
        chamar("POST", "/chaves", t, mapOf("chavePublica" to "bGl4bw==")).exigir(400, "DADOS_INVALIDOS")
        assertEquals("DISPONIVEL", estadoEquipamento("EQ-0412"))
    }

    @Test
    fun `mensagem capturada e repetida nao tem efeito novo`() {
        val t = manuel()
        val chave = registarChave(t)
        val id = UUID.randomUUID().toString()
        val corpo = mapOf("itens" to listOf("EQ-0412"), "localizacao" to NO_DTI)
        val a = enviarAssinado(t, chave, "/pedidos", corpo, id).exigir(201)
        assertEquals(a, enviarAssinado(t, chave, "/pedidos", corpo, id))
        assertEquals(1, db.sql("SELECT COUNT(*) FROM pedido").query(Int::class.java).single())
    }
}
