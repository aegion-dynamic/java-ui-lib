package com.ecs.display.plot.geom;

import java.util.List;

import com.ecs.display.plot.geo.Cartesian;
import com.ecs.display.plot.geo.CatmullRom;
import com.ecs.display.plot.geo.GeoMath;
import com.ecs.display.plot.geo.LatLon;
import com.ecs.display.plot.geo.PolarMath;
import com.ecs.display.plot.geo.ViewTransform;

/**
 * Pure position helpers: bearing/range and lat/lon to screen via Cartesian.
 * No Graphics, no mutable state.
 */
public final class Geom {

    private Geom() {
    }

    public static ScreenPoint toScreen(ViewTransform tx, Cartesian c) {
        if (tx == null || c == null) {
            return new ScreenPoint(0, 0);
        }
        return new ScreenPoint(tx.toScreenX(c), tx.toScreenY(c));
    }

    public static ScreenPoint toScreen(ViewTransform tx, double rangeNm, double bearingDeg) {
        return toScreen(tx, PolarMath.toCartesian(rangeNm, bearingDeg));
    }

    public static ScreenPoint latLonToScreen(ViewTransform tx, LatLon point, LatLon centre) {
        return toScreen(tx, GeoMath.toCartesian(point, centre));
    }

    public static Cartesian add(Cartesian a, Cartesian b) {
        if (a == null) {
            return b == null ? new Cartesian(0, 0) : b.copy();
        }
        if (b == null) {
            return a.copy();
        }
        return new Cartesian(a.getXNm() + b.getXNm(), a.getYNm() + b.getYNm());
    }

    public static Cartesian subtract(Cartesian a, Cartesian b) {
        if (a == null) {
            return b == null ? new Cartesian(0, 0)
                    : new Cartesian(-b.getXNm(), -b.getYNm());
        }
        if (b == null) {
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
     * Endpoints of a line perpendicular to course through a point offset along course,
     * reaching the outer dial circle.
     */
    public static ScreenPoint[] perpChord(ViewTransform tx, double courseDeg,
            double offsetNm, double outerDialNm) {
        double halfLen = dialReachHalfNm(outerDialNm, offsetNm);
        Cartesian mid = PolarMath.toCartesian(offsetNm, courseDeg);
        Cartesian a = PolarMath.toCartesian(halfLen, courseDeg + 90.0);
        Cartesian b = PolarMath.toCartesian(halfLen, courseDeg - 90.0);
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
        if (controls == null || controls.length < 2 || centre == null) {
            return new Cartesian[0];
        }
        Cartesian[] local = new Cartesian[controls.length];
        for (int i = 0; i < controls.length; i++) {
            local[i] = GeoMath.toCartesian(controls[i], centre);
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
}
