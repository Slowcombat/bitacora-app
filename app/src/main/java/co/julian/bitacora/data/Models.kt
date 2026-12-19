package co.julian.bitacora.data

import kotlinx.serialization.Serializable

/** Un bloque de la agenda. Las horas van como "H:MM" (24 h) o vacías. */
@Serializable
data class Bloque(
    val inicio: String = "",
    val fin: String = "",
    val tipo: String = "study",
    val titulo: String = "",
    val detalle: String = "",
    /** null = decide según el tipo (estudio, inglés y ejercicio avisan). */
    val avisar: Boolean? = null,
)

@Serializable
data class Fallo(val q: String, val r: String = "")

@Serializable
data class ResultadoExamen(
    val puntaje: Int = 0,
    val total: Int = 0,
    val fallos: List<Fallo> = emptyList(),
    /** Las preguntas falladas completas, para volver a preguntarlas en el repaso. */
    val falladas: List<Pregunta> = emptyList(),
)

@Serializable
data class Entrada(
    val tareas: Map<String, Boolean> = emptyMap(),
    val minutos: Int = 0,
    val nota: String = "",
    val acoste: String = "",
    val desperte: String = "",
    val energia: Int = 0,
    val examenes: Map<String, ResultadoExamen> = emptyMap(),
    /** Preguntas que salieron mal planteadas, para que Claude las revise. */
    val reportes: List<String> = emptyList(),
    /** Preguntas de repaso que ya acertó (texto de la pregunta original). */
    val repasosAcertados: List<String> = emptyList(),
    /** Rutina de ejercicio de ese día: id del ejercicio → registro. */
    val ejercicio: Map<String, RegistroEjercicio> = emptyMap(),
)

@Serializable
data class RegistroEjercicio(
    val hecho: Boolean = false,
    /** Peso usado (texto libre, por ejemplo "12 kg" o "con banda"). */
    val peso: String = "",
)

/**
 * Alarma para despertar. [dias] usa 0 = domingo … 6 = sábado.
 * [fase]: "todas", "f1" (con universidad), "f2" (vacaciones) o "f3" (solo trabajo, desde el 14 de diciembre).
 * Si [fecha] tiene valor ("2026-11-14"), suena solo ese día.
 */
@Serializable
data class Alarma(
    val id: Int,
    val hora: Int,
    val minuto: Int,
    val dias: List<Int> = emptyList(),
    val etiqueta: String = "",
    val fase: String = "todas",
    val fecha: String? = null,
    val activa: Boolean = true,
    /** Para apagarla hay que responder bien preguntas de lo que has estudiado. */
    val reto: Boolean = true,
)

@Serializable
data class Ajustes(
    /** Groq: exámenes de texto, gratis. */
    val groqKey: String = "",
    val groqModelo: String = "openai/gpt-oss-120b",
    /** Gemini: revisión de fotos de diagramas, gratis con límites. */
    val geminiKey: String = "",
    val geminiModelo: String = "gemini-flash-latest",
    /** Claude por API (opcional, de pago). */
    val apiKey: String = "",
    val modelo: String = "claude-sonnet-5-5",
    /** Revisión automática: repositorio privado y token de GitHub. */
    val githubRepo: String = "Slowcombat/bitacora-datos",
    val githubToken: String = "",
    val avisosActivos: Boolean = true,
    val minutosAntes: Int = 10,
    val horaDormir: String = "23:30",
)

@Serializable
data class Estado(
    val entradas: Map<String, Entrada> = emptyMap(),
    /** Horario semanal editado, clave "f1-3" (fase-día de la semana). */
    val semana: Map<String, List<Bloque>> = emptyMap(),
    /** Horario de un día concreto. Lista vacía = usar el horario semanal. */
    val dias: Map<String, List<Bloque>> = emptyMap(),
    val alarmas: List<Alarma> = emptyList(),
    val ajustes: Ajustes = Ajustes(),
    val version: Int = 1,
    /** Plan ajustado por Claude en la última revisión. */
    val planRemoto: PlanRemoto? = null,
    /** Fecha y hora de la última sincronización correcta (ISO). */
    val ultimaSync: String = "",
    /** Día en que empezó a usar la app: desde ahí cuentan los exámenes pendientes. */
    val fechaInicioApp: String = "",
    /** Cambios de turno o imprevistos registrados, por fecha ("2026-12-14"). */
    val novedades: Map<String, Novedad> = emptyMap(),
    /** Vacantes a las que piensa postularse o ya se postuló. */
    val postulaciones: List<Postulacion> = emptyList(),
    /** Habilidades de la hoja de vida: id → nivel (0 sin repasar … 3 demostrada). */
    val competencias: Map<String, Int> = emptyMap(),
    /** Niveles tipo Duolingo: id del nivel → progreso. */
    val niveles: Map<String, ProgresoNivel> = emptyMap(),
    val xp: Int = 0,
    /** XP ganado por día (yyyy-MM-dd), para la meta diaria y la racha de aprendizaje. */
    val xpDias: Map<String, Int> = emptyMap(),
    /** Lenguaje elegido para teoría y retos: js, java o python. */
    val lenguaje: String = "js",
    /** Borradores de código por reto y lenguaje: "id:lenguaje" → código. */
    val codigos: Map<String, String> = emptyMap(),
    /** Preguntas falladas en los niveles, para el repaso espaciado. */
    val repasos: List<ItemRepaso> = emptyList(),
    /** Ruta de inglés: XP y racha aparte de programación. */
    val xpIngles: Int = 0,
    val xpInglesDias: Map<String, Int> = emptyMap(),
    /** Historial de simulacros de prueba técnica, el más reciente primero. */
    val simulacros: List<ResultadoSimulacro> = emptyList(),
)

/**
 * Algo que cambia el día: un turno distinto, un día libre, una prueba técnica o un imprevisto.
 * [tipo]: "turno", "libre", "prueba", "imprevisto" u "otra".
 */
@Serializable
data class Novedad(
    val tipo: String = "otra",
    val inicio: String = "",
    val fin: String = "",
    val nota: String = "",
    /** true si el cambio se aplicó a todos los días de esa semana (por ejemplo, todos los lunes). */
    val permanente: Boolean = false,
)

/** [estado]: "por_postular", "postulado", "prueba", "entrevista", "oferta", "descartado". */
@Serializable
data class Postulacion(
    val id: Int,
    val empresa: String = "",
    val cargo: String = "",
    val enlace: String = "",
    val estado: String = "por_postular",
    val fecha: String = "",
    val nota: String = "",
)

@Serializable
data class LeccionRemota(
    val titulo: String = "",
    val pasos: List<String> = emptyList(),
    val ingles: String = "",
    val mejorar: String = "",
)

/** Lo que Claude publica en plan.json después de cada revisión. */
@Serializable
data class PlanRemoto(
    val actualizado: String = "",
    val mensaje: String = "",
    val refuerzo: List<String> = emptyList(),
    val notasExamen: String = "",
    val lecciones: Map<String, LeccionRemota> = emptyMap(),
)

data class Leccion(
    val titulo: String,
    val pasos: List<String>,
    val ingles: String,
    val mejorar: String,
)

data class DiaBase(val tareas: List<String>, val bloques: List<Bloque>)

data class Plantilla(
    val bloques: List<Bloque>,
    val tareas: List<String>,
    /** null, "dia" o "semana" según de dónde salga el horario. */
    val editado: String?,
)

data class Tarea(val id: String, val tipo: String, val titulo: String, val detalle: String)
