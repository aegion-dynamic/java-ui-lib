package page.graphics;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.util.List;

import page.graphics.geo.Cartesian;
import page.graphics.geo.PolarMath;
import page.graphics.geo.ViewTransform;

/**
 * Two baffle wedges directly behind ship course:
 * green from relative {@code 180 - delta} to {@code 180},
 * red from {@code 180} to {@code 180 + delta}
 * ({@link GraphicsSceneState#BAFFLE_DELTA_DEG}).
 */
public class BaffleLayer implements Layer {

    private static final Color GREEN_FILL = new Color(46, 168, 74, 100);
    private static final Color GREEN_EDGE = new Color(46, 168, 74);
    private static final Color RED_FILL = new Color(210, 60, 60, 100);
    private static final Color RED_EDGE = new Color(210, 60, 60);
    private static final int ARC_STEPS = 16;

    public String getId() {
        return LayerVisibility.BAFFLE;
    }

    public void paint(Graphics2D g, int width, int height, GraphicsSceneState scene) {
        ViewTransform tx = new ViewTransform(scene.getCentre(), scene.getRangeNm(), width, height);
        double course = scene.getCourseDeg();
        double delta = GraphicsSceneState.BAFFLE_DELTA_DEG;
        double stern = course + 180.0;
        double radiusNm = scene.getRangeNm() * 0.85;

        /* 180 - delta → 180 (relative): green. */
        fillWedge(g, tx, stern - delta, stern, radiusNm, GREEN_FILL, GREEN_EDGE);
        /* 180 → 180 + delta (relative): red. */
        fillWedge(g, tx, stern, stern + delta, radiusNm, RED_FILL, RED_EDGE);
    }

    private static void fillWedge(Graphics2D g, ViewTransform tx,
            double bearingStartDeg, double bearingEndDeg, double radiusNm,
            Color fill, Color edge) {
        int cx = tx.centreX();
        int cy = tx.centreY();
        Polygon poly = new Polygon();
        poly.addPoint(cx, cy);
        for (int i = 0; i <= ARC_STEPS; i++) {
            double t = (double) i / (double) ARC_STEPS;
            double bearing = bearingStartDeg + (bearingEndDeg - bearingStartDeg) * t;
            Cartesian p = PolarMath.toCartesian(radiusNm, bearing);
            poly.addPoint(tx.toScreenX(p), tx.toScreenY(p));
        }
        g.setColor(fill);
        g.fillPolygon(poly);
        g.setColor(edge);
        g.drawPolygon(poly);
    }

    public void collectSelectables(List<Selectable> out, GraphicsSceneState scene) {
        /* Stub: no selectables yet. */
    }
}
