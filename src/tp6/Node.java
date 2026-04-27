package tp6;

public class Node implements Comparable<Node> {

    private final String city;    // nom de la ville
    private final Node parent;    // nœud parent (null si nœud initial)
    private final double h;       // heuristique h(n) : distance estimée vers le but
    private final int g;          // coût réel g(n) depuis le départ

    public Node(String city, Node parent, double h, int g) {
        this.city   = city;
        this.parent = parent;
        this.h      = h;
        this.g      = g;
    }

    /**
     * Best-First : on trie uniquement par h(n).
     * Le nœud avec la plus petite valeur heuristique passe en premier.
     */
    @Override
    public int compareTo(Node other) {
        return Double.compare(this.h, other.h);
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public String getCity()   { return city;   }
    public Node   getParent() { return parent; }
    public double getH()      { return h;      }
    public int    getG()      { return g;      }

    @Override
    public String toString() {
        return String.format("%s [h=%.1f, g=%d]", city, h, g);
    }
}
