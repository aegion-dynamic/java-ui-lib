package com.ecs.display.plot.geo;

import java.util.ArrayList;
import java.util.List;

import com.ecs.display.plot.log.PlotLog;

/**
 * Uniform Catmull-Rom spline through Cartesian control points.
 * Endpoints are duplicated so the curve reaches the first and last point.
 */
public final class CatmullRom {

    private static final String NULL_RETURN = "null value encountered; returning";

    private CatmullRom() {
    }

    /**
     * Sample the spline. Returns an empty list when fewer than 2 points.
     * {@code samplesPerSegment} is how many steps between each pair of controls.
     */
    public static List<Cartesian> sample(Cartesian[] controls, int samplesPerSegment) {
        List<Cartesian> out = new ArrayList<Cartesian>();
        if (controls == null) {
            PlotLog.debug("controls", controls, NULL_RETURN);
            return out;
        }
        if (controls.length < 2) {
            return out;
        }
        int steps = samplesPerSegment < 1 ? 1 : samplesPerSegment;
        Cartesian[] pts = pad(controls);
        for (int i = 0; i < controls.length - 1; i++) {
            Cartesian p0 = pts[i];
            Cartesian p1 = pts[i + 1];
            Cartesian p2 = pts[i + 2];
            Cartesian p3 = pts[i + 3];
            for (int s = 0; s < steps; s++) {
                double t = (double) s / (double) steps;
                out.add(point(p0, p1, p2, p3, t));
            }
        }
        out.add(controls[controls.length - 1].copy());
        return out;
    }

    private static Cartesian[] pad(Cartesian[] controls) {
        Cartesian[] pts = new Cartesian[controls.length + 2];
        pts[0] = controls[0];
        for (int i = 0; i < controls.length; i++) {
            pts[i + 1] = controls[i];
        }
        pts[pts.length - 1] = controls[controls.length - 1];
        return pts;
    }

    private static Cartesian point(Cartesian p0, Cartesian p1, Cartesian p2, Cartesian p3, double t) {
        double t2 = t * t;
        double t3 = t2 * t;
        double x = 0.5 * ((2.0 * p1.getXNm())
                + (-p0.getXNm() + p2.getXNm()) * t
                + (2.0 * p0.getXNm() - 5.0 * p1.getXNm() + 4.0 * p2.getXNm() - p3.getXNm()) * t2
                + (-p0.getXNm() + 3.0 * p1.getXNm() - 3.0 * p2.getXNm() + p3.getXNm()) * t3);
        double y = 0.5 * ((2.0 * p1.getYNm())
                + (-p0.getYNm() + p2.getYNm()) * t
                + (2.0 * p0.getYNm() - 5.0 * p1.getYNm() + 4.0 * p2.getYNm() - p3.getYNm()) * t2
                + (-p0.getYNm() + 3.0 * p1.getYNm() - 3.0 * p2.getYNm() + p3.getYNm()) * t3);
        return new Cartesian(x, y);
    }
}
