L'écosystème Java backend a beaucoup évolué. Trois frameworks illustrent bien cette trajectoire, chacun avec son époque et sa philosophie :

- [**Spring Boot**](https://www.sfeir.dev/back/il-etait-une-fois-spring-boot/) : le standard actuel
- [**Quarkus**](https://www.sfeir.dev/quarkus-definition/) : l'approche cloud-native
- **Struts 2** : le legacy encore très présent en entreprise

Plutôt que de comparer documentation et promesses marketing, j'ai voulu mesurer. Même application, même modèle métier, trois implémentations. Quatre critères : temps de démarrage, temps de réponse, dépendances embarquées, occupation mémoire.

L'objectif n'est pas de désigner un vainqueur. Mais de mettre des chiffres sur des questions concrètes :

> Quarkus démarre-t-il vraiment plus vite ? Spring Boot embarque-t-il beaucoup plus de dépendances ? Struts reste-t-il dans la course ?

Voyons cela.

## Présentation du benchmark

Pour comparer les frameworks dans des conditions identiques, chaque implémentation repose sur exactement le même besoin métier.

Le domaine choisi est volontairement simple : une API de gestion d'auteurs et d'articles.

Une relation un-à-plusieurs relie les auteurs à leurs articles.

Les modèles et endpoints seront détaillés dans chaque implémentation. Les routes exposées sont identiques dans les trois cas :

```curl
GET /authors
GET /authors/{id}
GET /authors/{id}/articles

GET /articles
GET /articles/{id}

POST /articles
```

Ce périmètre reste volontairement limité. L'objectif n'est pas de benchmarker la logique métier mais bien le framework lui-même : démarrage du runtime, exposition HTTP, sérialisation JSON, accès base de données, gestion des dépendances.

## Environnement de test

Toutes les mesures ont été réalisées sur la même machine.

|Paramètre|Valeur|
|---|---|
|Machine|MacBook Pro|
|OS|macOS Tahoe 26.5|
|Java|Java 21.0.8|
|Maven|3.9.11|
|Base|H2 en mémoire|
|Jeu de données|10 auteurs, 100 articles|

Chaque mesure a été exécutée plusieurs fois, JVM froide puis JVM chaude. Les résultats présentés correspondent à la moyenne et à la médiane sur **10 itérations**.

## Présentation rapide des frameworks

### Spring Boot

Spring Boot est devenu le standard de fait du backend Java moderne. Son objectif : réduire la configuration au minimum pour permettre de lancer rapidement une application prête pour la production.

**Points forts** :

- auto-configuration
- intégration très poussée avec l'écosystème Spring
- excellente documentation
- forte adoption en entreprise

En contrepartie : runtime plus lourd, beaucoup de dépendances embarquées, abstraction parfois très importante.

Pour nos articles sur Spring Boot, c'est par ici :

### Quarkus

Quarkus adopte une approche différente, misent fortement sur l'optimisation au build, la rapidité de démarrage, une faible empreinte mémoire et le cloud-native. Il cible particulièrement Kubernetes, les conteneurs et le serverless.

**Sa promesse** : Java avec un comportement plus léger et plus rapide.

Note : Quarkus supporte également la compilation native via GraalVM. Ce benchmark se limite au mode JVM pour rester dans des conditions comparables avec les deux autres frameworks.

Pour nos articles sur Quarkus, c'est par là :

### Struts 2

Apache Struts appartient à une génération plus ancienne du web Java. Avant Spring Boot, il a longtemps été un standard dans de nombreuses applications web d'entreprise, et reste présent dans de nombreux projets legacy.

**Ses points forts** : architecture explicite, framework historiquement très répandu, conventions limitées.

En revanche : moins orienté API REST moderne, configuration plus manuelle, moins d'outillage contemporain.

Le comparer avec Spring Boot et Quarkus est intéressant **non pour opposer des générations, mais pour quantifier concrètement l'évolution du backend Java**.

## Temps de démarrage

Temps mesuré entre le lancement de la JVM et la première requête acceptée.

|Framework|Moyenne|Médiane|
|---|---|---|
|Spring Boot|1,5205 s|1,4745 s|
|Quarkus|1,0168 s|1,023 s|
|Struts|3,323 s|3,315 s|

Sans surprise, Quarkus est le plus rapide au démarrage. Même en mode JVM, sans compilation native, il prend l'avantage grâce à son travail d'optimisation au build. Une partie de ce que Spring Boot ou Struts initialisent au runtime est préparée plus tôt dans le cycle de vie de l'application.

Spring Boot reste très correct avec un démarrage autour d'une seconde et demie. C'est plus lent que Quarkus, mais cela reste largement acceptable pour une application backend classique, surtout dans un contexte où l'application reste démarrée longtemps.

Struts est nettement derrière. Il faut toutefois nuancer la comparaison : ici, Spring Boot et Quarkus sont lancés via leur JAR applicatif, hors dev mode, alors que Struts est lancé comme application WAR via Jetty. Le temps mesuré côté Struts inclut donc le démarrage du serveur servlet, le déploiement de l'application web et l'initialisation du framework. C'est justement représentatif d'une partie du monde legacy Java : le framework n'est pas seul, il dépend davantage du conteneur dans lequel il est déployé.

La tendance reste claire : plus le framework est récent, plus le démarrage devient un critère central. Quarkus a été conçu avec cette contrainte en tête, Spring Boot l'a progressivement optimisée, tandis que Struts appartient à une époque où le démarrage rapide était rarement prioritaire.

## Temps de réponse

Endpoint benchmarké : `GET /articles/1`

|Framework|Cold|Moyenne|P95*|
|---|---|---|---|
|Spring Boot|190 ms|14,8 ms|20 ms|
|Quarkus|229 ms|14,55 ms|19 ms|
|Struts|253 ms|14,66 ms|18 ms|

P95 (95e percentile) correspond au temps de réponse en dessous duquel passent 95 % des requêtes, les 5 % restantes étant plus lentes.

Sur les temps de réponse, les écarts sont beaucoup moins marqués. Une fois les applications démarrées, les trois frameworks répondent dans le même ordre de grandeur : autour de 14 à 15 ms en moyenne sur cet endpoint.

Le cold call est plus lent pour les trois frameworks, ce qui est normal : la première requête déclenche encore plusieurs initialisations internes, notamment côté sérialisation JSON, accès JPA/Hibernate et préparation des requêtes SQL. Struts est le plus lent sur ce premier appel, mais l'écart reste modéré.

Le plus intéressant ici est le P95. Les trois frameworks restent très proches, avec même un léger avantage pour Struts sur cette mesure. Cela ne signifie pas que Struts est plus performant dans l'absolu, mais que sur un cas très simple, avec peu de logique métier et une base H2 en mémoire, le framework HTTP n'est pas le facteur dominant.

Autrement dit, pour une API CRUD simple déjà démarrée, Spring Boot, Quarkus et Struts peuvent produire des temps de réponse comparables. La vraie différence se voit davantage sur l'expérience de développement, le démarrage, l'intégration moderne, l'observabilité, le packaging et l'exploitation.

## Dépendances embarquées

|Framework|Nombre de dépendances|taille du jar / war|
|---|---|---|
|Spring Boot|76|56,3 Mo|
|Quarkus|162|42 Mo|
|Struts|35|33,1 Mo|

Le nombre de dépendances est intéressant, mais il ne doit pas être lu trop vite. Quarkus embarque le plus grand nombre de dépendances, pourtant son artefact final est plus petit que celui de Spring Boot. Cela montre que le nombre brut de bibliothèques ne suffit pas à mesurer la lourdeur réelle d'une application.

Spring Boot produit ici l'artefact le plus volumineux. C'est cohérent avec son modèle : il embarque beaucoup d'intégrations prêtes à l'emploi et fournit une expérience très complète. Cette richesse se paie par un packaging plus conséquent, même si elle apporte aussi un confort de développement important.

Struts est le plus léger en nombre de dépendances et en taille d'artefact. Mais cette légèreté apparente vient aussi du fait que Struts fournit moins de choses directement. Une partie de l'assemblage est plus manuelle : configuration web, serveur servlet, initialisation JPA, mapping JSON, gestion du cycle de vie. Le framework embarque moins, mais demande davantage de plomberie.

## Tableau récapitulatif

|Framework|Temps de  <br>démarrage moyen (s)|Temps de  <br>réponse moyens (ms)|P95|
|---|---|---|---|
|**Spring Boot**|1,52|14,88|20|
|**Quarkus**|1,01|14,55|19|
|**Struts 2**|3,323|14,66|18|

[![](https://storage.ghost.io/c/0b/31/0b31478e-a66a-46f1-8c34-d44388e21192/content/images/2026/06/image.png)](https://storage.ghost.io/c/0b/31/0b31478e-a66a-46f1-8c34-d44388e21192/content/images/2026/06/image.png)

Ce récapitulatif met bien en évidence le principal enseignement du benchmark : l'écart le plus visible se situe au démarrage, pas sur le temps de réponse une fois l'application chaude. Quarkus prend l'avantage sur le boot, Spring Boot reste très proche en usage courant, et Struts 2 montre surtout le coût de son modèle plus ancien basé sur un déploiement WAR dans un conteneur servlet. Sur une requête simple, les trois frameworks restent en revanche dans des performances comparables.

## Conclusion

Ce benchmark ne cherche pas à désigner un framework "meilleur" que les autres. Chaque framework a son histoire et répond à un contexte différent.

Ce qui ressort surtout, c'est l'évolution du backend Java : entre Struts et Spring Boot, puis entre Spring Boot et Quarkus, on observe clairement les priorités changer : moins de configuration, démarrage plus rapide, meilleure intégration cloud, optimisation runtime.

Le socle Java reste le même. Mais la façon de construire un backend Java continue d'évoluer. Et c'est précisément ce qui rend ce type de benchmark aussi intéressant : mettre des chiffres sur cette évolution.

## Correctifs apportés après publication

Deux écarts entre les implémentations ont été corrigés après la publication de l'article. Les chiffres ci-dessus ont été mesurés avant ces correctifs.

- **Spring Boot renvoyait un JSON qui bouclait.** L'article contient son auteur, l'auteur contient ses articles, chaque article contient son auteur… Jackson s'arrêtait à 500 niveaux d'imbrication et levait une exception, réponse déjà partie. Quarkus et Struts excluaient la liste des articles de la sérialisation ; Spring Boot le fait désormais aussi (`@JsonIgnore` sur `Author.articles`). Les temps de réponse Spring Boot de l'article portent donc sur cette réponse cassée.
- **Struts omettait les secondes des dates** (`2024-01-01T10:00` au lieu de `2024-01-01T10:00:00`), parce que `LocalDateTime.toString()` les supprime quand elles valent zéro. Struts utilise maintenant le même format ISO que Jackson.

Les trois implémentations renvoient désormais exactement le même JSON : 313 octets pour `GET /articles/1`. `bench/smoke.sh` le vérifie.

## Reproduire les mesures

Le dossier [`bench/`](bench/README.md) contient les scripts de build, de vérification et de mesure, en mode JVM sur JDK 21 :

```bash
bench/build.sh                 # 3 artefacts → bench/artifacts/, durée et taille → bench/results/build.csv
bench/smoke.sh                 # contre une application lancée : 6 routes, même JSON partout
bench/run.sh struts 10         # 10 itérations → bench/results/struts.csv
python3 bench/summarize.py     # tableau Markdown moyenne / médiane
```

Ces scripts ne reproduisent pas exactement le protocole de l'article : la latence est mesurée par un client Java plutôt que par `curl` (qui mesurait surtout son propre lancement, d'où les 14 à 15 ms identiques pour les trois frameworks), et Struts tourne dans un Jetty embarqué plutôt que via `jetty:run-war`, pour ne pas compter le démarrage de Maven. Le détail est dans [`bench/README.md`](bench/README.md).

Résultats obtenus avec ces scripts (JDK 21, 10 itérations par framework, médianes) : [`bench/results/summary.md`](bench/results/summary.md). Une fois la latence mesurée sans `curl`, Spring Boot et Quarkus se tiennent autour de 0,2 ms et 15 500 req/s, Struts autour de 0,8 ms et 3 700 req/s : l'égalité des temps de réponse de l'article ne tient plus.

La suite de ce benchmark, en natif avec Micronaut, est sur la branche [`benchmark-natif`](https://github.com/ErwanLT/java-benchmark/tree/benchmark-natif).
