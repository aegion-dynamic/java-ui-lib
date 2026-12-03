package com.ecs.display.plot;

import com.ecs.display.plot.geo.DistanceUnit;
import com.ecs.display.plot.geo.GeoMath;
import com.ecs.display.plot.geo.LatLon;
import com.ecs.display.plot.geo.ViewTransform;

/**
 * Snapshot of PPI data drawn by the layers.
 * Range is always stored in nautical miles; {@link #displayUnit} only affects labels.
 * Zoom is the geographic span ({@link #rangeNm}).
 */
public class GraphicsSceneState {

    private static final double MIN_RANGE_NM = 0.05;
    private static final double MAX_RANGE_NM = 500.0;
    private static final double ZOOM_STEP = 0.1;

    /** Half-angle of each baffle wedge from dead astern (degrees). */
    public static final double BAFFLE_DELTA_DEG = 30.0;

    /** Default dial inner / outer radii in nautical miles. */
    public static final double DIAL_INNER_NM = 36.0;
    public static final double DIAL_OUTER_NM = 45.0;

    /** @deprecated use {@link #DIAL_INNER_NM} */
    public static final double DIAL_RANGE_NM = DIAL_INNER_NM;

    /** Default range-ring radii in nautical miles. */
    public static final double[] RANGE_RING_NM = new double[] {9, 18, 27};

    private LatLon centre;
    private double rangeNm;
    private double courseDeg;
    private double speedKnots;
    private DistanceUnit displayUnit;
    private double gridStepDeg;
    private double[] rangeRingsNm;
    private double dialInnerNm;
    private double dialOuterNm;
    private LatLon[] trailPoints;
    private LatLon target;

    public GraphicsSceneState() {
        centre = new LatLon(15.0, 70.0);
        rangeNm = DIAL_OUTER_NM;
        courseDeg = 0.0;
        speedKnots = 12.0;
        displayUnit = DistanceUnit.NM;
        gridStepDeg = 0.25;
        rangeRingsNm = copyRings(RANGE_RING_NM);
        dialInnerNm = DIAL_INNER_NM;
        dialOuterNm = DIAL_OUTER_NM;
        trailPoints = defaultTrail();
        target = defaultTarget();
    }

    private static double[] copyRings(double[] src) {
        if (src == null) {
            return new double[0];
        }
        double[] out = new double[src.length];
        System.arraycopy(src, 0, out, 0, src.length);
        return out;
    }

    /**
     * Sample trail sized for the default 45 Nm span about (15°N, 70°E).
     * Roughly 25–30 Nm of path with a clear Catmull-Rom bend.
     */
    private static LatLon[] defaultTrail() {
        return new LatLon[] {
            new LatLon(14.70, 69.70),
            new LatLon(14.85, 69.80),
            new LatLon(14.95, 69.95),
            new LatLon(15.05, 70.10),
            new LatLon(15.20, 70.25),
            new LatLon(15.35, 70.30)
        };
    }

    /** Demo target NE of centre, beyond the sample trail tip. */
    private static LatLon defaultTarget() {
        return new LatLon(15.45, 70.40);
    }

    public GraphicsSceneState copy() {
        GraphicsSceneState other = new GraphicsSceneState();
        other.centre = centre == null ? null : centre.copy();
        other.rangeNm = rangeNm;
        other.courseDeg = courseDeg;
        other.speedKnots = speedKnots;
        other.displayUnit = displayUnit;
        other.gridStepDeg = gridStepDeg;
        other.rangeRingsNm = copyRings(rangeRingsNm);
        other.dialInnerNm = dialInnerNm;
        other.dialOuterNm = dialOuterNm;
        if (trailPoints == null) {
            other.trailPoints = null;
        } else {
            other.trailPoints = new LatLon[trailPoints.length];
            for (int i = 0; i < trailPoints.length; i++) {
                other.trailPoints[i] = trailPoints[i] == null ? null : trailPoints[i].copy();
            }
        }
        other.target = target == null ? null : target.copy();
        return other;
    }

    public LatLon getCentre() {
        return centre;
    }

    public void setCentre(LatLon centre) {
        this.centre = centre == null ? new LatLon(0, 0) : centre;
    }

    public double getRangeNm() {
        return rangeNm;
    }

