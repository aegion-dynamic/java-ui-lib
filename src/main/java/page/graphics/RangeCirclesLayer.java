package page.graphics;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.List;

import page.graphics.geo.Cartesian;
import page.graphics.geo.DistanceUnit;
import page.graphics.geo.ViewTransform;

/**
 * Fixed range rings about view centre (default 9, 18, 27 Nm).
 * Each ring is labelled on the horizontal through the ship.
 * Labels use the scene display unit (values stored in Nm).
 */
public class RangeCirclesLayer implements Layer {

    private static final Color RING = new Color(70, 140, 200);
    private static final Color RANGE_LINE = new Color(200, 200, 204);
    private static final Color LABEL = new Color(230, 230, 234);
    private static final Font FONT = new Font("Dialog", Font.PLAIN, 12);

    public String getId() {
        return LayerVisibility.RANGE_CIRCLES;
    }

    public void paint(Graphics2D g, int width, int height, GraphicsSceneState scene) {
        ViewTransform tx = new ViewTransform(scene.getCentre(), scene.getRangeNm(), width, height);
        DistanceUnit unit = scene.getDisplayUnit();
        double[] rings = scene.getRangeRingsNm();
        if (rings == null || rings.length == 0) {
            rings = GraphicsSceneState.RANGE_RING_NM;
        }
        int cx = tx.centreX();
        int cy = tx.centreY();

        g.setColor(RANGE_LINE);
        g.setStroke(new BasicStroke(1.5f));
        g.drawLine(0, cy, width, cy);

        g.setFont(FONT);
        for (int i = 0; i < rings.length; i++) {
            double rNm = rings[i];
            if (rNm <= 0) {
                continue;
            }
            int rPx = (int) Math.round(rNm * tx.getPixelsPerNm());
            g.setColor(RING);
            g.setStroke(new BasicStroke(1f));
            g.drawOval(cx - rPx, cy - rPx, rPx * 2, rPx * 2);

            /* Label on the horizontal line at the ring (east of ship). */
            Cartesian labelAt = new Cartesian(rNm, 0);
            int lx = tx.toScreenX(labelAt);
            int ly = cy - 4;
            g.setColor(LABEL);
            g.drawString(unit.format(rNm), lx + 4, ly);
        }
    }

    public void collectSelectables(List<Selectable> out, GraphicsSceneState scene) {
        /* Stub: no selectables yet. */
    }
}
