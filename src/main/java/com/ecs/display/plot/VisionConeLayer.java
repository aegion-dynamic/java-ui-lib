package com.ecs.display.plot;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.util.List;

import com.ecs.display.plot.geo.Cartesian;
import com.ecs.display.plot.geo.GeoMath;
import com.ecs.display.plot.geo.LatLon;
import com.ecs.display.plot.geo.ViewTransform;
import com.ecs.display.plot.geom.Geom;
import com.ecs.display.plot.geom.ScreenPoint;

/**
 * Green vision cone from each weapon tip: fixed geographic size from vision range
 * (Nm) and vision angle, closed by a Bezier arc. Axis is the weapon tip's trail bearing.
 */
public class VisionConeLayer implements Layer {

    private static final Color CONE = new Color(46, 168, 74);

    public String getId() {
        return LayerVisibility.VISION_CONE;
    }

    public void paint(Graphics2D g, int width, int height, GraphicsSceneState scene) {
        if (scene == null) {
            return;
        }
        LatLon centre = scene.getCentre();
        EngagementData[] engagements = scene.getEngagements();
        if (centre == null || engagements == null) {
            return;
        }
        ViewTransform tx = new ViewTransform(centre, scene.getRangeNm(), width, height);
        Graphics2D local = (Graphics2D) g.create();
        for (int i = 0; i < engagements.length; i++) {
            EngagementData engagement = engagements[i];
            if (engagement == null) {
                continue;
            }
            WeaponData[] weapons = engagement.getWeapons();
            if (weapons == null) {
                continue;
            }
            for (int w = 0; w < weapons.length; w++) {
                paintCone(local, tx, centre, weapons[w]);
            }
        }
        local.dispose();
    }

    public static void paintCone(Graphics2D g, ViewTransform tx, LatLon centre, WeaponData weapon) {
        if (g == null || tx == null || centre == null || weapon == null) {
            return;
        }
        WeaponTrailPoint tip = lastTrailPoint(weapon.getTrailPoints());
        if (tip == null || tip.getPosition() == null) {
            return;
        }
        // Vision range is a fixed PPI radius in Nm (default 10); do not convert metres.
        double rangeNm = weapon.getVisionRangeM();
        if (rangeNm <= 0) {
            rangeNm = WeaponData.DEFAULT_VISION_RANGE_M;
        }
        double angleDeg = weapon.getVisionAngleDeg();
        if (angleDeg <= 0) {
            angleDeg = WeaponData.DEFAULT_VISION_ANGLE_DEG;
        }
        double half = angleDeg * 0.5;
        double axis = tip.getBearingDeg();
        double leftBearing = axis - half;
        double rightBearing = axis + half;
        Cartesian origin = GeoMath.toCartesian(tip.getPosition(), centre);

        ScreenPoint apex = Geom.toScreen(tx, origin);
        ScreenPoint left = Geom.toScreenFrom(tx, origin, rangeNm, leftBearing);
        ScreenPoint right = Geom.toScreenFrom(tx, origin, rangeNm, rightBearing);

        g.setColor(CONE);
        g.setStroke(new BasicStroke(1.5f));
        g.drawLine(apex.getX(), apex.getY(), left.getX(), left.getY());
        g.drawLine(apex.getX(), apex.getY(), right.getX(), right.getY());

        Path2D.Double arc = new Path2D.Double();
        Geom.appendCircularArcBezier(arc, tx, origin, rangeNm, leftBearing, rightBearing);
        g.draw(arc);
    }

    private static WeaponTrailPoint lastTrailPoint(WeaponTrailPoint[] trail) {
        if (trail == null) {
            return null;
        }
        for (int i = trail.length - 1; i >= 0; i--) {
            if (trail[i] != null) {
                return trail[i];
            }
        }
        return null;
    }

    public void collectSelectables(List<Selectable> out, GraphicsSceneState scene,
                                   int width, int height) {
    }
}
