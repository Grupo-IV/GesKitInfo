package ao.isptec.geskitinfo.servidor.adaptador.entrada.web

import ao.isptec.geskitinfo.servidor.aplicacao.porta.entrada.*
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

/** M1 a M6 (F1, F2), lista de colegas e chaves de assinatura. */
@RestController
class ContasController(
    private val registo: RegistarUtilizador,
    private val sessoes: GerirSessoes,
    private val assinaturas: AssinarActos,
) {
    data class AreasDto(val areas: List<AreaDto>)

    /** M1 */
    @GetMapping("/areas")
    fun areas() = ok(AreasDto(registo.areas().map { AreaDto(it.id, it.nome) }))

    /** M2 */
    @PostMapping("/utilizadores")
    fun registar(@RequestBody d: RegistoDto) =
        criado(registo.registar(d.email.orEmpty(), d.area.orEmpty(), d.palavraPasse.orEmpty(), d.nome).let { ContaDto(it.id, it.perfil) })

    /** M3 */
    @PostMapping("/utilizadores/google")
    fun registarComGoogle(@RequestBody d: GoogleDto) =
        criado(registo.registarComGoogle(d.idToken.texto("idToken", 8000), d.area.texto("area"), dispositivo(d.dispositivo)).dto())

    /** M4 */
    @PostMapping("/sessoes")
    fun entrar(@RequestBody d: LoginDto) =
        criado(sessoes.entrar(d.email.texto("email", 120), d.palavraPasse.texto("palavraPasse", 128), dispositivo(d.dispositivo)).dto())

    /** M5 */
    @PostMapping("/sessoes/google")
    fun entrarComGoogle(@RequestBody d: GoogleDto) =
        criado(sessoes.entrarComGoogle(d.idToken.texto("idToken", 8000), dispositivo(d.dispositivo)).dto())

    /** M6: sempre 204, mesmo sem sessão válida. */
    @DeleteMapping("/sessoes/actual")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun sair(@RequestHeader("Authorization", required = false) autorizacao: String?) {
        lerSid(autorizacao)?.let(sessoes::sair)
    }

    /** M26: possíveis destinatários de um repasse ou de um pedido de ajuda. */
    @GetMapping("/utilizadores")
    fun colegas(ctx: Contexto) = ok(sessoes.colegas(ctx).map { it.dto() })

    /** M38 */
    @PostMapping("/chaves")
    fun registarChave(ctx: Contexto, @RequestBody d: ChaveDto) =
        criado(ChaveRegistadaDto(assinaturas.registarChave(ctx, d.chavePublica.texto("chavePublica", 1000)).id))

    /** M39 */
    @DeleteMapping("/chaves/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun revogarChave(ctx: Contexto, @PathVariable id: String) = assinaturas.revogarChave(ctx, id)

    private fun dispositivo(d: String?) = d?.trim()?.take(120)?.ifEmpty { null } ?: "desconhecido"
}
