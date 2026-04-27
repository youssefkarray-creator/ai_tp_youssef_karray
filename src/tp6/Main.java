package tp6;
import java.util.*;

public class Main {

    private static Graph           graph;
    private static BestFirstSearch bfs;
    private static AStarSearch     astar;
    private static final Scanner   scanner = new Scanner(System.in);

    private static final String CITIES_CSV      = "data/cities.csv";
    private static final String COORDINATES_CSV = "data/coordinates.csv";
    private static final String CITY_INFO_CSV   = "data/city_info.csv";

    public static void main(String[] args) {
        printBanner();
        initGraph();

        boolean running = true;
        while (running) {
            printMainMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1"  -> runCasBase();
                case "2"  -> runMauvaiseHeuristique();
                case "3"  -> runComparaisonUCS();
                case "4"  -> runHeuristiqueTrompeuse();
                case "5"  -> runChoixDynamique();
                case "6"  -> runComparaisonHeuristiques();
                case "7"  -> runModeStepByStep();
                case "8"  -> printAnalyseCritique();
                case "9"  -> printTableauComparatif();
                case "10" -> openMapViewer();
                case "11" -> runAStarCasBase();
                case "12" -> runAStarChoixDynamique();
                case "13" -> runAStarComparaison();
                case "14" -> runAStarStepByStep();
                case "0"  -> running = false;
                default   -> System.out.println("  ⚠ Choix invalide.");
            }
        }
        System.out.println("\n  Au revoir !\n");
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Initialisation
    // ══════════════════════════════════════════════════════════════════════════

    private static void initGraph() {
        graph = new Graph();
        try {
            System.out.println("  📂 Chargement depuis les fichiers CSV (tn.xlsx)...");
            graph.loadRoadsFromCSV(CITIES_CSV);
            graph.loadCoordinatesFromCSV(COORDINATES_CSV);
            graph.loadCityInfoFromCSV(CITY_INFO_CSV);
            System.out.printf("  ✅ %d villes dans le graphe, %d coordonnées, %d infos.%n",
                graph.getCities().size(),
                graph.getCoordinates().size(),
                graph.getCityInfos().size());
        } catch (Exception e) {
            System.out.println("  ⚠ Erreur CSV → graphe minimal utilisé.");
            buildFallbackGraph();
        }
        bfs   = new BestFirstSearch(graph, HeuristicType.HAVERSINE);
        astar = new AStarSearch(graph, HeuristicType.HAVERSINE);
    }

