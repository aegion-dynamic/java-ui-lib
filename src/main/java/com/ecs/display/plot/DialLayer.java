package com.ecs.display.plot;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.List;

import com.ecs.display.plot.geo.ViewTransform;
import com.ecs.display.plot.geom.Geom;
import com.ecs.display.plot.geom.ScreenPoint;
import com.ecs.display.plot.log.PlotFields;
import com.ecs.display.plot.log.PlotLog;

/**
 * Dial layer. Drawing is a pure static function of transform and inner/outer Nm radii.
 */
public class DialLayer implements Layer {

    private static final Color RING = new Color(110, 110, 114);
    private static final Color MARK = Color.WHITE;
    private static final Font FONT = new Font("Dialog", Font.BOLD, 12);
    private static final int[] CARDINALS = new int[] {0, 90, 180, 270};

    public String getId() {
        return LayerVisibility.DIAL;
    }

    public void paint(Graphics2D g, int width, int height, GraphicsSceneState scene) {
        if (!PlotLog.requireNonNull("DialLayer", "scene", scene)) {
            return;
        }
        if (scene.getCentre() == null) {
            PlotLog.missing("DialLayer", "centre", PlotFields.scene(scene));
            return;
        }
        double inner = scene.getDialInnerNm();
        double outer = scene.getDialOuterNm();
        if (inner <= 0 || outer <= inner) {
            PlotLog.invalid("DialLayer",
                    "dial radii innerNm=" + inner + " outerNm=" + outer,
                    PlotFields.scene(scene));
            return;
        }
        ViewTransform tx = new ViewTransform(scene.getCentre(), scene.getRangeNm(), width, height);
        Graphics2D local = (Graphics2D) g.create();
        paintDial(local, tx, inner, outer, scene.getDisplayRangeNm());
        local.dispose();
    }

    /** Pure: draws the grey annulus, cardinal markers, and the selected range on the inner ring. */
    public static void paintDial(Graphics2D g, ViewTransform tx, double innerNm, double outerNm,
            double displayRangeNm) {
        if (!PlotLog.requireNonNull("DialLayer.paintDial", "tx", tx)) {
            return;
        }
        if (outerNm <= 0 || outerNm <= innerNm) {
            PlotLog.invalid("DialLayer.paintDial",
                    "dial radii innerNm=" + innerNm + " outerNm=" + outerNm);
            return;
        }
        int cx = tx.centreX();
        int cy = tx.centreY();
        double ppm = tx.getPixelsPerNm();
        int outerR = (int) Math.round(outerNm * ppm);
        if (outerR < 20) {
            PlotLog.invalid("DialLayer.paintDial",
                    "dial too small on screen outerR=" + outerR + "px outerNm=" + outerNm);
            return;
        }

        float strokePx = (float) Math.max(1.0, (outerNm - innerNm) * ppm);
        double midNm = (innerNm + outerNm) / 2.0;
        int midR = (int) Math.round(midNm * ppm);
        g.setColor(RING);
        g.setStroke(new BasicStroke(strokePx, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
        g.drawOval(cx - midR, cy - midR, midR * 2, midR * 2);

        g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setFont(FONT);
        g.setColor(MARK);
        double labelNm = outerNm + 16.0 / ppm;
        for (int i = 0; i < CARDINALS.length; i++) {
            int bearing = CARDINALS[i];
            ScreenPoint outer = Geom.toScreen(tx, outerNm, bearing);
            ScreenPoint inner = Geom.toScreen(tx, innerNm, bearing);
            g.drawLine(inner.getX(), inner.getY(), outer.getX(), outer.getY());

            ScreenPoint labelPos = Geom.toScreen(tx, labelNm, bearing);
            g.drawString(Integer.toString(bearing), labelPos.getX() - 6, labelPos.getY() + 4);
        }
        ScreenPoint rangeAt = Geom.toScreen(tx, innerNm, 90);
        g.drawString(GraphicsSceneState.ringText(displayRangeNm), rangeAt.getX() + 4, rangeAt.getY() - 4);
    }

    public void collectSelectables(List<Selectable> out, GraphicsSceneState scene,
                                   int width, int height) {
    }
}
