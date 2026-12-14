package co.julian.bitacora.data

/**
 * Lo que dice la hoja de vida y cómo demostrarlo. Cada habilidad tiene la semana
 * de la ruta en la que se trabaja y una prueba concreta para marcarla como demostrada.
 */
data class Competencia(
    val id: String,
    val grupo: String,
    val nombre: String,
    val demostrar: String,
    val semana: Int,
)

object Competencias {
    private fun c(id: String, g: String, n: String, s: Int, d: String) = Competencia(id, g, n, d, s)

    val LISTA = listOf(
        c("java_base", "Java", "Java: sintaxis, métodos, cadenas y colecciones", 3,
            "Resuelve 5 problemas fáciles de HackerRank en Java, sin IA y sin mirar apuntes."),
        c("git", "Herramientas", "Git y GitHub: ramas, merge y pull request", 3,
            "En tu repositorio ruta-2027 crea una rama, provoca un conflicto, resuélvelo y fusiónalo con un pull request."),
        c("maven", "Herramientas", "Maven: pom.xml, dependencias y build", 3,
            "Explica cada dependencia del pom.xml del Catálogo y compílalo con mvn package desde la terminal."),
        c("poo", "Java", "POO: clases, herencia, interfaces y excepciones", 4,
            "Explica con el modelo de productos del Catálogo dónde hay herencia, dónde una interfaz y cómo manejas una excepción."),
        c("uml", "Diseño", "Diagramas UML de clases", 4,
            "Dibuja de memoria el diagrama de clases del Catálogo y compáralo con el código."),
        c("factory", "Diseño", "Patrón Factory", 5,
            "Explica la fábrica de productos del Catálogo y vuelve a escribirla desde cero en 20 minutos."),
        c("observer", "Diseño", "Patrón Observer", 5,
            "Explica tu Observer del proyecto de Drones sin mirar el código: quién es el sujeto, quién observa y cuándo se notifica."),
        c("strategy", "Diseño", "Patrón Strategy", 5,
            "Explica los modos de consumo (Ahorro, Normal, Alto rendimiento) de Drones y por qué Strategy evita un if gigante."),
        c("state", "Diseño", "Patrón State", 5,
            "Dibuja los estados del dron (apagado, en espera, volando, aterrizando), sus transiciones y qué clase decide cada cambio."),
        c("capas", "Arquitectura", "Arquitectura por capas", 6,
            "Dibuja controlador → servicio → repositorio del Catálogo y di qué responsabilidad tiene cada capa."),
        c("hexagonal", "Arquitectura", "Arquitectura hexagonal", 6,
            "Explica con el proyecto de Drones qué es un puerto, un adaptador y un caso de uso, y por qué el dominio no conoce MySQL."),
        c("junit", "Pruebas", "JUnit 5", 6,
            "Escribe tú solo 5 pruebas nuevas para el Catálogo y córrelas con mvn test."),
        c("sql", "Datos", "SQL: JOIN, GROUP BY y subconsultas", 7,
            "Resuelve 10 ejercicios de SQL en HackerRank y vuelve a escribir la consulta del ranking de velocidad de All Ten."),
        c("mysql", "Datos", "MySQL y modelado relacional", 7,
            "Dibuja las tablas del proyecto de Drones (una por subclase), sus llaves y la consulta JOIN que identifica el subtipo."),
        c("spring_web", "Spring Boot", "Spring Boot: controladores REST", 8,
            "Crea desde cero, sin IA, un CRUD REST de una entidad nueva en menos de una hora."),
        c("validation", "Spring Boot", "Validaciones y manejo de errores", 8,
            "Agrega @Valid y un @RestControllerAdvice que responda 400 con mensajes claros cuando llegan datos malos."),
        c("swagger", "Spring Boot", "Swagger / OpenAPI", 8,
            "Muestra la API del Catálogo en /swagger-ui y prueba un endpoint desde ahí."),
        c("jpa", "Spring Boot", "Spring Data JPA y H2", 9,
            "Explica una entidad, su repositorio y una consulta derivada (findBy…); corre el proyecto con H2."),
        c("docker", "Herramientas", "Docker Compose", 9,
            "Levanta MySQL con el compose.yaml del Catálogo y explica cada línea del archivo."),
        c("postman", "Herramientas", "Postman", 9,
            "Arma una colección que pruebe todo el CRUD del Catálogo, incluido un caso de error."),
        c("sonar", "Herramientas", "SonarQube", 9,
            "Corre el análisis y explica 2 problemas que reportó y cómo los corregiste."),
        c("express", "Otros", "TypeScript, Express y Prisma", 9,
            "Explica las rutas y el schema.prisma de tu API de drones y agrégale un endpoint nuevo."),
        c("javafx", "Otros", "JavaFX", 10,
            "Muestra una pantalla de Drones o de Inmuebles y explica cómo el controlador llama a la lógica."),
        c("linux", "Herramientas", "Linux y terminal", 10,
            "Clona, compila, prueba y corre un proyecto usando solo la terminal."),
        c("scrum", "Herramientas", "Jira y Scrum", 10,
            "Cuenta cómo fue un sprint de All Ten: la historia de usuario, tus tareas y la revisión."),
        c("proy_catalogo", "Entrevista", "Contar el Catálogo en 2 minutos", 12,
            "Grábate explicando el problema, tu parte, la arquitectura y lo que aprendiste, en máximo 2 minutos."),
        c("proy_drones", "Entrevista", "Contar Gestión de drones en 2 minutos", 12,
            "Grábate explicando la arquitectura hexagonal y los patrones que implementaste."),
        c("proy_api", "Entrevista", "Contar la API REST de drones en 2 minutos", 12,
            "Grábate mostrando la API en Postman y explicando Prisma."),
        c("proy_allten", "Entrevista", "Contar All Ten en 2 minutos", 12,
            "Grábate explicando tu capa de datos y la consulta del ranking."),
        c("experiencia", "Entrevista", "Tu experiencia con el método STAR", 12,
            "Prepara 3 historias de S4L y MercadoLibre: un caso difícil, un error que corregiste y una mejora de proceso."),
    )

    val NIVELES = listOf("Sin repasar", "Repasando", "Lo explico", "Lo demostré")

    fun nivel(e: Estado, id: String) = e.competencias[id] ?: 0

    fun deSemana(n: Int) = LISTA.filter { it.semana == n }

    /** Porcentaje de habilidades demostradas (nivel 3). */
    fun avance(e: Estado) = LISTA.count { nivel(e, it.id) >= 3 } * 100 / LISTA.size

    /** Texto para los exámenes: qué de la hoja de vida se trabaja esta semana. */
    fun paraPrompt(n: Int): String {
        val semana = deSemana(n)
        if (semana.isEmpty()) return ""
        return " Esta semana prepara estas habilidades de su hoja de vida: " +
            semana.joinToString("; ") { "${it.nombre} (${it.demostrar})" } + "."
    }
}
