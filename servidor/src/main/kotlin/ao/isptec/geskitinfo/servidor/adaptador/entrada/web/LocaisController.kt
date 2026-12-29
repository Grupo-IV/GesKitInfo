package ao.isptec.geskitinfo.servidor.adaptador.entrada.web

import ao.isptec.geskitinfo.servidor.aplicacao.porta.entrada.*
import ao.isptec.geskitinfo.servidor.dominio.Posicao
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

/** M7 e M21 a M24 (F8), e M25: lembretes por localização (F4). */
@RestController
class LocaisController(private val locais: GerirLocais, private val lembretes: ConsultarLembretes) {
    /** M7 (com `tipo=DTI`) e lista completa. */
    @GetMapping("/locais")
    fun listar(ctx: Contexto, @RequestParam tipo: String?) = ok(locais.listar(tipo?.opcao("tipo")).map { it.dto() })

    @GetMapping("/locais/{id}")
    fun detalhe(ctx: Contexto, @PathVariable id: String) = ok(locais.detalhe(id).dto())

    @PostMapping("/locais")
    fun criar(ctx: Contexto, @RequestBody d: LocalEntradaDto) = criado(locais.criar(ctx, d.dados()).dto())

    @PutMapping("/locais/{id}")
    fun alterar(ctx: Contexto, @PathVariable id: String, @RequestBody d: LocalEntradaDto) = ok(locais.alterar(ctx, id, d.dados()).dto())

    @DeleteMapping("/locais/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun apagar(ctx: Contexto, @PathVariable id: String) = locais.apagar(ctx, id)

    @GetMapping("/lembretes")
    fun lembretes(
        ctx: Contexto, @RequestParam lat: Double?, @RequestParam lng: Double?, @RequestParam precisao: Double?, @RequestParam ssids: List<String>?,
    ) = ok(lembretes.lembretes(ctx, Posicao(lat, lng, precisao, ssids.orEmpty())).let { l -> LembretesDto(l.local?.dto(), l.lembretes.map { it.dto() }) })
}
