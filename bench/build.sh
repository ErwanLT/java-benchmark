#!/usr/bin/env bash
# Construit les artefacts JVM et natifs des trois frameworks, et relève durée de build et taille.
# Usage : bench/build.sh [springboot|quarkus|micronaut ...] — sortie : bench/results/build.csv
set -euo pipefail
cd "$(dirname "$0")/.."
MVN=${MVN:-mvn}
OUT=bench/results/build.csv
mkdir -p bench/results
[[ -f $OUT ]] || echo "framework,mode,build_s,artifact_bytes,artifact" > $OUT

artifact() {
  case "$1-$2" in
    springboot-jvm)    echo springboot-benchmark/target/springboot-benchmark-0.0.1-SNAPSHOT.jar ;;
    springboot-native) echo springboot-benchmark/target/springboot-benchmark ;;
    quarkus-jvm)       echo quarkus-benchmark/target/quarkus-app ;;
    quarkus-native)    echo quarkus-benchmark/target/quarkus-benchmark-1.0-SNAPSHOT-runner ;;
    micronaut-jvm)     echo micronaut-benchmark/target/micronaut-benchmark-0.0.1-SNAPSHOT.jar ;;
    micronaut-native)  echo micronaut-benchmark/target/micronaut-benchmark ;;
  esac
}

build_cmd() {
  case "$1-$2" in
    springboot-jvm)    echo "$MVN -q -B -DskipTests -pl springboot-benchmark clean package" ;;
    springboot-native) echo "$MVN -q -B -DskipTests -pl springboot-benchmark -Pnative clean native:compile" ;;
    quarkus-jvm)       echo "$MVN -q -B -DskipTests -pl quarkus-benchmark clean package" ;;
    quarkus-native)    echo "$MVN -q -B -DskipTests -pl quarkus-benchmark -Dnative clean package" ;;
    micronaut-jvm)     echo "$MVN -q -B -DskipTests -pl micronaut-benchmark clean package" ;;
    micronaut-native)  echo "$MVN -q -B -DskipTests -pl micronaut-benchmark -Dpackaging=native-image clean package" ;;
  esac
}

size_of() { if [[ -d $1 ]]; then du -sk "$1" | awk '{print $1*1024}'; else stat -f %z "$1"; fi; }

FRAMEWORKS=("$@")
[[ ${#FRAMEWORKS[@]} -gt 0 ]] || FRAMEWORKS=(springboot quarkus micronaut)
for fw in "${FRAMEWORKS[@]}"; do
  for mode in jvm native; do
    echo ">>> build $fw $mode"
    start=$(date +%s)
    eval "$(build_cmd $fw $mode)"
    end=$(date +%s)
    a=$(artifact $fw $mode)
    echo "$fw,$mode,$((end-start)),$(size_of "$a"),$a" | tee -a $OUT
    # On garde une copie de l'artefact : le build suivant fait un clean.
    mkdir -p bench/artifacts/$fw-$mode
    rm -rf bench/artifacts/$fw-$mode/*
    cp -R "$a" bench/artifacts/$fw-$mode/
  done
done
