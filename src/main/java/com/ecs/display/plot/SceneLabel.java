package com.ecs.display.plot;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

import com.ecs.display.plot.log.PlotLog;

/**
 * Shared PPI text label drawing next to a screen mark.
 */
public final class SceneLabel {

    private static final Font FONT = new Font("Dialog", Font.PLAIN, 12);
    private static final int DX = 12;
    private static final int DY = -10;
    private static final String NULL_RETURN = "null value encountered; returning";

    private SceneLabel() {
    }

    /**
     * Draw {@code label} offset from screen point ({@code x}, {@code y}).
     * Empty or null labels are skipped.
     */
    public static void draw(Graphics2D g, int x, int y, String label, Color color) {
        if (g == null) {
            PlotLog.debug("g", g, NULL_RETURN);
            return;
        }
        if (label == null) {
            PlotLog.debug("label", label, NULL_RETURN);
            return;
        }
        if (label.length() == 0) {
            return;
        }
        if (color == null) {
            PlotLog.debug("color", color, NULL_RETURN);
            return;
        }
        g.setFont(FONT);
        g.setColor(color);
        g.drawString(label, x + DX, y + DY);
    }

    /**
     * Same as {@link #draw} with an extra vertical pixel offset (stacked labels).
     */
    public static void drawOffset(Graphics2D g, int x, int y, String label, Color color,
                                  int extraDy) {
        if (g == null) {
            PlotLog.debug("g", g, NULL_RETURN);
            return;
        }
        if (label == null) {
            PlotLog.debug("label", label, NULL_RETURN);
            return;
        }
        if (label.length() == 0) {
            return;
        }
        if (color == null) {
            PlotLog.debug("color", color, NULL_RETURN);
            return;
        }
        g.setFont(FONT);
        g.setColor(color);
        g.drawString(label, x + DX, y + DY + extraDy);
    }
}
