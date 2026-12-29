package ao.isptec.geskitinfo.servidor.aplicacao.servico

import ao.isptec.geskitinfo.servidor.aplicacao.porta.entrada.*
import ao.isptec.geskitinfo.servidor.aplicacao.porta.saida.*
import ao.isptec.geskitinfo.servidor.dominio.*

/** F8: locais globais, geridos pelos técnicos e partilhados com todos os clientes. */
class ServicoLocais(
    private val locais: RepositorioLocais,
    private val segredos: GeradorSegredos,
    private val politica: Politica,
) : GerirLocais {
    override fun listar(tipo: TipoLocal?) = locais.todos(tipo)

    override fun detalhe(id: String) = locais.porId(id) ?: throw Erros.localInexistente()

    override fun criar(ctx: Contexto, dados: DadosLocal): Local {
        politica.exigirQuemEmpresta(ctx)
        return gravar(Local(segredos.id("loc"), "", TipoLocal.OUTRO, null, null, null, emptyList(), ctx.utilizador.nome), dados)
    }

    override fun alterar(ctx: Contexto, id: String, dados: DadosLocal): Local {
        politica.exigirQuemEmpresta(ctx)
        return gravar(detalhe(id), dados)
    }

    private fun gravar(base: Local, d: DadosLocal): Local {
        val local = base.copy(nome = d.nome.trim(), lat = d.lat, lng = d.lng, raio = d.raio, ssids = d.ssids.map(String::trim).distinct().sorted())
        local.camposInvalidos().let { if (it.isNotEmpty()) throw Erros.dadosInvalidos(*it.toTypedArray()) }
        locais.gravar(local)
        return local
    }

    override fun apagar(ctx: Contexto, id: String) {
        politica.exigirQuemEmpresta(ctx)
        if (detalhe(id).tipo == TipoLocal.DTI) throw Erros.localProtegido()
        locais.apagar(id)
    }
}
