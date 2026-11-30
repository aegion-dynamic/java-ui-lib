package page.graphics;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

/**
 * Stub baffle sector layer.
 */
public class BaffleLayer implements Layer {

    private static final Color FILL = new Color(90, 90, 50, 80);
    private static final Color EDGE = new Color(180, 180, 90);

    public String getId() {
        return LayerVisibility.BAFFLE;
    }

    public void paint(Graphics2D g, int width, int height, GraphicsSceneState scene) {
        int cx = width / 2;
        int cy = height / 2;
        int r = Math.min(width, height) / 3;
        g.setColor(FILL);
        g.fillArc(cx - r, cy - r, r * 2, r * 2, 210, 60);
        g.setColor(EDGE);
        g.drawArc(cx - r, cy - r, r * 2, r * 2, 210, 60);
        g.drawString("BaffleLayer", 8, 48);
    }

    public void collectSelectables(List<Selectable> out, GraphicsSceneState scene) {
        /* Stub: no selectables yet. */
    }
}
