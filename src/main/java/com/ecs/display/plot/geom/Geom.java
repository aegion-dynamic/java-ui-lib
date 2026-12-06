package com.ecs.display.plot.geom;

import java.awt.geom.Path2D;
import java.util.List;

import com.ecs.display.plot.geo.Cartesian;
import com.ecs.display.plot.geo.CatmullRom;
import com.ecs.display.plot.geo.GeoMath;
import com.ecs.display.plot.geo.LatLon;
import com.ecs.display.plot.geo.PolarMath;
import com.ecs.display.plot.geo.ViewTransform;
import com.ecs.display.plot.log.PlotLog;

/**
 * Pure position helpers: bearing/range and lat/lon to screen via Cartesian.
 * No mutable state beyond Path2D construction helpers.
 */
public final class Geom {

    private static final double METRES_PER_NM = 1852.0;
    private static final String NULL_RETURN = "null value encountered; returning";

    private Geom() {
    }

    /** Convert metres to nautical miles. */
    public static double metresToNm(double metres) {
        return metres / METRES_PER_NM;
    }

    public static ScreenPoint toScreen(ViewTransform tx, Cartesian c) {
        if (tx == null) {
            PlotLog.debug("tx", tx, NULL_RETURN);
            return new ScreenPoint(0, 0);
        }
        if (c == null) {
            PlotLog.debug("c", c, NULL_RETURN);
            return new ScreenPoint(0, 0);
        }
        return new ScreenPoint(tx.toScreenX(c), tx.toScreenY(c));
    }

    public static ScreenPoint toScreen(ViewTransform tx, double rangeNm, double bearingDeg) {
        return toScreen(tx, PolarMath.toCartesian(rangeNm, bearingDeg));
    }

    public static ScreenPoint latLonToScreen(ViewTransform tx, LatLon point, LatLon centre) {
        if (tx == null) {
            PlotLog.debug("tx", tx, NULL_RETURN);
            return new ScreenPoint(0, 0);
        }
        return toScreen(tx, tx.scale(GeoMath.toCartesian(point, centre)));
    }

    public static Cartesian add(Cartesian a, Cartesian b) {
        if (a == null) {
            PlotLog.debug("a", a, NULL_RETURN);
            return b == null ? new Cartesian(0, 0) : b.copy();
        }
        if (b == null) {
            PlotLog.debug("b", b, NULL_RETURN);
            return a.copy();
        }
        return new Cartesian(a.getXNm() + b.getXNm(), a.getYNm() + b.getYNm());
    }

    public static Cartesian subtract(Cartesian a, Cartesian b) {
        if (a == null) {
            PlotLog.debug("a", a, NULL_RETURN);
            return b == null ? new Cartesian(0, 0)
                    : new Cartesian(-b.getXNm(), -b.getYNm());
        }
        if (b == null) {
            PlotLog.debug("b", b, NULL_RETURN);
            return a.copy();
        }
        return new Cartesian(a.getXNm() - b.getXNm(), a.getYNm() - b.getYNm());
    }

    /**
     * Point at {@code rangeNm} / {@code bearingDeg} from an arbitrary Cartesian origin
     * (not only view centre).
     */
    public static Cartesian offsetFrom(Cartesian origin, double rangeNm, double bearingDeg) {
        return add(origin, PolarMath.toCartesian(rangeNm, bearingDeg));
    }

    /** Screen point for a bearing/range offset from an arbitrary Cartesian origin. */
    public static ScreenPoint toScreenFrom(ViewTransform tx, Cartesian origin,
            double rangeNm, double bearingDeg) {
        return toScreen(tx, offsetFrom(origin, rangeNm, bearingDeg));
    }

    /** True bearing from {@code from} to {@code to} (degrees, 0 = north, clockwise). */
    public static double bearingBetween(Cartesian from, Cartesian to) {
        return PolarMath.toRangeBearing(subtract(to, from)).getBearingDeg();
    }

    /** Range in Nm from {@code from} to {@code to}. */
    public static double rangeBetween(Cartesian from, Cartesian to) {
        return PolarMath.toRangeBearing(subtract(to, from)).getRangeNm();
    }

