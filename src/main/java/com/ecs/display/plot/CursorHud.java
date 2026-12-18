package com.ecs.display.plot;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import com.ecs.display.plot.geo.Cartesian;
import com.ecs.display.plot.geo.DistanceUnit;
import com.ecs.display.plot.geo.LatLon;
import com.ecs.display.plot.geo.PolarMath;
import com.ecs.display.plot.geo.RangeBearing;
import com.ecs.display.plot.geo.ViewTransform;
import com.ecs.display.plot.log.PlotFields;
import com.ecs.display.plot.log.PlotLog;

/**
 * PPI measuring cursor: circle centred on ownship, radius to the pointer,
 * with a line (and tip mark) from centre to that point, plus a lat/long/range
 * readout in the bottom-right.
 */
public final class CursorHud {

    private static final Color CURSOR = new Color(0x00, 0xE8, 0xD8);
    private static final Color LABEL = new Color(150, 160, 170);
    private static final Font FONT = new Font("Dialog", Font.PLAIN, 11);
    private static final int MARGIN = 10;
    /** Extra lift above the bottom grid lon labels. */
    private static final int BOTTOM_PAD = 18;
    private static final int LINE_GAP = 14;
    private static final int TIP = 6;

    private CursorHud() {
    }

    /**
     * Draw the measuring circle and radius line, then the bottom-right readout.
     * Radius is the screen distance from view centre to {@code (px, py)}.
     */
    public static void paint(Graphics2D g, int width, int height, GraphicsSceneState scene,
                             int px, int py) {
        if (!PlotLog.requireNonNull("CursorHud", "g", g)) {
            return;
        }
        if (!PlotLog.requireNonNull("CursorHud", "scene", scene)) {
            return;
        }
        if (scene.getCentre() == null) {
            PlotLog.missing("CursorHud", "centre", PlotFields.scene(scene));
            return;
        }
        if (width < 40 || height < 40) {
            PlotLog.invalid("CursorHud",
                    "view too small width=" + width + " height=" + height);
            return;
        }

        int cx = width / 2;
        int cy = height / 2;
        double dx = px - cx;
        double dy = py - cy;
        int radius = (int) Math.round(Math.sqrt(dx * dx + dy * dy));
        if (radius < 1) {
            radius = 1;
        }

        g.setColor(CURSOR);
        g.setStroke(new BasicStroke(1.5f));
        g.drawOval(cx - radius, cy - radius, radius * 2, radius * 2);
        g.drawLine(cx, cy, px, py);
        // Tip mark at the pointer (arrow position).
        g.drawLine(px - TIP, py, px + TIP, py);
        g.drawLine(px, py - TIP, px, py + TIP);

        ViewTransform tx = new ViewTransform(scene.getCentre(), scene.worldRangeNm(), width, height);
        Cartesian local = tx.fromScreen(px, py);
        LatLon geo = tx.toLatLon(local);
        RangeBearing rb = PolarMath.toRangeBearing(local);
        DistanceUnit unit = scene.getDisplayUnit();

        String latLong = "lat " + formatDeg(geo.getLatDeg())
                + ", long " + formatDeg(geo.getLonDeg());
        String rangeBearing = "range " + unit.format(rb.getRangeNm())
                + ", bearing " + formatBearing(rb.getBearingDeg());

        g.setFont(FONT);
        g.setColor(LABEL);
        FontMetrics fm = g.getFontMetrics();
        int yRange = height - MARGIN - BOTTOM_PAD;
        int yLat = yRange - LINE_GAP;
        g.drawString(latLong, width - MARGIN - fm.stringWidth(latLong), yLat);
        g.drawString(rangeBearing, width - MARGIN - fm.stringWidth(rangeBearing), yRange);
    }

    private static String formatDeg(double deg) {
        double scaled = Math.round(deg * 10000.0) / 10000.0;
        return Double.toString(scaled);
    }

    private static String formatBearing(double bearingDeg) {
        double scaled = Math.round(bearingDeg * 10.0) / 10.0;
        return Double.toString(scaled) + "\u00B0";
    }
}
