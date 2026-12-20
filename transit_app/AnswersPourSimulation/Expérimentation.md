# Réponse pour les réponses d'Expérimentation




## Default 
##### Nom du membre de l'équipe : Rodriguez Arevalo Diego Alberto


| Scénario | Heure simulée | En attente (bus / Uber) | Bus FULL | Attente moyenne | Trajet porte-à-porte | Prix moyen d'un trajet | Rythme du moteur en ×16 |
|----------|---------------|-------------------------|----------|-----------------|----------------------|------------------------|-------------------------|
| defaut   | 16:00 | 36| 0  | 28.8 min| 93.3 min| 5.81$| 320 ticks/s|

### Question 
##### Nom du membre de l'équipe : Rodriguez Arevalo Diego Alberto

| Scénario | Ce qui change | Questions de discussion |
|----------|---------------|-------------------------|
| `defaut` | La ville resserrée : bus de 5 places, 7 lignes, 5 Uber | Les files se stabilisent-elles ? Où se forment-elles : aux correspondances, aux arrêts isolés ? Pourquoi là ? |
| `Réponse`        | ----------------------------------------------------------| De grandes files sont moins fréquentes pour les cinq ubers que pour les autobus, car les ubers peuvent aller directement vers un client, comparer à un autobus qui doivent suivre une route spécifique, aller-retour. Cela entraine des files d’attente qui peuvent atteindre jusqu’à 12 personnes attendant pour un autobus. Toutefois, tous les clients ne purent monter dans l’autobus, car sa capacité maximale était de cinq passagers, ce qui laissa des gens dans la file d’attente.                                                                                |        



## gros-bus

| Scénario | Heure simulée | En attente (bus / Uber) | Bus FULL | Attente moyenne | Trajet porte-à-porte | Prix moyen d'un trajet | Rythme du moteur en ×16 |
|----------|---------------|-------------------------|----------|-----------------|----------------------|------------------------|-------------------------|
| gros-bus   | J2 12:00| 28|  0| 24.3 | 87.5 | 5.90$| 320.5 ticks/s|

### Question

| Scénario | Ce qui change | Questions de discussion |
|----------|---------------|-------------------------|
| `gros-bus`| Bus de 40 places  | Quelle est la capacité **minimale** qui stabilise la file jaune (essayez 5, 8, 12, 20) ? Que deviennent les recettes ? Un bus de 40 places à moitié vide est-il un bon investissement ?  |
| `Réponse`        | ----------------------------------------------------------| Tout d’abord, une capacité de cinq laisse certains clients dans la file d’attente, tandis qu’une capacité de vingt est trop grande. En effet, la meilleure capacité est entre 8 et 12, car un autobus de capacité 8 permet de recuire une majorité des personnes dans une file, mais certains autobus restent pleins. Pour une capacité de 12, ce n'est pas le minimal, mais aucun autobus n’est plein après deux jours. Toute fois, les autobus de 40 places ne sont pas vraiment un bon investissement, puisqu'ils ne seront presque jamais remplis, même dans 2 journées dans la simulation. Il serait mieux de prendre les autobus de 12 capacités, puisqu'il se remplit moins vite que celle de 8.|        


## plus-de-bus
##### Nom du membre de l'équipe : Rodriguez Arevalo Diego Alberto

| Scénario | Heure simulée | En attente (bus / Uber) | Bus FULL | Attente moyenne | Trajet porte-à-porte | Prix moyen d'un trajet | Rythme du moteur en ×16 |
|----------|---------------|-------------------------|----------|-----------------|----------------------|------------------------|-------------------------|
| plus-de-bus   |  J3 00:00| 22| 0 | 13.1 min | 64.1 min | 5.69$| 320.8 ticks/s|

### Question

| Scénario | Ce qui change | Questions de discussion |
|----------|---------------|-------------------------|
| `plus-de-bus`| 4 bus par ligne (5 places) | Même nombre total de places que des bus de 10 : qu'est-ce qui réduit le plus l'**attente** ? Pourquoi la fréquence compte-t-elle autant que la capacité ?   |
| `Réponse`        | ----------------------------------------------------------| Dans un essai comparant quatre autobus de cinq places et deux autobus de dix places, la fréquence des autobus a diminué le temps d’attente des passagers à 13,1 minutes, tandis que la capacité des autobus de dix places a fait grimper ce temps d’attente à 23,8 minutes. |

## grande-ville
##### nom du membre : Alessandro D'auria

| Scénario | Heure simulée | En attente (bus / Uber) | Bus FULL | Attente moyenne | Trajet porte-à-porte | Prix moyen d'un trajet | Rythme du moteur en ×16 |
|----------|---------------|-------------------------|----------|-----------------|----------------------|------------------------|-------------------------|
| grande-ville   | J2 9:08 | environ 20 | 0 | 15.8 min | 74.1min | 6.68$ | 320.1 ticks/s |

