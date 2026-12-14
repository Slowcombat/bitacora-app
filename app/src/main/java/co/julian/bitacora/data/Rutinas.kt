package co.julian.bitacora.data

import java.time.LocalDate

data class Ejercicio(
    val id: String,
    val nombre: String,
    /** Series y repeticiones, por ejemplo "3 × 10". */
    val series: String,
    /** Peso para empezar; vacío si es con el propio cuerpo. */
    val sugerido: String,
    val descansoSeg: Int,
    val como: String,
    /** Búsqueda de YouTube para ver la técnica; vacía si no aplica. */
    val video: String = "$nombre técnica correcta",
) {
    val enlaceVideo: String?
        get() = video.takeIf { it.isNotBlank() }
            ?.let { "https://www.youtube.com/results?search_query=" + java.net.URLEncoder.encode(it, "UTF-8") }
}

/** Intervalos de trote: [rondas] veces [troteSeg] trotando y [caminarSeg] caminando. */
data class Intervalos(val troteSeg: Int, val caminarSeg: Int, val rondas: Int) {
    val totalMin get() = (troteSeg + caminarSeg) * rondas / 60
}

data class Rutina(
    val id: String,
    val nombre: String,
    val lugar: String,
    val duracion: String,
    val calentamiento: String,
    val ejercicios: List<Ejercicio>,
    val intervalos: Intervalos? = null,
)

/**
 * Rutinas para mancuernas ajustables que se unen en barra (hasta 40 kg en total)
 * y para el parque con barras y máquinas. Pensadas para retomar desde cero.
 */
object Rutinas {
    private fun e(id: String, n: String, s: String, p: String, d: Int, c: String, v: String = "$n técnica correcta") =
        Ejercicio(id, n, s, p, d, c, v)

    private const val CALENTAMIENTO_CASA =
        "5 minutos: 30 saltos de tijera, 10 círculos de brazos hacia cada lado, 10 sentadillas sin peso y 10 bisagras de cadera (inclinarte con la espalda recta)."

    val A = Rutina(
        "casa_a", "Casa A · Empuje y piernas", "Casa con mancuernas", "35 minutos", CALENTAMIENTO_CASA,
        listOf(
            e("sentadilla_goblet", "Sentadilla goblet", "3 × 10-12", "Una mancuerna de 10-12 kg", 90,
                "Sostén la mancuerna pegada al pecho. Baja como si te sentaras, con las rodillas en la dirección de los pies y el talón apoyado."),
            e("press_piso", "Press de pecho en el piso", "3 × 10", "2 mancuernas de 8 kg", 90,
                "Acostado boca arriba con las rodillas dobladas. Baja hasta que los codos toquen el piso y empuja hacia arriba sin bloquear de golpe."),
            e("press_hombro", "Press de hombros de pie", "3 × 10", "2 mancuernas de 5 kg", 75,
                "Aprieta el abdomen y los glúteos para no arquear la espalda. Sube las mancuernas por encima de la cabeza y baja controlado."),
            e("zancadas", "Zancadas alternas", "3 × 8 por pierna", "2 mancuernas de 5 kg", 75,
                "Paso largo hacia adelante y baja hasta que la rodilla de atrás casi toque el piso. El tronco va recto."),
            e("flexiones", "Flexiones de pecho", "2 × al máximo con buena técnica", "", 60,
                "El cuerpo va recto como una tabla. Si no completas 8, hazlas con las rodillas apoyadas."),
            e("plancha", "Plancha", "3 × 30 segundos", "", 45,
                "Apoyado en antebrazos y puntas de los pies, cadera alineada. Sube el tiempo de a 10 segundos cada semana."),
        ),
    )

