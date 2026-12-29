package ao.isptec.geskitinfo.core.navigation

import androidx.compose.runtime.Composable
import ao.isptec.geskitinfo.features.auth.GoogleCredentialScreen
import ao.isptec.geskitinfo.features.auth.LoginScreen
import ao.isptec.geskitinfo.features.auth.RegistoScreen
import ao.isptec.geskitinfo.features.errors.ErrosScreen
import ao.isptec.geskitinfo.features.help_routing.AjudaConcluidaScreen
import ao.isptec.geskitinfo.features.help_routing.AjudaRecebidaScreen
import ao.isptec.geskitinfo.features.help_routing.EntregaEmNomeScreen
import ao.isptec.geskitinfo.features.help_routing.PainelAjudadorScreen
import ao.isptec.geskitinfo.features.help_routing.PedirAjudaScreen
import ao.isptec.geskitinfo.features.locations.DetalheLocalScreen
import ao.isptec.geskitinfo.features.locations.ListaLocaisScreen
import ao.isptec.geskitinfo.features.locations.RegistarLocalScreen
import ao.isptec.geskitinfo.features.pickup.ConfirmarLevantamentoScreen
import ao.isptec.geskitinfo.features.pickup.DetalheEquipamentoScreen
import ao.isptec.geskitinfo.features.pickup.LevantamentoConcluidoScreen
import ao.isptec.geskitinfo.features.pickup.RelatarProblemaScreen
import ao.isptec.geskitinfo.features.profile.PerfilScreen
import ao.isptec.geskitinfo.features.reception.ConferirDevolucaoScreen
import ao.isptec.geskitinfo.features.reception.RecepcaoConcluidaScreen
import ao.isptec.geskitinfo.features.reminders.LembretesScreen
import ao.isptec.geskitinfo.features.requests.DetalhePedidoScreen
import ao.isptec.geskitinfo.features.requests.MeusPedidosScreen
import ao.isptec.geskitinfo.features.returns.DevolucaoRegistadaScreen
import ao.isptec.geskitinfo.features.returns.DevolverScreen
import ao.isptec.geskitinfo.features.scan.ScanScreen
import ao.isptec.geskitinfo.features.shell.SolicitanteShell
import ao.isptec.geskitinfo.features.shell.TecnicoShell
import ao.isptec.geskitinfo.features.technician_order.ComporPedidoScreen
import ao.isptec.geskitinfo.features.technician_order.ComprovativoScreen
import ao.isptec.geskitinfo.features.technician_order.PedidoRegistadoScreen
import ao.isptec.geskitinfo.features.transfer.CodigoRepasseScreen
import ao.isptec.geskitinfo.features.transfer.ConfirmarRepasseScreen
import ao.isptec.geskitinfo.features.transfer.RepassarScreen
import ao.isptec.geskitinfo.features.transfer.RepasseConcluidoScreen
import ao.isptec.geskitinfo.features.transfer.RepasseRecebidoScreen
import ao.isptec.geskitinfo.features.transfer.WifiDirectScreen

/**
 * Gerador central de telas: cada [AppRoute] → a sua tela Compose.
 * O `when` é exaustivo: uma rota nova sem tela não compila.
 */
@Composable
fun RouteContent(route: AppRoute) {
    when (route) {
        AppRoute.Login -> LoginScreen()
        AppRoute.Registo -> RegistoScreen()
        AppRoute.Google -> GoogleCredentialScreen()

        AppRoute.SolicitanteShell -> SolicitanteShell()
        AppRoute.TecnicoShell -> TecnicoShell()

        is AppRoute.Scan -> ScanScreen(route.mode, route.demoCode)

        is AppRoute.ConfirmarLevantamento -> ConfirmarLevantamentoScreen(route.requestId)
        is AppRoute.DetalheEquipamento -> DetalheEquipamentoScreen(route.args)
        is AppRoute.RelatarProblema -> RelatarProblemaScreen(route.args)
        is AppRoute.LevantamentoConcluido -> LevantamentoConcluidoScreen(route.requestId)

        is AppRoute.ComporPedido -> ComporPedidoScreen(route.requestId)
        is AppRoute.PedidoRegistado -> PedidoRegistadoScreen(route.requestId)
        is AppRoute.Comprovativo -> ComprovativoScreen(route.requestId, route.emNomeProprio)

        is AppRoute.ConferirDevolucao -> ConferirDevolucaoScreen(route.requestId)
        is AppRoute.RecepcaoConcluida -> RecepcaoConcluidaScreen(route.requestId)

        AppRoute.MeusPedidos -> MeusPedidosScreen()
        is AppRoute.DetalhePedido -> DetalhePedidoScreen(route.requestId)
        is AppRoute.Devolver -> DevolverScreen(route.requestId)
        is AppRoute.DevolucaoRegistada -> DevolucaoRegistadaScreen(route.requestId)

        is AppRoute.Repassar -> RepassarScreen(route.requestId)
        is AppRoute.WifiDirect -> WifiDirectScreen(route.args)
        is AppRoute.CodigoRepasse -> CodigoRepasseScreen(route.args)
        is AppRoute.RepasseConcluido -> RepasseConcluidoScreen(route.requestId)
        is AppRoute.ConfirmarRepasse -> ConfirmarRepasseScreen(route.transferCode)
        is AppRoute.RepasseRecebido -> RepasseRecebidoScreen(route.requestId)

        AppRoute.Locais -> ListaLocaisScreen()
        is AppRoute.DetalheLocal -> DetalheLocalScreen(route.locationId)
        AppRoute.RegistarLocal -> RegistarLocalScreen()

        AppRoute.Lembretes -> LembretesScreen()
        AppRoute.Erros -> ErrosScreen()
        AppRoute.Perfil -> PerfilScreen()

        is AppRoute.PedirAjuda -> PedirAjudaScreen(route.requestId)
        AppRoute.PainelAjudador -> PainelAjudadorScreen()
        is AppRoute.AjudaRecebida -> AjudaRecebidaScreen(route.requestId)
        is AppRoute.EntregaEmNome -> EntregaEmNomeScreen(route.args)
        is AppRoute.AjudaConcluida -> AjudaConcluidaScreen(route.args)
    }
}
