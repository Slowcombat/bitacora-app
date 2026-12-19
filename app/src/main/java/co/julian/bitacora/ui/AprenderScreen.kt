package co.julian.bitacora.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import co.julian.bitacora.data.Curso
import co.julian.bitacora.data.Estado
import co.julian.bitacora.data.Nivel
import co.julian.bitacora.data.Niveles
import co.julian.bitacora.data.Pregunta
import co.julian.bitacora.data.Store
import co.julian.bitacora.data.Unidad

/** Meta diaria de XP (un nivel completo da entre 50 y 70). */
private const val META_XP = 50

fun colorDe(hex: String): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (_: Exception) {
    Color(0xFF4F7CFF)
}

/** Pestaña Aprender: mapa de niveles, lecciones y, dentro, el examen diario de siempre. */
@Composable
fun AprenderScreen(e: Estado, irAAjustes: () -> Unit) {
    val ctx = LocalContext.current
    var ruta by rememberSaveable { mutableStateOf("prog") }    // prog | ingles
    val ingles = ruta == "ingles"
    val curso = remember(ruta) { if (ingles) Niveles.cursoIngles(ctx) else Niveles.curso(ctx) }
    var vista by rememberSaveable { mutableStateOf("mapa") }   // mapa | examen | repaso | simulacro | moto | n:<id>

    when {
        vista == "examen" -> Column(Modifier.fillMaxSize()) {
            BackHandler { vista = "mapa" }
            TextButton(onClick = { vista = "mapa" }, modifier = Modifier.padding(start = 8.dp, top = 4.dp)) {
                Icon(Icons.Filled.ArrowBack, contentDescription = null)
                Text("Volver a los niveles", modifier = Modifier.padding(start = 6.dp))
            }
            Box(Modifier.weight(1f)) { ExamenScreen(e, irAAjustes) }
        }
        vista.startsWith("n:") -> {
            val id = vista.removePrefix("n:")
            val unidad = curso.unidades.firstOrNull { u -> u.niveles.any { it.id == id } }
            val nivel = unidad?.niveles?.firstOrNull { it.id == id }
            if (unidad == null || nivel == null) LaunchedEffect(id) { vista = "mapa" }
            else LeccionScreen(e, unidad, nivel, irAAjustes, ingles, salir = { vista = "mapa" })
        }
        vista == "repaso" -> RepasoScreen(e, salir = { vista = "mapa" })
        vista == "moto" -> MotoScreen(e, curso, salir = { vista = "mapa" })
        vista == "simulacro" -> SimulacroScreen(e, curso, irAAjustes, salir = { vista = "mapa" })
        else -> MapaNiveles(e, curso, ingles, cambiarRuta = { ruta = it }, abrir = { vista = "n:$it" }, abrirExamen = { vista = "examen" },
            abrirRepaso = { vista = "repaso" }, abrirSimulacro = { vista = "simulacro" }, abrirMoto = { vista = "moto" })
    }
}

