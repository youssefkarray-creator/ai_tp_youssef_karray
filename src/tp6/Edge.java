package tp6;

public class Edge {
    private final String destination; // ville de destination
    private final int distance;       // distance réelle en km

    public Edge(String destination, int distance) {
        this.destination = destination;
        this.distance = distance;
    }

    public String getDestination() {
        return destination;
    }

    public int getDistance() {
        return distance;
    }

    @Override
    public String toString() {
        return destination + "(" + distance + "km)";
    }
}
