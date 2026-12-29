package ao.isptec.geskitinfo.servidor.adaptador.entrada.web

import ao.isptec.geskitinfo.servidor.dominio.ClasseErro
import ao.isptec.geskitinfo.servidor.dominio.ErroNegocio
import ao.isptec.geskitinfo.servidor.dominio.Erros
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.stereotype.Component
import org.springframework.web.ErrorResponse
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import tools.jackson.databind.ObjectMapper

/** Envelope comum: `{ok:true, dados}` ou `{ok:false, erro:{codigo, mensagem, …}}`. */
data class Sucesso<T>(val dados: T) { val ok = true }

data class Falha(val erro: Map<String, Any?>) { val ok = false }

internal fun <T : Any> ok(dados: T): ResponseEntity<Sucesso<T>> = ResponseEntity.ok(Sucesso(dados))

internal fun <T : Any> criado(dados: T): ResponseEntity<Sucesso<T>> = ResponseEntity.status(HttpStatus.CREATED).body(Sucesso(dados))

internal val ErroNegocio.estadoHttp: HttpStatus
    get() = when (classe) {
        ClasseErro.INVALIDO -> HttpStatus.BAD_REQUEST
        ClasseErro.NAO_AUTENTICADO -> HttpStatus.UNAUTHORIZED
        ClasseErro.PROIBIDO -> HttpStatus.FORBIDDEN
        ClasseErro.INEXISTENTE -> HttpStatus.NOT_FOUND
        ClasseErro.CONFLITO -> HttpStatus.CONFLICT
        ClasseErro.EXPIRADO -> HttpStatus.GONE
        ClasseErro.LIMITE -> HttpStatus.TOO_MANY_REQUESTS
        ClasseErro.INDISPONIVEL -> HttpStatus.SERVICE_UNAVAILABLE
    }

private fun ErroNegocio.falha() = Falha(mapOf("codigo" to codigo, "mensagem" to message) + detalhes)

@RestControllerAdvice
class TratadorErros {
    private val log = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler
    fun negocio(e: ErroNegocio): ResponseEntity<Falha> = ResponseEntity.status(e.estadoHttp)
        .apply { e.detalhes["tentarApos"]?.let { header(HttpHeaders.RETRY_AFTER, it.toString()) } }
        .body(e.falha())

    @ExceptionHandler
    fun corpoIlegivel(e: HttpMessageNotReadableException) = negocio(Erros.dadosInvalidos("corpo"))

    @ExceptionHandler
    fun parametroEmFalta(e: MissingServletRequestParameterException) = negocio(Erros.dadosInvalidos(e.parameterName))

    @ExceptionHandler
    fun parametroErrado(e: MethodArgumentTypeMismatchException) = negocio(Erros.dadosInvalidos(e.name))

    @ExceptionHandler
    fun outro(e: Exception): ResponseEntity<Falha> {
        // Rota inexistente, método não suportado, etc.
        if (e is ErrorResponse) {
            val estado = HttpStatus.valueOf(e.statusCode.value())
            return ResponseEntity.status(estado).body(Falha(mapOf("codigo" to estado.name, "mensagem" to estado.reasonPhrase)))
        }
        log.error("Erro inesperado", e)
        return ResponseEntity.internalServerError().body(Falha(mapOf("codigo" to "ERRO_INTERNO", "mensagem" to "Erro interno do servidor.")))
    }
}

/** Mesmo envelope para os erros detectados nos filtros, antes de chegar aos controladores. */
@Component
class EscritorErros(private val json: ObjectMapper) {
    fun escrever(resposta: HttpServletResponse, e: ErroNegocio) {
        resposta.status = e.estadoHttp.value()
        escreverJson(resposta, json.writeValueAsString(e.falha()))
    }
}

internal fun escreverJson(resposta: HttpServletResponse, corpo: String) {
    if (corpo.isEmpty()) return
    val bytes = corpo.toByteArray(Charsets.UTF_8)
    resposta.contentType = "application/json"
    resposta.setContentLength(bytes.size)
    resposta.outputStream.write(bytes)
}
