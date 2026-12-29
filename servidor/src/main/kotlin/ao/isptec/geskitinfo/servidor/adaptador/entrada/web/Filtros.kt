package ao.isptec.geskitinfo.servidor.adaptador.entrada.web

import ao.isptec.geskitinfo.servidor.aplicacao.porta.entrada.*
import ao.isptec.geskitinfo.servidor.aplicacao.porta.saida.RespostaHttp
import ao.isptec.geskitinfo.servidor.dominio.ErroNegocio
import ao.isptec.geskitinfo.servidor.dominio.Erros
import ao.isptec.geskitinfo.servidor.dominio.ProvaAssinatura
import ao.isptec.geskitinfo.servidor.dominio.sha256
import jakarta.servlet.FilterChain
import jakarta.servlet.ReadListener
import jakarta.servlet.ServletInputStream
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletRequestWrapper
import jakarta.servlet.http.HttpServletResponse
import org.springframework.core.MethodParameter
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component
import org.springframework.web.bind.support.WebDataBinderFactory
import org.springframework.web.context.request.NativeWebRequest
import org.springframework.web.context.request.RequestAttributes
import org.springframework.web.filter.OncePerRequestFilter
import org.springframework.web.method.support.HandlerMethodArgumentResolver
import org.springframework.web.method.support.ModelAndViewContainer
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer
import org.springframework.web.util.ContentCachingResponseWrapper
import java.io.BufferedReader
import java.io.ByteArrayInputStream
import java.util.UUID

private const val CONTEXTO = "geskitinfo.contexto"
private val METODOS_DE_ESCRITA = setOf("POST", "PUT", "DELETE", "PATCH")
private val HttpServletRequest.caminho get() = requestURI.removePrefix(contextPath)
private val HttpServletRequest.altera get() = method in METODOS_DE_ESCRITA

internal fun lerSid(cabecalho: String?): String? =
    cabecalho?.takeIf { it.startsWith("Session ") }?.removePrefix("Session ")?.trim()?.takeIf(String::isNotEmpty)

/** Primeiro filtro: resolve `Authorization: Session <sid>` e renova o prazo (Figura 7). */
@Component
@Order(1)
class FiltroSessao(private val sessoes: GerirSessoes, private val erros: EscritorErros) : OncePerRequestFilter() {
    private val publicos = setOf(
        "GET /areas", "POST /utilizadores", "POST /utilizadores/google", "POST /sessoes", "POST /sessoes/google", "DELETE /sessoes/actual",
    )

    override fun doFilterInternal(pedido: HttpServletRequest, resposta: HttpServletResponse, cadeia: FilterChain) {
        if ("${pedido.method} ${pedido.caminho}" !in publicos) {
            try {
                val sid = lerSid(pedido.getHeader("Authorization")) ?: throw Erros.sessaoInvalida()
                pedido.setAttribute(CONTEXTO, sessoes.autenticar(sid))
            } catch (e: ErroNegocio) {
                return erros.escrever(resposta, e)
            }
        }
        cadeia.doFilter(pedido, resposta)
    }
}

/**
 * Segundo filtro: lê o corpo e, se vier assinado (X-Key-Id, X-Signature), verifica a assinatura.
 * O texto assinado inclui o X-Request-Id; repetir a mensagem devolve a resposta já dada, sem novo efeito.
 */
@Component
@Order(2)
class FiltroAssinatura(private val assinaturas: AssinarActos, private val erros: EscritorErros) : OncePerRequestFilter() {
    override fun shouldNotFilter(pedido: HttpServletRequest) = !pedido.altera

