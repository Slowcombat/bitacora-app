# Bitácora

App de Android para seguir mi ruta de 12 semanas (del 14 de diciembre de 2026 a marzo de 2027) hacia una prueba técnica de practicante o desarrollador junior backend, enfocada en poder demostrar todo lo que dice mi hoja de vida y empezando desde cero con diagramas de flujo y PSeInt: agenda del día, horario editable, novedades que rearman el día (turno distinto, día libre, prueba técnica o imprevisto), seguimiento de postulaciones, alarmas, recordatorios de cada bloque, registro de sueño, mini exámenes generados con IA y una pestaña de ejercicio con rutinas para mancuernas en casa, trote por intervalos y parque, cada ejercicio con su video de técnica.

## Cómo se compila

Cada vez que se sube un cambio a `main`, GitHub Actions compila el APK firmado y lo publica en la rama `builds` (`bitacora.apk`), junto con el registro de la compilación (`build.log`).

## Tecnologías

- Kotlin y Jetpack Compose (Material 3)
- AlarmManager para alarmas y recordatorios exactos
- kotlinx.serialization para guardar los datos en un archivo JSON local
- API de Messages de Anthropic para los exámenes y la calificación de ejercicios