### Question

| Scénario | Ce qui change | Questions de discussion |
|----------|---------------|-------------------------|
| grande-ville | La grande ville d'origine : 2400 x 1600, 8 lignes, bus de 40 places | Plus de lignes et plus de places : la ville est-elle <<bien desservie>> ? Comment le mesueriez-vous |
| Réponse | ------------------------------ | La ville n'est pas bien desservie malgré l'augmentation de bus car meme si il en a plus, le pourcentage parmi les clients qui sont arrivé comparer sont plus loin du total. On peut utiliser les statistiques à la droite pour voir la moyenne des clients arrivées et en transit. Meme si il en a pas de bus rempli il a toujours des longues attentes.

## flotte-uber

##### Nom du membre de l'équipe : Jose Luis Branco

| Scénario | Heure simulée | En attente (bus / Uber) | Bus FULL | Attente moyenne | Trajet porte-à-porte | Prix moyen d'un trajet | Rythme du moteur en ×16 |
|----------|---------------|-------------------------|----------|-----------------|----------------------|------------------------|-------------------------|
| flotte-uber | J2 00:00 | 32  | 0 | 31 min | 96.5 min | 7.10$ | 315 ticks/s |

### Question 
##### Nom du membre de l'équipe : Jose Luis Branco

| Scénario | Ce qui change | Questions de discussion |
|----------|---------------|-------------------------|
| `flotte-uber` | Scénario avec 5 Uber et 60 % de clients hors réseau (forte part de demandes reposant sur l'Uber plutôt que sur le bus). | À partir de combien d'Uber la file verte arrête-t-elle de grossir ? Le seuil est-il proportionnel à la demande ? Pourquoi un Uber passe-t-il autant de temps « en route vers le client » ? |
| `Réponse` | ---------------------------------------------------------- | Avec 60 % des clients hors réseau et seulement 5 voitures Uber disponibles, la file d'attente Uber (la file verte) continue de s'allonger tant que le rythme à quoi les clients sont pris en charge et déposés ne rattrape pas le nombre de nouvelles arrivées. Ce point de stagnation dépend de la fréquence à laquelle les clients arrivent, et se situe souvent entre 5 et 8 voitures Uber. Ce seuil n’est pas exactement proportionnel à la demande : doubler le nombre d’arrivées ou la part de clients hors réseau peut nécessiter plus que le double de voitures Uber, en raison des trajets vides, des allers-retours et de la capacité limitée de chaque véhicule (`Uber.CAPACITY = 1`, c’est-à-dire qu’un Uber transporte un seul client ou groupe à la fois). De plus, chaque Uber passe beaucoup de temps à se déplacer « vers le client », car il circule sur un réseau divisé en tronçons (1 tronçon équivaut à 1 minute), doit souvent traverser une grande partie de la ville depuis sa position précédente, et ne peut pas accepter une nouvelle commande tant qu’il n’a pas terminé sa course en cours. |



# Analyse des Limites

### Limite choisie : Les bus suivent un horaire implicite (aller-retour sans fin), sans régulation.

Ce qu'elle cache : Les bus d'une ligne finissent par se suivre en paquet (bus bunching).

Effets sur mes conclusions : Selon mes observations dans le scénario du `plus-de-bus` (inclus 4 bus dans chaque ligne), il prendrait beaucoup de temps pour que les autobus finissent par se suivre puisqu'ils vont plus ou moins la même vitesse pour tous les autobus dans la même ligne. De plus, il y a un délai quand un autobus arrive à un arrêt et cela est pour tous les autobus.



Amélioration proposée : Je pense qu'une amélioration serait de faire des intervalles fixes puisque faire des autobus qui attend s'il est trop près du précédent terminera par faire une grande file (s'il y a beaucoup) d'autobus en train d'attendre celui devant lui. 

### Limite choisie : Les tarfis sont fixes

Ce qu'elle cache : La tarification dynamique, les abonnements, les correspondances payantes.

Effets sur mes conclusions : Selon mes observations dans la scénario `Grande-ville` il y a un grand ecart parmir les trajets d'uber et de bus dout le prix total est tres proche malgré un ecart énorme de trajet.

Amélioration possible : un multiplicateur progressif pour les tarifs qui utilisent plusieurs facteurs avant de déterminer l'augmentation des prix. On pourrait y avoir une des conditions qui est la file d'attente et une ature peut etre le nombre de chauffeur libres avant d'augmenter pour avoir une augmentation appropriée.




