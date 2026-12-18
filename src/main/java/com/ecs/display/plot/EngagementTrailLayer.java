package com.ecs.display.plot;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

import com.ecs.display.plot.geo.LatLon;
import com.ecs.display.plot.geo.ViewTransform;
import com.ecs.display.plot.geom.Geom;
import com.ecs.display.plot.geom.ScreenPoint;
import com.ecs.display.plot.log.PlotFields;
import com.ecs.display.plot.log.PlotLog;

/**
 * Engagement trail layer. Draws a white dotted polyline from ownship through each
 * engagement's trail coordinates to the seated end point (Trail On).
 */
public class EngagementTrailLayer implements Layer {

    private static final Color TRAIL = Color.WHITE;
    private static final float[] DOTTED = new float[] { 6f, 6f };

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
        EngagementData[] engagements = scene.getEngagements();
        if (!PlotLog.requireNonNull("EngagementTrailLayer", "engagements", engagements,
                PlotFields.scene(scene))) {
            return;
        }
        ViewTransform tx = new ViewTransform(centre, scene.worldRangeNm(), width, height);
        Graphics2D local = (Graphics2D) g.create();
        for (int i = 0; i < engagements.length; i++) {
            EngagementData engagement = engagements[i];
            if (!PlotLog.requireNonNull("EngagementTrailLayer",
                    "engagements[" + i + "]", engagement)) {
                continue;
            }
            paintTrail(local, tx, centre, engagement);
        }
        local.dispose();
    }

    /**
     * Straight polyline: ownship centre, then each non-null engagement-trail point.
     */
    public static void paintTrail(Graphics2D g, ViewTransform tx, LatLon centre,
            EngagementData engagement) {
        if (!PlotLog.requireNonNull("EngagementTrailLayer.paintTrail", "g", g)
                || !PlotLog.requireNonNull("EngagementTrailLayer.paintTrail", "tx", tx)
                || !PlotLog.requireNonNull("EngagementTrailLayer.paintTrail", "centre", centre)
                || !PlotLog.requireNonNull("EngagementTrailLayer.paintTrail", "engagement",
                        engagement)) {
            return;
        }
        LatLon[] trail = engagement.getEngagementTrail();
        String fields = PlotFields.join(new String[] {
                PlotFields.engagement(engagement),
                PlotFields.trailPositions(trail)
        });
        if (trail == null || trail.length == 0) {
            PlotLog.missing("EngagementTrailLayer.paintTrail",
                    "engagementTrail engagement=" + engagement.getId(), fields);
            return;
        }
        LatLon[] points = withoutNulls(trail);
        if (points.length < trail.length) {
            PlotLog.invalid("EngagementTrailLayer.paintTrail",
                    "trail has null positions; dropped=" + (trail.length - points.length),
                    fields);
        }
        if (points.length < 1) {
            PlotLog.invalid("EngagementTrailLayer.paintTrail",
                    "trail empty after null drop engagement=" + engagement.getId(), fields);
            return;
        }

        ScreenPoint[] vertices = new ScreenPoint[points.length + 1];
        vertices[0] = Geom.latLonToScreen(tx, centre, centre);
        for (int i = 0; i < points.length; i++) {
            vertices[i + 1] = Geom.latLonToScreen(tx, points[i], centre);
        }
        if (vertices.length < 2) {
            return;
        }

        g.setColor(TRAIL);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                0f, DOTTED, 0f));
        for (int i = 1; i < vertices.length; i++) {
            ScreenPoint a = vertices[i - 1];
            ScreenPoint b = vertices[i];
            g.drawLine(a.getX(), a.getY(), b.getX(), b.getY());
        }
    }

    /** Copy of {@code trail} with null positions removed; never null. */
    static LatLon[] withoutNulls(LatLon[] trail) {
        if (trail == null) {
            return new LatLon[0];
        }
        int count = 0;
        for (int i = 0; i < trail.length; i++) {
            if (trail[i] != null) {
                count++;
            }
        }
        LatLon[] out = new LatLon[count];
        int n = 0;
        for (int i = 0; i < trail.length; i++) {
            if (trail[i] != null) {
                out[n++] = trail[i];
            }
        }
        return out;
    }

    public void collectSelectables(List<Selectable> out, GraphicsSceneState scene,
                                   int width, int height) {
    }
}
