package co.julian.bitacora.data

import android.content.Context
import co.julian.bitacora.alarm.Scheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.json.Json
import java.io.File

/** Guarda todo en un archivo JSON privado de la app. */
object Store {
    private var archivo: File? = null
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        coerceInputValues = true
    }
    private val _estado = MutableStateFlow(Estado())
    val estado: StateFlow<Estado> = _estado

    @Synchronized
    fun init(ctx: Context) {
        if (archivo != null) return
        val f = File(ctx.applicationContext.filesDir, "bitacora.json")
        archivo = f
        _estado.value = try {
            if (f.exists()) json.decodeFromString(Estado.serializer(), f.readText()) else inicial()
        } catch (e: Exception) {
            inicial()
        }
        if (_estado.value.version < 2) {
            _estado.value = migrarARuta2027(_estado.value)
            guardar(_estado.value)
        }
        if (_estado.value.version < 3) {
            _estado.value = empezarDeCero(_estado.value)
            guardar(_estado.value)
        }
        if (_estado.value.version < 4) {
            _estado.value = agregarTrote(_estado.value)
            guardar(_estado.value)
        }
        if (_estado.value.version < 5) {
            _estado.value = agregarOfertasDic14(_estado.value)
            guardar(_estado.value)
        }
        if (_estado.value.fechaInicioApp.isBlank()) {
            _estado.value = _estado.value.copy(fechaInicioApp = java.time.LocalDate.now().toString())
            guardar(_estado.value)
        }
        if (!f.exists()) guardar(_estado.value)
    }

    private fun inicial() = agregarOfertasDic14(Estado(
        alarmas = Plan.ALARMAS_INICIALES,
        postulaciones = Plan.POSTULACIONES_INICIALES,
        version = 4,
        fechaInicioApp = java.time.LocalDate.now().toString(),
    ))

    /**
     * Ofertas del 14 de diciembre: agrega las nuevas al principio sin repetir y marca como
     * descartadas Davivienda y Bancolombia, que ya cerraron (solo si seguían en "Por postular").
     */
    private fun agregarOfertasDic14(e: Estado): Estado {
        var siguiente = (e.postulaciones.maxOfOrNull { it.id } ?: 0) + 1
        val existentes = e.postulaciones.map { it.empresa.lowercase() to it.cargo.lowercase() }.toSet()
        val nuevas = Plan.POSTULACIONES_DIC14
            .filter { (it.empresa.lowercase() to it.cargo.lowercase()) !in existentes }
            .map { it.copy(id = siguiente++) }
        val actualizadas = e.postulaciones.map {
            if (it.estado == "por_postular" && (it.empresa == "Davivienda" || it.empresa == "Bancolombia"))
                it.copy(estado = "descartado", nota = "Convocatoria cerrada. " + it.nota)
            else it
        }
        return e.copy(postulaciones = nuevas + actualizadas, version = 5)
    }

    /** Martes y jueves ahora hay trote a las 7:15: la alarma de esos días pasa de 7:25 a 6:55. */
    private fun agregarTrote(e: Estado) = e.copy(
        alarmas = e.alarmas.map { a ->
            if (a.fase == "f3" && a.dias == listOf(2, 4) && a.hora == 7 && a.minuto == 25)
                a.copy(hora = 6, minuto = 55, etiqueta = Plan.TEXTO_ALARMA_TROTE)
            else a
        },
        version = 4,
    )

    /**
     * Reinicio desde cero (diagramas de flujo), pedido el 14 de diciembre de 2026:
     * borra registros, exámenes, novedades, horarios editados y el plan de Claude.
     * Conserva las claves y ajustes, las alarmas y la lista de postulaciones inicial.
     */
    private fun empezarDeCero(e: Estado) = Estado(
        alarmas = e.alarmas,
        ajustes = e.ajustes,
        postulaciones = Plan.POSTULACIONES_INICIALES,
        version = 3,
        fechaInicioApp = java.time.LocalDate.now().toString(),
    )

    /**
     * Reinicio del 14 de diciembre de 2026: ya no hay universidad, solo trabajo.
     * Agrega las alarmas de la nueva etapa y la lista de postulaciones sin borrar el historial.
     */
    private fun migrarARuta2027(e: Estado): Estado {
        val primera = (e.alarmas.maxOfOrNull { it.id } ?: 0) + 1
        val nuevas = listOf(Plan.ALARMA_F3_FUERTE, Plan.ALARMA_F3_SUAVE)
            .mapIndexed { i, a -> a.copy(id = primera + i) }
        return e.copy(
            alarmas = e.alarmas + nuevas,
            postulaciones = e.postulaciones.ifEmpty { Plan.POSTULACIONES_INICIALES },
            version = 2,
        )
    }

    @Synchronized
    fun update(ctx: Context, cambio: (Estado) -> Estado) {
        init(ctx)
        val nuevo = cambio(_estado.value)
        _estado.value = nuevo
        guardar(nuevo)
        Scheduler.reprogramar(ctx)
        co.julian.bitacora.widget.WidgetBitacora.actualizar(ctx)
    }

    fun editarEntrada(ctx: Context, fecha: String, cambio: (Entrada) -> Entrada) = update(ctx) { e ->
        e.copy(entradas = e.entradas + (fecha to cambio(e.entradas[fecha] ?: Entrada())))
    }

    private fun guardar(e: Estado) {
        val f = archivo ?: return
        val tmp = File(f.parentFile, f.name + ".tmp")
        tmp.writeText(json.encodeToString(Estado.serializer(), e))
        if (!tmp.renameTo(f)) {
            f.writeText(tmp.readText())
            tmp.delete()
        }
    }
}
