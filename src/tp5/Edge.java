package tp5;
 
public class Edge {
    public String destination;
    public int cost;
 
    public Edge(String destination, int cost) {
        this.destination = destination;
        this.cost = cost;
    }
 
    @Override
    public String toString() {
        return destination + "(" + cost + "km)";
    }
}
 