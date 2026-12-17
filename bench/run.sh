#!/usr/bin/env bash
# Mesure un framework dans un mode donné, sur N itérations (JVM relancée à chaque fois).
# Usage : bench/run.sh <springboot|quarkus|micronaut> <jvm|native> [iterations=10]
# Prérequis : bench/build.sh (artefacts copiés dans bench/artifacts/).
# Sortie : bench/results/<framework>-<mode>.csv
set -euo pipefail
cd "$(dirname "$0")/.."
FW=$1; MODE=$2; N=${3:-10}
PORT=8080
URL=http://localhost:$PORT/articles/1
OUT=bench/results/$FW-$MODE.csv
A=bench/artifacts/$FW-$MODE

case "$FW-$MODE" in
  springboot-jvm)    CMD=(java -jar $A/springboot-benchmark-0.0.1-SNAPSHOT.jar) ;;
  springboot-native) CMD=($A/springboot-benchmark) ;;
  quarkus-jvm)       CMD=(java -jar $A/quarkus-app/quarkus-run.jar) ;;
  quarkus-native)    CMD=($A/quarkus-benchmark-1.0-SNAPSHOT-runner) ;;
  micronaut-jvm)     CMD=(java -jar $A/micronaut-benchmark-0.0.1-SNAPSHOT.jar) ;;
  micronaut-native)  CMD=($A/micronaut-benchmark) ;;
  *) echo "combinaison inconnue : $FW $MODE" >&2; exit 2 ;;
esac

rss_mb() { ps -o rss= -p "$1" | awk '{printf "%.1f", $1/1024}'; }
port_free() { ! lsof -ti :$PORT >/dev/null 2>&1; }

port_free || { echo "le port $PORT est déjà pris" >&2; exit 1; }
echo "iteration,startup_ms,cold_ms,rss_idle_mb,mean_ms,p50_ms,p95_ms,p99_ms,req_per_s,errors,rss_load_mb" > $OUT

# Lancement à vide, non mesuré : macOS inspecte un exécutable neuf à son premier lancement
# (plus d'une seconde de pénalité sur un binaire natif), et les caches disque se remplissent.
read -r PID _ < <(bench/start.pl $PORT /tmp/bench-$FW-$MODE.log "${CMD[@]}")
kill $PID; while kill -0 $PID 2>/dev/null; do sleep 0.1; done
until port_free; do sleep 0.1; done

for i in $(seq 1 "$N"); do
  # Démarrage : du lancement du processus à la première connexion TCP acceptée.
  if ! read -r PID startup < <(bench/start.pl $PORT /tmp/bench-$FW-$MODE.log "${CMD[@]}"); then
    echo "démarrage en échec (itération $i), voir /tmp/bench-$FW-$MODE.log" >&2; exit 1
  fi
  trap 'kill $PID 2>/dev/null || true' EXIT

  # Premier appel métier : JSON, Hibernate et requêtes SQL encore froids.
  cold=$(curl -s -o /dev/null -w '%{time_total}' $URL | awk '{printf "%.1f", $1*1000}')
  sleep 2
  rss_idle=$(rss_mb $PID)

  # Latence à chaud : 2000 requêtes de chauffe, 5000 mesurées, une par une.
  latency=$(java bench/LoadClient.java latency $URL 2000 5000)
  # Débit : 20 000 requêtes sur 50 connexions parallèles, puis mémoire après la charge.
  throughput=$(java bench/LoadClient.java throughput $URL 20000 50)
  rss_load=$(rss_mb $PID)

  echo "$i,$startup,$cold,$rss_idle,$latency,$throughput,$rss_load" | tee -a $OUT
  kill $PID
  while kill -0 $PID 2>/dev/null; do sleep 0.1; done
  trap - EXIT
  until port_free; do sleep 0.1; done
done
