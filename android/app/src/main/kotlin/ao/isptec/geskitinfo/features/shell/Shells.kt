package ao.isptec.geskitinfo.features.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import ao.isptec.geskitinfo.core.navigation.AppRoute
import ao.isptec.geskitinfo.core.navigation.LocalNavigator
import ao.isptec.geskitinfo.core.navigation.ScanMode
import ao.isptec.geskitinfo.core.theme.AppColors
import ao.isptec.geskitinfo.core.ui.GkBottomNav
import ao.isptec.geskitinfo.core.ui.GkNavItem
import ao.isptec.geskitinfo.features.home.InicioSolicitanteScreen
import ao.isptec.geskitinfo.features.home.InicioTecnicoScreen
import ao.isptec.geskitinfo.features.locations.ListaLocaisScreen
import ao.isptec.geskitinfo.features.profile.PerfilScreen
import ao.isptec.geskitinfo.features.reminders.LembretesScreen
import ao.isptec.geskitinfo.features.requests.MeusPedidosScreen

/**
 * Shell reutilizável: mostra a página do separador activo e desenha uma única
 * [GkBottomNav] flutuante por cima, com botão central.
 *
 * Cada página reserva espaço inferior (`reserveBottomSpace`) para não ficar
 * tapada pela barra — incluindo os rodapés fixos (ex.: "Registar local").
 */
@Composable
private fun GkShell(
    items: List<GkNavItem>,
    centerIcon: ImageVector,
    centerDescription: String,
    onCenter: () -> Unit,
    page: @Composable (index: Int, selectTab: (Int) -> Unit) -> Unit,
) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    val tabs = rememberSaveableStateHolder()
    Box(Modifier.fillMaxSize().background(AppColors.primary)) {
        tabs.SaveableStateProvider("tab-$index") { page(index) { index = it } }
        GkBottomNav(
            items = items,
            currentIndex = index,
            onSelect = { index = it },
            centerIcon = centerIcon,
            centerDescription = centerDescription,
            onCenter = onCenter,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        )
    }
}

/** Shell do perfil Solicitante: Início · Pedidos · [leitura] · Alertas · Perfil. */
@Composable
fun SolicitanteShell() {
    val nav = LocalNavigator.current
    GkShell(
        items = listOf(
            GkNavItem(Icons.Rounded.Home, "Início"),
            GkNavItem(Icons.AutoMirrored.Outlined.ReceiptLong, "Pedidos"),
            GkNavItem(Icons.Rounded.NotificationsNone, "Alertas"),
            GkNavItem(Icons.Rounded.PersonOutline, "Perfil"),
        ),
        centerIcon = Icons.Rounded.QrCodeScanner,
        centerDescription = "Ler código do pedido",
        onCenter = { nav.push(AppRoute.Scan(ScanMode.LEVANTAR)) },
    ) { index, selectTab ->
        when (index) {
            0 -> InicioSolicitanteScreen(selectTab)
            1 -> MeusPedidosScreen(inShell = true)
            2 -> LembretesScreen(inShell = true)
            else -> PerfilScreen(inShell = true)
        }
    }
}

/** Shell do perfil Técnico DTI: Início · Pedidos · [novo pedido] · Locais · Perfil. */
@Composable
fun TecnicoShell() {
    val nav = LocalNavigator.current
    GkShell(
        items = listOf(
            GkNavItem(Icons.Rounded.Home, "Início"),
            GkNavItem(Icons.AutoMirrored.Outlined.ReceiptLong, "Pedidos"),
            GkNavItem(Icons.Outlined.Place, "Locais"),
            GkNavItem(Icons.Rounded.PersonOutline, "Perfil"),
        ),
        centerIcon = Icons.Rounded.Add,
        centerDescription = "Novo pedido",
        onCenter = { nav.push(AppRoute.ComporPedido()) },
    ) { index, selectTab ->
        when (index) {
            0 -> InicioTecnicoScreen(selectTab)
            1 -> MeusPedidosScreen(inShell = true)
            2 -> ListaLocaisScreen(inShell = true)
            else -> PerfilScreen(inShell = true)
        }
    }
}

/** Índices dos separadores (para "Ver todos", avatar, sino…). */
object ShellTab {
    const val INICIO = 0
    const val PEDIDOS = 1
    const val TERCEIRO = 2 // Alertas (solicitante) / Locais (técnico)
    const val PERFIL = 3
}
