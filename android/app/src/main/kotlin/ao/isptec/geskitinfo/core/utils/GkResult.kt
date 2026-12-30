package ao.isptec.geskitinfo.core.utils

/**
 * Resultado de uma operação de repositório: sucesso com valor ou falha com
 * mensagem. Evita excepções para fluxos esperados (ex.: código inexistente).
 */
sealed class GkResult<out T> {
    data class Ok<out T>(val value: T) : GkResult<T>()
    /** [code]: motivo exacto devolvido pelo servidor (ex.: `EMAIL_EXISTE`), se houver. */
    data class Err(val message: String, val code: String? = null) : GkResult<Nothing>()

    val isOk: Boolean get() = this is Ok
    val valueOrNull: T? get() = (this as? Ok)?.value
    val errorOrNull: String? get() = (this as? Err)?.message

    /** Devolve o valor ou lança [IllegalStateException] com a mensagem do erro. */
    fun getOrThrow(): T = when (this) {
        is Ok -> value
        is Err -> throw IllegalStateException(message)
    }

    inline fun <R> fold(ok: (T) -> R, err: (String) -> R): R = when (this) {
        is Ok -> ok(value)
        is Err -> err(message)
    }
}
