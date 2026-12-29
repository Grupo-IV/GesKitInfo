package ao.isptec.geskitinfo.servidor.adaptador.saida.persistencia

import ao.isptec.geskitinfo.servidor.aplicacao.porta.saida.Transaccao
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Component
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.transaction.support.TransactionTemplate
import java.sql.ResultSet
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset

internal fun ResultSet.instante(coluna: String): Instant? = getObject(coluna, OffsetDateTime::class.java)?.toInstant()

internal inline fun <reified E : Enum<E>> ResultSet.enumeracao(coluna: String): E = enumValueOf(getString(coluna))

/** Executa SQL com parâmetros nomeados, convertendo os tipos do domínio. */
internal fun JdbcClient.com(sql: String, vararg parametros: Pair<String, Any?>): JdbcClient.StatementSpec =
    parametros.fold(sql(sql)) { s, (nome, valor) ->
        s.param(nome, when (valor) {
            is Instant -> valor.atOffset(ZoneOffset.UTC)
            is Enum<*> -> valor.name
            else -> valor
        })
    }

internal fun <T : Any> JdbcClient.StatementSpec.lista(ler: (ResultSet) -> T): List<T> = query { rs, _ -> ler(rs) }.list()

internal fun <T : Any> JdbcClient.StatementSpec.primeiro(ler: (ResultSet) -> T): T? = lista(ler).firstOrNull()

@Component
class TransaccaoSpring(gestor: PlatformTransactionManager) : Transaccao {
    private val modelo = TransactionTemplate(gestor)

    override fun <T> executar(bloco: () -> T): T = executarSe({ true }, bloco)

    override fun <T> executarSe(confirmar: (T) -> Boolean, bloco: () -> T): T = modelo.execute { estado ->
        bloco().also { if (!confirmar(it)) estado.setRollbackOnly() }
    }
}
