package co.julian.bitacora.data

import java.time.LocalDate
import kotlin.random.Random

/**
 * Preguntas para apagar la alarma. Se generan con números al azar (así nunca se repiten
 * y la respuesta siempre es correcta) sobre los temas que ya viste según la semana de la ruta.
 * También mezcla preguntas que fallaste en los exámenes de los últimos 7 días.
 */
private typealias Gen = (Random) -> Pregunta

object Retos {
    /** Arma 4 opciones distintas con la correcta en una posición al azar. */
    private fun pregunta(
        r: Random, tema: String, texto: String, codigo: String,
        correcta: String, distractores: List<String>, explicacion: String,
    ): Pregunta {
        val ops = linkedSetOf(correcta)
        distractores.filter { it != correcta }.forEach { if (ops.size < 4) ops += it }
        var extra = 1
        val num = correcta.toIntOrNull()
        while (ops.size < 4) {
            ops += if (num != null) (num + extra * 3).toString() else "Ninguna de estas ($extra)"
            extra++
        }
        val mezcladas = ops.toList().shuffled(r)
        return Pregunta(tema, texto, codigo, mezcladas, mezcladas.indexOf(correcta), explicacion)
    }

    private fun n(v: Int) = v.toString()

    // ── Semana 1: variables, operaciones, MOD y condicionales ──

    private val precedencia: Gen = { r ->
        val a = r.nextInt(2, 10); val b = r.nextInt(2, 10); val c = r.nextInt(2, 6)
        pregunta(r, "Operaciones", "¿Qué muestra este algoritmo?", "a <- $a\nb <- $b\nEscribir a + b * $c",
            n(a + b * c), listOf(n((a + b) * c), n(a + b + c), n(a * b + c)),
            "Primero se multiplica: $b × $c = ${b * c}, y luego se suma $a: ${a + b * c}.")
    }

    private val mod: Gen = { r ->
        val b = r.nextInt(3, 10); val a = r.nextInt(b + 1, 70)
        pregunta(r, "Operador MOD", "¿Cuánto es $a MOD $b?", "",
            n(a % b), listOf(n(a / b), n(b - a % b), n(a % b + 1)),
            "MOD es el residuo: $a = $b × ${a / b} + ${a % b}.")
    }

    private val condicional: Gen = { r ->
        val x = r.nextInt(10, 100)
        val sale = when { x % 3 == 0 -> "A"; x % 2 == 0 -> "B"; else -> "C" }
        pregunta(r, "Condicionales", "Si n vale $x, ¿qué muestra?",
            "Si n MOD 3 = 0 Entonces\n    Escribir \"A\"\nSiNo\n    Si n MOD 2 = 0 Entonces\n        Escribir \"B\"\n    SiNo\n        Escribir \"C\"\n    FinSi\nFinSi",
            sale, listOf("A", "B", "C", "Nada"),
            "$x MOD 3 = ${x % 3}" + if (x % 3 != 0) " y $x MOD 2 = ${x % 2}, así que muestra $sale." else ", así que muestra A.")
    }

    private val diferencia: Gen = { r ->
        val a = r.nextInt(1, 30); var b = r.nextInt(1, 30); if (b == a) b += 4
        val res = if (a > b) a - b else b - a
        pregunta(r, "Condicionales", "¿Qué muestra este algoritmo?",
            "x <- $a\ny <- $b\nSi x > y Entonces\n    Escribir x - y\nSiNo\n    Escribir y - x\nFinSi",
            n(res), listOf(n(a - b), n(a + b), n(res + 1)),
            "Como ${if (a > b) "$a > $b" else "$a no es mayor que $b"}, se resta el mayor menos el menor: $res.")
    }

    // ── Semana 2: ciclos, arreglos y subprocesos ──

    private val acumulador: Gen = { r ->
        val k = r.nextInt(3, 8); val s = k * (k + 1) / 2
        pregunta(r, "Ciclo Para", "¿Cuánto vale s al final?", "s <- 0\nPara i <- 1 Hasta $k Hacer\n    s <- s + i\nFinPara",
            n(s), listOf(n(k), n(s - k), n(s + k + 1)),
            "Suma 1 + 2 + … + $k = $s.")
    }

    private val mientras: Gen = { r ->
        val k = r.nextInt(3, 8); val ini = r.nextInt(15, 41)
        var v = ini; while (v > 0) v -= k
        pregunta(r, "Ciclo Mientras", "¿Qué muestra este algoritmo?",
            "n <- $ini\nMientras n > 0 Hacer\n    n <- n - $k\nFinMientras\nEscribir n",
            n(v), listOf("0", n(v + k), n(ini % k)),
            "Resta $k hasta que n deja de ser mayor que 0. El último valor es $v.")
    }

