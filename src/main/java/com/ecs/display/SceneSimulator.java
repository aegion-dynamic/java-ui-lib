package com.ecs.display;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.Timer;

import com.ecs.display.eng.EngagementView;
import com.ecs.display.model.AcousticHeadMode;
import com.ecs.display.model.AcousticMode;
import com.ecs.display.model.Convert;
import com.ecs.display.model.Engagement;
import com.ecs.display.model.GuidanceMode;
import com.ecs.display.model.OnOff;
import com.ecs.display.model.TargetType;
import com.ecs.display.model.TorpedoParameters;
import com.ecs.display.model.TorpedoSearchPattern;
import com.ecs.display.model.Trajectory;
import com.ecs.display.model.WeaponConfig;
import com.ecs.display.model.WeaponConfigState;
import com.ecs.display.plot.EngagementData;
import com.ecs.display.plot.GraphicsSceneState;
import com.ecs.display.plot.GraphicsView;
import com.ecs.display.plot.OwnshipData;
import com.ecs.display.plot.TargetData;
import com.ecs.display.plot.WeaponData;
import com.ecs.display.plot.WeaponTargetBoxState;
import com.ecs.display.plot.WeaponTrailPoint;
import com.ecs.display.plot.geo.LatLon;
import com.ecs.display.tracktree.TrackTreePanel;
import com.ecs.display.wg.WgView;

/**
 * Demo stand-in for a 3–5 minute walkthrough.
 * Ownship barely moves. Three targets crawl at about 1 Nm per minute.
 * Two engagements carry fixed engagement trails (Eng page only).
 * Wire guidance reveals a preset torpedo trail one point per second,
 * with vision cone and target box, and syncs lat/lon into trajectory.
 */
public final class SceneSimulator {

    private static final int TICK_MS = 200;
    private static final int TICKS_PER_SEC = 1000 / TICK_MS;
    private static final double NM_PER_DEG = 60.0;
    /** One simulated second per tick (~5×); 12 kn → 1 Nm/min wall time. */
    private static final double HOURS_PER_TICK = 1.0 / 3600.0;
    private static final double OWN_SHIP_KNOTS = 2.0;
    private static final double TARGET_KNOTS = 12.0;
    private static final double SAFETY_NM = 2.0;
    private static final double R_RANGE_NM = 5.0;
    private static final double ASH_NOMINAL_M = 2.3* 1852.0;
    private static final double ASH_CRITICAL_M = 2.0 * 1852.0;
    private static final double ASH_BEARING_DEG = 0.0;
    private static final double ASH_CHORD_WIDTH_NM = 12.0;
    private static final double VISION_ANGLE_DEG = 55.0;
    private static final double VISION_RANGE_NM = 10.0;
    private static final double ORDERED_DEPTH_M = 80.0;
    private static final double DEPTH_TIME_STEP = 0.2;
    private static final double CEILING_DEPTH_M = 20.0;
    private static final double FLOOR_DEPTH_M = 200.0;
    /** Preset torpedo path length for a multi-minute reveal (1 point / sec). */
    private static final int TORPEDO_PATH_POINTS = 240;
    private static final double TORPEDO_PATH_NM = 10.0;
    private static final String DEMO_TUBE = "06";

    private static final WeaponTargetBoxState[] BOX_STATES = new WeaponTargetBoxState[] {
        WeaponTargetBoxState.HORIZONTAL_GREEN_VERTICAL_GREEN,
        WeaponTargetBoxState.HORIZONTAL_GREEN_VERTICAL_RED,
        WeaponTargetBoxState.HORIZONTAL_RED_VERTICAL_GREEN,
        WeaponTargetBoxState.HORIZONTAL_RED_VERTICAL_RED
    };

    private final GraphicsView view;
    private final CartographyClient cartography = new CartographyClient();
    private final WgView wire;
    private final EngagementView engagementView;
    private final Timer timer;
    private final List trail = new ArrayList();

    private double shipLatDeg = 15.0;
    private double shipLonDeg = 70.0;
    private double shipCourseDeg = 30.0;
    private double shipSteerDeg = 0.04;