    override fun doFilterInternal(pedido: HttpServletRequest, resposta: HttpServletResponse, cadeia: FilterChain) {
        val corpo = pedido.inputStream.readNBytes(LIMITE_CORPO + 1)
        try {
            if (corpo.size > LIMITE_CORPO) throw Erros.dadosInvalidos("corpo")
            val ctx = pedido.getAttribute(CONTEXTO) as Contexto?
            val assinatura = pedido.getHeader("X-Signature")
            if (ctx != null && assinatura != null) {
                val mensagem = "${pedido.method}\n${pedido.caminho}\n${pedido.getHeader("X-Request-Id").orEmpty()}\n${sha256(corpo)}"
                val prova = ProvaAssinatura(pedido.getHeader("X-Key-Id").orEmpty(), mensagem, assinatura)
                assinaturas.verificar(ctx, prova)
                pedido.setAttribute(CONTEXTO, ctx.copy(prova = prova))
            }
        } catch (e: ErroNegocio) {
            return erros.escrever(resposta, e)
        }
        cadeia.doFilter(PedidoComCorpo(pedido, corpo), resposta)
    }

    private companion object {
        const val LIMITE_CORPO = 64 * 1024
    }
}

/** Pedido cujo corpo já foi lido para memória e pode voltar a ser lido. */
class PedidoComCorpo(original: HttpServletRequest, val corpo: ByteArray) : HttpServletRequestWrapper(original) {
    override fun getInputStream(): ServletInputStream = object : ServletInputStream() {
        private val dados = ByteArrayInputStream(corpo)
        override fun read() = dados.read()
        override fun read(b: ByteArray, off: Int, len: Int) = dados.read(b, off, len)
        override fun isFinished() = dados.available() == 0
        override fun isReady() = true
        override fun setReadListener(l: ReadListener) = throw UnsupportedOperationException()
    }

    override fun getReader(): BufferedReader = inputStream.bufferedReader(Charsets.UTF_8)
}

/** Terceiro filtro: X-Request-Id em tudo o que altera estado, excepto log in e log out. */
@Component
@Order(3)
class FiltroIdempotencia(private val umaVez: ExecutarUmaVez, private val erros: EscritorErros) : OncePerRequestFilter() {
    override fun shouldNotFilter(pedido: HttpServletRequest) =
        !pedido.altera || pedido.caminho == "/sessoes" || pedido.caminho.startsWith("/sessoes/")

    override fun doFilterInternal(pedido: HttpServletRequest, resposta: HttpServletResponse, cadeia: FilterChain) {
        try {
            val requestId = try {
                UUID.fromString(pedido.getHeader("X-Request-Id").orEmpty().trim()).toString()
            } catch (_: IllegalArgumentException) {
                throw Erros.requestIdEmFalta()
            }
            val ctx = pedido.getAttribute(CONTEXTO) as Contexto?
            val impressao = sha256("${pedido.method}\n${pedido.caminho}\n${sha256((pedido as PedidoComCorpo).corpo)}")
            val r = umaVez.executar(requestId, ctx?.utilizador?.id, impressao) {
                val captada = ContentCachingResponseWrapper(resposta)
                cadeia.doFilter(pedido, captada)
                RespostaHttp(captada.status, captada.contentAsByteArray.toString(Charsets.UTF_8))
            }
            resposta.status = r.codigo
            escreverJson(resposta, r.corpo)
        } catch (e: ErroNegocio) {
            erros.escrever(resposta, e)
        }
    }
}

/** Entrega aos controladores o [Contexto] resolvido pelos filtros. */
@Component
class ResolvedorContexto : HandlerMethodArgumentResolver, WebMvcConfigurer {
    override fun addArgumentResolvers(resolvers: MutableList<HandlerMethodArgumentResolver>) { resolvers.add(this) }

    override fun supportsParameter(p: MethodParameter) = p.parameterType == Contexto::class.java

    override fun resolveArgument(p: MethodParameter, m: ModelAndViewContainer?, pedido: NativeWebRequest, f: WebDataBinderFactory?): Any =
        pedido.getAttribute(CONTEXTO, RequestAttributes.SCOPE_REQUEST) ?: throw Erros.sessaoInvalida()
}
