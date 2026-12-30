package ao.isptec.geskitinfo.data.remote

import ao.isptec.geskitinfo.core.utils.GkResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.util.UUID

/**
 * Cliente HTTP do servidor central (contrato em `docs/api-servidor.md`).
 *
 * Trata do que é comum a todas as mensagens: sessão, `X-Request-Id`, timeouts e
 * o envelope `{ok, dados | erro}`. As falhas de rede chegam como [GkResult.Err].
 */
class ApiClient(
    baseUrl: String,
    private val connectTimeoutMs: Int = 5_000,
    private val readTimeoutMs: Int = 15_000,
) {
    private val baseUrl = baseUrl.trimEnd('/')

    /** ID da sessão actual; vai em `Authorization` enquanto não for nulo. */
    @Volatile
    var sessionId: String? = null

    /** Chamado quando o servidor diz que a sessão deixou de ser válida. */
    var onSessionInvalid: () -> Unit = {}

    /** Envia a mensagem e converte a resposta; [parse] recebe o envelope (vazio num 204). */
    suspend fun <T> call(
        method: String,
        path: String,
        body: JSONObject? = null,
        readTimeoutMs: Int = this.readTimeoutMs,
        parse: (JSONObject) -> T,
    ): GkResult<T> =
        withContext(Dispatchers.IO) {
            // O servidor dispensa o identificador (e não o reconhece) em /sessoes.
            val requestId = if (method != "GET" && !path.startsWith("/sessoes")) UUID.randomUUID().toString() else null
            val repeatable = method == "GET" || requestId != null
            try {
                val (status, text) = try {
                    send(method, path, body, requestId, readTimeoutMs)
                } catch (e: ConnectException) {
                    throw e
                } catch (e: IOException) {
                    // Repetir é seguro: com o mesmo X-Request-Id o servidor não executa duas vezes.
                    if (repeatable) send(method, path, body, requestId, readTimeoutMs) else throw e
                }
                val envelope = if (text.isBlank()) JSONObject() else JSONObject(text)
                if (status in 200..299) GkResult.Ok(parse(envelope))
                else envelope.toError().also { if (it.code == "SESSAO_INVALIDA") onSessionInvalid() }
            } catch (_: SocketTimeoutException) {
                GkResult.Err("O servidor demorou demasiado a responder. Tente novamente.", NETWORK_ERROR)
            } catch (_: IOException) {
                GkResult.Err("Não foi possível ligar ao servidor. Verifique a ligação e tente novamente.", NETWORK_ERROR)
            } catch (_: JSONException) {
                GkResult.Err("O servidor deu uma resposta inesperada.")
            }
        }

    private fun send(method: String, path: String, body: JSONObject?, requestId: String?, readTimeoutMs: Int): Pair<Int, String> {
        val conn = URL(baseUrl + path).openConnection() as HttpURLConnection
        try {
            conn.requestMethod = method
            conn.connectTimeout = connectTimeoutMs
            conn.readTimeout = readTimeoutMs
            conn.setRequestProperty("Accept", "application/json")
            sessionId?.let { conn.setRequestProperty("Authorization", "Session $it") }
            requestId?.let { conn.setRequestProperty("X-Request-Id", it) }
            if (body != null) {
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                conn.outputStream.use { it.write(body.toString().toByteArray()) }
            }
            val status = conn.responseCode
            val stream = if (status < 400) conn.inputStream else conn.errorStream
            return status to stream?.use { it.readBytes().toString(Charsets.UTF_8) }.orEmpty()
        } finally {
            conn.disconnect()
        }
    }

    private fun JSONObject.toError(): GkResult.Err {
        val erro = getJSONObject("erro")
        return GkResult.Err(erro.getString("mensagem"), erro.getString("codigo"))
    }

    companion object {
        /** `code` das falhas em que o servidor não chegou a responder. */
        const val NETWORK_ERROR = "REDE"
    }
}
