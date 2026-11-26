# Fibonacci

API Spring Boot qui calcule Fibonacci en récursif.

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

`n` doit être compris entre 0 et 92, sinon l'API répond `400`.

> Le calcul récursif est exponentiel : le temps de réponse explose quand `n` grandit. Les valeurs proches de 92 ne se terminent pas en un temps raisonnable.

## Test de charge (Gatling)

Démarrer l'application, puis lancer `.\mvnw gatling:test` dans un second terminal.

Par défaut, le scénario monte de 1 à 20 nouveaux utilisateurs par seconde pendant 30 s, puis reste à 20 par seconde pendant 1 min. Chaque utilisateur appelle une fois `/fibonacci/30`. Le test échoue s'il y a au moins 1 % de requêtes en erreur ou si le 95e centile atteint 1 s.

Ces valeurs se règlent en ligne de commande (les guillemets sont nécessaires sous PowerShell). Des valeurs élevées peuvent saturer l'application et faire échouer le test :

```powershell
.\mvnw gatling:test "-Dn=35" "-Dusers=50"
```

Le rapport HTML est généré dans `target/gatling/<simulation>-<date>/index.html`.

## Supervision (Actuator)

| URL | Contenu |
|---|---|
| `/actuator/health` | État de l'application |
| `/actuator/info` | Informations sur l'application (vide pour l'instant) |
| `/actuator/metrics` | Liste des métriques |
| `/actuator/prometheus` | Métriques au format Prometheus |
