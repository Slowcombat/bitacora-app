# Genera assets/ingles.json: ruta de inglés A1–B1 con teoría, quiz y frases para escuchar y repetir.
import json, sys

def q(pregunta, opciones, correcta, explicacion):
    assert len(opciones) == 4 and 0 <= correcta < 4
    return dict(tema="Inglés", pregunta=pregunta, codigo="", opciones=opciones, correcta=correcta, explicacion=explicacion)

def t(titulo, texto):
    return dict(titulo=titulo, texto=texto)

def v(titulo, busqueda):
    return dict(titulo=titulo, busqueda=busqueda)

def f(en, es):
    return dict(en=en, es=es)

def nivel(id, titulo, teoria, videos, quiz, frases):
    return dict(id=id, titulo=titulo, teoria=teoria, videos=videos, quiz=quiz, retos=[], frases=frases)

U = []

U.append(dict(id="e1", titulo="Lo básico", descripcion="Nivel A1: presentarte, el verbo to be, números y horas.", color="#FF8A3D", niveles=[
nivel("e1n1", "Saludar y presentarte", [
    t("Saludos", "Hello / Hi: hola. Good morning: buenos días. Good afternoon: buenas tardes. Good evening: buenas noches (al llegar). Good night: buenas noches (al despedirte). Nice to meet you: mucho gusto."),
    t("Presentarte", "My name is Julian: me llamo Julian. I'm from Colombia: soy de Colombia. I live in Bogotá: vivo en Bogotá. I'm 21 years old: tengo 21 años. En inglés la edad se dice con el verbo ser (I am), no con tener."),
], [v("Saludos y presentaciones en inglés", "saludos y presentaciones en ingles para principiantes"),
    v("Cómo presentarte en inglés", "como presentarse en ingles facil")],
[q("¿Cómo dices \"mucho gusto\"?", ["Nice to meet you", "Good night", "See you", "How old are you"], 0, "Nice to meet you se usa al conocer a alguien."),
 q("Para despedirte de noche dices…", ["Good evening", "Good night", "Good morning", "Hello"], 1, "Good night es para despedirse; good evening, para saludar."),
 q("\"I'm 22 years old\" significa…", ["Tengo 22 años", "Vivo hace 22 años", "Trabajo 22 horas", "Soy de 22"], 0, "La edad se dice con to be: I am ... years old."),
 q("¿Cómo dices \"soy de Colombia\"?", ["I live Colombia", "I'm from Colombia", "I have Colombia", "My Colombia"], 1, "I'm from + país.")],
[f("Hello, my name is Julian.", "Hola, me llamo Julian."), f("Nice to meet you.", "Mucho gusto."),
 f("I'm from Colombia.", "Soy de Colombia."), f("I live in Bogotá.", "Vivo en Bogotá."),
 f("How are you?", "¿Cómo estás?"), f("I'm fine, thank you.", "Estoy bien, gracias.")]),

nivel("e1n2", "El verbo to be", [
    t("Ser y estar en un solo verbo", "I am (soy/estoy) · you are · he is · she is · it is · we are · they are. En conversación se contraen: I'm, you're, he's, she's, it's, we're, they're."),
    t("Negar y preguntar", "Negativo: agrega not → I'm not tired, she isn't here. Pregunta: pon el verbo primero → Are you a student? Is he at home?"),
], [v("Verbo to be explicado fácil", "verbo to be explicado facil español"),
    v("To be en preguntas y negativo", "to be negativo y preguntas ingles")],
[q("Completa: She ___ a developer.", ["am", "is", "are", "be"], 1, "Con he, she e it se usa is."),
 q("¿Cuál es la forma negativa de \"They are ready\"?", ["They not ready", "They aren't ready", "They isn't ready", "They don't ready"], 1, "are + not = aren't."),
 q("¿Cómo preguntas \"¿Eres estudiante?\"?", ["You are student?", "Are you a student?", "Is you a student?", "Do you student?"], 1, "En la pregunta el verbo va primero, y se usa a antes de la profesión."),
 q("\"We're tired\" significa…", ["Estamos cansados", "Somos cansados", "Fuimos cansados", "Estaremos cansados"], 0, "We're = we are.")],
[f("I'm a systems engineering student.", "Soy estudiante de ingeniería de sistemas."), f("She is my supervisor.", "Ella es mi supervisora."),
 f("We are a small team.", "Somos un equipo pequeño."), f("I'm not tired.", "No estoy cansado."),
 f("Are you ready?", "¿Estás listo?"), f("Is it difficult?", "¿Es difícil?")]),

nivel("e1n3", "Números, días y horas", [
    t("Números", "one, two, three, four, five, six, seven, eight, nine, ten · eleven, twelve · twenty, thirty, forty, fifty · one hundred · one thousand. Ojo: thirteen (13) suena parecido a thirty (30); en thirteen se marca el final: thir-TEEN."),
    t("Días y horas", "Monday, Tuesday, Wednesday, Thursday, Friday, Saturday, Sunday. What time is it? → It's eight o'clock (8:00), It's eight thirty (8:30). In the morning: en la mañana; in the afternoon: en la tarde; at night: en la noche."),
], [v("Números en inglés del 1 al 100", "numeros en ingles del 1 al 100 pronunciacion"),
    v("Decir la hora en inglés", "como decir la hora en ingles facil")],
[q("¿Cómo se dice 40?", ["fourteen", "forty", "fourty", "four zero"], 1, "Se escribe forty, sin u."),
 q("\"It's seven thirty\" es…", ["7:30", "7:13", "3:07", "7:03"], 0, "thirty = treinta minutos."),
 q("¿Qué día viene después de Tuesday?", ["Monday", "Thursday", "Wednesday", "Friday"], 2, "Monday, Tuesday, Wednesday…"),
 q("\"I work in the afternoon\" significa…", ["Trabajo en la mañana", "Trabajo en la tarde", "Trabajo de noche", "Trabajo los domingos"], 1, "afternoon = tarde.")],
[f("I work from two to nine.", "Trabajo de dos a nueve."), f("What time is it?", "¿Qué hora es?"),
 f("It's eight o'clock.", "Son las ocho en punto."), f("I study in the morning.", "Estudio en la mañana."),
 f("See you on Monday.", "Nos vemos el lunes."), f("The meeting is at ten thirty.", "La reunión es a las diez y media.")]),

nivel("e1n4", "Pronombres y posesivos", [
    t("Quién hace la acción", "I, you, he, she, it, we, they. It se usa para cosas y animales: It's a good app."),
    t("De quién es", "my (mi), your (tu), his (su, de él), her (su, de ella), its (su, de una cosa), our (nuestro), their (su, de ellos). My laptop, her project, their team."),
], [v("Pronombres y adjetivos posesivos", "adjetivos posesivos ingles my your his her")],
[q("Completa: This is Ana. ___ project is great.", ["His", "Her", "Its", "Their"], 1, "Ana es mujer: her."),
 q("¿Cómo se dice \"nuestro equipo\"?", ["us team", "our team", "we team", "ours team"], 1, "our = nuestro."),
 q("Para hablar de una aplicación usas…", ["he", "she", "it", "they"], 2, "it para cosas."),
 q("\"Their code works\" significa…", ["Su código (de ellos) funciona", "Ellos codifican", "Allí funciona el código", "Tu código funciona"], 0, "their = de ellos.")],
[f("This is my laptop.", "Este es mi portátil."), f("Her code is very clean.", "Su código es muy limpio."),
 f("Our team works remotely.", "Nuestro equipo trabaja a distancia."), f("It's a mobile app.", "Es una aplicación móvil."),
 f("Their office is in Bogotá.", "Su oficina está en Bogotá."), f("What's your name?", "¿Cuál es tu nombre?")]),
]))

