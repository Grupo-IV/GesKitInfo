package ao.isptec.geskitinfo.servidor.configuracao

import ao.isptec.geskitinfo.servidor.aplicacao.porta.saida.*
import ao.isptec.geskitinfo.servidor.aplicacao.servico.*
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Clock
import java.time.Duration

/**
 * Liga o núcleo aos adaptadores. Os serviços não conhecem o Spring: é aqui, e só aqui,
 * que se decide que implementação serve cada porta.
 */
@Configuration
class Montagem {
    /** Milissegundos: a precisão com que as datas são guardadas e entram na cadeia de actos. */
    @Bean
    @ConditionalOnMissingBean
    fun relogio(): Clock = Clock.tick(Clock.systemUTC(), Duration.ofMillis(1))

    @Bean
    fun politica(p: Propriedades) = Politica(
        p.perfisQueEmprestam, p.perfisNomeProprio, p.emailsTecnicos.map { it.trim().lowercase() }.toSet(),
        p.prazoDevolucao, p.intervaloAvisoAtraso, p.emailDti, p.exigirAssinatura,
    )

    @Bean
    fun rasto(pedidos: RepositorioPedidos, politica: Politica, relogio: Clock) = Rasto(pedidos, politica, relogio)

    @Bean
    fun guardaPosicao(locais: RepositorioLocais) = GuardaPosicao(locais)

    @Bean
    fun vistas(
        contas: RepositorioContas, equipamentos: RepositorioEquipamentos, locais: RepositorioLocais, pedidos: RepositorioPedidos,
        repasses: RepositorioRepasses, ajudas: RepositorioAjudas, relogio: Clock,
    ) = Vistas(contas, equipamentos, locais, pedidos, repasses, ajudas, relogio)

    @Bean
    fun servicoContas(
        contas: RepositorioContas, sessoes: RepositorioSessoes, cifra: CifraPalavraPasse, segredos: GeradorSegredos,
        google: VerificadorGoogle, transaccao: Transaccao, politica: Politica, relogio: Clock,
    ) = ServicoContas(contas, sessoes, cifra, segredos, google, transaccao, politica, relogio)

    @Bean
    fun servicoAssinaturas(chaves: RepositorioChaves, verificador: VerificadorAssinatura, segredos: GeradorSegredos, relogio: Clock) =
        ServicoAssinaturas(chaves, verificador, segredos, relogio)

    @Bean
    fun servicoLocais(locais: RepositorioLocais, segredos: GeradorSegredos, politica: Politica) = ServicoLocais(locais, segredos, politica)

    @Bean
    fun servicoRegistoPedido(
        pedidos: RepositorioPedidos, equipamentos: RepositorioEquipamentos, contas: RepositorioContas, segredos: GeradorSegredos,
        notificador: NotificadorPedidos, transaccao: Transaccao, posicoes: GuardaPosicao, rasto: Rasto, vistas: Vistas,
        politica: Politica, relogio: Clock,
    ) = ServicoRegistoPedido(pedidos, equipamentos, contas, segredos, notificador, transaccao, posicoes, rasto, vistas, politica, relogio)

    @Bean
    fun servicoLevantamento(
        pedidos: RepositorioPedidos, equipamentos: RepositorioEquipamentos, sessoes: RepositorioSessoes, segredos: GeradorSegredos,
        notificador: NotificadorPedidos, transaccao: Transaccao, posicoes: GuardaPosicao, rasto: Rasto, vistas: Vistas,
        politica: Politica, relogio: Clock,
    ) = ServicoLevantamento(pedidos, equipamentos, sessoes, segredos, notificador, transaccao, posicoes, rasto, vistas, politica, relogio)

    @Bean
    fun servicoDevolucao(
        pedidos: RepositorioPedidos, equipamentos: RepositorioEquipamentos, repasses: RepositorioRepasses, ajudas: RepositorioAjudas,
        notificador: NotificadorPedidos, transaccao: Transaccao, posicoes: GuardaPosicao, rasto: Rasto, vistas: Vistas,
        politica: Politica, relogio: Clock,
    ) = ServicoDevolucao(pedidos, equipamentos, repasses, ajudas, notificador, transaccao, posicoes, rasto, vistas, politica, relogio)

    @Bean
    fun servicoConsultas(
        pedidos: RepositorioPedidos, ajudas: RepositorioAjudas, locais: RepositorioLocais, chaves: RepositorioChaves,
        verificador: VerificadorAssinatura, vistas: Vistas, politica: Politica,
    ) = ServicoConsultas(pedidos, ajudas, locais, chaves, verificador, vistas, politica)

    @Bean
    fun servicoRepasse(
        pedidos: RepositorioPedidos, repasses: RepositorioRepasses, ajudas: RepositorioAjudas, contas: RepositorioContas,
        segredos: GeradorSegredos, notificador: NotificadorPedidos, transaccao: Transaccao, rasto: Rasto, vistas: Vistas, relogio: Clock,
    ) = ServicoRepasse(pedidos, repasses, ajudas, contas, segredos, notificador, transaccao, rasto, vistas, relogio)

    @Bean
    fun servicoAjuda(
        pedidos: RepositorioPedidos, repasses: RepositorioRepasses, ajudas: RepositorioAjudas, contas: RepositorioContas,
        segredos: GeradorSegredos, transaccao: Transaccao, rasto: Rasto, vistas: Vistas, relogio: Clock,
    ) = ServicoAjuda(pedidos, repasses, ajudas, contas, segredos, transaccao, rasto, vistas, relogio)

    @Bean
    fun servicoManutencao(
        pedidos: RepositorioPedidos, equipamentos: RepositorioEquipamentos, sessoes: RepositorioSessoes,
        idempotencia: RepositorioIdempotencia, correio: Correio, notificador: NotificadorPedidos, transaccao: Transaccao,
        rasto: Rasto, vistas: Vistas, politica: Politica, relogio: Clock,
    ) = ServicoManutencao(pedidos, equipamentos, sessoes, idempotencia, correio, notificador, transaccao, rasto, vistas, politica, relogio)

    @Bean
    fun servicoIdempotencia(respostas: RepositorioIdempotencia, transaccao: Transaccao, relogio: Clock) =
        ServicoIdempotencia(respostas, transaccao, relogio)
}
