package co.julian.bitacora.ui

import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import co.julian.bitacora.data.Ejercicio
import co.julian.bitacora.data.Estado
import co.julian.bitacora.data.Intervalos
import co.julian.bitacora.data.Logica
import co.julian.bitacora.data.RegistroEjercicio
import co.julian.bitacora.data.Rutina
import co.julian.bitacora.data.Rutinas
import co.julian.bitacora.data.Store
import kotlinx.coroutines.delay
import java.time.LocalDate

@Composable
fun EjercicioScreen(e: Estado) {
    val ctx = LocalContext.current
    val hoy = LocalDate.now()
    val clave = hoy.toString()
    val sugerida = Rutinas.deHoy(hoy)
    val todas = Rutinas.todas(Logica.semanaPlan(hoy))
    var elegida by remember { mutableStateOf(sugerida?.id) }
    val rutina = todas.firstOrNull { it.id == elegida }
    val registro = e.entradas[clave]?.ejercicio ?: emptyMap()
    val terminado = e.entradas[clave]?.tareas?.get("ejercicio") == true

    // Descanso: segundos que faltan (0 = sin descanso en curso)
    var descanso by remember { mutableIntStateOf(0) }
    LaunchedEffect(descanso) {
        if (descanso > 0) {
            delay(1000)
            descanso -= 1
        }
    }

    fun guardar(id: String, cambio: (RegistroEjercicio) -> RegistroEjercicio) =
        Store.editarEntrada(ctx, clave) { en ->
            en.copy(ejercicio = en.ejercicio + (id to cambio(en.ejercicio[id] ?: RegistroEjercicio())))
        }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Ejercicio", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                when (sugerida) {
                    null -> "Hoy (${Logica.fechaLarga(hoy)}) toca descanso: camina 20-30 minutos o estira. Si quieres entrenar igual, elige una rutina."
                    Rutinas.PARQUE -> "Hoy toca parque: barras y máquinas."
                    else -> if (sugerida.id == "trote") "Hoy toca trote a las 7:15 (${sugerida.nombre.lowercase()})." else "Hoy toca ${sugerida.nombre} a las 7:15."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(todas) { r ->
                    val nombre = r.nombre.substringBefore(" ·")
                    if (r.id == elegida) Button(onClick = { elegida = r.id }) { Text(nombre) }
                    else OutlinedButton(onClick = { elegida = r.id }) { Text(nombre) }
                }
            }
        }

        if (rutina == null) {
            item {
                Tarjeta("Semana de ejercicio") {
                    Text("Lunes: Casa A · empuje y piernas")
                    Text("Martes: trote por intervalos")
                    Text("Miércoles: Casa B · espalda y cadera")
                    Text("Jueves: trote por intervalos")
                    Text("Viernes: Casa C · cuerpo completo")
                    Text("Sábado: descanso o caminata")
                    Text("Domingo: parque con barras y máquinas")
                    Text(Rutinas.PROGRESION, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            item { CabeceraRutina(rutina, registro, descanso) { descanso = 0 } }
            rutina.intervalos?.let { iv -> item(key = "crono-${iv.hashCode()}") { CronometroTrote(iv) } }
            items(rutina.ejercicios) { ej ->
                TarjetaEjercicio(
                    ej = ej,
                    reg = registro[ej.id] ?: RegistroEjercicio(),
                    ultimo = ultimoPeso(e, ej.id, hoy),
                    onHecho = { v -> guardar(ej.id) { it.copy(hecho = v) }; if (v && ej.descansoSeg > 0) descanso = ej.descansoSeg },
                    onPeso = { p -> guardar(ej.id) { it.copy(peso = p) } },
                    onDescanso = { descanso = ej.descansoSeg },
                )
            }
            item {
                if (terminado) {
                    Tarjeta { Text("Rutina terminada. Buen trabajo.", fontWeight = FontWeight.SemiBold) }
                } else {
                    Button(
                        onClick = {
                            Store.editarEntrada(ctx, clave) { it.copy(tareas = it.tareas + ("ejercicio" to true)) }
                            descanso = 0
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Terminé la rutina") }
                }
            }
            item {
                Text(Rutinas.PROGRESION, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun CabeceraRutina(r: Rutina, registro: Map<String, RegistroEjercicio>, descanso: Int, parar: () -> Unit) {
    val hechos = r.ejercicios.count { registro[it.id]?.hecho == true }
    Tarjeta(r.nombre) {
        Text("${r.lugar} · ${r.duracion} · $hechos de ${r.ejercicios.size} ejercicios", style = MaterialTheme.typography.bodySmall)
        Etiqueta("Calentamiento")
        Text(r.calentamiento, style = MaterialTheme.typography.bodyMedium)
        if (descanso > 0) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Descanso: ${descanso / 60}:${(descanso % 60).toString().padStart(2, '0')}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = parar) { Text("Saltar") }
            }
        }
    }
}

@Composable
private fun TarjetaEjercicio(
    ej: Ejercicio,
    reg: RegistroEjercicio,
    ultimo: String?,
    onHecho: (Boolean) -> Unit,
    onPeso: (String) -> Unit,
    onDescanso: () -> Unit,
) {
    var peso by remember(ej.id, reg.peso) { mutableStateOf(reg.peso) }
    Tarjeta {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = reg.hecho, onCheckedChange = onHecho)
            Column(Modifier.weight(1f)) {
                Text(ej.nombre, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    ej.series + if (ej.descansoSeg > 0) " · descanso ${ej.descansoSeg} s" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Text(ej.como, style = MaterialTheme.typography.bodyMedium)
        val ctx = LocalContext.current
        ej.enlaceVideo?.let { url ->
            OutlinedButton(onClick = {
                runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
            }) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Text("Ver cómo se hace", modifier = Modifier.padding(start = 6.dp))
            }
        }
        if (ej.sugerido.isNotBlank() || ultimo != null) {
            Text(
                listOfNotNull(
                    ej.sugerido.takeIf { it.isNotBlank() }?.let { "Para empezar: $it" },
                    ultimo?.let { "La última vez: $it" },
                ).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = peso,
                onValueChange = { peso = it; onPeso(it) },
                label = { Text(if (ej.sugerido.isBlank()) "Reps o nota" else "Peso usado") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            if (ej.descansoSeg > 0) {
                TextButton(onClick = onDescanso, modifier = Modifier.padding(start = 8.dp).width(110.dp)) {
                    Text("Descanso")
                }
            }
        }
    }
}

/** Cronómetro de intervalos: pita al pasar de trotar a caminar y al terminar. */
@Composable
private fun CronometroTrote(iv: Intervalos) {
    var corriendo by remember { mutableStateOf(false) }
    var ronda by remember { mutableIntStateOf(1) }
    var trotando by remember { mutableStateOf(true) }
    var quedan by remember { mutableIntStateOf(iv.troteSeg) }
    var terminado by remember { mutableStateOf(false) }
    val tono = remember { runCatching { ToneGenerator(AudioManager.STREAM_ALARM, 100) }.getOrNull() }
    val vista = LocalView.current
    DisposableEffect(Unit) { onDispose { tono?.release(); vista.keepScreenOn = false } }
    LaunchedEffect(corriendo) {
        vista.keepScreenOn = corriendo
        while (corriendo) {
            delay(1000)
            quedan -= 1
            if (quedan <= 0) {
                if (trotando && iv.caminarSeg > 0) {
                    trotando = false; quedan = iv.caminarSeg
                    tono?.startTone(ToneGenerator.TONE_PROP_BEEP2, 700)
                } else if (ronda < iv.rondas) {
                    ronda += 1; trotando = true; quedan = iv.troteSeg
                    tono?.startTone(ToneGenerator.TONE_PROP_ACK, 700)
                } else {
                    corriendo = false; terminado = true
                    tono?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 1500)
                }
            }
        }
    }
    fun reiniciar() { corriendo = false; terminado = false; ronda = 1; trotando = true; quedan = iv.troteSeg }

    Tarjeta("Cronómetro de trote") {
        Text(
            when {
                terminado -> "¡Terminaste! Ahora camina 5 minutos y estira."
                iv.rondas == 1 && iv.caminarSeg == 0 -> "Trote seguido"
                else -> "Ronda $ronda de ${iv.rondas} · " + if (trotando) "TROTA" else "CAMINA"
            },
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = if (trotando) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
        )
        if (!terminado) {
            Text(
                "${quedan / 60}:${(quedan % 60).toString().padStart(2, '0')}",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!terminado) {
                Button(onClick = { corriendo = !corriendo }) { Text(if (corriendo) "Pausar" else "Iniciar") }
            }
            OutlinedButton(onClick = { reiniciar() }) { Text("Reiniciar") }
        }
        Text(
            "Suena un pitido al cambiar de trotar a caminar. La pantalla se queda encendida mientras corre el cronómetro.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Último peso o nota que registró para ese ejercicio antes de hoy. */
private fun ultimoPeso(e: Estado, id: String, hoy: LocalDate): String? =
    e.entradas.entries
        .filter { it.key < hoy.toString() }
        .sortedByDescending { it.key }
        .firstNotNullOfOrNull { it.value.ejercicio[id]?.peso?.takeIf { p -> p.isNotBlank() } }
