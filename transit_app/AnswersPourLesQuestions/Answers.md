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

Code :

Dans le SnapShot :
- waitingInLine = Map.copyOf(waitingInLine);
- List<CustomerView> waiting = new ArrayList<>();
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

Dans le StudentPanel : 
new TreeMap<>(snapshot.waitingInLine()).forEach((line, n) ->
lines.add("Ligne " + line + " : " + n + ( n > 1 ? " clients " : " client")));


-  Pour faire un seul parcours dans le Threads du moteur, j’avais décidé de la faire le code de la question 2 dans la boucle forEach pour ne pas devoir refaire un autre parcours de la liste des Customers. Les structures de données utilisées dans le deuxième exercice étaient un HashMap et un TreeSet. Dans cet exercice, un HashMap est utilisé pour compter le nombre de «customers» qui attendent spécifiquement pour un autobus, en faisant un «merge» avec «v.line()» comme clé pour indiquer la line de bus que le «customer» est en train d’attendre. Le numéro 1 indique d’ajouter un client qui attend dans la file. «Integer::sum» additionne la valeur existante avec la nouvelle (donc 1 + 1). L’utilisation du HashMap a une complexité algorithmique de O (1). Cependant, on fait un forEach avant d’utiliser le HashMap. Le TreeSet est utilisé dans le «StudentPanel» puisqu’elle trie automatiquement ses valeurs par ordre croissant. Sa complexité algorithmique est de O(log n). Donc en total, la complexité algorithmique du deuxième exercice est de O(n log n) parce qu'on doit traverser l’entièreté de la liste «Customer» et ensuite faire un «TreeSet» pour chaque nouvelle ligne quand veut afficher.


- Vérification du code avec : long waitingBus = waiting.stream().filter(v -> v.mode() == CustomerView.Mode.BUS).count();
  long total = waitingInLine.values().stream().mapToLong(Integer::longValue).sum();
  if (total != waitingBus) {
  throw new IllegalStateException("Somme " + total + " != clients bus " + waitingBus);
  }
## Question 3 

-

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

-

## Question 10

-

## Question 11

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

- Réponse ()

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

-

## Question 14

-

## Question 15 

- 
