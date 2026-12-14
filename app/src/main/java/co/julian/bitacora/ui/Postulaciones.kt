package co.julian.bitacora.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import co.julian.bitacora.data.Estado
import co.julian.bitacora.data.Plan
import co.julian.bitacora.data.Postulacion
import co.julian.bitacora.data.Store
import java.time.LocalDate

/** Lista de vacantes con su estado: por postular, postulado, prueba técnica, entrevista, oferta o descartado. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TarjetaPostulaciones(e: Estado) {
    val ctx = LocalContext.current
    var editando by remember { mutableStateOf<Postulacion?>(null) }
    val activas = e.postulaciones.count { it.estado !in setOf("descartado", "por_postular") }
    val orden = Plan.ESTADOS_POSTULACION.map { it.first }

    Tarjeta("Postulaciones") {
        Text(
            "$activas en proceso de ${e.postulaciones.size}. Meta: 2 postulaciones nuevas cada lunes y jueves.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        e.postulaciones.sortedBy { orden.indexOf(it.estado).let { i -> if (it.estado == "descartado") 99 else i } }.forEach { p ->
            HorizontalDivider()
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(p.empresa, fontWeight = FontWeight.SemiBold)
                        Text(p.cargo, style = MaterialTheme.typography.bodySmall)
                    }
                    SelectorEstado(p.estado) { nuevo ->
                        Store.update(ctx) { st ->
                            st.copy(postulaciones = st.postulaciones.map {
                                if (it.id != p.id) it
                                else it.copy(
                                    estado = nuevo,
                                    fecha = if (nuevo != "por_postular" && it.fecha.isBlank()) LocalDate.now().toString() else it.fecha,
                                )
                            })
                        }
                    }
                }
                if (p.nota.isNotBlank()) {
                    Text(p.nota, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (p.enlace.isNotBlank()) {
                        TextButton(onClick = {
                            try {
                                ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(p.enlace)))
                            } catch (_: Exception) {
                            }
                        }) { Text("Abrir vacante") }
                    }
                    TextButton(onClick = { editando = p }) { Text("Editar") }
                    if (p.fecha.isNotBlank()) {
                        Text("desde ${p.fecha}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.align(Alignment.CenterVertically))
                    }
                }
            }
        }
        OutlinedButton(
            onClick = { editando = Postulacion(id = (e.postulaciones.maxOfOrNull { it.id } ?: 0) + 1) },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("+ Agregar vacante") }
    }

    editando?.let { p ->
        DialogoPostulacion(p, existe = e.postulaciones.any { it.id == p.id }) { editando = null }
    }
}

@Composable
private fun SelectorEstado(estado: String, cambiar: (String) -> Unit) {
    var menu by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { menu = true }) { Text(Plan.nombreEstado(estado)) }
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            Plan.ESTADOS_POSTULACION.forEach { (id, nombre) ->
                DropdownMenuItem(text = { Text(nombre) }, onClick = { cambiar(id); menu = false })
            }
        }
    }
}

@Composable
private fun DialogoPostulacion(inicial: Postulacion, existe: Boolean, cerrar: () -> Unit) {
    val ctx = LocalContext.current
    var empresa by remember { mutableStateOf(inicial.empresa) }
    var cargo by remember { mutableStateOf(inicial.cargo) }
    var enlace by remember { mutableStateOf(inicial.enlace) }
    var nota by remember { mutableStateOf(inicial.nota) }

    AlertDialog(
        onDismissRequest = cerrar,
        title = { Text(if (existe) "Editar vacante" else "Nueva vacante") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(empresa, { empresa = it }, label = { Text("Empresa") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(cargo, { cargo = it }, label = { Text("Cargo") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(enlace, { enlace = it }, label = { Text("Enlace (opcional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(nota, { nota = it }, label = { Text("Notas (opcional)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                enabled = empresa.isNotBlank(),
                onClick = {
                    val nueva = inicial.copy(empresa = empresa.trim(), cargo = cargo.trim(), enlace = enlace.trim(), nota = nota.trim())
                    Store.update(ctx) { st ->
                        st.copy(postulaciones = if (existe) st.postulaciones.map { if (it.id == nueva.id) nueva else it } else st.postulaciones + nueva)
                    }
                    cerrar()
                },
            ) { Text("Guardar") }
        },
        dismissButton = {
            Row {
                if (existe) {
                    TextButton(onClick = {
                        Store.update(ctx) { st -> st.copy(postulaciones = st.postulaciones.filter { it.id != inicial.id }) }
                        cerrar()
                    }) { Text("Borrar") }
                }
                TextButton(onClick = cerrar) { Text("Cancelar") }
            }
        },
    )
}
