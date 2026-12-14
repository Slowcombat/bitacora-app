package co.julian.bitacora.data

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.roundToInt

object Logica {
    val FIN_UNI: LocalDate = LocalDate.of(2026, 11, 20)

    /** Desde este lunes solo trabaja (de 2 a 9 p. m.) y la ruta empieza de cero. */
    val INICIO: LocalDate = LocalDate.of(2026, 12, 14)
    const val SEMANAS = 12
    val META: LocalDate = INICIO.plusWeeks(SEMANAS.toLong())

    /** Los exámenes diarios cuentan desde el reinicio de la ruta. */
    val INICIO_EXAMENES: LocalDate = INICIO
    private val ES = Locale("es", "CO")

    /** 0 = domingo … 6 = sábado. */
    fun dow(d: LocalDate) = d.dayOfWeek.value % 7

    fun fase(d: LocalDate) = when {
        !d.isAfter(FIN_UNI) -> "f1"
        d.isBefore(INICIO) -> "f2"
        else -> "f3"
    }

    fun nombreFase(f: String) = when (f) {
        "f1" -> "Etapa con universidad"
        "f2" -> "Etapa de vacaciones"
        else -> "Solo trabajo · ruta a la prueba técnica"
    }

    fun nombreDia(d: LocalDate) = d.dayOfWeek.getDisplayName(TextStyle.FULL, ES)

    fun nombreMes(d: LocalDate) = d.month.getDisplayName(TextStyle.FULL, ES)

    fun fechaLarga(d: LocalDate) = "${nombreDia(d)} ${d.dayOfMonth} de ${nombreMes(d)}"

    fun fechaCorta(d: LocalDate) = "${d.dayOfMonth} ${nombreMes(d).take(3)}"

    val NOMBRES_DIAS = listOf("Domingo", "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado")
    val LETRAS_DIAS = listOf("D", "L", "M", "M", "J", "V", "S")

    fun parseHora(s: String): LocalTime? {
        val m = Regex("""^(\d{1,2}):(\d{2})$""").find(s.trim()) ?: return null
        val h = m.groupValues[1].toInt()
        val mi = m.groupValues[2].toInt()
        if (h !in 0..23 || mi !in 0..59) return null
        return LocalTime.of(h, mi)
    }

    fun hora(t: LocalTime) = "${t.hour}:${t.minute.toString().padStart(2, '0')}"

    fun base(f: String, dow: Int): DiaBase = when (f) {
        "f1" -> Plan.F1
        "f2" -> Plan.F2
        else -> Plan.F3
    }.getValue(dow)

    fun bloquesSemana(e: Estado, f: String, dow: Int): List<Bloque> =
        e.semana["$f-$dow"] ?: base(f, dow).bloques

    private fun overrideDia(e: Estado, k: String): List<Bloque>? {
        if (e.dias.containsKey(k)) return e.dias[k]?.ifEmpty { null }
        return Plan.DIAS_BASE[k]
    }

    fun tareasDe(bloques: List<Bloque>): List<String> {
        val tiene = mutableSetOf("dormir")
        val estudio = bloques.count { it.tipo == "study" }
        if (bloques.any { it.tipo == "gym" }) tiene += "ejercicio"
        if (bloques.any { it.tipo == "eng" }) tiene += "ingles"
        if (estudio >= 1) tiene += "logica"
        if (estudio >= 2) tiene += "proyecto"
        if (bloques.any { it.titulo.startsWith("Postulaci") }) tiene += "postular"
        return Plan.TAREAS.map { it.id }.filter { it in tiene }
    }

    fun plantilla(e: Estado, d: LocalDate): Plantilla {
        val k = d.toString()
        val f = fase(d)
        val dw = dow(d)
        overrideDia(e, k)?.let { return Plantilla(it, tareasDe(it), "dia") }
        e.semana["$f-$dw"]?.let { return Plantilla(it, tareasDe(it), "semana") }
        val b = base(f, dw)
        return Plantilla(b.bloques, b.tareas, null)
    }

