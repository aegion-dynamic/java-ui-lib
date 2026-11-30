package page.graphics;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

import page.graphics.geo.Cartesian;
import page.graphics.geo.CatmullRom;
import page.graphics.geo.GeoMath;
import page.graphics.geo.LatLon;
import page.graphics.geo.ViewTransform;

/**
 * Torpedo trail drawn as a Catmull-Rom spline through scene lat/lon control points.
 */
public class TorpedoTrailLayer implements Layer {

    private static final Color TRAIL = new Color(220, 120, 80);
    private static final int SAMPLES = 16;

    public String getId() {
        return LayerVisibility.TORPEDO_TRAIL;
    }

    public void paint(Graphics2D g, int width, int height, GraphicsSceneState scene) {
        LatLon[] points = scene.getTrailPoints();
        if (points == null || points.length < 2) {
            return;
        }
        ViewTransform tx = new ViewTransform(scene.getCentre(), scene.getRangeNm(), width, height);
        Cartesian[] controls = new Cartesian[points.length];
        for (int i = 0; i < points.length; i++) {
            controls[i] = GeoMath.toCartesian(points[i], scene.getCentre());
        }
        List<Cartesian> samples = CatmullRom.sample(controls, SAMPLES);
        if (samples.size() < 2) {
            return;
        }
        g.setColor(TRAIL);
        g.setStroke(new BasicStroke(2f));
        for (int i = 1; i < samples.size(); i++) {
            Cartesian a = samples.get(i - 1);
            Cartesian b = samples.get(i);
            g.drawLine(tx.toScreenX(a), tx.toScreenY(a), tx.toScreenX(b), tx.toScreenY(b));
        }
    }

    public void collectSelectables(List<Selectable> out, GraphicsSceneState scene) {
        /* Stub: trail pick targets come later. */
    }
}
