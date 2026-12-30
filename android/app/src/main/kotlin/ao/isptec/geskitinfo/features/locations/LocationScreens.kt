package ao.isptec.geskitinfo.features.locations

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddLocationAlt
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ao.isptec.geskitinfo.core.di.sl
import ao.isptec.geskitinfo.core.navigation.AppRoute
import ao.isptec.geskitinfo.core.navigation.LocalNavigator
import ao.isptec.geskitinfo.core.theme.AppColors
import ao.isptec.geskitinfo.core.theme.AppRadius
import ao.isptec.geskitinfo.core.theme.AppType
import ao.isptec.geskitinfo.core.ui.GkBanner
import ao.isptec.geskitinfo.core.ui.GkBannerTone
import ao.isptec.geskitinfo.core.ui.GkButton
import ao.isptec.geskitinfo.core.ui.GkButtonVariant
import ao.isptec.geskitinfo.core.ui.GkCard
import ao.isptec.geskitinfo.core.ui.GkDivider
import ao.isptec.geskitinfo.core.ui.GkEmptyState
import ao.isptec.geskitinfo.core.ui.GkErrorText
import ao.isptec.geskitinfo.core.ui.GkHeader
import ao.isptec.geskitinfo.core.ui.GkIconBox
import ao.isptec.geskitinfo.core.ui.GkInfoRow
import ao.isptec.geskitinfo.core.ui.GkScreenScaffold
import ao.isptec.geskitinfo.core.ui.GkTextField
import ao.isptec.geskitinfo.core.ui.LoadContent
import ao.isptec.geskitinfo.core.ui.rememberLoad
import ao.isptec.geskitinfo.data.models.LocationKind
import ao.isptec.geskitinfo.data.models.LocationZone
import ao.isptec.geskitinfo.data.repositories.LocationRepository
import ao.isptec.geskitinfo.services.LocalMessenger
import ao.isptec.geskitinfo.state.LocalAppState
import kotlinx.coroutines.launch
import java.util.Locale

/** L1 · Lista de locais (F8). */
@Composable
fun ListaLocaisScreen(inShell: Boolean = false) {
    val nav = LocalNavigator.current
    val load by rememberLoad(Unit) { sl<LocationRepository>().all() }

    GkScreenScaffold(
        reserveBottomSpace = inShell, // a barra flutuante não tapa o botão "Registar local"
        scrollable = false,
        header = { GkHeader("Locais", "Registados pelo DTI (F8)", showBack = !inShell) },
        footer = { GkButton("Registar local", icon = Icons.Outlined.AddLocationAlt, onClick = { nav.push(AppRoute.RegistarLocal) }) },
    ) {
        LoadContent(load) { list ->
            Box(Modifier.weight(1f).fillMaxWidth()) {
                if (list.isEmpty()) {
                    GkEmptyState("Sem locais", message = "Registe o primeiro local do campus.", icon = Icons.Outlined.Place)
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(list, key = { it.id }) { z -> LocalCard(z) { nav.push(AppRoute.DetalheLocal(z.id)) } }
                    }
                }
            }
        }
    }
}

@Composable
private fun LocalCard(zone: LocationZone, onClick: () -> Unit) {
    val isGps = zone.kind == LocationKind.GPS
    GkCard(onClick = onClick, radius = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GkIconBox(if (isGps) Icons.Rounded.GpsFixed else Icons.Rounded.WifiTethering)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(zone.name, style = AppType.label.copy(fontSize = 14.sp), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                    if (zone.isDti) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "DTI",
                            style = AppType.caption.copy(fontSize = 10.sp, fontWeight = FontWeight.W700, color = AppColors.ink),
                            modifier = Modifier.background(AppColors.accent, AppRadius.chip).padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(if (isGps) "GPS • raio ${zone.radiusMeters} m" else "Wi-Fi/BLE • ${zone.wifiIds.size} IDs", style = AppType.caption)
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = AppColors.inkMuted)
        }
    }
}

