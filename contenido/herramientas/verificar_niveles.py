import json, subprocess, os, tempfile, sys
d = json.load(open("niveles.json", encoding="utf-8"))
retos = [r for u in d["unidades"] for n in u["niveles"] for r in n["retos"] if r.get("tipo", "codigo") != "sql"]
def norm(x):
    if isinstance(x, bool): return "true" if x else "false"
    return str(x)
fallos = 0
# JavaScript: misma comparación que hará la app (String(a) === String(b))
for r in retos:
    js = r["soluciones"]["js"] + "\nconst T=" + json.dumps(r["tests"]) + ";\nlet ok=0;for(const t of T){const o=" + r["funcion"] + "(...t.args); if(String(o)===String(t.esperado)) ok++; else console.log('FALLA', JSON.stringify(t.args), o, t.esperado);}\nconsole.log(ok+'/'+T.length);"
    out = subprocess.run(["node", "-e", js], capture_output=True, text=True).stdout.strip()
    if not out.endswith(f"{len(r['tests'])}/{len(r['tests'])}"): fallos += 1; print("JS", r["id"], out)
# Python
for r in retos:
    py = r["soluciones"]["python"] + "\nT=" + repr([(t["args"], t["esperado"]) for t in r["tests"]]) + f"\nok=0\nfor a,e in T:\n    o={r['funcion']}(*a)\n    n=lambda x: ('true' if x else 'false') if isinstance(x,bool) else str(x)\n    if n(o)==n(e): ok+=1\n    else: print('FALLA',a,o,e)\nprint(f'{{ok}}/{{len(T)}}')"
    out = subprocess.run(["python3", "-c", py], capture_output=True, text=True)
    res = (out.stdout + out.stderr).strip()
    if not res.endswith(f"{len(r['tests'])}/{len(r['tests'])}"): fallos += 1; print("PY", r["id"], res)
# Java
def lit(v, tipo):
    if tipo == "String": return json.dumps(v)
    if tipo == "boolean": return "true" if v else "false"
    if tipo == "int[]": return "new int[]{" + ",".join(map(str, v)) + "}"
    if tipo == "long": return f"{v}L"
    return str(v)
for r in retos:
    calls = []
    for t in r["tests"]:
        args = ",".join(lit(a, p["tipo"]) for a, p in zip(t["args"], r["params"]))
        calls.append(f'if (String.valueOf({r["funcion"]}({args})).equals({json.dumps(norm(t["esperado"]))})) ok++; else System.out.println("FALLA " + {json.dumps(json.dumps(t["args"]))});')
    src = "import java.util.*;\npublic class Main {\n" + r["soluciones"]["java"] + "\npublic static void main(String[] x){int ok=0;\n" + "\n".join(calls) + f'\nSystem.out.println(ok+"/{len(r["tests"])}");}}\n}}'
    dd = tempfile.mkdtemp(dir="verif")
    open(os.path.join(dd, "Main.java"), "w").write(src)
    c = subprocess.run(["javac", "Main.java"], cwd=dd, capture_output=True, text=True)
    if c.returncode: fallos += 1; print("JAVA compile", r["id"], c.stderr[-800:]); continue
    out = subprocess.run(["java", "-cp", ".", "Main"], cwd=dd, capture_output=True, text=True).stdout.strip()
    if not out.endswith(f"{len(r['tests'])}/{len(r['tests'])}"): fallos += 1; print("JAVA", r["id"], out)
print("retos:", len(retos), "fallos:", fallos)
