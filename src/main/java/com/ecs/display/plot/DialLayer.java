package com.ecs.display.plot;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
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
    private static final Color TICK = new Color(230, 230, 234);
    private static final Color MARK = Color.WHITE;
    private static final Font FONT = new Font("Dialog", Font.BOLD, 12);
    private static final Font DEGREE_FONT = new Font("Dialog", Font.PLAIN, 10);
    private static final int[] CARDINALS = new int[] {0, 90, 180, 270};
    /** Solid grey band as a fraction of the inner-to-outer gap. */
    static final double GREY_THICKNESS = 0.7;

    /**
     * Inner edge of the thick grey dial band, in nautical miles on the ring transform.
     * The ownship course needle tip should land on this radius.
     */
    public static double greyInnerNm(double innerNm, double outerNm) {
        if (outerNm <= innerNm) {
            return innerNm;
        }
        double midNm = (innerNm + outerNm) / 2.0;
        double greyNm = (outerNm - innerNm) * GREY_THICKNESS;
        return midNm - greyNm / 2.0;
    }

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
        local.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        local.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        paintDial(local, tx, inner, outer, scene.getDisplayRangeNm());
        local.dispose();
    }

    /**
     * Grey annulus, degree ticks in that band, cardinal numbers, and the selected range.
     * The band does not follow contacts, so the ticks are drawn with the ring.
     */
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

        double bandNm = outerNm - innerNm;
        float strokePx = (float) Math.max(1.0, bandNm * ppm * GREY_THICKNESS);
        double midNm = (innerNm + outerNm) / 2.0;
        int midR = (int) Math.round(midNm * ppm);
        g.setColor(RING);
        g.setStroke(new BasicStroke(strokePx, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
        g.drawOval(cx - midR, cy - midR, midR * 2, midR * 2);

        double greyNm = bandNm * GREY_THICKNESS;
        double greyOuterNm = midNm + greyNm / 2.0;
        double greyInnerNm = greyInnerNm(innerNm, outerNm);
        paintDegreeTicks(g, tx, greyInnerNm, greyOuterNm);

        g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setFont(FONT);
        g.setColor(MARK);
        double labelNm = outerNm + 16.0 / ppm;
        for (int i = 0; i < CARDINALS.length; i++) {
            int bearing = CARDINALS[i];
            ScreenPoint labelPos = Geom.toScreen(tx, labelNm, bearing);
            g.drawString(Integer.toString(bearing), labelPos.getX() - 6, labelPos.getY() + 4);
        }
        ScreenPoint rangeAt = Geom.toScreen(tx, innerNm, 90);
        g.drawString(GraphicsSceneState.ringText(displayRangeNm), rangeAt.getX() + 4, rangeAt.getY() - 4);
    }

    /**
     * Compass ticks on the inner edge of the grey band, pointing outward.
     * Every degree is a short mark, every 5 a longer one, every 10 the longest,
     * with the 000-style number on the grey line beyond the tick.
     */
    private static void paintDegreeTicks(Graphics2D g, ViewTransform tx,
            double greyInnerNm, double greyOuterNm) {
        double bandNm = greyOuterNm - greyInnerNm;
        g.setColor(TICK);
        paintTickRun(g, tx, greyInnerNm, bandNm, 1, 0.28, 1.0f);
        paintTickRun(g, tx, greyInnerNm, bandNm, 5, 0.42, 1.2f);
        paintTickRun(g, tx, greyInnerNm, bandNm, 10, 0.55, 1.6f);

        g.setFont(DEGREE_FONT);
        FontMetrics metrics = g.getFontMetrics();
        double numberNm = greyInnerNm + bandNm * 0.78;
        for (int bearing = 0; bearing < 360; bearing += 10) {
            String text = degreeText(bearing);
            ScreenPoint at = Geom.toScreen(tx, numberNm, bearing);
            int x = at.getX() - metrics.stringWidth(text) / 2;
            int y = at.getY() + metrics.getAscent() / 2 - 1;
            g.drawString(text, x, y);
        }
    }

    /** One set of radial ticks, from the inner edge of the grey band toward the outer edge. */
    private static void paintTickRun(Graphics2D g, ViewTransform tx, double greyInnerNm,
            double bandNm, int stepDeg, double lengthFrac, float widthPx) {
        g.setStroke(new BasicStroke(widthPx, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
        double outerTickNm = greyInnerNm + bandNm * lengthFrac;
        for (int bearing = 0; bearing < 360; bearing += stepDeg) {
            if (stepDeg < 10 && bearing % 10 == 0) {
                continue;
            }
            if (stepDeg < 5 && bearing % 5 == 0) {
                continue;
            }
            ScreenPoint inner = Geom.toScreen(tx, greyInnerNm, bearing);
            ScreenPoint outer = Geom.toScreen(tx, outerTickNm, bearing);
            g.drawLine(inner.getX(), inner.getY(), outer.getX(), outer.getY());
        }
    }

    /** 0, 10, and 90 become 000, 010, and 090. */
    private static String degreeText(int bearing) {
        if (bearing < 10) {
            return "00" + bearing;
        }
        if (bearing < 100) {
            return "0" + bearing;
        }
        return Integer.toString(bearing);
    }

    public void collectSelectables(List<Selectable> out, GraphicsSceneState scene,
                                   int width, int height) {
    }
}
