package ao.isptec.geskitinfo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

/**
 * Ponto de entrada (única actividade). A GUI é inteiramente Jetpack Compose;
 * a injecção de dependências com as implementações **simuladas** (Etapa 2) é
 * feita em [GesKitInfoApp].
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { GesKitInfoApp() }
    }
}
