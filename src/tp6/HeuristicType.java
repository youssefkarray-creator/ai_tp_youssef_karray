package tp6;

public enum HeuristicType {

    /** Distance à vol d'oiseau (formule de Haversine) — heuristique admissible */
    HAVERSINE("Distance à vol d'oiseau (Haversine)"),

    /** Distance euclidienne simplifiée sur les coordonnées brutes (non-admissible) */
    EUCLIDEAN_APPROX("Distance euclidienne approchée"),

    /** Heuristique nulle → Best-First se comporte comme BFS non-informé */
    ZERO("Heuristique nulle (h=0)"),

    /** Heuristique volontairement erronée : favorise les mauvaises villes */
    MISLEADING("Heuristique trompeuse (inversée)");

    private final String description;

    HeuristicType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}

