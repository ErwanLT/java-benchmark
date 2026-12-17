# Benchmark JVM vs natif : Spring Boot, Quarkus, Micronaut

Scripts du second article. Ils mesurent les trois implémentations de la même API (auteurs/articles, H2 en mémoire)
en mode JVM et en binaire natif GraalVM.

## Prérequis

- GraalVM CE 25.0.2 (`java` et `native-image` dans le `PATH`)
- Maven 3.9 (`MVN=/chemin/vers/mvn` si `mvn` n'est pas dans le `PATH`)
- `curl`, `jq`, `perl`, `python3`

## Étapes

```bash
bench/build.sh                     # 6 artefacts → bench/artifacts/, durée et taille → bench/results/build.csv
bench/smoke.sh                     # contre une application lancée : 6 routes, même JSON partout
bench/run.sh quarkus native 10     # 10 itérations → bench/results/quarkus-native.csv
python3 bench/summarize.py         # tableaux Markdown moyenne / médiane
```

## Ce qui est mesuré, à chaque itération

| Colonne | Mesure |
|---|---|
| `startup_ms` | du lancement du processus à la première connexion TCP acceptée sur le port 8080 (`start.pl`, un seul processus pour le lancement et le poll) |
| `cold_ms` | premier `GET /articles/1` (JSON, Hibernate et SQL encore froids), mesuré par `curl` |
| `rss_idle_mb` | mémoire résidente 2 s après le premier appel |
| `mean_ms`, `p50_ms`, `p95_ms`, `p99_ms` | 5 000 `GET /articles/1` séquentiels après 2 000 de chauffe (`LoadClient.java`, chrono à la nanoseconde) |
| `req_per_s`, `errors` | 20 000 `GET /articles/1` sur 50 connexions parallèles |
| `rss_load_mb` | mémoire résidente juste après la charge |

Chaque itération relance le processus. Aucun réglage JVM ou GC : valeurs par défaut.
