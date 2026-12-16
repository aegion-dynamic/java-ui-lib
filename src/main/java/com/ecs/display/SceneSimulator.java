package com.ecs.display;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.Timer;

import com.ecs.display.eng.EngagementView;
import com.ecs.display.plot.EngagementData;
import com.ecs.display.plot.GraphicsSceneState;
import com.ecs.display.plot.GraphicsView;
import com.ecs.display.plot.OwnshipData;
import com.ecs.display.plot.TargetData;
import com.ecs.display.plot.WeaponData;
import com.ecs.display.plot.WeaponTargetBoxState;
import com.ecs.display.plot.WeaponTrailPoint;
import com.ecs.display.plot.geo.LatLon;
import com.ecs.display.wg.WgView;

/**
 * Stand-in for the server while the graphics are checked.
 * Each tick moves own ship on a gentle course, moves the engagement target
 * on its own course, steers the weapon target box toward the target's
 * predicted next position, and runs a torpedo from the ship toward that target.
 * The orange trail is the torpedo, not the ship's wake. The torpedo layers
 * are already on; this class only supplies the points they paint.
 * It does not store a record of its own.
 */
public final class SceneSimulator {

    private static final int TICK_MS = 200;
    private static final double NM_PER_DEG = 60.0;
    /** Hours of motion squeezed into one tick, so the run is visible on the PPI. */
    private static final double HOURS_PER_TICK = 30.0 / 3600.0;
    private static final double TORPEDO_KNOTS = 40.0;
    private static final double TORPEDO_TURN_DEG = 6.0;
    private static final double HIT_NM = 0.6;
    private static final double SAFETY_NM = 2.0;
    private static final double R_RANGE_NM = 5.0;
    /** Nominal ASH offset: 4 Nm (stored as metres). */
    private static final double ASH_NOMINAL_M = 4.0 * 1852.0;
    /** Critical ASH offset: 3 Nm (stored as metres). */
    private static final double ASH_CRITICAL_M = 3.0 * 1852.0;
    private static final double ASH_BEARING_DEG = 0.0;
    private static final double ASH_CHORD_WIDTH_NM = 48.0;
    private static final double VISION_ANGLE_DEG = 55.0;
    private static final double VISION_RANGE_NM = 10.0;
    /** Weapon box lags the engagement target so the chase is visible. */
    private static final double WEAPON_BOX_KNOTS = 12.0;
    private static final double WEAPON_BOX_TURN_DEG = 8.0;
    private static final int BOX_STATE_CYCLE_TICKS = 40;
    /** Ordered dive depth for the wire depth graph, in metres. */
    private static final double ORDERED_DEPTH_M = 80.0;
    /** Depth-graph X advance per tick (sim time index units). */
    private static final double DEPTH_TIME_STEP = 0.4;

    private static final WeaponTargetBoxState[] BOX_STATES = new WeaponTargetBoxState[] {
        WeaponTargetBoxState.HORIZONTAL_GREEN_VERTICAL_GREEN,
        WeaponTargetBoxState.HORIZONTAL_GREEN_VERTICAL_RED,
        WeaponTargetBoxState.HORIZONTAL_RED_VERTICAL_GREEN,
        WeaponTargetBoxState.HORIZONTAL_RED_VERTICAL_RED
    };

    private final GraphicsView view;
    private final WgView wire;
    private final EngagementView engagementView;
    private final Timer timer;
    private final List trail = new ArrayList();

    /** Ownship latitude in degrees. */
    private double shipLatDeg = 15.0;
    /** Ownship longitude in degrees. */
    private double shipLonDeg = 70.0;
    /** Ownship course in degrees true. */
    private double shipCourseDeg = 30.0;
    /** Course steer delta per tick, in degrees. */
    private double shipSteerDeg = 0.35;

    /** Engagement target latitude in degrees. */
    private double targetLatDeg;
    /** Engagement target longitude in degrees. */
    private double targetLonDeg;
    /** Engagement target course in degrees true. */
    private double targetCourseDeg = 110.0;
    /** Engagement target speed in knots. */
    private double targetSpeedKnots = 16.0;

