package ao.isptec.geskitinfo.servidor.adaptador.entrada.agendador

import ao.isptec.geskitinfo.servidor.aplicacao.porta.entrada.ManterPedidos
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.scheduling.annotation.EnableScheduling
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.util.concurrent.TimeUnit

@Component
@EnableScheduling
@ConditionalOnProperty("geskitinfo.temporizadores", havingValue = "true", matchIfMissing = true)
class Temporizadores(private val manutencao: ManterPedidos) {
    @Scheduled(fixedDelay = 5, timeUnit = TimeUnit.SECONDS)
    fun codigos() { manutencao.expirarCodigos() }

    @Scheduled(fixedDelay = 60, timeUnit = TimeUnit.SECONDS)
    fun atrasos() { manutencao.avisarAtrasos() }

    @Scheduled(fixedDelay = 1, timeUnit = TimeUnit.HOURS)
    fun limpeza() { manutencao.limparDadosTemporarios() }
}
