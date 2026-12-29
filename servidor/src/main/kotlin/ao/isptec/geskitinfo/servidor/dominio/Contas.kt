package ao.isptec.geskitinfo.servidor.dominio

import java.time.Duration
import java.time.Instant

enum class Perfil { SOLICITANTE, TECNICO }

data class Area(val id: String, val nome: String)

data class Utilizador(
    val id: String,
    val email: String,
    val nome: String,
    val areaId: String,
    val perfil: Perfil,
    /** Argon2id no formato PHC, que já inclui o sal. Nulo nas contas criadas só com Google. */
    val hashPalavraPasse: String?,
    val googleSub: String?,
    val falhasLogin: Int = 0,
    val bloqueadoAte: Instant? = null,
    val criadoEm: Instant,
) {
    fun bloqueado(agora: Instant) = bloqueadoAte != null && bloqueadoAte > agora

    /** À [LIMITE_FALHAS].ª falha consecutiva a conta fica bloqueada durante [BLOQUEIO]. */
    fun comFalhaDeLogin(agora: Instant): Utilizador =
        if (falhasLogin + 1 >= LIMITE_FALHAS) copy(falhasLogin = 0, bloqueadoAte = agora + BLOQUEIO)
        else copy(falhasLogin = falhasLogin + 1)

    fun comLoginValido() = copy(falhasLogin = 0, bloqueadoAte = null)

    companion object {
        const val LIMITE_FALHAS = 5
        val BLOQUEIO: Duration = Duration.ofMinutes(15)
    }
}

data class Sessao(
    val hashSid: String,
    val utilizadorId: String,
    val dispositivo: String,
    val criadaEm: Instant,
    val expiraEm: Instant,
) {
    companion object {
        val VALIDADE: Duration = Duration.ofHours(8)
    }
}

/** Chave pública de um dispositivo, usada para verificar os actos assinados (não-repúdio). */
data class ChavePublica(
    val id: String,
    val utilizadorId: String,
    val chave: String,
    val dispositivo: String,
    val criadaEm: Instant,
    val revogadaEm: Instant? = null,
)

object RegrasConta {
    private const val DOMINIO = "@isptec.co.ao"
    private val formatoEmail = Regex("""^[a-z0-9._%+-]+@[a-z0-9-]+(\.[a-z0-9-]+)+$""")

    fun normalizarEmail(email: String) = email.trim().lowercase()

    fun emailInstitucional(email: String) = email.length <= 120 && formatoEmail.matches(email) && email.endsWith(DOMINIO)

    fun palavraPasseForte(p: String) = p.length in 8..128 && p.any(Char::isLetter) && p.any(Char::isDigit)

    /** "manuel.lopes@…" → "Manuel Lopes" (M2 não traz o nome). */
    fun nomeAPartirDoEmail(email: String) = email.substringBefore('@').split('.', '_', '-')
        .filter(String::isNotBlank).joinToString(" ") { it.replaceFirstChar(Char::uppercase) }
}
