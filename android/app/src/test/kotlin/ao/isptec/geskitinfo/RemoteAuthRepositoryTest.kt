package ao.isptec.geskitinfo

import ao.isptec.geskitinfo.core.utils.GkResult
import ao.isptec.geskitinfo.data.models.UserRole
import ao.isptec.geskitinfo.data.remote.ApiClient
import ao.isptec.geskitinfo.data.remote.RemoteAuthRepository
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.net.ServerSocket
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.concurrent.thread

/** Contas no servidor central: envelope, sessão e falhas de rede. */
class RemoteAuthRepositoryTest {
    /** Servidor HTTP mínimo: dá as [replies] por ordem; `null` corta a ligação sem responder. */
    private class FakeServer(vararg replies: Pair<Int, String>?) {
        private val socket = ServerSocket(0)
        val url = "http://127.0.0.1:${socket.localPort}"
        val requests = CopyOnWriteArrayList<String>()

        init {
            thread(isDaemon = true) {
                for (reply in replies) {
                    val client = runCatching { socket.accept() }.getOrNull() ?: return@thread
                    client.use { c ->
                        val input = c.getInputStream()
                        val head = StringBuilder()
                        while (!head.endsWith("\r\n\r\n")) head.append(input.read().toChar())
                        val length = Regex("(?i)content-length: (\\d+)").find(head)?.groupValues?.get(1)?.toInt() ?: 0
                        requests += head.toString() + input.readNBytes(length).toString(Charsets.UTF_8)
                        if (reply != null) {
                            val body = reply.second.toByteArray()
                            c.getOutputStream().write("HTTP/1.1 ${reply.first} X\r\nContent-Length: ${body.size}\r\nConnection: close\r\n\r\n".toByteArray() + body)
                        }
                    }
                }
            }
        }

        fun close() = socket.close()
    }

    private var server: FakeServer? = null

    private fun start(vararg replies: Pair<Int, String>?) = FakeServer(*replies).also { server = it }

    private fun FakeServer.header(i: Int, name: String) =
        requests[i].lines().firstOrNull { it.startsWith("$name:", ignoreCase = true) }?.substringAfter(':')?.trim()

    @After
    fun tearDown() {
        server?.close()
    }

    private val areas = 200 to """{"ok":true,"dados":{"areas":[{"id":"det-ei","nome":"DET — Engenharia Informática"}]}}"""
    private val session = 201 to
        """{"ok":true,"dados":{"sessionId":"sid-1","perfil":"TECNICO","id":"u-1","nome":"Manuel Lopes","area":"det-ei","expiraEm":"2026-12-30T10:00:00+01:00"}}"""

    @Test
    fun `login guarda a sessao e logout envia-a ao servidor`() = runBlocking {
        val s = start(session, areas, 204 to "")
        val api = ApiClient(s.url)
        val auth = RemoteAuthRepository(api, "teste")

        val user = auth.login("manuel.lopes@isptec.co.ao", "1234").getOrThrow().user
        assertEquals(UserRole.TECNICO, user.role)
        assertEquals("DET — Engenharia Informática", user.department)
        assertEquals("sid-1", api.sessionId)

        auth.logout()
        assertTrue(s.requests[2].startsWith("DELETE /sessoes/actual"))
        assertEquals("Session sid-1", s.header(2, "Authorization"))
        assertNull(api.sessionId)
    }

    @Test
    fun `erro do servidor chega com mensagem e codigo`() = runBlocking {
        val s = start(401 to """{"ok":false,"erro":{"codigo":"CREDENCIAIS_INVALIDAS","mensagem":"Email ou palavra-passe incorrectos."}}""")
        val api = ApiClient(s.url)
        val r = RemoteAuthRepository(api, "teste").login("a@isptec.co.ao", "errada") as GkResult.Err
        assertEquals("CREDENCIAIS_INVALIDAS", r.code)
        assertEquals("Email ou palavra-passe incorrectos.", r.message)
        assertNull(api.sessionId)
    }

    @Test
    fun `resposta perdida repete o registo com o mesmo X-Request-Id`() = runBlocking {
        // A própria plataforma pode repetir a ligação cortada; o identificador tem de ser sempre o mesmo.
        val s = start(null, 201 to """{"ok":true,"dados":{"id":"u-9","perfil":"SOLICITANTE"}}""", session, areas)
        assertTrue(RemoteAuthRepository(ApiClient(s.url), "teste").register("novo@isptec.co.ao", "det-ei", "segredo12").isOk)
        assertTrue(s.requests[1].startsWith("POST /utilizadores"))
        assertEquals(s.header(0, "X-Request-Id"), s.header(1, "X-Request-Id"))
    }

    @Test
    fun `servidor desligado ou lento da erro de rede`() = runBlocking {
        val off = ServerSocket(0).use { it.localPort }
        val refused = RemoteAuthRepository(ApiClient("http://127.0.0.1:$off"), "teste").login("a@isptec.co.ao", "1234")
        assertEquals(ApiClient.NETWORK_ERROR, (refused as GkResult.Err).code)

        ServerSocket(0).use { mute ->
            val slow = RemoteAuthRepository(ApiClient("http://127.0.0.1:${mute.localPort}", readTimeoutMs = 200), "teste").login("a@isptec.co.ao", "1234")
            assertEquals(ApiClient.NETWORK_ERROR, (slow as GkResult.Err).code)
        }
    }

    /** Só corre com o servidor real no perfil demo: `GESKITINFO_SERVIDOR=http://localhost:8080 ./gradlew testDebugUnitTest`. */
    @Test
    fun `fluxo de contas contra o servidor real`() = runBlocking {
        val url = System.getenv("GESKITINFO_SERVIDOR").orEmpty()
        assumeTrue(url.isNotBlank())
        val api = ApiClient(url)
        val auth = RemoteAuthRepository(api, "teste")

        val area = auth.departments().getOrThrow().first { it.id == "det-ei" }
        val email = "teste.${System.currentTimeMillis()}@isptec.co.ao"
        val session = auth.register(email, area.id, "segredo12").getOrThrow()
        assertEquals(UserRole.SOLICITANTE, session.user.role)
        assertEquals(area.name, session.user.department)
        assertEquals("EMAIL_EXISTE", (auth.register(email, area.id, "segredo12") as GkResult.Err).code)
        assertTrue(api.call("GET", "/utilizadores") { }.isOk)

        auth.logout()
        api.sessionId = session.sessionId
        assertEquals("SESSAO_INVALIDA", (api.call("GET", "/utilizadores") { } as GkResult.Err).code)
        assertEquals(UserRole.TECNICO, auth.login("manuel.lopes@isptec.co.ao", "1234").getOrThrow().user.role)
        assertEquals("CREDENCIAIS_INVALIDAS", (auth.login("manuel.lopes@isptec.co.ao", "errada") as GkResult.Err).code)
    }
}