    val B = Rutina(
        "casa_b", "Casa B · Espalda y cadera", "Casa con barra y mancuernas", "35 minutos", CALENTAMIENTO_CASA,
        listOf(
            e("peso_muerto_rumano", "Peso muerto rumano con barra", "3 × 10", "Barra con 20 kg en total", 90,
                "Rodillas apenas dobladas. Lleva la cadera hacia atrás con la espalda recta y baja la barra pegada a las piernas hasta media tibia."),
            e("remo_barra", "Remo inclinado con barra", "3 × 10", "Barra con 20 kg en total", 90,
                "Inclinado unos 45° con la espalda recta. Lleva la barra hacia el ombligo apretando las escápulas."),
            e("remo_una_mano", "Remo a una mano", "3 × 10 por brazo", "1 mancuerna de 10 kg", 60,
                "Apoya la mano y la rodilla del mismo lado en una silla firme. Sube la mancuerna hacia la cadera, no hacia el hombro."),
            e("puente_gluteo", "Puente de glúteo con peso", "3 × 12", "1 mancuerna de 10 kg sobre la cadera", 60,
                "Acostado boca arriba, empuja con los talones y aprieta los glúteos arriba un segundo."),
            e("curl_biceps", "Curl de bíceps", "3 × 10", "2 mancuernas de 6 kg", 60,
                "Codos pegados al cuerpo, sin balancearte. Baja despacio."),
            e("plancha_lateral", "Plancha lateral", "2 × 20 segundos por lado", "", 45,
                "Apoyado en un antebrazo, el cuerpo en línea recta y la cadera arriba."),
        ),
    )

    val C = Rutina(
        "casa_c", "Casa C · Cuerpo completo", "Casa con barra y mancuernas", "40 minutos", CALENTAMIENTO_CASA,
        listOf(
            e("bulgara", "Sentadilla búlgara", "3 × 8 por pierna", "2 mancuernas de 5 kg", 75,
                "El pie de atrás apoyado en una silla o cama. Baja recto y empuja con el talón de la pierna de adelante."),
            e("press_piso_barra", "Press de pecho en el piso con barra", "3 × 10", "Barra con 20 kg en total", 90,
                "Igual que con mancuernas, con las manos un poco más abiertas que los hombros."),
            e("remo_barra_c", "Remo inclinado con barra", "3 × 10", "Barra con 20 kg en total", 90,
                "Espalda recta todo el tiempo. Si se te curva, baja el peso."),
            e("peso_muerto_mancuernas", "Peso muerto con mancuernas", "3 × 10", "2 mancuernas de 10 kg", 90,
                "Mancuernas a los lados. Empuja el piso con los pies y estira la cadera al final, sin echarte hacia atrás."),
            e("granjero", "Paseo del granjero", "3 × 40 pasos", "2 mancuernas de 15 kg", 60,
                "Camina erguido con una mancuerna en cada mano, hombros abajo y abdomen firme."),
            e("elevacion_piernas", "Elevación de piernas acostado", "3 × 12", "", 45,
                "Manos bajo la cadera. Sube las piernas rectas sin despegar la zona lumbar del piso."),
        ),
    )

    val PARQUE = Rutina(
        "parque", "Parque · Barras y máquinas", "Parque", "50 minutos",
        "5 minutos de trote suave y 10 círculos de brazos. Cuélgate de la barra 2 veces por 15 segundos para preparar las manos.",
        listOf(
            e("dominadas", "Dominadas (o negativas)", "4 × 3-6", "", 120,
                "Si aún no subes, haz negativas: salta para quedar arriba y baja en 5 segundos. También sirve quedarte colgado 20 segundos.", "dominadas negativas para principiantes"),
            e("fondos", "Fondos en paralelas", "3 × al máximo", "", 90,
                "Baja hasta que el codo forme 90°. Si no puedes, apoya los pies en una banca para ayudarte."),
            e("remo_invertido", "Remo invertido en barra baja", "3 × 10", "", 75,
                "Debajo de una barra a la altura de la cadera, el cuerpo recto. Lleva el pecho hacia la barra."),
            e("flexiones_parque", "Flexiones", "3 × al máximo", "", 60,
                "Si te salen más de 15, pon los pies en una banca."),
            e("step_up", "Subidas a la banca", "3 × 10 por pierna", "", 60,
                "Sube con una pierna apoyando todo el pie y baja controlado. Sin impulsarte con la de abajo."),
            e("rodillas_colgado", "Elevación de rodillas colgado", "3 × 10", "", 60,
                "Colgado de la barra, sube las rodillas al pecho sin balancearte."),
            e("maquinas", "Máquinas biosaludables", "10 minutos seguidos", "", 0,
                "Elíptica, remo o la máquina que esté libre, a un ritmo en el que puedas hablar.", "cómo usar máquinas biosaludables parque"),
        ),
    )

