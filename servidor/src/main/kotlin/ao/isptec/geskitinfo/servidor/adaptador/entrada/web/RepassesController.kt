package ao.isptec.geskitinfo.servidor.adaptador.entrada.web

import ao.isptec.geskitinfo.servidor.aplicacao.porta.entrada.*
import ao.isptec.geskitinfo.servidor.dominio.EstadoAjuda
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import java.time.temporal.ChronoUnit

/** M27 a M31: repasse (F5). M32 a M37: ajuda (roteamento de retransmissão). */
@RestController
class RepassesController(private val repasses: RepassarPedido, private val ajudas: PedirAjuda) {

    @PostMapping("/pedidos/{id}/repasses")
    fun iniciar(ctx: Contexto, @PathVariable id: String, @RequestBody d: NovoRepasseDto) =
        criado(repasses.iniciar(ctx, id, d.destinatarioId.texto("destinatarioId"), d.versao.exigir("versao"), d.local).dto())

    @GetMapping("/repasses/{codigo}")
    fun consultar(ctx: Contexto, @PathVariable codigo: String) = ok(repasses.consultar(ctx, codigo).dto())

    @PostMapping("/repasses/{codigo}/confirmacao")
    fun confirmar(ctx: Contexto, @PathVariable codigo: String) = ok(repasses.confirmar(ctx, codigo).dto())

    @DeleteMapping("/repasses/{codigo}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun cancelar(ctx: Contexto, @PathVariable codigo: String) = repasses.cancelar(ctx, codigo)

    @PostMapping("/repasses/offline")
    fun offline(ctx: Contexto, @RequestBody d: RepasseOfflineEntradaDto) = ok(
        repasses.comunicarOffline(
            ctx,
            MetadeOffline(
                d.pedidoId.texto("pedidoId", 40), d.codigo.texto("codigo", 40), d.passanteId.texto("passanteId", 40), d.destinatarioId.texto("destinatarioId", 40),
                d.efectuadoEm.exigir("efectuadoEm").toInstant().truncatedTo(ChronoUnit.MILLIS), d.local?.texto("local", 120),
            ),
        ).let { RepasseOfflineDto(it.pedidoId, it.codigo, it.estado) },
    )

    @PostMapping("/pedidos/{id}/ajudas")
    fun pedirAjuda(ctx: Contexto, @PathVariable id: String, @RequestBody d: NovaAjudaDto) =
        criado(ajudas.pedir(ctx, id, d.ajudadorId.texto("ajudadorId")).dto())

    /** O código do pedido, de que o Ajudador precisa no DTI, só aparece depois de aceitar. */
    @GetMapping("/ajudas")
    fun ajudasRecebidas(ctx: Contexto) = ok(
        ajudas.recebidas(ctx).map { AjudaRecebidaDto(it.ajuda.dto(), it.pedido.dto(), it.pedido.pedido.codigo.takeIf { _ -> it.ajuda.ajuda.estado == EstadoAjuda.ACEITE }) },
    )

    @PostMapping("/ajudas/{id}/aceitacao")
    fun aceitar(ctx: Contexto, @PathVariable id: String) = ok(ajudas.aceitar(ctx, id).dto())

    @PostMapping("/ajudas/{id}/recusa")
    fun recusar(ctx: Contexto, @PathVariable id: String) = ok(ajudas.recusar(ctx, id).dto())

    @PostMapping("/ajudas/{id}/devolucao")
    fun confirmarDevolucao(ctx: Contexto, @PathVariable id: String) = ok(ajudas.confirmarDevolucao(ctx, id).dto())

    @DeleteMapping("/ajudas/{id}")
    fun cancelarAjuda(ctx: Contexto, @PathVariable id: String) = ok(ajudas.cancelar(ctx, id).dto())
}
