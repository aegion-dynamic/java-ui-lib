package page.graphics;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

/**
 * Stub PPI grid layer.
 */
public class GridLayer implements Layer {

    private static final Color LINE = new Color(70, 90, 110);
    private static final Color LABEL = new Color(130, 140, 150);

    public String getId() {
        return LayerVisibility.GRID;
    }

    public void paint(Graphics2D g, int width, int height, GraphicsSceneState scene) {
        g.setColor(LINE);
        int step = 40;
        for (int x = 0; x < width; x += step) {
            g.drawLine(x, 0, x, height);
        }
        for (int y = 0; y < height; y += step) {
            g.drawLine(0, y, width, y);
        }
        g.setColor(LABEL);
        g.drawString("GridLayer", 8, 16);
    }

    public void collectSelectables(List<Selectable> out, GraphicsSceneState scene) {
        /* Stub: no selectables yet. */
    }
}
