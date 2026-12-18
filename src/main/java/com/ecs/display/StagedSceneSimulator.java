package com.ecs.display;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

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
 * Four still snapshots, ten seconds apart.
 * First ownship only. Then several targets, with no engagement and no weapon.
 * Then one engagement that nests the first of those targets. Then one weapon.
 * The nested copy is the R-range circle and the engagement label.
 * The weapon is a separate bag entry. Nothing is matched by id.
 */
public final class StagedSceneSimulator {

    private static final int STAGE_MS = 10000;
    private static final double NM_PER_DEG = 60.0;
    private static final double SAFETY_NM = 2.0;
    private static final double R_RANGE_NM = 5.0;
    private static final double ASH_NOMINAL_M = 4.0 * 1852.0;
    private static final double ASH_CRITICAL_M = 3.0 * 1852.0;
    private static final double ASH_BEARING_DEG = 0.0;
    private static final double ASH_CHORD_WIDTH_NM = 48.0;
    private static final double VISION_ANGLE_DEG = 55.0;
    private static final double VISION_RANGE_NM = 10.0;

    /** First published ownship: 15N 70E, course 030, 12 kn. */
    private static final double FIRST_LAT_DEG = 15.0;
    private static final double FIRST_LON_DEG = 70.0;
    private static final double FIRST_COURSE_DEG = 30.0;
    private static final double FIRST_SPEED_KNOTS = 12.0;

    private static final int STAGE_OWNSHIP = 0;
    private static final int STAGE_TARGETS = 1;
    private static final int STAGE_ENGAGEMENT = 2;
    private static final int STAGE_WEAPON = 3;

    private final GraphicsView view;
    private final Timer timer;

    private int stage = STAGE_OWNSHIP;

    private double shipLatDeg = FIRST_LAT_DEG;
    private double shipLonDeg = FIRST_LON_DEG;
    private double shipCourseDeg = FIRST_COURSE_DEG;
    private double shipSpeedKnots = FIRST_SPEED_KNOTS;

    /** Targets from the second snapshot on. The engagement nests the first one. */
    private TargetData[] targets = new TargetData[0];

    /**
     * @param view plot that receives each snapshot
     * @param wire kept so the constructor matches the other stand-in; this class does not write it
     */
    public StagedSceneSimulator(GraphicsView view, WgView wire) {
        this.view = view;
        timer = new Timer(STAGE_MS, new ActionListener() {
            /** Publishes the next snapshot. Stops after the weapon. */
            public void actionPerformed(ActionEvent event) {
                advance();
            }
        });
        timer.setRepeats(true);
    }

    /** Publish ownship immediately, then the later snapshots on the timer. */
    public void start() {
        stage = STAGE_OWNSHIP;
        shipLatDeg = FIRST_LAT_DEG;
        shipLonDeg = FIRST_LON_DEG;
        shipCourseDeg = FIRST_COURSE_DEG;
        shipSpeedKnots = FIRST_SPEED_KNOTS;
        targets = new TargetData[0];
        publish();
        timer.restart();
    }

    /** Stop the timer. The last snapshot stays on screen. */
    public void stop() {
        timer.stop();
    }

    /** Ownship, then targets, then one engagement on the first target, then a weapon. */
    private void advance() {
        if (stage == STAGE_OWNSHIP) {
            placeTargets();
            stage = STAGE_TARGETS;
            publish();
            return;
        }
        if (stage == STAGE_TARGETS) {
            stage = STAGE_ENGAGEMENT;
            publish();
            return;
        }
        if (stage == STAGE_ENGAGEMENT) {
            stage = STAGE_WEAPON;
            publish();
            timer.stop();
        }
    }

    /**
     * Write one snapshot. Earlier bags are cleared so the seed engagement,
     * target, and weapon on a fresh scene do not stay on screen.
     */
    private void publish() {
        GraphicsSceneState scene = view.getScene();

        OwnshipData ownship = new OwnshipData();
        ownship.setLabel("OS");
        ownship.setPosition(new LatLon(shipLatDeg, shipLonDeg));
        ownship.setCourseDeg(shipCourseDeg);
        ownship.setSpeedKnots(shipSpeedKnots);
        ownship.setSafetyNm(SAFETY_NM);
        scene.setOwnship(ownship);

        if (stage == STAGE_OWNSHIP) {
            scene.setTargets(new TargetData[0]);
            scene.setEngagements(new EngagementData[0]);
            scene.setWeapons(new WeaponData[0]);
            scene.setVisibleEngagementIds(new String[0]);
        } else {
            scene.setTargets(targets);
            if (stage == STAGE_TARGETS) {
                scene.setEngagements(new EngagementData[0]);
                scene.setWeapons(new WeaponData[0]);
                scene.setVisibleEngagementIds(new String[0]);
            } else {
                scene.setEngagements(new EngagementData[] { engagement(targets[0]) });
                scene.setVisibleEngagementIds(new String[] { "1" });
                if (stage == STAGE_WEAPON) {
                    scene.setWeapons(new WeaponData[] { weapon(targets[0]) });
                } else {
                    scene.setWeapons(new WeaponData[0]);
                }
            }
        }
        view.setScene(scene);
    }