    /**
     * Half-chord length so a line offset {@code offsetNm} along course meets circle radius R.
     */
    public static double dialReachHalfNm(double outerDialNm, double offsetNm) {
        double o = Math.abs(offsetNm);
        if (o >= outerDialNm) {
            return 0;
        }
        return Math.sqrt(outerDialNm * outerDialNm - o * o);
    }

    /**
     * Endpoints of a line perpendicular to {@code bearingDeg} through a point offset along
     * that bearing, reaching the outer dial circle.
     */
    public static ScreenPoint[] perpChord(ViewTransform tx, double bearingDeg,
            double offsetNm, double outerDialNm) {
        double halfLen = dialReachHalfNm(outerDialNm, offsetNm);
        Cartesian mid = PolarMath.toCartesian(offsetNm, bearingDeg);
        Cartesian a = PolarMath.toCartesian(halfLen, bearingDeg + 90.0);
        Cartesian b = PolarMath.toCartesian(halfLen, bearingDeg - 90.0);
        ScreenPoint[] ends = new ScreenPoint[2];
        ends[0] = toScreen(tx, add(mid, a));
        ends[1] = toScreen(tx, add(mid, b));
        return ends;
    }

    /**
     * Arrowhead triangle at the tip of a course vector of length {@code tipNm}.
     * Index 0 is the tip; 1 and 2 are the wings.
     */
    public static ScreenPoint[] arrowHead(ViewTransform tx, double tipNm, double courseDeg,
            double headNm) {
        Cartesian tip = PolarMath.toCartesian(tipNm, courseDeg);
        Cartesian left = PolarMath.toCartesian(headNm, courseDeg + 155.0);
        Cartesian right = PolarMath.toCartesian(headNm, courseDeg - 155.0);
        ScreenPoint[] pts = new ScreenPoint[3];
        pts[0] = toScreen(tx, tip);
        pts[1] = toScreen(tx, add(tip, left));
        pts[2] = toScreen(tx, add(tip, right));
        return pts;
    }

    /**
     * Own-ship triangle mark oriented to course.
     * Index 0 tip, 1 port, 2 starboard.
     */
    public static ScreenPoint[] shipMark(ViewTransform tx, double courseDeg, double markNm) {
        Cartesian tip = PolarMath.toCartesian(markNm, courseDeg);
        Cartesian port = PolarMath.toCartesian(markNm * 0.55, courseDeg + 140.0);
        Cartesian stbd = PolarMath.toCartesian(markNm * 0.55, courseDeg - 140.0);
        ScreenPoint[] pts = new ScreenPoint[3];
        pts[0] = toScreen(tx, tip);
        pts[1] = toScreen(tx, port);
        pts[2] = toScreen(tx, stbd);
        return pts;
    }

    /**
     * Baffle wedge outline including centre as first point, then arc from start to end bearing.
     */
    public static ScreenPoint[] baffleWedge(ViewTransform tx, double startBearingDeg,
            double endBearingDeg, double radiusNm, int steps) {
        int n = steps < 1 ? 1 : steps;
        ScreenPoint[] pts = new ScreenPoint[n + 2];
        pts[0] = new ScreenPoint(tx.centreX(), tx.centreY());
        for (int i = 0; i <= n; i++) {
            double t = (double) i / (double) n;
            double bearing = startBearingDeg + (endBearingDeg - startBearingDeg) * t;
            pts[i + 1] = toScreen(tx, radiusNm, bearing);
        }
        return pts;
    }

    /**
     * Catmull-Rom samples in local Cartesian for a lat/lon control polyline.
     */
    public static Cartesian[] trailSamples(LatLon[] controls, LatLon centre, int samplesPerSeg) {
        return trailSamples(controls, centre, samplesPerSeg, 1.0);
    }

    /** Same samples, stretched by the header-range scale. */
    public static Cartesian[] trailSamples(LatLon[] controls, LatLon centre, int samplesPerSeg,
            double worldScale) {
        if (controls == null) {
            PlotLog.debug("controls", controls, NULL_RETURN);
            return new Cartesian[0];
        }
        if (centre == null) {
            PlotLog.debug("centre", centre, NULL_RETURN);
            return new Cartesian[0];
        }
        if (controls.length < 2) {
            return new Cartesian[0];
        }
        double scale = worldScale <= 0 ? 1.0 : worldScale;
        Cartesian[] local = new Cartesian[controls.length];
        for (int i = 0; i < controls.length; i++) {
            Cartesian raw = GeoMath.toCartesian(controls[i], centre);
            local[i] = raw == null ? null
                    : new Cartesian(raw.getXNm() * scale, raw.getYNm() * scale);
        }
        List<Cartesian> samples = CatmullRom.sample(local, samplesPerSeg);
        Cartesian[] out = new Cartesian[samples.size()];
        for (int i = 0; i < samples.size(); i++) {
            out[i] = samples.get(i);
        }
        return out;
    }

