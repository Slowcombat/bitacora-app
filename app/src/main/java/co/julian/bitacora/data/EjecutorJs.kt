package co.julian.bitacora.data

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.coroutines.resume

/**
 * Ejecuta JavaScript del estudiante en el celular, dentro de un WebView oculto y un Web Worker,
 * con un tiempo límite para que un ciclo infinito no congele la app. Compara como Coderbyte:
 * String(obtenido) === String(esperado).
 */
object EjecutorJs {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }
    private const val LIMITE_MS = 4000L

    private fun cadenaJs(s: String) = json.encodeToString(JsonPrimitive.serializer(), JsonPrimitive(s)).replace("</", "<\\/")

    private fun pagina(r: Reto, codigo: String): String {
        val tests = json.encodeToString(JsonArray.serializer(), JsonArray(r.tests.map { c ->
            kotlinx.serialization.json.buildJsonObject {
                put("args", JsonArray(c.args))
                put("esperado", c.esperado)
            }
        })).replace("</", "<\\/")
        // El worker recibe el código como texto y lo evalúa; así un error de sintaxis se puede reportar.
        val worker = """
self.onmessage = function (ev) {
  var d = ev.data, res = [], fn = null;
  var readline = function () { return ""; };
  var logs = [];
  console.log = function () { logs.push(Array.prototype.slice.call(arguments).join(" ")); };
  try {
    fn = new Function("readline", "console", d.codigo + "\n;return (typeof " + d.funcion + " === 'function') ? " + d.funcion + " : null;")(readline, console);
  } catch (e) {
    self.postMessage(JSON.stringify({ error: String(e && e.message || e) })); return;
  }
  if (!fn) { self.postMessage(JSON.stringify({ error: "No encontré la función " + d.funcion + ". No le cambies el nombre." })); return; }
  for (var i = 0; i < d.tests.length; i++) {
    var t = d.tests[i];
    try {
      var o = fn.apply(null, t.args);
      var esp = t.esperado;
      var ok = Array.isArray(esp) ? JSON.stringify(o) === JSON.stringify(esp) : String(o) === String(esp);
      res.push({ ok: ok, obtenido: (o === undefined ? "undefined" : (typeof o === "object" ? JSON.stringify(o) : String(o))) });
    } catch (e) {
      res.push({ ok: false, obtenido: "error", error: String(e && e.message || e) });
    }
  }
  self.postMessage(JSON.stringify({ casos: res }));
};
""".trimIndent()
        return """
<!DOCTYPE html><html><body><script>
(function () {
  var fuente = ${cadenaJs(worker)};
  var w;
  try {
    w = new Worker(URL.createObjectURL(new Blob([fuente], { type: "application/javascript" })));
  } catch (e) { Android.resultado(JSON.stringify({ error: "No se pudo iniciar el ejecutor: " + e.message })); return; }
  var listo = false;
  var tope = setTimeout(function () {
    if (listo) return; listo = true; w.terminate();
    Android.resultado(JSON.stringify({ error: "Tu código tardó más de ${LIMITE_MS / 1000} segundos. ¿Hay un ciclo infinito?" }));
  }, $LIMITE_MS);
  w.onmessage = function (ev) { if (listo) return; listo = true; clearTimeout(tope); w.terminate(); Android.resultado(ev.data); };
  w.onerror = function (ev) { if (listo) return; listo = true; clearTimeout(tope); Android.resultado(JSON.stringify({ error: ev.message || "Error al ejecutar" })); ev.preventDefault(); };
  w.postMessage({ codigo: ${cadenaJs(codigo)}, funcion: ${cadenaJs(r.funcion)}, tests: $tests });
})();
</script></body></html>
""".trimIndent()
    }

    @SuppressLint("SetJavaScriptEnabled", "JavascriptInterface")
    suspend fun ejecutar(ctx: Context, r: Reto, codigo: String): Revision = withContext(Dispatchers.Main) {
        val crudo: String = suspendCancellableCoroutine { cont ->
            val web = WebView(ctx.applicationContext)
            val handler = Handler(Looper.getMainLooper())
            var terminado = false
            fun acabar(texto: String) {
                if (terminado) return
                terminado = true
                handler.post {
                    web.stopLoading()
                    web.destroy()
                }
                if (cont.isActive) cont.resume(texto)
            }
            web.settings.javaScriptEnabled = true
            web.addJavascriptInterface(object {
                @JavascriptInterface
                fun resultado(t: String) = handler.post { acabar(t) }
            }, "Android")
            // Respaldo por si el WebView no responde.
            handler.postDelayed({ acabar("{\"error\":\"El ejecutor no respondió. Intenta de nuevo.\"}") }, LIMITE_MS + 4000)
            cont.invokeOnCancellation { handler.post { acabar("{}") } }
            web.loadDataWithBaseURL("https://bitacora.local/", pagina(r, codigo), "text/html", "utf-8", null)
        }
        interpretar(r, crudo)
    }

    private fun interpretar(r: Reto, crudo: String): Revision {
        val o = try {
            json.parseToJsonElement(crudo).jsonObject
        } catch (e: Exception) {
            return Revision(emptyList(), "No pude leer el resultado del ejecutor.")
        }
        val error = o["error"]?.jsonPrimitive?.contentOrNull
        if (error != null) return Revision(emptyList(), error)
        val arr = o["casos"]?.jsonArray ?: JsonArray(emptyList())
        val casos = r.tests.mapIndexed { i, c ->
            val x = arr.getOrNull(i)?.jsonObject
            ResultadoCaso(
                entrada = Niveles.entrada(c),
                esperado = Niveles.texto(c.esperado),
                obtenido = x?.get("obtenido")?.jsonPrimitive?.contentOrNull ?: "?",
                ok = x?.get("ok")?.jsonPrimitive?.booleanOrNull ?: false,
                error = x?.get("error")?.jsonPrimitive?.contentOrNull.orEmpty(),
            )
        }
        return Revision(casos)
    }
}
