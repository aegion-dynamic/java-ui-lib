package page.graphics;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

/**
 * Stub range-rings layer.
 */
public class RangeCirclesLayer implements Layer {

    private static final Color RING = new Color(70, 140, 200);

    public String getId() {
        return LayerVisibility.RANGE_CIRCLES;
    }

    public void paint(Graphics2D g, int width, int height, GraphicsSceneState scene) {
        int cx = width / 2;
        int cy = height / 2;
        int max = Math.min(width, height) / 2 - 8;
        g.setColor(RING);
        for (int r = 40; r <= max; r += 40) {
            g.drawOval(cx - r, cy - r, r * 2, r * 2);
        }
        g.drawString("RangeCirclesLayer", 8, 32);
    }

    public void collectSelectables(List<Selectable> out, GraphicsSceneState scene) {
        /* Stub: no selectables yet. */
    }
}
