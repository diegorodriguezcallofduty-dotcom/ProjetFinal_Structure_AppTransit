# Réponse pour les questions dans QUESTION.md

### Question 1 

Nom du membre : Alessandro D'auria

Code :

### Dans metrics/Metrics :

```java
private final AtomicLong longestWaitTicks = new AtomicLong(0);
longestWaitTicks.accumulateAndGet(waitTicks, Math::max);
public double longestWaitMinutes() {
        return Time.ticksToMinutes(longestWaitTicks.get());
    }
```


### Dans StudentPanel :


```java
lines.add(String.format("Plus longe attente : %.0f min", snapshot.stats().longestWaitMinutes()));
```

### Dans Snapshot : 

```java
Stats stats = new Stats(...**, metrics.longestWaitMinutes()**);
public record Stats(...**, double longestWaitMinutes**) {}
```

- Réponse 

(Lorsque la rencontre de deux threads il y a prise d'une compétition d'ou la valeur qui est modifiée simultanément par les threads résultants avec un écrasement de mise à jour et un déchirement de lecture. L'écrasement d'une des valeurs se fait car il y a la lecture d'une et avant que la modification prennent place le deuxieme thread lit la valeur vierge donc la premiere valeur se perd. Le déchirement fait référence au long du JVM 32 bit qui sépare la lecture en deux (32 fort et 32 faible) si deux threads accedent au long simultanément. la lecture se compromise et il y aura la moitie de la nouvelle valeur et l'autre moitie sera l'ancienne resultant une valeur innexistant/valide.
L'accumuleAndGet permet la lecture le calcul et l'écriture de facon atomique grâce au CAS. Le CAS le thread lit la value, fait le calcul et fait un vérification avec le processeur pour voir si la valeur na pas changer et si oui elle échoue et recommence avec la valeur modifié jusqu'elle réussi. Le CAS evite les erreurs avec long grace qu'elle ne permet pas l'écrasement aveugle d'une valeur et recommence si c'est le cas, elle utilise aussi 64 bit donc le déchirement n'est pas un problème. LongAdder est pour add, increment et decrement donc la fonction de comparaison Math.max ne fonctionne pas et il y a aussi pas de retour donc on ne peut pas prendre la valeur exact apres un ajout pour comparer au maximum.)

## Vérification du code avec : 

```java
    @Test
    void longestWaitIsNeverLost() throws Exception {
        Metrics metrics = new Metrics();
        CountDownLatch startGate = new CountDownLatch(1);

        try (ExecutorService pool = Executors.newFixedThreadPool(THREADS)) {
            for (int t = 0; t < THREADS; t++) {
                final int threadId = t;
                pool.submit(() -> {
                    startGate.await();
                    for (int i = 0; i < UPDATES_PER_THREAD; i++) {
                        long wait = (threadId == 0 && i == UPDATES_PER_THREAD / 2)
                                ? 999_999L
                                : ThreadLocalRandom.current().nextLong(1, 500_000L);
                        metrics.recordBoarding(wait);
                    }
                    return null;
                });
            }
            startGate.countDown();
        }

        assertEquals(Time.ticksToMinutes(999_999L), metrics.longestWaitMinutes(), 1e-12);
    }
```


## Question 2

Nom du membre : Rodriguez Arevalo Diego Alberto

### Code :

#### Dans le SnapShot :
        waitingInLine = Map.copyOf(waitingInLine);
        List<CustomerView> waiting = new ArrayList<>();
        **Map<Integer, Integer> waitingInLine = new HashMap<>();**
        long inTransit = 0;
        for (Customer c : customers) {
        if (c.isWaiting()) {
        **CustomerView v = view(c);**
        **waiting.add(v);**
        **if(v.mode() == CustomerView.Mode.BUS){
        waitingInLine.merge(v.line(), 1, Integer::sum);
        }**
        } else if (c.state() == Customer.State.IN_TRANSIT) {
        inTransit++;
        }
        }

#### Dans le StudentPanel : 
        new TreeMap<>(snapshot.waitingInLine()).forEach((line, n) ->
        lines.add("Ligne " + line + " : " + n + ( n > 1 ? " clients " : " client")));


-  Pour faire un seul parcours dans le Threads du moteur, j’avais décidé de la faire le code de la question 2 dans la boucle forEach pour ne pas devoir refaire un autre parcours de la liste des Customers. Les structures de données utilisées dans le deuxième exercice étaient un HashMap et un TreeSet. Dans cet exercice, un HashMap est utilisé pour compter le nombre de «customers» qui attendent spécifiquement pour un autobus, en faisant un «merge» avec «v.line()» comme clé pour indiquer la line de bus que le «customer» est en train d’attendre. Le numéro 1 indique d’ajouter un client qui attend dans la file. «Integer::sum» additionne la valeur existante avec la nouvelle (donc 1 + 1). L’utilisation du HashMap a une complexité algorithmique de O (1). Cependant, on fait un forEach avant d’utiliser le HashMap. Le TreeSet est utilisé dans le «StudentPanel» puisqu’elle trie automatiquement ses valeurs par ordre croissant. Sa complexité algorithmique est de O(log n). Donc en total, la complexité algorithmique du deuxième exercice est de O(n log n) parce qu'on doit traverser l’entièreté de la liste «Customer» et ensuite faire un «TreeSet» pour chaque nouvelle ligne quand veut afficher.


- Vérification du code avec : long waitingBus = waiting.stream().filter(v -> v.mode() == CustomerView.Mode.BUS).count();
  long total = waitingInLine.values().stream().mapToLong(Integer::longValue).sum();
  if (total != waitingBus) {
  throw new IllegalStateException("Somme " + total + " != clients bus " + waitingBus);
  }

## Question 3

Nom : Rodriguez Arevalo Diego Alberto

### Code

#### Dans SnapShot
        long totalPassengers = 0;
        long totalCapacity = 0;
        double bestShare = -1;
        String busiestBus = "aucun";
                for(VehicleView v : vehicles) {
                if(v.kind() == VehicleView.Kind.BUS){
        totalPassengers += v.passengers();
        totalCapacity += v.capacity();
        double share = (double) v.passengers() / v.capacity();
                        if(share > bestShare){
        bestShare = share;
        busiestBus = "bus " + v.id() + " (" + v.passengers() + "/" + v.capacity() + ")";                }
                }
                }
        double averageOccupancy = totalCapacity == 0 ? 0 : (double) totalPassengers / totalCapacity;
        
        Stats stats = new Stats(... averageOccupancy, busiestBus);
        
        public record Stats(... double averageOccupancy, String busiestBus) {
        }

#### Dans StudentPanel

        lines.add(String.format("Occupation moyenne : %.0f %%<br>Plus chargé : %s",
                snapshot.stats().averageOccupancy() * 100, snapshot.stats().busiestBus()));

### Explication

