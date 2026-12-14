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
)

data class Rutina(
    val id: String,
    val nombre: String,
    val lugar: String,
    val duracion: String,
    val calentamiento: String,
    val ejercicios: List<Ejercicio>,
)

/**
 * Rutinas para mancuernas ajustables que se unen en barra (hasta 40 kg en total)
 * y para el parque con barras y máquinas. Pensadas para retomar desde cero.
 */
object Rutinas {
    private fun e(id: String, n: String, s: String, p: String, d: Int, c: String) = Ejercicio(id, n, s, p, d, c)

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
                "Si aún no subes, haz negativas: salta para quedar arriba y baja en 5 segundos. También sirve quedarte colgado 20 segundos."),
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
                "Elíptica, remo o la máquina que esté libre, a un ritmo en el que puedas hablar."),
        ),
    )

    val TODAS = listOf(A, B, C, PARQUE)

    /** Lunes A, miércoles B, viernes C y domingo parque. Martes, jueves y sábado: descanso o caminata. */
    fun deHoy(d: LocalDate): Rutina? = when (Logica.dow(d)) {
        1 -> A
        3 -> B
        5 -> C
        0 -> PARQUE
        else -> null
    }

    const val PROGRESION =
        "Cuando completes todas las series de un ejercicio con buena técnica, súbele 1 o 2 kg la próxima vez. Si la técnica se daña, baja el peso. El dolor de articulaciones no es normal: si aparece, para ese ejercicio."
}