    fun avisa(b: Bloque): Boolean = b.avisar ?: (b.tipo in setOf("study", "eng", "gym"))

    fun ordenar(bloques: List<Bloque>) =
        bloques.sortedBy { parseHora(it.inicio)?.toSecondOfDay() ?: Int.MAX_VALUE }

    fun semanaN(d: LocalDate): Int =
        Math.floorDiv(ChronoUnit.DAYS.between(INICIO, d), 7L).toInt() + 1

    fun semanaPlan(d: LocalDate) = semanaN(d).coerceIn(1, SEMANAS)

    fun temaSemana(d: LocalDate) = Plan.TEMAS[semanaPlan(d) - 1]

    fun temasHasta(n: Int) = Plan.TEMAS.take(n.coerceIn(1, SEMANAS))

    fun etapaDe(n: Int): Triple<String, List<String>, IntRange> {
        var c = 0
        for ((nombre, temas) in Plan.PLAN) {
            val ini = c + 1
            c += temas.size
            if (n <= c) return Triple(nombre, temas, ini..c)
        }
        val ultimo = Plan.PLAN.last()
        return Triple(ultimo.first, ultimo.second, (c - ultimo.second.size + 1)..c)
    }

    /** Primero la lección que ajustó Claude en la última revisión; si no hay, la del plan base. */
    fun leccion(d: LocalDate): Leccion? {
        val k = d.toString()
        Store.estado.value.planRemoto?.lecciones?.get(k)?.let {
            if (it.titulo.isNotBlank()) return Leccion(it.titulo, it.pasos, it.ingles, it.mejorar)
        }
        return Plan.LECCIONES[k]
    }

    fun entrada(e: Estado, d: LocalDate) = e.entradas[d.toString()] ?: Entrada()

    data class Puntaje(val hechas: Int, val total: Int) {
        val pct get() = if (total == 0) 0f else hechas.toFloat() / total
    }

    fun puntaje(e: Estado, d: LocalDate): Puntaje {
        val p = plantilla(e, d)
        val en = e.entradas[d.toString()] ?: return Puntaje(0, p.tareas.size)
        return Puntaje(p.tareas.count { en.tareas[it] == true }, p.tareas.size)
    }

    fun racha(e: Estado, hoy: LocalDate): Int {
        var d = hoy
        if (puntaje(e, d).pct < 0.6f) d = d.minusDays(1)
        var n = 0
        while (puntaje(e, d).pct >= 0.6f && n < 400) {
            n++
            d = d.minusDays(1)
        }
        return n
    }

    fun lunesDe(d: LocalDate): LocalDate = d.minusDays(((d.dayOfWeek.value + 6) % 7).toLong())

    fun horasSueno(en: Entrada): Double? {
        val a = parseHora(en.acoste) ?: return null
        val b = parseHora(en.desperte) ?: return null
        var m = (b.toSecondOfDay() - a.toSecondOfDay()) / 60
        if (m <= 0) m += 1440
        return m / 60.0
    }

    fun formatoHoras(h: Double): String {
        var hh = h.toInt()
        var mm = ((h - hh) * 60).roundToInt()
        if (mm == 60) { hh++; mm = 0 }
        return if (mm == 0) "$hh h" else "$hh h ${mm.toString().padStart(2, '0')}"
    }

    fun fallosRecientes(e: Estado, hoy: LocalDate, dias: Int): List<Fallo> {
        val out = mutableListOf<Fallo>()
        for (i in 0 until dias) {
            val en = e.entradas[hoy.minusDays(i.toLong()).toString()] ?: continue
            en.examenes.values.forEach { out += it.fallos }
        }
        return out.take(15)
    }

    /** Días anteriores (desde el 7 de noviembre y como mucho 14) sin examen diario, del más antiguo al más reciente. */
    /** Días de descanso en los que el examen diario no es obligatorio. */
    val DIAS_SIN_EXAMEN = setOf("2026-12-25", "2027-01-01")

