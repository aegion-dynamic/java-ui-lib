package com.ecs.display.plot;

import java.awt.Image;

import com.ecs.display.plot.geo.DistanceUnit;
import com.ecs.display.plot.geo.GeoMath;
import com.ecs.display.plot.geo.LatLon;
import com.ecs.display.plot.geo.ViewTransform;

/**
 * Snapshot of PPI data drawn by the layers.
 * Range is always stored in nautical miles; {@link #displayUnit} only affects labels.
 * Zoom is the geographic span ({@link #rangeNm}), a variable half-span centred on ownship.
 * Ownship lives in {@link #ownship}. Targets and weapons are flat bags and every entry
 * is painted. An engagement nests the targets its own scenario draws around
 * ({@link EngagementData#getTargets()}); ids are stored text and are not matched.
 * Layers may still read centre / course / speed and the first target / trail through adapters.
 */
public class GraphicsSceneState {

    private static final double MIN_RANGE_NM = 0.05;
    private static final double MAX_RANGE_NM = 500.0;
    private static final double DEFAULT_RANGE_NM = 60.0;
    private static final double ZOOM_STEP = 0.1;

    /**
     * Producer default: half-angle of each baffle wedge from dead astern (degrees).
     * Layers must read {@link #getBaffleDeltaDeg()} from the snapshot, not this constant.
     *
     * @deprecated producer seed only; prefer instance {@link #baffleDeltaDeg}
     */
    public static final double BAFFLE_DELTA_DEG = 30.0;

    /**
     * Producer default dial inner radius in nautical miles.
     * Layers must read {@link #getDialInnerNm()} from the snapshot.
     *
     * @deprecated producer seed only
     */
    public static final double DIAL_INNER_NM = 36.0;
    /**
     * Producer default dial outer radius in nautical miles.
     * Layers must read {@link #getDialOuterNm()} from the snapshot.
     *
     * @deprecated producer seed only
     */
    public static final double DIAL_OUTER_NM = 45.0;

    /** @deprecated use {@link #DIAL_INNER_NM} */
    public static final double DIAL_RANGE_NM = DIAL_INNER_NM;

    /**
     * Producer default range-ring radii in nautical miles.
     * Layers must read {@link #getRangeRingsNm()} from the snapshot.
     *
     * @deprecated producer seed only
     */
    public static final double[] RANGE_RING_NM = new double[] {9, 18, 27};

    /**
     * The drawing is fixed at this many nautical miles.
     * Ring numbers are the selected range spread across this length:
     * 36 shows 0, 9, 18, 27, 36. 48 shows 0, 12, 24, 36, 48.
     * Ships, targets, and weapons are placed with {@link #worldRangeNm()}.
     * The rings and the dial stay on {@link #getRangeNm()}.
     */
    public static final double FIXED_DRAW_NM = 36.0;

    private OwnshipData ownship;
    private double rangeNm;
    /** Header range. Ring numbers use it. {@link #worldRangeNm()} places contacts. */
    private double displayRangeNm = FIXED_DRAW_NM;
    private DistanceUnit displayUnit;
    private double gridStepDeg;
    private double[] rangeRingsNm;
    private double dialInnerNm;
    private double dialOuterNm;
    /** Half-angle of each baffle wedge from dead astern (degrees). */
    private double baffleDeltaDeg;
    private EngagementData[] engagements;
    private TargetData[] targets;
    private WeaponData[] weapons;
    private String[] visibleEngagementIds;
    /** Chart image from the cartography section. Null leaves the checkerboard showing. */
    private Image cartography;

