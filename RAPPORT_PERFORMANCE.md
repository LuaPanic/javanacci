# Rapport de performance : Fibonacci avec et sans cache

**Versions comparées :** branche `main` (récursif sans cache, commit `6d1a552`) et branche `cache` (récursif avec `ConcurrentHashMap`, commit `3ea2db3`).

## 1. Temps de calcul par requête

Valeur du champ `durationMicros` renvoyé par l'API (calcul seul, sans le réseau ni le JSON). La JVM est redémarrée avant chaque `n`, puis la même requête est envoyée 4 fois :

- **1er appel** : JVM tout juste démarrée, cache vide ;
- **Appels suivants** : médiane des 3 autres appels.

|   n | Sans cache, 1er appel | Sans cache, suivants | Avec cache, 1er appel | Avec cache, suivants | Gain 1er appel | Gain suivants |
| --: | --------------------: | -------------------: | --------------------: | -------------------: | -------------: | ------------: |
|  10 |                 27 µs |                29 µs |                 41 µs |               ≤ 1 µs |          aucun |         ≈ ×30 |
|  20 |                1,5 ms |               129 µs |                 27 µs |                 1 µs |            ×55 |        ≈ ×130 |
|  30 |                 20 ms |                18 ms |                 52 µs |                 1 µs |           ×380 |     ≈ ×18 000 |
|  35 |                103 ms |                92 ms |                 30 µs |                 1 µs |         ×3 400 |     ≈ ×92 000 |
|  40 |                954 ms |               752 ms |                 32 µs |                 1 µs |        ×30 000 |    ≈ ×750 000 |
|  45 |                 8,6 s |               11,4 s |                765 µs |                 3 µs |        ×11 000 |  ≈ ×3 800 000 |

Les durées de quelques microsecondes sont à la limite de précision de la mesure (le champ est tronqué à la microseconde) : les gains correspondants sont des ordres de grandeur. Il n'y a qu'une série par valeur de `n`, d'où des irrégularités (le 1er appel à `n = 45` avec cache, par exemple).

Avec si peu d'appels, la JVM n'est pas complètement « chaude » (compilation JIT inachevée) : les durées « suivants » ne représentent pas un serveur en régime établi. Pour `n = 30` sans cache, on mesure ici 18 ms, alors que pendant le test de charge certaines requêtes ont répondu en 7 ms (minimum, HTTP compris). Les gains réels sur un serveur chaud sont donc probablement plus faibles que ceux du tableau, tout en restant très importants.

**Sans cache**, le temps est exponentiel : de 30 à 45, il est multiplié par 5 à 15 à chaque fois que `n` augmente de 5 (environ 11 en théorie). Les mêmes sous-valeurs sont recalculées un très grand nombre de fois, à chaque requête.

**Avec cache**, le 1er calcul est linéaire en nombre d'étapes (chaque valeur n'est calculée qu'une fois) et les appels suivants sont une simple lecture. À `n = 10`, il n'y a pas de gain au 1er appel : il y a trop peu de calculs à éviter.

### Grandes valeurs (avec cache uniquement)

Ces valeurs sont hors de portée de la version sans cache.

|       n | 1er appel | Suivants |
| ------: | --------: | -------: |
|   1 000 |    2,9 ms |     4 µs |
|  10 000 |     19 ms |     8 µs |
| 100 000 |    407 ms |    64 µs |

Le temps du 1er appel peut croître plus vite que `n` : le nombre d'additions est linéaire, mais chaque addition de `BigInteger` coûte plus cher quand les nombres grandissent.

## 2. Test de charge (Gatling)

Même simulation pour les deux versions (celle de la branche `main`) : montée de 1 à 50 utilisateurs en 30 s, puis 50 utilisateurs pendant 1 min, avec `n` tiré au hasard entre 0 et 30 (`-Dusers=50 -DmaxN=30`). Un passage par version.

| Indicateur             |  Sans cache |   Avec cache | Évolution |
| ---------------------- | ----------: | -----------: | --------: |
| Requêtes traitées      |     519 073 |    1 369 709 |      ×2,6 |
| Débit moyen            | 5 704 req/s | 15 219 req/s |  **×2,7** |
| Temps de réponse moyen |        5 ms |         1 ms |      ≈ ÷5 |
| Médiane (p50)          |        3 ms |       < 1 ms |           |
| p95                    |       16 ms |         4 ms |        ÷4 |
| p99                    |       32 ms |         9 ms |      ÷3,6 |
| Maximum                |      115 ms |       574 ms | moins bon |
| Erreurs                |         0 % |          0 % |           |

Le gain est bien plus faible que sur le calcul seul : avec `n ≤ 30`, un calcul sans cache coûte au plus quelques dizaines de millisecondes, et beaucoup moins pour la plupart des `n` tirés. Avec le cache, le calcul devient négligeable ; le temps restant vient surtout du reste du traitement (HTTP, Spring, JSON) et du partage du processeur avec Gatling. Un `maxN` plus élevé devrait creuser l'écart (non mesuré).

La cause du maximum à 574 ms avec cache n'a pas été analysée. Les centiles montrent qu'au moins 99 % des requêtes répondent en 9 ms ou moins.

## 3. Limites du cache

- **Mémoire :** le cache n'a pas de limite de taille et garde toutes les valeurs intermédiaires. La taille des nombres grandit avec `n` : après un appel à `n = 100 000`, les valeurs seules occupent environ 430 Mo (estimation théorique, non mesurée). Comme l'API n'impose pas de maximum à `n`, une seule requête très grande peut saturer la mémoire.
- **Portée :** le cache est propre à chaque instance et vidé au redémarrage.

Pistes d'amélioration : limiter `n`, borner le cache, ou calculer en boucle en ne gardant que les deux dernières valeurs (temps linéaire, sans conserver les valeurs intermédiaires).

## Conclusion

Le cache transforme un calcul exponentiel en un calcul rapide : à `n = 40`, on passe d'environ 1 s à 32 µs au 1er appel, puis à environ 1 µs. Sur le test de charge (`n ≤ 30`), le débit est multiplié par 2,7 et le p95 divisé par 4. La contrepartie est une consommation mémoire non bornée.
