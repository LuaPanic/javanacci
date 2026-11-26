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

## Supervision (Actuator)

| URL | Contenu |
|---|---|
| `/actuator/health` | État de l'application |
| `/actuator/info` | Informations sur l'application (vide pour l'instant) |
| `/actuator/metrics` | Liste des métriques |
| `/actuator/prometheus` | Métriques au format Prometheus |
