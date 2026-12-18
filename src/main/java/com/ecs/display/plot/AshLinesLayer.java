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
 * Both share one bearing that starts from ownship course (plus the shared ASH
 * bearing offset) and the same perpendicular chord length.
 * Every engagement in the scene bag draws.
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
        ViewTransform tx = new ViewTransform(scene.getCentre(), scene.worldRangeNm(), width, height);
        double ownshipCourse = scene.getCourseDeg();
        Graphics2D local = (Graphics2D) g.create();
        EngagementData[] engagements = scene.getEngagements();
        for (int i = 0; i < engagements.length; i++) {
            EngagementData engagement = engagements[i];
            if (!PlotLog.requireNonNull("AshLinesLayer", "engagements[" + i + "]", engagement)) {
                continue;
            }
            paintEngagement(local, tx, ownshipCourse, engagement);
        }
        local.dispose();
    }

    /**
     * Both chords share bearing and length. Absolute bearing is ownship course
     * plus the shared ASH bearing offset on the engagement.
     */
    public static void paintEngagement(Graphics2D g, ViewTransform tx, double ownshipCourseDeg,
            EngagementData engagement) {
        if (!PlotLog.requireNonNull("AshLinesLayer.paintEngagement", "g", g)
                || !PlotLog.requireNonNull("AshLinesLayer.paintEngagement", "tx", tx)
                || !PlotLog.requireNonNull("AshLinesLayer.paintEngagement", "engagement",
                        engagement)) {
            return;
        }
        double absoluteBearing = wrapDeg(ownshipCourseDeg + engagement.getAshNominalBearingDeg());
        double chordWidthNm = engagement.getAshNominalChordWidthNm();
        if (chordWidthNm <= 0) {
            PlotLog.invalid("AshLinesLayer",
                    "ash chord widthNm=" + chordWidthNm + " engagement=" + engagement.getLabel(),
                    PlotFields.engagement(engagement));
            return;
        }
        double nominalNm = Geom.metresToNm(engagement.getAshNominalDistanceM());
        double criticalNm = Geom.metresToNm(engagement.getAshCriticalDistanceM());
        Cartesian origin = new Cartesian(0, 0);
        paintAshChord(g, tx, origin, absoluteBearing, nominalNm, chordWidthNm, NOMINAL);
        paintAshChord(g, tx, origin, absoluteBearing, criticalNm, chordWidthNm, CRITICAL);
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
