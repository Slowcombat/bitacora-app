# Genera app/src/main/assets/niveles.json: unidades, niveles, teoría, videos, quiz y retos de código.
import json, sys

def q(pregunta, opciones, correcta, explicacion, codigo="", tema=""):
    assert len(opciones) == 4 and 0 <= correcta < 4
    return dict(tema=tema, pregunta=pregunta, codigo=codigo, opciones=opciones, correcta=correcta, explicacion=explicacion)

def t(titulo, texto, js="", java="", python=""):
    b = dict(titulo=titulo, texto=texto)
    if js or java or python:
        b["codigo"] = dict(js=js, java=java, python=python)
    return b

def v(titulo, busqueda):
    return dict(titulo=titulo, busqueda=busqueda)

def reto(id, titulo, enunciado, funcion, params, retorno, tests, pista, sol_js, sol_java, sol_py, explicacion, coderbyte=""):
    """params: [(nombre, tipo)], tipos: int, long, String, boolean, int[]"""
    return dict(id=id, titulo=titulo, enunciado=enunciado, funcion=funcion,
                params=[dict(nombre=n, tipo=ty) for n, ty in params], retorno=retorno,
                tests=[dict(args=a, esperado=e) for a, e in tests],
                pista=pista, soluciones=dict(js=sol_js, java=sol_java, python=sol_py),
                explicacion=explicacion, coderbyte=coderbyte)

def nivel(id, titulo, teoria, videos, quiz, retos=()):
    return dict(id=id, titulo=titulo, teoria=teoria, videos=videos, quiz=quiz, retos=list(retos))

U = []

# ─────────────── Unidad 1 ───────────────
U.append(dict(id="u1", titulo="Bases de la lógica", descripcion="Variables, condicionales, ciclos y funciones: lo que usa cualquier prueba técnica.", color="#4F7CFF", niveles=[
nivel("u1n1", "Variables y operaciones", [
    t("Qué es una variable", "Una variable es una caja con nombre donde guardas un valor para usarlo después. En PSeInt escribías x <- 5; en los lenguajes reales se escribe con = y, según el lenguaje, se declara el tipo."),
    t("La misma idea en tres lenguajes", "JavaScript usa let o const, Java exige el tipo (int, double, String, boolean) y Python no pide declarar nada.",
      js="let edad = 20;\nconst nombre = \"Julian\";\nlet total = edad * 2 + 1; // 41",
      java="int edad = 20;\nString nombre = \"Julian\";\nint total = edad * 2 + 1; // 41",
      python="edad = 20\nnombre = \"Julian\"\ntotal = edad * 2 + 1  # 41"),
    t("El operador de residuo", "El MOD de PSeInt se escribe % en los tres lenguajes. n % 2 da 0 si n es par y 1 si es impar. Es de los operadores más usados en pruebas técnicas: pares, múltiplos, dígitos y horas.",
      js="console.log(17 % 5);  // 2\nconsole.log(10 % 2);  // 0 → par",
      java="System.out.println(17 % 5);  // 2\nSystem.out.println(10 % 2);  // 0 → par",
      python="print(17 % 5)  # 2\nprint(10 % 2)  # 0 → par"),
    t("División entera", "Cuidado: en Java, 7 / 2 da 3 porque los dos son int. En JavaScript da 3.5, y para quedarte con la parte entera usas Math.floor(7 / 2). En Python, 7 / 2 da 3.5 y 7 // 2 da 3."),
], [v("Variables y tipos de datos en JavaScript", "variables javascript desde cero español"),
    v("Variables en Java (Programación ATS)", "Programación ATS java variables tipos de datos"),
    v("Variables en Python (MoureDev)", "MoureDev python desde cero variables")],
[q("¿Cuánto vale total?", ["22", "13", "26", "10"], 0, "Primero se multiplica: 4 × 5 = 20, y luego se suma 2.", codigo="let total = 2 + 4 * 5;"),
 q("¿Qué da 25 % 7 ?", ["3", "4", "18", "3,57"], 1, "25 = 7 × 3 + 4. El residuo es 4."),
 q("En Java, ¿qué imprime System.out.println(9 / 2); ?", ["4.5", "4", "5", "Error"], 1, "Entre dos int la división es entera: se descarta el ,5.")],
[reto("es_par", "¿Es par?", "Escribe una función que reciba un número entero n y devuelva true si es par o false si es impar.", "esPar",
      [("n", "int")], "boolean",
      [([4], True), ([7], False), ([0], True), ([-3], False), ([100], True)],
      "Usa el residuo: n % 2 == 0 significa par.",
      "function esPar(n) {\n  return n % 2 === 0;\n}",
      "public static boolean esPar(int n) {\n    return n % 2 == 0;\n}",
      "def esPar(n):\n    return n % 2 == 0",
      "Un número es par cuando al dividirlo entre 2 el residuo es 0. La comparación n % 2 === 0 ya es true o false, así que se devuelve directamente, sin if.")]),

nivel("u1n2", "Condicionales", [
    t("Tomar decisiones", "Un condicional ejecuta un bloque solo si una condición es verdadera. Es el Si…Entonces de PSeInt.",
      js="if (nota >= 3) {\n  console.log(\"Aprobó\");\n} else {\n  console.log(\"Reprobó\");\n}",
      java="if (nota >= 3) {\n    System.out.println(\"Aprobó\");\n} else {\n    System.out.println(\"Reprobó\");\n}",
      python="if nota >= 3:\n    print(\"Aprobó\")\nelse:\n    print(\"Reprobó\")"),
    t("Comparar y combinar", "Compara con == (en JavaScript usa === para que no convierta tipos), !=, <, >, <=, >=. Combina condiciones con && (y) y || (o) en JavaScript y Java; en Python se escriben and y or."),
    t("Varias opciones", "Para más de dos caminos encadena else if (en Python elif). El orden importa: la primera condición verdadera gana."),
], [v("Condicionales if else en JavaScript", "if else javascript explicado español"),
    v("Condicionales en Java", "Programación ATS java condicionales if else"),
    v("Condicionales en Python", "condicionales if elif else python español")],
[q("Si edad vale 17, ¿qué se muestra?", ["Mayor", "Menor", "Nada", "Error"], 1, "17 >= 18 es falso, así que entra al else.", codigo="if (edad >= 18) { console.log(\"Mayor\"); } else { console.log(\"Menor\"); }"),
 q("¿Cuándo es verdadera la condición a > 0 && b > 0 ?", ["Cuando alguno es positivo", "Cuando los dos son positivos", "Cuando los dos son negativos", "Siempre"], 1, "&& exige que las dos partes sean verdaderas."),
 q("En JavaScript, ¿qué devuelve 5 === \"5\" ?", ["true", "false", "Error", "undefined"], 1, "=== compara valor y tipo: número y texto no son iguales. Con == daría true porque convierte el texto.")],
[reto("mayor_tres", "El mayor de tres", "Recibe tres números enteros a, b y c, y devuelve el mayor.", "mayorDeTres",
      [("a", "int"), ("b", "int"), ("c", "int")], "int",
      [([3, 9, 5], 9), ([10, 2, 7], 10), ([-1, -8, -3], -1), ([4, 4, 2], 4), ([1, 2, 3], 3)],
      "Guarda a como el mayor y compáralo con b y luego con c.",
      "function mayorDeTres(a, b, c) {\n  let mayor = a;\n  if (b > mayor) mayor = b;\n  if (c > mayor) mayor = c;\n  return mayor;\n}",
      "public static int mayorDeTres(int a, int b, int c) {\n    int mayor = a;\n    if (b > mayor) mayor = b;\n    if (c > mayor) mayor = c;\n    return mayor;\n}",
      "def mayorDeTres(a, b, c):\n    mayor = a\n    if b > mayor:\n        mayor = b\n    if c > mayor:\n        mayor = c\n    return mayor",
      "Suponer que el primero es el mayor y corregir cuando aparece uno más grande es el mismo patrón que usarás con arreglos enteros. En la práctica también existe Math.max(a, Math.max(b, c)) o max(a, b, c) en Python.")]),

nivel("u1n3", "Ciclos", [
    t("Repetir con for", "El ciclo for repite un bloque una cantidad conocida de veces. Tiene tres partes: inicio, condición y paso. Es el Para de PSeInt.",
      js="for (let i = 1; i <= 5; i++) {\n  console.log(i); // 1 2 3 4 5\n}",
      java="for (int i = 1; i <= 5; i++) {\n    System.out.println(i);\n}",
      python="for i in range(1, 6):  # el 6 no entra\n    print(i)"),
    t("Repetir con while", "while repite mientras la condición sea verdadera. Úsalo cuando no sabes cuántas vueltas habrá. Asegúrate de que algo cambie adentro o tendrás un ciclo infinito."),
    t("Acumuladores", "Para sumar valores dentro de un ciclo, crea una variable en 0 antes del ciclo y súmale en cada vuelta. Para contar, súmale 1 cuando se cumpla la condición."),
], [v("Ciclos for y while en JavaScript", "ciclos for while javascript español principiantes"),
    v("Ciclos en Java", "Programación ATS java ciclo for while"),
    v("Ciclos en Python", "bucles for while python español range")],
[q("¿Cuántas veces se ejecuta el cuerpo?", ["5", "4", "6", "3"], 1, "i toma 0, 1, 2 y 3. Con i < 4 el 4 no entra.", codigo="for (let i = 0; i < 4; i++) { ... }"),
 q("En Python, ¿qué números da range(2, 8, 2) ?", ["2 4 6 8", "2 4 6", "2 8", "4 6 8"], 1, "Empieza en 2, salta de 2 en 2 y el 8 no se incluye."),
 q("¿Qué valor tiene s al final?", ["10", "6", "4", "0"], 1, "Suma 1 + 2 + 3 = 6. El 4 no entra porque i < 4.", codigo="let s = 0;\nfor (let i = 1; i < 4; i++) s += i;")],
[reto("suma_hasta", "Suma del 1 hasta n", "Recibe un entero n (1 a 1000) y devuelve la suma 1 + 2 + … + n. En Coderbyte se llama SimpleAdding.", "sumaHasta",
      [("n", "int")], "int",
      [([4], 10), ([1], 1), ([12], 78), ([140], 9870), ([1000], 500500)],
      "Crea suma = 0 y recorre de 1 hasta n sumando i.",
      "function sumaHasta(n) {\n  let suma = 0;\n  for (let i = 1; i <= n; i++) {\n    suma += i;\n  }\n  return suma;\n}",
      "public static int sumaHasta(int n) {\n    int suma = 0;\n    for (int i = 1; i <= n; i++) {\n        suma += i;\n    }\n    return suma;\n}",
      "def sumaHasta(n):\n    suma = 0\n    for i in range(1, n + 1):\n        suma += i\n    return suma",
      "Es un acumulador clásico. Dato para la entrevista: existe la fórmula n * (n + 1) / 2, que da el resultado sin ciclo. Si la mencionas, muestras que conoces la complejidad O(1) frente a O(n).",
      coderbyte="SimpleAdding")]),

nivel("u1n4", "Funciones y return", [
    t("Para qué sirve una función", "Una función recibe datos (parámetros), hace un trabajo y devuelve un resultado con return. En las pruebas tipo Coderbyte siempre te dan una función vacía y tú la completas."),
    t("Escribir una función", "Mira la diferencia: Java pide el tipo de cada parámetro y del resultado; JavaScript y Python no.",
      js="function cuadrado(x) {\n  return x * x;\n}\nconsole.log(cuadrado(4)); // 16",
      java="public static int cuadrado(int x) {\n    return x * x;\n}\n// cuadrado(4) → 16",
      python="def cuadrado(x):\n    return x * x\n\nprint(cuadrado(4))  # 16"),
    t("return termina la función", "Cuando se ejecuta return, la función se acaba ahí mismo. Por eso puedes salir antes cuando ya sabes la respuesta (por ejemplo, al encontrar un divisor)."),
    t("Imprimir no es devolver", "console.log o print solo muestran en pantalla. La prueba revisa lo que devuelves con return, así que no olvides devolver el resultado."),
], [v("Funciones en JavaScript", "funciones javascript return parametros español"),
    v("Métodos en Java", "Programación ATS java métodos parámetros return"),
    v("Funciones en Python", "funciones python def return español")],
[q("¿Qué imprime este código?", ["3", "6", "9", "undefined"], 2, "f(3) devuelve 3 + 3 = 6 y luego se le suma 3.", codigo="function f(x) { return x + x; }\nconsole.log(f(3) + 3);"),
 q("¿Qué pasa con las líneas que hay después de un return?", ["Se ejecutan al final", "No se ejecutan", "Dan error de compilación siempre", "Se ejecutan dos veces"], 1, "return termina la función en ese punto."),
 q("Una función de JavaScript sin return devuelve…", ["0", "null", "undefined", "\"\""], 2, "Si no hay return, JavaScript devuelve undefined. En Python sería None.")],
[reto("fizzbuzz", "FizzBuzz", "Recibe un entero n. Devuelve \"FizzBuzz\" si es múltiplo de 3 y de 5, \"Fizz\" si solo es múltiplo de 3, \"Buzz\" si solo es múltiplo de 5, y si no, el número como texto. Es la pregunta de entrevista más famosa.", "fizzBuzz",
      [("n", "int")], "String",
      [([15], "FizzBuzz"), ([9], "Fizz"), ([10], "Buzz"), ([7], "7"), ([30], "FizzBuzz"), ([1], "1")],
      "Revisa primero el caso de 15 (múltiplo de 3 y de 5); si lo dejas de último, nunca llega.",
      "function fizzBuzz(n) {\n  if (n % 15 === 0) return \"FizzBuzz\";\n  if (n % 3 === 0) return \"Fizz\";\n  if (n % 5 === 0) return \"Buzz\";\n  return String(n);\n}",
      "public static String fizzBuzz(int n) {\n    if (n % 15 == 0) return \"FizzBuzz\";\n    if (n % 3 == 0) return \"Fizz\";\n    if (n % 5 == 0) return \"Buzz\";\n    return String.valueOf(n);\n}",
      "def fizzBuzz(n):\n    if n % 15 == 0:\n        return \"FizzBuzz\"\n    if n % 3 == 0:\n        return \"Fizz\"\n    if n % 5 == 0:\n        return \"Buzz\"\n    return str(n)",
      "El orden de los if es la clave: el caso más específico (múltiplo de 15) va primero. Cada return termina la función, así que no hace falta else.")]),
]))

