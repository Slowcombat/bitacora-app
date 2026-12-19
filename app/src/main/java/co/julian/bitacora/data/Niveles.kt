package co.julian.bitacora.data

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.time.LocalDate

// ── Contenido del curso (app/src/main/assets/niveles.json) ──

@Serializable
data class Curso(val version: Int = 1, val unidades: List<Unidad> = emptyList())

@Serializable
data class Unidad(
    val id: String,
    val titulo: String,
    val descripcion: String = "",
    val color: String = "#4F7CFF",
    val niveles: List<Nivel> = emptyList(),
)

@Serializable
data class Nivel(
    val id: String,
    val titulo: String,
    val teoria: List<BloqueTeoria> = emptyList(),
    val videos: List<Video> = emptyList(),
    val quiz: List<Pregunta> = emptyList(),
    val retos: List<Reto> = emptyList(),
    /** Frases para escuchar y repetir (ruta de inglés). */
    val frases: List<Frase> = emptyList(),
)

@Serializable
data class Frase(val en: String, val es: String)

@Serializable
data class BloqueTeoria(val titulo: String = "", val texto: String = "", val codigo: CodigoLenguajes? = null)

@Serializable
data class CodigoLenguajes(val js: String = "", val java: String = "", val python: String = "") {
    fun de(lenguaje: String) = when (lenguaje) {
        "java" -> java
        "python" -> python
        else -> js
    }
    /** El del lenguaje elegido o, si ese no tiene, el primero que haya (por ejemplo, SQL va en js). */
    fun mostrar(lenguaje: String) = de(lenguaje).ifBlank { listOf(js, java, python).firstOrNull { it.isNotBlank() } ?: "" }
}

@Serializable
data class Video(val titulo: String, val busqueda: String) {
    val enlace get() = "https://www.youtube.com/results?search_query=" + java.net.URLEncoder.encode(busqueda, "UTF-8")
}

@Serializable
data class Param(val nombre: String, val tipo: String)

@Serializable
data class Caso(val args: List<JsonElement>, val esperado: JsonElement)

@Serializable
data class Reto(
    val id: String,
    val titulo: String,
    val enunciado: String,
    val funcion: String,
    val params: List<Param> = emptyList(),
    val retorno: String = "String",
    val tests: List<Caso> = emptyList(),
    val pista: String = "",
    val soluciones: CodigoLenguajes = CodigoLenguajes(),
    val explicacion: String = "",
    val coderbyte: String = "",
    /** "codigo" (función con casos) o "sql" (consulta sobre tablas de ejemplo). */
    val tipo: String = "codigo",
    val sqlSetup: String = "",
    val sqlSolucion: String = "",
    val sqlTablas: String = "",
    val ordenImporta: Boolean = false,
)

/** Pregunta fallada que vuelve a salir a los 1, 3 y 7 días. */
@Serializable
data class ItemRepaso(val pregunta: Pregunta, val proxima: String, val paso: Int = 0)

@Serializable
data class ResultadoSimulacro(val fecha: String, val resueltos: Int, val total: Int, val minutos: Int, val retos: List<String> = emptyList())

// ── Progreso guardado en Estado ──

@Serializable
data class ProgresoNivel(
    val estrellas: Int = 0,
    val mejorPct: Int = 0,
    val veces: Int = 0,
    val fecha: String = "",
)

/** Resultado de un caso de prueba al ejecutar el código del estudiante. */
data class ResultadoCaso(
    val entrada: String,
    val esperado: String,
    val obtenido: String,
    val ok: Boolean,
    val error: String = "",
)

data class Revision(
    val casos: List<ResultadoCaso>,
    val error: String = "",
    val comentario: String = "",
    val porIA: Boolean = false,
) {
    val todoBien get() = error.isBlank() && casos.isNotEmpty() && casos.all { it.ok }
}