U.append(dict(id="e2", titulo="El presente", descripcion="Nivel A1–A2: rutinas, preguntas y lo que pasa ahora.", color="#14A3C7", niveles=[
nivel("e2n1", "Presente simple: rutinas", [
    t("Lo que haces normalmente", "I work, you work, we work, they work. Con he, she e it se agrega -s: he works, she studies, it runs. Se usa para rutinas y hechos: I study every morning."),
    t("Palabras de frecuencia", "always (siempre), usually (normalmente), sometimes (a veces), never (nunca). Van antes del verbo: I usually study at eight."),
], [v("Presente simple en inglés", "presente simple ingles explicado facil")],
[q("Completa: He ___ in a hub.", ["work", "works", "working", "is work"], 1, "Con he se agrega -s."),
 q("¿Dónde va usually? \"I ___ go to the park ___ on Sundays.\"", ["I usually go", "I go usually", "Usually I goes", "I am usually go"], 0, "La palabra de frecuencia va antes del verbo principal."),
 q("\"She never drinks coffee\" significa…", ["Ella siempre toma café", "Ella nunca toma café", "Ella a veces toma café", "Ella tomó café"], 1, "never = nunca."),
 q("¿Cuál está bien?", ["She study English", "She studies English", "She studys English", "She studing English"], 1, "Verbos terminados en consonante + y cambian a -ies.")],
[f("I wake up at seven.", "Me despierto a las siete."), f("I usually study in the morning.", "Normalmente estudio en la mañana."),
 f("She works from home.", "Ella trabaja desde casa."), f("I ride my motorcycle to work.", "Voy en moto al trabajo."),
 f("I never skip breakfast.", "Nunca me salto el desayuno."), f("He writes code every day.", "Él escribe código todos los días.")]),

nivel("e2n2", "Preguntas con do y does", [
    t("Preguntar en presente", "Do you work? Does she study? Con he, she e it se usa does y el verbo vuelve a la forma básica: Does he work? (no works)."),
    t("Negativo", "I don't (do not) like it. She doesn't (does not) use Java. Después de doesn't tampoco va -s."),
], [v("Do y does en preguntas", "do does preguntas ingles explicado")],
[q("Completa: ___ you use Git?", ["Does", "Do", "Are", "Is"], 1, "Con you se usa do."),
 q("¿Cuál es correcta?", ["Does she works here?", "Does she work here?", "Do she work here?", "She does works here?"], 1, "Después de does el verbo va sin -s."),
 q("\"I don't know\" significa…", ["No sé", "Lo sé", "No supe", "No sabré"], 0, "don't = do not."),
 q("Negativo de \"He uses Python\":", ["He doesn't uses Python", "He don't use Python", "He doesn't use Python", "He not use Python"], 2, "doesn't + verbo base.")],
[f("Do you speak English?", "¿Hablas inglés?"), f("A little, I'm learning.", "Un poco, estoy aprendiendo."),
 f("Does the job require English?", "¿El trabajo requiere inglés?"), f("I don't understand.", "No entiendo."),
 f("What do you do?", "¿A qué te dedicas?"), f("Where do you work?", "¿Dónde trabajas?")]),

nivel("e2n3", "Presente continuo", [
    t("Lo que pasa ahora", "to be + verbo con -ing: I'm studying, she's working, they're testing the app. También sirve para algo temporal: I'm learning Spring Boot this month."),
    t("Simple frente a continuo", "I work in a hub (siempre, mi trabajo). I'm working on a new project (ahora, temporal)."),
], [v("Presente continuo en inglés", "presente continuo ingles explicado facil")],
[q("Completa: Right now I ___ a REST API.", ["build", "am building", "builds", "built"], 1, "Right now pide presente continuo."),
 q("\"I'm currently learning SQL\" significa…", ["Actualmente estoy aprendiendo SQL", "Aprendí SQL", "Aprenderé SQL", "Sé SQL"], 0, "currently + presente continuo: algo en curso."),
 q("¿Cuál es correcta?", ["She working now", "She is working now", "She works now is", "She are working"], 1, "Falta el verbo to be: she is working."),
 q("Para tu trabajo de siempre usas…", ["I'm working in a hub", "I work in a hub", "I worked in a hub", "I working in a hub"], 1, "Para lo habitual, presente simple.")],
[f("I'm learning Java and SQL.", "Estoy aprendiendo Java y SQL."), f("I'm working on a personal project.", "Estoy trabajando en un proyecto personal."),
 f("What are you doing?", "¿Qué estás haciendo?"), f("I'm fixing a bug.", "Estoy arreglando un error."),
 f("We're testing the new version.", "Estamos probando la nueva versión."), f("It's raining today.", "Hoy está lloviendo.")]),

nivel("e2n4", "There is y there are", [
    t("Hay", "There is + singular: There is a bug in this line. There are + plural: There are three tests. Pregunta: Is there…? Are there…?"),
    t("Some y any", "some en afirmativo (There are some errors), any en negativo y preguntas (There aren't any errors. Are there any questions?)."),
], [v("There is y there are", "there is there are explicado español")],
[q("Completa: There ___ two problems in the test.", ["is", "are", "be", "has"], 1, "Plural: there are."),
 q("\"Are there any questions?\" significa…", ["¿Hay alguna pregunta?", "¿Dónde están las preguntas?", "Hay preguntas", "No hay preguntas"], 0, "Es una frase típica al final de una reunión."),
 q("¿Cuál es correcta?", ["There is some errors", "There are some errors", "There are any errors", "It have errors"], 1, "Plural afirmativo: there are some."),
 q("Negativo: \"No hay errores\"", ["There aren't any errors", "There isn't some errors", "There no errors are", "Not there errors"], 0, "Negativo plural con any.")],
[f("There is a bug in the login.", "Hay un error en el inicio de sesión."), f("There are three challenges.", "Hay tres retos."),
 f("Are there any questions?", "¿Hay alguna pregunta?"), f("There isn't any coffee.", "No hay café."),
 f("Is there a test for this?", "¿Hay una prueba para esto?"), f("There are some new features.", "Hay algunas funcionalidades nuevas.")]),
]))

