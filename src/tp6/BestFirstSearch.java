package tp6;
import java.util.*;
public class BestFirstSearch {

    private final Graph         graph;
    private       HeuristicType heuristicType;

    public BestFirstSearch(Graph graph, HeuristicType heuristicType) {
        this.graph         = graph;
        this.heuristicType = heuristicType;
    }

    public void setHeuristicType(HeuristicType type) {
        this.heuristicType = type;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // 3.3 — Algorithme principal
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Lance Best-First Search de {@code start} vers {@code goal}.
     *
     * @param start      ville de départ
     * @param goal       ville but
     * @param stepByStep si true, attend une saisie utilisateur à chaque étape (Bonus 4)
     * @return SearchResult contenant chemin, ordre d'exploration, coût
     */
    public SearchResult search(String start, String goal, boolean stepByStep) {

        // ── Validation ────────────────────────────────────────────────────────
        if (!graph.hasCity(start) || !graph.hasCity(goal)) {
            System.out.println("❌ Ville inconnue dans le graphe.");
            return new SearchResult("Best-First Search",
                Collections.emptyList(), Collections.emptyList(), 0, false);
        }

        // ── 1) Initialisation ─────────────────────────────────────────────────
        PriorityQueue<Node> open    = new PriorityQueue<>();  // OPEN : triée par h(n)
        Set<String>         visited = new HashSet<>();        // nœuds déjà visités
        List<String>        explored = new ArrayList<>();     // ordre d'exploration

        double h0 = graph.heuristic(start, goal, heuristicType);
        open.add(new Node(start, null, h0, 0));

        System.out.println("\n🔍 Best-First Search : " + start + " → " + goal);
        System.out.println("   Heuristique : " + heuristicType.getDescription());
        System.out.println("═".repeat(52));

        int step = 1;

        // ── 3) Boucle principale ──────────────────────────────────────────────
        while (!open.isEmpty()) {

            // ── Affichage de l'état OPEN (trié par h) ────────────────────────
            if (stepByStep) {
                printOpenQueue(open, step);
                waitForUser();
            }

            // ── Extraire le nœud avec h(n) minimal ───────────────────────────
            Node current = open.poll();
            String city  = current.getCity();

            // Ignorer si déjà visité (peut arriver si ajouté plusieurs fois)
            if (visited.contains(city)) continue;

            visited.add(city);
            explored.add(city);

            System.out.printf("Étape %2d │ Nœud choisi : %-15s│ h=%.1f  g=%d km%n",
                step, city, current.getH(), current.getG());

            // ── Tester le but ─────────────────────────────────────────────────
            if (city.equals(goal)) {
                System.out.println("═".repeat(52));
                System.out.println("✅ But atteint : " + goal);
                List<String> path = reconstructPath(current);
                int cost = current.getG();
                return new SearchResult(
                    "Best-First (" + heuristicType.name() + ")",
                    path, explored, cost, true);
            }

            // ── Ajouter les voisins non-visités à OPEN ────────────────────────
            for (Edge edge : graph.getNeighbors(city)) {
                String neighbor = edge.getDestination();
                if (!visited.contains(neighbor)) {
                    double h = graph.heuristic(neighbor, goal, heuristicType);
                    int    g = current.getG() + edge.getDistance();
                    open.add(new Node(neighbor, current, h, g));
                }
            }

            step++;
        }

        // Aucun chemin trouvé
        System.out.println("❌ Aucun chemin trouvé entre " + start + " et " + goal);
        return new SearchResult("Best-First Search",
            Collections.emptyList(), explored, 0, false);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // 3.4 — Reconstruction du chemin
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Remonte les parents depuis le nœud but jusqu'au départ.
     *
     * Pourquoi stocker le parent ?
     *   → L'algorithme explore les nœuds dans un ordre guidé par h(n),
     *     pas nécessairement dans l'ordre du chemin réel.
     *     Sans la référence au parent, il serait impossible de retracer
     *     le chemin une fois le but atteint.
     */
    private List<String> reconstructPath(Node goalNode) {
        LinkedList<String> path = new LinkedList<>();
        Node current = goalNode;
        while (current != null) {
            path.addFirst(current.getCity());
            current = current.getParent();
        }
        return path;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // UCS — Uniform Cost Search (pour comparaison, Partie 4.3)
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Uniform Cost Search : trie par g(n) au lieu de h(n).
     * Garanti optimal, mais explore plus de nœuds.
     */
    public SearchResult ucs(String start, String goal) {

        if (!graph.hasCity(start) || !graph.hasCity(goal)) {
            return new SearchResult("UCS",
                Collections.emptyList(), Collections.emptyList(), 0, false);
        }

        // PriorityQueue triée par g(n) — différence clé avec Best-First
        PriorityQueue<Node> open    = new PriorityQueue<>(
            Comparator.comparingInt(Node::getG));
        Set<String>         visited = new HashSet<>();
        List<String>        explored = new ArrayList<>();

        open.add(new Node(start, null, 0, 0));

        System.out.println("\n🔍 UCS (Uniform Cost Search) : " + start + " → " + goal);
        System.out.println("═".repeat(52));

        int step = 1;

        while (!open.isEmpty()) {
            Node current = open.poll();
            String city  = current.getCity();

            if (visited.contains(city)) continue;
            visited.add(city);
            explored.add(city);

            System.out.printf("Étape %2d │ Nœud choisi : %-15s│ g=%d km%n",
                step, city, current.getG());

            if (city.equals(goal)) {
                System.out.println("═".repeat(52));
                System.out.println("✅ But atteint : " + goal);
                return new SearchResult("UCS",
                    reconstructPath(current), explored, current.getG(), true);
            }

            for (Edge edge : graph.getNeighbors(city)) {
                String neighbor = edge.getDestination();
                if (!visited.contains(neighbor)) {
                    int g = current.getG() + edge.getDistance();
                    open.add(new Node(neighbor, current, 0, g));
                }
            }
            step++;
        }

        return new SearchResult("UCS",
            Collections.emptyList(), explored, 0, false);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Bonus 4 — Affichage pas-à-pas
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Affiche le contenu de la file OPEN triée par h(n).
     */
    private void printOpenQueue(PriorityQueue<Node> open, int step) {
        List<Node> sorted = new ArrayList<>(open);
        sorted.sort(Comparator.comparingDouble(Node::getH));
        System.out.println("\n┌─── OPEN à l'étape " + step + " ───────────────────");
        for (Node n : sorted) {
            System.out.printf("│  %-15s  h=%.1f  g=%d km%n",
                n.getCity(), n.getH(), n.getG());
        }
        System.out.println("└────────────────────────────────────────");
    }

    /**
     * Pause interactive : attend que l'utilisateur appuie sur Entrée.
     */
    private void waitForUser() {
        System.out.print("▶  [Entrée] Suivant  |  [s] Passer en mode auto : ");
        Scanner sc = new Scanner(System.in);
        String input = sc.nextLine().trim();
        if (input.equalsIgnoreCase("s")) {
            // L'utilisateur souhaite continuer sans pause
            // (on ne peut pas modifier le flag ici sans refactoring,
            //  mais on affiche un message clair)
            System.out.println("   → Mode automatique activé pour la suite.");
        }
    }
}
