package co.julian.bitacora.voz

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.os.Build
import android.os.IBinder
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import co.julian.bitacora.MainActivity
import co.julian.bitacora.R
import co.julian.bitacora.data.Frase

/**
 * Modo moto: lee las frases solo con audio, en un servicio en primer plano para que siga
 * con la pantalla apagada. Por cada frase: español, inglés despacio, pausa para repetir, inglés otra vez.
 */
class ModoMoto : Service() {
    private var tts: TextToSpeech? = null
    private var frases: List<Frase> = emptyList()
    private var vueltas = 0
    private var actual = 0

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACCION_PARAR) { stopSelf(); return START_NOT_STICKY }
        val en = intent?.getStringArrayExtra("en").orEmpty()
        val es = intent?.getStringArrayExtra("es").orEmpty()
        frases = en.indices.map { Frase(en[it], es.getOrElse(it) { "" }) }
        if (frases.isEmpty()) { stopSelf(); return START_NOT_STICKY }
        val n = notificacion("Escuchando ${frases.size} frases. Repite en voz alta en cada pausa.")
        if (Build.VERSION.SDK_INT >= 29) startForeground(ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK) else startForeground(ID, n)
        enCurso = true
        tts?.shutdown()
        tts = TextToSpeech(this) { estado ->
            if (estado == TextToSpeech.SUCCESS) empezar() else stopSelf()
        }
        return START_NOT_STICKY
    }

    private fun empezar() {
        val t = tts ?: return
        t.setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build())
        t.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(id: String?) {
                id?.removePrefix("f")?.substringBefore("-")?.toIntOrNull()?.let { actual = it }
            }
            override fun onDone(id: String?) {
                if (id == "fin") {
                    vueltas++
                    // Hasta 3 vueltas (unos 20 a 40 minutos según cuántas frases haya).
                    if (vueltas < 3) { frases = frases.shuffled(); encolar() } else stopSelf()
                }
            }
            @Deprecated("Deprecated in Java")
            override fun onError(id: String?) {}
        })
        t.language = Voz.INGLES
        t.setSpeechRate(0.95f)
        t.speak("Let's practice English.", TextToSpeech.QUEUE_FLUSH, null, "intro")
        encolar()
    }

    private fun encolar() {
        val t = tts ?: return
        frases.forEachIndexed { i, f ->
            if (f.es.isNotBlank()) {
                t.language = Voz.ESPANOL
                t.setSpeechRate(1.05f)
                t.speak(f.es, TextToSpeech.QUEUE_ADD, null, "f$i-es")
                t.playSilentUtterance(500, TextToSpeech.QUEUE_ADD, "f$i-p1")
            }
            t.language = Voz.INGLES
            t.setSpeechRate(0.8f)
            t.speak(f.en, TextToSpeech.QUEUE_ADD, null, "f$i-en1")
            // Pausa para que repitas: más larga en frases largas.
            t.playSilentUtterance(1500L + f.en.length * 70L, TextToSpeech.QUEUE_ADD, "f$i-p2")
            t.speak(f.en, TextToSpeech.QUEUE_ADD, null, "f$i-en2")
            t.playSilentUtterance(1500, TextToSpeech.QUEUE_ADD, "f$i-p3")
        }
        t.playSilentUtterance(10, TextToSpeech.QUEUE_ADD, "fin")
    }

    private fun notificacion(texto: String): Notification {
        val nm = getSystemService(NotificationManager::class.java)
        nm?.createNotificationChannel(NotificationChannel(CANAL, "Modo moto", NotificationManager.IMPORTANCE_LOW).apply {
            description = "Práctica de inglés solo con audio"
            setSound(null, null)
        })
        val abrir = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java).putExtra("pestana", 2), PendingIntent.FLAG_IMMUTABLE)
        val parar = PendingIntent.getService(this, 1, Intent(this, ModoMoto::class.java).setAction(ACCION_PARAR), PendingIntent.FLAG_IMMUTABLE)
        return NotificationCompat.Builder(this, CANAL)
            .setSmallIcon(R.drawable.ic_stat)
            .setContentTitle("Modo moto · inglés")
            .setContentText(texto)
            .setOngoing(true)
            .setContentIntent(abrir)
            .addAction(0, "Detener", parar)
            .build()
    }

    override fun onDestroy() {
        enCurso = false
        tts?.stop()
        tts?.shutdown()
        tts = null
        super.onDestroy()
    }

    companion object {
        private const val ID = 4401
        private const val CANAL = "moto_v1"
        private const val ACCION_PARAR = "co.julian.bitacora.PARAR_MOTO"

        @Volatile
        var enCurso = false

        fun iniciar(ctx: Context, frases: List<Frase>) {
            val i = Intent(ctx, ModoMoto::class.java)
                .putExtra("en", frases.map { it.en }.toTypedArray())
                .putExtra("es", frases.map { it.es }.toTypedArray())
            ContextCompat.startForegroundService(ctx, i)
        }

        fun parar(ctx: Context) {
            ctx.stopService(Intent(ctx, ModoMoto::class.java))
        }
    }
}
