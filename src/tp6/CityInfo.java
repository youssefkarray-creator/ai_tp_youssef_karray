package tp6;

public class CityInfo {

    private final String city;
    private final int    population;
    private final String capitalType; // "primary", "admin", or ""
    private final String adminName;   // gouvernorat

    public CityInfo(String city, int population, String capitalType, String adminName) {
        this.city        = city;
        this.population  = population;
        this.capitalType = capitalType;
        this.adminName   = adminName;
    }

    public String getCity()        { return city;        }
    public int    getPopulation()  { return population;  }
    public String getCapitalType() { return capitalType; }
    public String getAdminName()   { return adminName;   }

    /** Rayon du cercle sur la carte : proportionnel à la racine de la population. */
    public int getDisplayRadius() {
        if ("primary".equals(capitalType)) return 10;
        if ("admin".equals(capitalType))   return 7;
        int r = (int)(Math.sqrt(population) / 55);
        return Math.max(3, Math.min(r, 7));
    }
}