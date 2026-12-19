package co.julian.bitacora.ui

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import co.julian.bitacora.data.Curso
import co.julian.bitacora.data.Estado
import co.julian.bitacora.data.Frase
import co.julian.bitacora.data.Niveles
import co.julian.bitacora.voz.ModoMoto
import co.julian.bitacora.voz.Voz
import kotlinx.coroutines.delay

/** Frases del nivel: escuchar normal o lento y decirlas al micrófono para revisar la pronunciación. */
@Composable
fun TarjetaFrases(frases: List<Frase>) {
    val ctx = LocalContext.current
    var objetivo by remember { mutableStateOf<Frase?>(null) }
    val resultados = remember { mutableStateMapOf<String, Pair<Int, String>>() }
    var aviso by remember { mutableStateOf<String?>(null) }
    val escuchar = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        val f = objetivo ?: return@rememberLauncherForActivityResult
        if (r.resultCode == Activity.RESULT_OK) {
            val dichos = r.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS).orEmpty()
            val mejor = dichos.maxByOrNull { Voz.parecido(f.en, it) }.orEmpty()
            val pct = Voz.parecido(f.en, mejor)
            resultados[f.en] = pct to mejor
            if (pct >= 80) { Sonidos.acierto(); Niveles.sumarXpIngles(ctx, 2) } else Sonidos.fallo()
        }
    }
    Tarjeta("Escucha y repite") {
        Text(
            "Toca ▶ para oír la frase y 🎤 para decirla. La app te dice si se entendió.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        aviso?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        frases.forEachIndexed { i, f ->
            if (i > 0) HorizontalDivider()
            Text(f.en, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(f.es, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = { Voz.decir(ctx, f.en) }, contentPadding = PaddingValues(horizontal = 12.dp)) { Text("▶ Oír") }
                OutlinedButton(onClick = { Voz.decir(ctx, f.en, lento = true) }, contentPadding = PaddingValues(horizontal = 12.dp)) { Text("Lento") }
                Button(onClick = {
                    objetivo = f
                    aviso = null
                    val i2 = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                        .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
                        .putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
                        .putExtra(RecognizerIntent.EXTRA_PROMPT, f.en)
                    try { escuchar.launch(i2) } catch (_: Exception) {
                        aviso = "Este celular no tiene reconocimiento de voz. Instala o actualiza la app de Google."
                    }
                }, contentPadding = PaddingValues(horizontal = 12.dp)) { Text("🎤 Decir") }
            }
            resultados[f.en]?.let { (pct, dicho) ->
                Text(
                    if (pct >= 80) "¡Bien! Se entendió el $pct %." else "Se entendió el $pct %: \"$dicho\". Escúchala lento y vuelve a intentarlo.",
                    color = if (pct >= 80) Color(0xFF14B86A) else MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

/** Pantalla del modo moto: iniciar y detener la práctica solo con audio. */
@Composable
fun MotoScreen(e: Estado, curso: Curso, salir: () -> Unit) {
    val ctx = LocalContext.current
    val frases = remember { Niveles.frasesParaMoto(curso, e) }
    var sonando by remember { mutableStateOf(ModoMoto.enCurso) }
    LaunchedEffect(Unit) { while (true) { sonando = ModoMoto.enCurso; delay(1000) } }
    BackHandler { salir() }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = salir) { Icon(Icons.Filled.ArrowBack, contentDescription = "Salir") }
                Text("Modo moto", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
        }
        item {
            Tarjeta("Cómo funciona") {
                Text("La app lee cada frase en español, luego en inglés despacio, hace una pausa para que la repitas en voz alta y la dice otra vez.")
                Text("Usa ${frases.size} frases de los niveles que tienes abiertos, empezando por el actual. Da 3 vueltas y se detiene sola.")
                Text("Sigue sonando con la pantalla apagada. Para detenerla usa la notificación o este botón.")
            }
        }
        item {
            Tarjeta(fondo = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)) {
                Text("Por seguridad", fontWeight = FontWeight.Bold)
                Text("Conecta el intercomunicador y dale Empezar antes de arrancar la moto. No mires ni toques el celular mientras manejas.")
            }
        }
        item {
            if (frases.isEmpty()) {
                Text("Todavía no hay frases. Abre el primer nivel de inglés.")
            } else if (sonando) {
                Button(
                    onClick = { ModoMoto.parar(ctx); sonando = false },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                ) { Text("Detener", style = MaterialTheme.typography.titleMedium) }
            } else {
                Button(
                    onClick = { ModoMoto.iniciar(ctx, frases); Niveles.sumarXpIngles(ctx, 10); sonando = true },
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Text("Empezar", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 6.dp))
                }
            }
        }
        item {
            TextButton(onClick = { Voz.decir(ctx, "Hello, my name is Julian. I'm learning English.") }) {
                Text("Probar la voz en inglés")
            }
            Text(
                "Si no suena o suena con acento raro: Ajustes del celular → Sistema → Idioma → Salida de texto a voz, y descarga las voces de inglés (Estados Unidos) y español.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (frases.isNotEmpty()) item {
            Tarjeta("Frases de esta sesión") {
                frases.take(12).forEach { Text("• ${it.en}", style = MaterialTheme.typography.bodySmall) }
                if (frases.size > 12) Text("… y ${frases.size - 12} más", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
