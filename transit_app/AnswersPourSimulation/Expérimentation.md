# Réponse pour les réponses d'Expérimentation


## Default

| Scénario | Heure simulée | En attente (bus / Uber) | Bus FULL | Attente moyenne | Trajet porte-à-porte | Prix moyen d'un trajet | Rythme du moteur en ×16 |
|----------|---------------|-------------------------|----------|-----------------|----------------------|------------------------|-------------------------|
| defaut   | 16:00 | 36| 0  | 28.8 min| 93.3 min| 5.81$| 320 ticks/s|

### Question 

| Scénario | Ce qui change | Questions de discussion |
|----------|---------------|-------------------------|
| `defaut` | La ville resserrée : bus de 5 places, 7 lignes, 5 Uber | Les files se stabilisent-elles ? Où se forment-elles : aux correspondances, aux arrêts isolés ? Pourquoi là ? |
| `Réponse`        | ----------------------------------------------------------| De grandes files sont moins fréquentes pour les cinq ubers que pour les autobus, car les ubers peuvent aller directement vers un client, comparer à un autobus qui doivent suivre une route spécifique, aller-retour. Cela entraine des files d’attente qui peuvent atteindre jusqu’à 12 personnes attendant pour un autobus. Toutefois, tous les clients ne purent monter dans l’autobus, car sa capacité maximale était de cinq passagers, ce qui laissa des gens dans la file d’attente.                                                                                              |        