package ao.isptec.geskitinfo.servidor.adaptador.saida.persistencia

import ao.isptec.geskitinfo.servidor.aplicacao.porta.saida.*
import ao.isptec.geskitinfo.servidor.dominio.sha256
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Instant
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * As respostas de M3 e M9 contêm o sid e o qrToken, que nunca podem ficar em claro.
 * O corpo é cifrado com uma chave derivada do X-Request-Id, do qual só se guarda o resumo:
 * apenas quem repetir o mesmo pedido consegue recuperar a resposta.
 */
@Repository
class IdempotenciaJdbc(private val db: JdbcClient) : RepositorioIdempotencia {
    private val aleatorio = SecureRandom()

    private fun chave(requestId: String, utilizadorId: String?) = sha256("id|${utilizadorId.orEmpty()}|$requestId")

    private fun cifra(modo: Int, requestId: String, iv: ByteArray): Cipher = Cipher.getInstance("AES/GCM/NoPadding").apply {
        val segredo = MessageDigest.getInstance("SHA-256").digest("corpo|$requestId".toByteArray())
        init(modo, SecretKeySpec(segredo, "AES"), GCMParameterSpec(128, iv))
    }

    override fun procurar(requestId: String, utilizadorId: String?, agora: Instant) = db.com(
        "SELECT * FROM resposta_idempotente WHERE chave = :c AND expira_em > :a", "c" to chave(requestId, utilizadorId), "a" to agora,
    ).primeiro {
        val corpo = it.getBytes("corpo")
        val claro = cifra(Cipher.DECRYPT_MODE, requestId, corpo.copyOf(TAMANHO_IV)).doFinal(corpo, TAMANHO_IV, corpo.size - TAMANHO_IV)
        RespostaIdempotente(it.getString("impressao"), RespostaHttp(it.getInt("codigo_http"), claro.toString(Charsets.UTF_8)))
    }

    override fun guardar(requestId: String, utilizadorId: String?, r: RespostaIdempotente, expiraEm: Instant) {
        val iv = ByteArray(TAMANHO_IV).also(aleatorio::nextBytes)
        db.com(
            "MERGE INTO resposta_idempotente (chave, impressao, codigo_http, corpo, expira_em) VALUES (:c, :i, :h, :b, :e)",
            "c" to chave(requestId, utilizadorId), "i" to r.impressao, "h" to r.resposta.codigo,
            "b" to iv + cifra(Cipher.ENCRYPT_MODE, requestId, iv).doFinal(r.resposta.corpo.toByteArray(Charsets.UTF_8)), "e" to expiraEm,
        ).update()
    }

    override fun apagarExpiradas(agora: Instant) {
        db.com("DELETE FROM resposta_idempotente WHERE expira_em <= :a", "a" to agora).update()
    }

    private companion object {
        const val TAMANHO_IV = 12
    }
}