# ─────────────── Unidad 2: cadenas (lo que más sale en Coderbyte) ───────────────
U.append(dict(id="u2", titulo="Cadenas de texto", descripcion="El tema que más sale en Coderbyte: recorrer, limpiar, transformar y comprimir texto.", color="#2EB67D", niveles=[
nivel("u2n1", "Recorrer una cadena", [
    t("Una cadena es una lista de caracteres", "Cada carácter tiene una posición (índice) que empieza en 0. \"hola\" tiene longitud 4: h está en 0 y a en 3."),
    t("Acceder y recorrer", "Así obtienes la longitud, un carácter y recorres la cadena completa.",
      js="const s = \"hola\";\nconsole.log(s.length); // 4\nconsole.log(s[0]);     // h\nfor (const c of s) console.log(c);",
      java="String s = \"hola\";\nSystem.out.println(s.length());  // 4\nSystem.out.println(s.charAt(0)); // h\nfor (char c : s.toCharArray()) System.out.println(c);",
      python="s = \"hola\"\nprint(len(s))  # 4\nprint(s[0])    # h\nfor c in s:\n    print(c)"),
    t("Las cadenas no se modifican", "No puedes cambiar un carácter en su lugar. Se construye una cadena nueva: concatenas con + (en Java, para muchas uniones, StringBuilder es más rápido)."),
    t("Invertir una cadena", "Opción manual: recorrer desde el final hasta el inicio. Opción corta: en JavaScript s.split(\"\").reverse().join(\"\"), en Java new StringBuilder(s).reverse().toString() y en Python s[::-1]."),
], [v("Strings en JavaScript", "métodos de strings javascript español split join"),
    v("La clase String en Java", "Programación ATS java String charAt length"),
    v("Strings en Python", "strings python slicing español")],
[q("¿Qué imprime?", ["o", "l", "a", "h"], 2, "Los índices empiezan en 0: h=0, o=1, l=2, a=3.", codigo="const s = \"hola\";\nconsole.log(s[3]);"),
 q("En Python, ¿qué da \"abcdef\"[1:4] ?", ["\"abcd\"", "\"bcd\"", "\"bcde\"", "\"cde\""], 1, "Toma desde el índice 1 hasta antes del 4: b, c, d."),
 q("¿Qué método da la longitud de un String en Java?", ["s.length", "s.length()", "s.size()", "len(s)"], 1, "En Java es un método: length(). En JavaScript es una propiedad sin paréntesis.")],
[reto("invertir", "Invertir una cadena", "Recibe una cadena y devuélvela al revés. En Coderbyte se llama FirstReverse: \"coderbyte\" → \"etybredoc\".", "invertir",
      [("str", "String")], "String",
      [(["coderbyte"], "etybredoc"), (["I Love Code"], "edoC evoL I"), (["a"], "a"), (["hola mundo"], "odnum aloh")],
      "Recorre desde el último índice (longitud - 1) hasta el 0 y ve sumando cada carácter.",
      "function invertir(str) {\n  let res = \"\";\n  for (let i = str.length - 1; i >= 0; i--) {\n    res += str[i];\n  }\n  return res;\n}",
      "public static String invertir(String str) {\n    StringBuilder res = new StringBuilder();\n    for (int i = str.length() - 1; i >= 0; i--) {\n        res.append(str.charAt(i));\n    }\n    return res.toString();\n}",
      "def invertir(str):\n    return str[::-1]",
      "El ciclo va desde el final hacia atrás. En una prueba puedes usar la versión corta (split/reverse/join), pero saber hacerlo a mano demuestra que entiendes índices.",
      coderbyte="FirstReverse")]),

nivel("u2n2", "Palabras: la más larga", [
    t("Partir en palabras", "split separa una cadena en una lista usando un separador. \"Me gustan los perros\".split(\" \") da [\"Me\", \"gustan\", \"los\", \"perros\"]. En Python es s.split()."),
    t("Limpiar la puntuación", "Muchos retos dicen \"ignora la puntuación\". Lo más rápido es quitar todo lo que no sea letra, número o espacio con una expresión regular.",
      js="const limpio = \"fun&!! time\".replace(/[^a-zA-Z0-9 ]/g, \"\");\n// \"fun time\"",
      java="String limpio = \"fun&!! time\".replaceAll(\"[^a-zA-Z0-9 ]\", \"\");",
      python="import re\nlimpio = re.sub(r\"[^a-zA-Z0-9 ]\", \"\", \"fun&!! time\")"),
    t("Quedarse con la más larga", "Recorre las palabras guardando la más larga hasta ahora. Usa > y no >= para que, si hay empate, gane la primera, como pide el enunciado."),
], [v("Expresiones regulares en JavaScript", "expresiones regulares javascript replace español"),
    v("split en Java", "java split string palabras español"),
    v("split en Python", "python split palabras listas español")],
[q("¿Qué devuelve \"a b  c\".split(\" \").length en JavaScript?", ["3", "4", "2", "5"], 1, "Hay dos espacios seguidos entre b y c, así que aparece una cadena vacía: [\"a\", \"b\", \"\", \"c\"]."),
 q("Para que gane la primera palabra en caso de empate, al comparar longitudes usas…", [">", ">=", "==", "<"], 0, "Con > solo cambias cuando la nueva es estrictamente más larga."),
 q("¿Qué hace /[^a-zA-Z0-9 ]/g ?", ["Busca solo letras", "Busca todo lo que NO sea letra, número o espacio", "Busca espacios", "Busca números"], 1, "El ^ dentro de los corchetes significa \"cualquier cosa menos\". La g aplica a todas las coincidencias.")],
[reto("palabra_larga", "La palabra más larga (Pragma)", "Recibe una frase y devuelve la palabra más larga. Si hay empate, devuelve la primera. Ignora la puntuación. Las palabras pueden tener números. Es el reto LongestWord de tu prueba.", "palabraMasLarga",
      [("sen", "String")], "String",
      [(["fun&!! time"], "time"), (["I love dogs"], "love"), (["Hola mundo123 567"], "mundo123"), (["a confusing /:sentence:/[ this is not!!!!!!!~"], "confusing"), (["a bb cc"], "bb")],
      "1) Limpia la frase con una expresión regular. 2) Pártela con split. 3) Recorre guardando la más larga con >.",
      "function palabraMasLarga(sen) {\n  const palabras = sen.replace(/[^a-zA-Z0-9 ]/g, \"\").split(\" \");\n  let mayor = \"\";\n  for (const p of palabras) {\n    if (p.length > mayor.length) mayor = p;\n  }\n  return mayor;\n}",
      "public static String palabraMasLarga(String sen) {\n    String[] palabras = sen.replaceAll(\"[^a-zA-Z0-9 ]\", \"\").split(\" \");\n    String mayor = \"\";\n    for (String p : palabras) {\n        if (p.length() > mayor.length()) mayor = p;\n    }\n    return mayor;\n}",
      "import re\n\ndef palabraMasLarga(sen):\n    palabras = re.sub(r\"[^a-zA-Z0-9 ]\", \"\", sen).split()\n    mayor = \"\"\n    for p in palabras:\n        if len(p) > len(mayor):\n            mayor = p\n    return mayor",
      "Tres pasos que se repiten en muchos retos: limpiar, partir y recorrer. Ojo con \"fun&!!\": al quitar & y ! queda \"fun\" (3 letras), y \"time\" (4) gana.",
      coderbyte="LongestWord")]),

nivel("u2n3", "Transformar letras", [
    t("Cada letra es un número", "Las computadoras guardan cada carácter como un código (ASCII/Unicode). La a es 97, la b 98… la z 122. La A mayúscula es 65. Sumar 1 al código da la letra siguiente.",
      js="\"a\".charCodeAt(0);          // 97\nString.fromCharCode(98);   // \"b\"",
      java="int codigo = 'a';         // 97\nchar sig = (char) ('a' + 1); // 'b'",
      python="ord(\"a\")   # 97\nchr(98)    # \"b\""),
    t("El caso de la z", "La letra que sigue a la z es la a. Ese caso hay que tratarlo aparte, porque el código siguiente (123) no es una letra."),
    t("Mayúsculas", "toUpperCase() en JavaScript y Java, upper() en Python. Para saber si un carácter es vocal: \"aeiou\".includes(c) en JavaScript, \"aeiou\".indexOf(c) >= 0 en Java, c in \"aeiou\" en Python."),
], [v("charCodeAt y fromCharCode", "charCodeAt fromCharCode javascript español"),
    v("char y ASCII en Java", "java char ascii sumar letras español"),
    v("ord y chr en Python", "python ord chr ascii español")],
[q("Si \"a\" es 97, ¿qué letra es el código 100?", ["c", "d", "e", "b"], 1, "97=a, 98=b, 99=c, 100=d."),
 q("¿Qué letra sigue a la z en el reto LetterChanges?", ["{", "a", "z", "A"], 1, "Se vuelve al inicio del alfabeto."),
 q("¿Qué imprime?", ["hola", "HOLA", "Hola", "Error"], 1, "toUpperCase convierte todo a mayúsculas.", codigo="console.log(\"hola\".toUpperCase());")],
[reto("letter_changes", "Cambio de letras (Pragma)", "Reemplaza cada letra por la siguiente del alfabeto (c→d, z→a). Después convierte en mayúscula cada vocal de la nueva cadena (a, e, i, o, u). Lo que no sea letra queda igual. Es el reto LetterChanges de tu prueba.", "cambioDeLetras",
      [("str", "String")], "String",
      [(["hello*3"], "Ifmmp*3"), (["fun times!"], "gvO Ujnft!"), (["zoo"], "App"), (["abc"], "bcd"), (["coderbyte"], "dpEfsczUf")],
      "Primero haz solo el corrimiento y pruébalo. Cuando funcione, recorre otra vez y pasa a mayúscula las vocales.",
      "function cambioDeLetras(str) {\n  let res = \"\";\n  for (const c of str) {\n    let n = c;\n    if (c >= \"a\" && c <= \"z\") n = c === \"z\" ? \"a\" : String.fromCharCode(c.charCodeAt(0) + 1);\n    else if (c >= \"A\" && c <= \"Z\") n = c === \"Z\" ? \"A\" : String.fromCharCode(c.charCodeAt(0) + 1);\n    if (\"aeiou\".includes(n)) n = n.toUpperCase();\n    res += n;\n  }\n  return res;\n}",
      "public static String cambioDeLetras(String str) {\n    StringBuilder res = new StringBuilder();\n    for (char c : str.toCharArray()) {\n        char n = c;\n        if (c >= 'a' && c <= 'z') n = (c == 'z') ? 'a' : (char) (c + 1);\n        else if (c >= 'A' && c <= 'Z') n = (c == 'Z') ? 'A' : (char) (c + 1);\n        if (\"aeiou\".indexOf(n) >= 0) n = Character.toUpperCase(n);\n        res.append(n);\n    }\n    return res.toString();\n}",
      "def cambioDeLetras(str):\n    res = \"\"\n    for c in str:\n        n = c\n        if \"a\" <= c <= \"z\":\n            n = \"a\" if c == \"z\" else chr(ord(c) + 1)\n        elif \"A\" <= c <= \"Z\":\n            n = \"A\" if c == \"Z\" else chr(ord(c) + 1)\n        if n in \"aeiou\":\n            n = n.upper()\n        res += n\n    return res",
      "Se recorre una sola vez: para cada carácter se calcula la letra siguiente y, si resulta vocal, se pasa a mayúscula. Los caracteres que no son letras (*, 3, espacios, !) se copian tal cual. El caso z→a se trata con un if aparte.",
      coderbyte="LetterChanges")]),

nivel("u2n4", "Palíndromos", [
    t("Qué es un palíndromo", "Una palabra o frase que se lee igual de izquierda a derecha que al revés: \"oso\", \"reconocer\", \"Anita lava la tina\"."),
    t("Normalizar antes de comparar", "Las frases traen mayúsculas, espacios y signos que no cuentan. Primero pasas todo a minúsculas y quitas lo que no sea letra o número; después comparas la cadena con su versión invertida.",
      js="const limpio = str.toLowerCase().replace(/[^a-z0-9]/g, \"\");\nreturn limpio === limpio.split(\"\").reverse().join(\"\");",
      java="String limpio = str.toLowerCase().replaceAll(\"[^a-z0-9]\", \"\");\nreturn limpio.equals(new StringBuilder(limpio).reverse().toString());",
      python="import re\nlimpio = re.sub(r\"[^a-z0-9]\", \"\", str.lower())\nreturn limpio == limpio[::-1]"),
    t("Dos punteros", "Otra forma, muy apreciada en entrevistas: un índice al inicio y otro al final, que avanzan hacia el centro comparando. Si alguna pareja es distinta, no es palíndromo."),
    t("Strings en Java se comparan con equals", "En Java, == compara si son el mismo objeto, no el contenido. Para comparar texto usa a.equals(b)."),
], [v("Palíndromo en JavaScript", "palindromo javascript ejercicio español"),
    v("Palíndromo en Java", "palindromo java ejercicio StringBuilder reverse"),
    v("Palíndromo en Python", "palindromo python ejercicio español")],
[q("Después de normalizar \"Noel - sees Leon\", ¿qué cadena queda?", ["noelseesleon", "Noel-seesLeon", "noel sees leon", "noelsees"], 0, "Minúsculas y sin espacios ni guiones."),
 q("En Java, ¿cómo comparas si dos String tienen el mismo texto?", ["a == b", "a.equals(b)", "a = b", "a.compare(b)"], 1, "equals compara el contenido; == compara referencias."),
 q("Con dos punteros en \"radar\", ¿qué se compara primero?", ["r con r", "a con a", "d con d", "r con a"], 0, "El primer carácter con el último.")],
[reto("palindromo_dos", "Palíndromo con signos (Pragma)", "Devuelve true si la cadena es un palíndromo y false si no. Los signos de puntuación, espacios y mayúsculas no cuentan. Es PalindromeTwo de tu prueba.", "esPalindromo",
      [("str", "String")], "boolean",
      [(["Noel - sees Leon"], True), (["A war at Tarawa!"], True), (["Anne, I vote more cars race Rome-to-Vienna"], True), (["hello"], False), (["No, no!"], False), (["Ana"], True)],
      "Pasa a minúsculas, quita lo que no sea a-z o 0-9 y compara con la cadena invertida.",
      "function esPalindromo(str) {\n  const limpio = str.toLowerCase().replace(/[^a-z0-9]/g, \"\");\n  return limpio === limpio.split(\"\").reverse().join(\"\");\n}",
      "public static boolean esPalindromo(String str) {\n    String limpio = str.toLowerCase().replaceAll(\"[^a-z0-9]\", \"\");\n    return limpio.equals(new StringBuilder(limpio).reverse().toString());\n}",
      "import re\n\ndef esPalindromo(str):\n    limpio = re.sub(r\"[^a-z0-9]\", \"\", str.lower())\n    return limpio == limpio[::-1]",
      "Normalizar primero y comparar después es la idea que resuelve casi todos los retos de palíndromos. Cuidado: \"No, no!\" queda \"nono\", que al revés es \"onon\": no es palíndromo.",
      coderbyte="PalindromeTwo")]),

nivel("u2n5", "Contar y comprimir", [
    t("Comparar con el anterior", "Muchos retos piden agrupar caracteres iguales que están seguidos. La técnica es recorrer la cadena y comparar cada carácter con el anterior: si es igual, sumas al contador; si cambia, guardas el grupo y reinicias."),
    t("No olvides el último grupo", "Cuando el ciclo termina, el último grupo todavía no se ha guardado. Es el error más común en este tipo de retos: agrega el grupo final después del ciclo."),
    t("La idea en código", "Esqueleto de Run-length encoding: contador y carácter actual.",
      js="let res = \"\", cuenta = 1;\nfor (let i = 1; i <= str.length; i++) {\n  if (str[i] === str[i - 1]) cuenta++;\n  else { res += cuenta + str[i - 1]; cuenta = 1; }\n}",
      java="StringBuilder res = new StringBuilder();\nint cuenta = 1;\nfor (int i = 1; i <= str.length(); i++) {\n    if (i < str.length() && str.charAt(i) == str.charAt(i - 1)) cuenta++;\n    else { res.append(cuenta).append(str.charAt(i - 1)); cuenta = 1; }\n}",
      python="res, cuenta = \"\", 1\nfor i in range(1, len(str) + 1):\n    if i < len(str) and str[i] == str[i - 1]:\n        cuenta += 1\n    else:\n        res += f\"{cuenta}{str[i - 1]}\"\n        cuenta = 1"),
], [v("Run-length encoding explicado", "run length encoding algoritmo explicado español"),
    v("Contar caracteres con un ciclo", "contar caracteres repetidos string javascript"),
    v("Ejercicios de strings para entrevistas", "ejercicios strings entrevista técnica programación español")],
[q("¿Qué da comprimir \"aaab\"?", ["3a1b", "a3b1", "3ab", "4ab"], 0, "Tres a seguidas y una b: primero el número y luego la letra."),
 q("En el esqueleto, ¿por qué el ciclo llega hasta i <= longitud?", ["Para dar una vuelta extra que guarde el último grupo", "Por error", "Para contar el espacio", "Para invertir la cadena"], 0, "En la última vuelta str[i] no existe, es distinto del anterior y se guarda el grupo final."),
 q("¿Qué da comprimir \"abab\"?", ["2a2b", "1a1b1a1b", "4ab", "ab2"], 1, "Solo se agrupan caracteres seguidos; aquí ninguno se repite seguido.")],
[reto("run_length", "Run-length encoding (Pragma)", "Comprime la cadena escribiendo cuántas veces se repite cada carácter seguido y luego el carácter: \"wwwggopp\" → \"3w2g1o2p\". La entrada solo tiene letras. Es RunLength de tu prueba.", "comprimir",
      [("str", "String")], "String",
      [(["aabbcde"], "2a2b1c1d1e"), (["wwwbbbw"], "3w3b1w"), (["wwwggopp"], "3w2g1o2p"), (["a"], "1a"), (["zzzzzz"], "6z")],
      "Recorre comparando cada carácter con el anterior y no olvides guardar el último grupo al final.",
      "function comprimir(str) {\n  let res = \"\";\n  let cuenta = 1;\n  for (let i = 1; i <= str.length; i++) {\n    if (str[i] === str[i - 1]) {\n      cuenta++;\n    } else {\n      res += cuenta + str[i - 1];\n      cuenta = 1;\n    }\n  }\n  return res;\n}",
      "public static String comprimir(String str) {\n    StringBuilder res = new StringBuilder();\n    int cuenta = 1;\n    for (int i = 1; i <= str.length(); i++) {\n        if (i < str.length() && str.charAt(i) == str.charAt(i - 1)) {\n            cuenta++;\n        } else {\n            res.append(cuenta).append(str.charAt(i - 1));\n            cuenta = 1;\n        }\n    }\n    return res.toString();\n}",
      "def comprimir(str):\n    res = \"\"\n    cuenta = 1\n    for i in range(1, len(str) + 1):\n        if i < len(str) and str[i] == str[i - 1]:\n            cuenta += 1\n        else:\n            res += f\"{cuenta}{str[i - 1]}\"\n            cuenta = 1\n    return res",
      "La vuelta extra (i <= longitud) es el truco para guardar el último grupo sin repetir código. En JavaScript, str[str.length] es undefined, distinto de cualquier letra.",
      coderbyte="RunLength")]),
]))

