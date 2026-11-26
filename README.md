# Fibonacci

API Spring Boot qui calcule Fibonacci en récursif, avec un cache en mémoire.

**Prérequis :** Java 21 (Maven est fourni par le wrapper).

## Commandes principales

Sous Windows (PowerShell). Sous Linux/macOS, remplacer `.\mvnw` par `./mvnw`.

| Action | Commande |
|---|---|
| Lancer l'application | `.\mvnw spring-boot:run` |
| Lancer les tests | `.\mvnw test` |
| Construire le jar | `.\mvnw clean package` |
| Lancer le jar | `java -jar target/Fibonacci-0.0.1-SNAPSHOT.jar` |
| Nettoyer | `.\mvnw clean` |
| Lancer le test de charge | `.\mvnw gatling:test` |

## API

L'application écoute sur `http://localhost:8080`.

```powershell
curl.exe http://localhost:8080/fibonacci/10
```

Réponse (la durée varie) :

```json
{"n":10,"value":55,"durationMicros":12}
```

`n` doit être compris entre 0 et 45, sinon l'API répond `400`. La valeur est un `BigInteger`.

> Sans cache, le calcul récursif est exponentiel. Chaque valeur calculée (y compris les valeurs intermédiaires) est donc mémorisée : le premier calcul est linéaire en `n`, et un `n` déjà calculé est lu directement dans le cache. Le cache est propre à chaque instance et vidé au redémarrage.

## Test de charge (Gatling)

Démarrer l'application, puis lancer `.\mvnw gatling:test` dans un second terminal. Pour mesurer les performances, démarrer l'application avec le jar : `spring-boot:run` peut limiter les optimisations de la JVM.

Chaque requête appelle `/fibonacci/{n}` avec un `n` tiré au hasard entre 0 et `maxN`. Le nombre d'utilisateurs simultanés monte de 1 à `users` pendant 30 s, puis reste à `users` pendant 1 min. Chaque utilisateur envoie une requête sans pause ; dès qu'il a sa réponse, un autre le remplace. Le test échoue s'il y a au moins 1 % de requêtes en erreur.

| Réglage | Rôle | Par défaut |
|---|---|---|
| `-Dusers` | Nombre d'utilisateurs simultanés | 50 |
| `-DmaxN` | Plus grande valeur de `n` tirée | 35 |

```powershell
.\mvnw gatling:test -Dusers=200 -DmaxN=30
```

Sans cache, le coût explose avec `maxN` : l'augmenter progressivement. Un calcul déjà lancé continue sur le serveur même si Gatling a abandonné la requête.

Le rapport HTML est généré dans `target/gatling/<simulation>-<date>/index.html`. Il contient une ligne par valeur de `n`, ce qui permet de comparer leurs temps de réponse. Gatling tournant sur la même machine que l'application, les deux se partagent le processeur.

## Supervision (Actuator)

| URL | Contenu |
|---|---|
| `/actuator/health` | État de l'application |
| `/actuator/info` | Informations sur l'application (vide pour l'instant) |
| `/actuator/metrics` | Liste des métriques |
| `/actuator/prometheus` | Métriques au format Prometheus |
