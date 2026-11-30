package page.graphics;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.List;

import page.graphics.geo.Cartesian;
import page.graphics.geo.GeoMath;
import page.graphics.geo.LatLon;
import page.graphics.geo.ViewTransform;

/**
 * Lat/lon grid over the current geographic span.
 * Lines are spaced by {@link GraphicsSceneState#getGridStepDeg()} and labelled in decimal degrees.
 */
public class GridLayer implements Layer {

    private static final Color LINE = new Color(70, 90, 110);
    private static final Color LABEL = new Color(150, 160, 170);
    private static final Font FONT = new Font("Dialog", Font.PLAIN, 11);

    public String getId() {
        return LayerVisibility.GRID;
    }

    public void paint(Graphics2D g, int width, int height, GraphicsSceneState scene) {
        ViewTransform tx = new ViewTransform(scene.getCentre(), scene.getRangeNm(), width, height);
        ViewTransform.LatLonBounds bounds = tx.bounds();
        double step = scene.getGridStepDeg();
        if (step <= 0) {
            step = 0.25;
        }

        g.setFont(FONT);
        g.setColor(LINE);

        double minLat = floorToStep(bounds.getMinLat(), step);
        double maxLat = bounds.getMaxLat();
        double minLon = floorToStep(bounds.getMinLon(), step);
        double maxLon = bounds.getMaxLon();

        for (double lat = minLat; lat <= maxLat + step * 0.5; lat += step) {
            /* Constant lat is constant northing → full-width horizontal span. */
            Cartesian mid = GeoMath.toCartesian(new LatLon(lat, scene.getCentre().getLonDeg()),
                    scene.getCentre());
            int y = tx.toScreenY(mid);
            g.setColor(LINE);
            g.drawLine(0, y, width, y);
            g.setColor(LABEL);
            g.drawString(formatDeg(lat), 6, y - 2);
        }

        for (double lon = minLon; lon <= maxLon + step * 0.5; lon += step) {
            /* Constant lon is constant easting → full-height vertical span. */
            Cartesian mid = GeoMath.toCartesian(new LatLon(scene.getCentre().getLatDeg(), lon),
                    scene.getCentre());
            int x = tx.toScreenX(mid);
            g.setColor(LINE);
            g.drawLine(x, 0, x, height);
            g.setColor(LABEL);
            g.drawString(formatDeg(lon), x + 2, height - 6);
        }
    }

    public void collectSelectables(List<Selectable> out, GraphicsSceneState scene) {
        /* Grid is not selectable. */
    }

    private static double floorToStep(double value, double step) {
        return Math.floor(value / step) * step;
    }

    private static String formatDeg(double deg) {
        double scaled = Math.round(deg * 1000.0) / 1000.0;
        return Double.toString(scaled);
    }
}