Dans la méthode capture de la class Snapshot, on essaye de trouver le taux d'occupation moyen des bus et le bus le plus chargé. On commence faire 4 nouvelles variables, un pour le total des passengers, un pour le total de capacité, un pour le trouver le bus le plus chargé et un pour le bus le plus plein. On fait un for loop pour trouver le nombre de passengers et de place prise dans le bus. Ensuite, on calcule les passengers diviser par la capacité d'un bus pour trouver les places prise dans le bus et on écrit l'id du bus avec le nombre de passenger et les places dans le bus. Avec le total de passenger et le total de capacité, calculer en double, en retrouve la moyenne d'occupation pour les bus. Les calculs se font dans le thread du moteur parce que l'interface lit le dernier Snapshot et il ne touche pas aux Agents. On fait "somme des passagers" / "somme des places" à la place de "moyenne des taux de chaque bus", même si les 2 arrive au même numéro. En effet, le premier calcul les vraies places occupées dans toute la flotte et l'autre donne le même poids pour tous les autobus. Cependant, si le code change pour permettre différent type de capacité d'autobus, la moyenne des taux ne fonctionnerait pas à cause du nouveau changement.

### Vérification

Quand j'ai fait un test pour voir l'occupation moyenne dans le scénario "default", la valeur monta jusqu'à 14%, mais dans le scénario "gros-bus", la valeur ne monté pas plus de 2%.

## Question 4

Nom du membre : Jose Luis Branco

Code :

Dans metrics/RunLog (nouvelle classe) :

```java
public final class RunLog {

    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS run_stats (
                id                INTEGER PRIMARY KEY AUTOINCREMENT,
                saved_at          TEXT    NOT NULL,
                seed              INTEGER NOT NULL,
                simulated_minutes INTEGER NOT NULL,
                delivered         INTEGER NOT NULL,
                average_wait      REAL    NOT NULL,
                revenue_cents     INTEGER NOT NULL
            )""";

    private static final String INSERT = """
            INSERT INTO run_stats
                (saved_at, seed, simulated_minutes, delivered, average_wait, revenue_cents)
            VALUES (?, ?, ?, ?, ?, ?)""";

    private RunLog() { }

    /** Enregistre un résumé de la séance dans la table run_stats (créée au besoin). */
    public static void save(Path dbFile, long seed, Snapshot snapshot) {
        Snapshot.Stats stats = snapshot.stats();
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbFile)) {
            try (Statement st = conn.createStatement()) {
                st.execute(CREATE_TABLE);
            }
            try (PreparedStatement ps = conn.prepareStatement(INSERT)) {
                ps.setString(1, LocalDateTime.now().toString());
                ps.setLong(2, seed);
                ps.setLong(3, snapshot.simulatedMinutes());
                ps.setLong(4, stats.delivered());
                ps.setDouble(5, stats.averageWaitMinutes());
                ps.setLong(6, stats.busRevenueCents() + stats.uberRevenueCents());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Échec de l'enregistrement de la séance", e);
        }
    }
}
```

Dans engine/Simulation :

```java
private final long seed;

this.seed = settings.seed();   // première ligne du constructeur
Random random = new Random(seed);

/** Graine du hasard de cette simulation (même graine = même ville et mêmes arrivées). */
public long seed() {
    return seed;
}
```

Dans ui/DashboardPanel :

```java
private static final Path DB_FILE = Path.of("transit.db");

// FAIT Q4 (★) : bouton « Enregistrer la séance » qui écrit dans la table run_stats (JDBC)
add(Box.createVerticalStrut(8));
add(saveButton());

private JButton saveButton() {
    JButton save = new JButton("Enregistrer la séance");
    save.setAlignmentX(Component.LEFT_ALIGNMENT);
    save.addActionListener(e -> saveRun());
    return save;
}

private void saveRun() {
    try {
        RunLog.save(DB_FILE, simulation.seed(), simulation.snapshot());
        JOptionPane.showMessageDialog(this, "Séance enregistrée dans " + DB_FILE + ".");
    } catch (IllegalStateException ex) {
        JOptionPane.showMessageDialog(this, "Échec de l'enregistrement : " + ex.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
```

Réponse, j'ai créé la classe RunLog dans le paquetage metrics. Sa méthode save crée la table run_stats si elle n'existe pas, puis insère une seule ligne avec un PreparedStatement dont chaque ? est rempli avec setString, setLong ou setDouble. La connexion et les requêtes sont dans des try-with-resources, donc elles se ferment toujours, même en cas d'erreur. Les recettes sont la somme des recettes des bus et des Uber, déjà en cents dans le Snapshot. J'ai aussi ajouté l'accesseur seed() à Simulation et un bouton « Enregistrer la séance » dans DashboardPanel. Le bouton lit simulation.snapshot(), qui est une référence volatile vers un record immuable : le moteur n'est donc jamais bloqué et aucun verrou n'est nécessaire. La table run_stats n'est pas dans la liste des tables supprimées par MapStore.save, donc les séances enregistrées survivent à la régénération de la carte.

Enregistrer sur un clic plutôt qu'à chaque tick est préférable parce que SQLite écrit sur le disque, ce qui est lent : le faire plusieurs fois par seconde ralentirait la boucle de simulation et créerait des milliers de lignes inutiles, alors qu'un seul résumé par séance suffit pour comparer les scénarios. C'est la règle du projet : « SQLite pour le froid, la RAM pour le chaud ». Un PreparedStatement est préférable à une chaîne SQL construite avec + pour deux raisons. D'abord, la sécurité : une valeur contenant une apostrophe, comme O'Brien, casserait la requête, et une valeur malveillante pourrait injecter du SQL. Avec un ?, le pilote envoie la valeur séparément de la requête, donc elle est toujours traitée comme une donnée. Ensuite, les types : setLong, setDouble et setString convertissent correctement chaque valeur.

Complexité : une insertion est en O(1) par rapport au nombre de clients, puisqu'on ne lit que les chiffres déjà calculés dans le Snapshot ; la base ne grossit que d'une ligne d'environ 50 octets par clic. Note : RunLog (metrics) importe Snapshot (engine), alors qu'engine importe déjà metrics.Metrics, ce qui crée une dépendance circulaire. L'énoncé demande cette signature ; une alternative serait de passer des valeurs simples au lieu du Snapshot.)

Vérification du code avec :

Cliquer deux fois sur le bouton, puis vérifier dans l'onglet Database d'IntelliJ que `SELECT * FROM run_stats` donne 2 lignes avec seed = 42. Et avec un test, dans RunLogTest.java (paquetage metrics, base temporaire @TempDir) :

```java
class RunLogTest {

    @Test
    void savingTwiceOnAFreshDatabaseCreatesTwoRows(@TempDir Path dir) throws Exception {
        Path db = dir.resolve("transit.db");   // le fichier n'existe pas : la table doit être créée
        Snapshot snapshot = new Simulation(TestMaps.defaultCity(), Settings.defaults()).snapshot();

        RunLog.save(db, 42L, snapshot);
        RunLog.save(db, 42L, snapshot);

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + db);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM run_stats")) {
            rs.next();
            assertEquals(2, rs.getInt(1));
        }
    }
}
```

## Question 5 

Nom du membre : Alessandro D'auria

Code 

### Dans model/CityMap :


```java
public record GraphPortrait ( 
        double averageDegree,
        int mostConnectedId,
        int maxDegree,
        int deadEndCount) {

        }
        public GraphPortrait graphPortrait() {
            List<Integer> intersections = intersectionIds();
            if (intersections.isEmpty()) {
                return new GraphPortrait(0.0, -1, 0, 0);
            }
            
            long totalDegree = 0;
            int maxDegree = -1;
            int mostConnectedId = -1;
            int deadEndCount = 0;

            for (int id : intersections) {
                int degree = neighbors(id).length;
                totalDegree += degree;

                if (degree > maxDegree) {
                    maxDegree = degree;
                    mostConnectedId = id;
                }
                if (degree == 1) {
                    deadEndCount++;
                }
            }

            double averageDegree = (double) totalDegree / intersections.size();
            return new GraphPortrait(averageDegree, mostConnectedId, maxDegree, deadEndCount);

    }
```


