package ao.isptec.geskitinfo.core.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ao.isptec.geskitinfo.core.theme.AppColors
import ao.isptec.geskitinfo.core.theme.AppType
import ao.isptec.geskitinfo.services.LocalMessenger

// ---------------------------------------------------------------- GkLogo

/**
 * Logo "Ciclo" do GesKitInfo, desenhado em Canvas (sem SVG).
 *
 * viewBox 48×48 do protótipo: rect de fundo escuro, arco circular branco
 * (`M28.1 13.7 A12 12 0 1 0 36 25 H25`) e seta âmbar, sugerindo o ciclo de
 * empréstimo/devolução.
 */
@Composable
fun GkLogo(size: Dp = 48.dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size).semantics { contentDescription = "GesKitInfo" }) {
        val s = this.size.width / 48f
        scale(s, s, pivot = Offset.Zero) {
            drawRoundRect(AppColors.logoBg, size = Size(48f, 48f), cornerRadius = CornerRadius(12f, 12f))
            // Arco de raio 12 centrado em (24, 25): de -70,06° até 0° pelo arco maior (sentido anti-horário).
            val arc = Path().apply {
                moveTo(28.1f, 13.7f)
                arcTo(Rect(Offset(24f, 25f), 12f), startAngleDegrees = -70.06f, sweepAngleDegrees = -289.94f, forceMoveTo = false)
                lineTo(25f, 25f)
            }
            drawPath(arc, Color.White, style = Stroke(width = 3.6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            val arrow = Path().apply {
                moveTo(29.2f, 10.4f)
                relativeLineTo(3.4f, 3.3f)
                relativeLineTo(-3.4f, 3.3f)
            }
            drawPath(arrow, AppColors.logoArrow, style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

// ---------------------------------------------------------------- QrCodeView

/**
 * Vista de "QR code" **determinística** desenhada em Canvas.
 *
 * Não é um QR real: gera uma matriz credível (com os três quadrados de posição)
 * a partir de [data], mais o código em grande por baixo para introdução manual.
 * Fica num único ficheiro, para ser trocado por um QR real numa etapa posterior.
 */
@Composable
fun QrCodeView(
    data: String,
    modifier: Modifier = Modifier,
    size: Dp = 200.dp,
    showCode: Boolean = true,
    caption: String? = null,
) {
    val matrix = remember(data) { buildQrMatrix(data) }
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .background(Color.White, RoundedCornerShape(20.dp))
                .border(1.dp, AppColors.border, RoundedCornerShape(20.dp))
                .padding(14.dp),
        ) {
            Canvas(Modifier.size(size).semantics { contentDescription = "Código QR $data" }) {
                val n = matrix.size
                val cell = this.size.width / n
                for (r in 0 until n) for (c in 0 until n) {
                    if (matrix[r][c]) drawRect(AppColors.ink, topLeft = Offset(c * cell, r * cell), size = Size(cell + 0.5f, cell + 0.5f))
                }
            }
        }
        if (showCode) {
            Spacer(Modifier.height(12.dp))
            Text(data, style = AppType.codeLarge)
        }
        if (caption != null) {
            Spacer(Modifier.height(4.dp))
            Text(caption, style = AppType.caption, textAlign = TextAlign.Center)
        }
    }
}

private fun buildQrMatrix(seed: String, n: Int = 25): Array<BooleanArray> {
    val m = Array(n) { BooleanArray(n) }
    // Preenchimento pseudo-aleatório determinístico (FNV + xorshift), igual ao da versão Flutter.
    var h = 2166136261L
    for (code in seed) h = ((h xor code.code.toLong()) * 16777619L) and 0x7fffffffL
    fun next(): Long {
        h = h xor ((h shl 13) and 0x7fffffffL)
        h = h xor (h shr 17)
        h = h xor ((h shl 5) and 0x7fffffffL)
        return h and 0x7fffffffL
    }
    for (r in 0 until n) for (c in 0 until n) m[r][c] = next() % 100 < 46

    // Quadrados de posição (finders) nos três cantos
    fun finder(top: Int, left: Int) {
        for (r in -1..7) for (c in -1..7) {
            val rr = top + r
            val cc = left + c
            if (rr !in 0 until n || cc !in 0 until n) continue
            val inside = r in 0..6 && c in 0..6
            val onBorder = r == 0 || r == 6 || c == 0 || c == 6
            val inCore = r in 2..4 && c in 2..4
            m[rr][cc] = inside && (onBorder || inCore)
        }
    }
    finder(0, 0)
    finder(0, n - 7)
    finder(n - 7, 0)
    return m
}

// ---------------------------------------------------------------- ScanFrame

/**
 * Moldura de câmara simulada: quadrado escuro com cantos em L e uma linha de
 * leitura animada. Não acede à câmara real (Etapa 2 é só GUI).
 */
@Composable
fun ScanFrame(size: Dp = 240.dp, modifier: Modifier = Modifier) {
    val t by rememberInfiniteTransition(label = "scan").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "line",
    )
    Box(
        modifier
            .size(size)
            .background(AppColors.primaryDark, RoundedCornerShape(24.dp))
            .semantics { contentDescription = "Moldura de leitura (simulada)" },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val len = 28.dp.toPx()
            val inset = 18.dp.toPx()
            val w = this.size.width
            val hgt = this.size.height
            val stroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            fun l(a: Offset, b: Offset, c: Offset) = drawPath(Path().apply { moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y) }, AppColors.accent, style = stroke)
            l(Offset(inset, inset + len), Offset(inset, inset), Offset(inset + len, inset))
            l(Offset(w - inset - len, inset), Offset(w - inset, inset), Offset(w - inset, inset + len))
            l(Offset(inset, hgt - inset - len), Offset(inset, hgt - inset), Offset(inset + len, hgt - inset))
            l(Offset(w - inset - len, hgt - inset), Offset(w - inset, hgt - inset), Offset(w - inset, hgt - inset - len))
            // Linha de leitura
            val y = hgt * (0.15f + 0.7f * t)
            drawLine(AppColors.accent.copy(alpha = 0.35f), Offset(28.dp.toPx(), y), Offset(w - 28.dp.toPx(), y), strokeWidth = 8.dp.toPx(), cap = StrokeCap.Round)
            drawLine(AppColors.accent, Offset(28.dp.toPx(), y), Offset(w - 28.dp.toPx(), y), strokeWidth = 2.dp.toPx())
        }
        Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, tint = Color.White.copy(alpha = 0.25f), modifier = Modifier.size(40.dp))
    }
}

