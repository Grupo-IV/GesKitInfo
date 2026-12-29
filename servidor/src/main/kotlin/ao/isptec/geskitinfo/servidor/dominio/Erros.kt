package ao.isptec.geskitinfo.servidor.dominio

/** Classe do erro; o adaptador web traduz cada uma para um código HTTP. */
enum class ClasseErro { INVALIDO, NAO_AUTENTICADO, PROIBIDO, INEXISTENTE, CONFLITO, EXPIRADO, LIMITE, INDISPONIVEL }

/** Violação de uma regra de negócio. [codigo] é o motivo exacto que a app recebe em `erro.codigo`. */
class ErroNegocio(
    val codigo: String,
    val classe: ClasseErro,
    mensagem: String,
    val detalhes: Map<String, Any?> = emptyMap(),
) : RuntimeException(mensagem)

object Erros {
    fun dadosInvalidos(vararg campos: String) =
        ErroNegocio("DADOS_INVALIDOS", ClasseErro.INVALIDO, "Dados inválidos: ${campos.joinToString()}.", mapOf("campos" to campos.toList()))

    // Contas e sessões
    fun emailExiste() = ErroNegocio("EMAIL_EXISTE", ClasseErro.CONFLITO, "Email já registado.")
    fun credenciaisInvalidas() = ErroNegocio("CREDENCIAIS_INVALIDAS", ClasseErro.NAO_AUTENTICADO, "Email ou palavra-passe incorrectos.")
    fun tentativasExcedidas(segundos: Long) =
        ErroNegocio("TENTATIVAS_EXCEDIDAS", ClasseErro.LIMITE, "Demasiadas tentativas. Tente mais tarde.", mapOf("tentarApos" to segundos))
    fun sessaoInvalida() = ErroNegocio("SESSAO_INVALIDA", ClasseErro.NAO_AUTENTICADO, "Sessão expirada ou inexistente.")
    fun tokenInvalido() = ErroNegocio("TOKEN_INVALIDO", ClasseErro.NAO_AUTENTICADO, "Credencial Google inválida.")
    fun dominio() = ErroNegocio("DOMINIO", ClasseErro.PROIBIDO, "Só são aceites contas @isptec.co.ao.")
    fun contaInexistente() = ErroNegocio("CONTA_INEXISTENTE", ClasseErro.INEXISTENTE, "Conta ainda não registada.")
    fun googleNaoConfigurado() =
        ErroNegocio("GOOGLE_NAO_CONFIGURADO", ClasseErro.INDISPONIVEL, "O acesso com Google não está configurado neste servidor.")

    // Permissões e posição
    fun perfil() = ErroNegocio("PERFIL", ClasseErro.PROIBIDO, "O seu perfil não permite esta operação.")
    fun semPermissao(mensagem: String) = ErroNegocio("SEM_PERMISSAO", ClasseErro.PROIBIDO, mensagem)
    fun foraDoRaio() = ErroNegocio("FORA_DO_RAIO", ClasseErro.PROIBIDO, "Esta operação só é possível no DTI.")
    fun codigoNaoValidado() =
        ErroNegocio("CODIGO_NAO_VALIDADO", ClasseErro.PROIBIDO, "Leia primeiro o código do pedido no ecrã do técnico.")
    fun assinaturaEmFalta() = ErroNegocio("ASSINATURA_EM_FALTA", ClasseErro.PROIBIDO, "Este acto tem de ser assinado digitalmente.")
    fun assinaturaInvalida() = ErroNegocio("ASSINATURA_INVALIDA", ClasseErro.NAO_AUTENTICADO, "A assinatura digital não confere.")

    // Equipamentos e locais
    fun equipInexistente(codigos: List<String>) =
        ErroNegocio("EQUIP_INEXISTENTE", ClasseErro.INEXISTENTE, "Equipamento não encontrado.", mapOf("itens" to codigos))
    fun equipIndisponivel(ids: List<String>) =
        ErroNegocio("EQUIP_INDISPONIVEL", ClasseErro.CONFLITO, "Equipamento reservado noutro pedido.", mapOf("itens" to ids))
    fun localInexistente() = ErroNegocio("LOCAL_INEXISTENTE", ClasseErro.INEXISTENTE, "Local não encontrado.")
    fun localProtegido() = ErroNegocio("LOCAL_PROTEGIDO", ClasseErro.CONFLITO, "O local do DTI não pode ser eliminado.")

    // Pedidos
    fun pedidoInexistente() = ErroNegocio("PEDIDO_INEXISTENTE", ClasseErro.INEXISTENTE, "Pedido não encontrado.")
    fun codigoInvalido() = ErroNegocio("CODIGO_INVALIDO", ClasseErro.INEXISTENTE, "Não há nenhum pedido com esse código.")
    fun pedidoAlterado(versaoActual: Int) =
        ErroNegocio("PEDIDO_ALTERADO", ClasseErro.CONFLITO, "O pedido foi alterado entretanto.", mapOf("versaoActual" to versaoActual))
    fun jaLevantado() = ErroNegocio("JA_LEVANTADO", ClasseErro.CONFLITO, "O pedido já foi levantado.")
    fun naoLevantado() = ErroNegocio("NAO_LEVANTADO", ClasseErro.CONFLITO, "O pedido ainda não foi levantado.")
    fun jaDevolvido() = ErroNegocio("JA_DEVOLVIDO", ClasseErro.CONFLITO, "O pedido já foi devolvido.")
    fun pedidoCancelado() = ErroNegocio("PEDIDO_CANCELADO", ClasseErro.CONFLITO, "O pedido foi cancelado pelo técnico.")
    fun pedidoRecusado() = ErroNegocio("PEDIDO_RECUSADO", ClasseErro.CONFLITO, "O pedido foi recusado pelo solicitante.")
    fun expirado() = ErroNegocio("EXPIRADO", ClasseErro.EXPIRADO, "O código do pedido expirou.")

    // Repasse e ajuda
    fun repasseInexistente() = ErroNegocio("REPASSE_INEXISTENTE", ClasseErro.INEXISTENTE, "Código de repasse inválido ou já utilizado.")
    fun repasseActivo() = ErroNegocio("REPASSE_ACTIVO", ClasseErro.CONFLITO, "Há um repasse por confirmar. Cancele-o primeiro.")
    fun repasseDivergente() =
        ErroNegocio("REPASSE_DIVERGENTE", ClasseErro.CONFLITO, "Os dados não coincidem com os comunicados pela outra parte.")
    fun ajudaInexistente() = ErroNegocio("AJUDA_INEXISTENTE", ClasseErro.INEXISTENTE, "Pedido de ajuda não encontrado.")
    fun ajudaActiva() = ErroNegocio("AJUDA_ACTIVA", ClasseErro.CONFLITO, "Há uma ajuda em curso para este pedido.")
    fun ajudaEstado(estado: EstadoAjuda) =
        ErroNegocio("AJUDA_ESTADO", ClasseErro.CONFLITO, "A ajuda está no estado $estado.", mapOf("estado" to estado.name))

    // Protocolo
    fun requestIdEmFalta() = ErroNegocio("REQUEST_ID_INVALIDO", ClasseErro.INVALIDO, "O cabeçalho X-Request-Id (UUID) é obrigatório.")
    fun requestIdReutilizado() =
        ErroNegocio("REQUEST_ID_REUTILIZADO", ClasseErro.CONFLITO, "O X-Request-Id já foi usado noutra operação.")
}
