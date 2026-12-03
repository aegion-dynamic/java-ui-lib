package com.ecs.display.plot;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

import com.ecs.display.plot.geo.Cartesian;
import com.ecs.display.plot.geo.GeoMath;
import com.ecs.display.plot.geo.LatLon;
import com.ecs.display.plot.geo.ViewTransform;
import com.ecs.display.plot.geom.Geom;
import com.ecs.display.plot.geom.ScreenPoint;

/**
 * Green LOS from the last torpedo trail point to the target, plus ±50° fans
 * from that last trail point. Drawing is a pure static function.
 */
public class TargetTraversalHeadLayer implements Layer {

    public static final double TRAVERSAL_FAN_DEG = 50.0;

    private static final Color LOS = new Color(46, 168, 74);
    private static final Color FAN = new Color(80, 200, 100);

    public String getId() {
        return LayerVisibility.TARGET_TRAVERSAL_HEAD;
    }

    public void paint(Graphics2D g, int width, int height, GraphicsSceneState scene) {
        LatLon target = scene.getTarget();
        LatLon[] trail = scene.getTrailPoints();
        if (target == null || trail == null || trail.length < 1) {
            return;
        }
        ViewTransform tx = new ViewTransform(scene.getCentre(), scene.getRangeNm(), width, height);
        Graphics2D local = (Graphics2D) g.create();
        paintTraversalHead(local, tx, scene.getCentre(), trail, target);
        local.dispose();
    }

    /**
     * Pure: green line from last trajectory point to target, and ±{@link #TRAVERSAL_FAN_DEG}
     * rays from that origin via bearing↔Cartesian offset helpers.
     */
    public static void paintTraversalHead(Graphics2D g, ViewTransform tx, LatLon centre,
            LatLon[] trail, LatLon target) {
        if (g == null || tx == null || centre == null || trail == null || trail.length < 1
                || target == null) {
            return;
        }
        LatLon last = trail[trail.length - 1];
        if (last == null) {
            return;
        }
        Cartesian from = GeoMath.toCartesian(last, centre);
        Cartesian to = GeoMath.toCartesian(target, centre);
        ScreenPoint a = Geom.toScreen(tx, from);
        ScreenPoint b = Geom.toScreen(tx, to);

        g.setColor(LOS);
        g.setStroke(new BasicStroke(2f));
        g.drawLine(a.getX(), a.getY(), b.getX(), b.getY());

        double bearing = Geom.bearingBetween(from, to);
        double rangeNm = Geom.rangeBetween(from, to);
        if (rangeNm <= 0) {
            return;
        }
        ScreenPoint plus = Geom.toScreenFrom(tx, from, rangeNm, bearing + TRAVERSAL_FAN_DEG);
        ScreenPoint minus = Geom.toScreenFrom(tx, from, rangeNm, bearing - TRAVERSAL_FAN_DEG);
        g.setColor(FAN);
        g.setStroke(new BasicStroke(1.5f));
        g.drawLine(a.getX(), a.getY(), plus.getX(), plus.getY());
        g.drawLine(a.getX(), a.getY(), minus.getX(), minus.getY());
    }

    public void collectSelectables(List<Selectable> out, GraphicsSceneState scene,
                                   int width, int height) {
    }
}
