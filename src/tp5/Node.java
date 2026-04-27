package tp5;
 
public class Node implements Comparable<Node> {
 
    public String city;
    public Node   parent;
    public int    cost;
 
    public Node(String city, Node parent, int cost) {
        this.city   = city;
        this.parent = parent;
        this.cost   = cost;
    }
 
    @Override
    public int compareTo(Node other) {
        return Integer.compare(this.cost, other.cost);
    }
 
    @Override
    public String toString() {
        return city + "[g=" + cost + "km]";
    }
}
