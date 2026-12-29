package ao.isptec.geskitinfo.core.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import ao.isptec.geskitinfo.core.navigation.LocalNavigator
import kotlinx.coroutines.CancellationException
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Estado de um carregamento assíncrono (substitui o `FutureBuilder`). */
sealed interface Load<out T> {
    /** Valor, se já carregado. */
    val readyValue: T? get() = (this as? Ready)?.value

    data object Loading : Load<Nothing>
    data class Ready<T>(val value: T) : Load<T>
    data class Failed(val message: String) : Load<Nothing>
}

/**
 * Executa [loader] quando a tela entra em composição (e sempre que [keys]
 * mudam). Ao voltar a uma tela, ela é recomposta e os dados são recarregados —
 * o equivalente ao `.then((_) => _reload())` da versão Flutter.
 */
@Composable
fun <T> rememberLoad(vararg keys: Any?, loader: suspend () -> T): State<Load<T>> =
    produceState<Load<T>>(Load.Loading, *keys) {
        value = Load.Loading
        value = try {
            Load.Ready(loader())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Load.Failed(e.message ?: "Ocorreu um erro inesperado.")
        }
    }

/**
 * Mostra o indicador de carregamento, uma mensagem de erro (em vez de rebentar
 * com um `null!`, como acontecia na versão anterior) ou o conteúdo pronto.
 */
@Composable
fun <T> ColumnScope.LoadContent(load: Load<T>, modifier: Modifier = Modifier, content: @Composable ColumnScope.(T) -> Unit) {
    when (load) {
        is Load.Loading -> GkLoading(modifier)
        is Load.Failed -> {
            val navigator = LocalNavigator.current
            Column(modifier) {
                GkEmptyState(title = "Não foi possível carregar", message = load.message, icon = Icons.Outlined.ErrorOutline)
                Spacer(Modifier.height(8.dp))
                if (navigator.canPop) GkButton("Voltar", onClick = { navigator.pop() }, variant = GkButtonVariant.NEUTRAL)
            }
        }
        is Load.Ready -> content(this, load.value)
    }
}
