package ao.isptec.geskitinfo.servidor

import ao.isptec.geskitinfo.servidor.aplicacao.porta.entrada.ManterPedidos
import ao.isptec.geskitinfo.servidor.aplicacao.porta.saida.*
import ao.isptec.geskitinfo.servidor.dominio.Erros
import org.junit.jupiter.api.BeforeEach
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.context.annotation.Primary
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.test.context.ActiveProfiles
import tools.jackson.databind.JsonNode
import tools.jackson.databind.ObjectMapper
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.UUID
import kotlin.test.assertEquals

/** Relógio que os testes adiantam para verificar os temporizadores. */
class RelogioDeTeste : Clock() {
    @Volatile var agora: Instant = INICIO
    fun avancar(d: Duration) { agora += d }
    override fun instant() = agora
    override fun getZone(): ZoneId = ZoneOffset.UTC
    override fun withZone(zone: ZoneId) = this

    companion object { val INICIO: Instant = Instant.parse("2026-12-16T09:17:00Z") }
}

class CorreioDeTeste : Correio {
    data class Email(val para: List<String>, val assunto: String, val texto: String)
    val enviados = mutableListOf<Email>()
    override fun enviar(para: List<String>, assunto: String, texto: String) { enviados += Email(para, assunto, texto) }
}

@TestConfiguration
class ConfiguracaoDeTeste {
    @Bean @Primary fun relogioDeTeste() = RelogioDeTeste()
    @Bean @Primary fun correioDeTeste() = CorreioDeTeste()

    /** Tokens no formato "sub|email"; tudo o resto é inválido. */
    @Bean @Primary fun googleDeTeste() = object : VerificadorGoogle {
        override fun verificar(idToken: String): IdentidadeGoogle {
            val (sub, email) = idToken.split('|').takeIf { it.size == 2 } ?: throw Erros.tokenInvalido()
            return IdentidadeGoogle(sub, email, null)
        }
    }
}

data class Resposta(val codigo: Int, val corpo: String, val json: JsonNode?) {
    val dados: JsonNode get() = checkNotNull(json).get("dados")
    val erro: String? get() = json?.get("erro")?.get("codigo")?.asString()

    fun exigir(esperado: Int, codigoErro: String? = null): Resposta {
        assertEquals(esperado to codigoErro, codigo to erro, corpo)
        return this
    }
}

/** Base dos testes: servidor real numa porta livre, base de dados em memória e pedidos HTTP a sério. */
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = [
        "spring.datasource.url=jdbc:h2:mem:testes;LOCK_TIMEOUT=10000", "geskitinfo.temporizadores=false",
        "geskitinfo.espera-longa=1s", "geskitinfo.emails-tecnicos=novo.tecnico@isptec.co.ao",
    ],
)
@ActiveProfiles("demo")
@Import(ConfiguracaoDeTeste::class)
abstract class TesteHttp {
    @Value("\${local.server.port}") protected var porta = 0
    @Autowired protected lateinit var json: ObjectMapper
    @Autowired protected lateinit var relogio: RelogioDeTeste
    @Autowired protected lateinit var correio: CorreioDeTeste
    @Autowired protected lateinit var manutencao: ManterPedidos
    @Autowired protected lateinit var db: JdbcClient
    protected val http: HttpClient = HttpClient.newHttpClient()

    @BeforeEach
    fun reporEstado() {
        listOf(
            "tentativas_codigo", "sessao", "item_pedido", "pedido_responsavel", "leitura_codigo", "evento", "relato_problema",
            "acto_responsabilidade", "repasse", "repasse_offline", "ajuda", "resposta_idempotente", "chave_publica", "pedido",
        ).forEach { db.sql("DELETE FROM $it").update() }
        db.sql("DELETE FROM utilizador WHERE id NOT IN ('u-ana', 'u-manuel', 'u-carlos', 'u-mariana', 'u-pedro')").update()
        db.sql("UPDATE utilizador SET falhas_login = 0, bloqueado_ate = NULL, google_sub = NULL").update()
        db.sql("UPDATE equipamento SET estado = 'DISPONIVEL'").update()
        relogio.agora = RelogioDeTeste.INICIO
        correio.enviados.clear()
    }

