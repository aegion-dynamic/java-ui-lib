package com.ecs.display.plot;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

import com.ecs.display.plot.geo.ViewTransform;
import com.ecs.display.plot.geom.Geom;
import com.ecs.display.plot.geom.ScreenPoint;
import com.ecs.display.plot.log.PlotFields;
import com.ecs.display.plot.log.PlotLog;

/**
 * Baffle layer. Drawing is a pure static function of course, delta, and radius (Nm).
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
        if (!PlotLog.requireNonNull("BaffleLayer", "scene", scene)) {
            return;
        }
        if (scene.getCentre() == null) {
            PlotLog.missing("BaffleLayer", "centre", PlotFields.scene(scene));
            return;
        }
        double deltaDeg = scene.getBaffleDeltaDeg();
        if (deltaDeg <= 0) {
            PlotLog.invalid("BaffleLayer", "baffleDeltaDeg=" + deltaDeg,
                    PlotFields.scene(scene));
            return;
        }
        ViewTransform tx = new ViewTransform(scene.getCentre(), scene.getRangeNm(), width, height);
        double radiusNm = scene.getRangeNm() * 0.85;
        Graphics2D local = (Graphics2D) g.create();
        paintBaffle(local, tx, scene.getCourseDeg(), deltaDeg, radiusNm);
        local.dispose();
    }

    /**
     * Pure: green wedge {@code 180−delta}…{@code 180}, red wedge {@code 180}…{@code 180+delta}
     * relative to course, via bearing↔Cartesian.
     */
    public static void paintBaffle(Graphics2D g, ViewTransform tx, double courseDeg,
            double deltaDeg, double radiusNm) {
        if (!PlotLog.requireNonNull("BaffleLayer.paintBaffle", "tx", tx)) {
            return;
        }
        if (radiusNm <= 0) {
            PlotLog.invalid("BaffleLayer.paintBaffle", "radiusNm=" + radiusNm);
            return;
        }
        double stern = courseDeg + 180.0;
        fillWedge(g, tx, stern - deltaDeg, stern, radiusNm, GREEN_FILL, GREEN_EDGE);
        fillWedge(g, tx, stern, stern + deltaDeg, radiusNm, RED_FILL, RED_EDGE);
    }

    private static void fillWedge(Graphics2D g, ViewTransform tx,
            double bearingStartDeg, double bearingEndDeg, double radiusNm,
            Color fill, Color edge) {
        ScreenPoint[] pts = Geom.baffleWedge(tx, bearingStartDeg, bearingEndDeg, radiusNm, ARC_STEPS);
        int[] xs = Geom.xs(pts);
        int[] ys = Geom.ys(pts);
        g.setColor(fill);
        g.fillPolygon(xs, ys, xs.length);
        g.setColor(edge);
        g.drawPolygon(xs, ys, xs.length);
    }

    public void collectSelectables(List<Selectable> out, GraphicsSceneState scene,
                                   int width, int height) {
    }
}
