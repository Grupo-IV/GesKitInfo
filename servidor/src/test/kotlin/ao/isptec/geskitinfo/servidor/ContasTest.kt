package ao.isptec.geskitinfo.servidor

import org.junit.jupiter.api.Test
import java.time.Duration
import java.util.UUID
import kotlin.test.*

/** F1 e F2: Figuras 4 a 8. */
class ContasTest : TesteHttp() {
    private fun registo(email: String = "rui.pinto@isptec.co.ao", area: String = "DET", senha: String = "segredo123") =
        mapOf("email" to email, "area" to area, "palavraPasse" to senha)

    @Test
    fun `M1 devolve as areas sem sessao`() {
        assertTrue(chamar("GET", "/areas").exigir(200).dados["areas"].any { it["id"].asString() == "DTI" })
    }

    @Test
    fun `M2 regista, deriva o nome e nunca guarda a palavra-passe em claro`() {
        val r = chamar("POST", "/utilizadores", corpo = registo()).exigir(201)
        assertEquals("SOLICITANTE", r.dados["perfil"].asString())
        val (nome, hash) = db.sql("SELECT nome, hash_palavra_passe FROM utilizador WHERE email = 'rui.pinto@isptec.co.ao'")
            .query { rs, _ -> rs.getString(1) to rs.getString(2) }.single()
        assertEquals("Rui Pinto", nome)
        assertTrue(hash.startsWith("\$argon2id\$"))
        chamar("POST", "/sessoes", corpo = mapOf("email" to "rui.pinto@isptec.co.ao", "palavraPasse" to "segredo123")).exigir(201)
    }

    @Test
    fun `M2 recusa email repetido e dados invalidos`() {
        chamar("POST", "/utilizadores", corpo = registo(email = "ANA.ramos@isptec.co.ao")).exigir(409, "EMAIL_EXISTE")
        val r = chamar("POST", "/utilizadores", corpo = registo("x@gmail.com", "nada", "curta")).exigir(400, "DADOS_INVALIDOS")
        assertEquals(listOf("email", "area", "palavraPasse"), r.json!!["erro"]["campos"].values().map { it.asString() })
        chamar("POST", "/utilizadores", corpo = "{lixo").exigir(400, "DADOS_INVALIDOS")
    }

    @Test
    fun `o perfil vem da politica do servidor, nunca do cliente`() {
        val r = chamar("POST", "/utilizadores", corpo = registo() + ("perfil" to "TECNICO")).exigir(201)
        assertEquals("SOLICITANTE", r.dados["perfil"].asString())
        assertEquals("TECNICO", chamar("POST", "/utilizadores", corpo = registo("novo.tecnico@isptec.co.ao")).dados["perfil"].asString())
    }

    @Test
    fun `M4 bloqueia 15 minutos a quinta falha consecutiva`() {
        val errado = mapOf("email" to "ana.ramos@isptec.co.ao", "palavraPasse" to "errada")
        repeat(4) { chamar("POST", "/sessoes", corpo = errado).exigir(401, "CREDENCIAIS_INVALIDAS") }
        val r = chamar("POST", "/sessoes", corpo = errado).exigir(429, "TENTATIVAS_EXCEDIDAS")
        assertEquals(900, r.json!!["erro"]["tentarApos"].asInt())
        chamar("POST", "/sessoes", corpo = errado + ("palavraPasse" to "1234")).exigir(429, "TENTATIVAS_EXCEDIDAS")
        relogio.avancar(Duration.ofMinutes(15))
        ana()
    }

    @Test
    fun `M4 nao distingue email inexistente de palavra-passe errada`() {
        val a = chamar("POST", "/sessoes", corpo = mapOf("email" to "ninguem@isptec.co.ao", "palavraPasse" to "x"))
        val b = chamar("POST", "/sessoes", corpo = mapOf("email" to "ana.ramos@isptec.co.ao", "palavraPasse" to "x"))
        assertEquals(401 to a.corpo, b.codigo to b.corpo)
    }

    @Test
    fun `a sessao renova-se com o uso, expira apos 8 horas e so o hash e guardado`() {
        val sid = ana()
        assertEquals(0, db.sql("SELECT COUNT(*) FROM sessao WHERE hash_sid = ?").param(sid).query(Int::class.java).single())
        relogio.avancar(Duration.ofHours(7)); chamar("GET", "/pedidos", sid).exigir(200)
        relogio.avancar(Duration.ofHours(7)); chamar("GET", "/pedidos", sid).exigir(200)
        relogio.avancar(Duration.ofHours(8)); chamar("GET", "/pedidos", sid).exigir(401, "SESSAO_INVALIDA")
    }

    @Test
    fun `F3 a F8 exigem sessao`() {
        for (c in listOf("/pedidos", "/pedidos/p-1", "/locais", "/equipamentos/EQ-0412", "/lembretes", "/ajudas", "/utilizadores", "/repasses/RP-1")) {
            chamar("GET", c).exigir(401, "SESSAO_INVALIDA")
        }
        chamar("POST", "/pedidos", corpo = "{}").exigir(401, "SESSAO_INVALIDA")
    }

    @Test
    fun `M6 invalida a sessao e e idempotente`() {
        val sid = ana()
        repeat(2) { chamar("DELETE", "/sessoes/actual", sid, requestId = null).exigir(204) }
        chamar("DELETE", "/sessoes/actual", requestId = null).exigir(204)
        chamar("GET", "/pedidos", sid).exigir(401, "SESSAO_INVALIDA")
    }

    @Test
    fun `M5 e M3 primeiro acesso com Google`() {
        val token = "g-1|rita.sousa@isptec.co.ao"
        chamar("POST", "/sessoes/google", corpo = mapOf("idToken" to token)).exigir(404, "CONTA_INEXISTENTE")
        val id = UUID.randomUUID().toString()
        val corpo = mapOf("idToken" to token, "area" to "DET")
        val criada = chamar("POST", "/utilizadores/google", corpo = corpo, requestId = id).exigir(201)
        assertEquals("rita.sousa@isptec.co.ao", criada.dados["email"].asString())
        assertEquals(criada.corpo, chamar("POST", "/utilizadores/google", corpo = corpo, requestId = id).corpo)
        chamar("GET", "/pedidos", criada.dados["sessionId"].asString()).exigir(200)
        chamar("POST", "/sessoes/google", corpo = mapOf("idToken" to token)).exigir(201)
        chamar("POST", "/utilizadores/google", corpo = corpo).exigir(409, "EMAIL_EXISTE")
        chamar("POST", "/sessoes/google", corpo = mapOf("idToken" to "lixo")).exigir(401, "TOKEN_INVALIDO")
        chamar("POST", "/sessoes/google", corpo = mapOf("idToken" to "g-2|x@gmail.com")).exigir(403, "DOMINIO")
    }
}
