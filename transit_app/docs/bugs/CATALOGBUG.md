# <CatalogList bug ne donne pas le resultat expeccted>

**Trouvé par** : Alessandro D'auria - **Corrigé par** : Alessandro D'auria - **Commit de la correction** : Finit l'écriture de la documentation sur le bug de CatalogLists


## Symptôme
- on voit une AssertionFailedError et des valeurs manquantes dans le test results du test apres vérification.
- "Scenarios.BUNDLED doit lister chaque fichier de scenarios"


## Étapes pour reproduire
valeurs manquante dans la liste de Scénario BUNDLED
1. oublier de mettre les valeurs
ou soi
2. enlever des valeurs obligatoires.

## Résultat attendu / obtenu
- attendu : [terminus-populaires, correspondances-cheres, exploration-settings-3, stress-test, flotte-uber, grande-ville, gros-bus, flotte-uber-fifo, ville-dense, heure-de-pointe-geante, plus-de-bus, plus-de-bus-ou-plus-de-place, sans-uber]

- obtenu : [correspondances-cheres, grande-ville, stress-test, terminus-populaires, plus-de-bus, ville-dense, gros-bus, heure-de-pointe-geante, sans-uber, flotte-uber]

## Recherche
- En utilisant le Test Runner pour java et le test Result for Java pour identifier 

## Cause
les éléments dan Scénarios.java n'était pas a jour avec le projet donc la méthode CatalogLists ne pouvait pas 
donner toutes les informations respectivent a propos du test demander.

## Correction
l'ajout de plus-de-bus-ou-plus-de-place, flotte-uber-fifo, exploration-settings-3

## Test de non-régression
Le test theCatalogListsExactlyTheScenarioFiles() vérifie que les fichier de scénarios entre le disque et la liste dans Scénarios.BUNDLED. Il vérifie que rien n'a été oublié, que tout est bien écrit et que il n'a aucun élément inutile.
