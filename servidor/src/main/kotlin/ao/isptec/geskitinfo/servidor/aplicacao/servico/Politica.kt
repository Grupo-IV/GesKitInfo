package ao.isptec.geskitinfo.servidor.aplicacao.servico

import ao.isptec.geskitinfo.servidor.dominio.Perfil
import java.time.Duration

/** Regras que o DTI configura no servidor (application.properties), nunca no cliente. */
data class Politica(
    /** Perfis que registam, alteram, cancelam e recebem pedidos (I2). */
    val perfisQueEmprestam: Set<Perfil> = setOf(Perfil.TECNICO),
    /** Perfis que podem levantar em nome próprio (M13). */
    val perfisNomeProprio: Set<Perfil> = setOf(Perfil.TECNICO),
    /** Emails que recebem o perfil TECNICO no registo; os restantes são SOLICITANTE. */
    val emailsTecnicos: Set<String> = emptySet(),
    val prazoDevolucao: Duration = Duration.ofHours(8),
    val intervaloAvisoAtraso: Duration = Duration.ofHours(24),
    val emailDti: String = "",
    val exigirAssinatura: Boolean = false,
)
