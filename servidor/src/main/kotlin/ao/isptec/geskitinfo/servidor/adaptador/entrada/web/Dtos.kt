package ao.isptec.geskitinfo.servidor.adaptador.entrada.web

import ao.isptec.geskitinfo.servidor.aplicacao.porta.entrada.*
import ao.isptec.geskitinfo.servidor.dominio.*
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneId

private val LUANDA = ZoneId.of("Africa/Luanda")
internal fun Instant.local(): OffsetDateTime = atZone(LUANDA).toOffsetDateTime()

// ----- Entrada. Os campos são anuláveis para se poder responder com a lista dos que faltam. -----

internal fun <T : Any> T?.exigir(campo: String): T = this ?: throw Erros.dadosInvalidos(campo)

internal fun String?.texto(campo: String, maximo: Int = 500): String =
    this?.trim()?.takeIf { it.isNotEmpty() && it.length <= maximo } ?: throw Erros.dadosInvalidos(campo)

internal inline fun <reified E : Enum<E>> String?.opcao(campo: String): E =
    enumValues<E>().firstOrNull { it.name == this?.trim()?.uppercase() } ?: throw Erros.dadosInvalidos(campo)

data class LocalizacaoDto(val lat: Double?, val lng: Double?, val precisao: Double?, val ssids: List<String>?) {
    fun posicao() = Posicao(lat, lng, precisao, ssids.orEmpty())
}

data class RegistoDto(val email: String?, val area: String?, val palavraPasse: String?, val nome: String?)
data class GoogleDto(val idToken: String?, val area: String?, val dispositivo: String?)
data class LoginDto(val email: String?, val palavraPasse: String?, val dispositivo: String?)
data class ChaveDto(val chavePublica: String?)
data class LocalEntradaDto(val nome: String?, val lat: Double?, val lng: Double?, val raio: Int?, val ssids: List<String>?) {
    fun dados() = DadosLocal(nome.texto("nome", 120), lat, lng, raio, ssids.orEmpty())
}
data class NovoPedidoDto(val itens: List<String>?, val localizacao: LocalizacaoDto?)
data class ItensDto(val itens: List<String>?, val versao: Int?)
data class VersaoDto(val versao: Int?, val localizacao: LocalizacaoDto?, val motivo: String?)
data class ProblemaDto(val equipId: String?, val tipo: String?, val descricao: String?)
data class NovoRepasseDto(val destinatarioId: String?, val versao: Int?, val local: String?)
data class RepasseOfflineEntradaDto(
    val pedidoId: String?, val codigo: String?, val passanteId: String?, val destinatarioId: String?, val efectuadoEm: OffsetDateTime?, val local: String?,
)
data class NovaAjudaDto(val ajudadorId: String?)

// ----- Saída -----

data class AreaDto(val id: String, val nome: String)
data class ContaDto(val id: String, val perfil: Perfil)
data class SessaoDto(val sessionId: String, val perfil: Perfil, val id: String, val nome: String, val email: String, val area: String, val expiraEm: OffsetDateTime)
data class PessoaDto(val id: String, val nome: String, val area: String)
data class ChaveRegistadaDto(val chaveId: String)
data class LocalDto(val id: String, val nome: String, val tipo: TipoLocal, val lat: Double?, val lng: Double?, val raio: Int?, val ssids: List<String>, val criadoPor: String?)
data class EquipamentoDto(
    val id: String, val codigo: String, val nome: String, val tipo: String, val categoria: String, val descricao: String, val numeroSerie: String,
    val estado: EstadoEquipamento,
)
data class PedidoCriadoDto(val pedidoId: String, val codigo: String, val qrToken: String, val versao: Int, val expiraEm: OffsetDateTime, val dataDevolucao: OffsetDateTime)
data class VersaoActualDto(val pedidoId: String, val estado: EstadoPedido, val versao: Int)
data class EstadoDto(val estado: EstadoPedido, val versao: Int, val solicitante: PessoaDto?, val dataHora: OffsetDateTime?)
data class DevolucaoPrevistaDto(val data: OffsetDateTime, val local: String?)
data class RevisaoDto(
    val pedidoId: String, val codigo: String, val versao: Int, val tecnico: String, val itens: List<EquipamentoDto>, val devolucao: DevolucaoPrevistaDto,
    val expiraEm: OffsetDateTime,
)
data class LevantadoDto(
    val pedidoId: String, val versao: Int, val codigo: String, val dataDevolucao: OffsetDateTime, val local: String?, val tecnico: String, val notaCuidados: String,
)
data class EventoDto(val tipo: TipoEvento, val titulo: String, val descricao: String, val dataHora: OffsetDateTime)
data class ProblemaRelatadoDto(val id: String, val equipId: String, val tipo: TipoProblema, val descricao: String, val autor: String, val dataHora: OffsetDateTime)
data class AjudaDto(val id: String, val pedidoId: String, val estado: EstadoAjuda, val solicitante: PessoaDto, val ajudador: PessoaDto, val criadaEm: OffsetDateTime)
data class RepasseActivoDto(val codigo: String, val passanteId: String, val destinatarioId: String, val local: String?, val criadoEm: OffsetDateTime)
data class PedidoResumoDto(
    val pedidoId: String, val estado: EstadoPedido, val versao: Int, val entrega: String?, val responsavel: PessoaDto?,
    val itens: List<EquipamentoDto>, val criadoEm: OffsetDateTime, val dataDevolucao: OffsetDateTime,
    /** Só na lista do próprio (M19): no repasse e na ajuda, a outra parte ainda não o pode ver. */
    val codigo: String? = null,
)
data class PedidoDto(
    val pedidoId: String, val codigo: String, val estado: EstadoPedido, val versao: Int, val entrega: String?, val nomeProprio: Boolean,
    val tecnico: PessoaDto, val solicitante: PessoaDto?, val responsavel: PessoaDto?, val recebidoPor: PessoaDto?,
    val criadoEm: OffsetDateTime, val expiraEm: OffsetDateTime, val dataDevolucao: OffsetDateTime, val devolvidoEm: OffsetDateTime?, val local: String?,
    val itens: List<EquipamentoDto>, val eventos: List<EventoDto>, val problemas: List<ProblemaRelatadoDto>, val ajuda: AjudaDto?, val repasse: RepasseActivoDto?,
)
data class ActoDto(
    val ordem: Int, val tipo: TipoActo, val utilizador: PessoaDto, val dataHora: OffsetDateTime, val dispositivo: String, val lat: Double?, val lng: Double?,
    val chaveId: String?, val hash: String, val integro: Boolean, val assinaturaValida: Boolean?,
)
data class RepasseDto(val codigo: String, val passante: PessoaDto, val destinatario: PessoaDto, val local: String?, val criadoEm: OffsetDateTime, val pedido: PedidoResumoDto)
data class RepasseOfflineDto(val pedidoId: String, val codigo: String, val estado: EstadoRepasseOffline)
data class AjudaRecebidaDto(val ajuda: AjudaDto, val pedido: PedidoResumoDto, val codigo: String?)
data class LembreteDto(val nivel: String, val titulo: String, val mensagem: String, val pedido: PedidoResumoDto)
data class LembretesDto(val local: LocalDto?, val lembretes: List<LembreteDto>)

