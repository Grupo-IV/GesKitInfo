package ao.isptec.geskitinfo.features.scan

import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeCallback
import com.journeyapps.barcodescanner.BarcodeResult
import com.journeyapps.barcodescanner.CompoundBarcodeView
import com.journeyapps.barcodescanner.DefaultDecoderFactory

/**
 * Leitor de QR com a câmara (ZXing), para embutir numa tela Compose.
 *
 * Só lê QR codes e chama [onCode] a cada leitura (quem chama filtra repetições e
 * decide o que fazer). A permissão de câmara é pedida por quem usa este widget.
 * A câmara é retomada/suspensa conforme o ciclo de vida e libertada ao sair.
 */
@Composable
fun QrCameraScanner(modifier: Modifier = Modifier, onCode: (String) -> Unit) {
    val context = LocalContext.current
    val currentOnCode by rememberUpdatedState(onCode)
    val viewRef = remember { mutableStateOf<CompoundBarcodeView?>(null) }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            CompoundBarcodeView(ctx).apply {
                barcodeView.decoderFactory = DefaultDecoderFactory(listOf(BarcodeFormat.QR_CODE))
                setStatusText("")
                decodeContinuous(object : BarcodeCallback {
                    override fun barcodeResult(result: BarcodeResult) {
                        result.text?.let { currentOnCode(it) }
                    }
                })
                viewRef.value = this
                resume()
            }
        },
    )

    val owner = context.lifecycleOwner()
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewRef.value?.resume()
                Lifecycle.Event.ON_PAUSE -> viewRef.value?.pause()
                else -> Unit
            }
        }
        owner?.lifecycle?.addObserver(observer)
        onDispose {
            owner?.lifecycle?.removeObserver(observer)
            viewRef.value?.pause()
        }
    }
}

/** Desembrulha o [Context] até encontrar o dono do ciclo de vida (a Activity). */
private fun Context.lifecycleOwner(): LifecycleOwner? {
    var ctx: Context? = this
    while (ctx != null) {
        if (ctx is LifecycleOwner) return ctx
        ctx = (ctx as? ContextWrapper)?.baseContext
    }
    return null
}