    /** Weapon target-box latitude in degrees. */
    private double weaponBoxLatDeg;
    /** Weapon target-box longitude in degrees. */
    private double weaponBoxLonDeg;
    /** Weapon target-box course in degrees true. */
    private double weaponBoxCourseDeg;
    private boolean weaponBoxSeeded;
    private int weaponBoxStateIndex;
    private int weaponBoxStateTicks;

    /** Torpedo latitude in degrees. */
    private double torpedoLatDeg;
    /** Torpedo longitude in degrees. */
    private double torpedoLonDeg;
    /** Torpedo course in degrees true. */
    private double torpedoCourseDeg;
    private boolean torpedoRunning;
    private int holdTicks = 6;

    /** Depth-graph X: sim time index (not wall-clock seconds). */
    private double depthTimeIndex;
    /** Depth-graph Y: depth in metres. */
    private double depthM;
    private boolean depthCleared;
    private int legTicks;

    public SceneSimulator(GraphicsView view, WgView wire, EngagementView engagementView) {
        this.view = view;
        this.wire = wire;
        this.engagementView = engagementView;
        placeTarget(12.0, 6.0);
        seedWeaponBox();
        timer = new Timer(TICK_MS, new ActionListener() {
            /** Advances the picture by one step. */
            public void actionPerformed(ActionEvent event) {
                tick();
            }
        });
    }

    /** Start sending invented samples. */
    public void start() {
        timer.start();
    }

    /** Stop sending samples. The last picture stays on screen. */
    public void stop() {
        timer.stop();
    }

    /** One step of ship, target, weapon box, torpedo, and depth. */
    private void tick() {
        steerShip();
        moveTarget();
        moveWeaponBox();
        runTorpedo();
        publish();
        sampleDepth();
    }

    /** A slow S-turn. Speed stays near 12 knots and breathes a little. */
    private void steerShip() {
        legTicks = legTicks + 1;
        if (legTicks >= 50) {
            legTicks = 0;
            shipSteerDeg = -shipSteerDeg;
        }
        shipCourseDeg = wrap(shipCourseDeg + shipSteerDeg);
        LatLon next = move(shipLatDeg, shipLonDeg, shipCourseDeg, shipKnots(), HOURS_PER_TICK);
        shipLatDeg = next.getLatDeg();
        shipLonDeg = next.getLonDeg();
    }

    /** The engagement target keeps its own course. */
    private void moveTarget() {
        targetCourseDeg = wrap(targetCourseDeg + 0.15);
        LatLon next = move(targetLatDeg, targetLonDeg, targetCourseDeg, targetSpeedKnots, HOURS_PER_TICK);
        targetLatDeg = next.getLatDeg();
        targetLonDeg = next.getLonDeg();
    }

    /**
     * Steer the weapon target box toward where the engagement target is about to be
     * (one tick ahead on current course/speed), lagging slightly so the chase shows.
     */
    private void moveWeaponBox() {
        if (!weaponBoxSeeded) {
            seedWeaponBox();
        }
        LatLon predicted = move(targetLatDeg, targetLonDeg, targetCourseDeg, targetSpeedKnots, HOURS_PER_TICK);
        double desired = bearing(weaponBoxLatDeg, weaponBoxLonDeg,
                predicted.getLatDeg(), predicted.getLonDeg());
        weaponBoxCourseDeg = turnToward(weaponBoxCourseDeg, desired, WEAPON_BOX_TURN_DEG);
        LatLon next = move(weaponBoxLatDeg, weaponBoxLonDeg, weaponBoxCourseDeg,
                WEAPON_BOX_KNOTS, HOURS_PER_TICK);
        weaponBoxLatDeg = next.getLatDeg();
        weaponBoxLonDeg = next.getLonDeg();

        weaponBoxStateTicks = weaponBoxStateTicks + 1;
        if (weaponBoxStateTicks >= BOX_STATE_CYCLE_TICKS) {
            weaponBoxStateTicks = 0;
            weaponBoxStateIndex = (weaponBoxStateIndex + 1) % BOX_STATES.length;
        }
    }