/** L2 · Detalhe de local (F8). */
@Composable
fun DetalheLocalScreen(locationId: String) {
    val nav = LocalNavigator.current
    val messenger = LocalMessenger.current
    val scope = rememberCoroutineScope()
    val repo = remember { sl<LocationRepository>() }
    var askDelete by remember { mutableStateOf(false) }
    val load by rememberLoad(locationId) { repo.byId(locationId).getOrThrow() }

    GkScreenScaffold(header = { GkHeader("Detalhe do local", "F8") }) {
        LoadContent(load) { zone ->
            val isGps = zone.kind == LocationKind.GPS
            Box(Modifier.fillMaxWidth().height(120.dp).background(AppColors.primarySoft, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                Icon(if (isGps) Icons.Outlined.Map else Icons.Rounded.WifiTethering, contentDescription = null, tint = AppColors.primary, modifier = Modifier.padding(4.dp).height(48.dp).width(48.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text(zone.name, style = AppType.h2)
            Spacer(Modifier.height(12.dp))
            GkCard {
                GkInfoRow("Tipo", if (isGps) "GPS (lat/lon/raio)" else "Wi-Fi/BLE (SSIDs)")
                GkDivider()
                if (isGps) {
                    GkInfoRow("Latitude", String.format(Locale.ROOT, "%.7f", zone.latitude ?: 0.0))
                    GkDivider()
                    GkInfoRow("Longitude", String.format(Locale.ROOT, "%.7f", zone.longitude ?: 0.0))
                    GkDivider()
                    GkInfoRow("Raio", "${zone.radiusMeters} m")
                } else {
                    zone.wifiIds.forEachIndexed { i, id ->
                        if (i > 0) GkDivider()
                        GkInfoRow("ID ${i + 1}", id)
                    }
                }
                GkDivider()
                GkInfoRow("Registado por", zone.createdBy)
            }
            Spacer(Modifier.height(16.dp))
            GkBanner(
                tone = GkBannerTone.INFO,
                message = "Os locais servem para detectar a presença no campus (lembretes F4) e validar levantamento/devolução no DTI.",
            )
            Spacer(Modifier.height(16.dp))
            if (zone.isDti) {
                GkBanner(tone = GkBannerTone.WARNING, message = "O balcão do DTI não pode ser eliminado: é onde se levanta e devolve.")
            } else {
                GkButton("Eliminar local", icon = Icons.Outlined.Delete, variant = GkButtonVariant.DANGER, onClick = { askDelete = true })
            }
            if (askDelete) {
                AlertDialog(
                    onDismissRequest = { askDelete = false },
                    title = { Text("Eliminar local?") },
                    text = { Text("Eliminar \"${zone.name}\" da lista global de locais?") },
                    confirmButton = {
                        TextButton(onClick = {
                            askDelete = false
                            scope.launch {
                                repo.remove(zone.id).fold(
                                    ok = {
                                        messenger.show("Local eliminado.")
                                        nav.pop()
                                    },
                                    err = messenger::show,
                                )
                            }
                        }) { Text("Eliminar", color = AppColors.danger) }
                    },
                    dismissButton = { TextButton(onClick = { askDelete = false }) { Text("Cancelar") } },
                    containerColor = AppColors.surface,
                )
            }
        }
    }
}

/** L3 · Registar local (F8). */
@Composable
fun RegistarLocalScreen() {
    val nav = LocalNavigator.current
    val state = LocalAppState.current
    val messenger = LocalMessenger.current
    val scope = rememberCoroutineScope()
    var name by rememberSaveable { mutableStateOf("") }
    var lat by rememberSaveable { mutableStateOf("") }
    var lon by rememberSaveable { mutableStateOf("") }
    var radius by rememberSaveable { mutableStateOf("20") }
    var wifi by rememberSaveable { mutableStateOf("") }
    var kind by rememberSaveable { mutableStateOf(LocationKind.GPS) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun parse(v: String) = v.trim().replace(',', '.').toDoubleOrNull()

    fun save() {
        val la = parse(lat)
        val lo = parse(lon)
        val ra = radius.trim().toIntOrNull()
        val ids = wifi.split(',', '\n').map { it.trim() }.filter { it.isNotEmpty() }
        error = when {
            name.isBlank() -> "Indique o nome do local."
            kind == LocationKind.GPS && (la == null || lo == null || ra == null) -> "Preencha latitude, longitude e raio válidos."
            kind == LocationKind.GPS && la!! !in -90.0..90.0 -> "A latitude deve estar entre -90 e 90."
            kind == LocationKind.GPS && lo!! !in -180.0..180.0 -> "A longitude deve estar entre -180 e 180."
            kind == LocationKind.GPS && ra!! !in 5..1000 -> "O raio deve estar entre 5 e 1000 metros."
            kind == LocationKind.WIFI_BLE && ids.isEmpty() -> "Indique pelo menos um SSID/ID de Wi-Fi/BLE."
            else -> null
        }
        if (error != null) return
        busy = true
        val id = "loc-${System.currentTimeMillis()}"
        val zone = if (kind == LocationKind.GPS) {
            LocationZone(id, name.trim(), LocationKind.GPS, latitude = la, longitude = lo, radiusMeters = ra, createdBy = state.displayName)
        } else {
            LocationZone(id, name.trim(), LocationKind.WIFI_BLE, wifiIds = ids, createdBy = state.displayName)
        }
        scope.launch {
            sl<LocationRepository>().add(zone).fold(
                ok = {
                    messenger.show("Local registado.")
                    nav.pop()
                },
                err = { error = it },
            )
            busy = false
        }
    }

    GkScreenScaffold(header = { GkHeader("Registar local", "F8") }) {
        GkTextField("Nome do local", name, { name = it; error = null }, hint = "Ex.: Laboratório de Redes", icon = Icons.Outlined.Place)
        Spacer(Modifier.height(16.dp))
        Text("Tipo de coordenada", style = AppType.label)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KindChip("GPS", kind == LocationKind.GPS, Modifier.weight(1f)) { kind = LocationKind.GPS; error = null }
            KindChip("Wi-Fi/BLE", kind == LocationKind.WIFI_BLE, Modifier.weight(1f)) { kind = LocationKind.WIFI_BLE; error = null }
        }
        Spacer(Modifier.height(16.dp))
        if (kind == LocationKind.GPS) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GkTextField("Latitude", lat, { lat = it; error = null }, hint = "38.7343829", keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
                GkTextField("Longitude", lon, { lon = it; error = null }, hint = "-9.1403882", keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
            GkTextField("Raio (metros)", radius, { radius = it; error = null }, hint = "20", keyboardType = KeyboardType.Number, icon = Icons.Rounded.RadioButtonChecked)
        } else {
            GkTextField("SSIDs / IDs de BLE (separados por vírgula)", wifi, { wifi = it; error = null }, hint = "ISPTEC-EST-01, BLE-BEACON-02", icon = Icons.Rounded.Wifi, maxLines = 2)
        }
        error?.let {
            Spacer(Modifier.height(12.dp))
            GkErrorText(it)
        }
        Spacer(Modifier.height(20.dp))
        GkButton(if (busy) "A guardar…" else "Guardar local", onClick = if (busy) null else ::save)
    }
}

@Composable
private fun KindChip(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) AppColors.primary else AppColors.surfaceAlt,
        border = BorderStroke(1.dp, if (selected) AppColors.primary else AppColors.border),
        modifier = modifier,
    ) {
        Box(Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
            Text(label, style = AppType.label.copy(fontSize = 14.sp, color = if (selected) Color.White else AppColors.ink))
        }
    }
}