    private static void buildFallbackGraph() {
        graph.addRoad("Tunis","Sousse",140); graph.addRoad("Sousse","Kairouan",60);
        graph.addRoad("Kairouan","Kasserine",110); graph.addRoad("Kasserine","Gafsa",120);
        graph.addRoad("Gafsa","Tozeur",100); graph.addRoad("Tunis","Kairouan",160);
        graph.addRoad("Sousse","Sfax",120); graph.addRoad("Sfax","Gabès",130);
        graph.addCoordinates("Tunis",36.8065,10.1815); graph.addCoordinates("Sousse",35.8245,10.6346);
        graph.addCoordinates("Kairouan",35.6712,10.0963); graph.addCoordinates("Kasserine",35.1676,8.8365);
        graph.addCoordinates("Gafsa",34.4250,8.7842); graph.addCoordinates("Tozeur",33.9197,8.1335);
        graph.addCoordinates("Sfax",34.7478,10.7661); graph.addCoordinates("Gabès",33.8881,10.0982);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Cas d'expérimentation (Partie 4)
    // ══════════════════════════════════════════════════════════════════════════

    private static void runCasBase() {
        System.out.println("\n━━━ CAS 1 : Tunis → Tozeur (Haversine) ━━━━━━━━━━━━━━━");
        bfs.setHeuristicType(HeuristicType.HAVERSINE);
        bfs.search("Tunis", "Tozeur", false).printSummary();
    }

    private static void runMauvaiseHeuristique() {
        System.out.println("\n━━━ CAS 2 : Mauvaise heuristique (h=0) ━━━━━━━━━━━━━━━");
        bfs.setHeuristicType(HeuristicType.ZERO);
        SearchResult r0 = bfs.search("Tunis", "Tozeur", false);
        bfs.setHeuristicType(HeuristicType.HAVERSINE);
        SearchResult rH = bfs.search("Tunis", "Tozeur", false);
        System.out.printf("  Haversine : nœuds=%d  coût=%d km%n", rH.getNodesExplored(), rH.getTotalCost());
        System.out.printf("  h=0       : nœuds=%d  coût=%d km%n", r0.getNodesExplored(), r0.getTotalCost());
    }

    private static void runComparaisonUCS() {
        System.out.println("\n━━━ CAS 3 : Comparaison UCS vs Best-First ━━━━━━━━━━━━");
        bfs.setHeuristicType(HeuristicType.HAVERSINE);
        SearchResult rBF  = bfs.search("Tunis", "Tozeur", false);
        SearchResult rUCS = bfs.ucs("Tunis", "Tozeur");
        System.out.println("\n  ┌────────────────────┬──────────────┬──────────────┐");
        System.out.println("  │ Critère            │ Best-First   │ UCS          │");
        System.out.println("  ├────────────────────┼──────────────┼──────────────┤");
        System.out.printf ("  │ Coût total (km)    │ %-12d │ %-12d │%n", rBF.getTotalCost(), rUCS.getTotalCost());
        System.out.printf ("  │ Nœuds explorés     │ %-12d │ %-12d │%n", rBF.getNodesExplored(), rUCS.getNodesExplored());
        System.out.printf ("  │ Garanti optimal ?  │ %-12s │ %-12s │%n", "❌ Non", "✅ Oui");
        System.out.println("  └────────────────────┴──────────────┴──────────────┘");
    }

    private static void runHeuristiqueTrompeuse() {
        System.out.println("\n━━━ CAS 4 : Heuristique trompeuse ━━━━━━━━━━━━━━━━━━━━");
        bfs.setHeuristicType(HeuristicType.MISLEADING);
        bfs.search("Tunis", "Tozeur", false).printSummary();
        bfs.setHeuristicType(HeuristicType.HAVERSINE);
    }

    private static void runChoixDynamique() {
        System.out.println("\n━━━ BONUS 2 : Choix dynamique ━━━━━━━━━━━━━━━━━━━━━━━");
        graph.printCities();
        System.out.print("  Départ  : "); String start = scanner.nextLine().trim();
        System.out.print("  Arrivée : "); String goal  = scanner.nextLine().trim();
        if (!graph.hasCity(start) || !graph.hasCity(goal)) {
            System.out.println("  ❌ Ville inconnue."); return;
        }
        System.out.println("  Heuristique : [1] Haversine  [2] Euclidienne  [3] h=0  [4] Trompeuse");
        System.out.print("  Choix [1-4] : ");
        bfs.setHeuristicType(chooseHeuristic(scanner.nextLine().trim()));
        bfs.search(start, goal, false).printSummary();
    }

    private static void runComparaisonHeuristiques() {
        System.out.println("\n━━━ BONUS 5 : Comparaison heuristiques ━━━━━━━━━━━━━━");
        System.out.print("  Départ  [Tunis]  : "); String start = scanner.nextLine().trim();
        System.out.print("  Arrivée [Tozeur] : "); String goal  = scanner.nextLine().trim();
        if (start.isEmpty()) start = "Tunis";
        if (goal.isEmpty())  goal  = "Tozeur";
        System.out.println("\n  ╔══════════════════════╦══════════╦═════════╗");
        System.out.println("  ║ Heuristique          ║ Coût(km) ║ Nœuds   ║");
        System.out.println("  ╠══════════════════════╬══════════╬═════════╣");
        for (HeuristicType ht : HeuristicType.values()) {
            bfs.setHeuristicType(ht);
            SearchResult r = bfs.search(start, goal, false);
            System.out.printf("  ║ %-20s ║ %8d ║ %7d ║%n",
                ht.name(), r.getTotalCost(), r.getNodesExplored());
        }
        System.out.println("  ╚══════════════════════╩══════════╩═════════╝");
        bfs.setHeuristicType(HeuristicType.HAVERSINE);
    }

    private static void runModeStepByStep() {
        System.out.println("\n━━━ BONUS 4 : Mode pas-à-pas ━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.print("  Départ  [Tunis]  : "); String start = scanner.nextLine().trim();
        System.out.print("  Arrivée [Tozeur] : "); String goal  = scanner.nextLine().trim();
        if (start.isEmpty()) start = "Tunis";
        if (goal.isEmpty())  goal  = "Tozeur";
        bfs.setHeuristicType(HeuristicType.HAVERSINE);
        bfs.search(start, goal, true).printSummary();
    }

    private static void openMapViewer() {
        System.out.println("\n  🗺  Ouverture de la carte graphique...");
        MapViewer.open(graph, graph.getCoordinates(), graph.getCityInfos());
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Analyse & tableaux
    // ══════════════════════════════════════════════════════════════════════════

    // ══════════════════════════════════════════════════════════════════════════
    //  A* Search (Partie A*)
    // ══════════════════════════════════════════════════════════════════════════

    private static void runAStarCasBase() {
        System.out.println("\n━━━ A* : Tunis → Tozeur (Haversine) ━━━━━━━━━━━━━━━━━━━");
        astar.setHeuristicType(HeuristicType.HAVERSINE);
        astar.search("Tunis", "Tozeur", false).printSummary();
    }

    private static void runAStarChoixDynamique() {
        System.out.println("\n━━━ A* : Choix dynamique ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        graph.printCities();
        System.out.print("  Départ  : "); String start = scanner.nextLine().trim();
        System.out.print("  Arrivée : "); String goal  = scanner.nextLine().trim();
        if (!graph.hasCity(start) || !graph.hasCity(goal)) {
            System.out.println("  ❌ Ville inconnue."); return;
        }
        System.out.println("  Heuristique : [1] Haversine  [2] Euclidienne  [3] h=0  [4] Trompeuse");
        System.out.print("  Choix [1-4] : ");
        astar.setHeuristicType(chooseHeuristic(scanner.nextLine().trim()));
        astar.search(start, goal, false).printSummary();
    }

    private static void runAStarComparaison() {
        System.out.println("\n━━━ A* vs Best-First vs UCS ━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.print("  Départ  [Tunis]  : "); String start = scanner.nextLine().trim();
        System.out.print("  Arrivée [Tozeur] : "); String goal  = scanner.nextLine().trim();
        if (start.isEmpty()) start = "Tunis";
        if (goal.isEmpty())  goal  = "Tozeur";
        astar.setHeuristicType(HeuristicType.HAVERSINE);
        astar.compareWithOthers(start, goal, bfs);
    }

    private static void runAStarStepByStep() {
        System.out.println("\n━━━ A* : Mode pas-à-pas ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.print("  Départ  [Tunis]  : "); String start = scanner.nextLine().trim();
        System.out.print("  Arrivée [Tozeur] : "); String goal  = scanner.nextLine().trim();
        if (start.isEmpty()) start = "Tunis";
        if (goal.isEmpty())  goal  = "Tozeur";
        astar.setHeuristicType(HeuristicType.HAVERSINE);
        astar.search(start, goal, true).printSummary();
    }

    private static void printAnalyseCritique() {
        System.out.println("""

━━━ ANALYSE CRITIQUE ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
  Q1 — Best-First est-il optimal ?
       NON. Il suit h(n) sans tenir compte de g(n).

  Q2 — Quand fonctionne-t-il bien ?
       Quand l'heuristique est précise et le graphe est
       géographique (carte, GPS, navigation).

  Q3 — Rôle de l'heuristique ?
       Orienter la recherche vers le but.
       Bonne h(n) → moins de nœuds explorés.

  Q4 — Pourquoi A* améliore Best-First ?
       A* : f(n) = g(n) + h(n)
       → Combine coût réel + estimation.
       → Optimal si h(n) admissible (≤ coût réel).
        """);
    }

    private static void printTableauComparatif() {
        System.out.println("""

━━━ TABLEAU COMPARATIF ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
  ╔══════════════╦══════╦══════╦══════╦══════════════╦══════════════╗
  ║ Critère      ║ BFS  ║ DFS  ║ UCS  ║ Best-First   ║     A*       ║
  ╠══════════════╬══════╬══════╬══════╬══════════════╬══════════════╣
  ║ Tri par      ║ FIFO ║ LIFO ║ g(n) ║ h(n)         ║ f=g(n)+h(n)  ║
  ║ Utilise h(n) ║ Non  ║ Non  ║ Non  ║ Oui          ║ Oui          ║
  ║ Utilise g(n) ║ Non  ║ Non  ║ Oui  ║ Non          ║ Oui          ║
  ║ Optimal ?    ║ Oui* ║ Non  ║ Oui  ║ Non          ║ Oui**        ║
  ║ Complet ?    ║ Oui  ║ Non  ║ Oui  ║ Non          ║ Oui          ║
  ║ Informé ?    ║ Non  ║ Non  ║ Non  ║ Oui          ║ Oui          ║
  ╚══════════════╩══════╩══════╩══════╩══════════════╩══════════════╝
  * BFS optimal pour coûts uniformes seulement
  ** A* optimal si h(n) admissible (h(n) ≤ coût réel restant)
        """);
    }

    private static HeuristicType chooseHeuristic(String input) {
        return switch (input) {
            case "2" -> HeuristicType.EUCLIDEAN_APPROX;
            case "3" -> HeuristicType.ZERO;
            case "4" -> HeuristicType.MISLEADING;
            default  -> HeuristicType.HAVERSINE;
        };
    }

    private static void printBanner() {
        System.out.println("""
 ╔══════════════════════════════════════════════════════════╗
 ║      TP6 — Recherche Meilleur d'Abord (Best-First)       ║
 ║      Fondements de l'IA — GLSI2 — Semestre 4             ║
 ║      Enseignant : Mohamed Lassoued                        ║
 ╚══════════════════════════════════════════════════════════╝
        """);
    }

    private static void printMainMenu() {
        System.out.println("""

══════════ MENU PRINCIPAL ═════════════════════════════════
  [1]  Cas de base : Tunis → Tozeur
  [2]  Mauvaise heuristique (h=0)
  [3]  Comparaison UCS vs Best-First
  [4]  Heuristique trompeuse
  ── Bonus ────────────────────────────────────────────────
  [5]  Choix dynamique des villes
  [6]  Comparer plusieurs heuristiques
  [7]  Mode pas-à-pas
  [8]  Analyse critique
  [9]  Tableau comparatif BFS/DFS/UCS/Best-First
  [10] 🗺  Ouvrir la carte graphique (GUI)
  ── ⭐ A* (A-Star) ────────────────────────────────────────
  [11] A* : Tunis → Tozeur (Haversine)
  [12] A* : Choix dynamique des villes
  [13] A* vs Best-First vs UCS (tableau comparatif)
  [14] A* : Mode pas-à-pas
  [0]  Quitter
═══════════════════════════════════════════════════════════""");
        System.out.print("  Votre choix : ");
    }
}