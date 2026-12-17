# Benchmark natif Spring Boot / Quarkus / Micronaut — plan d'implémentation

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Ajouter un module Micronaut iso-fonctionnel, rendre les 3 modules compilables en natif, mesurer JVM vs natif avec un script versionné, et rédiger l'article suite.

**Architecture:** Un module Maven par framework sous le pom parent. Chaque module expose les 6 mêmes routes sur H2 en mémoire avec le même jeu de données. Un script bash `bench/run.sh` construit, lance, mesure et écrit un CSV par framework×mode ; `bench/summarize.sh` agrège moyenne/médiane/P95.

**Tech Stack:** Java 25 (GraalVM CE 25.0.2), Maven 3.9.11, Spring Boot 4.0.6, Quarkus 3.36.0, Micronaut 5.2.10 (Data JPA/Hibernate, Serde, Netty), H2, `ab`, `curl`, `jq`.

**Spec:** `docs/superpowers/specs/2026-12-17-benchmark-natif-design.md`

## Global Constraints
- Java 25 pour les trois modules (JVM et natif), GraalVM CE 25.0.2.
- Même ORM partout : JPA/Hibernate (pas de Micronaut Data JDBC).
- Même schéma et mêmes données : 10 auteurs, 100 articles, IDs 1..10 pour les auteurs.
- Routes identiques : `GET /authors`, `GET /authors/{id}`, `GET /authors/{id}/articles`, `GET /articles`, `GET /articles/{id}`, `POST /articles`.
- Port 8080 pour tous, configurable par `-Dport`/variable via le script.
- Réglages par défaut : pas de flags GC/JVM, pas de PGO, pas de Micronaut AOT au premier passage.

## Review Focus
- JSON de `GET /articles/1` : même forme pour les 3 (champ `author` inclus, pas de boucle `author.articles` infinie) — test de forme dans le smoke test du script.
- `GET /authors/{id}/articles` en natif : lazy loading / proxies Hibernate en natif — smoke test sur cette route en mode natif.
- `POST /articles` en natif : désérialisation d'une entité — smoke test POST en natif.
- Un process qui ne démarre pas ou un port déjà pris ne doit pas produire de chiffres silencieux — le script échoue avec un timeout explicite.
- Process orphelins entre itérations — le script tue le PID et attend la libération du port.

---

### Task 1 : module `micronaut-benchmark`
**Files:** Create `micronaut-benchmark/pom.xml`, `src/main/java/fr/eletutour/micronautbenchmark/{Application,model/Author,model/Article,repository/*,service/*,controller/*}.java`, `src/main/resources/{application.properties,schema.sql→ import via Hibernate ou script init,logback.xml}`. Modify root `pom.xml` (module).
- [ ] Pom : parent `micronaut-parent` 5.2.10, `packaging=${packaging}`, deps netty, serde-jackson, data-hibernate-jpa, jdbc-hikari, h2, logback ; processors serde + data.
- [ ] Entités avec `@Serdeable` ; `Author.articles` exclu du JSON comme dans Spring (Spring sérialise `articles` ? vérifier la forme Spring et aligner).
- [ ] Init des données : même `schema.sql` exécuté au démarrage.
- [ ] Vérif : `mvn -pl micronaut-benchmark package` puis `curl` des 6 routes.
- [ ] Commit.

### Task 2 : profils natifs Spring Boot et Quarkus, Java 25
**Files:** Modify `springboot-benchmark/pom.xml`, `quarkus-benchmark/pom.xml`, root `pom.xml` ; Delete `quarkus-benchmark/.../ExampleResource.java`.
- [ ] Spring : `java.version=25`, plugin `org.graalvm.buildtools:native-maven-plugin` (profil `native` du parent Boot).
- [ ] Quarkus : `maven.compiler.release=25`.
- [ ] Vérif JVM : les 3 jars démarrent et répondent sur les 6 routes.
- [ ] Commit.

### Task 3 : builds natifs
- [ ] `mvn -Pnative native:compile` (Spring), `mvn package -Dnative` (Quarkus), `mvn package -Dpackaging=native-image` (Micronaut). Noter durée et taille.
- [ ] Smoke test natif des 6 routes ; corriger les pièges (hints, réflexion) et les consigner dans `bench/NOTES.md` pour l'article.
- [ ] Commit.

### Task 4 : script de benchmark
**Files:** Create `bench/run.sh`, `bench/summarize.sh`, `bench/README.md`, `bench/results/` (CSV commités).
- [ ] `run.sh <framework> <jvm|native> [iterations=10]` : pour chaque itération, lance l'artefact, horodatage ns, poll `curl /articles/1` jusqu'à 200 (timeout 30 s) → `startup_ms` ; cold call `curl -w %{time_total}` ; RSS repos (`ps -o rss`) ; 1000 req séquentielles mesurées → moyenne + P95 ; `ab -n 20000 -c 50` puis RSS après charge ; kill + attente port libre.
- [ ] Taille artefact et durée build dans un `build.csv`.
- [ ] `summarize.sh` → tableau Markdown moyenne/médiane.
- [ ] Commit.

### Task 5 : mesures + article
- [ ] Lancer les 6 combinaisons, commiter `bench/results`.
- [ ] Article `Back/Java/Spring Boot, Quarkus et Micronaut - le benchmark natif.md` dans le vault (frontmatter `status: Draft`, liens `[[...]]` vers le premier benchmark, le barde, l'épisode 15), mêmes sections que le premier + pièges natifs + coût du build + conclusion.
