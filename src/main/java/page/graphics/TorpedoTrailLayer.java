package page.graphics;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

/**
 * Stub torpedo trail layer.
 */
public class TorpedoTrailLayer implements Layer {

    private static final Color TRAIL = new Color(220, 120, 80);

    public String getId() {
        return LayerVisibility.TORPEDO_TRAIL;
    }

    public void paint(Graphics2D g, int width, int height, GraphicsSceneState scene) {
        int cx = width / 2;
        int cy = height / 2;
        g.setColor(TRAIL);
        g.setStroke(new BasicStroke(2f));
        g.drawLine(cx, cy, cx + Math.min(120, width / 4), cy - Math.min(80, height / 5));
        g.drawString("TorpedoTrailLayer", 8, 64);
    }

    public void collectSelectables(List<Selectable> out, GraphicsSceneState scene) {
        /* Stub: no selectables yet. */
    }
}
