package ao.isptec.geskitinfo.servidor.aplicacao.servico

import ao.isptec.geskitinfo.servidor.aplicacao.porta.entrada.*
import ao.isptec.geskitinfo.servidor.aplicacao.porta.saida.*
import ao.isptec.geskitinfo.servidor.dominio.*
import java.time.Clock

/** F1 e F2: registo, log in, sessões e log out (Figuras 4 a 8). */
class ServicoContas(
    private val contas: RepositorioContas,
    private val sessoes: RepositorioSessoes,
    private val cifra: CifraPalavraPasse,
    private val segredos: GeradorSegredos,
    private val google: VerificadorGoogle,
    private val transaccao: Transaccao,
    private val politica: Politica,
    private val relogio: Clock,
) : RegistarUtilizador, GerirSessoes {

    /** Comparado quando o email não existe, para o tempo de resposta não o revelar. */
    private val hashFicticio by lazy { cifra.cifrar(segredos.token()) }

    override fun areas() = contas.areas()

    override fun registar(email: String, areaId: String, palavraPasse: String, nome: String?): Utilizador {
        val normalizado = RegrasConta.normalizarEmail(email)
        val invalidos = buildList {
            if (!RegrasConta.emailInstitucional(normalizado)) add("email")
            if (contas.areas().none { it.id == areaId }) add("area")
            if (!RegrasConta.palavraPasseForte(palavraPasse)) add("palavraPasse")
            if (nome != null && (nome.isBlank() || nome.length > 120)) add("nome")
        }
        if (invalidos.isNotEmpty()) throw Erros.dadosInvalidos(*invalidos.toTypedArray())
        if (contas.porEmail(normalizado) != null) throw Erros.emailExiste()
        return criar(normalizado, areaId, nome, cifra.cifrar(palavraPasse), null)
    }

    override fun registarComGoogle(idToken: String, areaId: String, dispositivo: String): SessaoAberta {
        val quem = identidade(idToken)
        if (contas.areas().none { it.id == areaId }) throw Erros.dadosInvalidos("area")
        return transaccao.executar { abrir(criar(quem.email, areaId, quem.nome, null, quem.sub), dispositivo) }
    }

    private fun criar(email: String, areaId: String, nome: String?, hash: String?, sub: String?): Utilizador {
        val u = Utilizador(
            id = segredos.id("u"),
            email = email,
            nome = nome?.trim() ?: RegrasConta.nomeAPartirDoEmail(email),
            areaId = areaId,
            perfil = if (email in politica.emailsTecnicos) Perfil.TECNICO else Perfil.SOLICITANTE,
            hashPalavraPasse = hash,
            googleSub = sub,
            criadoEm = relogio.instant(),
        )
        if (!contas.criar(u)) throw Erros.emailExiste()
        return u
    }

    override fun entrar(email: String, palavraPasse: String, dispositivo: String): SessaoAberta {
        val normalizado = RegrasConta.normalizarEmail(email)
        val conhecido = contas.porEmail(normalizado)
        conhecido?.let(::exigirDesbloqueado)
        // O Argon2id é lento de propósito: calcula-se antes de bloquear a linha.
        val confere = cifra.confere(palavraPasse, conhecido?.hashPalavraPasse ?: hashFicticio)
        if (conhecido?.hashPalavraPasse == null) throw Erros.credenciaisInvalidas()

        // A contagem de falhas tem de ficar gravada; por isso o erro só é lançado depois de confirmar.
        val aberta = transaccao.executar {
            val u = checkNotNull(contas.bloquearPorEmail(normalizado))
            exigirDesbloqueado(u)
            if (confere) {
                u.comLoginValido().let { contas.actualizar(it); abrir(it, dispositivo) }
            } else {
                contas.actualizar(u.comFalhaDeLogin(relogio.instant()))
                null
            }
        }
        if (aberta != null) return aberta
        contas.porEmail(normalizado)?.let(::exigirDesbloqueado)
        throw Erros.credenciaisInvalidas()
    }

    private fun exigirDesbloqueado(u: Utilizador) {
        val agora = relogio.instant()
        if (u.bloqueado(agora)) throw Erros.tentativasExcedidas(maxOf(1, (u.bloqueadoAte!!.toEpochMilli() - agora.toEpochMilli() + 999) / 1000))
    }

    override fun entrarComGoogle(idToken: String, dispositivo: String): SessaoAberta {
        val quem = identidade(idToken)
        return transaccao.executar {
            val u = contas.porGoogleSub(quem.sub)
                ?: contas.porEmail(quem.email)?.copy(googleSub = quem.sub)?.also(contas::actualizar)
                ?: throw Erros.contaInexistente()
            abrir(u, dispositivo)
        }
    }

    private fun identidade(idToken: String): IdentidadeGoogle {
        val quem = google.verificar(idToken).let { it.copy(email = RegrasConta.normalizarEmail(it.email)) }
        if (!RegrasConta.emailInstitucional(quem.email)) throw Erros.dominio()
        return quem
    }

    private fun abrir(u: Utilizador, dispositivo: String): SessaoAberta {
        val sid = segredos.token()
        val agora = relogio.instant()
        val sessao = Sessao(sha256(sid), u.id, dispositivo, agora, agora + Sessao.VALIDADE)
        sessoes.criar(sessao)
        return SessaoAberta(sid, u, sessao.expiraEm)
    }

    override fun autenticar(sid: String): Contexto {
        val agora = relogio.instant()
        val sessao = sessoes.porHash(sha256(sid))?.takeIf { it.expiraEm > agora } ?: throw Erros.sessaoInvalida()
        val utilizador = contas.porId(sessao.utilizadorId) ?: throw Erros.sessaoInvalida()
        sessoes.renovar(sessao.hashSid, agora + Sessao.VALIDADE)
        return Contexto(utilizador, sessao.hashSid, sessao.dispositivo)
    }

    override fun sair(sid: String) = sessoes.apagar(sha256(sid))

    override fun colegas(ctx: Contexto) = contas.todos().filter { it.id != ctx.utilizador.id }
}
