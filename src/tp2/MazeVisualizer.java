package tp2;
import javax.swing.*;
import java.awt.*;
public class MazeVisualizer extends JPanel {
    private static final Color COLOR_WALL       = new Color(40,  40,  40);
    private static final Color COLOR_FREE       = new Color(255, 255, 255);
    private static final Color COLOR_START      = new Color(52,  152, 219);
    private static final Color COLOR_GOAL       = new Color(46,  204, 113);
    private static final Color COLOR_FINAL_PATH = new Color(39,  174, 96);
    private static final Color COLOR_VISITED    = new Color(174, 214, 241);
    private static final Color COLOR_TEXT       = new Color(0,   0,   0);
    private static final int CELL = 40;
    private char[][] grid;
    public MazeVisualizer(char[][] grid) {
        this.grid = grid;
        setPreferredSize(new Dimension(grid[0].length * CELL, grid.length * CELL));
        setBackground(COLOR_WALL);
    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
        for (int row = 0; row < grid.length; row++) {
            for (int col = 0; col < grid[0].length; col++) {
                char cell = grid[row][col];
                Color  fill  = COLOR_FREE;
                String label = null;
                switch (cell) {
                    case '#': fill = COLOR_WALL;       break;
                    case '.': fill = COLOR_FREE;       break;
                    case 'S': fill = COLOR_START;      label = "S"; break;
                    case 'G': fill = COLOR_GOAL;       label = "G"; break;
                    case '*': fill = COLOR_FINAL_PATH; break;
                    case 'o': fill = COLOR_VISITED;    break;
                    default:  fill = COLOR_FREE;       break;
                }
                int x = col * CELL;
                int y = row * CELL;
                g2.setColor(fill);
                g2.fillRect(x, y, CELL, CELL);
                g2.setColor(new Color(200, 200, 200, 60));
                g2.drawRect(x, y, CELL, CELL);
                if (label != null) {
                    g2.setColor(COLOR_TEXT);
                    g2.setFont(new Font("Arial", Font.BOLD, 16));
                    FontMetrics fm = g2.getFontMetrics();
                    int tx = x + (CELL - fm.stringWidth(label)) / 2;
                    int ty = y + (CELL - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString(label, tx, ty);
                }
            }
        }
    }
    public void refresh() {
        SwingUtilities.invokeLater(this::repaint);
    }
    public static MazeVisualizer show(char[][] grid, String title) {
        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        MazeVisualizer panel = new MazeVisualizer(grid);
        frame.add(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        return panel;
    }
}