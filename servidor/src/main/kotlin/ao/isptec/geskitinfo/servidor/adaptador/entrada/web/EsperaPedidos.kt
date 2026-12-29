package ao.isptec.geskitinfo.servidor.adaptador.entrada.web

import ao.isptec.geskitinfo.servidor.aplicacao.porta.saida.NotificadorPedidos
import org.springframework.stereotype.Component
import org.springframework.transaction.support.TransactionSynchronization
import org.springframework.transaction.support.TransactionSynchronizationManager
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArraySet
import java.util.concurrent.Executors

/** Quem está em long polling (M12) à espera de um pedido. */
@Component
class EsperaPedidos : NotificadorPedidos, AutoCloseable {
    private val esperas = ConcurrentHashMap<String, CopyOnWriteArraySet<() -> Unit>>()
    private val executor = Executors.newVirtualThreadPerTaskExecutor()

    /** Regista [acordar]; o resultado cancela o registo. */
    fun esperar(pedidoId: String, acordar: () -> Unit): () -> Unit {
        esperas.compute(pedidoId) { _, s -> (s ?: CopyOnWriteArraySet()).apply { add(acordar) } }
        return { esperas.computeIfPresent(pedidoId) { _, s -> s.remove(acordar); s.takeIf { it.isNotEmpty() } } }
    }

    /** Só acorda depois de a transacção confirmar; antes disso, o estado novo ainda não é visível. */
    override fun pedidoAlterado(pedidoId: String) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) return acordar(pedidoId)
        TransactionSynchronizationManager.registerSynchronization(object : TransactionSynchronization {
            override fun afterCommit() = acordar(pedidoId)
        })
    }

    private fun acordar(pedidoId: String) {
        esperas[pedidoId]?.forEach { executor.execute(it) }
    }

    override fun close() { executor.shutdown() }
}