    fun examenesPendientes(e: Estado, hoy: LocalDate): List<LocalDate> {
        var d = listOf(INICIO_EXAMENES, hoy.minusDays(14)).maxOrNull() ?: hoy
        val out = mutableListOf<LocalDate>()
        while (d.isBefore(hoy)) {
            if (d.toString() !in DIAS_SIN_EXAMEN && e.entradas[d.toString()]?.examenes?.containsKey("diario") != true) out += d
            d = d.plusDays(1)
        }
        return out
    }

    const val PREFIJO_REPASO = "Repaso de tus errores · "

    /**
     * Preguntas falladas en los últimos 14 días que todavía no ha acertado en un repaso,
     * de la más antigua a la más reciente.
     */
    fun repasosPendientes(e: Estado, hoy: LocalDate): List<Pregunta> {
        val resueltas = e.entradas.values.flatMap { it.repasosAcertados }.toSet()
        val out = mutableListOf<Pregunta>()
        for (i in 14 downTo 0) {
            val d = hoy.minusDays(i.toLong())
            if (d.isBefore(INICIO)) continue
            val en = e.entradas[d.toString()] ?: continue
            en.examenes.values.forEach { r -> out += r.falladas }
        }
        return out.filter { it.pregunta !in resueltas }.distinctBy { it.pregunta }
    }

    /** Misma pregunta con las opciones en otro orden, marcada como repaso. */
    fun comoRepaso(p: Pregunta): Pregunta {
        val orden = p.opciones.indices.shuffled()
        return p.copy(
            tema = PREFIJO_REPASO + p.tema.removePrefix(PREFIJO_REPASO),
            opciones = orden.map { p.opciones[it] },
            correcta = orden.indexOf(p.correcta),
        )
    }

    fun diasParaMeta(hoy: LocalDate) = ChronoUnit.DAYS.between(hoy, META).coerceAtLeast(0)

    /** Resumen de los últimos días en texto, para pegarlo en el chat con Claude. */
    fun resumen(e: Estado, hoy: LocalDate, dias: Int = 7): String {
        val sb = StringBuilder()
        sb.appendLine("Resumen de mi Bitácora (últimos $dias días, semana ${semanaPlan(hoy)} de $SEMANAS: ${temaSemana(hoy)})")
        sb.appendLine("Racha: ${racha(e, hoy)} días. Hora de dormir objetivo: ${e.ajustes.horaDormir}.")
        sb.appendLine()
        for (i in dias - 1 downTo 0) {
            val d = hoy.minusDays(i.toLong())
            val p = plantilla(e, d)
            val en = e.entradas[d.toString()] ?: Entrada()
            val hechas = p.tareas.filter { en.tareas[it] == true }
            val faltan = p.tareas.filter { en.tareas[it] != true }
            sb.appendLine("${fechaLarga(d)}:")
            sb.appendLine("  Tareas: ${hechas.size}/${p.tareas.size}" + (if (faltan.isNotEmpty()) " (faltó: ${faltan.joinToString(", ")})" else ""))
            if (en.minutos > 0) sb.appendLine("  Estudio: ${en.minutos} min")
            val h = horasSueno(en)
            if (h != null) sb.appendLine("  Sueño: ${en.acoste} a ${en.desperte} (${formatoHoras(h)})")
            if (en.energia > 0) sb.appendLine("  Energía al despertar: ${en.energia}/5")
            en.examenes.forEach { (tipo, r) ->
                sb.appendLine("  Examen $tipo: ${r.puntaje}/${r.total}")
                r.fallos.forEach { f -> sb.appendLine("    Falló: ${f.q}" + if (f.r.isNotBlank()) " → ${f.r}" else "") }
            }
            en.reportes.forEach { sb.appendLine("  Pregunta reportada: $it") }
            if (en.nota.isNotBlank()) sb.appendLine("  Nota: ${en.nota}")
            e.novedades[d.toString()]?.let { sb.appendLine("  Novedad: ${textoNovedad(it)}") }
        }
        if (e.postulaciones.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine("Postulaciones:")
            e.postulaciones.forEach { p ->
                sb.appendLine("  ${p.empresa} · ${p.cargo}: ${Plan.nombreEstado(p.estado)}" + (if (p.fecha.isNotBlank()) " (${p.fecha})" else ""))
            }
        }
        sb.appendLine()
        sb.append("Revisa mi progreso y ajusta el plan según mis falencias.")
        return sb.toString()
    }