U.append(dict(id="e3", titulo="El pasado", descripcion="Nivel A2: contar lo que hiciste, clave para la entrevista.", color="#8E44EC", niveles=[
nivel("e3n1", "Was y were", [
    t("El pasado de to be", "I was, you were, he/she/it was, we were, they were. I was tired. The test was easy. We were a team of three."),
    t("Negar y preguntar", "wasn't, weren't. Was it difficult? Were you nervous?"),
], [v("Was y were en inglés", "was were pasado verbo to be ingles")],
[q("Completa: The interview ___ yesterday.", ["is", "was", "were", "be"], 1, "Singular en pasado: was."),
 q("Completa: We ___ in the same project.", ["was", "were", "are being", "been"], 1, "Con we: were."),
 q("\"Was it difficult?\" significa…", ["¿Fue difícil?", "¿Es difícil?", "¿Será difícil?", "Fue difícil"], 0, "was en pregunta: pasado."),
 q("Negativo de \"I was ready\":", ["I wasn't ready", "I weren't ready", "I didn't ready", "I not was ready"], 0, "was + not = wasn't.")],
[f("The test was hard but interesting.", "La prueba fue difícil pero interesante."), f("I was a customer support agent.", "Fui agente de soporte al cliente."),
 f("We were a team of three.", "Éramos un equipo de tres."), f("It wasn't easy.", "No fue fácil."),
 f("Were you nervous?", "¿Estabas nervioso?"), f("Yes, a little.", "Sí, un poco.")]),

nivel("e3n2", "Pasado simple: verbos regulares", [
    t("Agrega -ed", "work → worked, use → used, study → studied, fix → fixed, implement → implemented. Sirve para acciones terminadas: I worked at MercadoLibre for one year."),
    t("Cómo suena -ed", "Después de t o d suena como \"id\": wanted, needed, tested. En los demás casos casi no se oye: worked (workt), used (yuzd)."),
], [v("Pasado simple verbos regulares", "pasado simple verbos regulares ingles ed pronunciacion")],
[q("Pasado de \"study\":", ["studyed", "studied", "studed", "studing"], 1, "Consonante + y → ied."),
 q("Completa: I ___ the Factory pattern in that project.", ["use", "used", "uses", "using"], 1, "Acción terminada: pasado."),
 q("¿En cuál -ed suena como \"id\"?", ["worked", "tested", "fixed", "called"], 1, "Después de t: tes-tid."),
 q("\"I implemented a REST API\" significa…", ["Implementé una API REST", "Implemento una API REST", "Implementaré una API REST", "Estoy implementando"], 0, "implemented = pasado.")],
[f("I worked in customer support for one year.", "Trabajé en soporte al cliente durante un año."), f("I implemented the Observer pattern.", "Implementé el patrón Observer."),
 f("We used Docker and MySQL.", "Usamos Docker y MySQL."), f("I fixed many bugs.", "Arreglé muchos errores."),
 f("I helped about thirty sellers a day.", "Ayudaba a unos treinta vendedores al día."), f("I tested the API with Postman.", "Probé la API con Postman.")]),

nivel("e3n3", "Verbos irregulares comunes", [
    t("Los que más vas a usar", "do → did, make → made, build → built, write → wrote, go → went, have → had, get → got, learn → learned (o learnt), take → took, find → found, think → thought, begin → began."),
    t("Cómo aprenderlos", "No los memorices en lista: aprende cada uno en una frase tuya, como I built a mobile app. Agrégalos a tu repaso."),
], [v("Verbos irregulares más usados", "verbos irregulares mas usados en ingles pronunciacion")],
[q("Pasado de \"build\":", ["builded", "built", "build", "builted"], 1, "build es irregular: built."),
 q("Pasado de \"write\":", ["writed", "wrote", "written", "writ"], 1, "write → wrote (written es el participio)."),
 q("\"I went to the university\" significa…", ["Voy a la universidad", "Fui a la universidad", "Iré a la universidad", "Estoy en la universidad"], 1, "went = pasado de go."),
 q("Completa: I ___ a lot from that project.", ["learn", "learned", "learning", "learns"], 1, "Pasado: learned.")],
[f("I built a web application with Spring Boot.", "Construí una aplicación web con Spring Boot."), f("I wrote the database queries.", "Escribí las consultas de la base de datos."),
 f("I learned a lot from my team.", "Aprendí mucho de mi equipo."), f("I took a technical test last week.", "Presenté una prueba técnica la semana pasada."),
 f("I found the error in the loop.", "Encontré el error en el ciclo."), f("We made a game for tablets.", "Hicimos un juego para tabletas.")]),

nivel("e3n4", "Preguntas en pasado", [
    t("Did + verbo base", "Did you finish? Did she use Java? En la pregunta y el negativo, did ya marca el pasado: el verbo vuelve a su forma básica (Did you build…?, no Did you built…?)."),
    t("Negativo", "I didn't finish the last challenge. We didn't use frameworks."),
], [v("Did en preguntas y negativo", "did didn't preguntas pasado ingles")],
[q("¿Cuál es correcta?", ["Did you finished?", "Did you finish?", "You did finish?", "Do you finished?"], 1, "Después de did, verbo base."),
 q("Negativo de \"I used Python\":", ["I didn't used Python", "I didn't use Python", "I don't used Python", "I no use Python"], 1, "didn't + verbo base."),
 q("\"What did you learn?\" significa…", ["¿Qué aprendiste?", "¿Qué aprendes?", "¿Qué aprenderás?", "¿Qué estás aprendiendo?"], 0, "did → pasado."),
 q("Completa: ___ they like the project?", ["Did", "Was", "Were", "Do they"], 0, "Pregunta en pasado con un verbo normal: did.")],
[f("What did you do in that project?", "¿Qué hiciste en ese proyecto?"), f("I designed the data access layer.", "Diseñé la capa de acceso a datos."),
 f("Did you work in a team?", "¿Trabajaste en equipo?"), f("Yes, we used Scrum.", "Sí, usamos Scrum."),
 f("I didn't finish the last challenge.", "No terminé el último reto."), f("Why did you choose that pattern?", "¿Por qué elegiste ese patrón?")]),
]))

