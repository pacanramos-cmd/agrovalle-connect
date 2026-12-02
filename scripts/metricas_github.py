#!/usr/bin/env python3
"""Genera las métricas ágiles del Tercer Corte a partir de los datos reales de GitHub.

Uso (necesita Python 3.9+, matplotlib y la CLI `gh` con sesión iniciada: `gh auth login`):

    python scripts/metricas_github.py --repo pacanramos-cmd/agrovalle-connect

Salidas:
    docs/metrics/img/velocity.png      Velocity Chart (de docs/metrics/velocity.csv)
    docs/metrics/img/cfd.png           Diagrama de flujo acumulado (CFD)
    docs/metrics/img/lead_cycle.png    Lead time y Cycle time por tarjeta
    docs/metrics/resultados-automaticos.md   tablas con los números, para pegar en sprint-metrics-corte3.md

Definiciones (se declaran en el reporte para que se puedan defender):
    Lead time   = cierre de la issue - creación de la issue.
    Cycle time  = fusión del Pull Request - apertura del Pull Request (el PR se abre al empezar a trabajar y se
                  fusiona al terminar: aproxima "In progress -> Done").
    CFD         = por día, issues acumuladas creadas (backlog total) frente a cerradas (Done).
Los gráficos oficiales de GitHub Projects -> Insights (Burndown, CFD del tablero) se adjuntan además como capturas.
"""
import argparse
import csv
import json
import statistics
import subprocess
import sys
from datetime import datetime, timedelta, timezone
from pathlib import Path

import matplotlib

matplotlib.use("Agg")
import matplotlib.pyplot as plt  # noqa: E402


def gh_json(ruta):
    salida = subprocess.run(["gh", "api", "--paginate", ruta], capture_output=True, text=True, check=False)
    if salida.returncode != 0:
        sys.exit("Error al llamar a gh (¿hizo `gh auth login`?):\n" + salida.stderr)
    texto = salida.stdout.strip()
    # --paginate concatena arreglos JSON: ][ -> ,
    return json.loads(texto.replace("][", ","))


def fecha(texto):
    return datetime.fromisoformat(texto.replace("Z", "+00:00")) if texto else None


def dias(a, b):
    return (b - a).total_seconds() / 86400


def resumen(valores):
    if not valores:
        return "sin datos", "sin datos", 0
    return f"{statistics.mean(valores):.1f}", f"{statistics.median(valores):.1f}", len(valores)


def velocity(csv_ruta, destino):
    filas = []
    with open(csv_ruta, encoding="utf-8") as f:
        for fila in csv.DictReader(f):
            if fila["comprometidos"].strip() != "" and fila["completados"].strip() != "":
                filas.append((fila["sprint"], int(fila["comprometidos"]), int(fila["completados"])))
    if not filas:
        return None
    etiquetas = [x[0] for x in filas]
    ancho = 0.38
    posiciones = range(len(filas))
    fig, ax = plt.subplots(figsize=(7, 4))
    ax.bar([p - ancho / 2 for p in posiciones], [x[1] for x in filas], ancho, label="Comprometidos", color="#9bb7d4")
    ax.bar([p + ancho / 2 for p in posiciones], [x[2] for x in filas], ancho, label="Completados (cumplen DoD)",
           color="#2e7d32")
    promedio = statistics.mean(x[2] for x in filas)
    ax.axhline(promedio, color="#c62828", linestyle="--", label=f"Velocidad promedio: {promedio:.1f} SP")
    ax.set_xticks(list(posiciones))
    ax.set_xticklabels(etiquetas)
    ax.set_ylabel("Story Points")
    ax.set_title("Velocity Chart - AgroValle Connect")
    ax.legend()
    fig.tight_layout()
    fig.savefig(destino, dpi=150)
    plt.close(fig)
    return promedio


