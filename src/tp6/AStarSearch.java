package tp6;

import java.util.*;

/**
 * ══════════════════════════════════════════════════════════════════════════════
 *  A* Search (A-Star)
 * ══════════════════════════════════════════════════════════════════════════════
 *
 *  Principe :
 *    À chaque étape, on choisit le nœud n dont la fonction d'évaluation
 *    f(n) = g(n) + h(n) est minimale.
 *
 *    • g(n) : coût réel du chemin parcouru depuis le départ jusqu'à n.
 *    • h(n) : estimation heuristique du coût restant de n jusqu'au but.
 *    • f(n) : évaluation totale estimée du chemin passant par n.
 *
 *  Propriétés :
 *    ✅ Complet   — trouvera toujours une solution si elle existe.
 *    ✅ Optimal   — si h(n) est ADMISSIBLE (h(n) ≤ coût réel restant).
 *    ✅ Informé   — utilise l'heuristique pour guider la recherche.
 *
 *  Différence clé avec Best-First :
 *    Best-First trie uniquement par h(n) → rapide mais non-optimal.
 *    A*         trie par f(n) = g(n) + h(n) → optimal si h admissible.
 */
public class AStarSearch {

    private final Graph         graph;
    private       HeuristicType heuristicType;

    public AStarSearch(Graph graph, HeuristicType heuristicType) {
        this.graph         = graph;
        this.heuristicType = heuristicType;
    }

    public void setHeuristicType(HeuristicType type) {
        this.heuristicType = type;
    }

