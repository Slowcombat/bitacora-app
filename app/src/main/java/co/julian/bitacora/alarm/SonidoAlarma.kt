package co.julian.bitacora.alarm

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings

/**
 * Hace sonar la alarma desde un servicio en primer plano, al volumen máximo de alarma
 * y con vibración, hasta que se apaga desde la pantalla de la alarma o se pospone.
 * No depende del sonido del canal de notificaciones, que el sistema o el usuario pueden silenciar.
 */
class SonidoAlarma : Service() {
    private var player: MediaPlayer? = null
    private var vibrador: Vibrator? = null
    private var volumenAntes = -1
    private val handler = Handler(Looper.getMainLooper())

    /** Si bajas el volumen con los botones, vuelve a subirlo al máximo. */
    private val mantenerVolumen = object : Runnable {
        override fun run() {
            subirVolumen()
            handler.postDelayed(this, 3000)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val etiqueta = intent?.getStringExtra("etiqueta") ?: "Hora de levantarte"
        val reto = intent?.getBooleanExtra("reto", true) ?: true
        val n = Notifs.construirAlarma(this, etiqueta, reto)
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(Notifs.ID_ALARMA, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        } else {
            startForeground(Notifs.ID_ALARMA, n)
        }
        if (player == null) sonar()
        return START_STICKY
    }

    private fun audio() = getSystemService(AudioManager::class.java)

    private fun subirVolumen() {
        try {
            val am = audio() ?: return
            am.setStreamVolume(AudioManager.STREAM_ALARM, am.getStreamMaxVolume(AudioManager.STREAM_ALARM), 0)
        } catch (_: Exception) {
        }
    }

    private fun sonar() {
        sonando = true
        try {
            volumenAntes = audio()?.getStreamVolume(AudioManager.STREAM_ALARM) ?: -1
        } catch (_: Exception) {
        }
        subirVolumen()
        handler.post(mantenerVolumen)

        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val opciones: List<Uri> = listOfNotNull(
            RingtoneManager.getActualDefaultRingtoneUri(this, RingtoneManager.TYPE_ALARM),
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
            RingtoneManager.getActualDefaultRingtoneUri(this, RingtoneManager.TYPE_RINGTONE),
            Settings.System.DEFAULT_RINGTONE_URI,
            Settings.System.DEFAULT_NOTIFICATION_URI,
        )
        for (uri in opciones) {
            val mp = MediaPlayer()
            try {
                mp.setAudioAttributes(attrs)
                mp.setDataSource(this, uri)
                mp.isLooping = true
                mp.setVolume(1f, 1f)
                mp.prepare()
                mp.start()
                player = mp
                break
            } catch (_: Exception) {
                mp.release()
            }
        }

        vibrador = if (Build.VERSION.SDK_INT >= 31) {
            getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        try {
            val patron = longArrayOf(0, 1000, 400)
            @Suppress("DEPRECATION")
            vibrador?.vibrate(VibrationEffect.createWaveform(patron, 0), attrs)
        } catch (_: Exception) {
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(mantenerVolumen)
        try {
            player?.stop()
        } catch (_: Exception) {
        }
        player?.release()
        player = null
        vibrador?.cancel()
        if (volumenAntes >= 0) {
            try {
                audio()?.setStreamVolume(AudioManager.STREAM_ALARM, volumenAntes, 0)
            } catch (_: Exception) {
            }
        }
        sonando = false
        super.onDestroy()
    }

    companion object {
        @Volatile
        var sonando = false
    }
}