    public GraphicsSceneState() {
        ownship = new OwnshipData();
        ownship.setLabel("OS");
        rangeNm = DEFAULT_RANGE_NM;
        displayUnit = DistanceUnit.NM;
        gridStepDeg = 0.25;
        rangeRingsNm = copyRings(RANGE_RING_NM);
        dialInnerNm = DIAL_INNER_NM;
        dialOuterNm = DIAL_OUTER_NM;
        baffleDeltaDeg = BAFFLE_DELTA_DEG;
        seedDefaults();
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

    /** Local demo seed with fixed opaque ids; publishers replace these bags. */
    private void seedDefaults() {
        TargetData target = new TargetData();
        target.setId("T1");
        target.setLabel("T1");
        // Position stays null until the simulator (or server) publishes.
        target.setCourseDeg(0.0);
        target.setSpeedKnots(0.0);

        WeaponData weapon = new WeaponData();
        weapon.setId("W1");
        weapon.setLabel("W1");
        // Empty trail until the simulator (or server) publishes live samples —
        // avoids a second static "head" from the demo polyline.
        // targetBoxPosition stays null until the simulator publishes.
        weapon.setTrailPoints(new WeaponTrailPoint[0]);

        EngagementData engagement = new EngagementData();
        engagement.setId("1");
        engagement.setLabel("E1");
        engagement.setTargets(new TargetData[] { target });

        targets = new TargetData[] { target };
        weapons = new WeaponData[] { weapon };
        engagements = new EngagementData[] { engagement };
    }

    public GraphicsSceneState copy() {
        GraphicsSceneState other = new GraphicsSceneState();
        other.ownship = ownship == null ? new OwnshipData() : ownship.copy();
        other.rangeNm = rangeNm;
        other.displayRangeNm = displayRangeNm;
        other.displayUnit = displayUnit;
        other.gridStepDeg = gridStepDeg;
        other.rangeRingsNm = copyRings(rangeRingsNm);
        other.dialInnerNm = dialInnerNm;
        other.dialOuterNm = dialOuterNm;
        other.baffleDeltaDeg = baffleDeltaDeg;
        other.engagements = copyEngagements(engagements);
        other.targets = copyTargets(targets);
        other.weapons = copyWeapons(weapons);
        other.visibleEngagementIds = copyIds(visibleEngagementIds);
        other.cartography = cartography;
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

    /** Chart image for the cartography section, or null. */
    public Image getCartography() {
        return cartography;
    }

    public void setCartography(Image cartography) {
        this.cartography = cartography;
    }

    /** Geographic point at view centre (ownship position adapter). */
    public LatLon getCentre() {
        return ensureOwnship().getPosition();
    }

    public void setCentre(LatLon centre) {
        ensureOwnship().setPosition(centre);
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

    /**
     * The range chosen on the header.
     * Ring labels use it. {@link #worldRangeNm()} fits true distances onto {@link #FIXED_DRAW_NM}.
     */
    public double getDisplayRangeNm() {
        return displayRangeNm;
    }

    /**
     * Span for ships, targets, and weapons.
     * 36 Nm on the header matches {@link #getRangeNm()}. A larger range draws contacts closer in.
     * The rings and the dial do not use this.
     */
    public double worldRangeNm() {
        if (displayRangeNm <= 0 || FIXED_DRAW_NM <= 0) {
            return rangeNm;
        }
        double span = rangeNm * displayRangeNm / FIXED_DRAW_NM;
        if (span < MIN_RANGE_NM) {
            return MIN_RANGE_NM;
        }
        return span;
    }

    public void setDisplayRangeNm(double displayRangeNm) {
        this.displayRangeNm = displayRangeNm < 0 ? 0 : displayRangeNm;
    }

    /** The number painted on a ring drawn at geometricNm, for the selected range. */
    public static double ringNumber(double geometricNm, double displayRangeNm) {
        if (FIXED_DRAW_NM <= 0) {
            return geometricNm;
        }
        return displayRangeNm * geometricNm / FIXED_DRAW_NM;
    }

    /**
     * Course-vector length in nautical miles for this world span.
     * At {@link #FIXED_DRAW_NM} the length is {@code speedKnots} (one hour).
     * A shorter world range shrinks the line by the same ratio, so it stays the same size on screen.
     */
    public static double courseVectorNm(double speedKnots, double worldRangeNm) {
        if (speedKnots <= 0 || FIXED_DRAW_NM <= 0 || worldRangeNm <= 0) {
            return 0;
        }
        // Target course vector: 4/10 of the hour-vector length.
        return speedKnots * 0.4 * worldRangeNm / FIXED_DRAW_NM;
    }

    /**
     * Arrowhead length in nautical miles for a course vector on this world span.
     * The unscaled head is between 1 and 3 Nm, then scaled to 4/10 with the shaft.
     */
    public static double courseHeadNm(double speedKnots, double worldRangeNm) {
        if (speedKnots <= 0 || FIXED_DRAW_NM <= 0 || worldRangeNm <= 0) {
            return 0;
        }
        double headNm = Math.max(1.0, Math.min(speedKnots * 0.28, 3.0)) * 0.4;
        return headNm * worldRangeNm / FIXED_DRAW_NM;
    }

    /** A ring number without a trailing ".0". */
    public static String ringText(double value) {
        double scaled = Math.round(value * 1000.0) / 1000.0;
        if (Math.abs(scaled - Math.round(scaled)) < 0.001) {
            return String.valueOf((int) Math.round(scaled));
        }
        return Double.toString(scaled);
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
     * At {@link #FIXED_DRAW_NM} the course vector is this many nautical miles (1 hour).
     * {@link #courseVectorNm(double, double)} shortens that line with the world range.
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

    /** Half-angle of each baffle wedge from dead astern, in degrees. */
    public double getBaffleDeltaDeg() {
        return baffleDeltaDeg;
    }

    public void setBaffleDeltaDeg(double baffleDeltaDeg) {
        this.baffleDeltaDeg = baffleDeltaDeg <= 0 ? BAFFLE_DELTA_DEG : baffleDeltaDeg;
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

    /** All targets in this snapshot (deep copies). */
    public TargetData[] getTargets() {
        return copyTargets(targets);
    }

    public void setTargets(TargetData[] targets) {
        this.targets = copyTargets(targets);
    }

    /** All weapons in this snapshot (deep copies). */
    public WeaponData[] getWeapons() {
        return copyWeapons(weapons);
    }

    public void setWeapons(WeaponData[] weapons) {
        this.weapons = copyWeapons(weapons);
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
     * Resolve an engagement by opaque publisher id.
     * Returns a deep copy, or null when the id is blank or unmatched.
     * Not used by the layers; kept for producers and a later id-based picture.
     */
    public EngagementData findEngagementById(String id) {
        if (id == null || id.length() == 0 || engagements == null) {
            return null;
        }
        for (int i = 0; i < engagements.length; i++) {
            EngagementData engagement = engagements[i];
            if (engagement != null && id.equals(engagement.getId())) {
                return engagement.copy();
            }
        }
        return null;
    }

    /**
     * First weapon trail with bearings (legacy adapter).
     * Empty or missing trail returns null.
     */
    public WeaponTrailPoint[] getWeaponTrailPoints() {
        WeaponData weapon = firstWeapon();
        if (weapon == null) {
            return null;
        }
        WeaponTrailPoint[] trail = weapon.getTrailPoints();
        if (trail == null || trail.length == 0) {
            return null;
        }
        return WeaponData.copyTrail(trail);
    }

    public void setWeaponTrailPoints(WeaponTrailPoint[] trailPoints) {
        ensureFirstWeapon().setTrailPoints(trailPoints);
    }

    /**
     * First weapon trail positions (legacy adapter).
     * Empty or missing trail returns null so existing layers skip paint.
     */
    public LatLon[] getTrailPoints() {
        WeaponData weapon = firstWeapon();
        if (weapon == null) {
            return null;
        }
        LatLon[] trail = weapon.getTrailPositions();
        if (trail == null || trail.length == 0) {
            return null;
        }
        return trail;
    }

    public void setTrailPoints(LatLon[] trailPoints) {
        ensureFirstWeapon().setTrailPoints(WeaponData.fromPositions(trailPoints));
    }

    /**
     * First target position (legacy adapter); null when unset.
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
        LatLon centre = getCentre();
        if (centre == null) {
            return null;
        }
        ViewTransform tx = new ViewTransform(centre, worldRangeNm(), width, height);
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

    private TargetData firstTarget() {
        if (targets == null || targets.length == 0) {
            return null;
        }
        return targets[0];
    }

    private TargetData ensureFirstTarget() {
        if (targets == null || targets.length == 0 || targets[0] == null) {
            TargetData created = new TargetData();
            targets = new TargetData[] { created };
            return created;
        }
        return targets[0];
    }

    private WeaponData firstWeapon() {
        if (weapons == null || weapons.length == 0) {
            return null;
        }
        return weapons[0];
    }

    private WeaponData ensureFirstWeapon() {
        if (weapons == null || weapons.length == 0 || weapons[0] == null) {
            WeaponData created = new WeaponData();
            weapons = new WeaponData[] { created };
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

    private static TargetData[] copyTargets(TargetData[] src) {
        return TargetData.copyAll(src);
    }

    private static WeaponData[] copyWeapons(WeaponData[] src) {
        if (src == null) {
            return new WeaponData[0];
        }
        WeaponData[] out = new WeaponData[src.length];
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
