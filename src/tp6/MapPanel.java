package tp6;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;
 
/**
 * MapPanel — Panneau de dessin de la carte tunisienne.
 *
 * Nouveautés A* :
 *   • PathStyle : chaque algorithme a sa propre couleur de chemin
 *       BFS  → bleu
 *       A*   → violet
 *       UCS  → vert
 *   • showComparison() : affiche les 3 chemins simultanément
 *   • La légende s'adapte dynamiquement au mode affiché
 */
public class MapPanel extends JPanel {
 
    // ── Enum : style de chemin ────────────────────────────────────────────────
    public enum PathStyle { BFS, ASTAR, UCS }
 
    // ── Calibration GPS → pixels ──────────────────────────────────────────────
    private static final double MAP_NORTH = 38.30;
    private static final double MAP_SOUTH = 29.90;
    private static final double MAP_WEST  =  6.90;
    private static final double MAP_EAST  = 12.60;
    private static final int    IMG_W     =  960;
    private static final int    IMG_H     = 1886;
 
    // ── Données ───────────────────────────────────────────────────────────────
    private final Graph                 graph;
    private final Map<String, double[]> coords;
    private final Map<String, CityInfo> cityInfos;
 
    // ── État affiché ──────────────────────────────────────────────────────────
    private String       startCity     = null;
    private String       goalCity      = null;
    // Mode simple (un algo)
    private List<String> searchPath    = null;
    private List<String> exploredNodes = null;
    private PathStyle    pathStyle     = PathStyle.ASTAR;
    // Mode comparaison (3 algos)
    private boolean      comparisonMode = false;
    private List<String> pathBFS, exploredBFS;
    private List<String> pathAS,  exploredAS;
    private List<String> pathUCS, exploredUCS;
 
    // ── Image de fond ─────────────────────────────────────────────────────────
    private BufferedImage mapImage = null;
 
    // ── Couleurs fixes ────────────────────────────────────────────────────────
    private static final Color CLR_ROAD     = new Color(180, 180, 180, 120);
    private static final Color CLR_CITY     = new Color( 70, 130, 180);
    private static final Color CLR_CAPITAL  = new Color(200,  50,  50);
    private static final Color CLR_ADMIN    = new Color(100,  60, 160);
    private static final Color CLR_EXPLORED = new Color(255, 165,   0, 180);
    private static final Color CLR_START    = new Color(  0, 100, 220);
    private static final Color CLR_GOAL     = new Color(220,  40,  40);
    private static final Color CLR_LABEL    = new Color( 20,  20,  60);
 
    // ── Couleurs des chemins (un par algo) ────────────────────────────────────
    private static final Color CLR_PATH_BFS  = new Color( 30, 120, 220, 230); // bleu
    private static final Color CLR_PATH_AS   = new Color(130,  30, 200, 230); // violet
    private static final Color CLR_PATH_UCS  = new Color( 30, 170,  60, 230); // vert
 
    public MapPanel(Graph graph,
                    Map<String, double[]> coords,
                    Map<String, CityInfo>  cityInfos) {
        this.graph     = graph;
        this.coords    = coords;
        this.cityInfos = cityInfos;
        loadMapImage();
        setPreferredSize(new Dimension(800, 700));
        setBackground(new Color(173, 216, 230));
    }
 
    // ── Chargement image ──────────────────────────────────────────────────────
 
    private void loadMapImage() {
        String[] paths = { "resources/tunisia_map.png", "tunisia_map.png",
                           "../resources/tunisia_map.png" };
        for (String path : paths) {
            File f = new File(path);
            if (f.exists()) {
                try { mapImage = ImageIO.read(f); return; }
                catch (IOException ignored) {}
            }
        }
        try (InputStream is = getClass().getResourceAsStream("/tunisia_map.png")) {
            if (is != null) mapImage = ImageIO.read(is);
        } catch (IOException ignored) {}
    }
 
    // ── API publique ──────────────────────────────────────────────────────────
 
    /** Affiche le résultat d'un seul algorithme. */
    public void showSearchResult(String start, String goal,
                                  List<String> path, List<String> explored,
                                  PathStyle style) {
        this.startCity      = start;
        this.goalCity       = goal;
        this.searchPath     = path;
        this.exploredNodes  = explored;
        this.pathStyle      = style;
        this.comparisonMode = false;
        repaint();
    }
 
