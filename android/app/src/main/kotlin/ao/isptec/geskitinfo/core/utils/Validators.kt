package ao.isptec.geskitinfo.core.utils

/** Validações simples de formulário (registo/login). */
object Validators {
    private val emailRe = Regex("""^[\w.+-]+@[\w-]+\.[\w.-]+$""")

    /** Domínio das contas institucionais aceites (A2/A3). */
    const val INSTITUTIONAL_DOMAIN = "@isptec.co.ao"

    fun isEmail(v: String) = emailRe.matches(v.trim())

    /** Email válido **e** do domínio institucional do ISPTEC. */
    fun isInstitutionalEmail(v: String) =
        isEmail(v) && v.trim().lowercase().endsWith(INSTITUTIONAL_DOMAIN)

    /** Mínimo 8 caracteres com letras e números (A2). */
    fun isStrongPassword(v: String) =
        v.length >= 8 && v.any { it.isLetter() } && v.any { it.isDigit() }

    fun isNotBlank(v: String) = v.isNotBlank()
}
