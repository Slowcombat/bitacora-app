package co.julian.bitacora.ui

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import co.julian.bitacora.data.Bloque
import co.julian.bitacora.data.Estado
import co.julian.bitacora.data.Logica
import co.julian.bitacora.data.Plantilla
import java.time.LocalDate
import java.time.LocalTime
import kotlin.random.Random

private fun hora(s: String): LocalTime? = try {
    val (h, m) = s.split(":").map { it.trim().toInt() }
    LocalTime.of(h % 24, m)
} catch (_: Exception) {
    null
}

/** El bloque que está pasando ahora, o el siguiente del día. */
fun bloqueAhora(bloques: List<Bloque>, ahora: LocalTime): Pair<Bloque, Boolean>? {
    val conHora = bloques.mapNotNull { b -> hora(b.inicio)?.let { i -> Triple(b, i, hora(b.fin) ?: i.plusMinutes(30)) } }
    conHora.firstOrNull { (_, i, f) -> !ahora.isBefore(i) && ahora.isBefore(f) }?.let { return it.first to true }
    return conHora.firstOrNull { (_, i, _) -> i.isAfter(ahora) }?.let { it.first to false }
}

/** Arriba de Hoy: qué toca ahora, el avance del día y un botón para empezar. */
@Composable
fun TarjetaAhora(e: Estado, fecha: LocalDate, p: Plantilla, irAAprender: () -> Unit, irAEjercicio: () -> Unit) {
    val c = LocalColoresTipo.current
    val hoy = fecha == LocalDate.now()
    val actual = if (hoy) bloqueAhora(p.bloques, LocalTime.now()) else p.bloques.firstOrNull()?.let { it to false }
    val pts = Logica.puntaje(e, fecha)
    val tipo = actual?.first?.tipo ?: "study"
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(c.suave(tipo))
            .padding(20.dp),
    ) {
        Text(
            when {
                actual == null -> if (hoy) "POR HOY TERMINASTE" else "ESE DÍA"
                actual.second -> "AHORA · ${actual.first.inicio} a ${actual.first.fin}"
                else -> "LO SIGUIENTE · ${actual.first.inicio}"
            },
            color = c.principal(tipo),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
        )
        Text(
            actual?.first?.titulo ?: "Descansa y duerme a tiempo",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
        )
        actual?.first?.detalle?.takeIf { it.isNotBlank() }?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (tipo == "study") Logica.leccion(fecha)?.let {
            Text("Lección de hoy: ${it.titulo}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 12.dp)) {
            LinearProgressIndicator(
                progress = { pts.pct },
                color = c.principal(tipo),
                modifier = Modifier.weight(1f).height(10.dp).clip(RoundedCornerShape(5.dp)),
            )
            Text("  ${pts.hechas} de ${pts.total} tareas", style = MaterialTheme.typography.bodySmall)
        }
        if (hoy && actual != null && tipo in setOf("study", "eng", "gym")) {
            Button(
                onClick = { if (tipo == "gym") irAEjercicio() else irAAprender() },
                colors = ButtonDefaults.buttonColors(containerColor = c.principal(tipo), contentColor = Color.White),
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp).height(52.dp),
            ) {
                Text(if (tipo == "gym") "Empezar la rutina" else "Empezar a estudiar", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

// ─────────────── Celebración ───────────────

/** Sonidos cortos para acertar, fallar y terminar. No suenan si el celular está en silencio. */
object Sonidos {
    private var tono: ToneGenerator? = null
    private fun t(): ToneGenerator? = tono ?: runCatching { ToneGenerator(AudioManager.STREAM_NOTIFICATION, 60) }.getOrNull().also { tono = it }
    fun acierto() { t()?.startTone(ToneGenerator.TONE_PROP_ACK, 120) }
    fun fallo() { t()?.startTone(ToneGenerator.TONE_PROP_NACK, 160) }
    fun victoria() { t()?.startTone(ToneGenerator.TONE_CDMA_CONFIRM, 400) }
}

private data class Particula(val x: Float, val vx: Float, val vy: Float, val color: Color, val tam: Float)

/** Confeti que cae una vez sobre la pantalla. */
@Composable
fun Confeti(modifier: Modifier = Modifier) {
    val colores = listOf(Color(0xFF3D5AFE), Color(0xFF8E44EC), Color(0xFFE0458B), Color(0xFFFFC23D), Color(0xFF14B86A), Color(0xFF5BC8FF))
    val particulas = remember {
        List(80) { Particula(Random.nextFloat(), (Random.nextFloat() - 0.5f) * 0.3f, 0.6f + Random.nextFloat() * 0.8f, colores.random(), 6f + Random.nextFloat() * 8f) }
    }
    val avance = remember { Animatable(0f) }
    LaunchedEffect(Unit) { avance.animateTo(1f, tween(2200)) }
    Canvas(modifier.fillMaxSize()) {
        val t = avance.value
        if (t >= 1f) return@Canvas
        particulas.forEach { q ->
            val x = (q.x + q.vx * t) * size.width
            val y = (-0.1f + q.vy * t * 1.3f) * size.height
            drawCircle(q.color.copy(alpha = 1f - t * 0.6f), radius = q.tam, center = Offset(x, y))
        }
    }
}

/** Una estrella que aparece con rebote, una detrás de otra. */
@Composable
fun EstrellaAnimada(llena: Boolean, retraso: Int, contenido: @Composable () -> Unit) {
    val escala = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(retraso.toLong())
        escala.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
    }
    Box(Modifier.graphicsLayer { scaleX = if (llena) escala.value else 1f; scaleY = if (llena) escala.value else 1f }) { contenido() }
}