### Dans Main.java :

```java
CityMap.GraphPortrait portrait = map.graphPortrait();
        System.out.printf("[Intersections] degré moyen : %.2f, plus connectée : %d (degré %d), culs-de-sac : %d%n",
                portrait.averageDegree(), portrait.mostConnectedId(), portrait.maxDegree(), portrait.deadEndCount());
```

- Réponse 

(Le bénéfice d'une liste d'adjacence est que chaque intersection se relie seulement a ces voisins et non toutes les autres intersections. Il y a aussi l'avantage de stocker seulement les voisins qui'll a alors qu'une matrice d'adjacence reserve une case pour tout cas possible, ce qui est inutile.La liste d'adjacence permet aussi un access rapide par rapport a une matrice dont la parcour est pour trouver une valeur non nulle car laplupart seront 0.
Pour le calcul la matrice d'adjacence fait 811 * 811 et se resultat * 4 donc > 2 000 000 et la conversion en Ko retourne eviron 650. Par contre, la liste d'adjacence fait 811 + 2 * 900 et se resultat * 4 qui donne environ 10 Ko donc beacoup moins.)

### Vérification du code :

```java
CityMap.GraphPortrait portrait = map.graphPortrait();
        System.out.printf("[Intersections] degré moyen : %.2f, plus connectée : %d (degré %d), culs-de-sac : %d%n",
                portrait.averageDegree(), portrait.mostConnectedId(), portrait.maxDegree(), portrait.deadEndCount());
```

## Question 6

Nom du membre : Rodriguez Arevalo Diego Alberto
Code :
Dans simulation.properties :

### Code : 
  
#### Dans simulation.properties : 

    # nearest ou First in, first out
    fleet.uberDispatch = nearest

#### Dans Uber.java :

Dans Uber.java :
    
    if (customer == null) {
    claimRequest();
    }
    
    private void claimRequest(){
    switch (requests.dispatch()){
    case NEAREST -> claimNearestRequest();
    case FIFO    -> claimOldestRequest();
    }
    }
    
    private void claimOldestRequest(){
    for (Customer c : requests.deque()) {
    if (c.tryClaim()) {
    assign(c);
    return;
    }
    }
    }

Dans UberRequests.java :
    
    private final Settings.UberDispatch dispatch;
    private Deque<Customer> deque = new ArrayDeque<>();
    
    public UberRequests(){
    this(Settings.UberDispatch.NEAREST);
    }
    
    public UberRequests(Settings.UberDispatch dispatch){
    this.dispatch = dispatch;
    }
    
    List<Customer> sorted = new ArrayList<>(requests);
    sorted.sort(Comparator.comparingLong(Customer::waitingSince));
    Deque<Customer> fifo = new ArrayDeque<>(sorted.size());
    for (Customer c : sorted){
    fifo.addLast(c);
    }
    deque = fifo;
    
    
    public Deque<Customer> deque(){
    return deque;
    }
    
    public Settings.UberDispatch dispatch(){
    return dispatch;
    }

Dans Settings.java :

    public enum UberDispatch {
    NEAREST, FIFO
    }
    public record Fleet(int busesPerLine, int busCapacity, int ubers, UberDispatch uberDispatch) {
    }

### Explication

Pour la question 6, j'ai du implémenté une nouvelle valeur par défaut dans les propriétés de la simulation qui était "fleet.uberDispatch = nearest". Cette valeur peut être changée entre nearest pour les que les Ubers cherche les clients les plus proches, ou sinon les avec FIFO pour les clients les plus qui les premiers dans la file d'attente. Le code pour le nearest ou FIFO peut être vue dans l'Uber.java. Dans UberRequest.java, la partie ajouter pour trier les clients qui durent le plus de temps sans se faire prendre par un Uber et il les met en priorité si la valeur dans "fleet.uberDispatch" égale à FIFO. Après 10 heures dans la simulation "flotte-uber", l'attente moyenne était de 31,1 minutes et l'attente la plus longue était de 199 minutes. Avec une autre simulation créer "flotte-uber-fifo.properties", démontre une simulation sans autobus et les temps d'attente monte drastiquement.

  
### Vérification

dans UberRequestsTest.java

## Question 7

Nom du membre : Jose Luis Branco

Code :

Dans trip/TripPlanner :

```java
/** Clé du cache : un arrêt de départ et un arrêt d'arrivée. */
private record StopPair(int origin, int destination) {
}

/** Itinéraires déjà calculés. Le réseau est immuable, donc un résultat mémorisé ne devient jamais périmé. */
private final Map<StopPair, List<BusRide>> cache = new HashMap<>();

// FAIT Q7 (★★) : mémoriser les itinéraires déjà calculés (cache HashMap)
public List<BusRide> planByBus(int origin, int destination) {
    if (origin == destination || !map.isStop(origin) || !map.isStop(destination)) {
        return List.of();
    }
    return cache.computeIfAbsent(new StopPair(origin, destination), key -> computeByBus(origin, destination));
}

/** Lance Dijkstra. Appelée seulement quand le trajet n'est pas encore dans le cache. */
private List<BusRide> computeByBus(int origin, int destination) {
    return ShortestPath.find(graph.boardingsAt(origin), b -> b.stop() == destination, graph::steps)
            .map(path -> List.copyOf(toRides(path.nodes())))
            .orElse(List.of());
}
```

