package co.julian.bitacora.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import co.julian.bitacora.data.EjecutorJs
import co.julian.bitacora.data.EjecutorSql
import co.julian.bitacora.data.Estado
import co.julian.bitacora.data.IA
import co.julian.bitacora.data.Niveles
import co.julian.bitacora.data.Reto
import co.julian.bitacora.data.Revision
import co.julian.bitacora.data.Store
import kotlinx.coroutines.launch

private val SIMBOLOS = listOf("⇥", "{", "}", "(", ")", "[", "]", ";", "=", "\"", "'", "<", ">", "+", "-", "*", "/", "%", "!", "&", "|", ":", ".", ",", "_")

/** Reto de código: escribir, probar contra los casos y avanzar. puntos: 2 resuelto solo, 1 con la solución vista, 0 saltado. */
@Composable
fun EditorReto(
    e: Estado,
    r: Reto,
    irAAjustes: () -> Unit,
    terminar: (Int) -> Unit,
    /** Modo prueba técnica: sin pistas, sin solución y sin saltar. */
    prueba: Boolean = false,
    alResolver: () -> Unit = {},
) {
    val ctx = LocalContext.current
    val alcance = rememberCoroutineScope()
    val esSql = r.tipo == "sql"
    val lenguaje = if (esSql) "sql" else e.lenguaje
    val clave = "${r.id}:$lenguaje"
    var codigo by remember(clave) {
        val inicial = e.codigos[clave] ?: if (esSql) "SELECT " else Niveles.plantilla(r, lenguaje)
        mutableStateOf(TextFieldValue(inicial, TextRange(inicial.length)))
    }
    var revision by remember(clave) { mutableStateOf<Revision?>(null) }
    var probando by remember { mutableStateOf(false) }
    var verPista by remember(r.id) { mutableStateOf(false) }
    var pistaIA by remember(r.id) { mutableStateOf<String?>(null) }
    var pidiendoPista by remember { mutableStateOf(false) }
    var verSolucion by remember(r.id) { mutableStateOf(false) }
    var vioSolucion by remember(r.id) { mutableStateOf(false) }

    fun guardar() {
        val t = codigo.text
        Store.update(ctx) { st -> st.copy(codigos = st.codigos + (clave to t)) }
    }
    val guardarActual by rememberUpdatedState(::guardar)
    DisposableEffect(clave) { onDispose { guardarActual() } }

    fun insertar(s: String) {
        val texto = if (s == "⇥") (if (lenguaje == "js") "  " else "    ") else s
        val sel = codigo.selection
        val nuevo = codigo.text.substring(0, sel.min) + texto + codigo.text.substring(sel.max)
        codigo = TextFieldValue(nuevo, TextRange(sel.min + texto.length))
    }

    fun probar() {
        guardar()
        probando = true
        revision = null
        alcance.launch {
            revision = try {
                if (esSql) EjecutorSql.ejecutar(ctx, r, codigo.text)
                else if (lenguaje == "js") EjecutorJs.ejecutar(ctx, r, codigo.text)
                else if (!IA.hayTexto(e.ajustes)) Revision(emptyList(), "Para revisar ${Niveles.nombreLenguaje(lenguaje)} hace falta tu clave gratuita de Gemini en Ajustes. JavaScript se revisa sin internet.")
                else Niveles.revisionDe(r, IA.pedir(e.ajustes, Niveles.promptRevision(r, lenguaje, codigo.text), maxTokens = 1500))
            } catch (ex: Exception) {
                Revision(emptyList(), ex.message ?: "No se pudo revisar. Intenta de nuevo.")
            }
            probando = false
            if (revision?.todoBien == true) {
                Sonidos.victoria()
                alResolver()
            } else Sonidos.fallo()
        }
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Etiqueta("Reto de código" + if (r.coderbyte.isNotBlank()) " · en Coderbyte: ${r.coderbyte}" else "")
            Text(r.titulo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(r.enunciado, style = MaterialTheme.typography.bodyMedium)
        }
        if (esSql) {
            item { Tarjeta("Tablas de ejemplo") { BloqueCodigo(r.sqlTablas) } }
        } else {
            item {
                Tarjeta("Ejemplos") {
                    r.tests.take(2).forEach { c ->
                        Text("Entrada: ${Niveles.entrada(c)}\nSalida: ${Niveles.texto(c.esperado)}", fontFamily = FontFamily.Monospace, fontSize = 13.sp)
                    }
                }
            }
            item {
                SelectorLenguaje(lenguaje) { l ->
                    guardar()
                    Store.update(ctx) { it.copy(lenguaje = l) }
                }
            }
        }
        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E1E2A), RoundedCornerShape(12.dp))
                    .padding(12.dp),
            ) {
                BasicTextField(
                    value = codigo,
                    onValueChange = { codigo = it },
                    textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 14.sp, color = Color(0xFFE6E6F0), lineHeight = 20.sp),
                    cursorBrush = SolidColor(Color(0xFF9CC2FF)),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.None,
                        autoCorrectEnabled = false,
                        keyboardType = KeyboardType.Ascii,
                    ),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 220.dp),
                )
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(top = 6.dp)) {
                items(SIMBOLOS) { s ->
                    OutlinedButton(onClick = { insertar(s) }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp), modifier = Modifier.height(38.dp)) {
                        Text(s, fontFamily = FontFamily.Monospace, fontSize = 16.sp)
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { probar() }, enabled = !probando, modifier = Modifier.weight(1f).height(48.dp)) {
                    if (probando) CircularProgressIndicator(Modifier.height(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                    else Text("Probar código")
                }
                if (!prueba) OutlinedButton(onClick = { verPista = true }, modifier = Modifier.height(48.dp)) { Text("Pista") }
            }
            if (!prueba) Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                TextButton(onClick = { verSolucion = !verSolucion; vioSolucion = true }) { Text(if (verSolucion) "Ocultar solución" else "Ver solución") }
                TextButton(onClick = {
                    val p = if (esSql) "SELECT " else Niveles.plantilla(r, lenguaje)
                    codigo = TextFieldValue(p, TextRange(p.length)); revision = null
                }) { Text("Reiniciar") }
                TextButton(onClick = { guardar(); terminar(0) }) { Text("Saltar") }
            }
            if (esSql) {
                Text("SQL se ejecuta de verdad en el celular con SQLite, sin internet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else if (lenguaje != "js") {
                Text(
                    "${Niveles.nombreLenguaje(lenguaje)} lo revisa la IA, que puede equivocarse. JavaScript se ejecuta de verdad en el celular.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (verPista) {
            item {
                Tarjeta("Pista") {
                    Text(r.pista, style = MaterialTheme.typography.bodyMedium)
                    pistaIA?.let { Text(it, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold) }
                    if (pistaIA == null && IA.hayTexto(e.ajustes)) {
                        OutlinedButton(enabled = !pidiendoPista, onClick = {
                            pidiendoPista = true
                            alcance.launch {
                                pistaIA = try {
                                    IA.pedir(e.ajustes, Niveles.promptPista(r, lenguaje, codigo.text, revision?.casos?.firstOrNull { !it.ok }), maxTokens = 400).trim()
                                } catch (ex: Exception) {
                                    ex.message ?: "No se pudo pedir la pista."
                                }
                                pidiendoPista = false
                            }
                        }) { Text(if (pidiendoPista) "Pensando…" else "Pista de la IA sobre mi código") }
                    }
                }
            }
        }
        revision?.let { rev ->
            item {
                if (rev.error.isNotBlank()) {
                    Tarjeta(fondo = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f)) {
                        Text("Error", fontWeight = FontWeight.Bold)
                        Text(rev.error, style = MaterialTheme.typography.bodyMedium)
                        if (rev.comentario.isNotBlank()) BloqueCodigo(rev.comentario)
                        if (rev.error.contains("Ajustes")) TextButton(onClick = irAAjustes) { Text("Ir a Ajustes") }
                    }
                } else {
                    val bien = rev.casos.count { it.ok }
                    Tarjeta(
                        if (rev.todoBien) "¡Pasaste todos los casos!" else "Pasaste $bien de ${rev.casos.size} casos",
                        fondo = if (rev.todoBien) Color(0xFF2EB67D).copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface,
                    ) {
                        if (esSql) rev.casos.firstOrNull()?.let { c ->
                            Etiqueta("Tu resultado")
                            BloqueCodigo(c.obtenido)
                            if (!c.ok) { Etiqueta("Resultado esperado"); BloqueCodigo(c.esperado) }
                        } else rev.casos.forEach { c ->
                            Text(
                                (if (c.ok) "✓ " else "✗ ") + "${r.funcion}(${c.entrada})\n   esperado: ${c.esperado}" +
                                    if (!c.ok) "\n   obtenido: ${c.obtenido}${if (c.error.isNotBlank()) " (${c.error})" else ""}" else "",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                color = if (c.ok) Color(0xFF2EB67D) else MaterialTheme.colorScheme.error,
                            )
                        }
                        if (rev.comentario.isNotBlank() && !rev.todoBien) Text(rev.comentario, style = MaterialTheme.typography.bodyMedium)
                        if (rev.todoBien && !prueba) {
                            Text(r.explicacion, style = MaterialTheme.typography.bodyMedium)
                            Button(onClick = { terminar(if (vioSolucion) 1 else 2) }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                                Text("Continuar")
                            }
                        } else if (rev.todoBien) {
                            Text("Resuelto. Pasa al siguiente reto o entrega la prueba.", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
        if (verSolucion && !prueba) {
            item {
                Tarjeta(if (esSql) "Solución en SQL" else "Solución en ${Niveles.nombreLenguaje(lenguaje)}") {
                    BloqueCodigo(if (esSql) r.sqlSolucion else r.soluciones.de(lenguaje))
                    Text(r.explicacion, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "Escríbela tú mismo en el editor sin copiar y pruébala: así se te queda. Al haberla visto, el reto cuenta la mitad.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