    public static int[] xs(ScreenPoint[] pts) {
        int[] out = new int[pts.length];
        for (int i = 0; i < pts.length; i++) {
            out[i] = pts[i].getX();
        }
        return out;
    }

    public static int[] ys(ScreenPoint[] pts) {
        int[] out = new int[pts.length];
        for (int i = 0; i < pts.length; i++) {
            out[i] = pts[i].getY();
        }
        return out;
    }

    /**
     * Append a circular arc about {@code origin} from {@code startBearingDeg} to
     * {@code endBearingDeg} (degrees true, clockwise-friendly shortest signed delta)
     * at radius {@code rangeNm}, approximated with cubic Bezier segments.
     */
    public static void appendCircularArcBezier(Path2D.Double path, ViewTransform tx,
            Cartesian origin, double rangeNm, double startBearingDeg, double endBearingDeg) {
        if (path == null) {
            PlotLog.debug("path", path, NULL_RETURN);
            return;
        }
        if (tx == null) {
            PlotLog.debug("tx", tx, NULL_RETURN);
            return;
        }
        if (origin == null) {
            PlotLog.debug("origin", origin, NULL_RETURN);
            return;
        }
        if (rangeNm <= 0) {
            return;
        }
        double delta = endBearingDeg - startBearingDeg;
        while (delta > 180.0) {
            delta -= 360.0;
        }
        while (delta < -180.0) {
            delta += 360.0;
        }
        if (Math.abs(delta) < 1.0e-6) {
            return;
        }
        int segments = (int) Math.ceil(Math.abs(delta) / 90.0);
        if (segments < 1) {
            segments = 1;
        }
        double step = delta / segments;
        double bearing = startBearingDeg;
        for (int i = 0; i < segments; i++) {
            double b0 = bearing;
            double b1 = bearing + step;
            appendArcSegment(path, tx, origin, rangeNm, b0, b1);
            bearing = b1;
        }
    }

    private static void appendArcSegment(Path2D.Double path, ViewTransform tx, Cartesian origin,
            double rangeNm, double startBearingDeg, double endBearingDeg) {
        double deltaDeg = endBearingDeg - startBearingDeg;
        double deltaRad = Math.toRadians(deltaDeg);
        double absDelta = Math.abs(deltaRad);
        if (absDelta < 1.0e-9) {
            return;
        }
        double kappa = (4.0 / 3.0) * Math.tan(absDelta / 4.0);
        double handleNm = rangeNm * kappa;
        double sign = deltaDeg >= 0 ? 1.0 : -1.0;

        Cartesian p0 = offsetFrom(origin, rangeNm, startBearingDeg);
        Cartesian p3 = offsetFrom(origin, rangeNm, endBearingDeg);
        // Tangent for increasing bearing is +90° from radial; reverse for decreasing.
        Cartesian t0 = PolarMath.toCartesian(handleNm, startBearingDeg + sign * 90.0);
        Cartesian t1 = PolarMath.toCartesian(handleNm, endBearingDeg - sign * 90.0);
        Cartesian p1 = add(p0, t0);
        Cartesian p2 = add(p3, t1);

        ScreenPoint s0 = toScreen(tx, p0);
        ScreenPoint s1 = toScreen(tx, p1);
        ScreenPoint s2 = toScreen(tx, p2);
        ScreenPoint s3 = toScreen(tx, p3);
        if (path.getCurrentPoint() == null) {
            path.moveTo(s0.getX(), s0.getY());
        } else {
            path.lineTo(s0.getX(), s0.getY());
        }
        path.curveTo(s1.getX(), s1.getY(), s2.getX(), s2.getY(), s3.getX(), s3.getY());
    }
}