    /** Three tracks around ownship. The engagement later nests the first. */
    private void placeTargets() {
        targets = new TargetData[] {
            targetAt("T1", 12.0, 6.0, 110.0, 16.0),
            targetAt("T2", 8.0, -8.0, 200.0, 10.0),
            targetAt("T3", 18.0, 0.0, 40.0, 8.0)
        };
    }

    /** One target this far ahead and to starboard of ownship. Negative starboard is to port. */
    private TargetData targetAt(String id, double aheadNm, double starboardNm,
            double courseDeg, double speedKnots) {
        LatLon at = offset(aheadNm, starboardNm);
        TargetData target = new TargetData();
        target.setId(id);
        target.setLabel(id);
        target.setPosition(at);
        target.setCourseDeg(courseDeg);
        target.setSpeedKnots(speedKnots);
        return target;
    }

    /** Engagement whose nested target is a copy of the bag target. */
    private EngagementData engagement(TargetData target) {
        EngagementData engagement = new EngagementData();
        engagement.setId("1");
        engagement.setLabel("E1");
        engagement.setRRangeNm(R_RANGE_NM);
        engagement.setAshCriticalDistanceM(ASH_CRITICAL_M);
        engagement.setAshNominalDistanceM(ASH_NOMINAL_M);
        engagement.setAshBearingDeg(ASH_BEARING_DEG);
        engagement.setAshCriticalChordWidthNm(ASH_CHORD_WIDTH_NM);
        engagement.setAshNominalChordWidthNm(ASH_CHORD_WIDTH_NM);
        engagement.setTargets(new TargetData[] { target });
        return engagement;
    }

    /**
     * One weapon: a trail from ownship toward the target, a box just short of
     * the target, and the vision sizes the weapon layers already paint.
     */
    private WeaponData weapon(TargetData track) {
        LatLon trackAt = track.getPosition();
        double course = bearing(shipLatDeg, shipLonDeg, trackAt.getLatDeg(), trackAt.getLonDeg());
        WeaponData weapon = new WeaponData();
        weapon.setId("W1");
        weapon.setLabel("W1");
        weapon.setTrailPoints(trailTowardTarget(course));
        LatLon box = move(trackAt.getLatDeg(), trackAt.getLonDeg(),
                wrap(track.getCourseDeg() + 180.0), 2.0);
        weapon.setTargetBoxPosition(box);
        weapon.setTargetBoxState(WeaponTargetBoxState.HORIZONTAL_GREEN_VERTICAL_GREEN);
        weapon.setVisionAngleDeg(VISION_ANGLE_DEG);
        weapon.setVisionRangeNm(VISION_RANGE_NM);
        return weapon;
    }

    /** Three trail samples: ownship, then 4 Nm and 8 Nm toward the target. */
    private WeaponTrailPoint[] trailTowardTarget(double courseDeg) {
        WeaponTrailPoint[] points = new WeaponTrailPoint[3];
        points[0] = new WeaponTrailPoint(new LatLon(shipLatDeg, shipLonDeg), courseDeg);
        LatLon mid = move(shipLatDeg, shipLonDeg, courseDeg, 4.0);
        points[1] = new WeaponTrailPoint(mid, courseDeg);
        LatLon tip = move(shipLatDeg, shipLonDeg, courseDeg, 8.0);
        points[2] = new WeaponTrailPoint(tip, courseDeg);
        return points;
    }

    /** A point this far ahead and to starboard of ownship. */
    private LatLon offset(double aheadNm, double starboardNm) {
        double ahead = Math.toRadians(shipCourseDeg);
        double side = Math.toRadians(shipCourseDeg + 90.0);
        double north = aheadNm * Math.cos(ahead) + starboardNm * Math.cos(side);
        double east = aheadNm * Math.sin(ahead) + starboardNm * Math.sin(side);
        double cosLat = Math.cos(Math.toRadians(shipLatDeg));
        return new LatLon(
                shipLatDeg + north / NM_PER_DEG,
                shipLonDeg + east / (NM_PER_DEG * cosLat));
    }

    /** Step a distance in nautical miles along a course. */
    private static LatLon move(double latDeg, double lonDeg, double courseDeg, double distanceNm) {
        double rad = Math.toRadians(courseDeg);
        double north = distanceNm * Math.cos(rad);
        double east = distanceNm * Math.sin(rad);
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

    /** Course into 0..360. */
    private static double wrap(double degrees) {
        double turned = degrees % 360.0;
        if (turned < 0.0) {
            turned = turned + 360.0;
        }
        return turned;
    }
}