    // ── Novedades: cambios de turno o imprevistos ──

    val TIPOS_NOVEDAD = listOf(
        "turno" to "Turno distinto",
        "libre" to "Día libre",
        "prueba" to "Prueba técnica o entrevista",
        "imprevisto" to "Imprevisto o enfermo",
        "otra" to "Otra novedad",
    )

    fun nombreNovedad(t: String) = TIPOS_NOVEDAD.firstOrNull { it.first == t }?.second ?: t

    fun textoNovedad(n: Novedad): String {
        val horas = if (n.inicio.isNotBlank() && n.fin.isNotBlank()) " de ${n.inicio} a ${n.fin}" else if (n.inicio.isNotBlank()) " a las ${n.inicio}" else ""
        val perm = if (n.permanente) " (cambio permanente)" else ""
        val nota = if (n.nota.isNotBlank()) ". ${n.nota}" else ""
        return nombreNovedad(n.tipo) + horas + perm + nota
    }

    private fun aMin(t: LocalTime) = t.toSecondOfDay() / 60
    private fun hm(m: Int) = hora(LocalTime.of((m / 60).coerceIn(0, 23), m % 60))
    private const val TRASLADO = 60

    /**
     * Reparte el estudio en los huecos libres que quedan alrededor de un compromiso
     * (turno, prueba técnica…), contando 1 hora de traslado de ida y de vuelta.
     */
    private fun estudioEnHuecos(huecos: List<Pair<Int, Int>>): List<Bloque> {
        val pendientes = mutableListOf(
            Triple("study", "Lógica, algoritmos o SQL", "La lección del día, sin IA") to 120,
            Triple("study", "Proyecto o backend", "Construir, probar y hacer commit") to 60,
            Triple("eng", "Inglés", "Anki y hablar en voz alta") to 30,
        )
        val out = mutableListOf<Bloque>()
        for ((ini, fin) in huecos) {
            var t = ini
            while (pendientes.isNotEmpty() && fin - t >= 30) {
                val (info, dur) = pendientes.first()
                val usa = minOf(dur, fin - t)
                if (usa < 30) break
                out += Bloque(hm(t), hm(t + usa), info.first, info.second, info.third)
                pendientes.removeAt(0)
                t += usa + 15
            }
        }
        return out
    }

    /** Agenda de un día con un turno de trabajo distinto (horas "H:MM"). */
    fun agendaTurno(inicio: String, fin: String, gym: Boolean): List<Bloque> {
        val a = parseHora(inicio) ?: return emptyList()
        val b = parseHora(fin) ?: return emptyList()
        val ini = aMin(a)
        val fi = aMin(b)
        val out = mutableListOf<Bloque>()
        val levantarse = minOf(7 * 60, ini - TRASLADO - 60)
        out += Bloque(hm(levantarse), hm(levantarse + 30), "rest", "Levantarse y alistarse", "Luz y agua")
        var libreDesde = levantarse + 45
        if (gym && ini - TRASLADO - libreDesde >= 120) {
            out += Bloque(hm(libreDesde), hm(libreDesde + 35), "gym", "Ejercicio", "Rutina en casa: 3 rondas")
            libreDesde += 45
        }
        val huecoManana = libreDesde to (ini - TRASLADO - if (ini >= 12 * 60) 60 else 0)
        val huecoNoche = (fi + TRASLADO + 45) to (22 * 60)
        out += estudioEnHuecos(listOf(huecoManana, huecoNoche).filter { it.second - it.first >= 30 })
        if (ini >= 12 * 60 + TRASLADO) out += Bloque(hm(ini - TRASLADO - 60), hm(ini - TRASLADO), "rest", "Almuerzo")
        out += Bloque(hm(ini - TRASLADO), hm(ini), "eng", "Camino al trabajo · inglés", "Solo audio por el intercomunicador")
        out += Bloque(hm(ini), hm(fi), "work", "Trabajo (turno distinto)")
        out += Bloque(hm(fi), hm(fi + TRASLADO), "rest", "Camino a casa", "Descansa o escucha algo suave")
        out += Bloque("23:00", "23:30", "rest", "Celular lejos", "Dormido antes de las 11:30")
        return ordenar(out)
    }

