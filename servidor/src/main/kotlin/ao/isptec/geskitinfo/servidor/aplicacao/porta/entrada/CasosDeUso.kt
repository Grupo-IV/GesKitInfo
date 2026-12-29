package ao.isptec.geskitinfo.servidor.aplicacao.porta.entrada

import ao.isptec.geskitinfo.servidor.aplicacao.porta.saida.RespostaHttp
import ao.isptec.geskitinfo.servidor.dominio.*
import java.time.Instant

/** Quem faz o pedido: resolvido a partir da sessão antes de chegar aos casos de uso. */
data class Contexto(val utilizador: Utilizador, val hashSid: String, val dispositivo: String, val prova: ProvaAssinatura? = null)

data class SessaoAberta(val sid: String, val utilizador: Utilizador, val expiraEm: Instant)

/** F1 */
interface RegistarUtilizador {
    fun areas(): List<Area>
    fun registar(email: String, areaId: String, palavraPasse: String, nome: String?): Utilizador
    fun registarComGoogle(idToken: String, areaId: String, dispositivo: String): SessaoAberta
}

/** F2 */
interface GerirSessoes {
    fun entrar(email: String, palavraPasse: String, dispositivo: String): SessaoAberta
    fun entrarComGoogle(idToken: String, dispositivo: String): SessaoAberta

    /** Valida a sessão e renova o prazo; lança SESSAO_INVALIDA. */
    fun autenticar(sid: String): Contexto
    fun sair(sid: String)
    fun colegas(ctx: Contexto): List<Utilizador>
}

/** Não-repúdio: chaves dos dispositivos e verificação de assinaturas. */
interface AssinarActos {
    fun registarChave(ctx: Contexto, chave: String): ChavePublica
    fun revogarChave(ctx: Contexto, chaveId: String)
    fun verificar(ctx: Contexto, prova: ProvaAssinatura)
}

/** F8 */
interface GerirLocais {
    fun listar(tipo: TipoLocal?): List<Local>
    fun detalhe(id: String): Local
    fun criar(ctx: Contexto, dados: DadosLocal): Local
    fun alterar(ctx: Contexto, id: String, dados: DadosLocal): Local
    fun apagar(ctx: Contexto, id: String)
}

data class DadosLocal(val nome: String, val lat: Double?, val lng: Double?, val raio: Int?, val ssids: List<String>)

data class PedidoRegistado(val pedido: Pedido, val qrToken: String)

data class EstadoActual(val pedido: Pedido, val solicitante: Utilizador?)

/** F3 — lado do técnico (M8 a M13). */
interface RegistarPedido {
    fun equipamento(codigo: String): Equipamento
    fun registar(ctx: Contexto, itens: List<String>, posicao: Posicao): PedidoRegistado
    fun alterarItens(ctx: Contexto, pedidoId: String, itens: List<String>, versao: Int): Pedido
    fun cancelar(ctx: Contexto, pedidoId: String, versao: Int): Pedido

    /** Estado actual, ou nulo se a versão ainda for [versaoConhecida]. */
    fun estadoSeMudou(ctx: Contexto, pedidoId: String, versaoConhecida: Int): EstadoActual?
    fun levantarEmNomeProprio(ctx: Contexto, pedidoId: String, versao: Int, posicao: Posicao): PedidoDetalhado
}

/** F3 — lado do solicitante (M14, M16 a M18). */
interface LevantarPedido {
    fun validarCodigo(ctx: Contexto, codigo: String?, qrToken: String?, posicao: Posicao): PedidoDetalhado
    fun relatarProblema(ctx: Contexto, pedidoId: String, equipamentoId: String, tipo: TipoProblema, descricao: String): RelatoProblema
    fun confirmar(ctx: Contexto, pedidoId: String, versao: Int, posicao: Posicao): PedidoDetalhado
    fun recusar(ctx: Contexto, pedidoId: String, versao: Int, motivo: String?): Pedido
}

