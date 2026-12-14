package co.julian.bitacora.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import co.julian.bitacora.data.Bloque
import co.julian.bitacora.data.Estado
import co.julian.bitacora.data.Logica
import co.julian.bitacora.data.Novedad
import co.julian.bitacora.data.Store
import java.time.LocalDate

/**
 * Tarjeta para avisar que el día cambió: otro turno, un día libre, una prueba técnica o un imprevisto.
 * Rearma la agenda del día (o de todos los días iguales) contando 1 hora de traslado.
 */
@Composable
fun TarjetaNovedad(e: Estado, fecha: LocalDate) {
    val ctx = LocalContext.current
    val k = fecha.toString()
    val actual = e.novedades[k]
    var abierto by remember(k) { mutableStateOf(false) }

    Tarjeta("¿Cambió algo hoy?") {
        if (actual != null) {
            Text(Logica.textoNovedad(actual), style = MaterialTheme.typography.bodyMedium)
            Text(
                if (actual.tipo == "otra") "Quedó en tu registro para la próxima revisión."
                else "La agenda y los avisos ya se ajustaron. Queda en tu registro para la próxima revisión.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { abierto = true }) { Text("Cambiar") }
                TextButton(onClick = {
                    Store.update(ctx) { st ->
                        val clave = "${Logica.fase(fecha)}-${Logica.dow(fecha)}"
                        st.copy(
                            novedades = st.novedades - k,
                            dias = st.dias - k,
                            semana = if (actual.permanente) st.semana - clave else st.semana,
                        )
                    }
                }) { Text("Quitar novedad") }
            }
        } else {
            Text(
                "Si te cambian el turno, tienes el día libre, una prueba técnica o un imprevisto, regístralo y la agenda se rearma sola.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(onClick = { abierto = true }, modifier = Modifier.fillMaxWidth()) { Text("Registrar novedad") }
        }
    }

    if (abierto) DialogoNovedad(e, fecha, actual) { abierto = false }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun DialogoNovedad(e: Estado, fecha: LocalDate, previa: Novedad?, cerrar: () -> Unit) {
    val ctx = LocalContext.current
    val k = fecha.toString()
    val dow = Logica.dow(fecha)
    var tipo by remember { mutableStateOf(previa?.tipo ?: "turno") }
    var inicio by remember { mutableStateOf(previa?.inicio ?: "") }
    var fin by remember { mutableStateOf(previa?.fin ?: "") }
    var nota by remember { mutableStateOf(previa?.nota ?: "") }
    var permanente by remember { mutableStateOf(previa?.permanente ?: false) }
    var presencial by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    val nombreDia = Logica.NOMBRES_DIAS[dow].lowercase()
    val plural = if (nombreDia == "sábado" || nombreDia == "domingo") nombreDia + "s" else nombreDia

    AlertDialog(
        onDismissRequest = cerrar,
        title = { Text("Novedad del ${fecha.dayOfMonth} de ${Logica.nombreMes(fecha)}") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Logica.TIPOS_NOVEDAD.forEach { (id, nombre) ->
                        FilterChip(selected = tipo == id, onClick = { tipo = id; error = null }, label = { Text(nombre) })
                    }
                }
                when (tipo) {
                    "turno" -> {
                        Text("¿A qué horas trabajas?", style = MaterialTheme.typography.bodyMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(onClick = { elegirHora(ctx, inicio.ifBlank { "8:00" }) { inicio = it } }) { Text(inicio.ifBlank { "Entrada" }) }
                            Text("a")
                            OutlinedButton(onClick = { elegirHora(ctx, fin.ifBlank { "15:00" }) { fin = it } }) { Text(fin.ifBlank { "Salida" }) }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Aplicar a todos los $plural", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = permanente, onCheckedChange = { permanente = it })
                        }
                        Text(
                            "El estudio se acomoda en los huecos libres, contando 1 hora de traslado de ida y de vuelta.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    "prueba" -> {
                        Text("¿A qué hora es?", style = MaterialTheme.typography.bodyMedium)
                        OutlinedButton(onClick = { elegirHora(ctx, inicio.ifBlank { "9:00" }) { inicio = it } }) { Text(inicio.ifBlank { "Hora" }) }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Es presencial (sumar traslado)", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = presencial, onCheckedChange = { presencial = it })
                        }
                    }
                    "libre" -> Text("Se arma un día largo de estudio con un simulacro corto y postulaciones.", style = MaterialTheme.typography.bodySmall)
                    "imprevisto" -> Text("Solo queda lo mínimo: un ejercicio corto para no romper la racha.", style = MaterialTheme.typography.bodySmall)
                    else -> Text("No cambia la agenda; solo queda anotada para la revisión.", style = MaterialTheme.typography.bodySmall)
                }
                OutlinedTextField(
                    value = nota,
                    onValueChange = { nota = it },
                    label = { Text(if (tipo == "prueba") "Empresa y qué evalúan (opcional)" else "Detalle (opcional)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            Button(onClick = {
                val bloques: List<Bloque>? = when (tipo) {
                    "turno" -> {
                        val a = Logica.parseHora(inicio)
                        val b = Logica.parseHora(fin)
                        if (a == null || b == null || !b.isAfter(a)) {
                            error = "Elige la hora de entrada y una salida posterior."
                            return@Button
                        }
                        Logica.agendaTurno(inicio, fin, gym = dow in setOf(1, 3, 5))
                    }
                    "prueba" -> {
                        if (Logica.parseHora(inicio) == null) {
                            error = "Elige la hora de la prueba."
                            return@Button
                        }
                        Logica.agendaPrueba(e, fecha, inicio, presencial)
                    }
                    "libre" -> Logica.agendaLibre()
                    "imprevisto" -> Logica.agendaImprevisto(e, fecha)
                    else -> null
                }
                val esPermanente = tipo == "turno" && permanente
                val novedad = Novedad(
                    tipo = tipo,
                    inicio = if (tipo == "turno" || tipo == "prueba") inicio else "",
                    fin = if (tipo == "turno") fin else "",
                    nota = nota.trim(),
                    permanente = esPermanente,
                )
                Store.update(ctx) { st ->
                    val clave = "${Logica.fase(fecha)}-$dow"
                    // Si antes era permanente y ya no, vuelve el horario semanal normal.
                    val semanaBase = if (previa?.permanente == true && !esPermanente) st.semana - clave else st.semana
                    when {
                        bloques == null -> st.copy(
                            novedades = st.novedades + (k to novedad),
                            semana = semanaBase,
                            dias = if (previa != null && previa.tipo != "otra") st.dias - k else st.dias,
                        )
                        esPermanente -> st.copy(
                            novedades = st.novedades + (k to novedad),
                            semana = semanaBase + (clave to bloques),
                            dias = st.dias - k,
                        )
                        else -> st.copy(
                            novedades = st.novedades + (k to novedad),
                            semana = semanaBase,
                            dias = st.dias + (k to bloques),
                        )
                    }
                }
                cerrar()
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = cerrar) { Text("Cancelar") } },
    )
}
