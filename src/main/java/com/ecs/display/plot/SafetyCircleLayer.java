package com.ecs.display.plot;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

import com.ecs.display.plot.geo.ViewTransform;

/**
 * Dark blue safety circle around ownship with radius {@link GraphicsSceneState#getSafetyNm()}.
 */
public class SafetyCircleLayer implements Layer {

    private static final Color SAFETY = new Color(20, 60, 140);

    public String getId() {
        return LayerVisibility.SAFETY_CIRCLE;
    }

    public void paint(Graphics2D g, int width, int height, GraphicsSceneState scene) {
        if (scene == null) {
            PlotErrors.requiredNull("SafetyCircleLayer", "scene");
            return;
        }
        if (scene.getCentre() == null) {
            PlotErrors.requiredNull("SafetyCircleLayer", "centre");
            return;
        }
        double radiusNm = scene.getSafetyNm();
        if (radiusNm <= 0) {
            PlotErrors.invalid("SafetyCircleLayer", "invalid safetyNm=" + radiusNm);
            return;
        }
        ViewTransform tx = new ViewTransform(scene.getCentre(), scene.getRangeNm(), width, height);
        Graphics2D local = (Graphics2D) g.create();
        paintSafety(local, tx, radiusNm);
        local.dispose();
    }

    public static void paintSafety(Graphics2D g, ViewTransform tx, double radiusNm) {
        if (g == null || tx == null) {
            return;
        }
        if (radiusNm <= 0) {
            PlotErrors.invalid("SafetyCircleLayer.paintSafety", "invalid radiusNm=" + radiusNm);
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
