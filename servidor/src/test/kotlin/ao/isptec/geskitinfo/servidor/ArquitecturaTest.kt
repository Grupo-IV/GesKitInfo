package ao.isptec.geskitinfo.servidor

import org.junit.jupiter.api.Test
import java.io.File
import kotlin.test.*

/** As dependências apontam sempre para dentro: adaptador → aplicação → domínio. */
class ArquitecturaTest {
    private val raiz = "ao.isptec.geskitinfo.servidor"

    private fun violacoes(camada: String, vararg permitidos: String): List<String> {
        val ficheiros = File("src/main/kotlin/${raiz.replace('.', '/')}/$camada").walk().filter { it.extension == "kt" }.toList()
        assertTrue(ficheiros.isNotEmpty())
        return ficheiros.flatMap { f ->
            f.readLines().filter { it.startsWith("import ") }.map { it.removePrefix("import ") }
                .filter { i -> permitidos.none(i::startsWith) }.map { "${f.name}: $it" }
        }
    }

    @Test
    fun `o dominio so conhece a linguagem`() = assertEquals(emptyList(), violacoes("dominio", "java.", "kotlin.", "$raiz.dominio"))

    @Test
    fun `a aplicacao nao conhece Spring nem adaptadores`() =
        assertEquals(emptyList(), violacoes("aplicacao", "java.", "kotlin.", "$raiz.dominio", "$raiz.aplicacao"))
}
