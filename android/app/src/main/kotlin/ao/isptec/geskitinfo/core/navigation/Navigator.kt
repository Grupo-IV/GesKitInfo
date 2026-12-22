package ao.isptec.geskitinfo.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.UUID

/**
 * Uma entrada na pilha de navegação.
 *
 * [retained] guarda objectos que devem sobreviver enquanto a entrada estiver na
 * pilha (ex.: o controlador de "Compor pedido" quando se abre a leitura de código).
 */
class NavEntry internal constructor(
    val route: AppRoute,
    internal val onResult: ((Any) -> Unit)? = null,
) {
    val id: String = UUID.randomUUID().toString()
    internal val retained = HashMap<String, Any>()
}

/**
 * Navegador da aplicação: uma pilha observável de [NavEntry] com rotas tipadas.
 *
 * Substitui o `Navigator` + `onGenerateRoute` da versão Flutter, com as mesmas
 * operações (push, pop com resultado, replace, limpar a pilha).
 */
class Navigator(initial: AppRoute) {
    val stack = mutableStateListOf(NavEntry(initial))

    /** `true` se a última operação foi um "voltar" (para o sentido da animação). */
    var lastWasPop = false
        private set

    val current: NavEntry get() = stack.last()
    val canPop: Boolean get() = stack.size > 1

    fun push(route: AppRoute) {
        lastWasPop = false
        stack.add(NavEntry(route))
    }

    /** Abre [route] e recebe o valor passado a [pop] quando ela fechar. */
    @Suppress("UNCHECKED_CAST")
    fun <T : Any> pushForResult(route: AppRoute, onResult: (T) -> Unit) {
        lastWasPop = false
        stack.add(NavEntry(route) { onResult(it as T) })
    }

    /** Fecha a tela actual; se [result] não for nulo, entrega-o a quem a abriu. */
    fun pop(result: Any? = null) {
        if (!canPop) return
        lastWasPop = true
        val closed = stack.removeAt(stack.lastIndex)
        if (result != null) closed.onResult?.invoke(result)
    }

    /** Substitui a tela actual (equivalente a `pushReplacementNamed`). */
    fun replace(route: AppRoute) {
        lastWasPop = false
        stack[stack.lastIndex] = NavEntry(route)
    }

    /** Limpa a pilha e abre [route] (equivalente a `pushNamedAndRemoveUntil(…, false)`). */
    fun resetTo(route: AppRoute) {
        lastWasPop = false
        stack.clear()
        stack.add(NavEntry(route))
    }

    /** Volta até à primeira tela da pilha que satisfaça [predicate]. Devolve `false` se não existir. */
    fun popUntil(predicate: (AppRoute) -> Boolean): Boolean {
        val index = stack.indexOfLast { predicate(it.route) }
        if (index < 0) return false
        lastWasPop = true
        while (stack.lastIndex > index) stack.removeAt(stack.lastIndex)
        return true
    }

    /**
     * Volta ao shell do perfil (Início), sem empilhar um segundo shell.
     * Se não existir na pilha, recomeça nele.
     */
    fun backToShell(shell: AppRoute) {
        if (!popUntil { it == AppRoute.SolicitanteShell || it == AppRoute.TecnicoShell }) resetTo(shell)
    }

    /** Volta ao shell e abre [route] por cima (ex.: "Ver os meus pedidos" numa tela de sucesso). */
    fun backToShellAndPush(shell: AppRoute, route: AppRoute) {
        backToShell(shell)
        push(route)
    }
}

val LocalNavigator = staticCompositionLocalOf<Navigator> { error("Navigator não fornecido.") }

/** Entrada de navegação da tela em composição. */
val LocalNavEntry = staticCompositionLocalOf<NavEntry> { error("NavEntry não fornecida.") }

/**
 * Objecto que vive enquanto a tela estiver na pilha (sobrevive a abrir outra
 * tela por cima e voltar). Equivalente leve a um ViewModel por tela.
 */
@Composable
@Suppress("UNCHECKED_CAST")
fun <T : Any> rememberRetained(key: String, factory: () -> T): T {
    val entry = LocalNavEntry.current
    return remember(entry, key) { entry.retained.getOrPut(key, factory) as T }
}
