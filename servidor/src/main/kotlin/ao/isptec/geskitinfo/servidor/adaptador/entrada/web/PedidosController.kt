package ao.isptec.geskitinfo.servidor.adaptador.entrada.web

import ao.isptec.geskitinfo.servidor.aplicacao.porta.entrada.*
import ao.isptec.geskitinfo.servidor.configuracao.Propriedades
import ao.isptec.geskitinfo.servidor.dominio.ErroNegocio
import ao.isptec.geskitinfo.servidor.dominio.Erros
import ao.isptec.geskitinfo.servidor.dominio.Posicao
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.context.request.async.DeferredResult

/** F3 (M8 a M18), F6 e F7. */
@RestController
class PedidosController(
    private val registo: RegistarPedido,
    private val levantamento: LevantarPedido,
    private val devolucao: ReceberDevolucao,
    private val consultas: ConsultarPedidos,
    private val espera: EsperaPedidos,
    private val propriedades: Propriedades,
) {
    data class RelatoDto(val relatoId: String)

    // ----- Técnico -----

    /** M8 */
    @GetMapping("/equipamentos/{codigo}")
    fun equipamento(ctx: Contexto, @PathVariable codigo: String) = ok(registo.equipamento(codigo).dto())

    /** M9 */
    @PostMapping("/pedidos")
    fun registar(ctx: Contexto, @RequestBody d: NovoPedidoDto) =
        criado(registo.registar(ctx, d.itens.orEmpty(), d.localizacao.exigir("localizacao").posicao()).let { (p, qr) ->
            PedidoCriadoDto(p.id, p.codigo, qr, p.versao, p.expiraEm.local(), p.dataDevolucao.local())
        })

    /** M10 */
    @PutMapping("/pedidos/{id}/itens")
    fun alterarItens(ctx: Contexto, @PathVariable id: String, @RequestBody d: ItensDto) =
        ok(registo.alterarItens(ctx, id, d.itens.orEmpty(), d.versao.exigir("versao")).versaoDto())

    /** M11 */
    @PostMapping("/pedidos/{id}/cancelar")
    fun cancelar(ctx: Contexto, @PathVariable id: String, @RequestBody d: VersaoDto) =
        ok(registo.cancelar(ctx, id, d.versao.exigir("versao")).versaoDto())

    /** M12: retém a resposta até o pedido mudar de versão ou se esgotar a espera (Figura 12). */
    @GetMapping("/pedidos/{id}/estado")
    fun estado(ctx: Contexto, @PathVariable id: String, @RequestParam versao: Int): DeferredResult<ResponseEntity<*>> {
        val resultado = DeferredResult<ResponseEntity<*>>(propriedades.esperaLonga.toMillis()) { ResponseEntity.noContent().build<Any>() }
        val verificar = {
            try {
                registo.estadoSeMudou(ctx, id, versao)?.let { (p, quem) ->
                    resultado.setResult(ok(EstadoDto(p.estado, p.versao, quem?.dto(), p.responsavelDesde?.local())))
                }
            } catch (e: ErroNegocio) {
                resultado.setErrorResult(e)
            }
            Unit
        }
        // Regista-se antes de verificar, para não perder uma mudança ocorrida entre os dois passos.
        resultado.onCompletion(espera.esperar(id, verificar))
        verificar()
        return resultado
    }

    /** M13 */
    @PostMapping("/pedidos/{id}/levantamento-proprio")
    fun levantarEmNomeProprio(ctx: Contexto, @PathVariable id: String, @RequestBody d: VersaoDto) =
        ok(registo.levantarEmNomeProprio(ctx, id, d.versao.exigir("versao"), d.posicao()).dto())

    // ----- Solicitante -----

    /** M14 */
    @GetMapping("/pedidos", params = ["codigo"])
    fun validarCodigo(
        ctx: Contexto, @RequestParam codigo: String, @RequestParam lat: Double?, @RequestParam lng: Double?,
        @RequestParam precisao: Double?, @RequestParam ssids: List<String>?,
    ) = ok(levantamento.validarCodigo(ctx, codigo, null, Posicao(lat, lng, precisao, ssids.orEmpty())).revisao())

    /** M14, com o conteúdo do QR */
    @GetMapping("/pedidos", params = ["qrToken", "!codigo"])
    fun validarQr(
        ctx: Contexto, @RequestParam qrToken: String, @RequestParam lat: Double?, @RequestParam lng: Double?,
        @RequestParam precisao: Double?, @RequestParam ssids: List<String>?,
    ) = ok(levantamento.validarCodigo(ctx, null, qrToken, Posicao(lat, lng, precisao, ssids.orEmpty())).revisao())

    /** M16 */
    @PostMapping("/pedidos/{id}/problemas")
    fun relatarProblema(ctx: Contexto, @PathVariable id: String, @RequestBody d: ProblemaDto) = criado(
        RelatoDto(levantamento.relatarProblema(ctx, id, d.equipId.texto("equipId"), d.tipo.opcao("tipo"), d.descricao.texto("descricao")).id),
    )

    /** M17 */
    @PostMapping("/pedidos/{id}/levantamento")
    fun levantar(ctx: Contexto, @PathVariable id: String, @RequestBody d: VersaoDto) =
        ok(levantamento.confirmar(ctx, id, d.versao.exigir("versao"), d.posicao()).levantado(propriedades.notaCuidados))

    /** M18 */
    @PostMapping("/pedidos/{id}/recusa")
    fun recusar(ctx: Contexto, @PathVariable id: String, @RequestBody d: VersaoDto) =
        ok(levantamento.recusar(ctx, id, d.versao.exigir("versao"), d.motivo?.texto("motivo")).versaoDto())

    // ----- Recepção -----

    /** M15a */
    @GetMapping("/devolucoes")
    fun conferirDevolucao(ctx: Contexto, @RequestParam codigo: String) = ok(devolucao.conferir(ctx, codigo).dto())

    /** M15b */
    @PostMapping("/pedidos/{id}/devolucao")
    fun receberDevolucao(ctx: Contexto, @PathVariable id: String, @RequestBody d: VersaoDto) =
        ok(devolucao.receber(ctx, id, d.versao.exigir("versao"), d.posicao()).dto())

    // ----- Consultas -----

    /** M19: histórico do próprio ou, com `papel=TECNICO`, os pedidos que registou no balcão. */
    @GetMapping("/pedidos", params = ["!codigo", "!qrToken"])
    fun listar(ctx: Contexto, @RequestParam papel: String?) = ok(
        when (papel?.uppercase()) {
            null, "SOLICITANTE" -> consultas.meus(ctx)
            "TECNICO" -> consultas.registadosPorMim(ctx)
            else -> throw Erros.dadosInvalidos("papel")
        }.map { it.dto(comCodigo = true) },
    )

    @GetMapping("/pedidos/{id}")
    fun detalhe(ctx: Contexto, @PathVariable id: String) = ok(consultas.detalhe(ctx, id).dto())

    @GetMapping("/pedidos/{id}/actos")
    fun actos(ctx: Contexto, @PathVariable id: String) = ok(consultas.actos(ctx, id).map { it.dto() })

    private fun VersaoDto.posicao() = localizacao.exigir("localizacao").posicao()
}
