package ao.isptec.geskitinfo.services

import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

/**
 * Canal de mensagens curtas para a UI (SnackBar). A raiz da aplicação recolhe o
 * fluxo e mostra cada mensagem; qualquer tela ou serviço pode emitir.
 */
class UiMessenger {
    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages

    fun show(message: String) {
        _messages.tryEmit(message)
    }
}

val LocalMessenger = staticCompositionLocalOf<UiMessenger> { error("UiMessenger não fornecido.") }