    /**
     * Trote para empezar desde cero: intervalos que crecen cada semana de la ruta
     * hasta 25 minutos seguidos en la semana 11. Cada sesión cabe entre 7:15 y 7:50.
     */
    private val PLAN_TROTE = listOf(
        Intervalos(60, 120, 6),   // semana 1: 1 min trote, 2 min caminar
        Intervalos(90, 120, 6),
        Intervalos(120, 120, 5),
        Intervalos(180, 120, 4),
        Intervalos(300, 120, 3),
        Intervalos(480, 120, 2),
        Intervalos(600, 90, 2),
        Intervalos(900, 0, 1),    // semana 8: 15 minutos seguidos
        Intervalos(1200, 0, 1),
        Intervalos(1200, 0, 1),
        Intervalos(1500, 0, 1),
        Intervalos(1500, 0, 1),
    )

    fun intervalosDe(semana: Int) = PLAN_TROTE[(semana - 1).coerceIn(0, PLAN_TROTE.lastIndex)]

    private fun texto(seg: Int) = if (seg % 60 == 0) "${seg / 60} min" else "${seg / 60}:${(seg % 60).toString().padStart(2, '0')} min"

    fun trote(semana: Int): Rutina {
        val iv = intervalosDe(semana)
        val bloque = if (iv.caminarSeg == 0) "${texto(iv.troteSeg)} de trote seguido"
        else "${iv.rondas} × (${texto(iv.troteSeg)} trotando + ${texto(iv.caminarSeg)} caminando)"
        return Rutina(
            "trote", "Trote · semana $semana", "Parque", "${iv.totalMin + 15} minutos",
            "5 minutos de caminata rápida, 10 círculos de tobillo por pie y 10 elevaciones de rodilla. Hidrátate antes de salir.",
            listOf(
                e("trote_intervalos", "Intervalos de trote", bloque, "", 0,
                    "Trota a un ritmo en el que puedas hablar en frases cortas. Pasos cortos, el pie cae debajo del cuerpo y los hombros sueltos. Usa el cronómetro de abajo: te avisa con un pitido cuándo cambiar.",
                    "técnica correcta para correr principiantes"),
                e("enfriamiento", "Caminata de enfriamiento", "5 minutos", "", 0,
                    "Camina suave hasta que la respiración vuelva a la normalidad.", ""),
                e("estiramientos", "Estiramientos", "30 segundos cada uno", "", 0,
                    "Gemelos, cuádriceps, isquiotibiales y cadera. Sin rebotes.",
                    "estiramientos después de correr"),
            ),
            iv,
        )
    }

    fun todas(semana: Int) = listOf(A, B, C, trote(semana), PARQUE)

    /** Lunes A, martes trote, miércoles B, jueves trote, viernes C, domingo parque. Sábado: descanso. */
    fun deHoy(d: LocalDate): Rutina? = when (Logica.dow(d)) {
        1 -> A
        3 -> B
        5 -> C
        2, 4 -> trote(Logica.semanaPlan(d))
        0 -> PARQUE
        else -> null
    }

    const val PROGRESION =
        "Trote: si una semana te cuesta mucho, repítela antes de pasar a la siguiente. Pesas: cuando completes todas las series de un ejercicio con buena técnica, súbele 1 o 2 kg la próxima vez. Si la técnica se daña, baja el peso. El dolor de articulaciones no es normal: si aparece, para ese ejercicio."
}