# ─────────────── Unidad 3 ───────────────
U.append(dict(id="u3", titulo="Números y recursión", descripcion="Factoriales, residuos, horas y primos.", color="#F2A541", niveles=[
nivel("u3n1", "Recursión", [
    t("Una función que se llama a sí misma", "La recursión resuelve un problema usando la solución del mismo problema más pequeño. El factorial es el ejemplo clásico: 4! = 4 × 3!, y 3! = 3 × 2!, hasta llegar a 1! = 1."),
    t("Caso base y caso recursivo", "Toda recursión necesita un caso base que no se llame a sí mismo (si no, nunca termina) y un caso recursivo que se acerque al caso base.",
      js="function factorial(n) {\n  if (n <= 1) return 1;          // caso base\n  return n * factorial(n - 1);   // caso recursivo\n}",
      java="public static long factorial(int n) {\n    if (n <= 1) return 1;\n    return n * factorial(n - 1);\n}",
      python="def factorial(n):\n    if n <= 1:\n        return 1\n    return n * factorial(n - 1)"),
    t("Números grandes", "18! = 6.402.373.705.728.000. En Java un int solo llega a unos 2.147 millones, así que se desborda: usa long. En JavaScript y Python este tamaño funciona bien."),
    t("La pila de llamadas", "Cada llamada espera a la siguiente. factorial(4) espera a factorial(3), que espera a factorial(2)… Cuando llega al caso base, los resultados se multiplican de regreso: 1, 2, 6, 24."),
], [v("Recursividad explicada fácil", "recursividad explicada fácil programación español"),
    v("Recursividad en Java (Programación ATS)", "Programación ATS java recursividad factorial"),
    v("Recursión en Python", "recursividad python factorial español")],
[q("¿Qué pasa si una función recursiva no tiene caso base?", ["Devuelve 0", "Se llama sin fin hasta que se llena la pila", "Devuelve null", "Nada"], 1, "Se produce un desbordamiento de pila (stack overflow)."),
 q("¿Cuánto es 5! ?", ["25", "120", "60", "720"], 1, "5 × 4 × 3 × 2 × 1 = 120."),
 q("En Java, ¿qué tipo usarías para 18! ?", ["int", "long", "short", "char"], 1, "Supera el máximo de int; long llega hasta 9,2 × 10¹⁸.")],
[reto("factorial", "Factorial (Pragma)", "Recibe un entero num (1 a 18) y devuelve su factorial. Por ejemplo, 4 → 24. Es FirstFactorial de tu prueba; el enunciado pedía recursión.", "factorial",
      [("num", "int")], "long",
      [([4], 24), ([8], 40320), ([1], 1), ([5], 120), ([18], 6402373705728000)],
      "Caso base: si num es 1, devuelve 1. Si no, devuelve num multiplicado por factorial(num - 1).",
      "function factorial(num) {\n  if (num <= 1) return 1;\n  return num * factorial(num - 1);\n}",
      "public static long factorial(int num) {\n    if (num <= 1) return 1;\n    return num * factorial(num - 1);\n}",
      "def factorial(num):\n    if num <= 1:\n        return 1\n    return num * factorial(num - 1)",
      "Son dos líneas: el caso base y la llamada a sí misma con un número menor. En Java el tipo de retorno debe ser long para que 18! no se desborde.",
      coderbyte="FirstFactorial")]),

nivel("u3n2", "División y residuo", [
    t("Horas y minutos", "Para pasar minutos a horas: las horas son la división entera entre 60 y los minutos que sobran son el residuo. 126 minutos = 2 horas (126 / 60) y 6 minutos (126 % 60)."),
    t("División entera en cada lenguaje", "Aquí es donde más se equivoca la gente en JavaScript.",
      js="const horas = Math.floor(126 / 60); // 2\nconst minutos = 126 % 60;           // 6",
      java="int horas = 126 / 60;   // 2 (entre int ya es entera)\nint minutos = 126 % 60; // 6",
      python="horas = 126 // 60   # 2\nminutos = 126 % 60  # 6"),
    t("Unir texto y números", "Para devolver \"2:6\" concatenas: horas + \":\" + minutos. En Python usa f\"{horas}:{minutos}\" o str()."),
    t("Separar dígitos", "El mismo truco sirve para los dígitos de un número: n % 10 da el último dígito y n / 10 (entero) quita ese dígito."),
], [v("Math.floor y división entera en JavaScript", "Math.floor division entera javascript"),
    v("Operadores aritméticos en Java", "operadores aritmeticos java division modulo"),
    v("División entera y módulo en Python", "python division entera modulo // %")],
[q("¿Cuánto es 200 minutos en horas y minutos?", ["3:2", "3:20", "2:20", "3:33"], 1, "200 / 60 = 3 y 200 % 60 = 20."),
 q("En JavaScript, ¿qué da 7 / 2 ?", ["3", "3.5", "4", "Error"], 1, "JavaScript no tiene división entera: usa Math.floor(7 / 2) para obtener 3."),
 q("¿Qué da 4729 % 10 ?", ["4", "9", "472", "29"], 1, "El residuo entre 10 es el último dígito.")],
[reto("time_convert", "Convertir minutos (Pragma)", "Recibe un número de minutos y devuelve las horas y minutos separados por dos puntos. 63 → \"1:3\", 126 → \"2:6\", 45 → \"0:45\". Es TimeConvert de tu prueba.", "convertirTiempo",
      [("num", "int")], "String",
      [([126], "2:6"), ([45], "0:45"), ([63], "1:3"), ([60], "1:0"), ([0], "0:0"), ([1439], "23:59")],
      "Horas = división entera entre 60. Minutos = residuo entre 60. Únelos con \":\".",
      "function convertirTiempo(num) {\n  const horas = Math.floor(num / 60);\n  const minutos = num % 60;\n  return horas + \":\" + minutos;\n}",
      "public static String convertirTiempo(int num) {\n    int horas = num / 60;\n    int minutos = num % 60;\n    return horas + \":\" + minutos;\n}",
      "def convertirTiempo(num):\n    horas = num // 60\n    minutos = num % 60\n    return f\"{horas}:{minutos}\"",
      "Se resuelve con dos operaciones: / y %. Fíjate que el resultado no lleva ceros a la izquierda: 63 da \"1:3\", no \"1:03\".",
      coderbyte="TimeConvert")]),

nivel("u3n3", "Primos y divisores", [
    t("Qué es un número primo", "Un primo es mayor que 1 y solo es divisible entre 1 y sí mismo: 2, 3, 5, 7, 11, 13… El 1 no es primo."),
    t("Hasta la raíz cuadrada", "Para saber si n es primo basta probar divisores desde 2 hasta la raíz de n. Si n tuviera un divisor más grande, tendría otro más pequeño que ya habrías encontrado.",
      js="for (let d = 2; d * d <= n; d++) {\n  if (n % d === 0) return false;\n}\nreturn n > 1;",
      java="for (int d = 2; d * d <= n; d++) {\n    if (n % d == 0) return false;\n}\nreturn n > 1;",
      python="d = 2\nwhile d * d <= n:\n    if n % d == 0:\n        return False\n    d += 1\nreturn n > 1"),
    t("Salir apenas sabes", "En cuanto encuentras un divisor, devuelves false. No necesitas seguir buscando. Es más rápido y más fácil de leer."),
], [v("Números primos en programación", "como saber si un numero es primo programacion explicacion"),
    v("Primos en Java", "numero primo java ejercicio"),
    v("Primos en Python", "numero primo python ejercicio")],
[q("¿Cuál de estos es primo?", ["21", "51", "29", "1"], 2, "29 solo es divisible entre 1 y 29. 21 = 3 × 7 y 51 = 3 × 17."),
 q("Para saber si 97 es primo, ¿hasta qué divisor basta probar?", ["96", "48", "9", "97"], 2, "La raíz de 97 es casi 9,8, así que basta llegar a 9."),
 q("¿Por qué la condición es d * d <= n?", ["Para no usar una función de raíz", "Porque d debe ser par", "Por estilo", "Para incluir a n"], 0, "d * d <= n equivale a d <= raíz(n), sin calcular la raíz.")],
[reto("es_primo", "¿Es primo?", "Recibe un entero n (puede ser 0, 1 o negativo) y devuelve true si es primo o false si no.", "esPrimo",
      [("n", "int")], "boolean",
      [([2], True), ([17], True), ([1], False), ([0], False), ([21], False), ([97], True), ([-7], False), ([49], False)],
      "Si n es menor que 2 devuelve false. Después prueba divisores de 2 hasta la raíz.",
      "function esPrimo(n) {\n  if (n < 2) return false;\n  for (let d = 2; d * d <= n; d++) {\n    if (n % d === 0) return false;\n  }\n  return true;\n}",
      "public static boolean esPrimo(int n) {\n    if (n < 2) return false;\n    for (int d = 2; d * d <= n; d++) {\n        if (n % d == 0) return false;\n    }\n    return true;\n}",
      "def esPrimo(n):\n    if n < 2:\n        return False\n    d = 2\n    while d * d <= n:\n        if n % d == 0:\n            return False\n        d += 1\n    return True",
      "Primero se descartan los casos borde (menores que 2) y luego se buscan divisores solo hasta la raíz. 49 es un buen caso de prueba: 7 × 7 = 49, por eso la condición es <= y no <.")]),
]))

