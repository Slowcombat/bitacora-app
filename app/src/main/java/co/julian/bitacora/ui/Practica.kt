package co.julian.bitacora.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import co.julian.bitacora.data.Curso
import co.julian.bitacora.data.Estado
import co.julian.bitacora.data.Niveles
import co.julian.bitacora.data.ResultadoSimulacro
import kotlinx.coroutines.delay
import java.time.LocalDate

// ─────────────── Repaso espaciado ───────────────

@Composable
fun RepasoScreen(e: Estado, salir: () -> Unit) {
    val ctx = LocalContext.current
    // Lista fija al entrar, para que no cambie mientras respondes.
    val lista = remember { Niveles.repasosPendientes(e).shuffled().take(10) }
    var i by rememberSaveable { mutableIntStateOf(0) }
    var aciertos by rememberSaveable { mutableIntStateOf(0) }
    BackHandler { salir() }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = salir) { Icon(Icons.Filled.ArrowBack, contentDescription = "Salir") }
            Text("Repaso de lo que fallaste", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        Box(Modifier.weight(1f)) {
            if (i < lista.size) {
                val item = lista[i]
                PreguntaQuiz(item.pregunta, i + 1, lista.size, MaterialTheme.colorScheme.primary, key = "rep-$i") { ok ->
                    Niveles.responderRepaso(ctx, item, ok)
                    if (ok) aciertos += 1
                    i += 1
                }
            } else {
                if (aciertos > 0) Confeti()
                Column(
                    Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text("Repaso terminado", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("$aciertos de ${lista.size} correctas · +${aciertos * 5} XP", style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Las que acertaste vuelven en 3 y luego en 7 días; las que fallaste, mañana. Así se quedan en la memoria a largo plazo.",
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(20.dp))
                    Button(onClick = salir, modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("Volver al mapa") }
                }
            }
        }
    }
}

// ─────────────── Simulacro de prueba técnica ───────────────

private const val MINUTOS_SIMULACRO = 90