object Niveles {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }
    private var cache: Curso? = null
    private var cacheIngles: Curso? = null

    val LENGUAJES = listOf("js" to "JavaScript", "java" to "Java", "python" to "Python")

    fun nombreLenguaje(l: String) = LENGUAJES.firstOrNull { it.first == l }?.second ?: "JavaScript"

    fun curso(ctx: Context): Curso = cache ?: run {
        val texto = ctx.assets.open("niveles.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        json.decodeFromString(Curso.serializer(), texto).also { cache = it }
    }

    fun cursoIngles(ctx: Context): Curso = cacheIngles ?: run {
        val texto = ctx.assets.open("ingles.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        json.decodeFromString(Curso.serializer(), texto).also { cacheIngles = it }
    }

    fun esIngles(nivelId: String) = nivelId.startsWith("e") || nivelId.startsWith("u7")

    /** Frases de los niveles abiertos, empezando por el actual, para el modo moto. */
    fun frasesParaMoto(c: Curso, e: Estado): List<Frase> {
        val abiertos = todos(c).filter { desbloqueado(c, e, it.id) }
        val actual = abiertos.lastOrNull()
        val recientes = abiertos.takeLast(3).flatMap { it.frases }
        val viejas = abiertos.dropLast(3).flatMap { it.frases }.shuffled().take(20)
        return (actual?.frases.orEmpty() + recientes + viejas).distinct()
    }

    fun todos(c: Curso): List<Nivel> = c.unidades.flatMap { it.niveles }

    /** Un nivel se abre cuando el anterior tiene al menos una estrella. */
    fun desbloqueado(c: Curso, e: Estado, id: String): Boolean {
        val lista = todos(c)
        val i = lista.indexOfFirst { it.id == id }
        if (i <= 0) return true
        return (e.niveles[lista[i - 1].id]?.estrellas ?: 0) >= 1
    }

    fun siguiente(c: Curso, e: Estado): Nivel? =
        todos(c).firstOrNull { desbloqueado(c, e, it.id) && (e.niveles[it.id]?.estrellas ?: 0) == 0 }

    // ── Repaso espaciado ──
    private val INTERVALOS = listOf(1L, 3L, 7L)

    fun repasosPendientes(e: Estado, hoy: LocalDate = LocalDate.now()) =
        e.repasos.filter { it.proxima <= hoy.toString() }

    fun agregarRepaso(ctx: Context, q: Pregunta) {
        val manana = LocalDate.now().plusDays(1).toString()
        Store.update(ctx) { e ->
            if (e.repasos.any { it.pregunta.pregunta == q.pregunta }) e
            else e.copy(repasos = e.repasos + ItemRepaso(q, manana, 0))
        }
    }

    /** Acierto: pasa al siguiente intervalo (o sale del repaso tras 7 días). Fallo: vuelve mañana. */
    fun responderRepaso(ctx: Context, item: ItemRepaso, ok: Boolean) {
        val hoy = LocalDate.now()
        Store.update(ctx) { e ->
            val resto = e.repasos.filter { it.pregunta.pregunta != item.pregunta.pregunta }
            val nuevo = when {
                !ok -> item.copy(proxima = hoy.plusDays(1).toString(), paso = 0)
                item.paso + 1 >= INTERVALOS.size -> null
                else -> item.copy(proxima = hoy.plusDays(INTERVALOS[item.paso + 1]).toString(), paso = item.paso + 1)
            }
            val xp = if (ok) 5 else 0
            e.copy(
                repasos = resto + listOfNotNull(nuevo),
                xp = e.xp + xp,
                xpDias = if (xp > 0) e.xpDias + (hoy.toString() to ((e.xpDias[hoy.toString()] ?: 0) + xp)) else e.xpDias,
            )
        }
    }

    // ── Simulacro de prueba técnica ──
    fun retosParaSimulacro(c: Curso): List<Reto> =
        c.unidades.filter { it.id in setOf("u2", "u3", "u4", "u5") }.flatMap { u -> u.niveles.flatMap { it.retos } }
            .filter { it.tipo == "codigo" && it.id != "intercalar_token" }

    fun guardarSimulacro(ctx: Context, r: ResultadoSimulacro) {
        val hoy = LocalDate.now().toString()
        val xp = r.resueltos * 20
        Store.update(ctx) { e ->
            e.copy(
                simulacros = (listOf(r) + e.simulacros).take(30),
                xp = e.xp + xp,
                xpDias = e.xpDias + (hoy to ((e.xpDias[hoy] ?: 0) + xp)),
            )
        }
    }

    private fun dias(e: Estado, ingles: Boolean) = if (ingles) e.xpInglesDias else e.xpDias
    fun xpTotal(e: Estado, ingles: Boolean = false) = if (ingles) e.xpIngles else e.xp

    fun xpHoy(e: Estado, hoy: LocalDate = LocalDate.now(), ingles: Boolean = false) = dias(e, ingles)[hoy.toString()] ?: 0

    /** Días seguidos con al menos un nivel o reto completado (cada ruta lleva su racha). */
    fun rachaAprender(e: Estado, hoy: LocalDate = LocalDate.now(), ingles: Boolean = false): Int {
        val m = dias(e, ingles)
        var d = if ((m[hoy.toString()] ?: 0) > 0) hoy else hoy.minusDays(1)
        var n = 0
        while ((m[d.toString()] ?: 0) > 0) { n++; d = d.minusDays(1) }
        return n
    }

    fun sumarXpIngles(ctx: Context, xp: Int) {
        val hoy = LocalDate.now().toString()
        Store.update(ctx) { e -> e.copy(xpIngles = e.xpIngles + xp, xpInglesDias = e.xpInglesDias + (hoy to ((e.xpInglesDias[hoy] ?: 0) + xp))) }
    }

    fun estrellasDe(pct: Int) = when {
        pct >= 90 -> 3
        pct >= 70 -> 2
        pct >= 50 -> 1
        else -> 0
    }

    /** Guarda el resultado de un nivel y suma XP (la mitad si ya lo habías pasado). */
    fun guardarResultado(ctx: Context, nivel: Nivel, pct: Int, puntos: Int) {
        val hoy = LocalDate.now().toString()
        Store.update(ctx) { e ->
            val antes = e.niveles[nivel.id] ?: ProgresoNivel()
            val estrellas = maxOf(antes.estrellas, estrellasDe(pct))
            val xp = if (antes.estrellas == 0) puntos * 10 else puntos * 5
            val conNivel = e.copy(niveles = e.niveles + (nivel.id to ProgresoNivel(estrellas, maxOf(antes.mejorPct, pct), antes.veces + 1, hoy)))
            if (esIngles(nivel.id)) conNivel.copy(
                xpIngles = e.xpIngles + xp,
                xpInglesDias = e.xpInglesDias + (hoy to ((e.xpInglesDias[hoy] ?: 0) + xp)),
            ) else conNivel.copy(
                xp = e.xp + xp,
                xpDias = e.xpDias + (hoy to ((e.xpDias[hoy] ?: 0) + xp)),
            )
        }
    }

    // ── Plantillas de código ──

    private fun tipoJava(t: String) = t
    private fun defectoJava(t: String) = when (t) {
        "int", "long" -> "0"
        "boolean" -> "false"
        "String" -> "\"\""
        else -> "null"
    }

    fun plantilla(r: Reto, lenguaje: String): String {
        val nombres = r.params.joinToString(", ") { it.nombre }
        return when (lenguaje) {
            "java" -> "public static ${tipoJava(r.retorno)} ${r.funcion}(" +
                r.params.joinToString(", ") { "${tipoJava(it.tipo)} ${it.nombre}" } +
                ") {\n    // tu código aquí\n    return ${defectoJava(r.retorno)};\n}"
            "python" -> "def ${r.funcion}($nombres):\n    # tu código aquí\n    return ${r.params.firstOrNull()?.nombre ?: "None"}"
            else -> "function ${r.funcion}($nombres) {\n  // tu código aquí\n  return ${r.params.firstOrNull()?.nombre ?: "null"};\n}"
        }
    }

    // ── Mostrar valores como en la consola ──

    fun texto(v: JsonElement): String = when (v) {
        is JsonPrimitive -> if (v.isString) v.content else v.content
        is JsonArray -> "[" + v.joinToString(", ") { texto(it) } + "]"
        else -> v.toString()
    }

    /** Entrada legible: "hello*3" o 3, 122. */
    fun entrada(c: Caso): String = c.args.joinToString(", ") { a ->
        if (a is JsonPrimitive && a.isString) "\"${a.content}\"" else texto(a)
    }

    // ── Revisión de Java y Python con IA ──

    fun promptRevision(r: Reto, lenguaje: String, codigo: String): String {
        val casos = r.tests.mapIndexed { i, c -> "${i + 1}. ${r.funcion}(${entrada(c)}) → esperado: ${texto(c.esperado)}" }.joinToString("\n")
        val contexto = if (lenguaje == "java")
            "La función va dentro de una clase pública con import java.util.*; y se llama directamente."
        else "Es Python 3 estándar; se puede usar la biblioteca estándar (por ejemplo, re)."
        return """
Eres un juez de programación estricto, como Coderbyte. Lenguaje: ${nombreLenguaje(lenguaje)}. $contexto
Ejecuta mentalmente el código del estudiante, paso a paso y con cuidado, con cada caso. No corrijas su código: si tiene un error de sintaxis o de compilación, repórtalo.
Compara el resultado como texto (true/false en minúsculas, números sin decimales si son enteros).

Reto: ${r.enunciado}

Código del estudiante:
```
$codigo
```

Casos:
$casos

Responde SOLO con JSON, sin texto alrededor:
{"compila": true, "error": "", "casos": [{"obtenido": "valor que devuelve", "ok": true}], "comentario": "una frase corta en español sobre lo que falla, SIN dar la solución ni código"}
El arreglo casos debe tener exactamente ${r.tests.size} elementos, en el mismo orden.
""".trimIndent()
    }

    fun revisionDe(r: Reto, texto: String): Revision {
        val o = Claude.extraerJson(texto)
        val compila = o["compila"]?.jsonPrimitive?.booleanOrNull ?: true
        val error = o["error"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val comentario = o["comentario"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val arr = o["casos"]?.jsonArray ?: JsonArray(emptyList())
        val casos = r.tests.mapIndexed { i, c ->
            val x = arr.getOrNull(i)?.jsonObject
            val obtenido = x?.get("obtenido")?.let { if (it is JsonPrimitive) it.content else it.toString() } ?: "?"
            val ok = compila && (x?.get("ok")?.jsonPrimitive?.booleanOrNull ?: false)
            ResultadoCaso(entrada(c), texto(c.esperado), obtenido, ok)
        }
        return Revision(casos, if (compila) "" else error.ifBlank { "El código no compila." }, comentario, porIA = true)
    }

    fun promptPista(r: Reto, lenguaje: String, codigo: String, fallo: ResultadoCaso?): String = """
Eres un profesor paciente de programación para alguien que está empezando. Lenguaje: ${nombreLenguaje(lenguaje)}.
Reto: ${r.enunciado}
Código del estudiante:
```
$codigo
```
${fallo?.let { "Falla con la entrada ${it.entrada}: esperaba ${it.esperado} y obtuvo ${it.obtenido}${if (it.error.isNotBlank()) " (error: ${it.error})" else ""}." } ?: ""}
Dale UNA pista en español, de máximo 3 frases, que lo ayude a encontrar el error por sí mismo. No escribas la solución ni código completo; como mucho, el nombre de un método o una línea corta.
""".trimIndent()
}