# ─────────────── Unidad 4 ───────────────
U.append(dict(id="u4", titulo="Arreglos y mapas", descripcion="Listas, conteos y la búsqueda de parejas: estructuras de datos de entrevista.", color="#9B6BFF", niveles=[
nivel("u4n1", "Arreglos", [
    t("Una lista de valores", "Un arreglo guarda varios valores en orden, con índices desde 0. En Java tiene tamaño fijo (int[]); para algo que crece usas ArrayList. En JavaScript y Python las listas crecen solas.",
      js="const nums = [4, 8, 15];\nconsole.log(nums.length); // 3\nnums.push(16);            // agrega al final",
      java="int[] nums = {4, 8, 15};\nSystem.out.println(nums.length); // 3\nList<Integer> lista = new ArrayList<>(List.of(4, 8, 15));\nlista.add(16);",
      python="nums = [4, 8, 15]\nprint(len(nums))  # 3\nnums.append(16)"),
    t("Recorrer y acumular", "El patrón para mayor, menor o suma es el mismo que con tres números: una variable que se actualiza en cada vuelta."),
    t("Empieza con el primer elemento", "Para buscar el mayor, empieza con el primer elemento del arreglo y no con 0: si todos los números fueran negativos, 0 sería una respuesta incorrecta."),
], [v("Arrays en JavaScript", "arrays javascript desde cero español"),
    v("Arreglos y ArrayList en Java", "Programación ATS java arreglos ArrayList"),
    v("Listas en Python", "listas python desde cero español")],
[q("Si nums = [3, 6, 9], ¿qué es nums[nums.length - 1] ?", ["3", "6", "9", "Error"], 2, "length - 1 es el índice del último elemento."),
 q("¿Por qué el mayor debe empezar en nums[0] y no en 0?", ["Por velocidad", "Porque con todos negativos 0 sería un resultado falso", "Porque Java lo exige", "No importa"], 1, "Con [-5, -2] la respuesta es -2, no 0."),
 q("En Java, ¿qué estructura usas si la lista debe crecer?", ["int[]", "ArrayList", "String", "char"], 1, "Los arreglos tienen tamaño fijo; ArrayList crece.")],
[reto("mayor_arreglo", "El mayor del arreglo", "Recibe un arreglo de enteros (al menos uno) y devuelve el número mayor.", "mayorDelArreglo",
      [("arr", "int[]")], "int",
      [([[3, 9, 2]], 9), ([[-5, -2, -9]], -2), ([[7]], 7), ([[1, 2, 3, 4, 100, 5]], 100)],
      "Empieza con mayor = arr[0] y compara con cada elemento.",
      "function mayorDelArreglo(arr) {\n  let mayor = arr[0];\n  for (const x of arr) {\n    if (x > mayor) mayor = x;\n  }\n  return mayor;\n}",
      "public static int mayorDelArreglo(int[] arr) {\n    int mayor = arr[0];\n    for (int x : arr) {\n        if (x > mayor) mayor = x;\n    }\n    return mayor;\n}",
      "def mayorDelArreglo(arr):\n    mayor = arr[0]\n    for x in arr:\n        if x > mayor:\n            mayor = x\n    return mayor",
      "Es el mismo patrón del mayor de tres, generalizado con un ciclo. El caso [-5, -2, -9] comprueba que no empezaste en 0.")]),

nivel("u4n2", "Contar con mapas", [
    t("Un mapa guarda pares clave → valor", "Para contar cuántas veces aparece cada cosa, la estructura ideal es un mapa (Map en JavaScript, HashMap en Java, dict en Python). La clave es el elemento y el valor, su cantidad.",
      js="const cuenta = {};\nfor (const c of \"banana\") cuenta[c] = (cuenta[c] || 0) + 1;\n// { b: 1, a: 3, n: 2 }",
      java="Map<Character, Integer> cuenta = new HashMap<>();\nfor (char c : \"banana\".toCharArray()) cuenta.put(c, cuenta.getOrDefault(c, 0) + 1);",
      python="cuenta = {}\nfor c in \"banana\":\n    cuenta[c] = cuenta.get(c, 0) + 1"),
    t("Por qué es rápido", "Buscar una clave en un mapa toma casi lo mismo sin importar su tamaño (O(1) en promedio). Por eso los mapas resuelven en una pasada problemas que con dos ciclos serían lentos."),
    t("Contar sin mapa", "Si solo te piden un total (por ejemplo, cuántas vocales hay), basta un contador entero y un if."),
], [v("Map y objetos en JavaScript", "Map objeto contar frecuencias javascript español"),
    v("HashMap en Java", "Programación ATS java HashMap"),
    v("Diccionarios en Python", "diccionarios python contar frecuencias")],
[q("En \"banana\", ¿cuántas veces aparece la a?", ["2", "3", "1", "6"], 1, "b-a-n-a-n-a: tres a."),
 q("¿Qué hace cuenta.getOrDefault(c, 0) en Java?", ["Borra la clave", "Devuelve el valor de c o 0 si no existe", "Siempre devuelve 0", "Lanza error si no existe"], 1, "Evita el null cuando la clave todavía no está."),
 q("Buscar una clave en un HashMap tarda, en promedio…", ["O(n)", "O(1)", "O(n²)", "O(log n) siempre"], 1, "Es tiempo constante en promedio.")],
[reto("contar_vocales", "Contar vocales", "Recibe una cadena y devuelve cuántas vocales tiene (a, e, i, o, u, en mayúscula o minúscula). En Coderbyte se llama VowelCount.", "contarVocales",
      [("str", "String")], "int",
      [(["hello"], 2), (["coderbyte"], 3), (["AEIOU xyz"], 5), (["rhythm"], 0), (["Murcielago"], 5)],
      "Pasa cada carácter a minúscula y revisa si está en \"aeiou\".",
      "function contarVocales(str) {\n  let n = 0;\n  for (const c of str.toLowerCase()) {\n    if (\"aeiou\".includes(c)) n++;\n  }\n  return n;\n}",
      "public static int contarVocales(String str) {\n    int n = 0;\n    for (char c : str.toLowerCase().toCharArray()) {\n        if (\"aeiou\".indexOf(c) >= 0) n++;\n    }\n    return n;\n}",
      "def contarVocales(str):\n    n = 0\n    for c in str.lower():\n        if c in \"aeiou\":\n            n += 1\n    return n",
      "Un contador y un if. Pasar todo a minúsculas al inicio evita revisar \"AEIOUaeiou\" y simplifica la condición.",
      coderbyte="VowelCount")]),

nivel("u4n3", "Buscar parejas (Two Sum)", [
    t("El problema", "Dado un arreglo y un objetivo, ¿hay dos números distintos (en posiciones distintas) que sumen el objetivo? Es una de las preguntas de entrevista más comunes."),
    t("Solución lenta: dos ciclos", "Probar todas las parejas con un ciclo dentro de otro funciona, pero hace n × n comparaciones: O(n²). Sirve para empezar y para explicar."),
    t("Solución rápida: guardar lo visto", "Recorre una sola vez. Para cada número x, revisa si ya viste (objetivo - x). Si sí, hay pareja. Si no, guarda x. Con un Set la búsqueda es O(1) y todo queda en O(n).",
      js="const vistos = new Set();\nfor (const x of arr) {\n  if (vistos.has(objetivo - x)) return true;\n  vistos.add(x);\n}\nreturn false;",
      java="Set<Integer> vistos = new HashSet<>();\nfor (int x : arr) {\n    if (vistos.contains(objetivo - x)) return true;\n    vistos.add(x);\n}\nreturn false;",
      python="vistos = set()\nfor x in arr:\n    if objetivo - x in vistos:\n        return True\n    vistos.add(x)\nreturn False"),
    t("Cómo contarlo en una entrevista", "Primero di la solución de dos ciclos y su complejidad; luego propón la del Set. El entrevistador quiere ver que piensas en la eficiencia."),
], [v("Two Sum explicado en español", "two sum explicado español entrevista"),
    v("Complejidad Big O explicada", "notacion big O explicada facil español"),
    v("HashSet en Java", "java HashSet ejemplos español")],
[q("¿Qué complejidad tiene la solución con dos ciclos anidados?", ["O(n)", "O(n²)", "O(1)", "O(log n)"], 1, "Para cada elemento recorre todos los demás."),
 q("Con objetivo 10, al llegar a x = 3, ¿qué número buscas en los vistos?", ["3", "7", "10", "13"], 1, "Buscas objetivo - x = 7."),
 q("¿Por qué se revisa antes de agregar x al Set?", ["Para no usar el mismo número dos veces", "Por velocidad", "Porque el Set lo exige", "No importa el orden"], 0, "Si agregas x primero, con objetivo 10 y x = 5 encontrarías el mismo 5.")],
[reto("dos_suma", "¿Hay dos que sumen el objetivo?", "Recibe un arreglo de enteros y un objetivo. Devuelve true si dos números en posiciones distintas suman el objetivo, y false si no.", "hayDosQueSuman",
      [("arr", "int[]"), ("objetivo", "int")], "boolean",
      [([[2, 7, 11, 15], 9], True), ([[1, 2, 3], 7], False), ([[5, 1, 4], 10], False), ([[5, 5, 1], 10], True), ([[-3, 4, 1, 90], 1], True), ([[], 0], False)],
      "Usa un Set con los números ya vistos y busca objetivo - x antes de agregar x.",
      "function hayDosQueSuman(arr, objetivo) {\n  const vistos = new Set();\n  for (const x of arr) {\n    if (vistos.has(objetivo - x)) return true;\n    vistos.add(x);\n  }\n  return false;\n}",
      "public static boolean hayDosQueSuman(int[] arr, int objetivo) {\n    java.util.Set<Integer> vistos = new java.util.HashSet<>();\n    for (int x : arr) {\n        if (vistos.contains(objetivo - x)) return true;\n        vistos.add(x);\n    }\n    return false;\n}",
      "def hayDosQueSuman(arr, objetivo):\n    vistos = set()\n    for x in arr:\n        if objetivo - x in vistos:\n            return True\n        vistos.add(x)\n    return False",
      "Una pasada con memoria: O(n) en tiempo. El caso [5, 1, 4] con objetivo 10 comprueba que no usas el mismo 5 dos veces; el caso [5, 5, 1] sí tiene dos cincos distintos.")]),
]))

