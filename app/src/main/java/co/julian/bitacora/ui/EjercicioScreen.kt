package co.julian.bitacora.ui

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
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import co.julian.bitacora.data.Ejercicio
import co.julian.bitacora.data.Estado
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
    var elegida by remember { mutableStateOf(sugerida?.id) }
    val rutina = Rutinas.TODAS.firstOrNull { it.id == elegida }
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
                    else -> "Hoy toca ${sugerida.nombre} a las 7:15."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(Rutinas.TODAS) { r ->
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
                    Text("Miércoles: Casa B · espalda y cadera")
                    Text("Viernes: Casa C · cuerpo completo")
                    Text("Domingo: parque con barras y máquinas")
                    Text("Martes, jueves y sábado: caminar o descansar")
                    Text(Rutinas.PROGRESION, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            item { CabeceraRutina(rutina, registro, descanso) { descanso = 0 } }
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

/** Último peso o nota que registró para ese ejercicio antes de hoy. */
private fun ultimoPeso(e: Estado, id: String, hoy: LocalDate): String? =
    e.entradas.entries
        .filter { it.key < hoy.toString() }
        .sortedByDescending { it.key }
        .firstNotNullOfOrNull { it.value.ejercicio[id]?.peso?.takeIf { p -> p.isNotBlank() } }