    /**
     * The torpedo leaves the ship, steers, then advances strictly along its bearing.
     * Each trail sample stores that same bearing so the vision cone matches motion.
     */
    private void runTorpedo() {
        if (!torpedoRunning) {
            holdTicks = holdTicks - 1;
            if (holdTicks > 0) {
                return;
            }
            launch();
        }
        double desired = bearing(torpedoLatDeg, torpedoLonDeg, targetLatDeg, targetLonDeg);
        torpedoCourseDeg = turnToward(torpedoCourseDeg, desired, TORPEDO_TURN_DEG);
        // New position is always in the direction of the current bearing.
        LatLon next = move(torpedoLatDeg, torpedoLonDeg, torpedoCourseDeg, TORPEDO_KNOTS, HOURS_PER_TICK);
        torpedoLatDeg = next.getLatDeg();
        torpedoLonDeg = next.getLonDeg();
        // Keep every sample for this run so the trail grows from launch to tip
        // (no sliding-window trim that made the path look like it was shortening).
        trail.add(new WeaponTrailPoint(new LatLon(torpedoLatDeg, torpedoLonDeg), torpedoCourseDeg));
        if (rangeNm(torpedoLatDeg, torpedoLonDeg, targetLatDeg, targetLonDeg) < HIT_NM) {
            torpedoRunning = false;
            holdTicks = 8;
            // Leave the completed trail on screen until the next launch clears it.
        }
    }

    /** Drop a torpedo at the ship, aimed at the target. */
    private void launch() {
        torpedoLatDeg = shipLatDeg;
        torpedoLonDeg = shipLonDeg;
        torpedoCourseDeg = bearing(shipLatDeg, shipLonDeg, targetLatDeg, targetLonDeg);
        torpedoRunning = true;
        trail.clear();
        trail.add(new WeaponTrailPoint(new LatLon(torpedoLatDeg, torpedoLonDeg), torpedoCourseDeg));
        depthTimeIndex = 0.0;
        depthM = 0.0;
        if (wire != null) {
            wire.clearDepth();
            depthCleared = true;
        }
    }

    /**
     * Hand a complete snapshot to the plot via ownship + engagements only.
     * Starts from {@code getScene()} so an externally set rangeNm survives each tick.
     */
    private void publish() {
        GraphicsSceneState scene = view.getScene();
        WeaponTrailPoint[] trailPoints = weaponTrailPoints();

        OwnshipData ownship = scene.getOwnship();
        ownship.setLabel("OS");
        ownship.setPosition(new LatLon(shipLatDeg, shipLonDeg));
        ownship.setCourseDeg(shipCourseDeg);
        ownship.setSpeedKnots(shipKnots());
        ownship.setSafetyNm(SAFETY_NM);
        scene.setOwnship(ownship);

        EngagementData[] engagements = scene.getEngagements();
        EngagementData engagement;
        if (engagements != null && engagements.length > 0 && engagements[0] != null) {
            engagement = engagements[0];
        } else {
            engagement = new EngagementData();
            engagements = new EngagementData[] { engagement };
        }
        String engId = selectedEngagementId();
        if (engId == null) {
            engagement.setId("");
            engagement.setLabel("");
            scene.setVisibleEngagementIds(new String[0]);
        } else {
            engagement.setId(engId);
            engagement.setLabel("E" + engId);
            scene.setVisibleEngagementIds(new String[] { engId });
        }
        engagement.setRRangeNm(R_RANGE_NM);

        TargetData[] targets = scene.getTargets();
        TargetData target;
        if (targets != null && targets.length > 0 && targets[0] != null) {
            target = targets[0];
        } else {
            target = new TargetData();
            targets = new TargetData[] { target };
        }
        target.setId("T1");
        target.setLabel("T1");
        target.setPosition(new LatLon(targetLatDeg, targetLonDeg));
        target.setCourseDeg(targetCourseDeg);
        target.setSpeedKnots(targetSpeedKnots);
        // The engagement scenario (R-range circle, label) wraps a copy of this target.
        engagement.setTargets(new TargetData[] { target });

        WeaponData[] weapons = scene.getWeapons();
        WeaponData weapon;
        if (weapons != null && weapons.length > 0 && weapons[0] != null) {
            weapon = weapons[0];
        } else {
            weapon = new WeaponData();
            weapons = new WeaponData[] { weapon };
        }
        weapon.setId("W1");
        weapon.setLabel("W1");
        weapon.setTrailPoints(trailPoints);
        weapon.setTargetBoxPosition(new LatLon(weaponBoxLatDeg, weaponBoxLonDeg));
        weapon.setTargetBoxState(BOX_STATES[weaponBoxStateIndex]);
        weapon.setAshCriticalDistanceM(ASH_CRITICAL_M);
        weapon.setAshNominalDistanceM(ASH_NOMINAL_M);
        weapon.setAshBearingDeg(ASH_BEARING_DEG);
        weapon.setAshCriticalChordWidthNm(ASH_CHORD_WIDTH_NM);
        weapon.setAshNominalChordWidthNm(ASH_CHORD_WIDTH_NM);
        weapon.setVisionAngleDeg(VISION_ANGLE_DEG);
        weapon.setVisionRangeNm(VISION_RANGE_NM);

        scene.setEngagements(engagements);
        scene.setTargets(targets);
        scene.setWeapons(weapons);
        view.setScene(scene);
    }