    /** Affiche les 3 chemins simultanément (mode comparaison). */
    public void showComparison(String start, String goal,
                                List<String> pBFS, List<String> eBFS,
                                List<String> pAS,  List<String> eAS,
                                List<String> pUCS, List<String> eUCS) {
        this.startCity      = start;
        this.goalCity       = goal;
        this.pathBFS        = pBFS; this.exploredBFS = eBFS;
        this.pathAS         = pAS;  this.exploredAS  = eAS;
        this.pathUCS        = pUCS; this.exploredUCS = eUCS;
        this.comparisonMode = true;
        repaint();
    }
 
    public void clearResult() {
        startCity = goalCity = null;
        searchPath = exploredNodes = null;
        pathBFS = exploredBFS = pathAS = exploredAS = pathUCS = exploredUCS = null;
        comparisonMode = false;
        repaint();
    }
 
    // ── Conversions GPS → pixel ───────────────────────────────────────────────
 
    private double[] gpsToImagePx(double lat, double lon) {
        double x = (lon - MAP_WEST)  / (MAP_EAST  - MAP_WEST)  * IMG_W;
        double y = (MAP_NORTH - lat) / (MAP_NORTH - MAP_SOUTH) * IMG_H;
        return new double[]{x, y};
    }
 
    private int[] imagePxToPanel(double imgX, double imgY, int W, int H) {
        double scale = Math.min((double) W / IMG_W, (double) H / IMG_H);
        int offX = (int)((W - IMG_W * scale) / 2);
        int offY = (int)((H - IMG_H * scale) / 2);
        return new int[]{ (int)(offX + imgX * scale), (int)(offY + imgY * scale) };
    }
 
    private int[] gpsToPanel(double lat, double lon, int W, int H) {
        double[] img = gpsToImagePx(lat, lon);
        return imagePxToPanel(img[0], img[1], W, H);
    }
 
    // ── Rendu principal ───────────────────────────────────────────────────────
 
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,   RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
 
        int W = getWidth(), H = getHeight();
 
        // 1. Fond carte
        if (mapImage != null) {
            double scale = Math.min((double) W / IMG_W, (double) H / IMG_H);
            int dw = (int)(IMG_W * scale), dh = (int)(IMG_H * scale);
            g2.drawImage(mapImage, (W - dw) / 2, (H - dh) / 2, dw, dh, null);
        }
 
        // 2. Routes grises
        drawRoads(g2, W, H);
 
        if (comparisonMode) {
            paintComparison(g2, W, H);
        } else {
            paintSingle(g2, W, H);
        }
 
        // 5. Toutes les villes (points)
        drawCities(g2, W, H);
 
        // 6. Départ / But
        if (startCity != null) drawHighlight(g2, startCity, CLR_START, 16, W, H);
        if (goalCity  != null) drawHighlight(g2, goalCity,  CLR_GOAL,  16, W, H);
 
