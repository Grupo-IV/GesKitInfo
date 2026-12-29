package ao.isptec.geskitinfo.core.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import ao.isptec.geskitinfo.core.theme.AppColors

/**
 * Desenha a tela do topo da pilha, com animação de entrada/saída.
 *
 * O estado `rememberSaveable` de cada tela (campos de formulário, filtros,
 * separador activo) é preservado enquanto ela estiver na pilha.
 */
@Composable
fun AppNavHost(navigator: Navigator) {
    val holder = rememberSaveableStateHolder()
    val known = remember { mutableSetOf<String>() }

    BackHandler(enabled = navigator.canPop) { navigator.pop() }

    // Liberta o estado guardado das telas que saíram da pilha.
    LaunchedEffect(navigator) {
        snapshotFlow { navigator.stack.map { it.id }.toSet() }.collect { ids ->
            (known - ids).forEach { holder.removeState(it) }
            known.clear()
            known.addAll(ids)
        }
    }

    AnimatedContent(
        targetState = navigator.current,
        contentKey = { it.id },
        transitionSpec = {
            val dir = if (navigator.lastWasPop) -1 else 1
            (slideInHorizontally(tween(260)) { w -> dir * w / 5 } + fadeIn(tween(220)))
                .togetherWith(slideOutHorizontally(tween(260)) { w -> -dir * w / 5 } + fadeOut(tween(180)))
        },
        modifier = Modifier.fillMaxSize().background(AppColors.primary),
        label = "nav",
    ) { entry ->
        holder.SaveableStateProvider(entry.id) {
            CompositionLocalProvider(LocalNavEntry provides entry) {
                Box(Modifier.fillMaxSize()) { RouteContent(entry.route) }
            }
        }
    }
}
