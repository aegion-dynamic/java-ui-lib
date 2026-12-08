package com.ecs.display.plot;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

import com.ecs.display.plot.geo.Cartesian;
import com.ecs.display.plot.geo.LatLon;
import com.ecs.display.plot.geo.ViewTransform;
import com.ecs.display.plot.geom.Geom;
import com.ecs.display.plot.geom.ScreenPoint;
import com.ecs.display.plot.log.PlotFields;
import com.ecs.display.plot.log.PlotLog;

/**
 * White engagement trail. The samples are the weapon trail copied onto the engagement.
 * Drawn thicker than the orange weapon trail and after it, so this is the line you see.
 */
public class EngagementTrailLayer implements Layer {

    private static final Color TRAIL = Color.WHITE;
    private static final float WIDTH_PX = 4f;
    private static final int SAMPLES = 16;

    public String getId() {
        return LayerVisibility.ENGAGEMENT_TRAIL;
    }

    public void paint(Graphics2D g, int width, int height, GraphicsSceneState scene) {
        if (!PlotLog.requireNonNull("EngagementTrailLayer", "scene", scene)) {
            return;
        }
        LatLon centre = scene.getCentre();
        if (!PlotLog.requireNonNull("EngagementTrailLayer", "centre", centre,
                PlotFields.scene(scene))) {
            return;
        }
        ViewTransform tx = new ViewTransform(centre, scene.worldRangeNm(), width, height);
        Graphics2D local = (Graphics2D) g.create();
        EngagementData[] engagements = scene.getEngagements();
        for (int i = 0; i < engagements.length; i++) {
            EngagementData engagement = engagements[i];
            if (!PlotLog.requireNonNull("EngagementTrailLayer",
                    "engagements[" + i + "]", engagement)) {
                continue;
            }
            paintTrail(local, tx, engagement.getTrailPositions(), centre, engagement);
        }
        local.dispose();
    }

    /** White trail through the engagement's lat/lon samples. */
    public static void paintTrail(Graphics2D g, ViewTransform tx, LatLon[] trail, LatLon centre,
            EngagementData engagement) {
        if (!PlotLog.requireNonNull("EngagementTrailLayer.paintTrail", "tx", tx)
                || !PlotLog.requireNonNull("EngagementTrailLayer.paintTrail", "centre", centre)) {
            return;
        }
        String fields = engagement == null
                ? PlotFields.trailPositions(trail)
                : PlotFields.join(new String[] {
                        PlotFields.engagement(engagement),
                        PlotFields.trailPositions(trail)
                });
        if (trail == null) {
            PlotLog.missing("EngagementTrailLayer.paintTrail", "trail", fields);
            return;
        }
        LatLon[] points = withoutNulls(trail);
        if (points.length < 2) {
            PlotLog.invalid("EngagementTrailLayer.paintTrail",
                    "trail too short length=" + points.length, fields);
            return;
        }
        Cartesian[] samples = Geom.trailSamples(points, centre, SAMPLES);
        if (samples.length < 2) {
            return;
        }
        g.setColor(TRAIL);
        g.setStroke(new BasicStroke(WIDTH_PX, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 1; i < samples.length; i++) {
            ScreenPoint a = Geom.toScreen(tx, samples[i - 1]);
            ScreenPoint b = Geom.toScreen(tx, samples[i]);
            g.drawLine(a.getX(), a.getY(), b.getX(), b.getY());
        }
    }

    private static LatLon[] withoutNulls(LatLon[] trail) {
        int count = 0;
        for (int i = 0; i < trail.length; i++) {
            if (trail[i] != null) {
                count++;
            }
        }
        LatLon[] points = new LatLon[count];
        int n = 0;
        for (int i = 0; i < trail.length; i++) {
            if (trail[i] != null) {
                points[n] = trail[i];
                n++;
            }
        }
        return points;
    }

    public void collectSelectables(List<Selectable> out, GraphicsSceneState scene,
                                   int width, int height) {
    }
}
