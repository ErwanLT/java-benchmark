# Benchmark natif : Spring Boot / Quarkus / Micronaut — design

## Intention
Suite de l'article « Spring Boot, Quarkus et Struts 2 : benchmark comparatif ». On ajoute Micronaut
et on compare les trois frameworks en JVM **et** en natif GraalVM, sur la même API. Struts est écarté
(pas de chemin natif). Le travail vit sur la branche `benchmark-natif` pour garder `main` = premier article.

## Objectifs
- Module `micronaut-benchmark` iso-fonctionnel : mêmes 6 routes, même schéma H2, mêmes 10 auteurs / 100 articles.
- Les trois modules compilables en natif (`-Pnative`) avec GraalVM CE 25.0.2.
- Un script versionné (`bench/`) qui mesure, sur 10 itérations par framework et par mode :
  démarrage jusqu'à la première réponse HTTP, cold call + moyenne + P95 sur `GET /articles/1`,
  RSS au repos et après charge, taille de l'artefact, durée du build.
- Un article brouillon dans le vault Obsidian (`Back/Java/`), même format que le premier.

## Non-objectifs
- Pas de récit fictionnel (style du premier article, factuel).
- Pas de PGO (Oracle GraalVM uniquement), pas d'images Docker.
- Pas de tuning spécifique (GC, flags JVM) : réglages par défaut.

## Anti-objectifs
- Une implémentation favorisée (pile différente, cache, endpoint simplifié) fausserait la comparaison.
- Des chiffres non reproductibles : tout passe par le script.

## Approches
1. **JPA/Hibernate partout (retenue)** : Spring Data JPA, Panache, Micronaut Data JPA. Même ORM, comparaison de framework.
2. Micronaut Data JDBC : plus idiomatique et plus léger, mais compare des piles d'accès aux données différentes.
3. Natif seul : plus court, mais impossible de mesurer le gain du natif par framework (Micronaut n'a pas de chiffres JVM).

## Décisions
- Java 25 (GraalVM CE 25.0.2) pour JVM et natif, donc chiffres JVM remesurés (non comparables au premier article, on le dit).
- Micronaut 4.x, Micronaut Serde (Jackson annotations), Netty, Micronaut Data Hibernate JPA, H2.
- Spring Boot 4.0.6 : profil `native` via `native-maven-plugin` + `process-aot`.
- Quarkus 3.36.0 : profil natif existant ; suppression de l'`ExampleResource` de scaffold.
- Mesures : `curl` en boucle pour le démarrage, `oha`/`ab` pour la charge, `ps -o rss` pour la mémoire.

## Laissé au builder
- Ajustements natifs nécessaires par framework (réflexion Jackson sur entités, hints), consignés pour l'article.
