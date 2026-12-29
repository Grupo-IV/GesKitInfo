package ao.isptec.geskitinfo.servidor.aplicacao.servico

import ao.isptec.geskitinfo.servidor.aplicacao.porta.entrada.*
import ao.isptec.geskitinfo.servidor.aplicacao.porta.saida.*
import ao.isptec.geskitinfo.servidor.dominio.*
import java.time.Clock

/** Não-repúdio: cada dispositivo regista a sua chave pública e assina os actos. */
class ServicoAssinaturas(
    private val chaves: RepositorioChaves,
    private val verificador: VerificadorAssinatura,
    private val segredos: GeradorSegredos,
    private val relogio: Clock,
) : AssinarActos {

    override fun registarChave(ctx: Contexto, chave: String): ChavePublica {
        if (!verificador.chaveValida(chave)) throw Erros.dadosInvalidos("chavePublica")
        return ChavePublica(segredos.id("k"), ctx.utilizador.id, chave, ctx.dispositivo, relogio.instant()).also(chaves::criar)
    }

    override fun revogarChave(ctx: Contexto, chaveId: String) {
        val c = chaves.porId(chaveId)
        if (c?.utilizadorId != ctx.utilizador.id) throw Erros.semPermissao("Só pode revogar as suas chaves.")
        chaves.revogar(chaveId, relogio.instant())
    }

    override fun verificar(ctx: Contexto, prova: ProvaAssinatura) {
        val c = chaves.porId(prova.chaveId)
        val valida = c != null && c.utilizadorId == ctx.utilizador.id && c.revogadaEm == null &&
            verificador.confere(c.chave, prova.mensagem, prova.assinatura)
        if (!valida) throw Erros.assinaturaInvalida()
    }
}
