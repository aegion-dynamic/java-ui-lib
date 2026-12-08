package com.ecs.display.plot;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.List;

import com.ecs.display.plot.geo.Cartesian;
import com.ecs.display.plot.geo.GeoMath;
import com.ecs.display.plot.geo.LatLon;
import com.ecs.display.plot.geo.ViewTransform;
import com.ecs.display.plot.log.PlotFields;
import com.ecs.display.plot.log.PlotLog;

/**
 * Lat/lon grid layer. Drawing is a pure static function of transform and geographic inputs.
 */
public class GridLayer implements Layer {

    private static final Color LINE = new Color(70, 90, 110);
    private static final Color LABEL = new Color(150, 160, 170);
    private static final Font FONT = new Font("Dialog", Font.PLAIN, 11);

    public String getId() {
        return LayerVisibility.GRID;
    }

    public void paint(Graphics2D g, int width, int height, GraphicsSceneState scene) {
        if (!PlotLog.requireNonNull("GridLayer", "scene", scene)) {
            return;
        }
        if (scene.getCentre() == null) {
            PlotLog.missing("GridLayer", "centre", PlotFields.scene(scene));
            return;
        }
        ViewTransform tx = new ViewTransform(scene.getCentre(), scene.worldRangeNm(), width, height);
        Graphics2D local = (Graphics2D) g.create();
        paintGrid(local, tx, scene.getCentre(), scene.getGridStepDeg(), width, height);
        local.dispose();
    }

    /** Pure: draws lat/lon lines and decimal-degree labels. */
    public static void paintGrid(Graphics2D g, ViewTransform tx, LatLon centre,
            double gridStepDeg, int width, int height) {
        if (!PlotLog.requireNonNull("GridLayer.paintGrid", "tx", tx)) {
            return;
        }
        if (!PlotLog.requireNonNull("GridLayer.paintGrid", "centre", centre)) {
            return;
        }
        double step = gridStepDeg <= 0 ? 0.25 : gridStepDeg;
        ViewTransform.LatLonBounds bounds = tx.bounds();
        double minLat = floorToStep(bounds.getMinLat(), step);
        double maxLat = bounds.getMaxLat();
        double minLon = floorToStep(bounds.getMinLon(), step);
        double maxLon = bounds.getMaxLon();

        g.setFont(FONT);
        for (double lat = minLat; lat <= maxLat + step * 0.5; lat += step) {
            Cartesian mid = GeoMath.toCartesian(new LatLon(lat, centre.getLonDeg()), centre);
            int y = tx.toScreenY(mid);
            g.setColor(LINE);
            g.drawLine(0, y, width, y);
            g.setColor(LABEL);
            g.drawString(formatDeg(lat), 6, y - 2);
        }
        for (double lon = minLon; lon <= maxLon + step * 0.5; lon += step) {
            Cartesian mid = GeoMath.toCartesian(new LatLon(centre.getLatDeg(), lon), centre);
            int x = tx.toScreenX(mid);
            g.setColor(LINE);
            g.drawLine(x, 0, x, height);
            g.setColor(LABEL);
            g.drawString(formatDeg(lon), x + 2, height - 6);
        }
    }

    private static double floorToStep(double value, double step) {
        return Math.floor(value / step) * step;
    }

    private static String formatDeg(double deg) {
        double scaled = Math.round(deg * 1000.0) / 1000.0;
        return Double.toString(scaled);
    }

    public void collectSelectables(List<Selectable> out, GraphicsSceneState scene,
                                   int width, int height) {
    }
}
