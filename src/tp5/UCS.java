package tp5;
 
import java.util.*;
 
public class UCS {
 
    private Graph        graph;
    private int          nodesExplored;
    private List<String> explorationLog;
 
    public UCS(Graph graph) {
        this.graph          = graph;
        this.nodesExplored  = 0;
        this.explorationLog = new ArrayList<>();
    }
 
    /**
     * PARTIE C — Algorithme UCS principal.
     * Cherche le chemin de cout minimal de start vers goal.
     */
    public List<Node> search(String start, String goal) {
        nodesExplored  = 0;
        explorationLog = new ArrayList<>();
 
        PriorityQueue<Node> open   = new PriorityQueue<>();
        Set<String>         closed = new HashSet<>();
 
        open.add(new Node(start, null, 0));
        explorationLog.add("Init : OPEN = {" + start + "(0)}");
 
        while (!open.isEmpty()) {
 
            Node current = open.poll();
 
            if (closed.contains(current.city)) continue;
 
            closed.add(current.city);
            nodesExplored++;
            explorationLog.add("Explore : " + current.city
                    + "  g=" + current.cost + "km"
                    + "  |closed|=" + closed.size());
 
            if (current.city.equals(goal)) {
                explorationLog.add("BUT ATTEINT : " + current.city
                        + "  cout total=" + current.cost + "km");
                return buildPath(current);
            }
 
            for (Edge edge : graph.getNeighbors(current.city)) {
                if (!closed.contains(edge.destination)) {
                    int newCost = current.cost + edge.cost;
                    open.add(new Node(edge.destination, current, newCost));
                    explorationLog.add("   -> OPEN : "
                            + edge.destination + " g=" + newCost + "km");
                }
            }
        }
 
        explorationLog.add("ECHEC : aucun chemin de " + start + " vers " + goal);
        return null;
    }
 
    /**
     * PARTIE D — Reconstruction du chemin en remontant les parents.
     */
    private List<Node> buildPath(Node goalNode) {
        List<Node> path    = new ArrayList<>();
        Node       current = goalNode;
        while (current != null) {
            path.add(current);
            current = current.parent;
        }
        Collections.reverse(path);
        return path;
    }
 
    public int getNodesExplored() {
        return nodesExplored;
    }
 
    public void printExplorationLog() {
        System.out.println("\n  --- Log d'exploration ---");
        for (String line : explorationLog) {
            System.out.println("  " + line);
        }
        System.out.println("  -------------------------");
    }
}
