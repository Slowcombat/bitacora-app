package co.julian.bitacora.voz

import android.content.Context
import android.media.AudioAttributes
import android.speech.tts.TextToSpeech
import java.text.Normalizer
import java.util.Locale

/** Voz del celular (TextToSpeech) para escuchar frases en inglés dentro de la app. */
object Voz {
    private var tts: TextToSpeech? = null
    private var listo = false
    private var pendiente: Pair<String, Boolean>? = null

    val INGLES: Locale = Locale.US
    val ESPANOL: Locale = Locale("es", "CO")

    fun iniciar(ctx: Context) {
        if (tts != null) return
        tts = TextToSpeech(ctx.applicationContext) { estado ->
            listo = estado == TextToSpeech.SUCCESS
            if (listo) {
                tts?.setAudioAttributes(
                    AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build(),
                )
                pendiente?.let { (t, lento) -> hablar(t, lento) }
                pendiente = null
            }
        }
    }

    /** Lee una frase en inglés (lento = más despacio para imitarla). */
    fun decir(ctx: Context, texto: String, lento: Boolean = false) {
        iniciar(ctx)
        if (!listo) { pendiente = texto to lento; return }
        hablar(texto, lento)
    }

    private fun hablar(texto: String, lento: Boolean) {
        val t = tts ?: return
        t.language = INGLES
        t.setSpeechRate(if (lento) 0.7f else 0.95f)
        t.speak(texto, TextToSpeech.QUEUE_FLUSH, null, "frase")
    }

    fun parar() { tts?.stop() }

    // ── Revisar pronunciación ──

    private fun normalizar(s: String): List<String> =
        Normalizer.normalize(s.lowercase(Locale.US), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}"), "")
            .replace("'", "")
            .replace(Regex("[^a-z0-9 ]"), " ")
            .split(" ").filter { it.isNotBlank() }

    /** Porcentaje de palabras de la frase que el reconocimiento de voz entendió. */
    fun parecido(esperado: String, dicho: String): Int {
        val a = normalizar(esperado)
        if (a.isEmpty()) return 0
        val b = normalizar(dicho).toMutableList()
        var bien = 0
        a.forEach { w -> val i = b.indexOf(w); if (i >= 0) { bien++; b.removeAt(i) } }
        return bien * 100 / a.size
    }
}