// ---------------------------------------------------------------- GkTimeline

/** Um ponto na linha temporal de rastreio do pedido. */
data class GkTimelineEntry(val title: String, val subtitle: String, val icon: ImageVector, val highlight: Boolean = false)

/** Linha temporal vertical (rastreio F7): registado → levantado → repassado → ajuda → devolvido. */
@Composable
fun GkTimeline(entries: List<GkTimelineEntry>, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth()) {
        entries.forEachIndexed { i, e ->
            val isLast = i == entries.lastIndex
            val dot = if (e.highlight) AppColors.primary else AppColors.borderStrong
            Row(Modifier.height(IntrinsicSize.Min)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier
                            .size(28.dp)
                            .background(if (e.highlight) AppColors.primarySoft else AppColors.surfaceAlt, CircleShape)
                            .border(1.dp, dot, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(e.icon, contentDescription = null, tint = if (e.highlight) AppColors.primary else AppColors.inkMuted, modifier = Modifier.size(15.dp))
                    }
                    if (!isLast) Box(Modifier.width(2.dp).weight(1f).fillMaxHeight().background(AppColors.border))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f).padding(top = 3.dp, bottom = if (isLast) 0.dp else 16.dp)) {
                    Text(e.title, style = AppType.label.copy(fontSize = 14.sp, lineHeight = 20.sp))
                    Spacer(Modifier.height(2.dp))
                    Text(e.subtitle, style = AppType.caption)
                }
            }
        }
    }
}

// ---------------------------------------------------------------- GkEquipmentTile

/**
 * Linha de equipamento numa lista: ícone, nome, código e acção/estado.
 * Genérica por desenho (recebe primitivos), para não acoplar o núcleo ao modelo.
 */
@Composable
fun GkEquipmentTile(
    name: String,
    code: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val content: @Composable () -> Unit = {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            GkIconBox(icon)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(name, style = AppType.label.copy(fontSize = 14.sp, lineHeight = 20.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(code, style = AppType.code.copy(fontSize = 12.sp, color = AppColors.inkMuted))
                    if (subtitle != null) {
                        Text("  •  ", style = AppType.caption)
                        Text(subtitle, style = AppType.caption, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            if (trailing != null) {
                Spacer(Modifier.width(8.dp))
                trailing()
            }
        }
    }
    val shape = RoundedCornerShape(16.dp)
    if (onClick != null) {
        Surface(onClick = onClick, shape = shape, color = AppColors.surfaceAlt, border = BorderStroke(1.dp, AppColors.border), modifier = modifier.fillMaxWidth()) { content() }
    } else {
        Surface(shape = shape, color = AppColors.surfaceAlt, border = BorderStroke(1.dp, AppColors.border), modifier = modifier.fillMaxWidth()) { content() }
    }
}

// ---------------------------------------------------------------- GkCodeBadge

/**
 * Distintivo de código grande e monoespaçado (ex.: "RP-0123"), com cópia para a
 * área de transferência. Partilhado pelos fluxos de repasse (S10) e de ajuda.
 */
@Composable
fun GkCodeBadge(code: String, modifier: Modifier = Modifier, label: String? = null, copyable: Boolean = true) {
    val context = LocalContext.current
    val messenger = LocalMessenger.current
    Column(
        modifier
            .fillMaxWidth()
            .background(AppColors.primarySoft, RoundedCornerShape(16.dp))
            .border(1.dp, AppColors.borderStrong, RoundedCornerShape(16.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (label != null) {
            Text(label.uppercase(), style = AppType.caption.copy(color = AppColors.primaryDark, fontWeight = FontWeight.W600, letterSpacing = 0.8.sp))
            Spacer(Modifier.height(6.dp))
        }
        Text(code, textAlign = TextAlign.Center, style = AppType.codeLarge.copy(color = AppColors.primaryDark, fontSize = 24.sp))
        if (copyable) {
            Spacer(Modifier.height(4.dp))
            TextButton(onClick = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("GesKitInfo", code))
                messenger.show("Código $code copiado.")
            }) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = AppColors.primary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Copiar código", style = AppType.caption.copy(color = AppColors.primary, fontWeight = FontWeight.W600))
            }
        }
    }
}