        // 7. Légende
        drawLegend(g2, W, H);
    }
 
    // ── Mode simple ───────────────────────────────────────────────────────────
 
    private void paintSingle(Graphics2D g2, int W, int H) {
        // Nœuds explorés (orange)
        if (exploredNodes != null) {
            for (String city : exploredNodes) {
                if (searchPath != null && searchPath.contains(city)) continue;
                drawHighlight(g2, city, CLR_EXPLORED, 13, W, H);
            }
        }
        // Chemin
        if (searchPath != null && searchPath.size() > 1) {
            Color c = pathColor(pathStyle);
            drawPath(g2, searchPath, c, 3.5f, W, H);
        }
    }
 
    // ── Mode comparaison ──────────────────────────────────────────────────────
 
    private void paintComparison(Graphics2D g2, int W, int H) {
        // Nœuds explorés : union des 3 (orange léger)
        Set<String> allExplored = new HashSet<>();
        if (exploredBFS != null) allExplored.addAll(exploredBFS);
        if (exploredAS  != null) allExplored.addAll(exploredAS);
        if (exploredUCS != null) allExplored.addAll(exploredUCS);
 
        Set<String> allPaths = new HashSet<>();
        if (pathBFS != null) allPaths.addAll(pathBFS);
        if (pathAS  != null) allPaths.addAll(pathAS);
        if (pathUCS != null) allPaths.addAll(pathUCS);
 
        for (String city : allExplored) {
            if (allPaths.contains(city)) continue;
            drawHighlight(g2, city, CLR_EXPLORED, 11, W, H);
        }
 
        // Chemins dans l'ordre BFS → UCS → A* (A* au-dessus)
        if (pathBFS != null && pathBFS.size() > 1)
            drawPath(g2, pathBFS, CLR_PATH_BFS, 2.5f, W, H);
        if (pathUCS != null && pathUCS.size() > 1)
            drawPath(g2, pathUCS, CLR_PATH_UCS, 2.5f, W, H);
        if (pathAS  != null && pathAS .size() > 1)
            drawPath(g2, pathAS,  CLR_PATH_AS,  3.5f, W, H);   // A* plus épais
    }
 
    // ── Dessin routes ─────────────────────────────────────────────────────────
 
    private void drawRoads(Graphics2D g2, int W, int H) {
        g2.setStroke(new BasicStroke(1.2f));
        g2.setColor(CLR_ROAD);
        Set<String> drawn = new HashSet<>();
        for (String city : graph.getCities()) {
            if (!coords.containsKey(city)) continue;
            double[] c1 = coords.get(city);
            for (Edge e : graph.getNeighbors(city)) {
                String nb  = e.getDestination();
                String key = city.compareTo(nb) < 0 ? city + "|" + nb : nb + "|" + city;
                if (drawn.contains(key) || !coords.containsKey(nb)) continue;
                drawn.add(key);
                double[] c2 = coords.get(nb);
                int[] p1 = gpsToPanel(c1[0], c1[1], W, H);
                int[] p2 = gpsToPanel(c2[0], c2[1], W, H);
                g2.drawLine(p1[0], p1[1], p2[0], p2[1]);
            }
        }
    }
 
    // ── Dessin chemin ─────────────────────────────────────────────────────────
 
    private void drawPath(Graphics2D g2, List<String> path,
                           Color color, float stroke, int W, int H) {
        g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(color);
        for (int i = 0; i < path.size() - 1; i++) {
            String a = path.get(i), b = path.get(i + 1);
            if (!coords.containsKey(a) || !coords.containsKey(b)) continue;
            double[] ca = coords.get(a), cb = coords.get(b);
            int[] pa = gpsToPanel(ca[0], ca[1], W, H);
            int[] pb = gpsToPanel(cb[0], cb[1], W, H);
            g2.drawLine(pa[0], pa[1], pb[0], pb[1]);
            drawArrow(g2, pa[0], pa[1], pb[0], pb[1]);
        }
        // Points sur le chemin
        Color dot = new Color(color.getRed(), color.getGreen(), color.getBlue());
        for (String city : path) drawHighlight(g2, city, dot, 10, W, H);
    }
 
    private void drawArrow(Graphics2D g2, int x1, int y1, int x2, int y2) {
        double angle  = Math.atan2(y2 - y1, x2 - x1);
        int mx = (x1 + x2) / 2, my = (y1 + y2) / 2;
        int len = 7;
        double spread = Math.PI / 7;
        g2.fillPolygon(
            new int[]{ mx,
                (int)(mx - len * Math.cos(angle - spread)),
                (int)(mx - len * Math.cos(angle + spread)) },
            new int[]{ my,
                (int)(my - len * Math.sin(angle - spread)),
                (int)(my - len * Math.sin(angle + spread)) }, 3);
    }
 
    // ── Dessin villes ─────────────────────────────────────────────────────────
 
    private void drawCities(Graphics2D g2, int W, int H) {
        Font plain = new Font("SansSerif", Font.PLAIN, 9);
        Font bold  = new Font("SansSerif", Font.BOLD,  10);
        for (String city : coords.keySet()) {
            if (city.equals(startCity) || city.equals(goalCity)) continue;
            double[] c = coords.get(city);
            int[] p = gpsToPanel(c[0], c[1], W, H);
            CityInfo info = cityInfos.get(city);
            Color color;
            int r;
            if (info != null && "primary".equals(info.getCapitalType())) {
                color = CLR_CAPITAL; r = info.getDisplayRadius();
            } else if (info != null && "admin".equals(info.getCapitalType())) {
                color = CLR_ADMIN; r = info.getDisplayRadius();
            } else {
                color = CLR_CITY; r = info != null ? info.getDisplayRadius() : 3;
            }
            g2.setColor(Color.WHITE);
            g2.fillOval(p[0] - r, p[1] - r, r * 2, r * 2);
            g2.setColor(color);
            g2.fillOval(p[0] - r + 1, p[1] - r + 1, r * 2 - 2, r * 2 - 2);
            boolean inGraph = graph.hasCity(city);
            boolean isAdmin = info != null && !info.getCapitalType().isEmpty();
            if (inGraph || isAdmin) {
                g2.setFont(isAdmin ? bold : plain);
                g2.setColor(CLR_LABEL);
                g2.drawString(city, p[0] + r + 2, p[1] + 4);
            }
        }
    }
 
    private void drawHighlight(Graphics2D g2, String city, Color color,
                                int size, int W, int H) {
        if (!coords.containsKey(city)) return;
        double[] c = coords.get(city);
        int[] p = gpsToPanel(c[0], c[1], W, H);
        int r = size / 2;
        // Halo
        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 55));
        g2.fillOval(p[0] - r - 4, p[1] - r - 4, (r + 4) * 2, (r + 4) * 2);
        g2.setColor(Color.WHITE);
        g2.fillOval(p[0] - r, p[1] - r, r * 2, r * 2);
        g2.setColor(color);
        g2.fillOval(p[0] - r + 1, p[1] - r + 1, r * 2 - 2, r * 2 - 2);
        g2.setFont(new Font("SansSerif", Font.BOLD, 10));
        g2.setColor(CLR_LABEL);
        g2.drawString(city, p[0] + r + 3, p[1] + 4);
    }
 
    // ── Légende ───────────────────────────────────────────────────────────────
 
    private void drawLegend(Graphics2D g2, int W, int H) {
        List<Object[]> items = new ArrayList<>();
        items.add(new Object[]{ CLR_CAPITAL,  "Capitale" });
        items.add(new Object[]{ CLR_ADMIN,    "Chef-lieu" });
        items.add(new Object[]{ CLR_CITY,     "Autre ville" });
        items.add(new Object[]{ CLR_START,    "Départ" });
        items.add(new Object[]{ CLR_GOAL,     "Arrivée" });
        items.add(new Object[]{ CLR_EXPLORED, "Nœud exploré" });
 
        if (comparisonMode) {
            items.add(new Object[]{ CLR_PATH_BFS, "Chemin Best-First" });
            items.add(new Object[]{ CLR_PATH_AS,  "Chemin A* ⭐" });
            items.add(new Object[]{ CLR_PATH_UCS, "Chemin UCS" });
        } else {
            items.add(new Object[]{ pathColor(pathStyle), "Chemin trouvé" });
        }
 
        int lh = 18;
        int boxH = 20 + items.size() * lh;
        int x = 10, y = H - boxH - 10;
 
        g2.setColor(new Color(255, 255, 255, 210));
        g2.fillRoundRect(x - 5, y - 15, 200, boxH + 10, 10, 10);
        g2.setColor(Color.LIGHT_GRAY);
        g2.drawRoundRect(x - 5, y - 15, 200, boxH + 10, 10, 10);
 
        g2.setFont(new Font("SansSerif", Font.BOLD, 10));
        g2.setColor(Color.DARK_GRAY);
        g2.drawString("Légende", x + 70, y);
 
        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        for (Object[] item : items) {
            g2.setColor((Color) item[0]);
            g2.fillOval(x, y + 4, 10, 10);
            g2.setColor(Color.DARK_GRAY);
            g2.drawString((String) item[1], x + 15, y + 13);
            y += lh;
        }
    }
 
    // ── Utilitaire couleur ────────────────────────────────────────────────────
 
    private Color pathColor(PathStyle style) {
        return switch (style) {
            case BFS   -> CLR_PATH_BFS;
            case ASTAR -> CLR_PATH_AS;
            case UCS   -> CLR_PATH_UCS;
        };
    }
}