package tp6;
import java.util.List;
public class SearchResult {

    private final List<String> path;           // chemin trouvé (liste de villes)
    private final List<String> exploredOrder;  // ordre d'exploration des nœuds
    private final int totalCost;               // coût réel total du chemin (g(n))
    private final int nodesExplored;           // nombre de nœuds explorés
    private final String algorithmName;        // nom de l'algorithme / heuristique
    private final boolean found;               // but atteint ?

    public SearchResult(String algorithmName,
                        List<String> path,
                        List<String> exploredOrder,
                        int totalCost,
                        boolean found) {
        this.algorithmName  = algorithmName;
        this.path           = path;
        this.exploredOrder  = exploredOrder;
        this.totalCost      = totalCost;
        this.nodesExplored  = exploredOrder.size();
        this.found          = found;
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public List<String> getPath()          { return path;          }
    public List<String> getExploredOrder() { return exploredOrder; }
    public int    getTotalCost()           { return totalCost;     }
    public int    getNodesExplored()       { return nodesExplored; }
    public String getAlgorithmName()       { return algorithmName; }
    public boolean isFound()               { return found;         }

    /**
     * Affiche un résumé formaté du résultat.
     */
    public void printSummary() {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.printf ("║  Algorithme : %-35s║%n", algorithmName);
        System.out.println("╠══════════════════════════════════════════════════╣");

        if (found) {
            System.out.printf("║  Chemin     : %-35s║%n", String.join(" → ", path));
            System.out.printf("║  Coût total : %-35s║%n", totalCost + " km");
        } else {
            System.out.printf("║  %-47s║%n", "❌ Aucun chemin trouvé !");
        }

        System.out.printf("║  Nœuds explorés : %-31s║%n", nodesExplored);
        System.out.printf("║  Ordre d'exploration : %-26s║%n",
            String.join(", ", exploredOrder));
        System.out.println("╚══════════════════════════════════════════════════╝");
    }
}