    public void setRangeNm(double rangeNm) {
        this.rangeNm = clampRange(rangeNm);
    }

    /** Own-ship course in degrees true (0 = north, clockwise). */
    public double getCourseDeg() {
        return courseDeg;
    }

    public void setCourseDeg(double courseDeg) {
        double c = courseDeg % 360.0;
        if (c < 0) {
            c += 360.0;
        }
        this.courseDeg = c;
    }

    /**
     * Own-ship speed in knots.
     * The course vector length on the PPI is this many nautical miles (1 hour look-ahead).
     */
    public double getSpeedKnots() {
        return speedKnots;
    }

    public void setSpeedKnots(double speedKnots) {
        this.speedKnots = speedKnots < 0 ? 0 : speedKnots;
    }

    public DistanceUnit getDisplayUnit() {
        return displayUnit == null ? DistanceUnit.NM : displayUnit;
    }

    public void setDisplayUnit(DistanceUnit displayUnit) {
        this.displayUnit = displayUnit == null ? DistanceUnit.NM : displayUnit;
    }

    public double getGridStepDeg() {
        return gridStepDeg;
    }

    public void setGridStepDeg(double gridStepDeg) {
        this.gridStepDeg = gridStepDeg <= 0 ? 0.25 : gridStepDeg;
    }

    /** Range-ring radii in Nm (defaults 9, 18, 27). */
    public double[] getRangeRingsNm() {
        return copyRings(rangeRingsNm);
    }

    public void setRangeRingsNm(double[] rangeRingsNm) {
        this.rangeRingsNm = copyRings(rangeRingsNm);
    }

    /** Dial annulus inner radius in Nm (default 36). */
    public double getDialInnerNm() {
        return dialInnerNm;
    }

    public void setDialInnerNm(double dialInnerNm) {
        this.dialInnerNm = dialInnerNm <= 0 ? DIAL_INNER_NM : dialInnerNm;
    }

    /** Dial annulus outer radius in Nm (default 45). */
    public double getDialOuterNm() {
        return dialOuterNm;
    }

    public void setDialOuterNm(double dialOuterNm) {
        this.dialOuterNm = dialOuterNm <= 0 ? DIAL_OUTER_NM : dialOuterNm;
    }

    /** @deprecated use {@link #getDialOuterNm()} */
    public double getDialRangeNm() {
        return getDialOuterNm();
    }

    /** @deprecated use {@link #setDialOuterNm(double)} */
    public void setDialRangeNm(double dialRangeNm) {
        setDialOuterNm(dialRangeNm);
    }

    public LatLon[] getTrailPoints() {
        return trailPoints;
    }

    public void setTrailPoints(LatLon[] trailPoints) {
        this.trailPoints = trailPoints;
    }

    /** Target geographic position; null when unset. */
    public LatLon getTarget() {
        return target;
    }

    public void setTarget(LatLon target) {
        this.target = target;
    }

    /** Shrink geographic span by 10% (zoom in). */
    public void zoomIn() {
        setRangeNm(rangeNm * (1.0 - ZOOM_STEP));
    }

    /** Grow geographic span by 10% (zoom out). */
    public void zoomOut() {
        setRangeNm(rangeNm * (1.0 + ZOOM_STEP));
    }

    /**
     * Lat/lon window for the given view size.
     * Uses the same transform the layers paint with.
     */
    public ViewTransform.LatLonBounds latLonBounds(int width, int height) {
        ViewTransform tx = new ViewTransform(centre, rangeNm, width, height);
        return tx.bounds();
    }

    /** Half-span in degrees of latitude for the current range. */
    public double latHalfSpanDeg() {
        return GeoMath.latHalfSpanDeg(rangeNm);
    }

    /** Half-span in degrees of longitude for the current range at the centre latitude. */
    public double lonHalfSpanDeg() {
        double lat = centre == null ? 0 : centre.getLatDeg();
        return GeoMath.lonHalfSpanDeg(rangeNm, lat);
    }

    private static double clampRange(double value) {
        if (value < MIN_RANGE_NM) {
            return MIN_RANGE_NM;
        }
        if (value > MAX_RANGE_NM) {
            return MAX_RANGE_NM;
        }
        return value;
    }
}
