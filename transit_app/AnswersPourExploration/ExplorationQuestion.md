# Réponse pour les questions dans EXPLORATION.md


## 1. `model` — les données de la ville

Membre de l'équipe : Rodriguez Arevalo Diego Alberto

1. Comment trouve-t-on les voisins d'un nœud ? Décrivez la structure de `CityMap.neighbors` et
   expliquez les deux passes de `buildAdjacency`. Pourquoi ne pas utiliser une `List<List<Integer>>` ?

- Dans le package model, le programme trouve les voisins d'un nœud dans un tableau nommé int[][] neighbors. Dans la structure de CityMap, une méthode nommait int[] neighbors(int id) qui renvoie les identifiants de tous les neighbors. Pour les 2 phases de buildAdjacency, la première phase est le for (Edge e : edges) où le record Edge représente les tronçons non orientés entre 2 nœuds de voisins, traverse chaque tronçon une seule fois et compte le degré de chaque nœud (cela est montré avec les degree[e.a()]++ et degree[e.b()]++). Le reste de buildAdjacency est la phase 2 où le programme crée un tableau adjacency avec les nombres des nodes et pour chaque nœud dans le tableau, sa taille serait le nombre de degree du tableau []degree. Ensuite, on crée un tableau []fill avec le nombre de node et pour chaque tronçon, la loop for va écrire chaque extrémité dans le tableau [][]adjacency et le tableau []fill indique la prochaine case libre. Finalement, elle retourne le tableau [][]adjacency. On n'a pas utilisé une List<List<Integer>> parce qu'un Integer (un objet) est plus volumineux et moins rapides qu'un int puisqu'ils sont moins volumineux et ils sont côte à côte dans la mémoire, ceux qui les rendent plus rapides. 



2. `CityMap` n'a aucun *setter* et ses listes sont copiées avec `List.copyOf`. Qu'est-ce que ça
   garantit ? Quel autre paquetage en profite, et sur quel thread ?

- Dans CityMap, il n'y a pas de setter puisqu'on veut que les règles de la classe soient suivies par le reste du programme. Par exemple, si CityMap avait un setter, on aurait pu modifier les valeurs de la classe sont passé par les restrictions imposaient. Pour cela, Les listes qui sont copiées avec List.copyOf, garanti que la liste reste immuable et elle ne peuvent pas être modifié directement, sauf si on passe par la classe et les règles mises en mesure pour la protéger d'une classe, mais la classe CityMap ne possède pas de méthode ou de setter pour la modifier. Cela garantit que la carte restera le même après sa création. Un paquetage qui en profite de l'immuabilité de CityMap serait dans l'`UI`, plus précisément dans `SimulationPanel.AffineTransform` puisque cette méthode lit les valeurs (comme les tronçons, les nœuds et d'autre ligne de CityMap) de CityMap (étant map comme nom donner) pour utiliser les valeurs. Cependant, elle ne peut pas les modifiés parce que les valeurs sont une copie immuable et la modification des valeurs n'est pas permis.


3. Quelle est la différence entre un **arrêt**, un **arrêt de correspondance** et un **terminus** ?
   Pour chacun, quelle méthode de `CityMap` le reconnaît ?

- Dans CityMap, un arrêt correspond à `isStop` dans la class et la différence entre les 2 autres est qu'elle relie une intersection sur laquelle au moins une ligne s'arrête. Elle retourne les nodes en ligne qui contient leur identifiant. Un arrêt de correspondance est `isTransferStop` dans la class et la différence entre les 2 autres est qu'elle est un arrêt partagé oû l'on peut changer de ligne entre 2 lignes ou plus. Elle appelle linesAt.(nodeId).size pour vérifier s'il y a 2 ou plus de ligne et elle retourne un boolean. Un terminus est `terminals` dans la class et la différence entre les 2 autres est qu'elle est le premier et dernier arrêt de chaque ligne. Elle crée un TreeSet nommer terminals qui renvoient le premier et dernier id des nœuds de chaque Busline.


4. *Expérience* : avec le débogueur, arrêtez-vous à la fin du constructeur de `CityMap` dans le
   scénario par défaut. Combien de nœuds ? Quel est le degré du nœud 0 ?

- Avec le débogueur dans la class CityMap, il y a 811 noeuds (nodes = {ArrayList@3271} size = 811). Le degré du noeud 0 est de 5 (neighbors[0].length nous donne neighbor.length = 5).

## 2. `settings` — les réglages

Membre de l'équipe : Rodriguez Arevalo Diego Alberto

