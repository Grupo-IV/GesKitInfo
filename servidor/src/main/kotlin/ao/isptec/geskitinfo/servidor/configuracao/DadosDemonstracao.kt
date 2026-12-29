package ao.isptec.geskitinfo.servidor.configuracao

import ao.isptec.geskitinfo.servidor.aplicacao.porta.saida.CifraPalavraPasse
import ao.isptec.geskitinfo.servidor.aplicacao.porta.saida.RepositorioContas
import ao.isptec.geskitinfo.servidor.aplicacao.porta.saida.RepositorioLocais
import ao.isptec.geskitinfo.servidor.dominio.*
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.context.annotation.Profile
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Component
import java.time.Clock

/**
 * Contas, equipamentos e locais da GUI (MockSeed), só com o perfil `demo`.
 * A palavra-passe 1234 é pública: nunca activar num servidor real.
 */
@Component
@Profile("demo")
class DadosDemonstracao(
    private val contas: RepositorioContas,
    private val locais: RepositorioLocais,
    private val cifra: CifraPalavraPasse,
    private val db: JdbcClient,
    private val relogio: Clock,
) : ApplicationRunner {
    override fun run(args: ApplicationArguments) {
        utilizador("u-ana", "Ana Ramos", "det-ei")
        utilizador("u-manuel", "Manuel Lopes", "DTI", Perfil.TECNICO)
        utilizador("u-carlos", "Carlos Silva", "det-ee")
        utilizador("u-mariana", "Mariana Lopes", "det-ec")
        utilizador("u-pedro", "Pedro Afonso", "dcsa")

        equipamento("EQ-0412", "Projector Epson Full HD", "PROJECTOR", "Multimédia", "Projector Epson EB-FH06, 3500 lúmens, Full HD 1080p, com comando e bolsa.", "EPB-FH06-0412")
        equipamento("EQ-0188", "Portátil Dell + Cabo HDMI", "LAPTOP", "Informática", "Dell Latitude 5440, i5, 16 GB RAM, 512 GB SSD, carregador e cabo HDMI.", "DL-5440-0188")
        equipamento("EQ-0350", "Cabo HDMI 5 m + Adaptador", "CABLE", "Acessórios", "Cabo HDMI 2.0 de 5 m com adaptador HDMI→USB-C.", "HDMI-5M-0350")
        equipamento("EQ-0301", "Switch Cisco 24 portas", "SWITCH", "Redes", "Switch gerível Cisco Catalyst 1000, 24 portas Gigabit (Kit Lab Redes).", "CSC-C1000-0301")
        equipamento("EQ-0305", "Router Mikrotik", "ROUTER", "Redes", "Router Mikrotik hEX, 5 portas, para o Kit Lab Redes.", "MKT-HEX-0305")
        equipamento("EQ-0307", "Conjunto de cabos de rede", "ETHERNET", "Redes", "10 cabos UTP Cat6 de 2 m (Kit Lab Redes).", "UTP-CAT6-0307")
        equipamento("EQ-0233", "Portátil Lenovo ThinkPad", "LAPTOP", "Informática", "Lenovo ThinkPad E14, Ryzen 5, 16 GB RAM, com carregador.", "LNV-E14-0233")

        if (locais.porId("loc-est") == null) {
            locais.gravar(Local("loc-est", "Estacionamento Professores e Convidados", TipoLocal.OUTRO, null, null, null, listOf("ISPTEC-EST-01", "BLE-EST-BEACON-02"), "Manuel Lopes"))
        }
    }

    private fun utilizador(id: String, nome: String, area: String, perfil: Perfil = Perfil.SOLICITANTE) {
        val email = nome.lowercase().replace(' ', '.') + "@isptec.co.ao"
        if (contas.porEmail(email) == null) contas.criar(Utilizador(id, email, nome, area, perfil, cifra.cifrar("1234"), null, criadoEm = relogio.instant()))
    }

    private fun equipamento(codigo: String, nome: String, tipo: String, categoria: String, descricao: String, serie: String) {
        db.sql(
            """INSERT INTO equipamento (id, codigo, nome, tipo, categoria, descricao, numero_serie)
               SELECT :c, :c, :n, :t, :cat, :d, :s WHERE NOT EXISTS (SELECT 1 FROM equipamento WHERE id = :c)""",
        ).param("c", codigo).param("n", nome).param("t", tipo).param("cat", categoria).param("d", descricao).param("s", serie).update()
    }
}