# ─────────────── Unidad 5: simulacro tipo Coderbyte ───────────────
U.append(dict(id="u5", titulo="Prueba técnica tipo Coderbyte", descripcion="Cómo funciona la plataforma, el ChallengeToken y simulacros con retos reales.", color="#E8505B", niveles=[
nivel("u5n1", "Cómo funciona Coderbyte", [
    t("Lo que viste en Pragma", "Coderbyte te da una función vacía, un lenguaje para elegir y un tiempo total (en tu caso, unas 3 horas para varios retos). La última línea, console.log(Funcion(readline())), lee la entrada y muestra tu resultado: no la borres."),
    t("Lo único que tocas", "Solo escribes dentro de la función y cambias el return. Puedes crear funciones auxiliares arriba si te ayudan. Usa \"Run Code\" para probar con tus propios datos antes de enviar."),
    t("El ChallengeToken", "Algunos retos piden una \"salida final\": tomas tu respuesta y la intercalas carácter por carácter con un token. Con salida \"24\" y token \"docgly\": 2, d, 4, o y luego el resto del token, \"cgly\" → \"2d4ocgly\". Si tu salida es más larga que el token, al final van los caracteres que sobren de la salida."),
    t("Estrategia de tiempo", "1) Lee el enunciado y los ejemplos dos veces. 2) Escribe primero la solución más simple que funcione. 3) Prueba los casos borde: cadena con un carácter, números 0 o 1, empates. 4) Si te atascas más de 15 minutos, pasa al siguiente y vuelve después."),
    t("Traducción automática", "El navegador traduce los enunciados y a veces daña los ejemplos (por ejemplo, \"hello*3\" aparecía como \"hola*3\" con una salida que ya no coincidía). Si algo no cuadra, toca \"Deshacer\" en la traducción y lee el original en inglés."),
], [v("Cómo prepararse para una prueba técnica", "como prepararse prueba tecnica programacion junior español"),
    v("Coderbyte: retos fáciles resueltos", "coderbyte easy challenges javascript solucion"),
    v("Pensamiento algorítmico para entrevistas", "como resolver problemas de programacion entrevista paso a paso")],
[q("Con salida \"40320\" y token \"docgly\", ¿cuál es la salida final?", ["4d0o3c2g0ly", "40320docgly", "d4o0c3g2l0y", "4d0o3c2g0l"], 0, "Se intercalan: 4d, 0o, 3c, 2g, 0l y al final queda la y del token."),
 q("En Coderbyte, ¿qué hace console.log(Funcion(readline())) ?", ["Nada", "Lee la entrada, llama tu función y muestra el resultado", "Envía la prueba", "Borra tu código"], 1, "Es la conexión entre los casos de prueba y tu función. No la borres."),
 q("Si un enunciado traducido no coincide con su ejemplo, ¿qué haces?", ["Adivinar", "Leer el original en inglés quitando la traducción", "Saltar el reto sin leerlo", "Enviar sin probar"], 1, "La traducción automática a veces cambia los ejemplos.")],
[reto("intercalar_token", "Intercalar con el ChallengeToken", "Recibe la salida de un reto y el token, y devuelve la salida final: intercala carácter por carácter empezando por la salida; cuando una de las dos se acaba, agrega lo que sobra de la otra.", "intercalar",
      [("salida", "String"), ("token", "String")], "String",
      [(["24", "docgly53u91b"], "2d4ocgly53u91b"), (["time", "docgly53u91b"], "tdiomcegly53u91b"), (["2:6", "abc"], "2a:b6c"), (["hello", "ab"], "haebllo"), (["", "xyz"], "xyz")],
      "Un solo ciclo hasta la longitud de la cadena más larga; en cada vuelta agrega salida[i] y token[i] solo si existen.",
      "function intercalar(salida, token) {\n  let res = \"\";\n  const largo = Math.max(salida.length, token.length);\n  for (let i = 0; i < largo; i++) {\n    if (i < salida.length) res += salida[i];\n    if (i < token.length) res += token[i];\n  }\n  return res;\n}",
      "public static String intercalar(String salida, String token) {\n    StringBuilder res = new StringBuilder();\n    int largo = Math.max(salida.length(), token.length());\n    for (int i = 0; i < largo; i++) {\n        if (i < salida.length()) res.append(salida.charAt(i));\n        if (i < token.length()) res.append(token.charAt(i));\n    }\n    return res.toString();\n}",
      "def intercalar(salida, token):\n    res = \"\"\n    for i in range(max(len(salida), len(token))):\n        if i < len(salida):\n            res += salida[i]\n        if i < len(token):\n            res += token[i]\n    return res",
      "Se recorre hasta el largo mayor y solo se agrega cada carácter si existe. Así no necesitas un caso aparte para \"lo que sobra\".")]),

nivel("u5n2", "Simulacro 1", [
    t("Cómo usar este nivel", "Dos retos fáciles reales de Coderbyte. Intenta resolverlos sin mirar la teoría y sin IA, como en la prueba. Ponte un tiempo de 20 minutos por reto."),
    t("Repaso rápido", "Capitalizar: toma la primera letra de cada palabra y pásala a mayúscula; el resto queda igual. Comparar números: devuelve texto, no booleanos, así que cuida las comillas."),
], [v("Coderbyte Letter Capitalize", "coderbyte letter capitalize javascript"),
    v("Ejercicios de lógica para practicar", "ejercicios de programacion para principiantes con solucion")],
[q("En JavaScript, ¿qué devuelve \"hola\"[0].toUpperCase() + \"hola\".slice(1) ?", ["HOLA", "Hola", "hola", "H"], 1, "Primera letra en mayúscula más el resto desde el índice 1.")],
[reto("capitalizar", "Capitalizar palabras", "Recibe una frase y devuelve la misma frase con la primera letra de cada palabra en mayúscula. Las palabras están separadas por un espacio. En Coderbyte es LetterCapitalize.", "capitalizar",
      [("str", "String")], "String",
      [(["hello world"], "Hello World"), (["i ran there"], "I Ran There"), (["a"], "A"), (["ya Casi"], "Ya Casi")],
      "split(\" \"), cambia la primera letra de cada palabra y únelas otra vez con join(\" \").",
      "function capitalizar(str) {\n  return str.split(\" \").map(p => p.charAt(0).toUpperCase() + p.slice(1)).join(\" \");\n}",
      "public static String capitalizar(String str) {\n    String[] p = str.split(\" \");\n    for (int i = 0; i < p.length; i++) {\n        if (!p[i].isEmpty()) p[i] = Character.toUpperCase(p[i].charAt(0)) + p[i].substring(1);\n    }\n    return String.join(\" \", p);\n}",
      "def capitalizar(str):\n    return \" \".join(p[:1].upper() + p[1:] for p in str.split(\" \"))",
      "Partir, transformar cada palabra y unir. El patrón split → map → join resuelve muchísimos retos de cadenas.",
      coderbyte="LetterCapitalize"),
 reto("comparar_nums", "Comparar dos números", "Recibe num1 y num2. Devuelve \"true\" si num2 es mayor que num1, \"false\" si es menor y \"-1\" si son iguales (como texto). En Coderbyte es CheckNums.", "compararNumeros",
      [("num1", "int"), ("num2", "int")], "String",
      [([3, 122], "true"), ([67, 67], "-1"), ([10, 2], "false"), ([-1, 0], "true")],
      "Tres casos con if; revisa primero si son iguales.",
      "function compararNumeros(num1, num2) {\n  if (num1 === num2) return \"-1\";\n  return num2 > num1 ? \"true\" : \"false\";\n}",
      "public static String compararNumeros(int num1, int num2) {\n    if (num1 == num2) return \"-1\";\n    return num2 > num1 ? \"true\" : \"false\";\n}",
      "def compararNumeros(num1, num2):\n    if num1 == num2:\n        return \"-1\"\n    return \"true\" if num2 > num1 else \"false\"",
      "El operador ternario (condición ? a : b) devuelve uno de dos valores en una línea. En Python se escribe a if condición else b.",
      coderbyte="CheckNums")]),

nivel("u5n3", "Simulacro 2", [
    t("Cómo usar este nivel", "Dos retos más, un poco más difíciles. Mismo método: 20 minutos cada uno, sin IA."),
    t("Ordenar caracteres", "Para ordenar las letras de una palabra: JavaScript s.split(\"\").sort().join(\"\"), Java convierte a char[] y usa Arrays.sort, Python \"\".join(sorted(s))."),
], [v("Ordenar arrays en JavaScript", "sort javascript ordenar array español"),
    v("Arrays.sort en Java", "java Arrays.sort ordenar arreglo")],
[q("¿Qué devuelve [\"c\", \"a\", \"b\"].sort().join(\"\") ?", ["cab", "abc", "bca", "cba"], 1, "sort ordena alfabéticamente.")],
[reto("sopa_letras", "Sopa de letras", "Recibe una palabra y devuelve sus letras en orden alfabético. \"hooplah\" → \"ahhloop\". En Coderbyte es AlphabetSoup.", "ordenarLetras",
      [("str", "String")], "String",
      [(["coderbyte"], "bcdeeorty"), (["hooplah"], "ahhloop"), (["a"], "a"), (["zyx"], "xyz")],
      "Convierte a lista de caracteres, ordena y vuelve a unir.",
      "function ordenarLetras(str) {\n  return str.split(\"\").sort().join(\"\");\n}",
      "public static String ordenarLetras(String str) {\n    char[] c = str.toCharArray();\n    java.util.Arrays.sort(c);\n    return new String(c);\n}",
      "def ordenarLetras(str):\n    return \"\".join(sorted(str))",
      "Los lenguajes ya traen ordenamiento. En una entrevista te pueden preguntar su complejidad: O(n log n).",
      coderbyte="AlphabetSoup"),
 reto("segundo_mayor", "El segundo mayor", "Recibe un arreglo de enteros con al menos dos valores distintos y devuelve el segundo número más grande, sin contar repetidos.", "segundoMayor",
      [("arr", "int[]")], "int",
      [([[1, 42, 42, 180]], 42), ([[4, 90]], 4), ([[7, 7, 12, 11, 3]], 11), ([[-1, -5, -2]], -2)],
      "Lleva dos variables: el mayor y el segundo. Si x supera al mayor, el viejo mayor pasa a ser el segundo.",
      "function segundoMayor(arr) {\n  let mayor = -Infinity, segundo = -Infinity;\n  for (const x of arr) {\n    if (x > mayor) { segundo = mayor; mayor = x; }\n    else if (x > segundo && x < mayor) segundo = x;\n  }\n  return segundo;\n}",
      "public static int segundoMayor(int[] arr) {\n    long mayor = Long.MIN_VALUE, segundo = Long.MIN_VALUE;\n    for (int x : arr) {\n        if (x > mayor) { segundo = mayor; mayor = x; }\n        else if (x > segundo && x < mayor) segundo = x;\n    }\n    return (int) segundo;\n}",
      "def segundoMayor(arr):\n    mayor = segundo = float(\"-inf\")\n    for x in arr:\n        if x > mayor:\n            segundo, mayor = mayor, x\n        elif segundo < x < mayor:\n            segundo = x\n    return segundo",
      "Una sola pasada con dos variables. La condición x < mayor evita que un repetido del mayor (como el segundo 42) se cuente como segundo.")]),
]))

