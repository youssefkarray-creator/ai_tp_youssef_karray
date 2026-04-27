package tp5;

import java.util.*;

public class main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        Graph   graph   = Graph.buildTunisiaGraph();

        // Welcome banner
        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║       GPS TUNISIEN  --  Recherche a cout uniforme (UCS)  ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝");

        // Print the Tunisia map
        printMap();

        // Print available cities
        printAvailableCities(graph);

        // Main interaction loop
        boolean continuer = true;
        while (continuer) {

            // Ask for departure city
            String start = askCity(scanner, graph, "Entrez votre ville de DEPART");

            // Ask for destination city
            String goal  = askCity(scanner, graph, "Entrez votre ville d'ARRIVEE");

            if (start.equalsIgnoreCase(goal)) {
                System.out.println("\n  Vous etes deja a " + start + " !");
            } else {
                // Run UCS
                UCS        ucs    = new UCS(graph);
                List<Node> result = ucs.search(start, goal);

                // Display the result
                printRoute(result, start, goal, ucs.getNodesExplored());

                // Ask if user wants to see exploration log
                System.out.print("\n  Voulez-vous voir le log d'exploration detaille ? (o/n) : ");
                String rep = scanner.nextLine().trim().toLowerCase();
                if (rep.equals("o") || rep.equals("oui")) {
                    ucs.printExplorationLog();
                }
            }

            // Ask if user wants another search
            System.out.print("\n  Faire une nouvelle recherche ? (o/n) : ");
            String again = scanner.nextLine().trim().toLowerCase();
            continuer = again.equals("o") || again.equals("oui");
        }

        System.out.println("\n  Merci d'avoir utilise le GPS Tunisien. Bonne route !");
        scanner.close();
    }

    // ----------------------------------------------------------------
    // Ask the user to enter a valid city name (with suggestion system)
    // ----------------------------------------------------------------
    static String askCity(Scanner scanner, Graph graph, String prompt) {
        Set<String> cities = graph.getAllCities();
        while (true) {
            System.out.print("\n  " + prompt + " : ");
            String input = scanner.nextLine().trim();

            // Exact match (case-insensitive)
            for (String city : cities) {
                if (city.equalsIgnoreCase(input)) {
                    return city;
                }
            }

            // Partial match suggestion
            List<String> suggestions = new ArrayList<>();
            for (String city : cities) {
                if (city.toLowerCase().contains(input.toLowerCase())) {
                    suggestions.add(city);
                }
            }

            if (!suggestions.isEmpty()) {
                System.out.println("  Ville '" + input + "' non trouvee. Vouliez-vous dire :");
                for (int i = 0; i < suggestions.size(); i++) {
                    System.out.println("    [" + (i + 1) + "] " + suggestions.get(i));
                }
                System.out.print("  Entrez le numero ou retapez le nom : ");
                String choice = scanner.nextLine().trim();
                try {
                    int index = Integer.parseInt(choice) - 1;
                    if (index >= 0 && index < suggestions.size()) {
                        return suggestions.get(index);
                    }
                } catch (NumberFormatException e) {
                    for (String city : cities) {
                        if (city.equalsIgnoreCase(choice)) return city;
                    }
                }
            } else {
                System.out.println("  Ville '" + input + "' introuvable. Verifiez la liste ci-dessus.");
            }
        }
    }

    // ----------------------------------------------------------------
    // Print the optimal route with step-by-step distances
    // ----------------------------------------------------------------
    static void printRoute(List<Node> path, String start, String goal, int explored) {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════════════╗");

        if (path == null) {
            System.out.println("  ║  Aucun chemin trouve entre " + start + " et " + goal);
            System.out.println("  ╚══════════════════════════════════════════════════════╝");
            return;
        }

        System.out.println("  ║  ITINERAIRE OPTIMAL : " + start + " -> " + goal);
        System.out.println("  ╠══════════════════════════════════════════════════════╣");
        System.out.println("  ║  Etapes du parcours :                                ║");

        for (int i = 0; i < path.size(); i++) {
            Node current = path.get(i);
            if (i == 0) {
                System.out.printf("  ║    [DEPART]  %-20s  (0 km)%n", current.city);
            } else {
                Node prev    = path.get(i - 1);
                int  legCost = current.cost - prev.cost;
                if (i == path.size() - 1) {
                    System.out.printf("  ║    [ARRIVEE] %-20s  +%d km  --> total : %d km%n",
                            current.city, legCost, current.cost);
                } else {
                    System.out.printf("  ║    [ --> ]   %-20s  +%d km  --> total : %d km%n",
                            current.city, legCost, current.cost);
                }
            }
        }

        int totalCost = path.get(path.size() - 1).cost;

        System.out.println("  ╠══════════════════════════════════════════════════════╣");
        System.out.printf ("  ║  Distance totale  : %d km%n", totalCost);
        System.out.printf ("  ║  Nombre d'etapes  : %d villes traversees%n", path.size() - 1);
        System.out.printf ("  ║  Noeuds explores  : %d (UCS interne)%n", explored);
        System.out.println("  ╚══════════════════════════════════════════════════════╝");

        // One-line visual route
        System.out.print("\n  Trajet : ");
        for (int i = 0; i < path.size(); i++) {
            System.out.print(path.get(i).city);
            if (i < path.size() - 1) {
                int leg = path.get(i + 1).cost - path.get(i).cost;
                System.out.print(" --[" + leg + "km]--> ");
            }
        }
        System.out.println();
    }

    // ----------------------------------------------------------------
    // ASCII map of Tunisia with key distances
    // ----------------------------------------------------------------
    static void printMap() {
        System.out.println();
        System.out.println("  +=============================================================+");
        System.out.println("  |            CARTE ROUTIERE DE LA TUNISIE                     |");
        System.out.println("  +=============================================================+");
        System.out.println("  |                                                             |");
        System.out.println("  |  Tabarka-100-Jendouba-50-Le Kef-70-Siliana-110-Kairouan    |");
        System.out.println("  |     |                                     |        |        |");
        System.out.println("  |   125km                                  110km   140km      |");
        System.out.println("  |     |                                     |        |        |");
        System.out.println("  |  Bizerte-65-[TUNIS]-60-Zaghouan----------+       Sfax      |");
        System.out.println("  |              |    |                             /  |  \\    |");
        System.out.println("  |             20km 140km                      170km 220km 200km");
        System.out.println("  |              |    |                          /     |      \\ |");
        System.out.println("  |         Hammam  Sousse-25-Monastir-45-Mahdia    Gafsa   Medenine");
        System.out.println("  |                          |                       |    \\    |");
        System.out.println("  |                        170km             Gabes-160km  75km |");
        System.out.println("  |                          |              /   |         |    |");
        System.out.println("  |                         Sfax-140-Kairouan  Kebili   Medenine");
        System.out.println("  |                          |         |       /  |       |    |");
        System.out.println("  |                        300km      180km 110km 100km  50km  |");
        System.out.println("  |                          |         |     |    |       |    |");
        System.out.println("  |                        Tozeur    [GAFSA] Gabes Tozeur Tataouine");
        System.out.println("  |                                                    |        |");
        System.out.println("  |                                              Dehiba(130km)  |");
        System.out.println("  |                                                             |");
        System.out.println("  | Tunis -> Gabes route directe : 430 km                      |");
        System.out.println("  | Tunis -> Le Kef route directe : 175 km                     |");
        System.out.println("  +=============================================================+");
        System.out.println();
    }

    // ----------------------------------------------------------------
    // Print all available cities in a neat table
    // ----------------------------------------------------------------
    static void printAvailableCities(Graph graph) {
        List<String> cities = new ArrayList<>(graph.getAllCities());
        Collections.sort(cities);

        System.out.println("  +----------------------------------------------------------+");
        System.out.println("  |              VILLES DISPONIBLES                          |");
        System.out.println("  +----------------------------------------------------------+");

        int col = 0;
        System.out.print("  |  ");
        for (String city : cities) {
            System.out.printf("%-20s", city);
            col++;
            if (col % 3 == 0) {
                System.out.println("|");
                System.out.print("  |  ");
            }
        }
        while (col % 3 != 0) {
            System.out.printf("%-20s", "");
            col++;
        }
        System.out.println("|");
        System.out.println("  +----------------------------------------------------------+");
        System.out.println();
    }
}