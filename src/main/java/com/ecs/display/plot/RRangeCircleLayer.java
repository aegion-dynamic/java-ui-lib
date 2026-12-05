package com.ecs.display.plot;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

import com.ecs.display.plot.geo.LatLon;
import com.ecs.display.plot.geo.ViewTransform;
import com.ecs.display.plot.geom.Geom;
import com.ecs.display.plot.geom.ScreenPoint;

/**
 * Light blue RRange circle around each engagement target.
 */
public class RRangeCircleLayer implements Layer {

    private static final Color RRANGE = new Color(120, 180, 230);

    public String getId() {
        return LayerVisibility.RRANGE_CIRCLE;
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
            double radiusNm = engagement.getRRangeNm();
            if (radiusNm <= 0) {
                PlotErrors.invalid("RRangeCircleLayer",
                        "invalid rRangeNm=" + radiusNm
                                + " engagement=" + engagement.getId());
                continue;
            }
            TargetData[] targets = engagement.getTargets();
            if (targets == null) {
                continue;
            }
            for (int t = 0; t < targets.length; t++) {
                if (targets[t] == null || targets[t].getPosition() == null) {
                    continue;
                }
                paintRRange(local, tx, centre, targets[t].getPosition(), radiusNm);
            }
        }
        local.dispose();
    }

    public static void paintRRange(Graphics2D g, ViewTransform tx, LatLon centre,
            LatLon target, double radiusNm) {
        if (g == null || tx == null || centre == null || target == null) {
            return;
        }
        if (radiusNm <= 0) {
            PlotErrors.invalid("RRangeCircleLayer.paintRRange", "invalid radiusNm=" + radiusNm);
            return;
        }
        ScreenPoint p = Geom.latLonToScreen(tx, target, centre);
        int r = (int) Math.round(radiusNm * tx.getPixelsPerNm());
        if (r < 1) {
            return;
        }
        g.setColor(RRANGE);
        g.setStroke(new BasicStroke(1.5f));
        g.drawOval(p.getX() - r, p.getY() - r, r * 2, r * 2);
    }

    public void collectSelectables(List<Selectable> out, GraphicsSceneState scene,
                                   int width, int height) {
    }
}