# ─────────────── Unidad 6: lo de la hoja de vida ───────────────
U.append(dict(id="u6", titulo="Lo que dice tu hoja de vida", descripcion="POO, patrones, SQL y Spring Boot explicados para defenderlos en una entrevista.", color="#14A3C7", niveles=[
nivel("u6n1", "POO en Java", [
    t("Clase y objeto", "Una clase es el molde (Producto) y un objeto es una cosa creada con ese molde (un cuaderno de 5.000 pesos). La clase define atributos (datos) y métodos (acciones)."),
    t("Los cuatro pilares", "Encapsulamiento: atributos private con getters y setters. Herencia: una clase hija extiende a la padre (Casa extends Inmueble). Polimorfismo: un mismo método se comporta distinto según el objeto. Abstracción: mostrar lo esencial con clases abstractas e interfaces.",
      java="public abstract class Inmueble {\n    private double area;\n    public abstract double impuesto();\n}\n\npublic class Casa extends Inmueble {\n    @Override\n    public double impuesto() { return 0.01 * getArea(); }\n}"),
    t("Interfaz frente a clase abstracta", "Una interfaz solo dice qué métodos debe haber (un contrato); una clase puede implementar varias. Una clase abstracta puede tener código y atributos, pero solo se hereda de una."),
    t("Cómo responder en la entrevista", "Usa tus proyectos como ejemplo: \"En Gestión de inmuebles, Casa, Apartamento y Sótano heredan de Inmueble y cada una calcula distinto…\". Un ejemplo propio vale más que una definición de memoria."),
], [v("POO en Java desde cero", "Programación ATS java programación orientada a objetos"),
    v("Los 4 pilares de la POO", "4 pilares programacion orientada a objetos explicado facil"),
    v("Interfaces vs clases abstractas", "interfaces vs clases abstractas java español")],
[q("¿Qué pilar se aplica al poner los atributos private con getters?", ["Herencia", "Encapsulamiento", "Polimorfismo", "Recursión"], 1, "Ocultas el estado interno y controlas el acceso."),
 q("¿De cuántas clases puede heredar una clase en Java?", ["De ninguna", "De una", "De dos", "De todas las que quiera"], 1, "Java tiene herencia simple de clases; con interfaces sí puedes implementar varias."),
 q("@Override indica que…", ["Se crea un método nuevo", "Se sobrescribe un método heredado", "El método es estático", "El método es privado"], 1, "Sobrescribes el comportamiento de la clase padre o de la interfaz."),
 q("¿Qué es polimorfismo?", ["Tener muchas clases", "Que un mismo llamado se comporte distinto según el objeto real", "Copiar código", "Usar varios lenguajes"], 1, "inmueble.impuesto() da resultados distintos si es Casa o Apartamento.")]),

nivel("u6n2", "Patrones de diseño", [
    t("Factory", "Centraliza la creación de objetos: en vez de hacer new en todas partes, una fábrica decide qué clase crear según un parámetro. En tu Catálogo, la fábrica crea el tipo de producto correcto."),
    t("Observer", "Un sujeto avisa a sus observadores cuando cambia, sin conocerlos en detalle. En Drones, cuando cambia el dron se notifica a quien esté suscrito (por ejemplo, la pantalla)."),
    t("Strategy", "Encapsula varios algoritmos intercambiables detrás de una interfaz. En Drones, los modos de consumo (Ahorro, Normal, Alto rendimiento) son estrategias: cambias el modo sin un if gigante."),
    t("State", "El comportamiento de un objeto cambia según su estado, y cada estado es una clase. El dron se comporta distinto si está apagado, en espera, volando o aterrizando, y cada estado decide a cuál puede pasar."),
], [v("Patrones de diseño explicados", "patrones de diseño explicados facil español factory observer strategy"),
    v("Patrón Observer en Java", "patron observer java ejemplo español"),
    v("Patrón State en Java", "patron state java ejemplo español")],
[q("Tienes varios modos de calcular el consumo y quieres cambiarlos sin if. ¿Qué patrón usas?", ["Factory", "Strategy", "Observer", "Singleton"], 1, "Strategy encapsula algoritmos intercambiables."),
 q("Una pantalla debe actualizarse sola cuando cambia la batería del dron. ¿Qué patrón aplica?", ["Observer", "Factory", "State", "Builder"], 0, "El dron (sujeto) notifica a sus observadores."),
 q("¿Qué patrón decide qué subclase crear según un parámetro?", ["State", "Strategy", "Factory", "Decorator"], 2, "La fábrica centraliza el new."),
 q("En State, ¿quién decide la transición al siguiente estado?", ["El main", "Cada clase de estado", "La base de datos", "El usuario siempre"], 1, "Cada estado sabe a qué estados puede pasar.")]),

nivel("u6n3", "SQL para pruebas técnicas", [
    t("Consultar", "SELECT columnas FROM tabla WHERE condición ORDER BY columna. Es la base de todo."),
    t("Unir tablas con JOIN", "INNER JOIN trae solo las filas que tienen pareja en las dos tablas. LEFT JOIN trae todas las de la izquierda aunque no tengan pareja (con NULL en las columnas de la derecha).",
      js="SELECT d.modelo, a.hectareas\nFROM drone d\nINNER JOIN agricultura a ON a.drone_id = d.id;"),
    t("Agrupar", "GROUP BY junta filas con el mismo valor y permite contar o sumar por grupo. WHERE filtra antes de agrupar; HAVING filtra los grupos ya formados.",
      js="SELECT jugador_id, MIN(tiempo) AS mejor\nFROM partida\nGROUP BY jugador_id\nHAVING COUNT(*) >= 3\nORDER BY mejor;"),
], [v("SQL desde cero en español", "curso SQL desde cero español MySQL"),
    v("JOIN explicado con ejemplos", "INNER JOIN LEFT JOIN explicado facil"),
    v("GROUP BY y HAVING", "GROUP BY HAVING SQL explicado español")],
[q("¿Qué JOIN trae todos los drones aunque no tengan registro de agricultura?", ["INNER JOIN", "LEFT JOIN desde drone", "RIGHT JOIN desde drone", "CROSS JOIN"], 1, "LEFT JOIN conserva todas las filas de la tabla de la izquierda."),
 q("¿Dónde filtras \"grupos con más de 3 partidas\"?", ["WHERE", "HAVING", "ORDER BY", "SELECT"], 1, "HAVING filtra después del GROUP BY."),
 q("¿Qué devuelve COUNT(*)?", ["La suma de una columna", "Cuántas filas hay", "El valor máximo", "Las columnas"], 1, "Cuenta filas, por grupo si hay GROUP BY."),
 q("¿En qué orden se escriben?", ["SELECT, WHERE, FROM", "SELECT, FROM, WHERE, GROUP BY, HAVING, ORDER BY", "FROM, SELECT, ORDER BY, WHERE", "SELECT, GROUP BY, FROM"], 1, "Ese es el orden en que se escribe una consulta.")]),

nivel("u6n4", "Spring Boot y APIs REST", [
    t("Las capas", "Controlador: recibe la petición HTTP y responde. Servicio: tiene la lógica de negocio. Repositorio: habla con la base de datos (con JPA casi no escribes SQL). Así está hecho tu Catálogo."),
    t("Los verbos HTTP", "GET consulta, POST crea, PUT actualiza, DELETE borra. Los códigos más comunes: 200 OK, 201 creado, 400 datos inválidos, 404 no encontrado y 500 error del servidor.",
      java="@RestController\n@RequestMapping(\"/productos\")\npublic class ProductoController {\n    private final ProductoService servicio;\n\n    @GetMapping(\"/{id}\")\n    public Producto buscar(@PathVariable Long id) {\n        return servicio.buscar(id);\n    }\n}"),
    t("Validar y manejar errores", "@Valid con anotaciones como @NotBlank y @Positive revisa los datos que llegan. Un @RestControllerAdvice convierte las excepciones en respuestas claras (por ejemplo, 400 con el mensaje del error)."),
], [v("Spring Boot API REST desde cero", "spring boot api rest desde cero español"),
    v("Spring Data JPA explicado", "spring data jpa repository explicado español"),
    v("Códigos de estado HTTP", "codigos de estado http explicados 200 404 500")],
[q("¿Qué capa debería validar que el precio de un producto no sea negativo?", ["El repositorio", "El servicio (y la validación de entrada en el controlador)", "La base de datos solamente", "Ninguna"], 1, "La regla de negocio vive en el servicio; @Valid filtra los datos que llegan."),
 q("¿Qué verbo HTTP usas para crear un producto?", ["GET", "POST", "DELETE", "PATCH"], 1, "POST crea un recurso nuevo y suele responder 201."),
 q("Si piden un producto que no existe, ¿qué código respondes?", ["200", "404", "500", "201"], 1, "404 significa recurso no encontrado."),
 q("¿Qué hace JpaRepository?", ["Dibuja pantallas", "Da métodos listos como save, findById y delete", "Compila el proyecto", "Crea la base de datos en la nube"], 1, "Spring genera la implementación de esos métodos por ti.")]),
]))


