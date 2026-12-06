package com.ecs.display.plot;

import com.ecs.display.plot.geo.DistanceUnit;
import com.ecs.display.plot.geo.GeoMath;
import com.ecs.display.plot.geo.LatLon;
import com.ecs.display.plot.geo.ViewTransform;

/**
 * Snapshot of PPI data drawn by the layers.
 * Range is always stored in nautical miles; {@link #displayUnit} only affects labels.
 * Zoom is the geographic span ({@link #rangeNm}), a variable half-span centred on ownship.
 * Ownship lives in {@link #ownship}. Targets and weapons are flat bags; engagements
 * soft-link them by opaque publisher ids ({@link EngagementData#getTargetIds()} /
 * {@link EngagementData#getWeaponIds()}).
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
     * TODO: length calculations (ship vector, trails, contacts) should use the
     * selected range. Until then the picture stays drawn at this fixed length.
     */
    public static final double FIXED_DRAW_NM = 36.0;

    private OwnshipData ownship;
    private double rangeNm;
    /** Header range. Changes ring numbers only. Does not resize the drawing. */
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
        engagement.setTargetIds(new String[] { "T1" });
        engagement.setWeaponIds(new String[] { "W1" });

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
     * The range chosen on the header. Ring labels use it.
     * The drawing length stays {@link #FIXED_DRAW_NM}.
     */
    public double getDisplayRangeNm() {
        return displayRangeNm;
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
     * Append one engagement. A null value is skipped.
     * The id is added to the visible-id list. Targets named by this engagement
     * must already be in the flat bag, or pass them with {@link #setTargets(String, TargetData[])}.
     */
    public void addEngagement(EngagementData engagement) {
        if (engagement == null) {
            return;
        }
        EngagementData copy = engagement.copy();
        int count = engagements == null ? 0 : engagements.length;
        EngagementData[] next = new EngagementData[count + 1];
        if (count > 0) {
            System.arraycopy(engagements, 0, next, 0, count);
        }
        next[count] = copy;
        engagements = next;
        rememberVisible(copy.getId());
    }

    /**
     * Replace the targets soft-linked from one engagement.
     * A null array leaves those targets as they are. An empty array clears them.
     * Targets soft-linked from other engagements stay in the bag.
     * A missing engagement id is created. Each target id is opaque text.
     */
    public void setTargets(String engagementId, TargetData[] targets) {
        if (targets == null) {
            return;
        }
        EngagementData engagement = ensureEngagement(engagementId);
        String[] previous = engagement.getTargetIds();
        String[] nextIds = idsOfTargets(targets);
        engagement.setTargetIds(nextIds);
        for (int i = 0; i < targets.length; i++) {
            if (targets[i] != null && targets[i].getId().length() > 0) {
                putTarget(targets[i]);
            }
        }
        removeUnlinkedTargets(previous);
    }

    /**
     * Put one target on that engagement. A null target is skipped.
     * The same id again replaces that target. It does not add a second square,
     * because the plot resolves a target by id.
     */
    public void addTarget(String engagementId, TargetData target) {
        if (target == null || target.getId().length() == 0) {
            return;
        }
        EngagementData engagement = ensureEngagement(engagementId);
        engagement.setTargetIds(appendId(engagement.getTargetIds(), target.getId()));
        putTarget(target);
    }

    /**
     * Replace the weapons soft-linked from one engagement.
     * A null array leaves those weapons as they are. An empty array clears them.
     */
    public void setWeapons(String engagementId, WeaponData[] weapons) {
        if (weapons == null) {
            return;
        }
        EngagementData engagement = ensureEngagement(engagementId);
        String[] previous = engagement.getWeaponIds();
        String[] nextIds = idsOfWeapons(weapons);
        engagement.setWeaponIds(nextIds);
        for (int i = 0; i < weapons.length; i++) {
            if (weapons[i] != null && weapons[i].getId().length() > 0) {
                putWeapon(weapons[i]);
            }
        }
        removeUnlinkedWeapons(previous);
    }

    /** Put one weapon on that engagement. A null weapon is skipped. The same id replaces it. */
    public void addWeapon(String engagementId, WeaponData weapon) {
        if (weapon == null || weapon.getId().length() == 0) {
            return;
        }
        EngagementData engagement = ensureEngagement(engagementId);
        engagement.setWeaponIds(appendId(engagement.getWeaponIds(), weapon.getId()));
        putWeapon(weapon);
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
     * Resolve a target by opaque publisher id.
     * Returns a deep copy, or null when the id is blank or unmatched.
     */
    public TargetData findTargetById(String id) {
        if (id == null || id.length() == 0 || targets == null) {
            return null;
        }
        for (int i = 0; i < targets.length; i++) {
            TargetData target = targets[i];
            if (target != null && id.equals(target.getId())) {
                return target.copy();
            }
        }
        return null;
    }

    /**
     * Resolve a weapon by opaque publisher id.
     * Returns a deep copy, or null when the id is blank or unmatched.
     */
    public WeaponData findWeaponById(String id) {
        if (id == null || id.length() == 0 || weapons == null) {
            return null;
        }
        for (int i = 0; i < weapons.length; i++) {
            WeaponData weapon = weapons[i];
            if (weapon != null && id.equals(weapon.getId())) {
                return weapon.copy();
            }
        }
        return null;
    }

    /**
     * Resolve an engagement by opaque publisher id.
     * Returns a deep copy, or null when the id is blank or unmatched.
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
        ViewTransform tx = new ViewTransform(centre, rangeNm, width, height);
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

    /** The engagement with this id, creating it when the id is new. */
    private EngagementData ensureEngagement(String engagementId) {
        String id = engagementId == null ? "" : engagementId;
        if (engagements != null) {
            for (int i = 0; i < engagements.length; i++) {
                if (engagements[i] != null && id.equals(engagements[i].getId())) {
                    return engagements[i];
                }
            }
        }
        EngagementData created = new EngagementData();
        created.setId(id);
        created.setLabel(id.length() == 0 ? "" : "E" + id);
        addEngagement(created);
        return engagements[engagements.length - 1];
    }

    /** Remember an engagement id for the later visibility filter. A repeat is ignored. */
    private void rememberVisible(String id) {
        String name = id == null ? "" : id;
        if (visibleEngagementIds != null) {
            for (int i = 0; i < visibleEngagementIds.length; i++) {
                if (name.equals(visibleEngagementIds[i])) {
                    return;
                }
            }
        }
        int count = visibleEngagementIds == null ? 0 : visibleEngagementIds.length;
        String[] next = new String[count + 1];
        if (count > 0) {
            System.arraycopy(visibleEngagementIds, 0, next, 0, count);
        }
        next[count] = name;
        visibleEngagementIds = next;
    }

    /** Ids of the non-null targets, in order. A blank id is left out. */
    private static String[] idsOfTargets(TargetData[] targets) {
        int count = 0;
        for (int i = 0; i < targets.length; i++) {
            if (targets[i] != null && targets[i].getId().length() > 0) {
                count = count + 1;
            }
        }
        String[] ids = new String[count];
        int next = 0;
        for (int i = 0; i < targets.length; i++) {
            if (targets[i] != null && targets[i].getId().length() > 0) {
                ids[next] = targets[i].getId();
                next = next + 1;
            }
        }
        return ids;
    }

    /** Ids of the non-null weapons, in order. A blank id is left out. */
    private static String[] idsOfWeapons(WeaponData[] weapons) {
        int count = 0;
        for (int i = 0; i < weapons.length; i++) {
            if (weapons[i] != null && weapons[i].getId().length() > 0) {
                count = count + 1;
            }
        }
        String[] ids = new String[count];
        int next = 0;
        for (int i = 0; i < weapons.length; i++) {
            if (weapons[i] != null && weapons[i].getId().length() > 0) {
                ids[next] = weapons[i].getId();
                next = next + 1;
            }
        }
        return ids;
    }

    /** Append {@code id} when it is not already in the list. */
    private static String[] appendId(String[] ids, String id) {
        if (ids != null) {
            for (int i = 0; i < ids.length; i++) {
                if (id.equals(ids[i])) {
                    return ids;
                }
            }
        }
        int count = ids == null ? 0 : ids.length;
        String[] next = new String[count + 1];
        if (count > 0) {
            System.arraycopy(ids, 0, next, 0, count);
        }
        next[count] = id;
        return next;
    }

    /** Insert or replace one target in the flat bag, matched by id. */
    private void putTarget(TargetData target) {
        TargetData copy = target.copy();
        if (targets == null) {
            targets = new TargetData[] { copy };
            return;
        }
        for (int i = 0; i < targets.length; i++) {
            if (targets[i] != null && copy.getId().equals(targets[i].getId())) {
                targets[i] = copy;
                return;
            }
        }
        TargetData[] next = new TargetData[targets.length + 1];
        System.arraycopy(targets, 0, next, 0, targets.length);
        next[targets.length] = copy;
        targets = next;
    }

    /** Insert or replace one weapon in the flat bag, matched by id. */
    private void putWeapon(WeaponData weapon) {
        WeaponData copy = weapon.copy();
        if (weapons == null) {
            weapons = new WeaponData[] { copy };
            return;
        }
        for (int i = 0; i < weapons.length; i++) {
            if (weapons[i] != null && copy.getId().equals(weapons[i].getId())) {
                weapons[i] = copy;
                return;
            }
        }
        WeaponData[] next = new WeaponData[weapons.length + 1];
        System.arraycopy(weapons, 0, next, 0, weapons.length);
        next[weapons.length] = copy;
        weapons = next;
    }

    /** Drop previous ids that no engagement still names. */
    private void removeUnlinkedTargets(String[] previous) {
        if (previous == null) {
            return;
        }
        for (int i = 0; i < previous.length; i++) {
            String id = previous[i];
            if (id == null || id.length() == 0 || targetStillLinked(id)) {
                continue;
            }
            removeTargetById(id);
        }
    }

    /** Drop previous weapon ids that no engagement still names. */
    private void removeUnlinkedWeapons(String[] previous) {
        if (previous == null) {
            return;
        }
        for (int i = 0; i < previous.length; i++) {
            String id = previous[i];
            if (id == null || id.length() == 0 || weaponStillLinked(id)) {
                continue;
            }
            removeWeaponById(id);
        }
    }

    private boolean targetStillLinked(String id) {
        if (engagements == null) {
            return false;
        }
        for (int i = 0; i < engagements.length; i++) {
            if (engagements[i] == null) {
                continue;
            }
            String[] ids = engagements[i].getTargetIds();
            for (int t = 0; t < ids.length; t++) {
                if (id.equals(ids[t])) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean weaponStillLinked(String id) {
        if (engagements == null) {
            return false;
        }
        for (int i = 0; i < engagements.length; i++) {
            if (engagements[i] == null) {
                continue;
            }
            String[] ids = engagements[i].getWeaponIds();
            for (int w = 0; w < ids.length; w++) {
                if (id.equals(ids[w])) {
                    return true;
                }
            }
        }
        return false;
    }

    private void removeTargetById(String id) {
        if (targets == null) {
            return;
        }
        int keep = 0;
        for (int i = 0; i < targets.length; i++) {
            if (targets[i] == null || !id.equals(targets[i].getId())) {
                keep = keep + 1;
            }
        }
        if (keep == targets.length) {
            return;
        }
        TargetData[] next = new TargetData[keep];
        int n = 0;
        for (int i = 0; i < targets.length; i++) {
            if (targets[i] == null || !id.equals(targets[i].getId())) {
                next[n] = targets[i];
                n = n + 1;
            }
        }
        targets = next;
    }

    private void removeWeaponById(String id) {
        if (weapons == null) {
            return;
        }
        int keep = 0;
        for (int i = 0; i < weapons.length; i++) {
            if (weapons[i] == null || !id.equals(weapons[i].getId())) {
                keep = keep + 1;
            }
        }
        if (keep == weapons.length) {
            return;
        }
        WeaponData[] next = new WeaponData[keep];
        int n = 0;
        for (int i = 0; i < weapons.length; i++) {
            if (weapons[i] == null || !id.equals(weapons[i].getId())) {
                next[n] = weapons[i];
                n = n + 1;
            }
        }
        weapons = next;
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
        if (src == null) {
            return new TargetData[0];
        }
        TargetData[] out = new TargetData[src.length];
        for (int i = 0; i < src.length; i++) {
            out[i] = src[i] == null ? null : src[i].copy();
        }
        return out;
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