    protected fun construir(
        metodo: String, caminho: String, sid: String? = null, corpo: String? = null, requestId: String? = UUID.randomUUID().toString(),
        extra: Map<String, String> = emptyMap(),
    ): HttpRequest = HttpRequest.newBuilder(URI("http://localhost:$porta$caminho")).timeout(Duration.ofSeconds(20))
        .method(metodo, corpo?.let(HttpRequest.BodyPublishers::ofString) ?: HttpRequest.BodyPublishers.noBody())
        .header("Content-Type", "application/json")
        .apply {
            sid?.let { header("Authorization", "Session $it") }
            if (metodo != "GET") requestId?.let { header("X-Request-Id", it) }
            extra.forEach { (k, v) -> header(k, v) }
        }.build()

    protected fun HttpResponse<String>.ler() = Resposta(statusCode(), body(), body().takeIf(String::isNotEmpty)?.let(json::readTree))

    protected fun chamar(
        metodo: String, caminho: String, sid: String? = null, corpo: Any? = null, requestId: String? = UUID.randomUUID().toString(),
    ): Resposta = http.send(
        construir(metodo, caminho, sid, corpo?.let { it as? String ?: json.writeValueAsString(it) }, requestId), HttpResponse.BodyHandlers.ofString(),
    ).ler()

    protected fun entrar(quem: String): String =
        chamar("POST", "/sessoes", corpo = mapOf("email" to "$quem@isptec.co.ao", "palavraPasse" to "1234", "dispositivo" to "Pixel 4"))
            .exigir(201).dados["sessionId"].asString()

    protected fun ana() = entrar("ana.ramos")
    protected fun manuel() = entrar("manuel.lopes")
    protected fun carlos() = entrar("carlos.silva")
    protected fun mariana() = entrar("mariana.lopes")

    protected data class Novo(val id: String, val codigo: String, val qrToken: String)

    protected fun registarPedido(tecnico: String, vararg itens: String = arrayOf("EQ-0412", "EQ-0188")): Novo =
        chamar("POST", "/pedidos", tecnico, mapOf("itens" to itens, "localizacao" to NO_DTI)).exigir(201).dados
            .let { Novo(it["pedidoId"].asString(), it["codigo"].asString(), it["qrToken"].asString()) }

    protected fun validarCodigo(sid: String, codigo: String) = chamar("GET", "/pedidos?codigo=$codigo&$CONSULTA_DTI", sid)

    /** M9 + M14 + M17: pedido já nas mãos de [solicitante], na versão 2. */
    protected fun pedidoLevantado(tecnico: String, solicitante: String, vararg itens: String = arrayOf("EQ-0412", "EQ-0188")): Novo {
        val p = registarPedido(tecnico, *itens)
        validarCodigo(solicitante, p.codigo).exigir(200)
        chamar("POST", "/pedidos/${p.id}/levantamento", solicitante, mapOf("versao" to 1, "localizacao" to NO_DTI)).exigir(200)
        return p
    }

    protected fun estadoEquipamento(id: String): String =
        db.sql("SELECT estado FROM equipamento WHERE id = ?").param(id).query(String::class.java).single()

    companion object {
        val NO_DTI = mapOf("lat" to -8.9179, "lng" to 13.2035, "precisao" to 10, "ssids" to listOf("ISPTEC-DTI"))
        val LONGE = mapOf("lat" to -8.8383, "lng" to 13.2344, "precisao" to 10, "ssids" to emptyList<String>())
        const val CONSULTA_DTI = "lat=-8.9179&lng=13.2035&precisao=10&ssids=ISPTEC-DTI"
        const val CONSULTA_LONGE = "lat=-8.8383&lng=13.2344&precisao=10"
    }
}