U.append(dict(id="e4", titulo="Futuro y más", descripcion="Nivel A2–B1: planes, consejos, comparar y experiencia.", color="#2EB67D", niveles=[
nivel("e4n1", "Planes: going to y will", [
    t("going to: planes", "I'm going to apply for an internship. Se usa para lo que ya decidiste."),
    t("will: decisiones y promesas", "I'll send you my CV today. I think it will be difficult. I'll = I will; won't = will not."),
], [v("Going to vs will", "going to vs will diferencia explicada")],
[q("Para un plan decidido: \"Voy a postularme a Pragma\"", ["I will to apply to Pragma", "I'm going to apply to Pragma", "I go apply to Pragma", "I applying to Pragma"], 1, "Plan: be going to + verbo."),
 q("\"I'll send it today\" significa…", ["Lo envié hoy", "Lo enviaré hoy", "Lo envío siempre", "Lo estoy enviando"], 1, "I'll = I will."),
 q("Negativo de will:", ["willn't", "won't", "don't will", "not will"], 1, "will not = won't."),
 q("Completa: I think the test ___ be easy.", ["is going", "will", "going", "does"], 1, "Predicción con I think: will.")],
[f("I'm going to apply for an internship.", "Voy a postularme a una práctica."), f("I'll send you my CV today.", "Te enviaré mi hoja de vida hoy."),
 f("I'm going to graduate at the end of 2027.", "Me voy a graduar a finales de 2027."), f("I won't give up.", "No me voy a rendir."),
 f("What are you going to do next year?", "¿Qué vas a hacer el próximo año?"), f("I'll call you tomorrow.", "Te llamaré mañana.")]),

nivel("e4n2", "Can, could y should", [
    t("Poder y deber", "can: poder o saber (I can use Git). could: podría o pudo (Could you repeat that?). should: debería (You should add tests)."),
    t("Siempre con el verbo base", "Después de can, could y should no va to ni -s: She can code (no She cans to code)."),
], [v("Can could should en inglés", "can could should explicado español")],
[q("\"Could you repeat that, please?\" es…", ["Una orden", "Una petición amable", "Una pregunta sobre el pasado", "Un error"], 1, "could hace la petición más educada."),
 q("¿Cuál es correcta?", ["She can to speak English", "She cans speak English", "She can speak English", "She can speaks English"], 2, "can + verbo base."),
 q("Para dar un consejo usas…", ["can", "should", "will", "did"], 1, "should = debería."),
 q("\"I can't come\" significa…", ["No puedo ir", "Puedo ir", "No pude ir", "No iré nunca"], 0, "can't = no puedo.")],
[f("I can work with Java and SQL.", "Puedo trabajar con Java y SQL."), f("Could you repeat that, please?", "¿Podría repetirlo, por favor?"),
 f("Could you speak a little slower?", "¿Podría hablar un poco más despacio?"), f("You should add more tests.", "Deberías agregar más pruebas."),
 f("Can I ask a question?", "¿Puedo hacer una pregunta?"), f("I can start in January.", "Puedo empezar en enero.")]),

nivel("e4n3", "Comparar", [
    t("Palabras cortas: -er y -est", "fast → faster → the fastest. easy → easier → the easiest. This solution is faster than that one."),
    t("Palabras largas: more y most", "difficult → more difficult → the most difficult. important → more important. Irregulares: good → better → the best; bad → worse → the worst."),
], [v("Comparativos y superlativos", "comparativos y superlativos ingles explicado")],
[q("Comparativo de \"fast\":", ["more fast", "faster", "fastest", "fastly"], 1, "Palabra corta: -er."),
 q("Completa: This test was ___ than the first one.", ["more difficult", "difficulter", "most difficult", "difficult more"], 0, "Palabra larga: more."),
 q("Superlativo de \"good\":", ["the goodest", "the best", "the better", "the most good"], 1, "Irregular: good, better, the best."),
 q("\"Java is more popular than Kotlin in banks\" significa…", ["Java es más popular que Kotlin en los bancos", "Java es el más popular", "Kotlin es más popular", "Java es tan popular como Kotlin"], 0, "more ... than = más ... que.")],
[f("This solution is faster.", "Esta solución es más rápida."), f("The second challenge was more difficult.", "El segundo reto fue más difícil."),
 f("This is the best option.", "Esta es la mejor opción."), f("My English is better than last month.", "Mi inglés está mejor que el mes pasado."),
 f("A hash map is faster than two loops.", "Un mapa hash es más rápido que dos ciclos."), f("It's the most important part.", "Es la parte más importante.")]),

nivel("e4n4", "Presente perfecto: experiencia", [
    t("have / has + participio", "I have worked with Docker (he trabajado con Docker). She has finished. Sirve para experiencia sin decir cuándo: Have you ever used Spring Boot?"),
    t("ever, never, already, yet", "Have you ever…? (¿alguna vez…?). I've never used AWS. I've already sent my CV. I haven't finished yet (todavía no)."),
], [v("Presente perfecto explicado fácil", "presente perfecto ingles explicado facil have has")],
[q("\"Have you ever used Docker?\" significa…", ["¿Alguna vez has usado Docker?", "¿Usaste Docker ayer?", "¿Usarás Docker?", "¿Usas Docker?"], 0, "ever = alguna vez."),
 q("Completa: I ___ never worked with AWS.", ["has", "have", "am", "did"], 1, "Con I: have."),
 q("\"I haven't finished yet\" significa…", ["Ya terminé", "Todavía no he terminado", "Nunca terminé", "Terminaré pronto"], 1, "yet en negativo = todavía."),
 q("Completa: She has ___ three projects.", ["build", "built", "builded", "building"], 1, "Participio de build: built.")],
[f("I have worked with Spring Boot and MySQL.", "He trabajado con Spring Boot y MySQL."), f("Have you ever used AWS?", "¿Alguna vez has usado AWS?"),
 f("No, I haven't, but I'm learning.", "No, no lo he hecho, pero estoy aprendiendo."), f("I've already sent my CV.", "Ya envié mi hoja de vida."),
 f("I haven't finished yet.", "Todavía no he terminado."), f("I've learned a lot this year.", "He aprendido mucho este año.")]),
]))

