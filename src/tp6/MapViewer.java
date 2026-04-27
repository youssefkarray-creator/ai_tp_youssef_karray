package tp6;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
 
/**
 * MapViewer — Fenêtre graphique interactive
 * Algorithmes disponibles : Best-First Search, UCS, A* (A-Star)
 */
public class MapViewer extends JFrame {
 
    // ── Données ───────────────────────────────────────────────────────────────
    private final Graph                 graph;
    private final Map<String, double[]> coords;
    private final Map<String, CityInfo> cityInfos;
    private final BestFirstSearch       bfsSearcher;
    private final AStarSearch           astarSearcher;
 
    // ── Composants UI ─────────────────────────────────────────────────────────
    private MapPanel          mapPanel;
    private JComboBox<String> cmbStart, cmbGoal, cmbHeuristic, cmbAlgorithm;
    private JTextArea         txtResults;
    private JLabel            lblStatus;
    private JButton           btnSearch, btnCompare, btnClear;
 
    // ── Couleurs UI ───────────────────────────────────────────────────────────
    private static final Color BG_PANEL   = new Color(245, 247, 250);
    private static final Color BG_HEADER  = new Color( 30,  80, 160);
    private static final Color FG_HEADER  = Color.WHITE;
    private static final Color BTN_BLUE   = new Color( 40, 100, 200);
    private static final Color BTN_PURPLE = new Color(110,  40, 180);
    private static final Color BTN_GRAY   = new Color(100, 100, 110);
 
    // ── Labels algorithmes ────────────────────────────────────────────────────
    private static final String ALGO_BFS   = "Best-First Search";
    private static final String ALGO_UCS   = "UCS (Uniform Cost)";
    private static final String ALGO_ASTAR = "A* (A-Star)  ⭐";
 
