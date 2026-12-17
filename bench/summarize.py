#!/usr/bin/env python3
"""Agrège bench/results/*.csv en tableaux Markdown (moyenne et médiane sur les itérations)."""
import csv
import statistics
from pathlib import Path

RESULTS = Path(__file__).parent / "results"
FRAMEWORKS = [("springboot", "Spring Boot"), ("quarkus", "Quarkus"), ("micronaut", "Micronaut")]
MODES = ["jvm", "native"]
METRICS = [
    ("startup_ms", "Démarrage (ms)"),
    ("cold_ms", "Premier appel (ms)"),
    ("mean_ms", "Latence moyenne (ms)"),
    ("p95_ms", "P95 (ms)"),
    ("req_per_s", "Débit (req/s)"),
    ("rss_idle_mb", "RSS au repos (Mo)"),
    ("rss_load_mb", "RSS après charge (Mo)"),
]


def load(fw, mode):
    path = RESULTS / f"{fw}-{mode}.csv"
    if not path.exists():
        return None
    with path.open() as f:
        return list(csv.DictReader(f))


def fmt(value):
    return f"{value:,.0f}".replace(",", " ") if value >= 100 else f"{value:.2f}".replace(".", ",")


def main():
    rows = {(fw, mode): load(fw, mode) for fw, _ in FRAMEWORKS for mode in MODES}
    for key, label in METRICS:
        print(f"### {label}\n")
        print("| Framework | JVM moyenne | JVM médiane | Natif moyenne | Natif médiane |")
        print("|---|---|---|---|---|")
        for fw, name in FRAMEWORKS:
            cells = []
            for mode in MODES:
                data = rows[(fw, mode)]
                if not data:
                    cells += ["-", "-"]
                    continue
                values = [float(r[key]) for r in data]
                cells += [fmt(statistics.mean(values)), fmt(statistics.median(values))]
            print(f"| {name} | " + " | ".join(cells) + " |")
        print()

    build = RESULTS / "build.csv"
    if build.exists():
        print("### Build et artefact\n")
        print("| Framework | Mode | Durée du build (s) | Taille (Mo) |")
        print("|---|---|---|---|")
        with build.open() as f:
            for r in csv.DictReader(f):
                name = dict(FRAMEWORKS)[r["framework"]]
                size = int(r["artifact_bytes"]) / 1024 / 1024
                print(f"| {name} | {r['mode']} | {r['build_s']} | {size:.1f} |".replace(".", ","))


if __name__ == "__main__":
    main()
