# Benchmark JVM : Spring Boot, Quarkus, Struts 2

Scripts du premier article. Ils mesurent les trois implémentations de la même API (auteurs/articles, H2 en mémoire)
en mode JVM. La suite native (Spring Boot, Quarkus, Micronaut) est sur la branche `benchmark-natif`.

## Prérequis

- JDK 21 (`JAVA_HOME`, sinon le `java` du `PATH` ; la version utilisée est affichée au début de `run.sh`)
- Maven 3.9 (`MVN=/chemin/vers/mvn` si `mvn` n'est pas dans le `PATH`)
- `curl`, `jq`, `perl`, `python3`

## Étapes

```bash
bench/build.sh                 # 3 artefacts → bench/artifacts/, durée et taille → bench/results/build.csv
bench/smoke.sh                 # contre une application lancée : 6 routes, même JSON partout
bench/run.sh quarkus 10        # 10 itérations → bench/results/quarkus.csv
python3 bench/summarize.py     # tableau Markdown moyenne / médiane
```

## Ce qui est mesuré, à chaque itération

| Colonne | Mesure |
|---|---|
| `startup_ms` | du lancement de la JVM à la première connexion TCP acceptée sur le port 8080 (`start.pl`, un seul processus pour le lancement et le poll) |
| `cold_ms` | premier `GET /articles/1` (JSON, Hibernate et SQL encore froids), mesuré par `curl` |
| `rss_idle_mb` | mémoire résidente 2 s après le premier appel |
| `mean_ms`, `p50_ms`, `p95_ms`, `p99_ms` | 5 000 `GET /articles/1` séquentiels après 2 000 de chauffe (`LoadClient.java`, chrono à la nanoseconde) |
| `req_per_s`, `errors` | 20 000 `GET /articles/1` sur 50 connexions parallèles |
| `rss_load_mb` | mémoire résidente juste après la charge |

Chaque itération relance la JVM, après un lancement à vide non mesuré. Aucun réglage JVM ou GC : valeurs par défaut.

## Struts et Jetty

Struts est un WAR : il lui faut un conteneur de servlets. `bench/jetty` est un petit lanceur Jetty 12 embarqué
(même version que le `jetty-ee10-maven-plugin` du module), construit par `build.sh`. Il remplace `jetty:run-war`,
qui ferait entrer le démarrage de Maven dans la mesure.

Le lanceur n'ouvre le port qu'une fois l'application déployée. Par défaut, Jetty ouvre son socket avant le déploiement :
le système accepte alors des connexions TCP pendant que Struts démarre encore, et la mesure du démarrage tombe à
une centaine de millisecondes sans rien signifier. Spring Boot et Quarkus, eux, n'ouvrent leur port qu'une fois prêts.