@Composable
private fun MapaNiveles(
    e: Estado, curso: Curso, ingles: Boolean, cambiarRuta: (String) -> Unit,
    abrir: (String) -> Unit, abrirExamen: () -> Unit, abrirRepaso: () -> Unit, abrirSimulacro: () -> Unit, abrirMoto: () -> Unit,
) {
    val ctx = LocalContext.current
    val siguiente = Niveles.siguiente(curso, e)
    val total = Niveles.todos(curso).size
    val pasados = Niveles.todos(curso).count { (e.niveles[it.id]?.estrellas ?: 0) > 0 }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("prog" to "Programación", "ingles" to "Inglés").forEach { (id, nombre) ->
                    val sel = (id == "ingles") == ingles
                    if (sel) Button(onClick = { cambiarRuta(id) }, modifier = Modifier.weight(1f).height(46.dp)) { Text(nombre) }
                    else OutlinedButton(onClick = { cambiarRuta(id) }, modifier = Modifier.weight(1f).height(46.dp)) { Text(nombre) }
                }
            }
        }
        item {
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${Niveles.xpTotal(e, ingles)} XP" + if (ingles) " de inglés" else "", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "Racha: ${Niveles.rachaAprender(e, ingles = ingles)} días · $pasados de $total niveles",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                val hoy = Niveles.xpHoy(e, ingles = ingles)
                Text("Meta de hoy: $hoy / $META_XP XP", style = MaterialTheme.typography.bodyMedium)
                LinearProgressIndicator(progress = { (hoy.toFloat() / META_XP).coerceAtMost(1f) }, modifier = Modifier.fillMaxWidth())
                if (!ingles) {
                    Etiqueta("Lenguaje para teoría y retos")
                    SelectorLenguaje(e.lenguaje) { l -> Store.update(ctx) { it.copy(lenguaje = l) } }
                } else {
                    Text("15 a 20 minutos al día más el modo moto en tus trayectos.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (siguiente != null) {
                    Button(onClick = { abrir(siguiente.id) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Text("Continuar", modifier = Modifier.padding(start = 6.dp))
                    }
                }
                if (ingles) OutlinedButton(onClick = abrirMoto, modifier = Modifier.weight(1f)) { Text("Modo moto") }
                else OutlinedButton(onClick = abrirExamen, modifier = Modifier.weight(1f)) { Text("Examen del día") }
            }
        }
        item {
            val pendientes = Niveles.repasosPendientes(e).size
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = abrirRepaso, enabled = pendientes > 0, modifier = Modifier.weight(1f)) {
                    Text(if (pendientes > 0) "Repaso ($pendientes)" else "Repaso al día")
                }
                if (!ingles) OutlinedButton(onClick = abrirSimulacro, modifier = Modifier.weight(1f)) { Text("Prueba técnica") }
            }
        }
        curso.unidades.forEachIndexed { ui, u ->
            item(key = u.id) { CabeceraUnidad(u, ui + 1) }
            items(u.niveles.size, key = { u.niveles[it].id }) { i ->
                val n = u.niveles[i]
                NodoNivel(
                    nivel = n,
                    numero = i + 1,
                    color = colorDe(u.color),
                    estrellas = e.niveles[n.id]?.estrellas ?: 0,
                    abierto = Niveles.desbloqueado(curso, e, n.id),
                    actual = n.id == siguiente?.id,
                    // Zigzag como en Duolingo
                    desplazamiento = listOf(0, 60, 100, 60, 0, -60, -100, -60)[i % 8],
                    onClick = { abrir(n.id) },
                )
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
fun SelectorLenguaje(actual: String, elegir: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Niveles.LENGUAJES.forEach { (id, nombre) ->
            if (id == actual) Button(onClick = { elegir(id) }, contentPadding = PaddingValues(horizontal = 12.dp)) { Text(nombre) }
            else OutlinedButton(onClick = { elegir(id) }, contentPadding = PaddingValues(horizontal = 12.dp)) { Text(nombre) }
        }
    }
}

@Composable
private fun CabeceraUnidad(u: Unidad, numero: Int) {
    val c = colorDe(u.color)
    Column(
        Modifier
            .fillMaxWidth()
            .background(c, RoundedCornerShape(16.dp))
            .padding(16.dp),
    ) {
        Text("UNIDAD $numero", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        Text(u.titulo, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        if (u.descripcion.isNotBlank()) Text(u.descripcion, color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun NodoNivel(
    nivel: Nivel,
    numero: Int,
    color: Color,
    estrellas: Int,
    abierto: Boolean,
    actual: Boolean,
    desplazamiento: Int,
    onClick: () -> Unit,
) {
    val fondo = if (abierto) color else MaterialTheme.colorScheme.surfaceVariant
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(start = if (desplazamiento > 0) (desplazamiento * 2).dp else 0.dp, end = if (desplazamiento < 0) (-desplazamiento * 2).dp else 0.dp)
                .width(150.dp)
                .clickable(enabled = abierto, onClick = onClick),
        ) {
            Box(
                Modifier
                    .size(if (actual) 76.dp else 66.dp)
                    .then(if (actual) Modifier.border(4.dp, MaterialTheme.colorScheme.primary, CircleShape) else Modifier)
                    .padding(if (actual) 6.dp else 0.dp)
                    .background(fondo, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    !abierto -> Icon(Icons.Filled.Lock, contentDescription = "Bloqueado", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    estrellas > 0 -> Icon(Icons.Filled.Check, contentDescription = "Completado", tint = Color.White, modifier = Modifier.size(32.dp))
                    else -> Text("$numero", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                }
            }
            Row(Modifier.padding(top = 2.dp)) {
                repeat(3) { i ->
                    Icon(
                        Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(16.dp),
                        tint = if (i < estrellas) Color(0xFFFFC23D) else MaterialTheme.colorScheme.outlineVariant,
                    )
                }
            }
            Text(
                nivel.titulo,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                fontWeight = if (actual) FontWeight.Bold else FontWeight.Normal,
                color = if (abierto) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

// ─────────────── Lección ───────────────

@Composable
private fun LeccionScreen(e: Estado, unidad: Unidad, nivel: Nivel, irAAjustes: () -> Unit, ingles: Boolean, salir: () -> Unit) {
    val ctx = LocalContext.current
    // paso: 0 teoría · 1..quiz.size preguntas · luego retos · al final resultado
    var paso by rememberSaveable(nivel.id) { mutableIntStateOf(0) }
    var aciertos by rememberSaveable(nivel.id) { mutableIntStateOf(0) }
    val puntosReto = remember(nivel.id) { mutableStateMapOf<String, Int>() }
    var guardado by rememberSaveable(nivel.id) { mutableStateOf(false) }
    // Si hoy todavía no tenía XP, terminar este nivel suma un día a la racha.
    val primeroDelDia = remember(nivel.id) { Niveles.xpHoy(e, ingles = ingles) == 0 }
    val rachaAntes = remember(nivel.id) { Niveles.rachaAprender(e, ingles = ingles) }
    val nQuiz = nivel.quiz.size
    val nRetos = nivel.retos.size
    val totalPasos = 1 + nQuiz + nRetos
    val color = colorDe(unidad.color)

    BackHandler { salir() }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = salir) { Icon(Icons.Filled.ArrowBack, contentDescription = "Salir") }
            LinearProgressIndicator(
                progress = { (paso.toFloat() / totalPasos).coerceAtMost(1f) },
                color = color,
                modifier = Modifier.weight(1f).padding(end = 12.dp),
            )
        }
        Box(Modifier.weight(1f)) {
            when {
                paso == 0 -> TeoriaNivel(e, nivel, color) { paso = 1 }
                paso <= nQuiz -> PreguntaQuiz(nivel.quiz[paso - 1], paso, nQuiz, color, key = "${nivel.id}-$paso") { ok ->
                    if (ok) aciertos += 1 else Niveles.agregarRepaso(ctx, nivel.quiz[paso - 1])
                    paso += 1
                }
                paso <= nQuiz + nRetos -> {
                    val r = nivel.retos[paso - nQuiz - 1]
                    EditorReto(e, r, irAAjustes, terminar = { pts ->
                        puntosReto[r.id] = pts
                        paso += 1
                    })
                }
                else -> {
                    val total = nQuiz + 2 * nRetos
                    val obtenidos = aciertos + puntosReto.values.sum()
                    val pct = if (total == 0) 100 else obtenidos * 100 / total
                    LaunchedEffect(paso, guardado) {
                        if (!guardado) {
                            guardado = true
                            Niveles.guardarResultado(ctx, nivel, pct, obtenidos.coerceAtLeast(1))
                        }
                    }
                    ResultadoNivel(nivel, pct, aciertos, nQuiz, puntosReto.values.count { it > 0 }, nRetos, color,
                        rachaNueva = if (primeroDelDia && Niveles.estrellasDe(pct) > 0) rachaAntes + 1 else null,
                        repetir = { paso = 0; aciertos = 0; puntosReto.clear(); guardado = false },
                        salir = salir)
                }
            }
        }
    }
}

@Composable
fun BloqueCodigo(codigo: String) {
    Text(
        codigo,
        fontFamily = FontFamily.Monospace,
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.onSurface,
        softWrap = false,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
            .horizontalScroll(rememberScrollState())
            .padding(12.dp),
    )
}

@Composable
private fun TeoriaNivel(e: Estado, nivel: Nivel, color: Color, empezar: () -> Unit) {
    val ctx = LocalContext.current
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text(nivel.titulo, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "Lee la teoría, mira un video si algo no queda claro y luego practica: ${nivel.quiz.size} preguntas" +
                    if (nivel.retos.isNotEmpty()) " y ${nivel.retos.size} reto${if (nivel.retos.size > 1) "s" else ""} de código." else ".",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (nivel.teoria.any { it.codigo != null }) {
            item { SelectorLenguaje(e.lenguaje) { l -> Store.update(ctx) { it.copy(lenguaje = l) } } }
        }
        items(nivel.teoria) { b ->
            Tarjeta(b.titulo.ifBlank { null }) {
                Text(b.texto, style = MaterialTheme.typography.bodyMedium)
                b.codigo?.mostrar(e.lenguaje)?.takeIf { it.isNotBlank() }?.let { BloqueCodigo(it) }
            }
        }
        if (nivel.frases.isNotEmpty()) {
            item { TarjetaFrases(nivel.frases) }
        }
        if (nivel.videos.isNotEmpty()) {
            item {
                Tarjeta("Videos para reforzar") {
                    Text(
                        "Abren YouTube con la búsqueda lista. Elige uno corto, de 10 a 20 minutos.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    nivel.videos.forEach { v ->
                        OutlinedButton(
                            onClick = { runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(v.enlace))) } },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Text(v.titulo, modifier = Modifier.padding(start = 6.dp).weight(1f))
                        }
                    }
                }
            }
        }
        item {
            Button(
                onClick = empezar,
                colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.White),
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) { Text("Empezar la práctica", fontSize = 16.sp) }
        }
    }
}

@Composable
fun PreguntaQuiz(q: Pregunta, numero: Int, total: Int, color: Color, key: String, siguiente: (Boolean) -> Unit) {
    var elegida by remember(key) { mutableStateOf<Int?>(null) }
    val haptic = LocalHapticFeedback.current
    val escala = remember(key) { androidx.compose.animation.core.Animatable(1f) }
    LaunchedEffect(elegida) {
        val i = elegida ?: return@LaunchedEffect
        if (i == q.correcta) {
            Sonidos.acierto()
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            escala.animateTo(1.06f, androidx.compose.animation.core.tween(120))
            escala.animateTo(1f, androidx.compose.animation.core.spring(dampingRatio = 0.4f))
        } else {
            Sonidos.fallo()
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Etiqueta("Pregunta $numero de $total")
            Text(q.pregunta, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
        if (q.codigo.isNotBlank()) item { BloqueCodigo(q.codigo) }
        items(q.opciones.size) { i ->
            val c = when {
                elegida == null -> MaterialTheme.colorScheme.surface
                i == q.correcta -> Color(0xFF2EB67D).copy(alpha = 0.25f)
                i == elegida -> MaterialTheme.colorScheme.errorContainer
                else -> MaterialTheme.colorScheme.surface
            }
            OutlinedButton(
                onClick = { if (elegida == null) elegida = i },
                colors = ButtonDefaults.outlinedButtonColors(containerColor = c),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(q.opciones[i], modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), color = MaterialTheme.colorScheme.onSurface)
            }
        }
        elegida?.let { i ->
            item {
                val bien = i == q.correcta
                Box(Modifier.graphicsLayer { scaleX = escala.value; scaleY = escala.value }) {
                Tarjeta(fondo = if (bien) Color(0xFF2EB67D).copy(alpha = 0.15f) else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)) {
                    Text(if (bien) "¡Correcto!" else "No era esa", fontWeight = FontWeight.Bold)
                    if (q.explicacion.isNotBlank()) Text(q.explicacion, style = MaterialTheme.typography.bodyMedium)
                }
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { siguiente(bien) },
                    colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                ) { Text("Continuar") }
            }
        }
    }
}

@Composable
private fun ResultadoNivel(
    nivel: Nivel, pct: Int, aciertos: Int, nQuiz: Int, retosOk: Int, nRetos: Int, color: Color,
    rachaNueva: Int? = null,
    repetir: () -> Unit, salir: () -> Unit,
) {
    val estrellas = Niveles.estrellasDe(pct)
    val haptic = LocalHapticFeedback.current
    LaunchedEffect(Unit) {
        if (estrellas > 0) { Sonidos.victoria(); haptic.performHapticFeedback(HapticFeedbackType.LongPress) } else Sonidos.fallo()
    }
    Box(Modifier.fillMaxSize()) {
    if (estrellas > 0) Confeti()
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Row {
            repeat(3) { i ->
                EstrellaAnimada(llena = i < estrellas, retraso = 250 + i * 300) {
                    Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(64.dp),
                        tint = if (i < estrellas) Color(0xFFFFC23D) else MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            if (estrellas > 0) "¡Nivel superado!" else "Casi: necesitas 50 % para pasar",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(nivel.titulo, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
        Text("Preguntas: $aciertos de $nQuiz", style = MaterialTheme.typography.bodyLarge)
        if (nRetos > 0) Text("Retos de código: $retosOk de $nRetos", style = MaterialTheme.typography.bodyLarge)
        Text("Puntaje: $pct %", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
        rachaNueva?.let {
            Spacer(Modifier.height(12.dp))
            Text(
                "¡Racha de $it ${if (it == 1) "día" else "días"}! Vuelve mañana para no perderla.",
                color = Color(0xFFFF8A3D),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = salir,
            colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.White),
            modifier = Modifier.fillMaxWidth().height(50.dp),
        ) { Text("Volver al mapa") }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = repetir, modifier = Modifier.fillMaxWidth()) { Text("Repetir el nivel") }
    }
    }
}
