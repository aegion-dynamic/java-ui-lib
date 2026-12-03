package com.ecs.display;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.Timer;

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
    /** Weapon box lags the engagement target so the chase is visible. */
    private static final double WEAPON_BOX_KNOTS = 12.0;
    private static final double WEAPON_BOX_TURN_DEG = 8.0;
    private static final int BOX_STATE_CYCLE_TICKS = 40;

    private static final WeaponTargetBoxState[] BOX_STATES = new WeaponTargetBoxState[] {
        WeaponTargetBoxState.HORIZONTAL_GREEN_VERTICAL_GREEN,
        WeaponTargetBoxState.HORIZONTAL_GREEN_VERTICAL_RED,
        WeaponTargetBoxState.HORIZONTAL_RED_VERTICAL_GREEN,
        WeaponTargetBoxState.HORIZONTAL_RED_VERTICAL_RED
    };

    private final GraphicsView view;
    private final WgView wire;
    private final Timer timer;
    private final List trail = new ArrayList();

    private double shipLat = 15.0;
    private double shipLon = 70.0;
    private double shipCourse = 30.0;
    private double shipSteer = 0.35;

    private double targetLat;
    private double targetLon;
    private double targetCourse = 110.0;
    private double targetSpeed = 16.0;

    private double weaponBoxLat;
    private double weaponBoxLon;
    private double weaponBoxCourse;
    private boolean weaponBoxSeeded;
    private int weaponBoxStateIndex;
    private int weaponBoxStateTicks;

    private double torpedoLat;
    private double torpedoLon;
    private double torpedoCourse;
    private boolean torpedoRunning;
    private int holdTicks = 6;

    private double depthX;
    private double depth;
    private boolean depthCleared;
    private int legTicks;

    public SceneSimulator(GraphicsView view, WgView wire) {
        this.view = view;
        this.wire = wire;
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
            shipSteer = -shipSteer;
        }
        shipCourse = wrap(shipCourse + shipSteer);
        LatLon next = move(shipLat, shipLon, shipCourse, shipKnots(), HOURS_PER_TICK);
        shipLat = next.getLatDeg();
        shipLon = next.getLonDeg();
    }

    /** The engagement target keeps its own course. */
    private void moveTarget() {
        targetCourse = wrap(targetCourse + 0.15);
        LatLon next = move(targetLat, targetLon, targetCourse, targetSpeed, HOURS_PER_TICK);
        targetLat = next.getLatDeg();
        targetLon = next.getLonDeg();
    }

    /**
     * Steer the weapon target box toward where the engagement target is about to be
     * (one tick ahead on current course/speed), lagging slightly so the chase shows.
     */
    private void moveWeaponBox() {
        if (!weaponBoxSeeded) {
            seedWeaponBox();
        }
        LatLon predicted = move(targetLat, targetLon, targetCourse, targetSpeed, HOURS_PER_TICK);
        double desired = bearing(weaponBoxLat, weaponBoxLon,
                predicted.getLatDeg(), predicted.getLonDeg());
        weaponBoxCourse = turnToward(weaponBoxCourse, desired, WEAPON_BOX_TURN_DEG);
        LatLon next = move(weaponBoxLat, weaponBoxLon, weaponBoxCourse,
                WEAPON_BOX_KNOTS, HOURS_PER_TICK);
        weaponBoxLat = next.getLatDeg();
        weaponBoxLon = next.getLonDeg();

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
        double desired = bearing(torpedoLat, torpedoLon, targetLat, targetLon);
        torpedoCourse = turnToward(torpedoCourse, desired, TORPEDO_TURN_DEG);
        // New position is always in the direction of the current bearing.
        LatLon next = move(torpedoLat, torpedoLon, torpedoCourse, TORPEDO_KNOTS, HOURS_PER_TICK);
        torpedoLat = next.getLatDeg();
        torpedoLon = next.getLonDeg();
        // Keep every sample for this run so the trail grows from launch to tip
        // (no sliding-window trim that made the path look like it was shortening).
        trail.add(new WeaponTrailPoint(new LatLon(torpedoLat, torpedoLon), torpedoCourse));
        if (rangeNm(torpedoLat, torpedoLon, targetLat, targetLon) < HIT_NM) {
            torpedoRunning = false;
            holdTicks = 8;
            // Leave the completed trail on screen until the next launch clears it.
        }
    }

    /** Drop a torpedo at the ship, aimed at the target. */
    private void launch() {
        torpedoLat = shipLat;
        torpedoLon = shipLon;
        torpedoCourse = bearing(shipLat, shipLon, targetLat, targetLon);
        torpedoRunning = true;
        trail.clear();
        trail.add(new WeaponTrailPoint(new LatLon(torpedoLat, torpedoLon), torpedoCourse));
        depthX = 0.0;
        depth = 0.0;
        if (wire != null) {
            wire.clearDepth();
            depthCleared = true;
        }
    }

    /**
     * Hand the snapshot to the plot. The trail is the torpedo's path.
     * Starts from {@code getScene()} so an externally set rangeNm survives each tick.
     */
    private void publish() {
        GraphicsSceneState scene = view.getScene();
        scene.setCentre(new LatLon(shipLat, shipLon));
        scene.setCourseDeg(shipCourse);
        scene.setSpeedKnots(shipKnots());
        scene.setSafetyNm(SAFETY_NM);
        scene.setTargetData(new LatLon(targetLat, targetLon), targetCourse, targetSpeed);
        scene.setWeaponTrailPoints(weaponTrailPoints());

        OwnshipData ownship = scene.getOwnship();
        ownship.setLabel("OS");
        scene.setOwnship(ownship);

        EngagementData[] engagements = scene.getEngagements();
        if (engagements != null && engagements.length > 0 && engagements[0] != null) {
            EngagementData engagement = engagements[0];
            engagement.setLabel("E1");
            engagement.setRRangeNm(R_RANGE_NM);

            TargetData[] targets = engagement.getTargets();
            if (targets != null && targets.length > 0 && targets[0] != null) {
                targets[0].setLabel("T1");
            }

            WeaponData[] weapons = engagement.getWeapons();
            if (weapons != null && weapons.length > 0 && weapons[0] != null) {
                weapons[0].setLabel("W1");
                weapons[0].setTrailPoints(weaponTrailPoints());
                weapons[0].setTargetBoxPosition(new LatLon(weaponBoxLat, weaponBoxLon));
                weapons[0].setTargetBoxState(BOX_STATES[weaponBoxStateIndex]);
            }
            scene.setEngagements(engagements);
        }

        view.setScene(scene);
    }

    /** Dive toward 80 m, then hold with a small search wobble. */
    private void sampleDepth() {
        if (wire == null || !torpedoRunning) {
            return;
        }
        if (!depthCleared) {
            wire.clearDepth();
            depthCleared = true;
        }
        depthX = depthX + 0.4;
        double ordered = 80.0;
        depth = depth + (ordered - depth) * 0.08;
        double wobble = depth > 60.0 ? 4.0 * Math.sin(depthX / 3.0) : 0.0;
        wire.addDepthPoint(depthX, depth + wobble);
    }

    /** Own-ship speed, knots. It stays in a narrow band around 12. */
    private double shipKnots() {
        return 12.0 + 1.5 * Math.sin(legTicks / 8.0);
    }

    /** Park the target this far ahead and to starboard of the ship. */
    private void placeTarget(double aheadNm, double starboardNm) {
        double ahead = Math.toRadians(shipCourse);
        double side = Math.toRadians(shipCourse + 90.0);
        double north = aheadNm * Math.cos(ahead) + starboardNm * Math.cos(side);
        double east = aheadNm * Math.sin(ahead) + starboardNm * Math.sin(side);
        double cosLat = Math.cos(Math.toRadians(shipLat));
        targetLat = shipLat + north / NM_PER_DEG;
        targetLon = shipLon + east / (NM_PER_DEG * cosLat);
        seedWeaponBox();
    }

    /** Place the weapon box near the engagement target with a small lag offset. */
    private void seedWeaponBox() {
        LatLon offset = move(targetLat, targetLon, wrap(targetCourse + 180.0), 2.0, 1.0);
        weaponBoxLat = offset.getLatDeg();
        weaponBoxLon = offset.getLonDeg();
        weaponBoxCourse = targetCourse;
        weaponBoxSeeded = true;
        weaponBoxStateIndex = 0;
        weaponBoxStateTicks = 0;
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
    private static LatLon move(double lat, double lon, double courseDeg, double knots, double hours) {
        double nm = knots * hours;
        double rad = Math.toRadians(courseDeg);
        double north = nm * Math.cos(rad);
        double east = nm * Math.sin(rad);
        double cosLat = Math.cos(Math.toRadians(lat));
        if (Math.abs(cosLat) < 1.0e-6) {
            cosLat = 1.0e-6;
        }
        return new LatLon(lat + north / NM_PER_DEG, lon + east / (NM_PER_DEG * cosLat));
    }

    /** Degrees true from one point to another. */
    private static double bearing(double fromLat, double fromLon, double toLat, double toLon) {
        double north = (toLat - fromLat) * NM_PER_DEG;
        double cosLat = Math.cos(Math.toRadians(fromLat));
        double east = (toLon - fromLon) * NM_PER_DEG * cosLat;
        double degrees = Math.toDegrees(Math.atan2(east, north));
        return wrap(degrees);
    }

    /** Nautical miles between two points, flat over this short run. */
    private static double rangeNm(double fromLat, double fromLon, double toLat, double toLon) {
        double north = (toLat - fromLat) * NM_PER_DEG;
        double cosLat = Math.cos(Math.toRadians(fromLat));
        double east = (toLon - fromLon) * NM_PER_DEG * cosLat;
        return Math.sqrt(north * north + east * east);
    }

    /** Turn by at most maxStep degrees toward the desired course. */
    private static double turnToward(double course, double desired, double maxStep) {
        double delta = wrap(desired - course);
        if (delta > 180.0) {
            delta = delta - 360.0;
        }
        if (delta > maxStep) {
            delta = maxStep;
        }
        if (delta < -maxStep) {
            delta = -maxStep;
        }
        return wrap(course + delta);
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
