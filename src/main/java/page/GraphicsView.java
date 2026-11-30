package page;

import java.awt.Color;
import java.awt.Graphics;

import javax.swing.JPanel;

/**
 * Low-level graphics surface for the Eng dark area.
 * Fills itself with a dark checkerboard; later draw APIs can build on this panel.
 */
public class GraphicsView extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final int TILE = 32;
    private static final Color DARK_A = new Color(28, 28, 30);
    private static final Color DARK_B = new Color(40, 40, 44);

    public GraphicsView() {
        setOpaque(true);
        setBackground(DARK_A);
    }

    /** Paints the checkerboard across the full component bounds. */
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        int width = getWidth();
        int height = getHeight();
        for (int y = 0; y < height; y += TILE) {
            for (int x = 0; x < width; x += TILE) {
                boolean light = ((x / TILE) + (y / TILE)) % 2 == 0;
                graphics.setColor(light ? DARK_A : DARK_B);
                graphics.fillRect(x, y, TILE, TILE);
            }
        }
    }
}
