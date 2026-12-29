package ao.isptec.geskitinfo.servidor.configuracao

import ao.isptec.geskitinfo.servidor.dominio.Perfil
import org.springframework.boot.context.properties.ConfigurationProperties
import java.time.Duration

/** Prefixo `geskitinfo.` em application.properties. */
@ConfigurationProperties("geskitinfo")
data class Propriedades(
    val perfisQueEmprestam: Set<Perfil> = setOf(Perfil.TECNICO),
    val perfisNomeProprio: Set<Perfil> = setOf(Perfil.TECNICO),
    val emailsTecnicos: Set<String> = emptySet(),
    val prazoDevolucao: Duration = Duration.ofHours(8),
    val notaCuidados: String = "Transporte os equipamentos na bolsa de protecção e devolva-os com todos os cabos e acessórios.",
    val emailDti: String = "",
    val emailRemetente: String = "",
    val intervaloAvisoAtraso: Duration = Duration.ofHours(24),
    val esperaLonga: Duration = Duration.ofSeconds(25),
    val googleClientId: String = "",
    val exigirAssinatura: Boolean = false,
)
