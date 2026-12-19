package co.julian.bitacora.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import co.julian.bitacora.MainActivity
import co.julian.bitacora.R
import co.julian.bitacora.data.Logica
import co.julian.bitacora.data.Niveles
import co.julian.bitacora.data.Store
import co.julian.bitacora.ui.bloqueAhora
import java.time.LocalDate
import java.time.LocalTime

/** Widget de la pantalla de inicio: racha, lo que sigue hoy y un botón al nivel actual. */
class WidgetBitacora : AppWidgetProvider() {
    override fun onUpdate(ctx: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { manager.updateAppWidget(it, vista(ctx)) }
    }

    companion object {
        /** Vuelve a pintar todos los widgets (se llama cada vez que cambia el estado). */
        fun actualizar(ctx: Context) {
            try {
                val m = AppWidgetManager.getInstance(ctx)
                val ids = m.getAppWidgetIds(ComponentName(ctx, WidgetBitacora::class.java))
                if (ids.isNotEmpty()) ids.forEach { m.updateAppWidget(it, vista(ctx)) }
            } catch (_: Exception) {
            }
        }

        private fun abrir(ctx: Context, pestana: Int, codigo: Int): PendingIntent = PendingIntent.getActivity(
            ctx, codigo,
            Intent(ctx, MainActivity::class.java)
                .putExtra("pestana", pestana)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        private fun vista(ctx: Context): RemoteViews {
            Store.init(ctx)
            val e = Store.estado.value
            val hoy = LocalDate.now()
            val v = RemoteViews(ctx.packageName, R.layout.widget_bitacora)
            val racha = Logica.racha(e, hoy)
            v.setTextViewText(R.id.widget_racha, "Racha $racha ${if (racha == 1) "día" else "días"} · ${e.xp} XP")
            val ahora = bloqueAhora(Logica.plantilla(e, hoy).bloques, LocalTime.now())
            v.setTextViewText(
                R.id.widget_ahora,
                when {
                    ahora == null -> "Por hoy terminaste. A dormir a tiempo."
                    ahora.second -> "Ahora: ${ahora.first.titulo} (hasta las ${ahora.first.fin})"
                    else -> "A las ${ahora.first.inicio}: ${ahora.first.titulo}"
                },
            )
            val nivel = try { Niveles.siguiente(Niveles.curso(ctx), e) } catch (_: Exception) { null }
            val repasos = Niveles.repasosPendientes(e, hoy).size
            v.setTextViewText(
                R.id.widget_nivel,
                when {
                    repasos > 0 -> "Repaso pendiente: $repasos preguntas"
                    nivel != null -> "▶ ${nivel.titulo}"
                    else -> "▶ Prueba técnica"
                },
            )
            v.setOnClickPendingIntent(R.id.widget_raiz, abrir(ctx, 0, 701))
            v.setOnClickPendingIntent(R.id.widget_nivel, abrir(ctx, 2, 702))
            return v
        }
    }
}