SQL_SETUP = """CREATE TABLE cliente (id INTEGER PRIMARY KEY, nombre TEXT, ciudad TEXT);
CREATE TABLE pedido (id INTEGER PRIMARY KEY, cliente_id INTEGER, total INTEGER, fecha TEXT);
INSERT INTO cliente VALUES (1,'Ana','Bogota'),(2,'Luis','Medellin'),(3,'Sofia','Bogota'),(4,'Carlos','Cali'),(5,'Valentina','Bogota');
INSERT INTO pedido VALUES (1,1,50000,'2026-12-01'),(2,1,30000,'2026-12-03'),(3,2,120000,'2026-12-05'),(4,3,45000,'2026-12-07'),(5,2,15000,'2026-12-09'),(6,4,80000,'2026-12-10');"""

SQL_TABLAS = """cliente (id, nombre, ciudad)
 1 Ana        Bogota
 2 Luis       Medellin
 3 Sofia      Bogota
 4 Carlos     Cali
 5 Valentina  Bogota

pedido (id, cliente_id, total, fecha)
 1  1   50000  2026-12-01
 2  1   30000  2026-12-03
 3  2  120000  2026-12-05
 4  3   45000  2026-12-07
 5  2   15000  2026-12-09
 6  4   80000  2026-12-10"""

def sql(id, titulo, enunciado, solucion, pista, explicacion, orden=False):
    return dict(id=id, titulo=titulo, enunciado=enunciado, funcion="", params=[], retorno="", tests=[],
                pista=pista, soluciones=dict(js=solucion, java="", python=""), explicacion=explicacion, coderbyte="",
                tipo="sql", sqlSetup=SQL_SETUP, sqlSolucion=solucion, sqlTablas=SQL_TABLAS, ordenImporta=orden)

