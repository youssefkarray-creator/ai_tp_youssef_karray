package tp5;
 
import java.util.*;
 
public class Graph {
 
    private Map<String, List<Edge>> adjacencyList = new HashMap<>();
 
    public void addEdge(String from, String to, int cost) {
        adjacencyList.computeIfAbsent(from, k -> new ArrayList<>()).add(new Edge(to, cost));
        adjacencyList.computeIfAbsent(to,   k -> new ArrayList<>()).add(new Edge(from, cost));
    }
 
    public List<Edge> getNeighbors(String city) {
        return adjacencyList.getOrDefault(city, new ArrayList<>());
    }
 
    public Set<String> getAllCities() {
        return adjacencyList.keySet();
    }
 
    /**
     * Graphe complet des villes de Tunisie.
     * Distances issues du tableau annexe du TP5.
     * Etat initial : Tunis
     * Etat but     : Gafsa
     */
    public static Graph buildTunisiaGraph() {
        Graph g = new Graph();
 
        // Tunis et ses voisins directs
        g.addEdge("Tunis",      "Bizerte",      65);
        g.addEdge("Tunis",      "Hammam-Lif",   20);
        g.addEdge("Tunis",      "Nabeul",       70);
        g.addEdge("Tunis",      "Zaghouan",     60);
        g.addEdge("Tunis",      "Sousse",      140);
        g.addEdge("Tunis",      "Le Kef",      175);
        g.addEdge("Tunis",      "Gabes",       430);
 
        // Nord : Bizerte / Tabarka / Jendouba
        g.addEdge("Bizerte",    "Tabarka",     125);
        g.addEdge("Tabarka",    "Jendouba",    100);
        g.addEdge("Jendouba",   "Le Kef",       50);
 
        // Centre-nord : Le Kef / Siliana / Kairouan
        g.addEdge("Le Kef",     "Siliana",      70);
        g.addEdge("Siliana",    "Kairouan",    110);
        g.addEdge("Zaghouan",   "Kairouan",    110);
 
        // Cote est : Sousse / Monastir / Mahdia / Sfax
        g.addEdge("Sousse",     "Monastir",     25);
        g.addEdge("Monastir",   "Mahdia",       45);
        g.addEdge("Monastir",   "Sfax",        170);
        g.addEdge("Sfax",       "Kairouan",    140);
        g.addEdge("Sfax",       "Mahdia",      170);
 
        // Centre : Kairouan / Gafsa
        g.addEdge("Kairouan",   "Gafsa",       180);
 
        // Sud-ouest : Gafsa / Tozeur / Kebili
        g.addEdge("Gafsa",      "Sfax",        220);
        g.addEdge("Gafsa",      "Gabes",       160);
        g.addEdge("Tozeur",     "Kebili",      100);
        g.addEdge("Tozeur",     "Sfax",        300);
 
        // Sud : Gabes / Medenine / Tataouine / Dehiba
        g.addEdge("Gabes",      "Medenine",     75);
        g.addEdge("Gabes",      "Kebili",      110);
        g.addEdge("Medenine",   "Sfax",        200);
        g.addEdge("Medenine",   "Tataouine",    50);
        g.addEdge("Tataouine",  "Dehiba",      130);
 
        return g;
    }
 
    public void printGraph() {
        System.out.println("\n=== Graphe des villes de Tunisie ===");
        List<String> cities = new ArrayList<>(adjacencyList.keySet());
        Collections.sort(cities);
        for (String city : cities) {
            System.out.print("  " + city + " -> ");
            for (Edge e : adjacencyList.get(city)) {
                System.out.print(e + "  ");
            }
            System.out.println();
        }
        System.out.println("Total villes : " + adjacencyList.size());
        System.out.println("====================================\n");
    }
}