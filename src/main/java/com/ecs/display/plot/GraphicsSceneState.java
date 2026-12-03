package com.ecs.display.plot;

import com.ecs.display.plot.geo.DistanceUnit;
import com.ecs.display.plot.geo.GeoMath;
import com.ecs.display.plot.geo.LatLon;
import com.ecs.display.plot.geo.ViewTransform;

/**
 * Snapshot of PPI data drawn by the layers.
 * Range is always stored in nautical miles; {@link #displayUnit} only affects labels.
 * Zoom is the geographic span ({@link #rangeNm}), a variable half-span centred on ownship.
 * Ownship lives in {@link #ownship}; contacts live in {@link #engagements}.
 * Layers may still read centre / course / speed and the first target / trail through adapters.
 */
public class GraphicsSceneState {

    private static final double MIN_RANGE_NM = 0.05;
    private static final double MAX_RANGE_NM = 500.0;
    private static final double DEFAULT_RANGE_NM = 70.0;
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

    private OwnshipData ownship;
    private double rangeNm;
    private DistanceUnit displayUnit;
    private double gridStepDeg;
    private double[] rangeRingsNm;
    private double dialInnerNm;
    private double dialOuterNm;
    private EngagementData[] engagements;
    private String[] visibleEngagementIds;

    public GraphicsSceneState() {
        ownship = new OwnshipData();
        rangeNm = DEFAULT_RANGE_NM;
        displayUnit = DistanceUnit.NM;
        gridStepDeg = 0.25;
        rangeRingsNm = copyRings(RANGE_RING_NM);
        dialInnerNm = DIAL_INNER_NM;
        dialOuterNm = DIAL_OUTER_NM;
        engagements = new EngagementData[] { defaultEngagement() };
        visibleEngagementIds = new String[] { "1" };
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
     * Sample trail sized for a wide span about (15°N, 70°E).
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
    private static LatLon defaultTargetPosition() {
        return new LatLon(15.45, 70.40);
    }

    private static EngagementData defaultEngagement() {
        TargetData target = new TargetData();
        target.setPosition(defaultTargetPosition());
        target.setCourseDeg(0.0);
        target.setSpeedKnots(0.0);

        WeaponData weapon = new WeaponData();
        weapon.setTrailPoints(defaultTrail());

        EngagementData engagement = new EngagementData();
        engagement.setId("1");
        engagement.setTargets(new TargetData[] { target });
        engagement.setWeapons(new WeaponData[] { weapon });
        return engagement;
    }

    public GraphicsSceneState copy() {
        GraphicsSceneState other = new GraphicsSceneState();
        other.ownship = ownship == null ? new OwnshipData() : ownship.copy();
        other.rangeNm = rangeNm;
        other.displayUnit = displayUnit;
        other.gridStepDeg = gridStepDeg;
        other.rangeRingsNm = copyRings(rangeRingsNm);
        other.dialInnerNm = dialInnerNm;
        other.dialOuterNm = dialOuterNm;
        other.engagements = copyEngagements(engagements);
        other.visibleEngagementIds = copyIds(visibleEngagementIds);
        return other;
    }

    /** Ownship snapshot (deep copy). */
    public OwnshipData getOwnship() {
        return ownship == null ? new OwnshipData() : ownship.copy();
    }

    public void setOwnship(OwnshipData ownship) {
        this.ownship = ownship == null ? new OwnshipData() : ownship.copy();
    }

    private OwnshipData ensureOwnship() {
        if (ownship == null) {
            ownship = new OwnshipData();
        }
        return ownship;
    }

    /** Geographic point at view centre (ownship position adapter). */
    public LatLon getCentre() {
        return ensureOwnship().getPosition();
    }

    public void setCentre(LatLon centre) {
        ensureOwnship().setPosition(centre == null ? new LatLon(0, 0) : centre);
    }

    /**
     * Half-span from ownship centre to the nearer view edge, always nautical miles.
     * Variable input for a future external range control.
     */
    public double getRangeNm() {
        return rangeNm;
    }

    public void setRangeNm(double rangeNm) {
        this.rangeNm = clampRange(rangeNm);
    }

    /** Own-ship course in degrees true (0 = north, clockwise). */
    public double getCourseDeg() {
        return ensureOwnship().getCourseDeg();
    }

    public void setCourseDeg(double courseDeg) {
        ensureOwnship().setCourseDeg(courseDeg);
    }

    /**
     * Own-ship speed in knots.
     * The course vector length on the PPI is this many nautical miles (1 hour look-ahead).
     */
    public double getSpeedKnots() {
        return ensureOwnship().getSpeedKnots();
    }

    public void setSpeedKnots(double speedKnots) {
        ensureOwnship().setSpeedKnots(speedKnots);
    }

    /** Ownship safety radius in nautical miles. */
    public double getSafetyNm() {
        return ensureOwnship().getSafetyNm();
    }

    public void setSafetyNm(double safetyNm) {
        ensureOwnship().setSafetyNm(safetyNm);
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

    /** All engagements in this snapshot (deep copies). */
    public EngagementData[] getEngagements() {
        return copyEngagements(engagements);
    }

    public void setEngagements(EngagementData[] engagements) {
        this.engagements = copyEngagements(engagements);
    }

    /**
     * Ids of engagements considered visible on the PPI.
     * Stored for a later paint filter; not applied by layers yet.
     */
    public String[] getVisibleEngagementIds() {
        return copyIds(visibleEngagementIds);
    }

    public void setVisibleEngagementIds(String[] ids) {
        this.visibleEngagementIds = copyIds(ids);
    }

    /**
     * First engagement's first weapon trail (legacy adapter).
     * Empty or missing trail returns null so existing layers skip paint.
     */
    public LatLon[] getTrailPoints() {
        WeaponData weapon = firstWeapon();
        if (weapon == null) {
            return null;
        }
        LatLon[] trail = weapon.getTrailPoints();
        if (trail == null || trail.length == 0) {
            return null;
        }
        return WeaponData.copyTrail(trail);
    }

    public void setTrailPoints(LatLon[] trailPoints) {
        ensureFirstWeapon().setTrailPoints(WeaponData.copyTrail(trailPoints));
    }

    /**
     * First engagement's first target position (legacy adapter); null when unset.
     */
    public LatLon getTarget() {
        TargetData target = firstTarget();
        if (target == null || target.getPosition() == null) {
            return null;
        }
        return target.getPosition().copy();
    }

    public void setTarget(LatLon target) {
        TargetData first = ensureFirstTarget();
        first.setPosition(target == null ? null : target.copy());
    }

    /**
     * Replace the first target's position, course, and speed in one call.
     */
    public void setTargetData(LatLon position, double courseDeg, double speedKnots) {
        TargetData first = ensureFirstTarget();
        first.setPosition(position == null ? null : position.copy());
        first.setCourseDeg(courseDeg);
        first.setSpeedKnots(speedKnots);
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
     * Derived from ownship centre and {@link #rangeNm}; not a separate window input.
     */
    public ViewTransform.LatLonBounds latLonBounds(int width, int height) {
        ViewTransform tx = new ViewTransform(getCentre(), rangeNm, width, height);
        return tx.bounds();
    }

    /** Half-span in degrees of latitude for the current range (readout only). */
    public double latHalfSpanDeg() {
        return GeoMath.latHalfSpanDeg(rangeNm);
    }

    /** Half-span in degrees of longitude for the current range at the centre latitude. */
    public double lonHalfSpanDeg() {
        LatLon centre = getCentre();
        double lat = centre == null ? 0 : centre.getLatDeg();
        return GeoMath.lonHalfSpanDeg(rangeNm, lat);
    }

    private EngagementData ensureFirstEngagement() {
        if (engagements == null || engagements.length == 0 || engagements[0] == null) {
            EngagementData created = new EngagementData();
            created.setId("1");
            engagements = new EngagementData[] { created };
            if (visibleEngagementIds == null || visibleEngagementIds.length == 0) {
                visibleEngagementIds = new String[] { "1" };
            }
        }
        return engagements[0];
    }

    private TargetData firstTarget() {
        if (engagements == null || engagements.length == 0 || engagements[0] == null) {
            return null;
        }
        TargetData[] targets = engagements[0].getTargets();
        if (targets == null || targets.length == 0) {
            return null;
        }
        return targets[0];
    }

    private TargetData ensureFirstTarget() {
        EngagementData engagement = ensureFirstEngagement();
        TargetData[] targets = engagement.getTargets();
        if (targets == null || targets.length == 0 || targets[0] == null) {
            TargetData created = new TargetData();
            engagement.setTargets(new TargetData[] { created });
            return created;
        }
        return targets[0];
    }

    private WeaponData firstWeapon() {
        if (engagements == null || engagements.length == 0 || engagements[0] == null) {
            return null;
        }
        WeaponData[] weapons = engagements[0].getWeapons();
        if (weapons == null || weapons.length == 0) {
            return null;
        }
        return weapons[0];
    }

    private WeaponData ensureFirstWeapon() {
        EngagementData engagement = ensureFirstEngagement();
        WeaponData[] weapons = engagement.getWeapons();
        if (weapons == null || weapons.length == 0 || weapons[0] == null) {
            WeaponData created = new WeaponData();
            engagement.setWeapons(new WeaponData[] { created });
            return created;
        }
        return weapons[0];
    }

    private static EngagementData[] copyEngagements(EngagementData[] src) {
        if (src == null) {
            return new EngagementData[0];
        }
        EngagementData[] out = new EngagementData[src.length];
        for (int i = 0; i < src.length; i++) {
            out[i] = src[i] == null ? null : src[i].copy();
        }
        return out;
    }

    private static String[] copyIds(String[] src) {
        if (src == null) {
            return new String[0];
        }
        String[] out = new String[src.length];
        for (int i = 0; i < src.length; i++) {
            out[i] = src[i] == null ? "" : src[i];
        }
        return out;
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
