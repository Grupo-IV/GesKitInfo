package ao.isptec.geskitinfo.servidor.aplicacao.porta.saida

import ao.isptec.geskitinfo.servidor.dominio.*
import java.time.Instant

/** Executa um bloco numa transacção; uma excepção desfaz tudo. */
interface Transaccao {
    fun <T> executar(bloco: () -> T): T

    /** Como [executar], mas confirma só se [confirmar] aceitar o resultado. */
    fun <T> executarSe(confirmar: (T) -> Boolean, bloco: () -> T): T
}

interface RepositorioContas {
    fun areas(): List<Area>
    fun porId(id: String): Utilizador?
    fun porEmail(email: String): Utilizador?

    /** Como [porEmail], mas bloqueia a linha até ao fim da transacção. */
    fun bloquearPorEmail(email: String): Utilizador?
    fun porGoogleSub(sub: String): Utilizador?
    fun todos(): List<Utilizador>

    /** Devolve `false` se o email já existir. */
    fun criar(u: Utilizador): Boolean
    fun actualizar(u: Utilizador)
}

interface RepositorioSessoes {
    fun criar(s: Sessao)
    fun porHash(hashSid: String): Sessao?
    fun renovar(hashSid: String, expiraEm: Instant)
    fun apagar(hashSid: String)
    fun apagarExpiradas(agora: Instant)

    /** Conta mais uma introdução manual de código e devolve o total na janela de um minuto (M14). */
    fun contarTentativaCodigo(hashSid: String, agora: Instant): Int
}

interface RepositorioChaves {
    fun criar(c: ChavePublica)
    fun porId(id: String): ChavePublica?
    fun revogar(id: String, agora: Instant)
}

interface RepositorioEquipamentos {
    fun porCodigo(codigo: String): Equipamento?
    fun porIds(ids: Collection<String>): List<Equipamento>

    /** Bloqueia as linhas, sempre pela mesma ordem para não haver bloqueios cruzados. */
    fun bloquear(ids: Collection<String>): List<Equipamento>
    fun mudarEstado(ids: Collection<String>, estado: EstadoEquipamento)
}

interface RepositorioLocais {
    fun todos(tipo: TipoLocal? = null): List<Local>
    fun porId(id: String): Local?
    fun gravar(l: Local)
    fun apagar(id: String)
}

interface RepositorioPedidos {
    fun proximoId(): String
    fun criar(p: Pedido)
    fun actualizar(p: Pedido)
    fun porId(id: String): Pedido?

    /** Bloqueia a linha do pedido até ao fim da transacção (invariante I3). */
    fun bloquear(id: String): Pedido?

    /** Pedido activo com esse código ou, na falta dele, o mais recente que o usou. */
    fun porCodigo(codigo: String): Pedido?
    fun porHashQrToken(hash: String): Pedido?
    fun codigoEmUso(codigo: String): Boolean

    /** Pedidos em que o utilizador é ou foi parte (solicitante, responsável ou passante). */
    fun doUtilizador(utilizadorId: String): List<Pedido>
    fun registadosPor(tecnicoId: String): List<Pedido>
    fun porResponsavel(utilizadorId: String): List<Pedido>
    fun codigosCaducados(agora: Instant): List<String>
    fun atrasadosSemAvisoDesde(agora: Instant, avisadosAntesDe: Instant): List<Pedido>
    fun marcarAvisoAtraso(id: String, agora: Instant)

    /** Regista que o utilizador leu o código do pedido (M14), o que o autoriza a M16–M18. */
    fun registarLeitura(pedidoId: String, utilizadorId: String)
    fun leuCodigo(pedidoId: String, utilizadorId: String): Boolean

    fun acrescentarEvento(e: Evento)
    fun eventos(pedidoId: String): List<Evento>
    fun acrescentarProblema(r: RelatoProblema)
    fun problemas(pedidoId: String): List<RelatoProblema>
    fun acrescentarActo(a: ActoResponsabilidade)
    fun actos(pedidoId: String): List<ActoResponsabilidade>
}

interface RepositorioRepasses {
    fun criar(r: Repasse)
    fun porCodigo(codigo: String): Repasse?
    fun activoDoPedido(pedidoId: String): Repasse?
    fun mudarEstado(codigo: String, estado: EstadoRepasse)
    fun offline(pedidoId: String, codigo: String): RepasseOffline?
    fun offlineEmEspera(pedidoId: String): List<RepasseOffline>
    fun gravarOffline(r: RepasseOffline)
}

interface RepositorioAjudas {
    fun criar(a: Ajuda)
    fun actualizar(a: Ajuda)
    fun porId(id: String): Ajuda?
    fun activaDoPedido(pedidoId: String): Ajuda?
    fun ultimaDoPedido(pedidoId: String): Ajuda?
    fun doAjudador(utilizadorId: String): List<Ajuda>
}

/** Resposta já dada a um X-Request-Id. */
data class RespostaHttp(val codigo: Int, val corpo: String)

data class RespostaIdempotente(val impressao: String, val resposta: RespostaHttp)

interface RepositorioIdempotencia {
    fun procurar(requestId: String, utilizadorId: String?, agora: Instant): RespostaIdempotente?
    fun guardar(requestId: String, utilizadorId: String?, r: RespostaIdempotente, expiraEm: Instant)
    fun apagarExpiradas(agora: Instant)
}

interface CifraPalavraPasse {
    fun cifrar(palavraPasse: String): String
    fun confere(palavraPasse: String, hash: String): Boolean
}

interface GeradorSegredos {
    /** 128 bits de um gerador criptográfico (sid, qrToken). */
    fun token(): String
    fun seisDigitos(): String
    fun id(prefixo: String): String
}

data class IdentidadeGoogle(val sub: String, val email: String, val nome: String?)

interface VerificadorGoogle {
    /** Verifica assinatura, destinatário, validade e email verificado. */
    fun verificar(idToken: String): IdentidadeGoogle
}

interface VerificadorAssinatura {
    fun chaveValida(chave: String): Boolean
    fun confere(chave: String, mensagem: String, assinatura: String): Boolean
}

/** Acorda quem espera por um pedido (long polling M12), depois de a transacção confirmar. */
interface NotificadorPedidos {
    fun pedidoAlterado(pedidoId: String)
}

interface Correio {
    fun enviar(para: List<String>, assunto: String, texto: String)
}