    public HeuristicType getHeuristicType() {
        return heuristicType;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Algorithme A*
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Lance A* de {@code start} vers {@code goal}.
     *
     * @param start      ville de départ
     * @param goal       ville but
     * @param stepByStep si true, affiche l'état de OPEN à chaque étape
     * @return SearchResult contenant chemin optimal, ordre d'exploration, coût
     */
    public SearchResult search(String start, String goal, boolean stepByStep) {

        // ── Validation ────────────────────────────────────────────────────────
        if (!graph.hasCity(start) || !graph.hasCity(goal)) {
            System.out.println("❌ Ville inconnue dans le graphe.");
            return new SearchResult("A*",
                Collections.emptyList(), Collections.emptyList(), 0, false);
        }

        // ── Initialisation ────────────────────────────────────────────────────
        //  OPEN  : file de priorité triée par f(n) = g(n) + h(n)
        PriorityQueue<AStarNode> open = new PriorityQueue<>();

        //  gScore : meilleur g(n) connu pour chaque ville
        Map<String, Integer> gScore = new HashMap<>();

        //  CLOSED : villes définitivement traitées
        Set<String> closed = new HashSet<>();

        //  Ordre d'exploration (pour SearchResult)
        List<String> explored = new ArrayList<>();

        double h0 = graph.heuristic(start, goal, heuristicType);
        open.add(new AStarNode(start, null, h0, 0));
        gScore.put(start, 0);

        System.out.println("\n⭐ A* Search : " + start + " → " + goal);
        System.out.println("   Heuristique : " + heuristicType.getDescription());
        System.out.println("═".repeat(64));
        System.out.printf("%-8s %-18s %-10s %-10s %-10s%n",
            "Étape", "Nœud choisi", "g(n)", "h(n)", "f(n)=g+h");
        System.out.println("─".repeat(64));

        int step = 1;

        // ── Boucle principale ─────────────────────────────────────────────────
        while (!open.isEmpty()) {

            if (stepByStep) {
                printOpenQueue(open, step);
                waitForUser();
            }

            // Extraire le nœud avec f(n) = g(n) + h(n) minimal
            AStarNode current = open.poll();
            String city = current.getCity();

            // Ignorer si déjà dans CLOSED (un meilleur chemin a déjà été traité)
            if (closed.contains(city)) continue;

            closed.add(city);
            explored.add(city);

            double fn = current.getG() + current.getH();
            System.out.printf("%-8d %-18s %-10d %-10.1f %-10.1f%n",
                step, city, current.getG(), current.getH(), fn);

            // ── But atteint ? ─────────────────────────────────────────────────
            if (city.equals(goal)) {
                System.out.println("═".repeat(64));
                System.out.println("✅ But atteint : " + goal);
                List<String> path = reconstructPath(current);
                return new SearchResult(
                    "A* (" + heuristicType.name() + ")",
                    path, explored, current.getG(), true);
            }

            // ── Expansion : traiter les voisins ──────────────────────────────
            for (Edge edge : graph.getNeighbors(city)) {
                String neighbor = edge.getDestination();

                if (closed.contains(neighbor)) continue;

                int tentativeG = current.getG() + edge.getDistance();

                // On ne met à jour que si on a trouvé un meilleur chemin
                if (tentativeG < gScore.getOrDefault(neighbor, Integer.MAX_VALUE)) {
                    gScore.put(neighbor, tentativeG);
                    double h = graph.heuristic(neighbor, goal, heuristicType);
                    open.add(new AStarNode(neighbor, current, h, tentativeG));
                }
            }

            step++;
        }

        // Aucun chemin trouvé
        System.out.println("❌ Aucun chemin trouvé entre " + start + " et " + goal);
        return new SearchResult("A*",
            Collections.emptyList(), explored, 0, false);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Comparaison A* vs Best-First vs UCS
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Compare A*, Best-First et UCS sur le même trajet et affiche un tableau.
     */
    public void compareWithOthers(String start, String goal, BestFirstSearch bfs) {
        System.out.println("\n━━━ COMPARAISON A* / Best-First / UCS ━━━━━━━━━━━━━━━━━━━━━");
        System.out.printf("    Trajet : %s → %s%n%n", start, goal);

        // Exécution silencieuse (step=false, on redirige rien — les print sortiront)
        bfs.setHeuristicType(heuristicType);
        SearchResult rBF  = bfs.search(start, goal, false);
        SearchResult rUCS = bfs.ucs(start, goal);
        SearchResult rAS  = this.search(start, goal, false);

        System.out.println("\n  ┌──────────────────────┬──────────────┬──────────────┬──────────────┐");
        System.out.println("  │ Critère              │ Best-First   │    UCS       │     A*       │");
        System.out.println("  ├──────────────────────┼──────────────┼──────────────┼──────────────┤");
        System.out.printf ("  │ Coût total (km)      │ %-12d │ %-12d │ %-12d │%n",
            rBF.getTotalCost(), rUCS.getTotalCost(), rAS.getTotalCost());
        System.out.printf ("  │ Nœuds explorés       │ %-12d │ %-12d │ %-12d │%n",
            rBF.getNodesExplored(), rUCS.getNodesExplored(), rAS.getNodesExplored());
        System.out.printf ("  │ Garanti optimal ?    │ %-12s │ %-12s │ %-12s │%n",
            "❌ Non", "✅ Oui", "✅ Oui*");
        System.out.printf ("  │ Tri par              │ %-12s │ %-12s │ %-12s │%n",
            "h(n)", "g(n)", "f=g+h");
        System.out.println("  └──────────────────────┴──────────────┴──────────────┴──────────────┘");
        System.out.println("  * A* optimal si heuristique admissible (h(n) ≤ coût réel)");
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Reconstruction du chemin
    // ══════════════════════════════════════════════════════════════════════════

    private List<String> reconstructPath(AStarNode goalNode) {
        LinkedList<String> path = new LinkedList<>();
        AStarNode current = goalNode;
        while (current != null) {
            path.addFirst(current.getCity());
            current = current.getParent();
        }
        return path;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Affichage pas-à-pas
    // ══════════════════════════════════════════════════════════════════════════

    private void printOpenQueue(PriorityQueue<AStarNode> open, int step) {
        List<AStarNode> sorted = new ArrayList<>(open);
        sorted.sort(Comparator.comparingDouble(n -> n.getG() + n.getH()));
        System.out.println("\n┌─── OPEN à l'étape " + step + " ─────────────────────────────────");
        System.out.printf("│  %-18s %-10s %-10s %-10s%n", "Ville", "g(n)", "h(n)", "f=g+h");
        System.out.println("│  " + "─".repeat(50));
        for (AStarNode n : sorted) {
            double f = n.getG() + n.getH();
            System.out.printf("│  %-18s %-10d %-10.1f %-10.1f%n",
                n.getCity(), n.getG(), n.getH(), f);
        }
        System.out.println("└" + "─".repeat(54));
    }

    private void waitForUser() {
        System.out.print("▶  [Entrée] Suivant : ");
        new Scanner(System.in).nextLine();
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Classe interne AStarNode
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Nœud interne pour A*.
     *
     * Trié par f(n) = g(n) + h(n) — contrairement à Node (Best-First)
     * qui trie uniquement par h(n).
     *
     * On utilise une classe séparée pour ne pas casser le contrat
     * compareTo() existant dans Node.java.
     */
    public static class AStarNode implements Comparable<AStarNode> {

        private final String     city;
        private final AStarNode  parent;
        private final double     h;    // heuristique h(n)
        private final int        g;    // coût réel g(n)

        public AStarNode(String city, AStarNode parent, double h, int g) {
            this.city   = city;
            this.parent = parent;
            this.h      = h;
            this.g      = g;
        }

        /** Tri par f(n) = g(n) + h(n) — c'est LA différence avec Best-First. */
        @Override
        public int compareTo(AStarNode other) {
            return Double.compare(this.g + this.h, other.g + other.h);
        }

        public String    getCity()   { return city;   }
        public AStarNode getParent() { return parent; }
        public double    getH()      { return h;      }
        public int       getG()      { return g;      }

        @Override
        public String toString() {
            return String.format("%s [g=%d, h=%.1f, f=%.1f]", city, g, h, g + h);
        }
    }
}