package com.ecs.display.plot;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.List;

import com.ecs.display.plot.geo.Cartesian;
import com.ecs.display.plot.geo.ViewTransform;
import com.ecs.display.plot.geom.Geom;
import com.ecs.display.plot.geom.ScreenPoint;
import com.ecs.display.plot.log.PlotFields;
import com.ecs.display.plot.log.PlotLog;

/**
 * Range-rings layer. Drawing is a pure static function of transform and ring radii (Nm).
 */
public class RangeCirclesLayer implements Layer {

    private static final Color RING = new Color(70, 140, 200);
    private static final Color RANGE_LINE = new Color(200, 200, 204);
    private static final Color LABEL = new Color(230, 230, 234);
    private static final Font FONT = new Font("Dialog", Font.PLAIN, 12);

    public String getId() {
        return LayerVisibility.RANGE_CIRCLES;
    }

    public void paint(Graphics2D g, int width, int height, GraphicsSceneState scene) {
        if (!PlotLog.requireNonNull("RangeCirclesLayer", "scene", scene)) {
            return;
        }
        if (scene.getCentre() == null) {
            PlotLog.missing("RangeCirclesLayer", "centre", PlotFields.scene(scene));
            return;
        }
        double[] rings = scene.getRangeRingsNm();
        if (rings == null) {
            PlotLog.missing("RangeCirclesLayer", "rangeRingsNm", PlotFields.scene(scene));
            return;
        }
        if (rings.length == 0) {
            PlotLog.invalid("RangeCirclesLayer", "rangeRingsNm missing or empty",
                    PlotFields.scene(scene));
            return;
        }
        ViewTransform tx = new ViewTransform(scene.getCentre(), scene.getRangeNm(), width, height);
        Graphics2D local = (Graphics2D) g.create();
        paintRangeRings(local, tx, rings, scene.getDisplayRangeNm());
        local.dispose();
    }

    /**
     * Draws the rings where they already sit. The numbers are the selected range
     * spread across the fixed 36 Nm drawing, so 48 reads 0, 12, 24, 36.
     * The last number, on the inner dial, is painted with the dial.
     */
    public static void paintRangeRings(Graphics2D g, ViewTransform tx, double[] ringsNm,
            double displayRangeNm) {
        if (!PlotLog.requireNonNull("RangeCirclesLayer.paintRangeRings", "tx", tx)
                || !PlotLog.requireNonNull("RangeCirclesLayer.paintRangeRings", "ringsNm",
                        ringsNm)) {
            return;
        }
        int cx = tx.centreX();
        int cy = tx.centreY();
        int width = tx.getWidth();

        g.setColor(RANGE_LINE);
        g.setStroke(new BasicStroke(1.5f));
        g.drawLine(0, cy, width, cy);

        g.setFont(FONT);
        g.setColor(LABEL);
        g.drawString("0", cx + 4, cy - 4);
        for (int i = 0; i < ringsNm.length; i++) {
            double rNm = ringsNm[i];
            if (rNm <= 0) {
                continue;
            }
            int rPx = (int) Math.round(rNm * tx.getPixelsPerNm());
            g.setColor(RING);
            g.setStroke(new BasicStroke(1f));
            g.drawOval(cx - rPx, cy - rPx, rPx * 2, rPx * 2);

            ScreenPoint labelAt = Geom.toScreen(tx, new Cartesian(rNm, 0));
            double shown = GraphicsSceneState.ringNumber(rNm, displayRangeNm);
            g.setColor(LABEL);
            g.drawString(GraphicsSceneState.ringText(shown), labelAt.getX() + 4, cy - 4);
        }
    }

    public void collectSelectables(List<Selectable> out, GraphicsSceneState scene,
                                   int width, int height) {
    }
}
