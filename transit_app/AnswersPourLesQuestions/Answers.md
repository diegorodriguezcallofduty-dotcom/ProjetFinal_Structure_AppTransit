# Réponse pour les questions dans QUESTION.md

## Question 1 

Nom du membre : Alessandro D'auria

Code :

Dans metrics/Metrics :

- private final AtomicLong longestWaitTicks = new AtomicLong(0);
- longestWaitTicks.accumulateAndGet(waitTicks, Math::max);
- public double longestWaitMinutes() {
        return Time.ticksToMinutes(longestWaitTicks.get());
    }


Dans StudentPanel :

- lines.add(String.format("Plus longe attente : %.0f min", snapshot.stats().longestWaitMinutes()));


Dans Snapshot : 

- Stats stats = new Stats(...**, metrics.longestWaitMinutes()**);
- public record Stats(...**, double longestWaitMinutes**) {}


- Réponse ()

- Vérification du code avec : 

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

-

## Question 5 

-

## Question 6

-

## Question 7

-

## Question 8

-

## Question 9 

-

## Question 10

-

## Question 11

-

## Question 12 

-

## Question 13 

-

## Question 14

-

## Question 15 

- 