RETOS_SQL = [
 sql("sql_where", "Filtrar con WHERE", "Muestra el nombre de los clientes que viven en Bogota.",
     "SELECT nombre FROM cliente WHERE ciudad = 'Bogota';",
     "SELECT columna FROM tabla WHERE condición. El texto va entre comillas simples.",
     "WHERE filtra filas antes de mostrarlas. Los textos se comparan entre comillas simples."),
 sql("sql_join", "Unir tablas con JOIN", "Muestra el nombre del cliente y el total de cada pedido, del pedido más caro al más barato.",
     "SELECT c.nombre, p.total FROM pedido p JOIN cliente c ON c.id = p.cliente_id ORDER BY p.total DESC;",
     "Une pedido con cliente usando ON c.id = p.cliente_id y ordena con ORDER BY p.total DESC.",
     "JOIN junta cada pedido con su cliente a través de la llave cliente_id. Los alias (c, p) acortan la consulta.", orden=True),
 sql("sql_group", "Sumar por grupo", "Muestra el nombre de cada cliente que tenga pedidos y la suma de sus pedidos.",
     "SELECT c.nombre, SUM(p.total) FROM cliente c JOIN pedido p ON p.cliente_id = c.id GROUP BY c.id, c.nombre;",
     "JOIN entre las dos tablas, SUM(p.total) y GROUP BY por cliente.",
     "GROUP BY junta las filas de cada cliente y SUM suma sus totales. Toda columna del SELECT que no esté en una función de agregación debe ir en el GROUP BY."),
 sql("sql_left", "Clientes sin pedidos", "Muestra el nombre de los clientes que no tienen ningún pedido.",
     "SELECT c.nombre FROM cliente c LEFT JOIN pedido p ON p.cliente_id = c.id WHERE p.id IS NULL;",
     "LEFT JOIN conserva todos los clientes; los que no tienen pedido quedan con p.id en NULL.",
     "Es un patrón clásico de prueba técnica: LEFT JOIN más WHERE ... IS NULL encuentra lo que no tiene pareja. Con = NULL no funciona: se escribe IS NULL."),
 sql("sql_having", "Filtrar grupos con HAVING", "Muestra el nombre de los clientes con más de un pedido y cuántos pedidos tienen.",
     "SELECT c.nombre, COUNT(*) FROM cliente c JOIN pedido p ON p.cliente_id = c.id GROUP BY c.id, c.nombre HAVING COUNT(*) > 1;",
     "Agrupa por cliente, cuenta con COUNT(*) y filtra los grupos con HAVING.",
     "WHERE filtra filas antes de agrupar; HAVING filtra los grupos ya formados, por eso la condición sobre COUNT(*) va en HAVING."),
]

# Los retos SQL van en el nivel de SQL
for u in U:
    for n in u["niveles"]:
        if n["id"] == "u6n3":
            n["retos"] = RETOS_SQL

U.append(dict(id="u7", titulo="Inglés técnico", descripcion="El inglés que necesitas para leer enunciados, entender errores y presentarte en una entrevista.", color="#FF8A3D", niveles=[
nivel("u7n1", "Vocabulario de programación", [
    t("Palabras que vas a oír todos los días", "bug: error en el código · fix: arreglar · feature: funcionalidad nueva · deploy: publicar en un servidor · branch: rama · merge: unir ramas · pull request: solicitud para revisar y unir tu código · requirement: requisito · deadline: fecha límite."),
    t("Cómo aprenderlas", "Agrégalas a Anki con una frase de ejemplo, no sola: \"I fixed a bug in the login\". Repasa 10 minutos al día; en la moto puedes escuchar podcasts de tecnología en inglés lento."),
], [v("Vocabulario de programación en inglés", "vocabulario ingles para programadores español"),
    v("Inglés técnico para desarrolladores", "ingles tecnico para desarrolladores principiantes")],
[q("¿Qué es un bug?", ["Una funcionalidad nueva", "Un error en el programa", "Una rama de Git", "Un servidor"], 1, "bug = error o falla."),
 q("\"I opened a pull request\" significa…", ["Abrí una solicitud para que revisen y unan mi código", "Borré una rama", "Publiqué la app", "Pedí vacaciones"], 0, "Un pull request propone unir tus cambios a la rama principal."),
 q("¿Qué significa deploy?", ["Diseñar", "Publicar la aplicación en un servidor", "Probar", "Borrar"], 1, "deploy = desplegar o publicar."),
 q("\"The deadline is on Friday\" significa…", ["La reunión es el viernes", "La fecha límite es el viernes", "El viernes es festivo", "El error es del viernes"], 1, "deadline = fecha límite."),
 q("¿Cuál es la traducción de feature?", ["Error", "Funcionalidad", "Prueba", "Rama"], 1, "feature = característica o funcionalidad.")]),

nivel("u7n2", "Leer errores en inglés", [
    t("Los errores te dicen qué pasó", "Lee el mensaje despacio: casi siempre dice el tipo de error, el archivo y la línea. Busca la palabra clave del mensaje y tradúcela."),
    t("Errores comunes", "NullPointerException (Java): usaste un objeto que es null. undefined is not a function (JavaScript): llamaste algo que no es una función, a menudo por un nombre mal escrito. cannot find symbol (Java): una variable o método no existe o tiene otro nombre. index out of bounds / out of range: pediste una posición que no existe. SyntaxError: unexpected token: falta o sobra un símbolo, como ) o }."),
], [v("Cómo leer errores de programación", "como leer mensajes de error programacion principiantes"),
    v("Errores comunes en Java", "errores comunes java principiantes NullPointerException")],
[q("\"ArrayIndexOutOfBoundsException: Index 5 out of bounds for length 5\" significa…", ["El arreglo está vacío", "Pediste la posición 5 de un arreglo que va de 0 a 4", "Falta un punto y coma", "El 5 es negativo"], 1, "Con longitud 5, los índices válidos van de 0 a 4."),
 q("\"cannot find symbol: variable totl\" en Java indica…", ["Que totl no existe; probablemente escribiste mal total", "Que no hay memoria", "Que el método es estático", "Que hay un ciclo infinito"], 0, "Es un error de nombre: revisa cómo se llama la variable."),
 q("\"SyntaxError: Unexpected token '}'\" suele significar…", ["Que sobra o falta un símbolo cerca de esa llave", "Que el número es muy grande", "Que no hay internet", "Que la función está bien"], 0, "Revisa que cada { tenga su } y cada ( su )."),
 q("\"TypeError: undefined is not a function\" en JavaScript…", ["Llamaste como función algo que no lo es, por ejemplo un nombre mal escrito", "Dividiste entre 0", "El arreglo está ordenado", "Falta inglés"], 0, "Pasa mucho con métodos mal escritos, como lenght en vez de length."),
 q("NullPointerException en Java ocurre cuando…", ["Usas un objeto que vale null", "Un número es negativo", "Un String está vacío siempre", "Hay dos clases"], 0, "Inicializa el objeto antes de usarlo o revisa si es null.")]),

nivel("u7n3", "Frases para la entrevista", [
    t("Preséntate en 4 frases", "Plantilla: \"Hi, my name is Julian. I'm a systems engineering student in my last year at Politécnico Grancolombiano. I have built backend projects with Java, Spring Boot and MySQL. I'm looking for my first role as a developer, where I can keep learning.\" Apréndela de memoria y practícala en voz alta."),
    t("Frases que te salvan", "\"Could you repeat that, please?\" (¿Podría repetirlo?) · \"Could you speak a little slower?\" (¿Podría hablar más despacio?) · \"Let me think for a moment.\" (Déjeme pensarlo un momento.) · \"I'm not sure, but I would…\" (No estoy seguro, pero haría…)."),
    t("Hablar de tus proyectos", "\"I worked on a REST API with Spring Boot.\" · \"I used the Factory pattern to create products.\" · \"I'm currently learning SQL and data structures.\" Usa pasado (worked, built, used) para lo que hiciste y presente continuo (I'm learning) para lo que estás aprendiendo."),
], [v("Tell me about yourself: respuesta para principiantes", "tell me about yourself respuesta ingles principiantes español"),
    v("Frases en inglés para entrevistas de trabajo", "frases en ingles para entrevista de trabajo tecnologia")],
[q("Si no entendiste la pregunta, dices…", ["Could you repeat that, please?", "I repeat you", "Say again me", "No understand"], 0, "Es la forma natural y amable de pedir que repitan."),
 q("¿Cómo dices \"Trabajé en una API REST\"?", ["I work in a REST API yesterday", "I worked on a REST API", "I am work a REST API", "I working REST API"], 1, "Pasado simple: worked."),
 q("\"I'm currently learning Spring Boot\" significa…", ["Ya terminé Spring Boot", "Actualmente estoy aprendiendo Spring Boot", "No me gusta Spring Boot", "Enseño Spring Boot"], 1, "currently = actualmente; I'm learning = estoy aprendiendo."),
 q("Para ganar tiempo antes de responder, dices…", ["Let me think for a moment", "Stop", "I don't know nothing", "Next question"], 0, "Es normal y bien visto pensar antes de responder."),
 q("¿Qué frase usas para presentarte como estudiante?", ["I'm a systems engineering student", "I'm study engineer", "I student of systems", "I am students"], 0, "I'm a ... student.")]),

nivel("u7n4", "Enunciados de retos", [
    t("Frases típicas de Coderbyte y HackerRank", "\"return the string\": devuelve la cadena · \"ignore punctuation\": ignora la puntuación · \"if there are two or more words that are the same length, return the first one\": si hay empate, devuelve la primera · \"the input will never be empty\": la entrada nunca estará vacía · \"separated by a colon\": separados por dos puntos · \"assume\": supón."),
    t("Si dudas, mira los ejemplos", "Los ejemplos (Input / Output) no se traducen mal. Si el enunciado no te queda claro, deduce la regla comparando la entrada con la salida."),
], [v("Inglés para leer problemas de programación", "ingles para leer problemas de programacion hackerrank")],
[q("\"Return the largest word in the string\" pide…", ["Devolver la palabra más larga", "Devolver la palabra más corta", "Contar las palabras", "Invertir la frase"], 0, "largest = más grande, aquí la más larga."),
 q("\"The input will always be a positive integer\" significa…", ["La entrada puede ser negativa", "La entrada siempre será un entero positivo", "La entrada es un texto", "No hay entrada"], 1, "always = siempre; integer = entero."),
 q("\"Separate the hours and minutes with a colon\" pide usar…", [";", ":", ",", "."], 1, "colon = dos puntos; semicolon = punto y coma."),
 q("\"Ignore punctuation\" significa…", ["Cuenta los signos", "No tengas en cuenta los signos de puntuación", "Borra las letras", "Usa mayúsculas"], 1, "ignore = ignorar; punctuation = puntuación."),
 q("\"If two words have the same length, return the first one\" quiere decir…", ["Devuelve la última", "Si hay empate, devuelve la primera", "Devuelve las dos", "Devuelve null"], 1, "same length = misma longitud; the first one = la primera.")]),
]))

data = dict(version=2, unidades=U)
json.dump(data, open(sys.argv[1], "w", encoding="utf-8"), ensure_ascii=False, indent=1)
n_niv = sum(len(u["niveles"]) for u in U)
n_ret = sum(len(n["retos"]) for u in U for n in u["niveles"])
n_q = sum(len(n["quiz"]) for u in U for n in u["niveles"])
print(f"{len(U)} unidades, {n_niv} niveles, {n_ret} retos, {n_q} preguntas")
