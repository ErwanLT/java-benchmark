### Démarrage (ms)

| Framework | JVM moyenne | JVM médiane | Natif moyenne | Natif médiane |
|---|---|---|---|---|
| Spring Boot | 2 156 | 2 146 | 72,34 | 64,35 |
| Quarkus | 1 119 | 1 112 | 81,46 | 86,60 |
| Micronaut | 1 336 | 1 236 | 80,55 | 78,10 |

### Premier appel (ms)

| Framework | JVM moyenne | JVM médiane | Natif moyenne | Natif médiane |
|---|---|---|---|---|
| Spring Boot | 91,70 | 91,65 | 37,38 | 40,35 |
| Quarkus | 110 | 108 | 5,81 | 5,05 |
| Micronaut | 229 | 227 | 30,70 | 30,60 |

### Latence moyenne (ms)

| Framework | JVM moyenne | JVM médiane | Natif moyenne | Natif médiane |
|---|---|---|---|---|
| Spring Boot | 0,22 | 0,22 | 0,14 | 0,14 |
| Quarkus | 0,20 | 0,19 | 0,13 | 0,13 |
| Micronaut | 0,21 | 0,21 | 0,13 | 0,13 |

### P95 (ms)

| Framework | JVM moyenne | JVM médiane | Natif moyenne | Natif médiane |
|---|---|---|---|---|
| Spring Boot | 0,42 | 0,42 | 0,19 | 0,19 |
| Quarkus | 0,33 | 0,29 | 0,17 | 0,16 |
| Micronaut | 0,34 | 0,35 | 0,15 | 0,15 |

### Débit (req/s)

| Framework | JVM moyenne | JVM médiane | Natif moyenne | Natif médiane |
|---|---|---|---|---|
| Spring Boot | 15 334 | 15 311 | 20 973 | 20 980 |
| Quarkus | 15 361 | 16 021 | 22 093 | 22 502 |
| Micronaut | 15 057 | 15 133 | 22 556 | 23 452 |

### RSS au repos (Mo)

| Framework | JVM moyenne | JVM médiane | Natif moyenne | Natif médiane |
|---|---|---|---|---|
| Spring Boot | 311 | 307 | 142 | 142 |
| Quarkus | 255 | 256 | 69,38 | 69,40 |
| Micronaut | 287 | 273 | 144 | 144 |

### RSS après charge (Mo)

| Framework | JVM moyenne | JVM médiane | Natif moyenne | Natif médiane |
|---|---|---|---|---|
| Spring Boot | 380 | 365 | 193 | 194 |
| Quarkus | 346 | 358 | 108 | 106 |
| Micronaut | 362 | 357 | 177 | 178 |

### Build et artefact

| Framework | Mode | Durée du build (s) | Taille (Mo) |
|---|---|---|---|
| Spring Boot | jvm | 4 | 53,7 |
| Spring Boot | native | 139 | 143,6 |
| Quarkus | jvm | 7 | 42,4 |
| Quarkus | native | 64 | 87,0 |
| Micronaut | jvm | 8 | 40,8 |
| Micronaut | native | 117 | 137,3 |
