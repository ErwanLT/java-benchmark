#!/usr/bin/env bash
# Construit les artefacts JVM des trois frameworks, et relève durée de build et taille.
# Usage : bench/build.sh [springboot|quarkus|struts ...] — sortie : bench/results/build.csv
set -euo pipefail
cd "$(dirname "$0")/.."
MVN=${MVN:-mvn}
OUT=bench/results/build.csv
mkdir -p bench/results
[[ -f $OUT ]] || echo "framework,build_s,artifact_bytes,artifact" > $OUT

artifact() {
  case "$1" in
    springboot) echo springboot-benchmark/target/springboot-benchmark-0.0.1-SNAPSHOT.jar ;;
    quarkus)    echo quarkus-benchmark/target/quarkus-app ;;
    struts)     echo struts-benchmark/target/struts-benchmark.war ;;
  esac
}

size_of() { if [[ -d $1 ]]; then du -sk "$1" | awk '{print $1*1024}'; else stat -f %z "$1"; fi; }

FRAMEWORKS=("$@")
[[ ${#FRAMEWORKS[@]} -gt 0 ]] || FRAMEWORKS=(springboot quarkus struts)
for fw in "${FRAMEWORKS[@]}"; do
  echo ">>> build $fw"
  start=$(date +%s)
  $MVN -q -B -DskipTests -pl $fw-benchmark clean package
  end=$(date +%s)
  a=$(artifact $fw)
  echo "$fw,$((end-start)),$(size_of "$a"),$a" | tee -a $OUT
  # On garde une copie de l'artefact : le build suivant fait un clean.
  mkdir -p bench/artifacts/$fw
  rm -rf bench/artifacts/$fw/*
  cp -R "$a" bench/artifacts/$fw/
done

# Struts tourne dans un Jetty embarqué (bench/jetty), hors durée de build mesurée.
if [[ " ${FRAMEWORKS[*]} " == *" struts "* ]]; then
  echo ">>> lanceur Jetty pour Struts"
  $MVN -q -B -f bench/jetty/pom.xml clean package
  mkdir -p bench/artifacts/struts/lib
  cp bench/jetty/target/lib/*.jar bench/jetty/target/bench-jetty-1.0-SNAPSHOT.jar bench/artifacts/struts/lib/
fi