internal fun SessaoAberta.dto() = SessaoDto(sid, utilizador.perfil, utilizador.id, utilizador.nome, utilizador.email, utilizador.areaId, expiraEm.local())
internal fun Utilizador.dto() = PessoaDto(id, nome, areaId)
internal fun Local.dto() = LocalDto(id, nome, tipo, lat, lng, raio, ssids, criadoPor)
internal fun Equipamento.dto() = EquipamentoDto(id, codigo, nome, tipo, categoria, descricao, numeroSerie, estado)
internal fun Pedido.versaoDto() = VersaoActualDto(id, estado, versao)
internal fun PedidoDetalhado.revisao() = RevisaoDto(
    pedido.id, pedido.codigo, pedido.versao, tecnico.nome, equipamentos.map { it.dto() }, DevolucaoPrevistaDto(pedido.dataDevolucao.local(), local?.nome), pedido.expiraEm.local(),
)
internal fun PedidoDetalhado.levantado(nota: String) =
    LevantadoDto(pedido.id, pedido.versao, pedido.codigo, pedido.dataDevolucao.local(), local?.nome, tecnico.nome, nota)
internal fun AjudaDetalhada.dto() = AjudaDto(ajuda.id, ajuda.pedidoId, ajuda.estado, solicitante.dto(), ajudador.dto(), ajuda.criadaEm.local())

/** NORMAL ou ATRASADA; só faz sentido com os equipamentos emprestados. */
private fun entrega(p: Pedido, atrasado: Boolean) = if (p.estado.activo && p.estado.levantado) (if (atrasado) "ATRASADA" else "NORMAL") else null

internal fun PedidoResumido.dto(comCodigo: Boolean = false) = PedidoResumoDto(
    pedido.id, pedido.estado, pedido.versao, entrega(pedido, atrasado), responsavel?.dto(), equipamentos.map { it.dto() },
    pedido.criadoEm.local(), pedido.dataDevolucao.local(), pedido.codigo.takeIf { comCodigo },
)
internal fun PedidoDetalhado.dto() = PedidoDto(
    pedido.id, pedido.codigo, pedido.estado, pedido.versao, entrega(pedido, atrasado), pedido.nomeProprio,
    tecnico.dto(), solicitante?.dto(), responsavel?.dto(), recebidoPor?.dto(),
    pedido.criadoEm.local(), pedido.expiraEm.local(), pedido.dataDevolucao.local(), pedido.devolvidoEm?.local(), local?.nome,
    equipamentos.map { it.dto() },
    eventos.map { EventoDto(it.tipo, it.titulo, it.descricao, it.dataHora.local()) },
    problemas.map { ProblemaRelatadoDto(it.relato.id, it.relato.equipamentoId, it.relato.tipo, it.relato.descricao, it.autor.nome, it.relato.dataHora.local()) },
    ajuda?.dto(), repasse?.let { RepasseActivoDto(it.codigo, it.passanteId, it.destinatarioId, it.local, it.criadoEm.local()) },
)
internal fun ActoVerificado.dto() = ActoDto(
    acto.ordem, acto.tipo, autor.dto(), acto.dataHora.local(), acto.dispositivo, acto.lat, acto.lng, acto.prova?.chaveId, acto.hash, integro, assinaturaValida,
)
internal fun RepasseDetalhado.dto() = RepasseDto(repasse.codigo, passante.dto(), destinatario.dto(), repasse.local, repasse.criadoEm.local(), pedido.dto())
internal fun Lembrete.dto() = LembreteDto(if (pedido.atrasado) "ATRASADA" else "INFO", titulo, mensagem, pedido.dto())