    public MapViewer(Graph graph,
                     Map<String, double[]> coords,
                     Map<String, CityInfo>  cityInfos) {
        this.graph         = graph;
        this.coords        = coords;
        this.cityInfos     = cityInfos;
        this.bfsSearcher   = new BestFirstSearch(graph, HeuristicType.HAVERSINE);
        this.astarSearcher = new AStarSearch(graph, HeuristicType.HAVERSINE);
 
        setTitle("TP6 — Best-First & A* Search | Carte de la Tunisie");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(1160, 780));
        buildUI();
        pack();
        setLocationRelativeTo(null);
    }
 
    // ══════════════════════════════════════════════════════════════════════════
    //  Construction de l'interface
    // ══════════════════════════════════════════════════════════════════════════
 
    private void buildUI() {
        setLayout(new BorderLayout());
 
        // ── En-tête ───────────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_HEADER);
        header.setBorder(new EmptyBorder(10, 16, 10, 16));
 
        JLabel title = new JLabel("Best-First Search & A* — Carte des villes tunisiennes");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(FG_HEADER);
 
        JLabel sub = new JLabel("TP6 · GLSI 2 · Fondements de l'IA · 2025/2026   |   ⭐ A* intégré");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        sub.setForeground(new Color(200, 220, 255));
 
        header.add(title, BorderLayout.NORTH);
        header.add(sub,   BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);
 
        // ── Carte ─────────────────────────────────────────────────────────────
        mapPanel = new MapPanel(graph, coords, cityInfos);
        mapPanel.setPreferredSize(new Dimension(780, 700));
        add(mapPanel, BorderLayout.CENTER);
 
        // ── Panneau contrôle ──────────────────────────────────────────────────
        add(buildControlPanel(), BorderLayout.EAST);
 
        // ── Barre de statut ───────────────────────────────────────────────────
        lblStatus = new JLabel("  Prêt. Choisissez un algorithme, des villes, puis lancez.");
        lblStatus.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblStatus.setBorder(new EmptyBorder(4, 8, 4, 8));
        lblStatus.setBackground(new Color(230, 235, 245));
        lblStatus.setOpaque(true);
        add(lblStatus, BorderLayout.SOUTH);
    }
 
    private JPanel buildControlPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG_PANEL);
        panel.setBorder(new CompoundBorder(
            new MatteBorder(0, 1, 0, 0, Color.LIGHT_GRAY),
            new EmptyBorder(12, 12, 12, 12)));
        panel.setPreferredSize(new Dimension(295, 700));
 
        // ── Villes ────────────────────────────────────────────────────────────
        panel.add(sectionLabel("🏙  Villes"));
        panel.add(Box.createVerticalStrut(6));
        String[] cityList = buildCityList();
 
        panel.add(fieldLabel("Départ :"));
        cmbStart = new JComboBox<>(cityList);
        cmbStart.setSelectedItem("Tunis");
        styleCombo(cmbStart); panel.add(cmbStart);
        panel.add(Box.createVerticalStrut(8));
 
        panel.add(fieldLabel("Arrivée :"));
        cmbGoal = new JComboBox<>(cityList);
        cmbGoal.setSelectedItem("Tozeur");
        styleCombo(cmbGoal); panel.add(cmbGoal);
        panel.add(Box.createVerticalStrut(16));
 
        // ── Algorithme ────────────────────────────────────────────────────────
        panel.add(sectionLabel("🤖  Algorithme"));
        panel.add(Box.createVerticalStrut(6));
        cmbAlgorithm = new JComboBox<>(new String[]{ALGO_BFS, ALGO_UCS, ALGO_ASTAR});
        cmbAlgorithm.setSelectedItem(ALGO_ASTAR);
        styleCombo(cmbAlgorithm); panel.add(cmbAlgorithm);
        panel.add(Box.createVerticalStrut(14));
 
        // ── Heuristique ───────────────────────────────────────────────────────
        panel.add(sectionLabel("⚙  Heuristique"));
        panel.add(Box.createVerticalStrut(6));
        cmbHeuristic = new JComboBox<>(new String[]{
            "Haversine (vol d'oiseau)",
            "Euclidienne approchée",
            "Nulle  h=0",
            "Trompeuse (inversée)"
        });
        styleCombo(cmbHeuristic); panel.add(cmbHeuristic);
        panel.add(Box.createVerticalStrut(4));
 
        JLabel noteUCS = new JLabel("  ℹ UCS n'utilise pas l'heuristique.");
        noteUCS.setFont(new Font("SansSerif", Font.ITALIC, 10));
        noteUCS.setForeground(Color.GRAY);
        noteUCS.setAlignmentX(Component.LEFT_ALIGNMENT);
        noteUCS.setVisible(false);
        panel.add(noteUCS);
        panel.add(Box.createVerticalStrut(14));
 
        // Grise l'heuristique si UCS
        cmbAlgorithm.addActionListener(e -> {
            boolean isUCS = ALGO_UCS.equals(cmbAlgorithm.getSelectedItem());
            cmbHeuristic.setEnabled(!isUCS);
            noteUCS.setVisible(isUCS);
        });
 
        // ── Boutons ───────────────────────────────────────────────────────────
        panel.add(sectionLabel("▶  Lancer"));
        panel.add(Box.createVerticalStrut(8));
 
        btnSearch  = makeButton("🔍  Lancer la recherche",      BTN_BLUE);
        btnCompare = makeButton("📊  Comparer BFS / A* / UCS",  BTN_PURPLE);
        btnClear   = makeButton("✕  Effacer",                   BTN_GRAY);
 
        panel.add(btnSearch);  panel.add(Box.createVerticalStrut(6));
        panel.add(btnCompare); panel.add(Box.createVerticalStrut(6));
        panel.add(btnClear);   panel.add(Box.createVerticalStrut(16));
 
        // ── Zone résultats ────────────────────────────────────────────────────
        panel.add(sectionLabel("📋  Résultats"));
        panel.add(Box.createVerticalStrut(6));
 
        txtResults = new JTextArea(16, 24);
        txtResults.setEditable(false);
        txtResults.setFont(new Font("Monospaced", Font.PLAIN, 11));
        txtResults.setBackground(new Color(250, 250, 255));
        txtResults.setBorder(new EmptyBorder(6, 6, 6, 6));
 
        JScrollPane scroll = new JScrollPane(txtResults);
        scroll.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        scroll.setMaximumSize(new Dimension(271, 300));
        scroll.setPreferredSize(new Dimension(271, 290));
        panel.add(scroll);
 
        // ── Listeners ─────────────────────────────────────────────────────────
        btnSearch .addActionListener(e -> runSingleSearch());
        btnCompare.addActionListener(e -> runComparison());
        btnClear  .addActionListener(e -> {
            mapPanel.clearResult();
            txtResults.setText("");
            lblStatus.setText("  Carte réinitialisée.");
        });
 
        return panel;
    }
 
    // ══════════════════════════════════════════════════════════════════════════
    //  Recherche unique (algorithme sélectionné)
    // ══════════════════════════════════════════════════════════════════════════
 
    private void runSingleSearch() {
        String start = (String) cmbStart.getSelectedItem();
        String goal  = (String) cmbGoal.getSelectedItem();
        if (start == null || goal == null || start.equals(goal)) {
            lblStatus.setText("  ⚠ Choisissez deux villes différentes."); return;
        }
 
        String        algoName = (String) cmbAlgorithm.getSelectedItem();
        HeuristicType ht       = selectedHeuristic();
 
        lblStatus.setText("  ⏳ " + algoName + " : " + start + " → " + goal + " …");
        setButtonsEnabled(false);
 
        new SwingWorker<SearchResult, Void>() {
            @Override protected SearchResult doInBackground() {
                if (ALGO_UCS.equals(algoName)) {
                    return bfsSearcher.ucs(start, goal);
                } else if (ALGO_ASTAR.equals(algoName)) {
                    astarSearcher.setHeuristicType(ht);
                    return astarSearcher.search(start, goal, false);
                } else {
                    bfsSearcher.setHeuristicType(ht);
                    return bfsSearcher.search(start, goal, false);
                }
            }
            @Override protected void done() {
                try {
                    SearchResult r = get();
                    MapPanel.PathStyle style =
                        ALGO_ASTAR.equals(algoName) ? MapPanel.PathStyle.ASTAR :
                        ALGO_UCS  .equals(algoName) ? MapPanel.PathStyle.UCS   :
                                                      MapPanel.PathStyle.BFS;
                    mapPanel.showSearchResult(start, goal,
                        r.getPath(), r.getExploredOrder(), style);
 
                    String shortName = ALGO_UCS.equals(algoName)   ? "UCS"
                                     : ALGO_ASTAR.equals(algoName) ? "A* (" + ht.name() + ")"
                                     : "Best-First (" + ht.name() + ")";
                    displaySingleResult(r, shortName);
                    lblStatus.setText(r.isFound()
                        ? "  ✅ [" + shortName + "] " + String.join(" → ", r.getPath())
                          + "  (" + r.getTotalCost() + " km, " + r.getNodesExplored() + " nœuds)"
                        : "  ❌ Aucun chemin trouvé.");
                } catch (Exception ex) {
                    lblStatus.setText("  ❌ Erreur : " + ex.getMessage());
                } finally { setButtonsEnabled(true); }
            }
        }.execute();
    }
 
    // ══════════════════════════════════════════════════════════════════════════
    //  Comparaison des 3 algorithmes côte à côte sur la carte
    // ══════════════════════════════════════════════════════════════════════════
 
    private void runComparison() {
        String start = (String) cmbStart.getSelectedItem();
        String goal  = (String) cmbGoal.getSelectedItem();
        if (start == null || goal == null || start.equals(goal)) {
            lblStatus.setText("  ⚠ Choisissez deux villes différentes."); return;
        }
 
        HeuristicType ht = selectedHeuristic();
        lblStatus.setText("  ⏳ Comparaison BFS / A* / UCS en cours …");
        setButtonsEnabled(false);
 
        new SwingWorker<SearchResult[], Void>() {
            @Override protected SearchResult[] doInBackground() {
                bfsSearcher.setHeuristicType(ht);
                astarSearcher.setHeuristicType(ht);
                return new SearchResult[]{
                    bfsSearcher.search(start, goal, false),
                    astarSearcher.search(start, goal, false),
                    bfsSearcher.ucs(start, goal)
                };
            }
            @Override protected void done() {
                try {
                    SearchResult[] rs = get();
                    SearchResult rBFS = rs[0], rAS = rs[1], rUCS = rs[2];
 
                    mapPanel.showComparison(start, goal,
                        rBFS.getPath(), rBFS.getExploredOrder(),
                        rAS .getPath(), rAS .getExploredOrder(),
                        rUCS.getPath(), rUCS.getExploredOrder());
 
                    displayComparison(rBFS, rAS, rUCS, ht.name());
                    lblStatus.setText(String.format(
                        "  📊 BFS: %dkm/%dn  |  A*: %dkm/%dn  |  UCS: %dkm/%dn",
                        rBFS.getTotalCost(), rBFS.getNodesExplored(),
                        rAS .getTotalCost(), rAS .getNodesExplored(),
                        rUCS.getTotalCost(), rUCS.getNodesExplored()));
                } catch (Exception ex) {
                    lblStatus.setText("  ❌ Erreur : " + ex.getMessage());
                } finally { setButtonsEnabled(true); }
            }
        }.execute();
    }
 
    // ══════════════════════════════════════════════════════════════════════════
    //  Affichage texte
    // ══════════════════════════════════════════════════════════════════════════
 
    private void displaySingleResult(SearchResult r, String algo) {
        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════\n");
        sb.append("Algo : ").append(algo).append("\n");
        sb.append("═══════════════════════\n");
        if (r.isFound()) {
            sb.append("Chemin :\n");
            for (int i = 0; i < r.getPath().size(); i++) {
                if (i > 0) sb.append("  ↓\n");
                sb.append("  ").append(r.getPath().get(i)).append("\n");
            }
            sb.append("\nCoût total  : ").append(r.getTotalCost()).append(" km\n");
            sb.append("Nœuds expl. : ").append(r.getNodesExplored()).append("\n");
        } else {
            sb.append("❌ Aucun chemin trouvé\n");
        }
        sb.append("\nOrdre d'exploration :\n");
        sb.append(String.join(" → ", r.getExploredOrder()));
        txtResults.setText(sb.toString());
        txtResults.setCaretPosition(0);
    }
 
    private void displayComparison(SearchResult rBFS, SearchResult rAS,
                                    SearchResult rUCS, String hName) {
        StringBuilder sb = new StringBuilder();
        sb.append("╔══════════════════════════╗\n");
        sb.append("║   COMPARAISON DES ALGOS  ║\n");
        sb.append("║  Heuristique: ").append(String.format("%-11s", hName)).append("║\n");
        sb.append("╠══════════════════════════╣\n");
        appendBlock(sb, "🔵 Best-First", rBFS);
        appendBlock(sb, "⭐ A* (A-Star)", rAS);
        appendBlock(sb, "🟢 UCS",        rUCS);
        sb.append("╠══════════════════════════╣\n");
        sb.append("║  VERDICT                 ║\n");
        sb.append("╠══════════════════════════╣\n");
        boolean optimal = rAS.isFound() && rUCS.isFound()
                       && rAS.getTotalCost() == rUCS.getTotalCost();
        sb.append("║ A* optimal ? ").append(optimal ? "✅ OUI     " : "❌ NON     ").append("║\n");
        int minN = Math.min(rBFS.getNodesExplored(),
                   Math.min(rAS.getNodesExplored(), rUCS.getNodesExplored()));
        String best = rAS.getNodesExplored()  == minN ? "A*"
                    : rBFS.getNodesExplored() == minN ? "BFS" : "UCS";
        sb.append("║ + Efficace : ").append(String.format("%-13s", best)).append("║\n");
        sb.append("╚══════════════════════════╝\n");
        sb.append("\nLégende carte :\n");
        sb.append("  🔵 chemin BFS  (bleu)\n");
        sb.append("  🟣 chemin A*   (violet)\n");
        sb.append("  🟢 chemin UCS  (vert)\n");
        sb.append("  🟠 nœuds explorés (orange)\n");
        txtResults.setText(sb.toString());
        txtResults.setCaretPosition(0);
    }
 
    private void appendBlock(StringBuilder sb, String name, SearchResult r) {
        sb.append("╠══════════════════════════╣\n");
        sb.append("║ ").append(String.format("%-25s", name)).append("║\n");
        if (r.isFound()) {
            sb.append("║ Coût  : ").append(String.format("%-18s", r.getTotalCost() + " km")).append("║\n");
            sb.append("║ Nœuds : ").append(String.format("%-18s", r.getNodesExplored())).append("║\n");
        } else {
            sb.append("║ ❌ Pas de chemin          ║\n");
        }
    }
 
    // ══════════════════════════════════════════════════════════════════════════
    //  Utilitaires
    // ══════════════════════════════════════════════════════════════════════════
 
    private HeuristicType selectedHeuristic() {
        return switch (cmbHeuristic.getSelectedIndex()) {
            case 1  -> HeuristicType.EUCLIDEAN_APPROX;
            case 2  -> HeuristicType.ZERO;
            case 3  -> HeuristicType.MISLEADING;
            default -> HeuristicType.HAVERSINE;
        };
    }
 
    private void setButtonsEnabled(boolean b) {
        btnSearch.setEnabled(b);
        btnCompare.setEnabled(b);
    }
 
    private String[] buildCityList() {
        List<String> sorted = new ArrayList<>(graph.getCities());
        for (String c : coords.keySet())
            if (!sorted.contains(c)) sorted.add(c);
        Collections.sort(sorted);
        return sorted.toArray(new String[0]);
    }
 
    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setForeground(BG_HEADER);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }
 
    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.PLAIN, 11));
        l.setForeground(Color.DARK_GRAY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }
 
    private void styleCombo(JComboBox<String> c) {
        c.setFont(new Font("SansSerif", Font.PLAIN, 12));
        c.setMaximumSize(new Dimension(271, 28));
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setBackground(Color.WHITE);
    }
 
    private JButton makeButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setMaximumSize(new Dimension(271, 34));
        btn.setPreferredSize(new Dimension(271, 34));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(bg.brighter()); }
            public void mouseExited (MouseEvent e) { btn.setBackground(bg); }
        });
        return btn;
    }
 
    public static void open(Graph graph,
                             Map<String, double[]> coords,
                             Map<String, CityInfo>  cityInfos) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
            new MapViewer(graph, coords, cityInfos).setVisible(true);
        });
    }
}