def cfd(issues, destino):
    creadas = sorted(fecha(i["created_at"]) for i in issues)
    cerradas = sorted(fecha(i["closed_at"]) for i in issues if i.get("closed_at"))
    if not creadas:
        return
    inicio = creadas[0].date()
    fin = max([creadas[-1]] + cerradas).date() + timedelta(days=1)
    dia, ejes_x, hechas, abiertas = inicio, [], [], []
    while dia <= fin:
        limite = datetime(dia.year, dia.month, dia.day, 23, 59, 59, tzinfo=timezone.utc)
        n_creadas = sum(1 for c in creadas if c <= limite)
        n_cerradas = sum(1 for c in cerradas if c <= limite)
        ejes_x.append(dia)
        hechas.append(n_cerradas)
        abiertas.append(n_creadas - n_cerradas)
        dia += timedelta(days=1)
    fig, ax = plt.subplots(figsize=(8, 4))
    ax.stackplot(ejes_x, hechas, abiertas, labels=["Done (cerradas)", "Backlog / En proceso (abiertas)"],
                 colors=["#2e7d32", "#9bb7d4"])
    ax.set_ylabel("Tarjetas acumuladas")
    ax.set_title("Diagrama de flujo acumulado (CFD)")
    ax.legend(loc="upper left")
    fig.autofmt_xdate()
    fig.tight_layout()
    fig.savefig(destino, dpi=150)
    plt.close(fig)


def barras(valores, titulo, etiqueta, ax):
    ax.bar(range(len(valores)), valores, color="#5c7ea3")
    ax.set_title(titulo)
    ax.set_xlabel(etiqueta)
    ax.set_ylabel("Días")


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--repo", required=True, help="propietario/repositorio, p. ej. pacanramos-cmd/agrovalle-connect")
    ap.add_argument("--issues-json", help="(pruebas) archivo JSON con issues en lugar de llamar a gh")
    ap.add_argument("--pulls-json", help="(pruebas) archivo JSON con pull requests en lugar de llamar a gh")
    ap.add_argument("--salida", default="docs/metrics", help="carpeta de salida")
    args = ap.parse_args()

    salida = Path(args.salida)
    (salida / "img").mkdir(parents=True, exist_ok=True)

    if args.issues_json:
        todas = json.loads(Path(args.issues_json).read_text(encoding="utf-8"))
    else:
        todas = gh_json(f"repos/{args.repo}/issues?state=all&per_page=100")
    issues = [i for i in todas if "pull_request" not in i]
    if args.pulls_json:
        pulls = json.loads(Path(args.pulls_json).read_text(encoding="utf-8"))
    else:
        pulls = gh_json(f"repos/{args.repo}/pulls?state=all&per_page=100")

    lead = [dias(fecha(i["created_at"]), fecha(i["closed_at"])) for i in issues if i.get("closed_at")]
    cycle = [dias(fecha(p["created_at"]), fecha(p["merged_at"])) for p in pulls if p.get("merged_at")]

    prom_vel = velocity(salida / "velocity.csv", salida / "img" / "velocity.png")
    cfd(issues, salida / "img" / "cfd.png")

    fig, (a1, a2) = plt.subplots(1, 2, figsize=(10, 4))
    barras(lead, "Lead time por issue cerrada", "Issue (orden de cierre)", a1)
    barras(cycle, "Cycle time por Pull Request fusionado", "PR (orden de apertura)", a2)
    fig.tight_layout()
    fig.savefig(salida / "img" / "lead_cycle.png", dpi=150)
    plt.close(fig)

    lm, lmed, ln = resumen(lead)
    cm, cmed, cn = resumen(cycle)
    cerradas = sum(1 for i in issues if i.get("closed_at"))
    texto = f"""# Resultados automáticos de métricas ({datetime.now().strftime('%Y-%m-%d')})

Fuente: API de GitHub del repositorio `{args.repo}` (issues y Pull Requests reales). Generado con `scripts/metricas_github.py`.

| Métrica | Promedio (días) | Mediana (días) | Muestra |
|---|---|---|---|
| Lead time (creación -> cierre de la issue) | {lm} | {lmed} | {ln} issues cerradas |
| Cycle time (apertura -> fusión del PR) | {cm} | {cmed} | {cn} PR fusionados |

Throughput total: {cerradas} issues cerradas de {len(issues)} creadas.
Velocidad promedio (de `velocity.csv`): {'sin datos' if prom_vel is None else f'{prom_vel:.1f} Story Points por sprint'}.

![Velocity Chart](img/velocity.png)

![CFD](img/cfd.png)

![Lead y Cycle time](img/lead_cycle.png)
"""
    (salida / "resultados-automaticos.md").write_text(texto, encoding="utf-8")
    print(texto)


if __name__ == "__main__":
    main()