/** F3 — recepção da devolução (M15). */
interface ReceberDevolucao {
    fun conferir(ctx: Contexto, codigo: String): PedidoDetalhado
    fun receber(ctx: Contexto, pedidoId: String, versao: Int, posicao: Posicao): PedidoDetalhado
}

data class ProblemaDetalhado(val relato: RelatoProblema, val autor: Utilizador)

data class PedidoDetalhado(
    val pedido: Pedido,
    val tecnico: Utilizador,
    val solicitante: Utilizador?,
    val responsavel: Utilizador?,
    val recebidoPor: Utilizador?,
    val local: Local?,
    val equipamentos: List<Equipamento>,
    val atrasado: Boolean,
    val eventos: List<Evento>,
    val problemas: List<ProblemaDetalhado>,
    val ajuda: AjudaDetalhada?,
    val repasse: Repasse?,
)

data class PedidoResumido(val pedido: Pedido, val responsavel: Utilizador?, val equipamentos: List<Equipamento>, val atrasado: Boolean)

data class ActoVerificado(val acto: ActoResponsabilidade, val autor: Utilizador, val integro: Boolean, val assinaturaValida: Boolean?)

/** F6 e F7. */
interface ConsultarPedidos {
    fun meus(ctx: Contexto): List<PedidoResumido>
    fun registadosPorMim(ctx: Contexto): List<PedidoResumido>
    fun detalhe(ctx: Contexto, pedidoId: String): PedidoDetalhado

    /** Auditoria: volta a verificar a cadeia de hashes e cada assinatura. */
    fun actos(ctx: Contexto, pedidoId: String): List<ActoVerificado>
}

data class RepasseDetalhado(val repasse: Repasse, val passante: Utilizador, val destinatario: Utilizador, val pedido: PedidoResumido)

data class MetadeOffline(
    val pedidoId: String, val codigo: String, val passanteId: String, val destinatarioId: String,
    val efectuadoEm: Instant, val local: String?,
)

/** F5 — online (mediado) e offline (comunicado depois). */
interface RepassarPedido {
    fun iniciar(ctx: Contexto, pedidoId: String, destinatarioId: String, versao: Int, local: String?): RepasseDetalhado
    fun consultar(ctx: Contexto, codigo: String): RepasseDetalhado
    fun confirmar(ctx: Contexto, codigo: String): PedidoDetalhado
    fun cancelar(ctx: Contexto, codigo: String)
    fun comunicarOffline(ctx: Contexto, metade: MetadeOffline): RepasseOffline
}

data class AjudaDetalhada(val ajuda: Ajuda, val solicitante: Utilizador, val ajudador: Utilizador)

data class AjudaRecebida(val ajuda: AjudaDetalhada, val pedido: PedidoResumido)

/** Roteamento de retransmissão. */
interface PedirAjuda {
    fun pedir(ctx: Contexto, pedidoId: String, ajudadorId: String): AjudaDetalhada
    fun recebidas(ctx: Contexto): List<AjudaRecebida>
    fun aceitar(ctx: Contexto, ajudaId: String): AjudaDetalhada
    fun recusar(ctx: Contexto, ajudaId: String): AjudaDetalhada
    fun cancelar(ctx: Contexto, ajudaId: String): AjudaDetalhada

    /** O solicitante confirma que os equipamentos voltaram às suas mãos. */
    fun confirmarDevolucao(ctx: Contexto, ajudaId: String): AjudaDetalhada
}

data class Lembrete(val pedido: PedidoResumido, val titulo: String, val mensagem: String)

data class Lembretes(val local: Local?, val lembretes: List<Lembrete>)

/** F4 */
interface ConsultarLembretes {
    fun lembretes(ctx: Contexto, posicao: Posicao): Lembretes
}

/** Tarefas periódicas. */
interface ManterPedidos {
    fun expirarCodigos(): Int
    fun avisarAtrasos(): Int
    fun limparDadosTemporarios()
}

/** Retransmissões: a mesma operação (X-Request-Id) executa-se uma só vez. */
interface ExecutarUmaVez {
    fun executar(requestId: String, utilizadorId: String?, impressao: String, operacao: () -> RespostaHttp): RespostaHttp
}
