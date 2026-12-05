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
 * Light blue RRange circle around each engagement target.
 */
public class RRangeCircleLayer implements Layer {

    private static final Color RRANGE = new Color(120, 180, 230);

    public String getId() {
        return LayerVisibility.RRANGE_CIRCLE;
    }

    public void paint(Graphics2D g, int width, int height, GraphicsSceneState scene) {
        if (!PlotLog.requireNonNull("RRangeCircleLayer", "scene", scene)) {
            return;
        }
        LatLon centre = scene.getCentre();
        EngagementData[] engagements = scene.getEngagements();
        if (!PlotLog.requireNonNull("RRangeCircleLayer", "centre", centre,
                PlotFields.scene(scene))) {
            return;
        }
        if (!PlotLog.requireNonNull("RRangeCircleLayer", "engagements", engagements,
                PlotFields.scene(scene))) {
            return;
        }
        ViewTransform tx = new ViewTransform(centre, scene.getRangeNm(), width, height);
        Graphics2D local = (Graphics2D) g.create();
        for (int i = 0; i < engagements.length; i++) {
            EngagementData engagement = engagements[i];
            if (!PlotLog.requireNonNull("RRangeCircleLayer",
                    "engagements[" + i + "]", engagement)) {
                continue;
            }
            double radiusNm = engagement.getRRangeNm();
            if (radiusNm <= 0) {
                PlotLog.invalid("RRangeCircleLayer",
                        "rRangeNm=" + radiusNm + " engagement=" + engagement.getId(),
                        PlotFields.engagement(engagement));
                continue;
            }
            String[] targetIds = engagement.getTargetIds();
            if (!PlotLog.requireNonNull("RRangeCircleLayer",
                    "targetIds for engagement=" + engagement.getId(), targetIds,
                    PlotFields.engagement(engagement))) {
                continue;
            }
            for (int t = 0; t < targetIds.length; t++) {
                String targetId = targetIds[t];
                if (targetId == null || targetId.length() == 0) {
                    PlotLog.missing("RRangeCircleLayer",
                            "targetIds[" + t + "] engagement=" + engagement.getId(),
                            PlotFields.engagement(engagement));
                    continue;
                }
                TargetData target = scene.findTargetById(targetId);
                if (target == null) {
                    PlotLog.missing("RRangeCircleLayer",
                            "target id=" + targetId + " engagement=" + engagement.getId(),
                            PlotFields.engagement(engagement));
                    continue;
                }
                if (target.getPosition() == null) {
                    PlotLog.missing("RRangeCircleLayer",
                            "target.position id=" + targetId
                                    + " engagement=" + engagement.getId(),
                            PlotFields.join(new String[] {
                                    PlotFields.engagement(engagement),
                                    "target={" + PlotFields.target(target) + "}"
                            }));
                    continue;
                }
                paintRRange(local, tx, centre, target.getPosition(), radiusNm);
            }
        }
        local.dispose();
    }

    public static void paintRRange(Graphics2D g, ViewTransform tx, LatLon centre,
            LatLon target, double radiusNm) {
        if (!PlotLog.requireNonNull("RRangeCircleLayer.paintRRange", "g", g)
                || !PlotLog.requireNonNull("RRangeCircleLayer.paintRRange", "tx", tx)
                || !PlotLog.requireNonNull("RRangeCircleLayer.paintRRange", "centre", centre)
                || !PlotLog.requireNonNull("RRangeCircleLayer.paintRRange", "target", target)) {
            return;
        }
        if (radiusNm <= 0) {
            PlotLog.invalid("RRangeCircleLayer.paintRRange", "radiusNm=" + radiusNm,
                    "target={" + PlotFields.latLon(target) + "}");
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
