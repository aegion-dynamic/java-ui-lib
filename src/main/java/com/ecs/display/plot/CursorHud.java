package com.ecs.display.plot;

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
 * Bottom-right cursor readout: lat, long, range, bearing under the pointer.
 */
public final class CursorHud {

    private static final Color LABEL = new Color(150, 160, 170);
    private static final Font FONT = new Font("Dialog", Font.PLAIN, 11);
    private static final int MARGIN = 10;
    /** Extra lift above the bottom grid lon labels. */
    private static final int BOTTOM_PAD = 18;
    private static final int LINE_GAP = 14;

    private CursorHud() {
    }

    /**
     * Draw cursor lat, long, range, bearing at the bottom-right of the view.
     * Conversion uses the current scene centre and range span.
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
