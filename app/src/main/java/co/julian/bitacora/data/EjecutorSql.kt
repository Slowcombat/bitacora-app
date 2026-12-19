package co.julian.bitacora.data

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Base64
import android.webkit.JavascriptInterface
import android.webkit.WebView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.coroutines.resume

/**
 * Ejecuta SQL de verdad en el celular con sql.js (SQLite compilado a WebAssembly, licencia MIT),
 * empaquetado en assets/sql. Compara el resultado de la consulta del estudiante con el de la solución.
 */
object EjecutorSql {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }
    private var libreria: String? = null
    private var wasm64: String? = null

    private fun cad(s: String) = json.encodeToString(JsonPrimitive.serializer(), JsonPrimitive(s)).replace("</", "<\\/")

    private fun cargar(ctx: Context) {
        if (libreria == null) libreria = ctx.assets.open("sql/sql-wasm.js").bufferedReader().use { it.readText() }.replace("</", "<\\/")
        if (wasm64 == null) wasm64 = Base64.encodeToString(ctx.assets.open("sql/sql-wasm.wasm").use { it.readBytes() }, Base64.NO_WRAP)
    }

    private fun pagina(r: Reto, consulta: String): String = """
<!DOCTYPE html><html><body>
<script>${libreria}</script>
<script>
(function () {
  function fin(o) { Android.resultado(JSON.stringify(o)); }
  try {
    var b = atob("${wasm64}"), bytes = new Uint8Array(b.length);
    for (var i = 0; i < b.length; i++) bytes[i] = b.charCodeAt(i);
    initSqlJs({ wasmBinary: bytes }).then(function (SQL) {
      function correr(q) {
        var db = new SQL.Database();
        try { db.run(${cad(r.sqlSetup)}); var res = db.exec(q); return res.length ? res[res.length - 1] : { columns: [], values: [] }; }
        finally { db.close(); }
      }
      function tabla(t) {
        var filas = t.values.slice(0, 25).map(function (f) { return f.map(function (v) { return v === null ? "NULL" : String(v); }).join(" | "); });
        return (t.columns.join(" | ") || "(sin columnas)") + "\n" + (filas.join("\n") || "(sin filas)") + (t.values.length > 25 ? "\n…" : "");
      }
      function norm(t) { return t.values.map(function (f) { return JSON.stringify(f.map(function (v) { return v === null ? null : String(v); })); }); }
      var esperado = correr(${cad(r.sqlSolucion)}), obtenido;
      try { obtenido = correr(${cad(consulta)}); }
      catch (e) { fin({ error: "Error de SQL: " + (e && e.message || e), esperado: tabla(esperado) }); return; }
      var a = norm(esperado), c = norm(obtenido);
      if (!${r.ordenImporta}) { a.sort(); c.sort(); }
      var ok = a.length === c.length && a.every(function (x, i) { return x === c[i]; });
      fin({ ok: ok, esperado: tabla(esperado), obtenido: tabla(obtenido), filas: obtenido.values.length, columnas: obtenido.columns.length, columnasEsperadas: esperado.columns.length });
    }).catch(function (e) { fin({ error: "No se pudo iniciar SQLite: " + e }); });
  } catch (e) { fin({ error: "No se pudo iniciar SQLite: " + e }); }
})();
</script></body></html>
""".trimIndent()

    @SuppressLint("SetJavaScriptEnabled", "JavascriptInterface")
    suspend fun ejecutar(ctx: Context, r: Reto, consulta: String): Revision {
        withContext(Dispatchers.IO) { cargar(ctx) }
        val crudo = withContext(Dispatchers.Main) {
            suspendCancellableCoroutine<String> { cont ->
                val web = WebView(ctx.applicationContext)
                val handler = Handler(Looper.getMainLooper())
                var terminado = false
                fun acabar(texto: String) {
                    if (terminado) return
                    terminado = true
                    handler.post { web.stopLoading(); web.destroy() }
                    if (cont.isActive) cont.resume(texto)
                }
                web.settings.javaScriptEnabled = true
                web.addJavascriptInterface(object {
                    @JavascriptInterface
                    fun resultado(t: String) = handler.post { acabar(t) }
                }, "Android")
                handler.postDelayed({ acabar("{\"error\":\"SQLite no respondió. Intenta de nuevo.\"}") }, 15_000)
                cont.invokeOnCancellation { handler.post { acabar("{}") } }
                web.loadDataWithBaseURL("https://bitacora.local/", pagina(r, consulta), "text/html", "utf-8", null)
            }
        }
        val o = try { json.parseToJsonElement(crudo).jsonObject } catch (e: Exception) { return Revision(emptyList(), "No pude leer el resultado.") }
        val esperado = o["esperado"]?.jsonPrimitive?.contentOrNull.orEmpty()
        o["error"]?.jsonPrimitive?.contentOrNull?.let { err ->
            return Revision(emptyList(), err, comentario = if (esperado.isNotBlank()) "Resultado esperado:\n$esperado" else "")
        }
        val ok = o["ok"]?.jsonPrimitive?.booleanOrNull ?: false
        val cols = o["columnas"]?.jsonPrimitive?.contentOrNull?.toIntOrNull() ?: 0
        val colsEsp = o["columnasEsperadas"]?.jsonPrimitive?.contentOrNull?.toIntOrNull() ?: 0
        val comentario = when {
            ok -> ""
            cols != colsEsp -> "Tu consulta devuelve $cols columna(s) y se esperaban $colsEsp."
            r.ordenImporta -> "Revisa los filtros y el orden (ORDER BY)."
            else -> "Las filas no coinciden: revisa el WHERE, el JOIN o el GROUP BY."
        }
        return Revision(
            listOf(ResultadoCaso("tu consulta", esperado, o["obtenido"]?.jsonPrimitive?.contentOrNull.orEmpty(), ok)),
            comentario = comentario,
        )
    }
}
