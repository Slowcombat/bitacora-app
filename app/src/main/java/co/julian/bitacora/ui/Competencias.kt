package co.julian.bitacora.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import co.julian.bitacora.data.Competencia
import co.julian.bitacora.data.Competencias
import co.julian.bitacora.data.Estado
import co.julian.bitacora.data.Logica
import co.julian.bitacora.data.Store
import java.time.LocalDate

@Composable
private fun colorNivel(n: Int): Pair<Color, Color> = when (n) {
    3 -> MaterialTheme.colorScheme.onPrimary to MaterialTheme.colorScheme.primary
    2 -> MaterialTheme.colorScheme.onPrimaryContainer to MaterialTheme.colorScheme.primaryContainer
    1 -> MaterialTheme.colorScheme.onTertiaryContainer to MaterialTheme.colorScheme.tertiaryContainer
    else -> MaterialTheme.colorScheme.onSurfaceVariant to MaterialTheme.colorScheme.surfaceVariant
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilaCompetencia(e: Estado, c: Competencia, mostrarSemana: Boolean) {
    val ctx = LocalContext.current
    var abierta by remember { mutableStateOf(false) }
    val nivel = Competencias.nivel(e, c.id)
    val (texto, fondo) = colorNivel(nivel)
    Column(Modifier.fillMaxWidth().clickable { abierta = !abierta }.padding(vertical = 6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(c.nombre, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                if (mostrarSemana) {
                    Text("Semana ${c.semana}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Pastilla(Competencias.NIVELES[nivel], texto, fondo)
        }
        if (abierta) {
            Text(
                "Cómo demostrarlo: ${c.demostrar}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 6.dp),
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                Competencias.NIVELES.forEachIndexed { i, n ->
                    val cambiar = {
                        Store.update(ctx) { st -> st.copy(competencias = st.competencias + (c.id to i)) }
                    }
                    if (i == nivel) Button(onClick = cambiar) { Text(n) } else OutlinedButton(onClick = cambiar) { Text(n) }
                }
            }
        }
    }
}

/** En Hoy: lo de la hoja de vida que trabajas esta semana. */
@Composable
fun TarjetaCompetenciasSemana(e: Estado, fecha: LocalDate) {
    val semana = Logica.semanaPlan(fecha)
    var lista = Competencias.deSemana(semana)
    var titulo = "Tu hoja de vida: esta semana"
    var nota = "Toca cada habilidad para ver cómo demostrarla y marca tu nivel."
    if (lista.isEmpty()) {
        // Semanas sin habilidades propias (1 y 2, de lógica): muestra lo que viene.
        val proxima = Competencias.LISTA.map { it.semana }.filter { it > semana }.minOrNull()
        lista = proxima?.let { Competencias.deSemana(it) } ?: emptyList()
        titulo = "Tu hoja de vida: lo que viene"
        nota = "Esta semana es de lógica, la base para todo lo demás. En la semana $proxima empiezas a demostrar esto. Ya puedes abrirlas y ver cómo se demuestra cada una."
    }
    if (lista.isEmpty()) return
    val demostradas = Competencias.LISTA.count { Competencias.nivel(e, it.id) >= 3 }
    Tarjeta(titulo) {
        Text(
            "$demostradas de ${Competencias.LISTA.size} habilidades demostradas · la lista completa está en Progreso",
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(nota, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        lista.forEach { FilaCompetencia(e, it, mostrarSemana = false) }
    }
}

/** En Progreso: todas las habilidades de la hoja de vida, agrupadas. */
@Composable
fun TarjetaCompetencias(e: Estado) {
    var todas by remember { mutableStateOf(false) }
    val avance = Competencias.avance(e)
    val demostradas = Competencias.LISTA.count { Competencias.nivel(e, it.id) >= 3 }
    Tarjeta(
        "Tu hoja de vida",
        accion = { TextButton(onClick = { todas = !todas }) { Text(if (todas) "Ocultar" else "Ver todas") } },
    ) {
        Text("$demostradas de ${Competencias.LISTA.size} habilidades demostradas · $avance %", style = MaterialTheme.typography.bodyMedium)
        LinearProgressIndicator(progress = { avance / 100f }, modifier = Modifier.fillMaxWidth())
        if (todas) {
            Competencias.LISTA.groupBy { it.grupo }.forEach { (grupo, lista) ->
                HorizontalDivider(Modifier.padding(top = 4.dp))
                Etiqueta(grupo)
                lista.forEach { FilaCompetencia(e, it, mostrarSemana = true) }
            }
        } else {
            val pendientes = Competencias.LISTA
                .filter { Competencias.nivel(e, it.id) < 3 && it.semana <= Logica.semanaPlan(LocalDate.now()) }
            if (pendientes.isNotEmpty()) {
                Etiqueta("Pendientes de semanas ya vistas")
                pendientes.take(5).forEach { FilaCompetencia(e, it, mostrarSemana = true) }
            }
        }
    }
}
