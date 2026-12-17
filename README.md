Dans le [premier benchmark](https://www.sfeir.dev/back/spring-boot-quarkus-et-struts-2-benchmark-comparatif-de-trois-frameworks-backend-java/), j'avais laissé une porte ouverte : Quarkus supporte la compilation native, mais je m'étais limité au mode JVM pour que la comparaison avec Struts reste honnête. Struts n'a pas de chemin natif. Spring Boot, lui, en a un depuis Spring Boot 3.

Cette suite ferme la porte que j'avais laissée ouverte. Struts sort de la course, Micronaut y entre, et les trois frameworks passent par GraalVM Native Image. La question n'est plus « qui démarre le plus vite sur la JVM ? », mais :

> Que gagne chaque framework à passer en natif, et à quel prix ?

## Ce qui change par rapport au premier article

Même application, même modèle métier : une API d'auteurs et d'articles, six routes, une base H2 en mémoire, 10 auteurs et 100 articles. Le code est dans le dépôt [java-benchmark](https://github.com/ErwanLT/java-benchmark), sur la branche `benchmark-natif` (la branche `main` garde l'état du premier article).

Quelques points changent, et ils comptent pour lire les chiffres.

**Java 25 et des versions à jour.** Tout tourne sur GraalVM CE 25.0.2, en JVM comme en natif : Spring Boot 4.0.6, Quarkus 3.36.0, Micronaut 5.2.10. Les chiffres JVM ont donc été remesurés et ne se comparent pas directement à ceux du premier article.

**Un module Micronaut.** Pour rester sur la même pile que Spring Data JPA et Panache, il utilise Micronaut Data JPA, donc Hibernate, et non Micronaut Data JDBC, pourtant plus idiomatique. Le but reste de comparer des frameworks, pas des stratégies d'accès aux données.

**Un correctif côté Spring Boot.** En préparant cette suite, j'ai découvert que l'implémentation Spring Boot du premier article renvoyait un JSON qui bouclait : l'article contient son auteur, l'auteur contient ses articles, chaque article contient son auteur… Jackson s'arrêtait à 500 niveaux d'imbrication et levait une exception, réponse déjà partie. Quarkus et Struts excluaient la liste des articles de la sérialisation. Spring Boot non. Une annotation `@JsonIgnore` règle le problème, et les trois implémentations renvoient désormais exactement le même JSON, 313 octets pour `GET /articles/1`. Un script de vérification (`bench/smoke.sh`) le contrôle avant chaque série de mesures.

**Une autre façon de mesurer la latence.** Dans le premier article, les trois frameworks affichaient tous autour de 14 à 15 ms par requête. Ce chiffre mesurait surtout le lancement de `curl` à chaque appel. Cette fois, un petit client Java (`HttpClient` et `System.nanoTime`) envoie 2 000 requêtes de chauffe puis 5 000 requêtes mesurées, une par une. Les latences tombent sous la milliseconde, ce qui correspond mieux à ce que fait réellement un framework sur un endpoint aussi simple.

## Le protocole

Toutes les mesures viennent du même MacBook Pro M3 Pro (macOS 27.2), avec les réglages par défaut : aucun flag de GC, aucune option JVM, pas d'optimisation guidée par profil (PGO, réservée à Oracle GraalVM). Chaque combinaison framework × mode est lancée **10 fois**, processus relancé à chaque itération, après un premier lancement à vide qui n'est pas compté.

Ce lancement à vide n'est pas un détail. Le tout premier lancement d'un binaire natif fraîchement compilé a pris 1,5 s au lieu de 50 ms : macOS inspecte un exécutable neuf avant de le laisser tourner. Sans cette précaution, la première itération aurait faussé la moyenne.

À chaque itération, le script `bench/run.sh` relève :

| Mesure | Méthode |
|---|---|
| Démarrage | du lancement du processus à la première connexion TCP acceptée sur le port 8080 |
| Premier appel | premier `GET /articles/1`, JSON, Hibernate et SQL encore froids |
| Latence et P95 | 5 000 `GET /articles/1` séquentiels après 2 000 de chauffe |
| Débit | 20 000 `GET /articles/1` sur 50 connexions parallèles |
| Mémoire | RSS au repos (2 s après le premier appel) et juste après la charge |

Les tableaux qui suivent donnent la **médiane** des 10 itérations. Les moyennes, et chaque itération, sont dans `bench/results/`.

## Ce que le natif a demandé à chaque framework

Avant les chiffres, le passage au natif lui-même. Les pièges classiques sont ceux décrits dans [l'article sur Quarkus natif](https://www.sfeir.dev/back/le-barde-fige-dans-la-pierre-quarkus-natif/) : réflexion, ressources, initialisation au build. Sur une API aussi simple, je m'attendais à ne rien avoir à faire.

**Quarkus** n'a rien demandé. Le profil `native` généré à la création du projet suffit : `./mvnw package -Dnative`, et le binaire passe toutes les vérifications du premier coup. Les extensions Quarkus déclarent à GraalVM tout ce dont Hibernate, Jackson et H2 ont besoin.

**Spring Boot** n'a demandé qu'une ligne : déclarer le `native-maven-plugin` dans le `pom.xml`. Le profil `native` hérité de `spring-boot-starter-parent` active ensuite le traitement AOT de Spring, qui calcule au build les définitions de beans et les métadonnées de réflexion. `./mvnw -Pnative native:compile`, et le binaire fonctionne.

**Micronaut** est le seul à avoir résisté. Le binaire compile, puis s'arrête dès le démarrage :

```text
Caused by: java.util.ServiceConfigurationError: org.hibernate.bytecode.spi.BytecodeProvider:
Provider org.hibernate.bytecode.internal.bytebuddy.BytecodeProviderImpl could not be instantiated
Caused by: java.lang.IllegalStateException: Failed to resolve the class file version of the current VM:
Java version must be positive: 0
```

Hibernate 7 choisit son générateur de bytecode via un `ServiceLoader`. Il trouve ByteBuddy dans le classpath et l'instancie. ByteBuddy essaie alors de lire la version de la JVM par réflexion, n'y arrive pas dans le binaire et tombe sur une version « 0 ». En déclarant ces méthodes pour la réflexion, on passe cette étape pour tomber sur la vraie limite : ByteBuddy veut définir des classes à l'exécution, ce qu'une image native ne sait pas faire.

La propriété `hibernate.bytecode.provider=none` ne change rien : Hibernate 7 ne la consulte plus et passe directement par le `ServiceLoader`. La parade consiste à retirer le provider ByteBuddy de l'image, pour qu'Hibernate retombe sur son implémentation sans génération de bytecode. Quarkus règle ce point tout seul, son extension Hibernate faisant ce travail au build. Avec Micronaut, il faut l'écrire soi-même dans `META-INF/native-image/.../native-image.properties` :

```properties
Args = -H:+UnlockExperimentalVMOptions \
       -H:ServiceLoaderFeatureExcludeServiceProviders=org.hibernate.bytecode.internal.bytebuddy.BytecodeProviderImpl \
       -H:-UnlockExperimentalVMOptions
```

Ce piège vient du choix de Hibernate, pas de Micronaut lui-même. La [station AOT-1](https://github.com/ErwanLT/micronaut-demo/tree/main/ep15-blindage-titane), construite sur Micronaut Data JDBC, passe en natif sans une ligne de configuration. Mais c'est un bon rappel : un framework conçu pour le natif ne protège que ce qu'il intègre lui-même. Une bibliothèque qui fait du bytecode à l'exécution reste un problème à régler à la main.

## Temps de démarrage

| Framework | JVM | Natif | Gain |
|---|---|---|---|
| Spring Boot | 2 146 ms | 64 ms | ÷ 33 |
| Quarkus | 1 112 ms | 87 ms | ÷ 13 |
| Micronaut | 1 236 ms | 78 ms | ÷ 16 |

En JVM, l'ordre du premier article se confirme : Quarkus démarre le plus vite, Micronaut suit de près, Spring Boot prend deux fois plus de temps. Spring Boot 4 sur Java 25 met ici 2,1 s, plus que les 1,5 s du premier article, mais la machine, le JDK et la version du framework ont changé, et la mesure aussi.

En natif, le classement s'efface. Les trois binaires acceptent leur première connexion en 60 à 90 ms, et les écarts entre itérations (de 50 à 115 ms pour un même binaire) sont plus grands que les écarts entre frameworks. À cette échelle, je mesure surtout le coût de création d'un processus sous macOS. Pour mémoire, les frameworks affichent eux-mêmes 25 ms pour Quarkus, 37 ms pour Micronaut et 110 ms pour Spring Boot. Ces compteurs internes ne partent pas du même instant que ma mesure, ni du même instant d'un framework à l'autre : je ne les compare pas.

Une connexion acceptée ne veut pas dire une application prête. Le tableau suivant ajoute le premier appel métier.

## Premier appel et temps jusqu'à la première réponse

| Framework | Premier appel JVM | Premier appel natif | Première réponse JVM | Première réponse natif |
|---|---|---|---|---|
| Spring Boot | 92 ms | 40 ms | 2 238 ms | 104 ms |
| Quarkus | 108 ms | 5 ms | 1 220 ms | 92 ms |
| Micronaut | 227 ms | 31 ms | 1 463 ms | 109 ms |

Le premier appel est là où Quarkus se distingue en natif : 5 ms, contre 30 à 40 ms pour les deux autres. Quarkus fait au build une grande partie de ce qui reste à initialiser au premier appel chez les autres : sérialiseurs, requêtes, métamodèle Hibernate.

En JVM, Micronaut paie son premier appel plus cher que les autres, autour de 230 ms, deux fois plus que Spring Boot. Une partie de l'initialisation semble repoussée à la première requête : son démarrage paraît rapide, mais le temps jusqu'à la première réponse le place derrière Quarkus.

Mis bout à bout, démarrage et premier appel donnent le chiffre qui compte vraiment pour du *scale-to-zero* ou du serverless : environ 100 ms en natif pour les trois, contre 1,2 à 2,2 s en JVM.

## Mémoire

| Framework | Repos JVM | Repos natif | Après charge JVM | Après charge natif |
|---|---|---|---|---|
| Spring Boot | 307 Mo | 142 Mo | 365 Mo | 194 Mo |
| Quarkus | 256 Mo | 69 Mo | 358 Mo | 106 Mo |
| Micronaut | 273 Mo | 144 Mo | 357 Mo | 178 Mo |

C'est le tableau le plus net du benchmark, et le seul où un framework se détache vraiment en natif. Quarkus tient au repos dans 69 Mo, deux fois moins que Spring Boot et Micronaut, et reste à 106 Mo après 20 000 requêtes.

Spring Boot et Micronaut divisent leur mémoire par deux en passant au natif, Quarkus par près de quatre. Micronaut à 144 Mo m'a surpris : la station AOT-1 de l'épisode 15, beaucoup plus riche fonctionnellement mais sans Hibernate, tenait dans 113 Mo. Hibernate pèse lourd dans une image native, et Quarkus est le seul des trois à l'avoir vraiment optimisé pour ce mode.

En JVM, les trois se tiennent entre 250 et 310 Mo au repos, et la mémoire après la charge varie beaucoup d'une itération à l'autre : c'est le comportement normal d'un tas géré par le GC, qui grandit tant qu'on ne lui impose pas de limite.

## Latence et débit

| Framework | Latence JVM | Latence natif | P95 JVM | P95 natif | Débit JVM | Débit natif |
|---|---|---|---|---|---|---|
| Spring Boot | 0,22 ms | 0,14 ms | 0,42 ms | 0,19 ms | 15 311 req/s | 20 980 req/s |
| Quarkus | 0,19 ms | 0,13 ms | 0,29 ms | 0,16 ms | 16 021 req/s | 22 502 req/s |
| Micronaut | 0,21 ms | 0,13 ms | 0,35 ms | 0,15 ms | 15 133 req/s | 23 452 req/s |

Comme dans le premier article, les écarts entre frameworks sont faibles une fois l'application chaude : quelques centièmes de milliseconde. Sur une requête aussi simple, le framework HTTP n'est pas le facteur dominant.

Le natif fait ici mieux que la JVM sur tous les tableaux, latence comme débit. Il faut lire ce résultat avec prudence. Chaque itération ne dure que quelques secondes : 27 000 requêtes au total, puis on arrête. Le compilateur JIT n'a pas fini d'optimiser le code chaud. Sur un service qui tourne des heures sous charge, la JVM rattrape souvent le binaire natif, voire le dépasse, parce qu'elle optimise en fonction du trafic réel. Ce benchmark mesure les premières secondes d'une instance, ce qui est justement le cas où le natif a le plus d'intérêt.

Ces chiffres ne disent donc pas que le natif est plus performant que la JVM en général. Ils disent qu'il l'est dans ces conditions précises : une instance fraîchement lancée, une charge de quelques secondes, un endpoint trivial sur une base en mémoire. Pour trancher sur un service qui tourne longtemps, il faudrait un autre protocole, avec une charge soutenue pendant plusieurs minutes et une JVM réellement chaude.

## Le prix : build et artefact

| Framework | Build JVM | Build natif | Artefact JVM | Binaire natif |
|---|---|---|---|---|
| Spring Boot | 4 s | 139 s | 53,7 Mo | 143,6 Mo |
| Quarkus | 7 s | 64 s | 42,4 Mo | 87,0 Mo |
| Micronaut | 8 s | 117 s | 40,8 Mo | 137,3 Mo |

Le natif se paie au build. Quelques secondes deviennent une à deux minutes et demie, pour une application de six routes. Quarkus compile deux fois plus vite que Spring Boot et produit un binaire de 87 Mo, contre 137 à 144 Mo pour les deux autres. Côté Spring Boot, la console H2 (`spring-boot-h2console`) héritée du premier article est aussi embarquée dans l'image.

Ces tailles valent pour cette application, pas pour une application en production. La taille d'un binaire natif dépend surtout de ce qu'on y met : chaque dépendance, chaque ressource, chaque classe gardée pour la réflexion l'alourdit. Une vraie application, avec sa sécurité, son observabilité et ses clients HTTP, produira un binaire bien plus gros, et l'écart entre frameworks pourra se resserrer ou se creuser selon les extensions utilisées.

Les artefacts JVM paraissent plus petits, mais ils ont besoin d'une JVM pour tourner. Le binaire natif, lui, est autonome. Dans une image de conteneur, la comparaison s'inverse vite.

Les durées de build natif varient aussi d'un lancement à l'autre : entre 87 et 117 s pour Micronaut sur quatre builds. Elles donnent un ordre de grandeur, pas un classement fin.

## Tableau récapitulatif

| Framework | Mode | Première réponse | RSS au repos | Latence moyenne | Build |
|---|---|---|---|---|---|
| Spring Boot | JVM | 2 238 ms | 307 Mo | 0,22 ms | 4 s |
| Spring Boot | Natif | 104 ms | 142 Mo | 0,14 ms | 139 s |
| Quarkus | JVM | 1 220 ms | 256 Mo | 0,19 ms | 7 s |
| Quarkus | Natif | 92 ms | 69 Mo | 0,13 ms | 64 s |
| Micronaut | JVM | 1 463 ms | 273 Mo | 0,21 ms | 8 s |
| Micronaut | Natif | 109 ms | 144 Mo | 0,13 ms | 117 s |

## Conclusion

Le premier article montrait un écart au démarrage et des temps de réponse comparables. En natif, l'écart au démarrage disparaît presque : les trois frameworks répondent en une centaine de millisecondes, et Spring Boot, le plus lent sur la JVM, gagne le plus au passage.

La différence se déplace vers la mémoire et le coût du build. Quarkus y prend nettement l'avantage : deux fois moins de mémoire que les autres, un build deux fois plus court, et aucun réglage à faire. Spring Boot passe en natif avec une ligne de `pom.xml`, ce qui aurait été impensable il y a quelques années. Micronaut, conçu dès le départ autour de la compilation AOT, a été le seul à demander une intervention, à cause d'Hibernate. Avec Micronaut Data JDBC, il aurait sans doute fait mieux, mais la comparaison n'aurait plus porté sur les mêmes choses.

C'est la limite à garder en tête en lisant ces chiffres : ce benchmark compare trois frameworks avec la même pile de persistance, JPA et Hibernate. Il ne compare pas trois applications optimisées chacune selon la philosophie de son framework. Quarkus profite ici d'une intégration d'Hibernate pensée pour le natif, Micronaut joue sur un terrain qui n'est pas son terrain de prédilection. Le choix se défend, puisqu'il isole le framework, mais une version « idiomatique » de chaque implémentation donnerait sans doute un autre classement, au moins sur la mémoire.

Le natif reste un choix d'architecture, pas une mise à niveau automatique. Il a du sens quand les instances démarrent souvent et que la mémoire coûte : serverless, *scale-to-zero*, parcs de petits services. Pour un service qui tourne des semaines sous forte charge, la JVM garde ses arguments. La bonne nouvelle, c'est que les trois frameworks permettent aujourd'hui de faire ce choix service par service, avec le même code.

## Reproduire les mesures

Les scripts sont dans [`bench/`](bench/README.md) :

```bash
bench/build.sh                      # artefacts JVM et natifs des trois frameworks
bench/run.sh micronaut native 10    # une combinaison, 10 itérations
python3 bench/summarize.py          # tableaux moyenne / médiane
```

Les résultats bruts de cet article sont dans [`bench/results/`](bench/results/summary.md).
