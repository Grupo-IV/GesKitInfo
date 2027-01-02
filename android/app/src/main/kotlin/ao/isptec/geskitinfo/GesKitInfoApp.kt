package ao.isptec.geskitinfo

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.compose.ui.unit.dp
import ao.isptec.geskitinfo.core.di.registerServices
import ao.isptec.geskitinfo.core.navigation.AppNavHost
import ao.isptec.geskitinfo.core.navigation.AppRoute
import ao.isptec.geskitinfo.core.navigation.LocalNavigator
import ao.isptec.geskitinfo.core.navigation.Navigator
import ao.isptec.geskitinfo.core.theme.AppColors
import ao.isptec.geskitinfo.core.theme.AppType
import ao.isptec.geskitinfo.core.theme.GesKitInfoTheme
import ao.isptec.geskitinfo.services.LocalMessenger
import ao.isptec.geskitinfo.services.UiMessenger
import ao.isptec.geskitinfo.state.AppState
import ao.isptec.geskitinfo.state.LocalAppState

/**
 * Raiz da aplicação: tema, estado global, navegador e SnackBar partilhada.
 *
 * Regista os serviços uma única vez por arranque (as alterações de configuração
 * não recriam a actividade — ver `configChanges` no manifesto).
 */
@Composable
fun GesKitInfoApp(state: AppState = remember { AppState() }) {
    val context = LocalContext.current
    val messenger = remember { UiMessenger() }
    remember(state) { registerServices(state, context.applicationContext, messenger) }
    val navigator = remember { Navigator(AppRoute.Login) }
    val snackbar = remember { SnackbarHostState() }

    // #42 — permissão de localização (modo servidor): pedida uma vez; recusa com mensagem clara.
    val locationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        if (grants.values.none { it }) {
            messenger.show("Sem permissão de localização não é possível registar nem levantar pedidos no DTI. Pode conceder em Definições › Apps › GesKitInfo › Permissões.")
        }
    }
    LaunchedEffect(state.simulated) {
        if (!state.simulated &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
        ) {
            locationPermission.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }
    }

    LaunchedEffect(messenger) {
        messenger.messages.collect { msg ->
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(msg)
        }
    }

    // O servidor recusou a sessão (expirou ou foi terminada noutro lado).
    LaunchedEffect(state.sessionExpired) {
        if (state.sessionExpired && !state.simulated) navigator.push(AppRoute.Erros)
    }

    GesKitInfoTheme {
        CompositionLocalProvider(
            LocalAppState provides state,
            LocalNavigator provides navigator,
            LocalMessenger provides messenger,
        ) {
            Box(Modifier.fillMaxSize()) {
                AppNavHost(navigator)
                SnackbarHost(
                    hostState = snackbar,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(start = 16.dp, end = 16.dp, bottom = 96.dp),
                ) { data ->
                    Snackbar(
                        shape = RoundedCornerShape(14.dp),
                        containerColor = AppColors.primaryDark,
                        contentColor = Color.White,
                    ) { Text(data.visuals.message, style = AppType.body13.copy(color = Color.White)) }
                }
            }
        }
    }
}
