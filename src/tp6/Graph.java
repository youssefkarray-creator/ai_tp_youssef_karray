package tp6;
import java.io.*;
import java.util.*;

public class Graph {

    private final Map<String, List<Edge>>  adjacency  = new LinkedHashMap<>();
    private final Map<String, double[]>    coordinates = new HashMap<>();
    private final Map<String, CityInfo>    cityInfos   = new HashMap<>();

    // ── Construction ──────────────────────────────────────────────────────────

    public void addCity(String city) {
        adjacency.putIfAbsent(city, new ArrayList<>());
    }

    public void addRoad(String from, String to, int distance) {
        addCity(from); addCity(to);
        adjacency.get(from).add(new Edge(to, distance));
        adjacency.get(to).add(new Edge(from, distance));
    }

    public void addCoordinates(String city, double lat, double lon) {
        coordinates.put(city, new double[]{lat, lon});
    }

    // ── Chargement CSV ────────────────────────────────────────────────────────

    public void loadRoadsFromCSV(String filePath) throws IOException {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(filePath), "UTF-8"))) {
            String line; boolean first = true;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                if (first) { first = false; continue; }
                String[] p = line.split(",");
                if (p.length < 3) continue;
                addRoad(p[0].trim(), p[1].trim(), Integer.parseInt(p[2].trim()));
            }
        }
    }

    public void loadCoordinatesFromCSV(String filePath) throws IOException {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(filePath), "UTF-8"))) {
            String line; boolean first = true;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                if (first) { first = false; continue; }
                String[] p = line.split(",");
                if (p.length < 3) continue;
                addCoordinates(p[0].trim(),
                    Double.parseDouble(p[1].trim()),
                    Double.parseDouble(p[2].trim()));
            }
        }
    }

    public void loadCityInfoFromCSV(String filePath) throws IOException {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(filePath), "UTF-8"))) {
            String line; boolean first = true;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                if (first) { first = false; continue; }
                String[] p = line.split(",", 4);
                if (p.length < 4) continue;
                String city = p[0].trim();
                int pop = Integer.parseInt(p[1].trim());
                String cap = p[2].trim();
                String admin = p[3].trim();
                cityInfos.put(city, new CityInfo(city, pop, cap, admin));
            }
        }
    }

    // ── Heuristiques ─────────────────────────────────────────────────────────

    public double heuristic(String city, String goal, HeuristicType type) {
        switch (type) {
            case HAVERSINE:       return haversineDistance(city, goal);
            case EUCLIDEAN_APPROX: return euclideanApprox(city, goal);
            case ZERO:            return 0.0;
            case MISLEADING:
                double real = haversineDistance(city, goal);
                return 550.0 - real;
            default:              return haversineDistance(city, goal);
        }
    }

    private double haversineDistance(String from, String to) {
        if (!coordinates.containsKey(from) || !coordinates.containsKey(to)) return 0;
        double[] c1 = coordinates.get(from), c2 = coordinates.get(to);
        final double R = 6371;
        double dLat = Math.toRadians(c2[0] - c1[0]);
        double dLon = Math.toRadians(c2[1] - c1[1]);
        double a = Math.sin(dLat/2)*Math.sin(dLat/2)
                 + Math.cos(Math.toRadians(c1[0]))*Math.cos(Math.toRadians(c2[0]))
                   *Math.sin(dLon/2)*Math.sin(dLon/2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
    }

    private double euclideanApprox(String from, String to) {
        if (!coordinates.containsKey(from) || !coordinates.containsKey(to)) return 0;
        double[] c1 = coordinates.get(from), c2 = coordinates.get(to);
        double dLat = (c2[0]-c1[0])*111.0, dLon = (c2[1]-c1[1])*85.0;
        return Math.sqrt(dLat*dLat + dLon*dLon);
    }

    // ── Accesseurs ────────────────────────────────────────────────────────────

    public List<Edge>              getNeighbors(String city)  { return adjacency.getOrDefault(city, Collections.emptyList()); }
    public Set<String>             getCities()                { return adjacency.keySet(); }
    public boolean                 hasCity(String city)       { return adjacency.containsKey(city); }
    public Map<String, double[]>   getCoordinates()           { return coordinates; }
    public Map<String, CityInfo>   getCityInfos()             { return cityInfos; }

    public void printCities() {
        List<String> sorted = new ArrayList<>(adjacency.keySet());
        Collections.sort(sorted);
        System.out.println("\n── Villes disponibles dans le graphe ──────────────");
        for (int i = 0; i < sorted.size(); i++) {
            System.out.printf("  %-22s", sorted.get(i));
            if ((i+1) % 3 == 0) System.out.println();
        }
        System.out.println("\n───────────────────────────────────────────────────");
    }
}