    /**
     * Draw every track in a backend list on one engagement.
     * A null list does nothing, so a tick that runs before the list arrives keeps the last picture.
     * An empty list clears that engagement's targets. Rows that are not {@link TargetData} are skipped.
     * Call {@link #stop()} before using this for real tracks. The demo tick still replaces the first target.
     * {@code engagementId} is their int turned into text, for example {@code Integer.toString(12)}.
     */
    public void publishTracks(String engagementId, List tracks) {
        view.setTargets(engagementId, asTargets(tracks));
    }

    /**
     * Draw every weapon in a backend list on one engagement.
     * A null list does nothing. An empty list clears that engagement's weapons.
     */
    public void publishWeapons(String engagementId, List weapons) {
        view.setWeapons(engagementId, asWeapons(weapons));
    }

    /** {@link TargetData} rows from the list. A null list stays null so the plot keeps the old tracks. */
    private static TargetData[] asTargets(List tracks) {
        if (tracks == null) {
            return null;
        }
        int count = 0;
        for (int i = 0; i < tracks.size(); i++) {
            if (tracks.get(i) instanceof TargetData) {
                count = count + 1;
            }
        }
        TargetData[] targets = new TargetData[count];
        int next = 0;
        for (int i = 0; i < tracks.size(); i++) {
            Object item = tracks.get(i);
            if (item instanceof TargetData) {
                targets[next] = (TargetData) item;
                next = next + 1;
            }
        }
        return targets;
    }

    /** {@link WeaponData} rows from the list. A null list stays null. */
    private static WeaponData[] asWeapons(List weapons) {
        if (weapons == null) {
            return null;
        }
        int count = 0;
        for (int i = 0; i < weapons.size(); i++) {
            if (weapons.get(i) instanceof WeaponData) {
                count = count + 1;
            }
        }
        WeaponData[] copy = new WeaponData[count];
        int next = 0;
        for (int i = 0; i < weapons.size(); i++) {
            Object item = weapons.get(i);
            if (item instanceof WeaponData) {
                copy[next] = (WeaponData) item;
                next = next + 1;
            }
        }
        return copy;
    }

    /**
     * Dive toward {@link #ORDERED_DEPTH_M}, then hold with a small search wobble.
     * Publishes (time index, depth metres) to the wire depth graph.
     */
    private void sampleDepth() {
        if (wire == null || !torpedoRunning) {
            return;
        }
        if (!depthCleared) {
            wire.clearDepth();
            depthCleared = true;
        }
        depthTimeIndex = depthTimeIndex + DEPTH_TIME_STEP;
        depthM = depthM + (ORDERED_DEPTH_M - depthM) * 0.08;
        double wobbleM = depthM > 60.0 ? 4.0 * Math.sin(depthTimeIndex / 3.0) : 0.0;
        wire.addDepthPoint(depthTimeIndex, depthM + wobbleM);
    }

    /** Own-ship speed, knots. It stays in a narrow band around 12. */
    private double shipKnots() {
        return 12.0 + 1.5 * Math.sin(legTicks / 8.0);
    }

