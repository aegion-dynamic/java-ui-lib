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
import com.ecs.display.plot.log.PlotFields;
import com.ecs.display.plot.log.PlotLog;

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
        if (!PlotLog.requireNonNull("VisionConeLayer", "scene", scene)) {
            return;
        }
        LatLon centre = scene.getCentre();
        EngagementData[] engagements = scene.getEngagements();
        if (!PlotLog.requireNonNull("VisionConeLayer", "centre", centre,
                PlotFields.scene(scene))) {
            return;
        }
        if (!PlotLog.requireNonNull("VisionConeLayer", "engagements", engagements,
                PlotFields.scene(scene))) {
            return;
        }
        ViewTransform tx = new ViewTransform(centre, scene.getRangeNm(), width, height);
        Graphics2D local = (Graphics2D) g.create();
        for (int i = 0; i < engagements.length; i++) {
            EngagementData engagement = engagements[i];
            if (!PlotLog.requireNonNull("VisionConeLayer",
                    "engagements[" + i + "]", engagement)) {
                continue;
            }
            String[] weaponIds = engagement.getWeaponIds();
            if (!PlotLog.requireNonNull("VisionConeLayer",
                    "weaponIds for engagement=" + engagement.getId(), weaponIds,
                    PlotFields.engagement(engagement))) {
                continue;
            }
            for (int w = 0; w < weaponIds.length; w++) {
                String weaponId = weaponIds[w];
                if (weaponId == null || weaponId.length() == 0) {
                    PlotLog.missing("VisionConeLayer",
                            "weaponIds[" + w + "] engagement=" + engagement.getId(),
                            PlotFields.engagement(engagement));
                    continue;
                }
                WeaponData weapon = scene.findWeaponById(weaponId);
                if (weapon == null) {
                    PlotLog.missing("VisionConeLayer",
                            "weapon id=" + weaponId + " engagement=" + engagement.getId(),
                            PlotFields.engagement(engagement));
                    continue;
                }
                paintCone(local, tx, centre, weapon);
            }
        }
        local.dispose();
    }

    public static void paintCone(Graphics2D g, ViewTransform tx, LatLon centre, WeaponData weapon) {
        if (!PlotLog.requireNonNull("VisionConeLayer.paintCone", "g", g)
                || !PlotLog.requireNonNull("VisionConeLayer.paintCone", "tx", tx)
                || !PlotLog.requireNonNull("VisionConeLayer.paintCone", "centre", centre)
                || !PlotLog.requireNonNull("VisionConeLayer.paintCone", "weapon", weapon)) {
            return;
        }
        WeaponTrailPoint tip = lastTrailPoint(weapon.getTrailPoints());
        if (tip == null || tip.getPosition() == null) {
            PlotLog.missing("VisionConeLayer.paintCone",
                    "trail tip position weapon=" + weapon.getLabel(),
                    PlotFields.weapon(weapon));
            return;
        }
        double rangeNm = weapon.getVisionRangeNm();
        double angleDeg = weapon.getVisionAngleDeg();
        if (rangeNm <= 0 || angleDeg <= 0) {
            PlotLog.invalid("VisionConeLayer",
                    "vision rangeNm=" + rangeNm + " angleDeg=" + angleDeg
                            + " weapon=" + weapon.getLabel(),
                    PlotFields.weapon(weapon));
            return;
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
            PlotLog.debug("trail", trail, "null value encountered; returning");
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
