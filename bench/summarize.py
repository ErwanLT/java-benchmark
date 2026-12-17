#!/usr/bin/env python3
"""Agrège bench/results/*.csv en tableaux Markdown (moyenne et médiane sur les itérations)."""
import csv
import statistics
from pathlib import Path

RESULTS = Path(__file__).parent / "results"
FRAMEWORKS = [("springboot", "Spring Boot"), ("quarkus", "Quarkus"), ("struts", "Struts 2")]
METRICS = [
    ("startup_ms", "Démarrage (ms)"),
    ("cold_ms", "Premier appel (ms)"),
    ("mean_ms", "Latence moyenne (ms)"),
    ("p95_ms", "P95 (ms)"),
    ("req_per_s", "Débit (req/s)"),
    ("rss_idle_mb", "RSS au repos (Mo)"),
    ("rss_load_mb", "RSS après charge (Mo)"),
]


def load(fw):
    path = RESULTS / f"{fw}.csv"
    if not path.exists():
        return None
    with path.open() as f:
        return list(csv.DictReader(f))


def fmt(value):
    return f"{value:,.0f}".replace(",", " ") if value >= 100 else f"{value:.2f}".replace(".", ",")


def main():
    rows = {fw: load(fw) for fw, _ in FRAMEWORKS}
    print("| Mesure | " + " | ".join(f"{name} moy. | {name} méd." for _, name in FRAMEWORKS) + " |")
    print("|---|" + "---|---|" * len(FRAMEWORKS))
    for key, label in METRICS:
        cells = []
        for fw, _ in FRAMEWORKS:
            data = rows[fw]
            if not data:
                cells += ["-", "-"]
                continue
            values = [float(r[key]) for r in data]
            cells += [fmt(statistics.mean(values)), fmt(statistics.median(values))]
        print(f"| {label} | " + " | ".join(cells) + " |")

    build = RESULTS / "build.csv"
    if build.exists():
        print("\n| Framework | Durée du build (s) | Taille (Mo) |")
        print("|---|---|---|")
        with build.open() as f:
            for r in csv.DictReader(f):
                size = int(r["artifact_bytes"]) / 1024 / 1024
                print(f"| {dict(FRAMEWORKS)[r['framework']]} | {r['build_s']} | {size:.1f} |".replace(".", ","))


if __name__ == "__main__":
    main()