data = dict(version=1, unidades=U)
# La unidad de inglés técnico (antes u7 en programación) pasa al final de esta ruta.
prog = json.load(open(sys.argv[2], encoding="utf-8"))
u7 = [u for u in prog["unidades"] if u["id"] == "u7"]
if u7:
    u = u7[0]
    u["titulo"] = "Inglés para el trabajo"
    u["descripcion"] = "Nivel B1: vocabulario técnico, errores, entrevista y enunciados de pruebas."
    frases_u7 = {
        "u7n1": [f("I fixed a bug in the login.", "Arreglé un error en el inicio de sesión."), f("I opened a pull request.", "Abrí un pull request."),
                 f("We deploy every Friday.", "Publicamos todos los viernes."), f("The deadline is next week.", "La fecha límite es la próxima semana."),
                 f("I merged my branch.", "Uní mi rama."), f("This feature is ready.", "Esta funcionalidad está lista.")],
        "u7n2": [f("I got a null pointer exception.", "Me salió una excepción de puntero nulo."), f("The index is out of bounds.", "El índice está fuera de rango."),
                 f("There's a syntax error on line ten.", "Hay un error de sintaxis en la línea diez."), f("It cannot find the symbol.", "No encuentra el símbolo."),
                 f("Let me check the logs.", "Déjame revisar los registros."), f("I'll debug it.", "Lo voy a depurar.")],
        "u7n3": [f("Hi, my name is Julian.", "Hola, me llamo Julian."), f("I'm a systems engineering student in my last year.", "Soy estudiante de ingeniería de sistemas en mi último año."),
                 f("I have built backend projects with Java, Spring Boot and MySQL.", "He construido proyectos backend con Java, Spring Boot y MySQL."),
                 f("I'm looking for my first role as a developer.", "Busco mi primer trabajo como desarrollador."),
                 f("Let me think for a moment.", "Déjeme pensarlo un momento."), f("Could you repeat that, please?", "¿Podría repetirlo, por favor?")],
        "u7n4": [f("Return the longest word.", "Devuelve la palabra más larga."), f("Ignore punctuation.", "Ignora la puntuación."),
                 f("The input will never be empty.", "La entrada nunca estará vacía."), f("Separate them with a colon.", "Sepáralos con dos puntos."),
                 f("Return true if it's a palindrome.", "Devuelve true si es un palíndromo."), f("Assume the number is positive.", "Supón que el número es positivo.")],
    }
    for n in u["niveles"]:
        n["frases"] = frases_u7.get(n["id"], [])
    data["unidades"].append(u)
    prog["unidades"] = [x for x in prog["unidades"] if x["id"] != "u7"]
    json.dump(prog, open(sys.argv[2], "w", encoding="utf-8"), ensure_ascii=False, indent=1)

json.dump(data, open(sys.argv[1], "w", encoding="utf-8"), ensure_ascii=False, indent=1)
print(len(data["unidades"]), "unidades,", sum(len(u["niveles"]) for u in data["unidades"]), "niveles,",
      sum(len(n["frases"]) for u in data["unidades"] for n in u["niveles"]), "frases")