    private val conPaso: Gen = { r ->
        val ini = r.nextInt(1, 4); val paso = r.nextInt(2, 5); val fin = r.nextInt(10, 21)
        val veces = (fin - ini) / paso + 1
        pregunta(r, "Ciclo Para", "¿Cuántas veces se escribe \"Hola\"?",
            "Para i <- $ini Hasta $fin Con Paso $paso Hacer\n    Escribir \"Hola\"\nFinPara",
            n(veces), listOf(n(veces - 1), n(veces + 1), n(fin / paso)),
            "i va de $ini a $fin sumando $paso: ${(ini..fin step paso).joinToString(", ")}. Son $veces vueltas.")
    }

    private val arreglo: Gen = { r ->
        val v = List(4) { r.nextInt(1, 20) }
        val res = v[1] + v[3]
        pregunta(r, "Arreglos", "Si v tiene los valores ${v.joinToString(", ")} (posiciones 1 a 4), ¿qué muestra?",
            "Escribir v[2] + v[4]",
            n(res), listOf(n(v[0] + v[2]), n(v[1] + v[2]), n(v.sum())),
            "v[2] es ${v[1]} y v[4] es ${v[3]}: ${v[1]} + ${v[3]} = $res.")
    }

    private val funcion: Gen = { r ->
        val x = r.nextInt(2, 9); val m = r.nextInt(2, 4)
        val res = x * m * m
        pregunta(r, "Subprocesos", "¿Qué muestra este algoritmo?",
            "Funcion r <- f(x)\n    r <- x * $m\nFinFuncion\n\nEscribir f(f($x))",
            n(res), listOf(n(x * m), n(x * m + m), n(x + m * 2)),
            "f($x) = ${x * m} y luego f(${x * m}) = $res.")
    }

    // ── Semana 3 en adelante: Java ──

    private val javaDivision: Gen = { r ->
        val b = r.nextInt(2, 8); val a = r.nextInt(b + 1, 60)
        pregunta(r, "Java", "¿Qué imprime este código?",
            "int a = $a;\nint b = $b;\nSystem.out.println(a / b);",
            n(a / b), listOf(String.format(java.util.Locale.US, "%.2f", a.toDouble() / b), n(a % b), n(a / b + 1)),
            "Entre dos int la división es entera: se descartan los decimales. $a / $b = ${a / b}.")
    }

    private val javaFor: Gen = { r ->
        val ini = r.nextInt(0, 3); val paso = r.nextInt(1, 4); val fin = r.nextInt(8, 16)
        val veces = (ini until fin step paso).count()
        pregunta(r, "Java", "¿Cuántas veces se ejecuta el cuerpo del ciclo?",
            "for (int i = $ini; i < $fin; i += $paso) {\n    System.out.println(i);\n}",
            n(veces), listOf(n(veces + 1), n(veces - 1), n(fin - ini)),
            "Con i < $fin el $fin no entra: ${(ini until fin step paso).joinToString(", ")}.")
    }

    private fun generadores(semana: Int): List<Gen> {
        val g = mutableListOf(precedencia, mod, condicional, diferencia)
        if (semana >= 2) g += listOf(acumulador, mientras, conPaso, arreglo, funcion, mientras, conPaso)
        if (semana >= 3) g += listOf(javaDivision, javaFor, javaDivision, javaFor)
        return g
    }

    /** Preguntas que fallaste en los últimos 7 días. */
    fun falladasRecientes(e: Estado, hoy: LocalDate = LocalDate.now()): List<Pregunta> =
        (1..7).flatMap { d ->
            e.entradas[hoy.minusDays(d.toLong()).toString()]?.examenes?.values?.flatMap { it.falladas } ?: emptyList()
        } + (e.entradas[hoy.toString()]?.examenes?.values?.flatMap { it.falladas } ?: emptyList())

    fun nueva(e: Estado, anterior: Pregunta? = null, r: Random = Random.Default): Pregunta {
        val hoy = LocalDate.now()
        val falladas = falladasRecientes(e, hoy).filter { it.pregunta != anterior?.pregunta }
        if (falladas.isNotEmpty() && r.nextInt(10) < 3) return falladas.random(r)
        val gens = generadores(Logica.semanaPlan(hoy))
        var p = gens.random(r)(r)
        var intentos = 0
        while (p.pregunta == anterior?.pregunta && p.codigo == anterior?.codigo && intentos++ < 5) p = gens.random(r)(r)
        return p
    }

    /** Respuestas correctas que pide la alarma antes de dejar apagarla. */
    const val ACIERTOS = 2
}
