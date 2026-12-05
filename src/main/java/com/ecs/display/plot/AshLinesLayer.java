package com.ecs.display.plot;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

import com.ecs.display.plot.geo.Cartesian;
import com.ecs.display.plot.geo.ViewTransform;
import com.ecs.display.plot.geom.Geom;
import com.ecs.display.plot.geom.ScreenPoint;
import com.ecs.display.plot.log.PlotFields;
import com.ecs.display.plot.log.PlotLog;

/**
 * ASH nominal (green) and critical (red) chords from ownship.
 * Both share one bearing that starts from the weapon's latest trail bearing
 * (plus the shared ASH bearing offset) and the same perpendicular chord length.
 */
public class AshLinesLayer implements Layer {

    private static final Color NOMINAL = new Color(46, 168, 74);
    private static final Color CRITICAL = new Color(210, 60, 60);

    public String getId() {
        return LayerVisibility.ASH_LINES;
    }

    public void paint(Graphics2D g, int width, int height, GraphicsSceneState scene) {
        if (!PlotLog.requireNonNull("AshLinesLayer", "scene", scene)) {
            return;
        }
        if (scene.getCentre() == null) {
            PlotLog.missing("AshLinesLayer", "centre", PlotFields.scene(scene));
            return;
        }
        EngagementData[] engagements = scene.getEngagements();
        if (!PlotLog.requireNonNull("AshLinesLayer", "engagements", engagements,
                PlotFields.scene(scene))) {
            return;
        }
        ViewTransform tx = new ViewTransform(scene.getCentre(), scene.getRangeNm(), width, height);
        double ownshipCourse = scene.getCourseDeg();
        Graphics2D local = (Graphics2D) g.create();
        for (int i = 0; i < engagements.length; i++) {
            EngagementData engagement = engagements[i];
            if (!PlotLog.requireNonNull("AshLinesLayer",
                    "engagements[" + i + "]", engagement)) {
                continue;
            }
            String[] weaponIds = engagement.getWeaponIds();
            if (!PlotLog.requireNonNull("AshLinesLayer",
                    "weaponIds for engagement=" + engagement.getId(), weaponIds,
                    PlotFields.engagement(engagement))) {
                continue;
            }
            for (int w = 0; w < weaponIds.length; w++) {
                String weaponId = weaponIds[w];
                if (weaponId == null || weaponId.length() == 0) {
                    PlotLog.missing("AshLinesLayer",
                            "weaponIds[" + w + "] engagement=" + engagement.getId(),
                            PlotFields.engagement(engagement));
                    continue;
                }
                WeaponData weapon = scene.findWeaponById(weaponId);
                if (weapon == null) {
                    PlotLog.missing("AshLinesLayer",
                            "weapon id=" + weaponId + " engagement=" + engagement.getId(),
                            PlotFields.engagement(engagement));
                    continue;
                }
                paintWeapon(local, tx, ownshipCourse, weapon);
            }
        }
        local.dispose();
    }

    /**
     * Both chords share bearing and length. Absolute bearing is the weapon's
     * latest trail bearing plus the shared ASH bearing offset (falls back to
     * ownship course when the weapon has no trail yet).
     */
    public static void paintWeapon(Graphics2D g, ViewTransform tx, double ownshipCourseDeg,
            WeaponData weapon) {
        if (!PlotLog.requireNonNull("AshLinesLayer.paintWeapon", "g", g)
                || !PlotLog.requireNonNull("AshLinesLayer.paintWeapon", "tx", tx)
                || !PlotLog.requireNonNull("AshLinesLayer.paintWeapon", "weapon", weapon)) {
            return;
        }
        double weaponBearingDeg = weaponBearingDeg(weapon, ownshipCourseDeg);
        double absoluteBearing = wrapDeg(weaponBearingDeg + weapon.getAshNominalBearingDeg());
        double chordWidthNm = weapon.getAshNominalChordWidthNm();
        if (chordWidthNm <= 0) {
            PlotLog.invalid("AshLinesLayer",
                    "ash chord widthNm=" + chordWidthNm + " weapon=" + weapon.getLabel(),
                    PlotFields.weapon(weapon));
            return;
        }
        double nominalNm = Geom.metresToNm(weapon.getAshNominalDistanceM());
        double criticalNm = Geom.metresToNm(weapon.getAshCriticalDistanceM());
        Cartesian origin = new Cartesian(0, 0);
        paintAshChord(g, tx, origin, absoluteBearing, nominalNm, chordWidthNm, NOMINAL);
        paintAshChord(g, tx, origin, absoluteBearing, criticalNm, chordWidthNm, CRITICAL);
    }

    private static double weaponBearingDeg(WeaponData weapon, double ownshipCourseDeg) {
        WeaponTrailPoint tip = lastTrailPoint(weapon.getTrailPoints());
        if (tip != null) {
            return tip.getBearingDeg();
        }
        return ownshipCourseDeg;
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

    private static void paintAshChord(Graphics2D g, ViewTransform tx, Cartesian origin,
            double bearingDeg, double offsetNm, double chordWidthNm, Color color) {
        if (offsetNm <= 0 || chordWidthNm <= 0) {
            return;
        }
        double half = chordWidthNm * 0.5;
        Cartesian mid = Geom.offsetFrom(origin, offsetNm, bearingDeg);
        ScreenPoint left = Geom.toScreenFrom(tx, mid, half, bearingDeg + 90.0);
        ScreenPoint right = Geom.toScreenFrom(tx, mid, half, bearingDeg - 90.0);
        g.setColor(color);
        g.setStroke(new BasicStroke(2f));
        g.drawLine(left.getX(), left.getY(), right.getX(), right.getY());
    }

    private static double wrapDeg(double degrees) {
        double a = degrees % 360.0;
        if (a < 0) {
            a += 360.0;
        }
        return a;
    }

    public void collectSelectables(List<Selectable> out, GraphicsSceneState scene,
                                   int width, int height) {
    }
}