    /** Día libre: el bloque largo de la semana. */
    fun agendaLibre(): List<Bloque> = listOf(
        Bloque("7:30", "8:00", "rest", "Levantarse", "Luz y agua"),
        Bloque("8:00", "8:40", "gym", "Ejercicio", "Rutina en casa o trotar"),
        Bloque("9:00", "11:00", "study", "Lógica, algoritmos o SQL", "La lección del día, sin IA"),
        Bloque("11:15", "12:30", "study", "Proyecto o backend", "Construir, probar y hacer commit"),
        Bloque("12:30", "14:00", "rest", "Almuerzo y descanso"),
        Bloque("14:00", "15:00", "study", "Simulacro corto", "2 ejercicios nuevos en 45 minutos, sin IA"),
        Bloque("15:15", "15:45", "eng", "Inglés", "Hablar en voz alta y grabarte"),
        Bloque("16:00", "16:30", "study", "Postulaciones", "Revisa vacantes y postúlate a 2"),
        Bloque("23:00", "23:30", "rest", "Celular lejos", "Dormido antes de las 11:30"),
    )

    /** Día de prueba técnica o entrevista a la hora [inicio]: repaso ligero antes y nada pesado después. */
    fun agendaPrueba(e: Estado, d: LocalDate, inicio: String, presencial: Boolean): List<Bloque> {
        val h = parseHora(inicio) ?: return plantilla(e, d).bloques
        val ini = aMin(h)
        val salida = if (presencial) ini - TRASLADO - 15 else ini - 15
        val base = plantilla(e, d).bloques.filter { b ->
            val bi = parseHora(b.inicio)?.let { aMin(it) } ?: return@filter true
            val bf = parseHora(b.fin)?.let { aMin(it) } ?: bi
            // Quita lo que choque con la prueba (incluido el traslado) y deja el resto del día igual.
            b.tipo == "work" || bf <= salida - 75 || bi >= ini + 120
        }.toMutableList()
        base += Bloque(hm(salida - 60), hm(salida), "study", "Repaso ligero antes de la prueba", "Tus notas y 1 ejercicio fácil. Nada nuevo.")
        if (presencial) base += Bloque(hm(salida), hm(ini - 15), "rest", "Traslado a la prueba", "Llega 15 minutos antes")
        base += Bloque(hm(ini), hm(ini + 90), "study", "Prueba técnica o entrevista", "Lee todo el enunciado antes de escribir código")
        return ordenar(base)
    }

    /** Día con imprevisto: solo lo mínimo para no romper la racha. */
    fun agendaImprevisto(e: Estado, d: LocalDate): List<Bloque> {
        val trabajo = plantilla(e, d).bloques.filter { it.tipo == "work" }
        return ordenar(trabajo + listOf(
            Bloque("10:00", "10:30", "study", "Lo mínimo del día", "Un ejercicio corto o leer la lección"),
            Bloque("23:00", "23:30", "rest", "Celular lejos", "Descansa: mañana retomas"),
        ))
    }
}
