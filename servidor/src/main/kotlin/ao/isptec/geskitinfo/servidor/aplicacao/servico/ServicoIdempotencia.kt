package ao.isptec.geskitinfo.servidor.aplicacao.servico

import ao.isptec.geskitinfo.servidor.aplicacao.porta.entrada.ExecutarUmaVez
import ao.isptec.geskitinfo.servidor.aplicacao.porta.saida.*
import ao.isptec.geskitinfo.servidor.dominio.Erros
import java.time.Clock
import java.time.Duration
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

/**
 * Retransmissão idempotente (Figura 18): a resposta fica associada ao X-Request-Id durante 24 h.
 * Em caso de sucesso, a resposta é gravada na mesma transacção que a operação.
 */
class ServicoIdempotencia(
    private val respostas: RepositorioIdempotencia,
    private val transaccao: Transaccao,
    private val relogio: Clock,
) : ExecutarUmaVez {
    /** Duas cópias simultâneas do mesmo pedido executam-se uma a seguir à outra. */
    private val fechos = Array(64) { ReentrantLock() }

    override fun executar(requestId: String, utilizadorId: String?, impressao: String, operacao: () -> RespostaHttp): RespostaHttp =
        fechos[Math.floorMod(requestId.hashCode(), fechos.size)].withLock {
            respostas.procurar(requestId, utilizadorId, relogio.instant())?.let {
                if (it.impressao != impressao) throw Erros.requestIdReutilizado()
                return it.resposta
            }
            fun guardar(r: RespostaHttp) =
                respostas.guardar(requestId, utilizadorId, RespostaIdempotente(impressao, r), relogio.instant() + VALIDADE)

            val resposta = transaccao.executarSe({ it.codigo < 400 }) { operacao().also { if (it.codigo < 400) guardar(it) } }
            // Uma recusa também é a resposta definitiva; já uma falha do servidor (5xx) pode ser repetida.
            if (resposta.codigo in 400..499) guardar(resposta)
            resposta
        }

    private companion object {
        val VALIDADE: Duration = Duration.ofHours(24)
    }
}