    /** Park the target this far ahead and to starboard of the ship. */
    private void placeTarget(double aheadNm, double starboardNm) {
        double ahead = Math.toRadians(shipCourseDeg);
        double side = Math.toRadians(shipCourseDeg + 90.0);
        double north = aheadNm * Math.cos(ahead) + starboardNm * Math.cos(side);
        double east = aheadNm * Math.sin(ahead) + starboardNm * Math.sin(side);
        double cosLat = Math.cos(Math.toRadians(shipLatDeg));
        targetLatDeg = shipLatDeg + north / NM_PER_DEG;
        targetLonDeg = shipLonDeg + east / (NM_PER_DEG * cosLat);
        seedWeaponBox();
    }

    /** Place the weapon box near the engagement target with a small lag offset. */
    private void seedWeaponBox() {
        LatLon offset = move(targetLatDeg, targetLonDeg, wrap(targetCourseDeg + 180.0), 2.0, 1.0);
        weaponBoxLatDeg = offset.getLatDeg();
        weaponBoxLonDeg = offset.getLonDeg();
        weaponBoxCourseDeg = targetCourseDeg;
        weaponBoxSeeded = true;
        weaponBoxStateIndex = 0;
        weaponBoxStateTicks = 0;
    }

    /** ENGM id selected on the engagement view, or null when none is chosen. */
    private String selectedEngagementId() {
        if (engagementView == null) {
            return null;
        }
        Integer id = engagementView.getSelectedEngmId();
        if (id == null) {
            return null;
        }
        return id.toString();
    }

    /** The torpedo track kept so far, oldest first. Empty until launch. */
    private WeaponTrailPoint[] weaponTrailPoints() {
        WeaponTrailPoint[] points = new WeaponTrailPoint[trail.size()];
        for (int i = 0; i < trail.size(); i++) {
            WeaponTrailPoint sample = (WeaponTrailPoint) trail.get(i);
            points[i] = sample == null ? null : sample.copy();
        }
        return points;
    }

    /** Step along a course. Course is degrees true, speed is knots. */
    private static LatLon move(double latDeg, double lonDeg, double courseDeg, double knots, double hours) {
        double nm = knots * hours;
        double rad = Math.toRadians(courseDeg);
        double north = nm * Math.cos(rad);
        double east = nm * Math.sin(rad);
        double cosLat = Math.cos(Math.toRadians(latDeg));
        if (Math.abs(cosLat) < 1.0e-6) {
            cosLat = 1.0e-6;
        }
        return new LatLon(latDeg + north / NM_PER_DEG, lonDeg + east / (NM_PER_DEG * cosLat));
    }

    /** Degrees true from one point to another. */
    private static double bearing(double fromLatDeg, double fromLonDeg, double toLatDeg, double toLonDeg) {
        double north = (toLatDeg - fromLatDeg) * NM_PER_DEG;
        double cosLat = Math.cos(Math.toRadians(fromLatDeg));
        double east = (toLonDeg - fromLonDeg) * NM_PER_DEG * cosLat;
        double degrees = Math.toDegrees(Math.atan2(east, north));
        return wrap(degrees);
    }

    /** Nautical miles between two points, flat over this short run. */
    private static double rangeNm(double fromLatDeg, double fromLonDeg, double toLatDeg, double toLonDeg) {
        double north = (toLatDeg - fromLatDeg) * NM_PER_DEG;
        double cosLat = Math.cos(Math.toRadians(fromLatDeg));
        double east = (toLonDeg - fromLonDeg) * NM_PER_DEG * cosLat;
        return Math.sqrt(north * north + east * east);
    }

    /** Turn by at most maxStep degrees toward the desired course. */
    private static double turnToward(double courseDeg, double desiredDeg, double maxStepDeg) {
        double delta = wrap(desiredDeg - courseDeg);
        if (delta > 180.0) {
            delta = delta - 360.0;
        }
        if (delta > maxStepDeg) {
            delta = maxStepDeg;
        }
        if (delta < -maxStepDeg) {
            delta = -maxStepDeg;
        }
        return wrap(courseDeg + delta);
    }

    /** Course into 0..360. */
    private static double wrap(double degrees) {
        double turned = degrees % 360.0;
        if (turned < 0.0) {
            turned = turned + 360.0;
        }
        return turned;
    }
}