Réponse (Pour la question 7, j'ai ajouté un cache dans TripPlanner : une Map<StopPair, List<BusRide>> (un HashMap), où StopPair est un record (origin, destination). Un record a déjà un bon equals et hashCode, contrairement à un int[] dont l'equals compare les adresses. Dans planByBus, computeIfAbsent renvoie le trajet mémorisé s'il existe, sinon il lance Dijkstra une seule fois, mémorise le résultat et le renvoie. La liste est copiée avec List.copyOf, donc elle reste immuable et plusieurs clients peuvent la partager.

Il y a au maximum 51 × 51 = 2 601 paires, soit quelques centaines de Ko. Un accès au cache coûte O(1) en moyenne ; un échec coûte un Dijkstra, soit O((V + E) log V). Le cache n'a pas besoin d'être thread-safe : planByBus n'est appelée que par CustomerSpawner.nextTrips(), sur le thread du moteur, dans la phase de bilan. Gain sur 10 000 appels

Vérification du code avec :

Dans TripPlannerTest.java, et les tests existants de TripPlannerTest restent verts :

```java
@Test
void secondCallForTheSameStopsReturnsTheCachedImmutableTrip() {
    TripPlanner planner = new TripPlanner(TestMaps.cross(), 5);

    List<BusRide> first = planner.planByBus(0, 6);   // ligne 5 puis ligne 7, correspondance à l'arrêt 2
    List<BusRide> second = planner.planByBus(0, 6);

    assertFalse(first.isEmpty());
    assertEquals(first, second);
    assertSame(first, second);   // même objet : Dijkstra n'est pas relancé
    assertThrows(UnsupportedOperationException.class, () -> second.add(new BusRide(5, 0, 2)));
}

@Test
void samePairIsNeverCachedAsATrip() {
    TripPlanner planner = new TripPlanner(TestMaps.cross(), 5);
    assertTrue(planner.planByBus(2, 2).isEmpty());   // cas limite : même arrêt
}
```

## Question 8

Nom du membre : Alessandro D'auria

Dans le code : 

### Dans engine/Simulation

```java
import java.util.Comparator;
import java.util.PriorityQueue;

    private record WaitingDeadLine(Customer customer, long deadlineTick) {}
    private final PriorityQueue<WaitingDeadLine> waitingQueue = 
        new PriorityQueue<>(Comparator.comparingLong(WaitingDeadLine::deadlineTick));
    private final long patienceTicks;

this.patienceTicks = settings.customers().patienceMinutes() * 60 * this.ticksPerSecond;

        while (!waitingQueue.isEmpty() && waitingQueue.peek().deadlineTick() <= tick) {
            WaitingDeadLine deadlineEntry = waitingQueue.poll();
            Customer candidateCustomer = deadlineEntry.customer();
            if (candidateCustomer.tryGiveUp()) {
                customers.remove(candidateCustomer);
                metrics.recordAbandon();
            }
        }
```

### Dans agent/Customer


```java
GAVE_UP

    public boolean tryGiveUp() {
        return state.compareAndSet(State.WAITING, State.GAVE_UP);
    }
```

#### Dans metrics/Metrics 

```java
private final LongAdder abandoned = new LongAdder();

    public void recordAbandon() {
        abandoned.increment();
    }

    public long abandoned() {
        return abandoned.sum();
    }
```


#### Dans ui/StudentPanel

```java
long abandonedCount = snapshot.stats().abandoned();
lines.add("Abandons : " + abandonedCount + (abandonedCount > 1 ? "clients" : "client"));
```

#### Dans settings

```java
int patienceMinutes
(int) keys.integer("customers.patienceMinutes", 10, 600)),
```

#### Dans Snapshot
```java
 long abandoned
```

- Réponse 

(Avec le PriorityQueue tu regarde seulement la tête avec peek et pour les clients expirer on utilise poll. On a la complexité de O(1) pour peek et O(log n) pour poll. Par rapport au parcours de tous les clients on a une complexite de 0(n) qui prends plus de temps que log n en parcourant tout dependant de la taille. Le client se fait laisser dans la file et lorsque son écheace arrive s'il était déja monté il ne doit pas et ne peut pas abandonner puisque on la déja pris. On l'ignore.)


### Vérification du code :

```java
@Test
    void customerGiveUpWhenPatienceExpiresAndBoardedDoesNot() {
        Settings customSettings = new Settings(
            SETTINGS.seed(),
            SETTINGS.city(),
            new Settings.Fleet(
                    SETTINGS.fleet().busesPerLine(),
                    2,
                    0,
                    SETTINGS.fleet().uberDispatch()),
            new Settings.Customers(
                SETTINGS.customers().perMinute(),
                SETTINGS.customers().spawnEveryTicks(),
                SETTINGS.customers().rushHourFactor(),
                SETTINGS.customers().terminusShare(),
                SETTINGS.customers().offNetworkShare(),
                SETTINGS.customers().transferMinutes(),
                10),
            SETTINGS.fares(),
            SETTINGS.ticksPerSecond()  
        );

        Simulation simulation = new Simulation(map, customSettings);
        simulation.spawner().setRushHour(true);

        for (int i = 0; i < 2_000; i++) {
            simulation.tick();
        }

        Snapshot.Stats stats = simulation.snapshot().stats();
        assertTrue(stats.abandoned() > 0, "Clients devrait abandonner si busCapacity=2 et patienceMinutes=15");
        assertTrue(stats.delivered() > 0, "Customers who boarded before the deadline should be delivered");
        assertEquals(stats.spawned(), stats.waiting() + stats.inTransit() + stats.delivered() + stats.abandoned());
    }
}
```

## Question 9 

Nom du membre : Jose Luis Branco

Code :

Dans map/CityReport (nouvelle classe) :

```java
private static final String STOPS_PER_LINE = """
        SELECT bln.line, COUNT(*) AS stops
        FROM bus_line_nodes bln JOIN nodes n ON n.id = bln.node
        WHERE n.type = 'INTERSECTION'
        GROUP BY bln.line
        ORDER BY stops DESC, bln.line ASC""";

private static final String LONGEST_LINE = """
        SELECT line, COUNT(*) AS nodes
        FROM bus_line_nodes
        GROUP BY line
        ORDER BY nodes DESC, line ASC
        LIMIT 1""";

public record LineStops(int line, int stops) { }
public record LineLength(int line, int nodes) { }

public static List<LineStops> stopsPerLine(Path dbFile) {
    List<LineStops> result = new ArrayList<>();
    try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbFile);
         Statement st = conn.createStatement();
         ResultSet rs = st.executeQuery(STOPS_PER_LINE)) {
        while (rs.next()) {
            result.add(new LineStops(rs.getInt("line"), rs.getInt("stops")));
        }
    } catch (SQLException e) {
        throw new IllegalStateException("Cannot read line statistics from " + dbFile, e);
    }
    return result;
}
```

Dans Main.java, après la ligne `[Carte]` :

```java
// FAIT Q9 (★★) : statistiques des lignes calculées en SQL sur transit.db
CityReport.stopsPerLine(DB_FILE).forEach(l ->
        System.out.printf("[Lignes] ligne %d : %d arrêts%n", l.line(), l.stops()));
CityReport.longestLine(DB_FILE).ifPresent(l ->
        System.out.printf("[Lignes] la plus longue : ligne %d (%d nœuds)%n", l.line(), l.nodes()));
```

Réponse (Pour la question 9, j'ai créé la classe CityReport dans le paquetage map. Elle exécute deux requêtes SQL une seule fois, au démarrage, après MapStore.loadOrGenerate : la première donne le nombre d'arrêts de chaque ligne, la seconde donne la ligne la plus longue en nombre de nœuds. Chaque ligne du ResultSet devient un petit record Java (LineStops, LineLength) affiché dans la console, et la connexion, la requête et le ResultSet sont dans un try-with-resources.

La jointure est nécessaire parce que bus_line_nodes ne contient que des identifiants de nœuds : savoir si un nœud est un arrêt (INTERSECTION) ou un point de route (ROAD_POINT) n'est écrit que dans nodes.type. Sans la jointure, on compterait aussi les points de route (la ligne 5 de TestMaps.cross() afficherait 4 au lieu de 3). Le GROUP BY fait un groupe par ligne de bus et COUNT(*) compte les lignes de chaque groupe. Dans la seconde requête, j'ai ajouté line ASC pour départager les égalités, car sur TestMaps.cross() les deux lignes ont 4 nœuds.

Le SQL est préférable à Java ici : la base fait le comptage, le tri et le LIMIT près des données, et Java ne reçoit que quelques lignes au lieu de relire toute la table. C'est un parcours de la table, donc O(N), plus un tri d'au plus 20 lignes.)

Vérification du code avec :

Le nombre de lignes affichées dans la console est égal au nombre de lignes de bus de la carte. Dans CityReportTest.java (paquetage map, base temporaire @TempDir) :

```java
@Test
void crossLinesHaveThreeAndFourStops(@TempDir Path dir) throws Exception {
    Path db = dir.resolve("transit.db");
    saveMap(db, TestMaps.cross());

    Map<Integer, Integer> stops = new HashMap<>();
    CityReport.stopsPerLine(db).forEach(l -> stops.put(l.line(), l.stops()));

    assertEquals(Map.of(5, 3, 7, 4), stops);
}
```

## Question 10

Nom : Rodriguez Arevalo Diego Alberto

### Code

#### Dans ServiceArea

        
public record ServiceArea(int center, int minutes, Set<Integer> intersections) {

    /**
     * La zone desservie autour de l'arrêt le plus desservi : les intersections à {@code minutes}
     * tronçons ou moins (un tronçon = une minute simulée), trouvées par un parcours en largeur (BFS).
     *
     * @param center        l'arrêt desservi par le plus de lignes
     * @param minutes       le rayon de la zone, en tronçons
     * @param intersections les intersections de la zone, le centre inclus
     */

    private static final int UNREACHED = -1;
    public static final int DEFAULT_MINUTES = 10;


    public static int[] distancesFrom(CityMap map, int start){
        int[] distance = new int[map.nodeCount()];
        Arrays.fill(distance, UNREACHED);

        Deque<Integer> deque = new ArrayDeque<>();

        distance[start] = 0;
        deque.addLast(start);

        while(!deque.isEmpty()){
            int node = deque.pollFirst();
            for(int next : map.neighbors(node)) {
                if(distance[next] == UNREACHED) {
                    distance[next] = distance[node] + 1;
                    deque.addLast(next);
                }
            }
        }

        return distance;
    }

    private static int busiestStop(CityMap map){
        int best = -1;
        for(int id : map.intersectionIds()) {
            if(map.isStop(id) && (best == -1 || map.linesAt(id).size() > map.linesAt(best).size())) {
            best = id;
            }

        }
        return best;
    }


    public static ServiceArea around(CityMap map, int minutes) {
        int center = busiestStop(map);
        int[] distances = distancesFrom(map, center);
        Set<Integer> reached = new TreeSet<>();
        for (int id : map.intersectionIds()) {
            if (distances[id] != UNREACHED && distances[id] <= minutes) {
                reached.add(id);
            }
        }
        return new ServiceArea(center, minutes, Set.copyOf(reached));
    }

}

#### Simulation

    private final ServiceArea serviceArea;
    public Simulation(CityMap map, Settings settings) {
        ...
        this.serviceArea = ServiceArea.around(map, ServiceArea.DEFAULT_MINUTES);
        ...
    }
        public ServiceArea serviceArea() { return serviceArea;}

#### StudentPanel

    private final ServiceArea serviceArea;
    StudentPanel(ServiceArea serviceArea) {
        this.serviceArea = serviceArea;
        ...
    }

    int count = serviceArea.intersections().size();
        lines.add("Zone de " + serviceArea.minutes() + " min autour de l'arrêt " + serviceArea.center()
                + " : " + count + (count > 1 ? " intersections" : " intersection"));

#### Palette
        static final Color SERVICE_AREA = new Color(0, 200, 255, 90);

#### Dashboard

        private static final int WIDTH = 300, HEIGHT = 1500;
        private final StudentPanel student;

        this.student = new StudentPanel(simulation.serviceArea());

#### MapRenderer

    private final Set<Integer> serviceArea;
 
    MapRenderer(CityMap map, Map<Integer, Color> lineColors) {
        ...
        this.serviceArea = ServiceArea.around(map, ServiceArea.DEFAULT_MINUTES).intersections();
    }
     private void drawStops(Graphics2D g) {
            ...
            if (serviceArea.contains(id)) {
                fillCircle(g, n, 14, Palette.SERVICE_AREA);   // halo sous l'arrêt
            }
            ...
    }


### Explication
Pour faire la question 10, j'ai créé une nouvelle class qui contient des méthodes. La méthode busiestStop qui choisie le point de départ, la méthode distancesFrom qui mesure la distance du départ vers les autres arrêts et la méthode around qui utilise les autres méthodes et elle retourne le résultat. Dans Simultaion.java, on initialise les valeurs pour qu'on puisse les afficher dans la simulation et sur le StudentPanel. Les autres class servent à rendre plus visible les arrêts que la class ServiceArea retourne. La fille nous donne les nœuds dans l'ordre de distance parce qu'on utilise un dequeu en forme de first in, first out. La complexité algorithmique est de O(n + e) parce que chaque nœud entre 2 fois dans une fille et sort une fois.


### Vérification

Dans la classe ServiceAreaTest


## Question 11

nom : Rodriguez Arevalo Diego Alberto

### Code

#### Dans Event.java

    public record Event(long tick, String text) {}

#### Dans EventLog.java

    static final int TENLEFT = 10;
    
    private final Queue<Event> pending = new ConcurrentLinkedQueue<>();
    private final Deque<Event> recent = new ArrayDeque<>();
    
    public void publish(Event event) {
        pending.offer(event);
    }
    
    public int drain() {
        int drained = 0;
        Event event;
        while ((event = pending.poll()) != null) {
            recent.addFirst(event);
            if (recent.size() > TENLEFT) {
                recent.removeLast();
            }
            drained++;
        }
        return drained;
    }
    
    // Liste immuable
    public List<Event> recent() {
        return List.copyOf(recent);
    }


#### Dans Simulation.java

    private final EventLog eventLog = new EventLog();

    eventLog.drain();
    
    customers.removeIf(c -> c.state() == Customer.State.ARRIVED);
    for (List<Ride> trip : spawner.nextTrips()) {
        customers.add(new Customer(nextCustomerId++, trip, tick, busStops, metrics, fares, eventLog));
        metrics.recordSpawn();
    }


    snapshot = Snapshot.capture(tick, buses, ubers, customers, metrics, eventLog.recent(), tickPeriodNanos());


#### Dans Snapshot.java


    public record Snapshot(long tick, List<VehicleView> vehicles, List<CustomerView> waiting,
                           Map<Integer, Integer> waitingInLine, List<Event> events, Stats stats,
                           long publishedAtNanos, long tickPeriodNanos) {

    public Snapshot {

        events = List.copyOf(events);
    }

    static Snapshot capture(long tick, List<Bus> buses, List<Uber> ubers, List<Customer> customers,
                            Metrics metrics, List<Event> events, long 

        return new Snapshot(tick, vehicles, waiting, waitingInLine, events, stats,
                System.nanoTime(), tickPeriodNanos);
        }
    }


#### Dans Customer.java


    private final EventLog events;

    // Ce constructeur évite que les tests existants ne cassent après la Q11
    public Customer(int id, List<? extends Ride> trip, long spawnTick, BusStops stops, Metrics metrics, Fares fares) {
        this(id, trip, spawnTick, stops, metrics, fares, new EventLog());
    }
    
    public Customer(int id, List<? extends Ride> trip, long spawnTick, BusStops stops, Metrics metrics,
                    Fares fares, EventLog events) {

        this.events = events;
    }
    
    private void publish(long tick, String action) {
        events.publish(new Event(tick, "client " + id + " " + action));
    }

    publish(currentTick, "monte dans le " + candidate.id());

    publish(currentTick, "monte dans un Uber");


    private void finishRide(long currentTick) {
        if (rideIndex == trip.size() - 1) {
            setState(State.ARRIVED);
            metrics.recordDelivery(currentTick - spawnTick, paidCents);
            publish(currentTick, "arrive à destination");
        } else {
            rideIndex++;
            waitingSince = currentTick;
            setState(State.WAITING);
            metrics.recordTransfer();
            publish(currentTick, "change de ligne à l'arrêt " + currentRide().from());
        }
    }


#### Dans StudentPanel.java

    if (!snapshot.events().isEmpty()) {
        lines.add("Derniers événements :");
        snapshot.events().forEach(e -> lines.add(e.text()));
    }


### Explication

Dans le code pour la question 11, on devait commencer par créer un record Event pour stocker tous les nouveaux événements que les Customers aller faire. Ensuite, il fallait faire un EventLog pour pouvoir mettre nos Events dans une liste et chaque fois qu'un nouveau events entre dans la liste le 11e événement serait enlever de la queue. Pour pouvoir que la queue puisse enlever le dernier Event, il fallait, dans le Simulation.java, faire drain le eventlog et rajouter au Customers la capacité de faire des events. Il fallait aussi rajouter les event au snapshot pour qu'ensuite les Customers puissent finalement publier leurs événements sur la queue et sur l'ui du projet. Pendant mon test sur le programme après avoir changer le ConcurrentLinkedQueue par une ArrayList, rien ne s'affichiez de mauvais en particulier. Cependant, dans la class test EventLogTest.java, une exception NullPointerException apparait quand on remplace le ConcurrentLinkedQueue avec un ArrayList. Dans le cas où em change à ArrayList, le test va échouer en raison que les Threads ont perdu quelques événements.

#### Vérification

Dans la class test : EventLogTest.java ou en roulant le programme.


## Question 12 

- nom du membre : Alessandro D'auria

### Dans Simulation.java

```java
private final Dispatcher dispatcher;
this.dispatcher = new Dispatcher(map);
dispatcher.dispatch(ubers, customers);
```

### Dans Dispatcher.java

```java
package com.transit.engine;

import com.transit.agent.Customer;
import com.transit.agent.Uber;
import com.transit.model.CityMap;
import com.transit.model.Node;
import com.transit.trip.UberRide;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;

public final class Dispatcher {
    
    private static final int K_NEAREST = 10;

    private record Pairing(Uber uber, Customer customer, double distance) {}

    private final CityMap map;

    public Dispatcher(CityMap map) {
        this.map = map;
    }

    public void dispatch(List<Uber> ubers, List<Customer> customers) {
        List<Customer> waitingCustomers = customers.stream()
        .filter(customer -> customer.state() == Customer.State.WAITING && customer.currentRide() instanceof UberRide)
        .toList();

        if (waitingCustomers.isEmpty()) {
            return;
        }

        PriorityQueue<Pairing> queue = new PriorityQueue<>(Comparator.comparingDouble(Pairing::distance));

        for (Uber uber : ubers) {
            if (!uber.isFree()) {
                continue;
            }
            Node uberNode = map.node(uber.targetNode());
            waitingCustomers.stream()
                .map(customer -> new Pairing(uber, customer, uberNode.distanceTo(map.node(customer.currentRide().from()))))
                .sorted(Comparator.comparingDouble(Pairing::distance))
                .limit(K_NEAREST)
                .forEach(queue::offer);
        }

        Set<Uber> assignedUbers = new HashSet<>();
        Set<Customer> assignedCustomers = new HashSet<>();

        while (!queue.isEmpty()) {
            Pairing pairing = queue.poll();
            if (assignedUbers.contains(pairing.uber()) || assignedCustomers.contains(pairing.customer())) {
                continue;
            }
            if (pairing.customer().tryClaim()) {
                assignedUbers.add(pairing.uber());
                assignedCustomers.add(pairing.customer());
                pairing.uber().assign(pairing.customer());
            }
        }
    }

}
```

### Dans Uber.java

```java

    Supprimation de :

    if (customer == null) {
        claimRequest();
    }

    public int targetNode() {
        return movement.targetNode();
    }

    private void assign(Customer c) -> **public** void assign(Customer c)
```

- Réponse (le goulot locale comparément a le goulot d'étranglement fait en sorte que les ubers prennent le client qui est plus efficace a faire et prends en conte de l'autre uber pour ne pas le forcer a aller au bout. Si le premier Uber prends le client 1 qui est a 1 minute et l'autre est a 10 minute de l'autre Uber on finira avec une attente de 11 minute pour client 2 par contre si le premier uber prends une approche plus efficace et pon prends le plus proche pour les deux dont par exemple 1 et 3. La complexité d'ordre O(n) qui depends du nombre de uber. Non, deux Ubers ne peuvent pas viser le meme client et le tryclaim a cause du dispatcher centrale pour les ubers qui est plus sophistiquer et efficace par rapport au temps linéaire.)

### Vérification du code dans DispatcherTest.java :

```java
package com.transit.engine;

import com.transit.agent.BusStops;
import com.transit.agent.Customer;
import com.transit.agent.Uber;
import com.transit.agent.UberRequests;
import com.transit.metrics.Metrics;
import com.transit.model.CityMap;
import com.transit.model.Edge;
import com.transit.model.Node;
import com.transit.settings.Settings;
import com.transit.trip.Fares;
import com.transit.trip.UberRide;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DispatcherTest {


    @Test
    void greedyGlobalPairingBeatsIndividualNearestChoice() {
        List<Node> nodes = List.of(
            new Node(0, 0, 0, Node.Type.INTERSECTION),
            new Node(1, 12, 0, Node.Type.INTERSECTION),
            new Node(2, 22, 0, Node.Type.INTERSECTION),
            new Node(3, 25, 0, Node.Type.INTERSECTION)
        );
        List<Edge> edges = List.of(
            new Edge(0, 1),
            new Edge(1, 2),
            new Edge(2, 3)
        );
        CityMap map = new CityMap(100, 100, nodes, edges, List.of());

        Settings settings = Settings.defaults();
        BusStops stops = new BusStops();
        Metrics metrics = new Metrics();
        Fares fares = Fares.of(settings.fares());
        UberRequests requests = new UberRequests(settings.fleet().uberDispatch());

        Customer customer1 = new Customer(1, List.of(new UberRide(0, 1)), 0L, stops, metrics, fares);
        Customer customer2 = new Customer(2, List.of(new UberRide(2, 3)), 0L, stops, metrics, fares);

        Uber uber1 = new Uber("Uber-1", map, 1, new Random(1), requests);
        Uber uber2 = new Uber("Uber-2", map, 3, new Random(2), requests);

        double individualTotal = nodes.get(1).distanceTo(nodes.get(2)) + nodes.get(3).distanceTo(nodes.get(0));

        Dispatcher dispatcher = new Dispatcher(map);
        dispatcher.dispatch(List.of(uber1, uber2), List.of(customer1, customer2));

        assertFalse(uber1.isFree());
        assertFalse(uber2.isFree());
        assertEquals(Customer.State.ASSIGNED, customer1.state());
        assertEquals(Customer.State.ASSIGNED, customer2.state());

        int pickupNodeUber1 = -1;
        int pickupNodeUber2 = -1;
        for (long tick = 1; tick <= 200 && (pickupNodeUber1 == -1 || pickupNodeUber2 == -1); tick++) {
            uber1.update(tick);
            uber2.update(tick);

            if (pickupNodeUber1 == -1 && customer1.state() == Customer.State.IN_TRANSIT) {
                pickupNodeUber1 = uber1.currentNode();
            }

            if (pickupNodeUber2 == -1 && customer2.state() == Customer.State.IN_TRANSIT) {
                pickupNodeUber2 = uber2.currentNode();
            }
        }

        assertEquals(0, pickupNodeUber1, "Uber 1 doit prendre Client 1");
        assertEquals(2, pickupNodeUber2, "Uber 2 doit prendre Client 2");

        double greedyTotal = nodes.get(1).distanceTo(nodes.get(0)) + nodes.get(3).distanceTo(nodes.get(2));
        assertEquals(35.0, individualTotal, 1e-6);
        assertEquals(15.0, greedyTotal, 1e-6);
        assertTrue(greedyTotal < individualTotal);
    }
}
```



## Question 13

Nom du membre : Jose Luis Branco

Code :

Dans simulation.properties :

```properties
# Nombre de threads des phases parallèles (Uber et clients).   [1 .. 32]
engine.workerThreads = 4
```

Dans settings/Settings :

```java
public record Settings(long seed, City city, Fleet fleet, Customers customers, Fares fares,
                       int ticksPerSecond, int workerThreads) { ... }

// dans from(...)
(int) keys.integer("engine.workerThreads", 1, 32));
```

Dans engine/Simulation :

```java
private final int workerThreads;
private final ExecutorService workers;

// dans le constructeur
this.workerThreads = settings.workerThreads();
this.workers = Executors.newFixedThreadPool(workerThreads, task -> {
    Thread thread = new Thread(task, "simulation-worker");
    thread.setDaemon(true);
    return thread;
});

// dans tick()
runInParallel(ubers, u -> u.update(tick));
runInParallel(customers, c -> c.getOffIfArrived(tick));
runInParallel(customers, c -> c.boardIfPossible(tick));

private <T> void runInParallel(List<T> items, Consumer<T> action) {
    int size = items.size();
    int sliceSize = (size + workerThreads - 1) / workerThreads;   // arrondi vers le haut
    List<Callable<Void>> tasks = new ArrayList<>();
    for (int from = 0; from < size; from += sliceSize) {
        List<T> slice = items.subList(from, Math.min(from + sliceSize, size));
        tasks.add(() -> {
            slice.forEach(action);
            return null;
        });
    }
    try {
        for (Future<Void> done : workers.invokeAll(tasks)) {
            done.get();   // relance ici toute exception levée dans une tâche
        }
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
    } catch (ExecutionException e) {
        throw new IllegalStateException("Phase parallèle en échec", e.getCause());
    }
}

// dans run() : try { ...boucle... } finally { workers.shutdown(); }
```

Réponse (Pour la question 13, je ai remplacé les parallelStream() des phases des Uber et des clients par un ExecutorService de taille fixe, créé une seule fois dans le constructeur de Simulation. À chaque tick, runInParallel découpe la liste en au plus N tranches à peu près égales (subList), fait de chaque tranche un Callable et les soumet avec invokeAll, qui ne rend la main qu'une fois toutes les tâches terminées. Le nombre de threads N vient de la nouvelle clé engine.workerThreads (1 à 32, validée par Keys). Les threads sont des démons et le pool est fermé dans le finally de run().

La fin de invokeAll garantit que le thread du moteur voit les écritures faites par les autres threads : tout ce qu'une tâche a écrit se produit avant (happens-before) le retour de invokeAll, donc la phase suivante, par exemple les montées après les descentes, lit des valeurs à jour. Découper la liste est sûr, car personne ne ajoute ni ne retire de client ou d'Uber pendant une phase parallèle : cela se fait seulement dans la phase de bilan, sur le thread du moteur. Les races restent protégées par Bus.tryBoard(), Customer.tryClaim() et les LongAdder.

Le rythme monte jusqu'au nombre de cœurs, puis ne s'améliore plus : les phases des bus et du bilan restent séquentielles (loi d'Amdahl), et découper les listes et attendre les tâches a un coût.)

Vérification du code avec :

Dans SimulationTest.java, et les tests existants restent verts :

```java
@Test
void busesNeverOverfillWhateverTheNumberOfWorkerThreads(@TempDir Path dir) throws Exception {
    for (int threads : List.of(1, 8)) {
        Path scenario = dir.resolve("workers-" + threads + ".properties");
        Files.writeString(scenario, "engine.workerThreads = " + threads + "\n");
        Simulation simulation = new Simulation(map, Settings.load(scenario));
        simulation.spawner().setRushHour(true);
        for (int i = 0; i < 2_000; i++) {
            simulation.tick();
            for (VehicleView v : simulation.snapshot().vehicles()) {
                assertTrue(v.passengers() <= v.capacity(), threads + " threads: " + v.id() + " overfilled");
            }
        }
        assertTrue(simulation.snapshot().stats().delivered() > 0, threads + " threads: nobody delivered");
    }
}
```



## Question 14

Nom du membre de l'équipe : Alessandro D'auria

Dans le code

### Dans Roads.java

```java
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;

public static List<Integer> bfsRoute(CityMap map, int from, int to) {
        if (from == to) {
            return List.of(from);
        }

        int nbNodes = map.nodeCount();
        int[] parent = new int[nbNodes];
        Arrays.fill(parent, -1);

        final int START_MARKER = -2;
        parent[from] = START_MARKER;

        Deque<Integer> queue = new ArrayDeque<>();
        queue.addLast(from);

        boolean found = false;
        while (!queue.isEmpty() && !found) {
            int current = queue.removeFirst();
            for (int next : map.neighbors(current)) {
                if (parent[next] == -1) {
                    parent[next] = current;
                    if (next == to) {
                        found = true;
                        break;
                    }
                    queue.addLast(next);
                }
            }
        }

        List<Integer> route = new ArrayList<>();
        if (!found) {
            return route;
        }

        for (int node = to; node != START_MARKER; node = parent[node]) {
            route.add(node);
        }
        Collections.reverse(route);
        return route;
    }

return bfsRoute(map, from, to);
```

### Réponse
- Réponse (Le BFS trouve un plus petit chemin seulement quand toutes les arets ont le meme cout car, le BFS explore le graph par couche successive gracce à un FIFO. Lorsqu'ils ont le meme coût la distance est proportionelle aû total. Donc le premier chemin trouver est celui qui a le coût total minimale du graph. Lorsqu'ils ont un coût différents parmi les autres arêts un chemin avec mois arêts peut couter plus donc le BFS peut envoyer un chemin qui n'est pas le plus petit. Par exemple, 0 -> 2 = cout 10 dont un aret et 0 -> 1 de cout 1 et 1 -> 2 dont un autre cout 1 (total 2) et puisque c'est une étape elle choisera la premier dont un cout tandis que le deuxieme est un total 2.
La complexité du BFS est linéaire donc O(n) et celle du dijkstra est n log n et théoriquement linéaire > linéarithmique)

### Vérification du code dans RoadsTest.java avec

```java
package com.transit.trip;

import com.transit.graph.ShortestPath;
import com.transit.graph.ShortestPath.Step;
import com.transit.model.CityMap;
import com.transit.model.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoadsTest {

    private static List<Step<Integer>> steps(CityMap map, int node) {
        List<Step<Integer>> neighborSteps = new ArrayList<>();
        for (int nextNode : map.neighbors(node)) {
            neighborSteps.add(new Step<>(nextNode, 1.0));
        }
        return neighborSteps;
    }

    private static List<Integer> dijkstraReferenceRoute(CityMap map, int fromNode, int toNode) {
        return ShortestPath.find(
            List.of(fromNode),
            currentNode -> currentNode == toNode,
            currentNode -> steps(map, currentNode)
        ).map(ShortestPath.Path::nodes).orElse(List.of());
    }

    @Test
    void streetRouteFromFourToZeroMatchesExpectedPath() {
        CityMap streetMap = TestMaps.street();

        List<Integer> actualRoute = Roads.bfsRoute(streetMap, 4, 0);

        assertEquals(List.of(4,2,1,0), actualRoute);
    }

    @Test
    void bfsRouteMatchessDijkstraLengthOnHundredRandomDefaultCityTrips() {
        CityMap defaultMap = TestMaps.defaultCity();
        int nodeCount = defaultMap.nodeCount();
        Random random = new Random (42L);

        for (int tripIndex = 0; tripIndex < 100; tripIndex++) {
            int fromNode = random.nextInt(nodeCount);
            int toNode = random.nextInt(nodeCount);

            List<Integer> bfsPath = Roads.bfsRoute(defaultMap, fromNode, toNode);
            List<Integer> dijkstraPath = dijkstraReferenceRoute(defaultMap, fromNode, toNode);

            assertTrue(!bfsPath.isEmpty(), "Le chemin BFS ne doit pas être vide pour un graph connecter");
            assertEquals(
                dijkstraPath.size(),
                bfsPath.size(),
                "Mismatch pour le trip" + fromNode + " -> " + toNode
            );
        }
    }
}
```

## Question 15

Nom du membre : Jose Luis Branco

Code :

Dans simulation.properties :

```properties
# Disposition des routes : "organique" (intersections au hasard) ou "damier" (grille de rues droites).
# Changer cette clé régénère la carte.
city.roadLayout = organique
```

Dans settings/Settings :

```java
public enum RoadLayoutMode { ORGANIQUE, DAMIER }

public record City(int width, int height, double intersectionSpacing, int busLines, RoadLayoutMode roadLayout) { }

// dans from(...) : roadLayout(p) lit city.roadLayout et refuse une valeur inconnue en nommant la clé
```

Dans map/RoadLayout :

```java
static final double GRID_JITTER_SHARE = 0.15;
static final double GRID_REMOVAL_SHARE = 0.1;

// FAIT Q15 (★★★) : second mode de génération : une ville en damier (tableau 2D)
static RoadLayout generate(Settings.City city, Random rng) {
    return switch (city.roadLayout()) {
        case ORGANIQUE -> organic(city, rng);
        case DAMIER -> grid(city, rng);
    };
}

static RoadLayout grid(Settings.City city, Random rng) {
    double spacing = city.intersectionSpacing();
    int columns = (int) ((city.width() - 2 * MARGIN) / spacing) + 1;
    int rows = (int) ((city.height() - 2 * MARGIN) / spacing) + 1;

    int[][] index = new int[rows][columns];   // (rangée, colonne) -> indice de l'intersection
    List<Point> intersections = new ArrayList<>();
    for (int r = 0; r < rows; r++) {
        for (int c = 0; c < columns; c++) {
            double x = MARGIN + c * spacing + jitter(rng, spacing);
            double y = MARGIN + r * spacing + jitter(rng, spacing);
            index[r][c] = intersections.size();
            intersections.add(new Point(clamp(x, MARGIN, city.width() - MARGIN),
                    clamp(y, MARGIN, city.height() - MARGIN)));
        }
    }

    List<Edge> roads = new ArrayList<>();
    for (int r = 0; r < rows; r++) {
        for (int c = 0; c < columns; c++) {
            if (c + 1 < columns) roads.add(new Edge(index[r][c], index[r][c + 1]));   // voisine de droite
            if (r + 1 < rows)    roads.add(new Edge(index[r][c], index[r + 1][c]));   // voisine du dessous
        }
    }
    removeSomeRoads(roads, intersections.size(), rng);   // seulement si la ville reste d'un seul morceau
    return new RoadLayout(intersections, roads);
}
```

Aussi : scenarios/damier.properties (`city.roadLayout = damier`), `"damier"` ajouté à Scenarios.BUNDLED, et MapGeneratorTest joué pour les deux modes.

Réponse (Pour la question 15, j'ai ajouté la clé city.roadLayout (organique ou damier, organique par défaut) dans simulation.properties et dans Settings.City. RoadLayout.generate choisit le mode avec un switch ; MapGenerator, BusLinePlanner et la subdivision en tronçons n'ont pas changé. Comme roadLayout est dans le record City, l'empreinte de MapStore en tient compte et changer de mode régénère la carte. La méthode grid place les intersections sur une grille de colonnes × rangées, à l'intervalle city.intersectionSpacing(), dans la zone utile (MARGIN de chaque côté). Chaque indice est gardé dans un tableau 2D int[rangée][colonne]. Chaque intersection est décalée au hasard d'au plus GRID_JITTER_SHARE (15 %) de l'intervalle sur chaque axe : deux voisines restent à au moins 70 % de l'intervalle, donc deux routes ne se croisent jamais. Ensuite chaque intersection est reliée à sa voisine de droite et à celle du dessous. En bonus, removeSomeRoads retire environ 10 % des routes, mais seulement si un parcours en largeur atteint encore toutes les intersections.

Position et indice : indice = rangée × colonnes + colonne ; dans l'autre sens, rangée = indice / colonnes et colonne = indice % colonnes. Une grille de c colonnes et r rangées a r × (c − 1) + c × (r − 1) routes avant le retrait. Avec la ville par défaut (2274 × 1516, intervalle 150, MARGIN 150), il y a 14 colonnes et 9 rangées, donc 126 intersections et 9 × 13 + 14 × 8 = 229 routes avant le retrait, environ 207 après. La génération est en O(r × c) pour la grille, et le bonus coûte O(R × (V + E)) (un parcours en largeur par route essayée), ce qui est petit pour environ 130 intersections.

Vérification du code avec :

Lancer le scénario damier : la ville a des rues droites et des lignes de bus. Dans RoadLayoutGridTest.java (paquetage map) et MapGeneratorTest.java (adapté aux deux modes) :

```java
@Test
void gridPlacesIntersectionsOnColumnsTimesRowsInsideTheMargins() {
    RoadLayout layout = RoadLayout.grid(GRID, new Random(1));

    assertEquals(14 * 9, layout.intersections().size());   // (2274 - 300) / 150 = 13 -> 14 colonnes ; 9 rangées
    for (RoadLayout.Point p : layout.intersections()) {
        assertTrue(p.x() >= RoadLayout.MARGIN && p.x() <= GRID.width() - RoadLayout.MARGIN, "x hors marge : " + p);
        assertTrue(p.y() >= RoadLayout.MARGIN && p.y() <= GRID.height() - RoadLayout.MARGIN, "y hors marge : " + p);
    }
    assertTrue(layout.roads().size() <= 9 * 13 + 14 * 8, "plus de routes que la grille complète");
}
```

Dans MapGeneratorTest, `graphIsConnected` et `roadsNeverCrossOutsideIntersections` tournent maintenant pour `Settings.RoadLayoutMode.values()`, donc pour les deux modes.