@Composable
fun SimulacroScreen(e: Estado, curso: Curso, irAAjustes: () -> Unit, salir: () -> Unit) {
    val ctx = LocalContext.current
    var ids by rememberSaveable { mutableStateOf("") }          // retos elegidos, separados por coma
    var inicio by rememberSaveable { mutableLongStateOf(0L) }    // System.currentTimeMillis al empezar
    var resueltos by rememberSaveable { mutableStateOf("") }     // ids resueltos, separados por coma
    var actual by rememberSaveable { mutableIntStateOf(0) }
    var entregado by rememberSaveable { mutableStateOf<String?>(null) } // "resueltos/total/minutos"
    var confirmarSalir by remember { mutableStateOf(false) }
    var restante by remember { mutableLongStateOf(0L) }

    val todos = remember { Niveles.retosParaSimulacro(curso) }
    val elegidos = ids.split(",").filter { it.isNotBlank() }.mapNotNull { id -> todos.firstOrNull { it.id == id } }
    val setResueltos = resueltos.split(",").filter { it.isNotBlank() }.toSet()

    fun entregar() {
        val min = ((System.currentTimeMillis() - inicio) / 60_000).toInt().coerceIn(0, MINUTOS_SIMULACRO)
        Niveles.guardarSimulacro(ctx, ResultadoSimulacro(LocalDate.now().toString(), setResueltos.size, elegidos.size, min, elegidos.map { it.id }))
        entregado = "${setResueltos.size}/${elegidos.size}/$min"
    }

    LaunchedEffect(inicio, entregado) {
        while (inicio > 0 && entregado == null) {
            restante = MINUTOS_SIMULACRO * 60_000L - (System.currentTimeMillis() - inicio)
            if (restante <= 0) { entregar(); break }
            delay(1000)
        }
    }

    BackHandler { if (inicio > 0 && entregado == null) confirmarSalir = true else salir() }
    if (confirmarSalir) {
        AlertDialog(
            onDismissRequest = { confirmarSalir = false },
            title = { Text("¿Entregar la prueba?") },
            text = { Text("Si sales ahora se entrega con lo que llevas resuelto.") },
            confirmButton = { TextButton(onClick = { confirmarSalir = false; entregar() }) { Text("Entregar") } },
            dismissButton = { TextButton(onClick = { confirmarSalir = false }) { Text("Seguir") } },
        )
    }

    when {
        entregado != null -> {
            val (ok, total, min) = entregado!!.split("/").map { it.toInt() }
            Box(Modifier.fillMaxSize()) {
                if (ok > 0) Confeti()
                Column(
                    Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text("$ok de $total", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.ExtraBold)
                    Text("retos resueltos en $min minutos · +${ok * 20} XP", style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        when (ok) {
                            total -> "¡Excelente! Así se pasa una prueba técnica. Haz otro simulacro en unos días."
                            0 -> "No pasa nada: repasa los niveles de esos temas y vuelve a intentarlo. Mira las soluciones en sus niveles."
                            else -> "Vas bien. Repasa en sus niveles los retos que no salieron."
                        },
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(20.dp))
                    Button(onClick = { ids = ""; inicio = 0L; resueltos = ""; actual = 0; entregado = null; salir() }, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                        Text("Volver al mapa")
                    }
                }
            }
        }
        inicio == 0L -> IntroSimulacro(e, salir) {
            ids = todos.shuffled().take(3).joinToString(",") { it.id }
            resueltos = ""
            actual = 0
            inicio = System.currentTimeMillis()
        }
        else -> Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                val s = (restante / 1000).coerceAtLeast(0)
                Text(
                    "%d:%02d:%02d".format(s / 3600, (s % 3600) / 60, s % 60),
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (s < 600) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Button(onClick = { confirmarSalir = true }) { Text("Entregar") }
            }
            Row(Modifier.padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                elegidos.forEachIndexed { n, r ->
                    val hecho = r.id in setResueltos
                    val texto = "Reto ${n + 1}" + if (hecho) " ✓" else ""
                    if (n == actual) Button(onClick = { actual = n }) { Text(texto) }
                    else OutlinedButton(onClick = { actual = n }) { Text(texto, color = if (hecho) Color(0xFF14B86A) else MaterialTheme.colorScheme.onSurface) }
                }
            }
            Box(Modifier.weight(1f)) {
                elegidos.getOrNull(actual)?.let { r ->
                    EditorReto(e, r, irAAjustes, terminar = {}, prueba = true, alResolver = {
                        resueltos = (setResueltos + r.id).joinToString(",")
                    })
                }
            }
        }
    }
}

@Composable
private fun IntroSimulacro(e: Estado, salir: () -> Unit, empezar: () -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = salir) { Icon(Icons.Filled.ArrowBack, contentDescription = "Salir") }
                Text("Prueba técnica", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
        }
        item {
            Tarjeta("Como en Coderbyte") {
                Text("• 3 retos al azar de los niveles de cadenas, números, arreglos y simulacros.")
                Text("• $MINUTOS_SIMULACRO minutos en total. Al acabarse el tiempo se entrega sola.")
                Text("• Sin pistas, sin soluciones y sin IA. Puedes probar tu código todas las veces que quieras.")
                Text("• Cada reto resuelto da 20 XP.")
                Text(
                    "Hazla con calma, en un lugar sin interrupciones. Si eliges JavaScript, la revisión es real y funciona sin internet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        item {
            Button(onClick = empezar, modifier = Modifier.fillMaxWidth().height(54.dp)) { Text("Empezar la prueba") }
        }
        if (e.simulacros.isNotEmpty()) {
            item { Etiqueta("Tus pruebas anteriores") }
            items(e.simulacros.take(10)) { s ->
                Tarjeta {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(s.fecha, modifier = Modifier.weight(1f))
                        Text("${s.resueltos}/${s.total} · ${s.minutos} min", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
