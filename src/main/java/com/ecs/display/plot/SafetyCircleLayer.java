package com.ecs.display.plot;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

import com.ecs.display.plot.geo.ViewTransform;
import com.ecs.display.plot.log.PlotFields;
import com.ecs.display.plot.log.PlotLog;

/**
 * Dark blue safety circle around ownship with radius {@link GraphicsSceneState#getSafetyNm()}.
 */
public class SafetyCircleLayer implements Layer {

    private static final Color SAFETY = new Color(20, 60, 140);

    public String getId() {
        return LayerVisibility.SAFETY_CIRCLE;
    }

    public void paint(Graphics2D g, int width, int height, GraphicsSceneState scene) {
        if (!PlotLog.requireNonNull("SafetyCircleLayer", "scene", scene)) {
            return;
        }
        if (scene.getCentre() == null) {
            PlotLog.missing("SafetyCircleLayer", "centre", PlotFields.scene(scene));
            return;
        }
        double radiusNm = scene.getSafetyNm();
        if (radiusNm <= 0) {
            PlotLog.invalid("SafetyCircleLayer", "safetyNm=" + radiusNm,
                    PlotFields.ownship(scene.getOwnship()));
            return;
        }
        ViewTransform tx = new ViewTransform(scene.getCentre(), scene.worldRangeNm(), width, height);
        Graphics2D local = (Graphics2D) g.create();
        paintSafety(local, tx, radiusNm);
        local.dispose();
    }

    public static void paintSafety(Graphics2D g, ViewTransform tx, double radiusNm) {
        if (!PlotLog.requireNonNull("SafetyCircleLayer.paintSafety", "g", g)
                || !PlotLog.requireNonNull("SafetyCircleLayer.paintSafety", "tx", tx)) {
            return;
        }
        if (radiusNm <= 0) {
            PlotLog.invalid("SafetyCircleLayer.paintSafety", "radiusNm=" + radiusNm);
            return;
        }
        int r = (int) Math.round(radiusNm * tx.getPixelsPerNm());
        if (r < 1) {
            return;
        }
        int cx = tx.centreX();
        int cy = tx.centreY();
        g.setColor(SAFETY);
        g.setStroke(new BasicStroke(2f));
        g.drawOval(cx - r, cy - r, r * 2, r * 2);
    }

    public void collectSelectables(List<Selectable> out, GraphicsSceneState scene,
                                   int width, int height) {
    }
}
