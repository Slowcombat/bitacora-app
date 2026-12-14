package co.julian.bitacora.alarm

import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import co.julian.bitacora.data.Retos
import co.julian.bitacora.data.Store
import co.julian.bitacora.ui.BitacoraTheme
import java.time.LocalTime

/** Pantalla que aparece cuando suena una alarma, incluso con el celular bloqueado. */
class AlarmActivity : ComponentActivity() {
    private var tono: Ringtone? = null

    override fun onDestroy() {
        tono?.stop()
        super.onDestroy()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON,
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val etiqueta = intent.getStringExtra("etiqueta") ?: "Hora de levantarte"
        val reto = intent.getBooleanExtra("reto", true)
        Store.init(this)
        // Si el servicio de sonido no arrancó (lo revisamos tras 2 segundos), sonamos aquí como respaldo.
        android.os.Handler(mainLooper).postDelayed({
            if (!SonidoAlarma.sonando && !isFinishing) {
                tono = RingtoneManager.getRingtone(this, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM))?.apply {
                    audioAttributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build()
                    if (Build.VERSION.SDK_INT >= 28) isLooping = true
                    play()
                }
            }
        }, 2000)
        setContent {
            BitacoraTheme {
                // Con reto, el botón atrás no cierra la alarma.
                BackHandler(enabled = reto) {}
                PantallaAlarma(
                    etiqueta = etiqueta,
                    reto = reto,
                    apagar = {
                        Notifs.apagarAlarma(this)
                        finish()
                    },
                    posponer = {
                        Notifs.apagarAlarma(this)
                        Scheduler.posponer(this, etiqueta, reto)
                        finish()
                    },
                )
            }
        }
    }
}

@Composable
private fun PantallaAlarma(etiqueta: String, reto: Boolean, apagar: () -> Unit, posponer: () -> Unit) {
    val ahora = LocalTime.now()
    val estado = Store.estado.value
    var pregunta by remember { mutableStateOf(if (reto) Retos.nueva(estado) else null) }
    var aciertos by remember { mutableIntStateOf(0) }
    var elegida by remember { mutableStateOf<Int?>(null) }
    val listo = !reto || aciertos >= Retos.ACIERTOS
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "${ahora.hour}:${ahora.minute.toString().padStart(2, '0')}",
            fontSize = 72.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            etiqueta,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Abre la cortina o prende la luz y toma agua.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        val p = pregunta
        if (!listo && p != null) {
            Spacer(Modifier.height(24.dp))
            Text(
                "Para apagarla: pregunta ${aciertos + 1} de ${Retos.ACIERTOS} · ${p.tema}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(8.dp))
            Text(p.pregunta, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onBackground)
            if (p.codigo.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    p.codigo,
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                )
            }
            Spacer(Modifier.height(12.dp))
            p.opciones.forEachIndexed { i, op ->
                val color = when {
                    elegida == null -> null
                    i == p.correcta -> MaterialTheme.colorScheme.primaryContainer
                    i == elegida -> MaterialTheme.colorScheme.errorContainer
                    else -> null
                }
                OutlinedButton(
                    onClick = {
                        if (elegida == null) {
                            elegida = i
                            if (i == p.correcta) aciertos += 1
                        }
                    },
                    colors = if (color != null) ButtonDefaults.outlinedButtonColors(containerColor = color) else ButtonDefaults.outlinedButtonColors(),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                ) { Text(op, fontSize = 17.sp) }
            }
            elegida?.let { i ->
                Spacer(Modifier.height(8.dp))
                Text(
                    (if (i == p.correcta) "¡Bien! " else "No era esa. ") + p.explicacion,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(8.dp))
                Button(onClick = { pregunta = Retos.nueva(estado, p); elegida = null }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (i == p.correcta) "Siguiente pregunta" else "Otra pregunta")
                }
            }
        }
        Spacer(Modifier.height(32.dp))
        if (listo) {
            Button(onClick = apagar, modifier = Modifier.fillMaxWidth().height(64.dp)) {
                Text("Apagar", fontSize = 20.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = posponer, modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text("Posponer 10 minutos")
        }
    }
}