    private final DemoTarget[] targets = new DemoTarget[3];
    private LatLon[] engagementTrail1 = new LatLon[0];
    private LatLon[] engagementTrail2 = new LatLon[0];

    private WeaponTrailPoint[] torpedoPath = new WeaponTrailPoint[0];
    private int torpedoRevealCount;
    private int torpedoTickAccum;
    private boolean formsLoaded;
    private boolean depthCleared;

    private double weaponBoxLatDeg;
    private double weaponBoxLonDeg;
    private int weaponBoxStateIndex;
    private int weaponBoxStateTicks;

    private double depthTimeIndex;
    private double depthM;
    private int legTicks;
    private boolean wirePageActive;
    private int tickCount;

    public SceneSimulator(GraphicsView view, WgView wire, EngagementView engagementView) {
        this.view = view;
        this.wire = wire;
        this.engagementView = engagementView;
        placeTargets();
        buildEngagementTrails();
        buildTorpedoPath();
        seedWeaponBox();
        timer = new Timer(TICK_MS, new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                tick();
            }
        });
    }

    /**
     * Depth feed follows the WG page. {@link com.ecs.display.EcsView} turns this
     * on with the WG card and off when Eng is showing.
     */
    public void setWirePageActive(boolean active) {
        wirePageActive = active;
        if (active && wire != null && !depthCleared) {
            wire.clearDepth();
            wire.setDepthCeiling(CEILING_DEPTH_M);
            wire.setDepthFloor(FLOOR_DEPTH_M);
            wire.setDepthMarker(ORDERED_DEPTH_M);
            wire.setDepthYRange(0.0, 250.0);
            depthCleared = true;
        }
    }

    /** Start sending invented samples. */
    public void start() {
        loadFormsOnce();
        timer.start();
    }

    /** Stop sending samples. The last picture stays on screen. */
    public void stop() {
        timer.stop();
    }

    private void tick() {
        tickCount = tickCount + 1;
        steerShip();
        moveTargets();
        advanceTorpedoTrail();
        moveWeaponBox();
        publish();
        publishMotion();
        sampleDepth();
        publishGauges();
    }

    /** Barely creeping ownship with a tiny course wander. */
    private void steerShip() {
        legTicks = legTicks + 1;
        if (legTicks >= 120) {
            legTicks = 0;
            shipSteerDeg = -shipSteerDeg;
        }
        shipCourseDeg = wrap(shipCourseDeg + shipSteerDeg);
        LatLon next = move(shipLatDeg, shipLonDeg, shipCourseDeg, OWN_SHIP_KNOTS, HOURS_PER_TICK);
        shipLatDeg = next.getLatDeg();
        shipLonDeg = next.getLonDeg();
    }

    /** Three tracks at ~1 Nm per minute. */
    private void moveTargets() {
        for (int i = 0; i < targets.length; i++) {
            DemoTarget t = targets[i];
            t.courseDeg = wrap(t.courseDeg + t.turnPerTick);
            LatLon next = move(t.latDeg, t.lonDeg, t.courseDeg, t.speedKnots, HOURS_PER_TICK);
            t.latDeg = next.getLatDeg();
            t.lonDeg = next.getLonDeg();
        }
    }

    /** Reveal one preset torpedo sample each second. */
    private void advanceTorpedoTrail() {
        if (torpedoPath.length == 0) {
            return;
        }
        if (torpedoRevealCount == 0) {
            revealNextTorpedoPoint();
            return;
        }
        torpedoTickAccum = torpedoTickAccum + 1;
        if (torpedoTickAccum < TICKS_PER_SEC) {
            return;
        }
        torpedoTickAccum = 0;
        revealNextTorpedoPoint();
    }

    private void revealNextTorpedoPoint() {
        if (torpedoRevealCount >= torpedoPath.length) {
            return;
        }
        torpedoRevealCount = torpedoRevealCount + 1;
        trail.clear();
        for (int i = 0; i < torpedoRevealCount; i++) {
            trail.add(torpedoPath[i].copy());
        }
        syncTrajectoryLatLon();
    }

    /** Keep the weapon box near the first engaged target. */
    private void moveWeaponBox() {
        DemoTarget lead = targets[0];
        LatLon lag = move(lead.latDeg, lead.lonDeg, wrap(lead.courseDeg + 180.0), 1.5);
        weaponBoxLatDeg = lag.getLatDeg();
        weaponBoxLonDeg = lag.getLonDeg();
        weaponBoxStateTicks = weaponBoxStateTicks + 1;
        if (weaponBoxStateTicks >= 50) {
            weaponBoxStateTicks = 0;
            weaponBoxStateIndex = (weaponBoxStateIndex + 1) % BOX_STATES.length;
        }
    }

    private void publish() {
        GraphicsSceneState scene = view.getScene();
        OwnshipData ownship = scene.getOwnship();
        ownship.setLabel("OS");
        ownship.setPosition(new LatLon(shipLatDeg, shipLonDeg));
        ownship.setCourseDeg(shipCourseDeg);
        ownship.setSpeedKnots(OWN_SHIP_KNOTS);
        ownship.setSafetyNm(SAFETY_NM);
        scene.setOwnship(ownship);

        TargetData[] bag = new TargetData[targets.length];
        for (int i = 0; i < targets.length; i++) {
            bag[i] = toTargetData(targets[i]);
        }
        scene.setTargets(bag);

        EngagementData e1 = engagementOf("1", "E1", bag[0], engagementTrail1);
        EngagementData e2 = engagementOf("2", "E2", bag[1], engagementTrail2);
        scene.setEngagements(new EngagementData[] { e1, e2 });
        scene.setVisibleEngagementIds(new String[] { "1", "2" });

        if (wirePageActive && trail.size() > 0) {
            scene.setWeapons(new WeaponData[] { weaponSnapshot() });
        } else {
            scene.setWeapons(new WeaponData[0]);
        }

        scene.setCartography(cartography.updateCartography(
                view.getWidth(), view.getHeight(), shipLatDeg, shipLonDeg, scene.worldRangeNm()));
        view.setScene(scene);
    }

    private WeaponData weaponSnapshot() {
        WeaponTrailPoint[] points = weaponTrailPoints();
        WeaponData weapon = new WeaponData();
        weapon.setId("W1");
        weapon.setLabel("W1");
        weapon.setTrailPoints(points);
        weapon.setTargetBoxPosition(new LatLon(weaponBoxLatDeg, weaponBoxLonDeg));
        weapon.setTargetBoxState(BOX_STATES[weaponBoxStateIndex]);
        weapon.setVisionAngleDeg(VISION_ANGLE_DEG);
        weapon.setVisionRangeNm(VISION_RANGE_NM);
        return weapon;
    }

    private EngagementData engagementOf(String id, String label, TargetData nested, LatLon[] trailPoints) {
        EngagementData engagement = new EngagementData();
        engagement.setId(id);
        engagement.setLabel(label);
        engagement.setRRangeNm(R_RANGE_NM);
        engagement.setAshCriticalDistanceM(ASH_CRITICAL_M);
        engagement.setAshNominalDistanceM(ASH_NOMINAL_M);
        engagement.setAshBearingDeg(ASH_BEARING_DEG);
        engagement.setAshCriticalChordWidthNm(ASH_CHORD_WIDTH_NM);
        engagement.setAshNominalChordWidthNm(ASH_CHORD_WIDTH_NM);
        engagement.setTargets(new TargetData[] { nested });
        engagement.setEngagementTrail(trailPoints);
        return engagement;
    }

    private void publishMotion() {
        if (engagementView == null) {
            return;
        }
        String cog = Convert.text(shipCourseDeg);
        String sog = Convert.text(OWN_SHIP_KNOTS);
        String dsm = Convert.text(depthM > 1.0 ? depthM : 12.0);
        engagementView.getReadout().setMotion(cog, sog, dsm);
    }

    private void sampleDepth() {
        if (!wirePageActive || wire == null) {
            return;
        }
        if (!depthCleared) {
            wire.clearDepth();
            wire.setDepthCeiling(CEILING_DEPTH_M);
            wire.setDepthFloor(FLOOR_DEPTH_M);
            wire.setDepthMarker(ORDERED_DEPTH_M);
            wire.setDepthYRange(0.0, 250.0);
            depthCleared = true;
        }
        depthTimeIndex = depthTimeIndex + DEPTH_TIME_STEP;
        depthM = depthM + (ORDERED_DEPTH_M - depthM) * 0.06;
        double wobbleM = depthM > 40.0 ? 3.0 * Math.sin(depthTimeIndex / 4.0) : 0.0;
        wire.addOneDepthPoint(depthTimeIndex, depthM + wobbleM);
        wire.setDepthMarker(ORDERED_DEPTH_M);
    }

    private void publishGauges() {
        if (wire == null) {
            return;
        }
        double tipRange = tipRangeNm();
        double osWire = Math.min(12.0, 0.5 + tipRange * 0.4);
        double wpnWire = Math.min(10.0, tipRange * 0.35);
        double battery = Math.max(40.0, 95.0 - tickCount * 0.002);
        wire.setGaugeReadings(
                Convert.text(osWire),
                Convert.text(wpnWire),
                Convert.text(battery),
                Convert.text(Math.abs(depthM - ORDERED_DEPTH_M)),
                Convert.text(Math.max(0.2, tipRange)));
    }

    /** Push current torpedo tip lat/lon into the WG trajectory form. */
    private void syncTrajectoryLatLon() {
        if (wire == null || torpedoRevealCount < 1) {
            return;
        }
        WeaponTrailPoint tip = torpedoPath[torpedoRevealCount - 1];
        LatLon at = tip.getPosition();
        if (at == null) {
            return;
        }
        Trajectory value = wire.readTrajectory(DEMO_TUBE);
        if (value == null) {
            value = demoTrajectory();
        }
        value.setLat(Convert.text(at.getLatDeg()));
        value.setLon(Convert.text(at.getLonDeg()));
        value.setWCoOutput(Convert.text(tip.getBearingDeg()));
        value.setWSpOutput("40");
        value.setWDpOutput(Convert.text(depthM > 1.0 ? depthM : ORDERED_DEPTH_M));
        value.setRt(formatRunTime(torpedoRevealCount));
        wire.applyTrajectory(DEMO_TUBE, value);
    }

    private void loadFormsOnce() {
        if (formsLoaded || engagementView == null) {
            return;
        }
        formsLoaded = true;
        engagementView.loadDemoParameters(
                new String[] { "1", "2" },
                demoEngagementRecord(),
                demoWeaponConfig());
        if (wire != null) {
            wire.showTube(DEMO_TUBE);
            wire.applyTrajectory(DEMO_TUBE, demoTrajectory());
            wire.applyTorpedoParameters(demoTorpedoParameters());
            wire.setDepthCeiling(CEILING_DEPTH_M);
            wire.setDepthFloor(FLOOR_DEPTH_M);
            wire.setDepthMarker(ORDERED_DEPTH_M);
            wire.setDepthYRange(0.0, 250.0);
            loadDemoTracks();
        }
    }

    private void loadDemoTracks() {
        TrackTreePanel tree = wire.getTrackTree();
        tree.setTracks(TrackTreePanel.SYSTEM_TRACK, TrackTreePanel.UNKNOWN, new Object[] {"S-0101"});
        tree.setTracks(TrackTreePanel.SYSTEM_TRACK, TrackTreePanel.SURFACE,
            new Object[] {"S-0201", "S-0202", "S-0203"});
        tree.setTracks(TrackTreePanel.SYSTEM_TRACK, TrackTreePanel.SUB_SURFACE, new Object[] {"S-0301"});
        tree.setTracks(TrackTreePanel.SYSTEM_TRACK, TrackTreePanel.AIR, new Object[] {"S-0401", "S-0402"});
        tree.setTracks(TrackTreePanel.TACTICAL_TRACK, TrackTreePanel.SURFACE, new Object[] {"T-0201"});
        tree.setTracks(TrackTreePanel.TACTICAL_TRACK, TrackTreePanel.SUB_SURFACE,
            new Object[] {"T-0301", "T-0302"});
    }

    private Engagement demoEngagementRecord() {
        DemoTarget t = targets[0];
        Engagement engagement = new Engagement();
        engagement.setField2("1");
        engagement.setGroup1("Attack");
        engagement.setField3("6");
        engagement.setGroup5("DEMO-WC-01");
        engagement.setP1(Convert.text(bearing(shipLatDeg, shipLonDeg, t.latDeg, t.lonDeg)));
        engagement.setP2(Convert.text(rangeNm(shipLatDeg, shipLonDeg, t.latDeg, t.lonDeg)));
        engagement.setP4("65");
        engagement.setP9(Convert.text(t.latDeg));
        engagement.setP8(Convert.text(t.lonDeg));
        engagement.setTrack("101");
        engagement.setTr(Convert.text(rangeNm(shipLatDeg, shipLonDeg, t.latDeg, t.lonDeg)));
        engagement.setTCo(Convert.text(t.courseDeg));
        engagement.setTSp(Convert.text(t.speedKnots));
        engagement.setAtb("35");
        engagement.setTargetType("Sub Surface");
        engagement.setField1(Convert.text(shipCourseDeg));
        engagement.setGroup2("045");
        engagement.setGroup3("12");
        engagement.setGroup4("0");
        engagement.setP3("0");
        engagement.setP5("0");
        engagement.setP6("600");
        return engagement;
    }

    private static WeaponConfig demoWeaponConfig() {
        WeaponConfig config = new WeaponConfig();
        config.setWeapon(WeaponConfigState.EHWT_WAR);
        config.setConfigName("DEMO-WC-01".toCharArray());
        config.setInitialSpeed(new Double(40.0));
        config.setOrderedSpeed(new Double(35.0));
        config.setOrderedDepth(new Double(ORDERED_DEPTH_M));
        config.setSearchSpeed(new Double(30.0));
        config.setEnbDist(new Float(1500f));
        config.setUdl(new Float(40f));
        config.setLdl(new Float(120f));
        config.setAsh(OnOff.ON);
        config.setMaxRd(new Float(18000f));
        config.setAcousticHeadMode(AcousticHeadMode.PASSIVE);
        config.setAttackSonarRange(new Float(2500f));
        config.setAttackMode(TargetType.SUB_SURFACE);
        config.setWakeGuidance(OnOff.OFF);
        config.setGuidanceMode(GuidanceMode.CCM);
        return config;
    }

    private Trajectory demoTrajectory() {
        Trajectory value = new Trajectory();
        value.setRt("0:0:00");
        value.setMaxRt("0:10:00");
        value.setWtb("012");
        value.setTthb("008");
        value.setTtvb("004");
        value.setWr("2.4");
        value.setApfDtn("ON");
        value.setAchm("PASSIVE");
        value.setNdb("1");
        value.setLat(Convert.text(shipLatDeg));
        value.setLon(Convert.text(shipLonDeg));
        value.setTtr("T1");
        value.setWtr("W1");
        value.setWCoOutput(Convert.text(shipCourseDeg));
        value.setWSpOutput("40");
        value.setWDpOutput(Convert.text(ORDERED_DEPTH_M));
        value.setWCo(Convert.text(shipCourseDeg));
        value.setWSp("40");
        value.setWDp(Convert.text(ORDERED_DEPTH_M));
        value.setTgtId("T1");
        return value;
    }

    private static TorpedoParameters demoTorpedoParameters() {
        TorpedoParameters value = new TorpedoParameters();
        value.setEnableDistOutput("1500");
        value.setEnableDistInput("1500");
        value.setSaPatternOutput(TorpedoSearchPattern.SP1.toString());
        value.setSaPatternInput(TorpedoSearchPattern.SP1.toString());
        value.setSaWidthOutput("800");
        value.setSaWidthInput("800");
        value.setSaLengthOutput("2000");
        value.setSaLengthInput("2000");
        value.setAshOutput(OnOff.ON.toString());
        value.setAshInput(OnOff.ON.toString());
        value.setUdlOutput("40");
        value.setUdlInput("40");
        value.setLdlOutput("120");
        value.setLdlInput("120");
        value.setAchmOutput(AcousticHeadMode.PASSIVE.toString());
        value.setAchmInput(AcousticHeadMode.PASSIVE.toString());
        value.setAcousticModeOutput(AcousticMode.ACTIVE.toString());
        value.setAcousticModeInput(AcousticMode.ACTIVE.toString());
        value.setAttackModeOutput(TargetType.SUB_SURFACE.toString());
        value.setAttackModeInput(TargetType.SUB_SURFACE.toString());
        value.setWakeSensOutput(OnOff.OFF.toString());
        value.setWakeSensInput(OnOff.OFF.toString());
        value.setFuseOutput(OnOff.ON.toString());
        value.setFuseInput(OnOff.ON.toString());
        value.setHomeEnabOutput(OnOff.ON.toString());
        value.setHomeEnabInput(OnOff.ON.toString());
        value.setIntGuideModeOutput("Pursuit");
        value.setIntGuideModeInput("Pursuit");
        value.setTorpedoStopOutput("Running");
        value.setTorpedoStopInput("Running");
        value.setHomingContactOutput("NONE");
        value.setBatteryVoltageOutput("48.2");
        value.setMotorCurrentOutput("12.4");
        value.setMotorCurrentInput("12.4");
        value.setFocRecapOutput("OK");
        value.setFocRecapInput("OK");
        value.setBinPressureOutput("1.02");
        value.setBinPressureInput("1.02");
        value.setAcchmEchoOutput("CLR");
        value.setAcchmEchoInput("CLR");
        return value;
    }

    private void placeTargets() {
        targets[0] = targetAt("T1", 12.0, 6.0, 110.0, TARGET_KNOTS, 0.02);
        targets[1] = targetAt("T2", 8.0, -8.0, 200.0, TARGET_KNOTS, -0.015);
        targets[2] = targetAt("T3", 18.0, 0.0, 40.0, TARGET_KNOTS, 0.01);
    }

    private DemoTarget targetAt(String id, double aheadNm, double starboardNm,
            double courseDeg, double speedKnots, double turnPerTick) {
        LatLon at = offset(aheadNm, starboardNm);
        DemoTarget t = new DemoTarget();
        t.id = id;
        t.latDeg = at.getLatDeg();
        t.lonDeg = at.getLonDeg();
        t.courseDeg = courseDeg;
        t.speedKnots = speedKnots;
        t.turnPerTick = turnPerTick;
        return t;
    }

    /** Fixed engagement trails from ownship toward T1 and T2 (not live). */
    private void buildEngagementTrails() {
        engagementTrail1 = fixedTrailToward(targets[0], 4);
        engagementTrail2 = fixedTrailToward(targets[1], 4);
    }

    private LatLon[] fixedTrailToward(DemoTarget target, int steps) {
        double course = bearing(shipLatDeg, shipLonDeg, target.latDeg, target.lonDeg);
        double totalNm = rangeNm(shipLatDeg, shipLonDeg, target.latDeg, target.lonDeg) * 0.85;
        LatLon[] points = new LatLon[steps];
        for (int i = 0; i < steps; i++) {
            double nm = totalNm * (i + 1) / (double) steps;
            points[i] = move(shipLatDeg, shipLonDeg, course, nm);
        }
        return points;
    }

    /**
     * Preset torpedo polyline toward T1 with a mild arc.
     * Revealed one sample per second into the live trail bag.
     */
    private void buildTorpedoPath() {
        DemoTarget aim = targets[0];
        double base = bearing(shipLatDeg, shipLonDeg, aim.latDeg, aim.lonDeg);
        torpedoPath = new WeaponTrailPoint[TORPEDO_PATH_POINTS];
        double lat = shipLatDeg;
        double lon = shipLonDeg;
        double course = base;
        double stepNm = TORPEDO_PATH_NM / (TORPEDO_PATH_POINTS - 1);
        for (int i = 0; i < TORPEDO_PATH_POINTS; i++) {
            double bend = 8.0 * Math.sin(i / 40.0);
            course = wrap(base + bend);
            torpedoPath[i] = new WeaponTrailPoint(new LatLon(lat, lon), course);
            if (i < TORPEDO_PATH_POINTS - 1) {
                LatLon next = move(lat, lon, course, stepNm);
                lat = next.getLatDeg();
                lon = next.getLonDeg();
            }
        }
        torpedoRevealCount = 0;
        trail.clear();
    }

    private void seedWeaponBox() {
        DemoTarget lead = targets[0];
        LatLon lag = move(lead.latDeg, lead.lonDeg, wrap(lead.courseDeg + 180.0), 1.5);
        weaponBoxLatDeg = lag.getLatDeg();
        weaponBoxLonDeg = lag.getLonDeg();
        weaponBoxStateIndex = 0;
        weaponBoxStateTicks = 0;
    }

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

    private static TargetData toTargetData(DemoTarget t) {
        TargetData data = new TargetData();
        data.setId(t.id);
        data.setLabel(t.id);
        data.setPosition(new LatLon(t.latDeg, t.lonDeg));
        data.setCourseDeg(t.courseDeg);
        data.setSpeedKnots(t.speedKnots);
        return data;
    }

    private WeaponTrailPoint[] weaponTrailPoints() {
        WeaponTrailPoint[] points = new WeaponTrailPoint[trail.size()];
        for (int i = 0; i < trail.size(); i++) {
            WeaponTrailPoint sample = (WeaponTrailPoint) trail.get(i);
            points[i] = sample == null ? null : sample.copy();
        }
        return points;
    }

    private double tipRangeNm() {
        if (torpedoRevealCount < 1) {
            return 0.0;
        }
        LatLon tip = torpedoPath[torpedoRevealCount - 1].getPosition();
        if (tip == null) {
            return 0.0;
        }
        return rangeNm(shipLatDeg, shipLonDeg, tip.getLatDeg(), tip.getLonDeg());
    }

    private static String formatRunTime(int seconds) {
        int h = seconds / 3600;
        int m = (seconds % 3600) / 60;
        int s = seconds % 60;
        return h + ":" + (m < 10 ? "0" : "") + m + ":" + (s < 10 ? "0" : "") + s;
    }

    private static LatLon move(double latDeg, double lonDeg, double courseDeg, double knots, double hours) {
        double nm = knots * hours;
        return move(latDeg, lonDeg, courseDeg, nm);
    }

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

    private static double bearing(double fromLatDeg, double fromLonDeg, double toLatDeg, double toLonDeg) {
        double north = (toLatDeg - fromLatDeg) * NM_PER_DEG;
        double cosLat = Math.cos(Math.toRadians(fromLatDeg));
        double east = (toLonDeg - fromLonDeg) * NM_PER_DEG * cosLat;
        return wrap(Math.toDegrees(Math.atan2(east, north)));
    }

    private static double rangeNm(double fromLatDeg, double fromLonDeg, double toLatDeg, double toLonDeg) {
        double north = (toLatDeg - fromLatDeg) * NM_PER_DEG;
        double cosLat = Math.cos(Math.toRadians(fromLatDeg));
        double east = (toLonDeg - fromLonDeg) * NM_PER_DEG * cosLat;
        return Math.sqrt(north * north + east * east);
    }

    private static double wrap(double degrees) {
        double turned = degrees % 360.0;
        if (turned < 0.0) {
            turned = turned + 360.0;
        }
        return turned;
    }

    /** Mutable track used only inside this simulator. */
    private static final class DemoTarget {
        private String id;
        private double latDeg;
        private double lonDeg;
        private double courseDeg;
        private double speedKnots;
        private double turnPerTick;
    }
}