1. Où sont les valeurs par défaut ? Que se passe-t-il, pas à pas, quand on choisit `gros-bus` dans la
   fenêtre de lancement (de `ScenarioChooser` jusqu'à `Settings.from`) ?

- Les valeurs par défaut se retrouvent dans le fichier `src/main/resources/simulation.properties`, si aucun scénario est choisit, le programme utilisera les valeurs par défauts. Quand le programme déroule, une fenêtre apparait avec le scénario défaut en premier. On peut changer ce scénario pour celle du gros-bus et cliquer lancer. Dans la méthode choose de la classe ScénarioChoose, la valeur 0 est assigné à answer (puisque lancer était le premier bouton et sa valeur est de 0). Il rentre ensuite dans la boucle while, le try catch et entre dans la case 0 (car answer égale à 0) et choisit le nom du scénario à partir d'une liste, en prenant les modifications du scénario dans Scénario.load. Dans la classe Scénario, la méthode withOverrides va être appelé par la méthode load pour changer les valeurs nécessaires que le scénario veut tester. Quand to les valeurs auront changé, la méthode from(properties p) va lire ces valeurs et elle regarde s'ils sont entre le minimum ou maximum requis du programme. La propriété qui aura changé est fleet.busCapacity qui va devenir 40 et elle ne peut pas être en dessous de 1 ou en haut de 100. 

2. Pourquoi les scénarios sont-ils lus comme des **ressources** (`getResourceAsStream`) plutôt que comme des fichiers ? Qu'est-ce que ça change quand on lance avec le bouton Play ?


- Les scénarios sont lue comme des ressources plutôt que des fichiers, la méthode open dans la class Ressource compare les noms des fichiers properties avec les noms dans la liste de Scénario.BUNDLE. De plus, une ressource est un fichier qui voyage avec le code à l'intérieur et elle est cherché dans le classpath, à côté des classes compilées. Avec le bouton Lancer, le programme trouvera toujours (appart si le scénario est mal écrit dans le BUNDLE) les fichiers properties sans aucune configuration.

3. *Expérience* : créez un scénario avec `fleet.busCapacity = 0`. Que se passe-t-il ? Quelle classe
   l'a refusé, et pourquoi est-ce mieux qu'un plantage plus tard dans la simulation ?

- Quand on crée un scénario avec `fleet.busCapacity = 0` et on essaye de rouler le programme avec le nouveau scénario (exploration-settings-3), une erreur apparait puisque le minimum pour `fleet.busCapacity` est égale à 1. La classe qui refuse ce scénario est Settings parce que dans la méthode from, ça vérifie si les valeurs correspondent entre le minimum (dans ce cas, c'est 1) et le maximum (dans ce cas, c'est 100). C'est meilleurs que ça plante au début, car ça nous donne une raison de pourquoi le programme n'a pas pu fonctionner.

## 3. `graph` — Dijkstra générique

Membre de l'équipe : Rodriguez Arevalo Diego Alberto

1. Expliquez le rôle de la `PriorityQueue` dans `ShortestPath.find`. Que contient chaque entrée ?

- Le rôle de PriorityQueue dans `ShortestPath.find` est de trouver le prochain nœud à explorer étant toujours le moins cher/petit. Dans la méthode find, le comparateur compare les entrées du PriorityQueue et re grade qu'elle possède le "cost" le moins cher. Chaque Entrée/Entry contient un node de type générique et un cost de type double. Dans la PriorityQueue, il compare le cost de tous les nodes est les trier du plus petit aux plus grands.

2. Que sont les entrées « périmées » (*stale*) ? Pourquoi les ignorer plutôt que de les retirer de la file ?

- Une entrée périmée est un chemin moins cher qui a été trouvé après son ajout dans la file. Il est meilleur de l'ignorer parce qu'un PriorityQueue de Java ne permet pas de diminuer la priorité d'un élément. De plus, si on voudrait enlever cette entrée périmée, ça nous couterait trop pour peu de gain. Par exemple, si une valeur ne vaut rien et on la rajoute dans la file, ça prendra plus de temps à parcourir toute la file pour la retirer que de juste l'ignorer cette valeur et de jamais la mettre dans la file.  


3. `ShortestPath` ne parle jamais de bus ni d'Uber. Trouvez ses **trois** utilisations dans le projet et, pour chacune, dites ce qu'est un nœud et ce que coûte un pas.

- Les trois utilisations de ShortesPath dans le projet sont dans map.BusLinePlanner, dans trip.TripPlanner et dans trip.Road. Pour map.BusLinePlanner, c'est dans la méthode drawCandidate. Un nœud est une intersection et le coût d'un pas est la longueur de la route (elle devient plus cher si elle est déjà desservie). Pour trip.TripPlanner, c'est dans la méthode planByBus. Un nœud est un Boarding et un pas est les minutes de trajet ou celle d'une correspondance. Pour trip.Roads, c'est dans la méthode fastestRoute. Les nœuds valent tous les nœuds et un pas est 1 minute par tronçon/trajets par Uber.

4. Quelle est la complexité de `find` en fonction du nombre de nœuds et de pas ?

- La complexité de find en fonction de (nœuds et de pas) est d'une complexité algorithmique O((n+m) log n) où (n) est le nombre de nœuds et (m) est les nombres de pas. Tout d'abord, on parcourt la Collection sources au complet et on ajoute un Entry, plus un "cost" dans la PriorityQueue. Ces opérations apportent la complexité algorithmique à O(n log n) puisque parcourir une Collection vaut n, insérer dans un HashMap vaut 1 et ajouté dans une PriorityQueue vaut log n, ce qui donne n log n. Ensuit, on entre dans une boucle while jusqu'à que la PriorityQueue soit vide (donc on parcourt au complet une liste, ce qui nous donne (n)), on check avec deux if et on traverse une nouvelle liste avec les "steps" (donc on parcourt au complet une liste différente, ce qui nous donne (m)) et chaque fois qu'on répète cette boucle for, on passe par deux HashMap (donc O(1) pour les deux) et on repasse par la PriorityQueue (donc log n, encore). En complexité algorithmique de la méthode find devient O((n + m) log n) puisqu'on parcourt deux différentes listes (donc n + m) et on ajoute des valeurs dans le PriorityQueue (donc log n). Total : O((n + m) log n). 

## 4. `trip` — les trajets

Membre de l'équipe : Rodriguez Arevalo Diego Alberto

1. Qu'est-ce qu'un `Boarding` ? Pourquoi le nœud du graphe de recherche est-il une paire (arrêt, ligne) et pas simplement un arrêt ? Donnez un exemple où ça change le résultat. 

- Un `Boarding` est un record dans BusNetwork qui possède un arrêt de stop sur une ligne (line). C'est le nœud de recherche pour les méthodes addRides dans la class BusNetwork, c'est une paire d'arrêt et de ligne puisque ça coûte moins de passer de l'une à l'autre quand ils sont une paire. Cela est plus efficace d'avoir les deux en paire, car on peut rouler jusqu'à l'arrêt suivant où changer de ligne.

2. Comment `TripPlanner.toRides` transforme-t-il une suite de `Boarding` en une liste de `BusRide` ?

- Dans la méthode toRides de la class TripPlanner, elle transforme une suite de Boarding en une liste de BusRide en comparant le path précédent et le path actuel. En effet, si la ligne actuelle n'égale pas la ligne précédente, on rajoute un Objet BusRide dans la liste rides contenant la ligne précédente, un arrêt de stop, l'arrêt de stop précédent et on refait cela pour toutes les autres rides, sauf la dernière qui se fait à l'extérieur de la boucle, puis on retourne rides.  

3. Pourquoi `Ride` est-elle une interface `sealed` ? Où le projet profite-t-il du `switch` sur ses deux implémentations ?

- Ride est une interface sealed parce qu'elle forme un sort de contrat avec les class qu'utilisent ses fonctions. l'attribut `sealed` donnait à l'interface indique que juste les class qu'on permet peuvent utiliser les fonctions dans la class Ride. Ces class étant BusRide et UberRide. Le projet profite dans le switch de la méthode view dans Snapshot pour transformer un UberRide ou BusRide en CustomerView. 

4. Pourquoi les tarifs (`Fares`) sont-ils en **cents** dans un `long` ? Donnez un exemple d'erreur que causerait un `double`.

- Les tarifs sont en cents dans un long, un long est bien plus grand qu'un int. De plus, on peut laisser le programme pendant plusieurs journées (dans le programme) et le nombre des tarifs pourrait arriver à la limite des int rapidement si on laisse le programme rouler à fois 16 ticks par seconde. On ne peut pas utiliser des doubles pour les cents puisqu'on ne veut pas avoir de valeur comme 100.1 cents. Le minimum pour les cents est 1 cent, appart si tu convertis un dollar du Zimbabwe.


## 5. `agent` — les acteurs

Nom du membre de l'équipe : Jose Luis Branco

1. Que fait un `Bus` quand il arrive à un terminus ? Suivez `update` et `departToNextNode`.

-À chaque tick, update() regarde d'abord si le Movement est au repos (isIdle()). Si oui et s'il reste des ticks d'arrêt (dwellTicksLeft > 0), le bus attend en décrémentant ce compteur ; sinon il appelle departToNextNode(). Ensuite movement.step() fait avancer le bus, et quand il arrive à un nœud, update() fait index += direction ; si ce nœud est un arrêt (map.isStop), dwellTicksLeft est remis à Time.STOP_DWELL_TICKS (10 ticks, soit 1 minute simulée). Un terminus est une intersection où la ligne s'arrête : le bus y attend donc une minute comme à n'importe quel arrêt. Quand le délai est écoulé, departToNextNode() regarde si index + direction sort de la liste line.nodeIds() (avant le premier nœud ou après le dernier) : si oui, il fait demi-tour en inversant direction (+1 devient -1 et inversement), puis movement.headTo() envoie le bus vers le nœud suivant. C'est ce qui fait l'aller-retour sans fin. isHeadingTo() tient compte de ce cas : un bus arrêté à un terminus est considéré comme ayant déjà fait demi-tour.

2. Dessinez la machine à états d'un `Customer` (`WAITING`, `ASSIGNED`, `IN_TRANSIT`, `ARRIVED`) :
   quelles méthodes font passer d'un état à l'autre, et qui les appelle (le client ou l'Uber) ?

-Un Customer commence en WAITING. Pour une course en bus, c'est le client qui agit : boardIfPossible() appelle tryToBoard(), qui passe à IN_TRANSIT quand Bus.tryBoard() réussit ; plus tard getOffIfArrived() appelle getOffAtLastStop(), puis finishRide(). Pour une course en Uber, WAITING → ASSIGNED se fait avec tryClaim() (un compareAndSet), appelé par le Dispatcher (sur le thread du moteur, avant la phase des Uber) ou par un Uber qui cherche une demande ouverte (claimNearestRequest, claimOldestRequest). Ensuite l'Uber fait ASSIGNED → IN_TRANSIT avec pickedUp() à la prise en charge, puis appelle droppedOff() au dépôt, qui appelle finishRide(). finishRide() décide : dernière course → ARRIVED ; sinon retour à WAITING pour la course suivante (correspondance, rideIndex++). Avec Q8, tryGiveUp() fait WAITING → GAVE_UP, appelé par la phase de bilan de Simulation ; un client ASSIGNED ou IN_TRANSIT n'abandonne jamais, car le compareAndSet exige l'état WAITING.

    WAITING ──tryClaim()──► ASSIGNED ──pickedUp()──► IN_TRANSIT ──finishRide()──► ARRIVED
       │                                                  ▲   │
       ├────────── boardIfPossible() (bus) ───────────────┘   └──► WAITING (correspondance)
       └──tryGiveUp()──► GAVE_UP

3. `Bus` et `Uber` possèdent un `Movement` au lieu d'hériter d'une classe `Vehicle`. Qu'est-ce que la
   composition apporte ici ? Qu'est-ce qu'on perdrait avec l'héritage ?

-Bus et Uber ne partagent que le déplacement de nœud en nœud (1 tronçon = 1 minute), qui est dans Movement. Tout le reste est différent : le Bus suit une ligne en aller-retour, s'arrête une minute à chaque arrêt et a plusieurs places ; l'Uber a une seule place (Uber.CAPACITY), réserve un client avec tryClaim() ou erre au hasard. Avec la composition, chaque classe prend seulement ce dont elle a besoin et Movement se teste seul. Avec une classe Vehicle, Bus et Uber seraient liés par une hiérarchie : une modification de Vehicle toucherait les deux, il faudrait ajouter des champs et des méthodes qui ne servent qu'à l'un des deux, et Java n'autorise qu'une seule classe parente.

4. Expliquez la boucle de `Bus.tryBoard()`. Que se passerait-il avec `if (passengers < capacity) passengers++;`
   si deux clients montent en même temps ? Faites le scénario pas à pas.

-tryBoard() lit le nombre de passagers dans un AtomicInteger ; si le bus est plein elle renvoie false, sinon elle essaie compareAndSet(actuel, actuel + 1) et, si un autre thread a changé la valeur entre-temps, elle recommence avec la nouvelle valeur. Avec if (passengers < capacity) passengers++, prenons un bus de 5 places avec 4 passagers : (1) le client A lit 4 et le test 4 < 5 réussit ; (2) le client B lit aussi 4, le test réussit encore ; (3) A écrit 5 ; (4) B écrit 5. Il y a 6 personnes dans un bus de 5 places, et le compteur dit 5. La vérification et l'écriture sont deux opérations séparées, donc un autre thread peut passer entre les deux. Avec le compareAndSet, A réussit (4 → 5) ; le compareAndSet(4, 5) de B échoue parce que la valeur est maintenant 5 ; B relit 5 et est refusé. Le bus ne dépasse jamais sa capacité.

5. Même question pour `Customer.tryClaim()` et deux Uber.

-tryClaim() renvoie false si la course actuelle n'est pas une UberRide, sinon elle fait state.compareAndSet(WAITING, ASSIGNED) sur un AtomicReference. Avec un simple if (state == WAITING) state = ASSIGNED : (1) l'Uber A lit WAITING ; (2) l'Uber B lit WAITING ; (3) A écrit ASSIGNED et croit avoir le client ; (4) B écrit ASSIGNED et croit aussi l'avoir. Les deux Uber roulent vers le même client. Avec le compareAndSet, un seul des deux réussit ; l'autre reçoit false, car l'état n'est plus WAITING, et il cherche un autre client.

6. À quoi servent `VehicleView` et `CustomerView` ? Pourquoi l'interface ne lit-elle pas directement les `Bus` ?

-Ce sont des « photos » immuables (des records) d'un véhicule ou d'un client, créées par Snapshot.capture sur le thread du moteur à la fin du tick. Les Bus, eux, sont modifiés pendant le tick par le moteur et par les threads parallèles (passagers, position, état). Si l'interface les lisait directement, elle pourrait voir un monde à moitié mis à jour (par exemple un compteur de passagers incohérent) et elle dépendrait des détails internes de agent. Avec les vues, l'interface lit des données figées, sans verrou, et ne connaît que le Snapshot.

## 6. `metrics` — les compteurs

Nom du membre de l'équipe : Alessandro D'auria

1. Pourquoi `compteur++` sur un `long` perd-il des mises à jour quand plusieurs threads l'exécutent ?
   Décomposez l'instruction en étapes.

- L'opérateur d'incrémentation n'est pas atomique et ne permet pas le changement (lecture et ecriture) de la valeur dynamiquement. Si par exemple long est partager par plusieurs threads il y aura une "course" (race condition) qui malheureusement peut amener à l'écrasement d'une valeur qui n'a pas encore été incrémenter par le premier thread.
Si on prenait par exemple deux threads dont il y a thread A et thread B. Thread A va lire la valeur dans compteur et thread B la lira en meme temps donc il aura la meme valeur lors de la modification. La deuxieme étape arrive lorsque Thread A finit et increment la valeur initiale de 1 et Thread B devrait été la valeur (initial + 1) + 1 mais finira par just inital + 1 car ils on lu la même valeur. Bref perte d'une incrémentation.

2. Pourquoi `LongAdder` plutôt que `AtomicLong` ici ? Dans quel cas `AtomicLong` serait-il meilleur ?

- LongAdder est utilisé simplement car il y a beacoup d'écriture dans Metrics au lieur d'affichage. Plusieurs threads qui modifient la valeur des compteurs sans arret. Le bienfait d'utiliser LongAdder permet une meilleur éfficacité par rapport a l'écriture dans un environnement multithread. AtomicLong utilise le CAS (Compared and Swap) donc si sa compare sans arret on a une perte de temps a cause de l'accumulation du CAS. Les raisons d'utiliser AtomicLong seront si il y a moins de threads pour le multithreading ou moins de mises a jour. Il y a aussi lorsqu'on veut calculer une valeur maximale ou minimale ou appliquer une fonction a la valeur actuelle.

3. *Expérience* : lancez `MetricsRaceTest` et `BoardingRaceTest`. Remplacez temporairement le
   `LongAdder` de `delivered` par un `long` et relancez : que voyez-vous ? (Remettez le code ensuite.)

- Suite a l'expérimentation, le test "noLostUpdates" n'a pas réussi donc on peut considérer que les valeurs ont subit une perte d'information pendant l'execution du programme.

## 7. `engine` — le moteur

Nom du membre de l'équipe : Alessandro D'auria

1. Décrivez les 4 phases d'un tick dans `Simulation.tick()`. Lesquelles sont parallèles ? Pourquoi
   seulement celles-là ?

- la première est le tick de bus qui parvient de bus.update(tick) et busStops,refresh(buses) qui met a jour l'états des arrets concernant les bus. La deuxième phase est celle des ubers qui sont maintenant par rappport au dispatcher. Le dispatcher est associer pour les demandes ouvertes des ubers et le update chaque tick pour le mettre à jour. La troisième phase est celle des clients ou customers qui détermine le statut des clients par tick par rapport au fait s'ils doivent descendre ou rester abort le bus ou uber. La dernière phase cherche à regler les abandons des clients avec les méthodes d'abandon dans metrics et le waitingQueue. Les phases parallèles sont ubers et customers car les autres phases sont bases sur un fonction de tick globale tandis que l'execution des mises a jours parmis les ubers et les clients sont individuelles et peuvent alors se faire une synchronasisation ciblée.

2. Comment la boucle de `Simulation.run()` garde-t-elle un rythme fixe ? Que fait-elle quand elle
   prend du retard (`MAX_LAG_NANOS`) ?

- La boucle guarde un rythme fixe en maintenant une planification a chaque itération a partir d'une horloge cible. Lorsqu'il se rends a la find il vérifie l'écart et si'il est en avance il va attendre avec un wait jusqu'on la rattrape. Lorsqu'il est en retard elle laisse nextTick avancer normamelement par rapport au tickPeriodNanos donc cela force un essay de rattrapage en enchainant les ticks. Si le retard est trop avancer il abandonne et mets sa valeur de nextTick a le temps actuelle de System.nanoTime pour éviter un débordage de demande de rattrapage pour que le moteur ne s'écrase pas.

3. Comment le « rythme du moteur » du tableau de bord est-il mesuré ? Que signifie un rythme sous la cible ?

- le rythme du moteur est mesuré en calculant avec la valeur du calcul dans measuredTicksPerSecond et elle mets a jour lastTick et lastsMeasureNanos. Si le rythme est sous la cible, le moteur ne peut pas suivre le rythme qu'on demande et cela le rends lent par rapport au moteur.

4. *Expérience* : posez un point d'arrêt dans `Customer.update` et lancez en mode Debug. Dans le
   panneau *Threads*, quels threads voyez-vous ? Lequel exécute ce code ?

- 

5. Faites un tableau des structures partagées (`Bus.passengers`, `Customer.state`, les compteurs de
   `Metrics`, `Simulation.snapshot`, la vitesse et la pause) : pour chacune, quels threads **écrivent**,
   quels threads **lisent**, et quel mécanisme rend l'accès sûr (`AtomicInteger`, `AtomicReference`,
   `LongAdder`, `volatile`, immuabilité) ?

-  | Structure partagées | écrivent | lisent | rends accès à |
   |---------------------|----------|--------|---------------|
   | bus.Passengers | ForkJoinPool.commonPool(tryBoard(), alight()) | ForkJoincommonPool, simulation-engine(view(), is full(), Snapshot.capture()) | AtomicInteger(compareAndSet et decrementAndGet) |
   | Customer.state | ForkJoincommonPool(tryClaim(), simulation-engine(tryGiveUp())) | ForkJoincommonPool, simulation-engine, Snapshot.capture(), state(), !isWaiting() | AtomicReference<State> (compareAndSet) |
   | Metrics | ForkJoincommonPool, simulation-engine | simulation-engine(Snapshot.capture()) | LongAdder, AtomicLong, accumulateAndGet pour longestWaitTicks |
   | Simulation.snapshot | simulation-engine (publishSnapshot()) | EDT Swing DashboardPanel.refresh(), snapshot() | volatile et immutabilité (record Snapshot, record Stats, List.copyOf, Map.copyOf) | 
   | Vitesse | setSpeed() (1x, 4x, 16x) | simulation-engine(tick PeriodNanos(), publishSnapshot()), EDT (DashboardPanel.refresh()) | volatile int |
   | Pause | EDT Swing (setPaused() (bouton pause)) | simulation-engine (run()), EDT (DashboardPanel.refresh()) | volatile boolean |

6. Le champ `snapshot` de `Simulation` est `volatile`, mais les objets `Snapshot` ne sont jamais
   verrouillés. Pourquoi est-ce suffisant ? Que pourrait voir l'interface si le champ n'était pas
   `volatile`, ou si `Snapshot` était modifiable ?

- Volatile permet la visibilité de la mémoire et de la nouvelle référence de snapshot vers les autres threads, l'immuabilité de Snapshot êmpeche tout après la publication donc il n'a pas besoin de verrou. Sans volatile dans Snapshot, il pourrais y avoir une référance null ou non publié. Si Snapshot était modifiable, l'EDT pourrait lire des lire des objets qui sont sous une modification et donne un résultat incohérents. On est plus sure du verrouillage.


## 8. `ui` — l'interface

Nom du membre de l'équipe : Jose Luis Branco

1. Pourquoi la ville est-elle dessinée **une seule fois** dans une image (`MapRenderer`) ? Que se
   passerait-il si on redessinait les 1 000 tronçons 60 fois par seconde ?

-La ville est immuable : les tronçons ne changent jamais. MapRenderer.render() la dessine donc dans une BufferedImage, et SimulationPanel garde cette image dans le champ mapImage ; elle n'est refaite que si la taille de la fenêtre change. À chaque image, paintComponent() n'a qu'à copier l'image (drawImage), puis à dessiner par-dessus ce qui bouge : les pastilles d'attente et les véhicules. Redessiner les 1 000 tronçons 60 fois par seconde ferait 60 000 tracés de ligne par seconde, avec anticrénelage, sur le thread de l'interface (l'EDT) pour un résultat identique : l'interface deviendrait lente, le tableau de bord et les clics seraient retardés, et le processeur serait occupé pour rien.

2. Comment `SimulationPanel` rend-il le mouvement fluide alors que le moteur ne tourne qu'à 20 ticks
   par seconde ? Trouvez le calcul d'`alpha`.

-Le moteur publie une position par tick, mais l'interface se redessine environ 60 fois par seconde. Chaque VehicleView contient la position du tick précédent (previousX, previousY) et celle du tick courant (x, y). Dans SimulationPanel.drawVehicles(), l'alpha est la part du tick écoulée depuis la publication du Snapshot :

    double alpha = Math.clamp((double) (System.nanoTime() - snapshot.publishedAtNanos()) / snapshot.tickPeriodNanos(), 0.0, 1.0);

puis chaque véhicule est dessiné à x = previousX + (x - previousX) * alpha (et de même pour y). Alpha vaut 0 juste après la publication, 1 à la fin du tick, et clamp le garde entre 0 et 1 si le moteur a du retard. Comme tickPeriodNanos change avec la vitesse (×1, ×4, ×16), le mouvement reste fluide à toutes les vitesses.

3. Qui appelle `DashboardPanel.refresh()`, sur quel thread, et à quelle fréquence ?

-C'est le minuteur Swing créé dans MainWindow : new Timer(FRAME_MILLIS, e -> { canvas.repaint(); dashboard.refresh(); }). Il s'exécute sur l'EDT, toutes les 16 ms, donc environ 60 fois par seconde, quel que soit le rythme du moteur. refresh() est aussi appelée une fois à la fin du constructeur de DashboardPanel. Elle ne lit que le dernier Snapshot.

4. Où afficheriez-vous une nouvelle statistique ? Suivez le chemin complet : `Metrics` →
   `Snapshot.capture` → `Snapshot.Stats` → `StudentPanel`.

-Exemple avec la plus longue attente (Q1). Dans Metrics : on ajoute le compteur (un AtomicLong longestWaitTicks, mis à jour dans recordBoarding) et un accesseur longestWaitMinutes(). Dans Snapshot.capture, sur le thread du moteur, on lit metrics.longestWaitMinutes() et on le passe au constructeur de Stats. Dans le record Snapshot.Stats, on ajoute le composant double longestWaitMinutes. Enfin, StudentPanel.refresh(snapshot) lit snapshot.stats().longestWaitMinutes() et l'affiche (« Plus longue attente : 42 min »), depuis le minuteur de MainWindow. À aucun moment l'interface ne lit directement Metrics.

## 9. `map` — la génération et SQLite

Nom du membre de l'équipe : Alessandro D'auria

1. Expliquez l'échantillonnage de Poisson de `RoadLayout.sampleIntersections`. Pourquoi les
   intersections ne forment-elles pas d'amas ?

- Le fait d'un échantillonnage qui tire un nombre aléatoire d'événements a partir d'un moyen. Dans RoadLayout.sampleIntersection, elle génére un point aléatoire d'une marge de chaque coté pendant le dérouolement de SAMPLING_ATTEMPTS. Elle le fait du coté par rapport a l'axis du X et du Y puis elle garde les points qui sont retenus comme supérieurs ou égale a city.intersectionsSpacing(). Elle ne créer pas d'amas car il y a une interdiction d'apparition d'un nouveau point a moins que intersectionSpacing() dise autre chose. Chaque intersection lui donne un zone relative qui est minimale autour d'elle pour repartir les points de facon relative sans concentration locale.


2. En une phrase, quelle règle décide si deux intersections sont reliées par une route
   (`RoadLayout.gabrielGraph`) ? Lisez ensuite les tests `graphIsConnected` et
   `roadsNeverCrossOutsideIntersections` de `MapGeneratorTest` : que vérifient-ils, et comment ?

- Deux intersections sont reliées seulement si aucun autre point d'intersection se trouve strictement a l'intérieur du cercle les reliant. GraphIsConnected vérifie que l'ensemble du graph est accessible en partant du noeud 0. Il commence par lancer un parcour a partir du noeud 0 oour pouvoir ensuite suivre les voisins avec neighbors(id) puis finit avec assertEquals que le nombre de noeuds atteints est le meme que le nombre total de noeuds. roadsNeverCrossOutsideIntersection vérifie qu'il n'a aucune pair d'arets qui forme une intersection sans noeud commun donc nu croisement perpendiculaire interdit. Il le vérifie en commencait avec un parcour parmi tout les paires d'arêts qui partage aucun sommet et utilise assertFalse pour vérifier l'intersection entre elles.

3. Quand `transit.db` est-il régénéré ? Qu'est-ce que l'« empreinte » stockée dans la table `meta` ?

- transit.db se régénere quand la valeur associé a la clé "fingerprint" ne correspond plus a celle du démarrage. Lorsque c'est le cas il y a supprimation et la récréation des tables avec une transaction unique utilisant conn.setAutoCommit(false). L'empreinte stockée dans la table meta est le fingerprint. Le fingerprint est construite par le string dans loadOrGenerate qui est enregistré dans le tableau meta. Elle est un résumé du schéma qui cherche a détecter si le schéma stocké est toujours en usage ou correspond à un autre paramétrage.

4. Pourquoi la simulation ne fait-elle **aucun** accès à SQLite pendant qu'elle tourne ?

- Grace à la carte stocké en mémoire de loadOrGenerate -> load, MapStore permet la productoin d'un objet CityMap contenant tout. Toutes les lectures et mises à jour sont configurer avec la mémoire pendant la simulation donc on évite la latence par les entrées et sorties de SQLite a chaque pas de la simulation.


## 10. Questions transversales

Nom du membre de l'équipe : Jose Luis Branco

1. Dessinez le graphe des dépendances entre les 9 paquetages. Pourquoi aucune flèche ne remonte-t-elle
   vers `ui` ?

-   ui       → engine, agent (les vues), model, trip, metrics (RunLog)
    engine   → agent, trip, metrics, model, settings
    agent    → trip, metrics, model, engine (Event, EventLog)
    trip     → graph, model
    metrics  → model, engine (RunLog utilise Snapshot)
    map      → graph, model, settings
    graph, settings, model → rien
    
(Main, hors paquetage, relie map, engine et ui.)
ui est tout en haut : personne ne l'importe. Le moteur ne connaît ni la fenêtre ni ses classes, il publie seulement un Snapshot immuable que l'interface vient lire. Grâce à cela, le moteur se teste sans fenêtre (SimulationTest), on peut changer l'interface sans toucher à la simulation, et il n'y a aucun risque de cycle entre le thread du moteur et l'EDT.
Remarque : deux flèches de notre code ne suivent pas ce schéma : agent → engine (Customer utilise Event et EventLog, Q11) et metrics → engine (RunLog utilise Snapshot, Q4). Aucune ne remonte vers ui.

2. Choisissez une classe que vous trouvez bien écrite et une que vous trouvez difficile à lire.
   Justifiez avec les règles de clean code de `ETUDIANTS.md`.

-Bien écrite : BusLinePlanner. Elle a une seule idée (tracer les lignes de bus sur un RoadLayout), environ 110 lignes, et chaque valeur a un nom commenté (MIN_SPAN_OF_DIAGONAL, REUSE_PENALTY, MAX_SHARED_ROADS, ATTEMPTS, MAX_LINE_NUMBER), donc aucun nombre magique. Ses méthodes sont courtes (drawCandidate, steps, isAcceptable) et sa Javadoc explique le pourquoi des règles. Elle dépend de model, graph et settings, jamais de l'interface.
Difficile à lire : Customer. Elle dépasse les 150 lignes et fait plusieurs choses : la machine à états, les montées et descentes en bus, les courses pilotées par l'Uber, le paiement des tarifs, les événements du journal et les métriques. Les méthodes pickedUp() et droppedOff() sont visibles seulement dans le paquetage et appelées par Uber : pour comprendre un changement d'état, il faut lire deux classes. Les règles « une classe = une idée » et « classes de moins de ~150 lignes » ne sont pas respectées.


3. Si vous deviez ajouter un troisième mode de transport (vélo en libre-service), quelles classes
   faudrait-il créer ou modifier ?
-À créer : un record BikeRide(prise, dépôt) qui implémente Ride, un agent Bike (avec un Movement, comme Uber) et son planificateur dans trip. À modifier : Ride (liste permits de l'interface sealed), Snapshot.view et les autres switch sur Ride (le compilateur les signale, c'est l'avantage de sealed), Customer (boardIfPossible et les états pour le nouveau mode), CustomerView.Mode et VehicleView.Kind (valeur BIKE), Fares (prix du vélo) et Metrics (recettes), Settings et simulation.properties (fleet.bikes, fares.bike), CustomerSpawner (part des clients à vélo), Simulation (liste de vélos, phase de mise à jour, snapshot), et l'interface (SimulationPanel, FleetPanel, Palette) pour les dessiner.
