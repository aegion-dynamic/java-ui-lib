package com.ecs.display;

/**
 * REFERENCE ONLY — system pull/publish shim, kept commented out.
 * The live writer is {@link SceneSimulator}.
 * Uncomment this class and restore the EcsView {@code new SystemBackendAdapter(...)}
 * wiring when connecting to the real system again.
 */

//
// import java.awt.event.ActionEvent;
// import java.awt.event.ActionListener;
//
// import javax.swing.Timer;
//
// import com.ecs.display.eng.EngagementView;
// import com.ecs.display.plot.EngagementData;
// import com.ecs.display.plot.GraphicsSceneState;
// import com.ecs.display.plot.GraphicsView;
// import com.ecs.display.plot.OwnshipData;
// import com.ecs.display.plot.TargetData;
// import com.ecs.display.plot.WeaponData;
// import com.ecs.display.plot.log.PlotFields;
// import com.ecs.display.plot.log.PlotLog;
// import com.ecs.display.wg.WgView;
//
// /**
//  * Template for the real system pull/publish path.
//  * A timer {@link #pull() pulls} from the system and {@link #publish() publishes}
//  * onto the plot. Pull does not invent positions, courses, speeds, trails, or labels.
//  * The engagement id is the one selected on {@link EngagementView}. Their id is an
//  * int; the plot stores that same number as text. A missing engagement record does
//  * not drop the id.
//  *
//  * <p>Not started by {@link EcsView}. {@link SceneSimulator} is still the live writer.
//  * Restore the commented {@code new SystemBackendAdapter(...)} lines in {@code EcsView}
//  * when this template should drive the plot.
//  */
// public final class SystemBackendAdapter {
//
//     private static final int TICK_MS = 200;
//
//     private final GraphicsView view;
//     private final WgView wire;
//     private final EngagementView engagementView;
//     private final Timer timer;
//
//     /** Last pulled ownship; null fields mean unset from the system. */
//     private OwnshipData pulledOwnship;
//     /** Last pulled engagements; null means none from the system. */
//     private EngagementData[] pulledEngagements;
//     /** Last pulled targets; null means none from the system. */
//     private TargetData[] pulledTargets;
//     /** Last pulled weapons; null means none from the system. */
//     private WeaponData[] pulledWeapons;
//     /** Last pulled visible engagement ids; null means unset. */
//     private String[] pulledVisibleEngagementIds;
//     /** True after depth has been cleared once for this run. */
//     private boolean depthCleared;
//
//     public SystemBackendAdapter(GraphicsView view, WgView wire, EngagementView engagementView) {
//         this.view = view;
//         this.wire = wire;
//         this.engagementView = engagementView;
//         timer = new Timer(TICK_MS, new ActionListener() {
//             /** Pull from the system, then publish onto the plot. */
//             public void actionPerformed(ActionEvent event) {
//                 tick();
//             }
//         });
//     }
//
//     /** Start the pull/publish timer. */
//     public void start() {
//         timer.start();
//     }
//
//     /** Stop the pull/publish timer. The last picture stays on screen. */
//     public void stop() {
//         timer.stop();
//     }
//
//     /**
//      * One poll. Pull and publish are separate so a null failure names which one
//      * stopped the timer. The last picture stays.
//      */
//     private void tick() {
//         try {
//             pull();
//         } catch (NullPointerException ex) {
//             stopAfterNull("pull");
//         }
//         try {
//             publish();
//         } catch (NullPointerException ex) {
//             stopAfterNull("publish");
//         }
//     }
//
//     /** Stop the timer and name the step that threw. */
//     private void stopAfterNull(String step) {
//         timer.stop();
//         PlotLog.missing("SystemBackendAdapter." + step, "null; timer stopped");
//     }
//     
//     /*
//      * Sample pull once NavigationModel, EngagementModel, TargetModel, and TorpedoModel exist.
//      * Engagements, targets, and torpedoes come back as ArrayList. The plot setters take
//      * arrays, so each pull builds an ArrayList and converts it with toArray.
//      * Import java.util.ArrayList. Construct the plot object, set its fields, then add it.
//      *
//      * private OwnshipData pullOwnship() {
//      *     NavigationOwnship navigation = NavigationModel.getOwnShipData();
//      *     if (navigation == null) {
//      *         return null;
//      *     }
//      *     OwnshipData ownship = new OwnshipData();
//      *     ownship.setLabel("OS");
//      *     ownship.setPosition(navigation.getPosition());
//      *     ownship.setCourseDeg(navigation.getCourseDeg());
//      *     ownship.setSpeedKnots(navigation.getSpeedKnots());
//      *     // One safety radius, on the ownship snapshot. EngagementData has no safety field.
//      *     ownship.setSafetyNm(navigation.getSafetyNm());
//      *     return ownship;
//      * }
//      *
//      * private EngagementData[] pullEngagements() {
//      *     ArrayList<Engagement> incoming = EngagementModel.getEngagements();
//      *     if (incoming == null) {
//      *         return null;
//      *     }
//      *     ArrayList<EngagementData> built = new ArrayList<EngagementData>();
//      *     for (int i = 0; i < incoming.size(); i++) {
//      *         Engagement engagement = incoming.get(i);
//      *         if (engagement == null) {
//      *             continue;
//      *         }
//      *         EngagementData data = new EngagementData();
//      *         data.setId(engagement.getId());
//      *         data.setLabel(engagement.getLabel());
//      *         data.setRRangeNm(engagement.getRRangeNm());
//      *         // getTargetId() is an int. One engagement has one track.
//      *         // pullTargets has already run. Nest that whole TargetData.
//      *         // setTargets copies it. The copy is the circle and the label.
//      *         // The blue square stays the bag entry with the same id.
//      *         // Weapons are not set here. One engagement may own many weapons;
//      *         // EngagementData has no weapon field. Those weapons are pullWeapons.
//      *         TargetData track = trackFor(engagement.getTargetId());
//      *         if (track == null) {
//      *             data.setTargets(new TargetData[0]);
//      *         } else {
//      *             data.setTargets(new TargetData[] { track });
//      *         }
//      *         built.add(data);
//      *     }
//      *     return built.toArray(new EngagementData[built.size()]);
//      * }
//      *
//      * private TargetData trackFor(int trackId) {
//      *     String id = String.valueOf(trackId);
//      *     if (pulledTargets == null) {
//      *         PlotLog.missing("pullEngagements.trackFor", "targets id=" + id);
//      *         return null;
//      *     }
//      *     for (int i = 0; i < pulledTargets.length; i++) {
//      *         TargetData track = pulledTargets[i];
//      *         if (track == null || !id.equals(track.getId())) {
//      *             continue;
//      *         }
//      *         return track;
//      *     }
//      *     PlotLog.missing("pullEngagements.trackFor", "target id=" + id);
//      *     return null;
//      * }
//      *
//      * private TargetData[] pullTargets() {
//      *     ArrayList<Target> incoming = TargetModel.getTargets();
//      *     if (incoming == null) {
//      *         return null;
//      *     }
//      *     ArrayList<TargetData> built = new ArrayList<TargetData>();
//      *     for (int i = 0; i < incoming.size(); i++) {
//      *         Target target = incoming.get(i);
//      *         if (!PlotLog.requireNonNull("pullTargets", "target[" + i + "]", target)) {
//      *             continue;
//      *         }
//      *         TargetData data = new TargetData();
//      *         data.setId(target.getId());
//      *         data.setLabel(target.getLabel());
//      *         if (target.getPosition() == null) {
//      *             PlotLog.missing("pullTargets", "target.position id=" + target.getId());
//      *         } else {
//      *             data.setPosition(target.getPosition());
//      *         }
//      *         data.setCourseDeg(target.getCourseDeg());
//      *         data.setSpeedKnots(target.getSpeedKnots());
//      *         built.add(data);
//      *     }
//      *     return built.toArray(new TargetData[built.size()]);
//      * }
//      *
//      * Visible ids are not a fixed "1". pullVisibleEngagementIds copies the id of
//      * every EngagementData pullEngagements just returned. pull() already calls
//      * that after pullEngagements.
//      *
//      * Torpedoes are the weapon bag. Each torpedo's samples become the orange trail,
//      * oldest first. Two samples with positions are required before the line draws.
//      * The weapon name is drawn at the last sample.
//      *
//      * private WeaponData[] pullWeapons() {
//      *     ArrayList<Torpedo> incoming = TorpedoModel.getTorpedoes();
//      *     if (incoming == null) {
//      *         return null;
//      *     }
//      *     ArrayList<WeaponData> built = new ArrayList<WeaponData>();
//      *     for (int i = 0; i < incoming.size(); i++) {
//      *         Torpedo torpedo = incoming.get(i);
//      *         if (torpedo == null) {
//      *             continue;
//      *         }
//      *         WeaponData weapon = new WeaponData();
//      *         weapon.setId(torpedo.getId());
//      *         weapon.setLabel(torpedo.getLabel());
//      *         weapon.setTrailPoints(trailOf(torpedo));
//      *         addMarks(weapon, torpedo);
//      *         built.add(weapon);
//      *     }
//      *     return built.toArray(new WeaponData[built.size()]);
//      * }
//      *
//      * private WeaponTrailPoint[] trailOf(Torpedo torpedo) {
//      *     ArrayList<TorpedoSample> samples = torpedo.getTrail();
//      *     if (samples == null) {
//      *         return new WeaponTrailPoint[0];
//      *     }
//      *     ArrayList<WeaponTrailPoint> trail = new ArrayList<WeaponTrailPoint>();
//      *     for (int i = 0; i < samples.size(); i++) {
//      *         TorpedoSample sample = samples.get(i);
//      *         if (sample == null || sample.getPosition() == null) {
//      *             continue;
//      *         }
//      *         trail.add(new WeaponTrailPoint(sample.getPosition(), sample.getBearingDeg()));
//      *     }
//      *     return trail.toArray(new WeaponTrailPoint[trail.size()]);
//      * }
//      *
//      * Marks on that same WeaponData. Call this after setTrailPoints.
//      * A null box position skips the gray cross. Chord width 0 skips ASH.
//      * Vision range or angle of 0 skips the cone. The cone and the ASH bearing
//      * both use the bearing stored on the last trail sample.
//      *
//      * private void addMarks(WeaponData weapon, Torpedo torpedo) {
//      *     // Gray square and coloured cross. State picks green or red on each arm.
//      *     weapon.setTargetBoxPosition(torpedo.getTargetBoxPosition());
//      *     weapon.setTargetBoxState(WeaponTargetBoxState.HORIZONTAL_GREEN_VERTICAL_GREEN);
//      *
//      *     // ASH chords from ownship. Distances are metres. Chord width is nautical miles.
//      *     // One call sets both the critical and the nominal bearing.
//      *     weapon.setAshCriticalDistanceM(torpedo.getAshCriticalDistanceM());
//      *     weapon.setAshNominalDistanceM(torpedo.getAshNominalDistanceM());
//      *     weapon.setAshBearingDeg(torpedo.getAshBearingDeg());
//      *     weapon.setAshCriticalChordWidthNm(torpedo.getAshCriticalChordWidthNm());
//      *     weapon.setAshNominalChordWidthNm(torpedo.getAshNominalChordWidthNm());
//      *
//      *     // Green vision cone at the trail tip. Angle is the full cone, range is nautical miles.
//      *     weapon.setVisionAngleDeg(torpedo.getVisionAngleDeg());
//      *     weapon.setVisionRangeNm(torpedo.getVisionRangeNm());
//      * }
//      */
//
//     /**
//      * Read the latest system snapshot into pulled fields.
//      * Each read is its own try, so the log names the one that was null.
//      * Targets are pulled before engagements. An engagement nests one of those
//      * TargetData copies, chosen by getTargetId().
//      * Until the real system is wired, every field stays null/unset —
//      * do not seed demo lat/lon, labels, or speeds here.
//      */
//     private void pull() {
//         try {
//             PlotLog.info("SystemBackendAdapter.pullOwnship", "start");
//             pulledOwnship = pullOwnship();
//             PlotLog.fields("SystemBackendAdapter.pullOwnship",
//                     "ownship={" + PlotFields.ownship(pulledOwnship) + "}");
//         } catch (NullPointerException ex) {
//             stopAfterNull("pullOwnship");
//         }
//         try {
//             PlotLog.info("SystemBackendAdapter.pullTargets", "start");
//             pulledTargets = pullTargets();
//             PlotLog.fields("SystemBackendAdapter.pullTargets",
//                     PlotFields.targets(pulledTargets));
//         } catch (NullPointerException ex) {
//             stopAfterNull("pullTargets");
//         }
//         try {
//             PlotLog.info("SystemBackendAdapter.pullEngagements", "start");
//             pulledEngagements = pullEngagements();
//             PlotLog.fields("SystemBackendAdapter.pullEngagements",
//                     PlotFields.engagements(pulledEngagements));
//         } catch (NullPointerException ex) {
//             stopAfterNull("pullEngagements");
//         }
//         try {
//             PlotLog.info("SystemBackendAdapter.pullWeapons", "start");
//             pulledWeapons = pullWeapons();
//             PlotLog.fields("SystemBackendAdapter.pullWeapons",
//                     PlotFields.weapons(pulledWeapons));
//         } catch (NullPointerException ex) {
//             stopAfterNull("pullWeapons");
//         }
//         try {
//             PlotLog.info("SystemBackendAdapter.pullVisibleEngagementIds", "start");
//             pulledVisibleEngagementIds = pullVisibleEngagementIds();
//             PlotLog.fields("SystemBackendAdapter.pullVisibleEngagementIds",
//                     PlotFields.pair("visibleEngagementIds",
//                             formatIds(pulledVisibleEngagementIds)));
//         } catch (NullPointerException ex) {
//             stopAfterNull("pullVisibleEngagementIds");
//         }
//         try {
//             PlotLog.info("SystemBackendAdapter.pullDepth", "start");
//             pullDepth();
//             PlotLog.info("SystemBackendAdapter.pullDepth", "done");
//         } catch (NullPointerException ex) {
//             stopAfterNull("pullDepth");
//         }
//     }
//
//     /**
//      * Ownship from the system. Returns null when the system has no ownship yet.
//      * Replace the body with the real system read.
//      */
//     private OwnshipData pullOwnship() {
//         return null;
//     }
//
//     /**
//      * Engagements from the system (label, R-range, nested targets).
//      * Returns null when none are available. Replace the body with the real system read.
//      * Their engagement id is an int. Store it with {@link #engIdText(int)} before
//      * {@link EngagementData#setId(String)}.
//      */
//     private EngagementData[] pullEngagements() {
//         return null;
//     }
//
//     /**
//      * Flat target bag from the system. Returns null when none are available.
//      * Ids must be opaque publisher ids. Replace the body with the real system read.
//      */
//     private TargetData[] pullTargets() {
//         return null;
//     }
//
//     /**
//      * Flat weapon bag from the system. Returns null when none are available.
//      * Ids must be opaque publisher ids. Replace the body with the real system read.
//      */
//     private WeaponData[] pullWeapons() {
//         return null;
//     }
//
//     /**
//      * Id of every engagement {@link #pullEngagements()} just returned.
//      * Null when that pull returned null. An empty engagement array stays empty.
//      */
//     private String[] pullVisibleEngagementIds() {
//         if (pulledEngagements == null) {
//             return null;
//         }
//         int count = 0;
//         for (int i = 0; i < pulledEngagements.length; i++) {
//             if (pulledEngagements[i] != null) {
//                 count++;
//             }
//         }
//         String[] ids = new String[count];
//         int n = 0;
//         for (int i = 0; i < pulledEngagements.length; i++) {
//             EngagementData engagement = pulledEngagements[i];
//             if (engagement != null) {
//                 ids[n] = engagement.getId();
//                 n++;
//             }
//         }
//         return ids;
//     }
//
//     /**
//      * Depth samples from the system. Until wired, only clear once so demo
//      * depth points do not linger; do not invent dive samples.
//      */
//     private void pullDepth() {
//         if (wire == null || depthCleared) {
//             return;
//         }
//         wire.clearDepth();
//         depthCleared = true;
//     }
//
//     /**
//      * Hand the last pulled snapshot to the plot.
//      * Starts from {@code getScene()} so range and display settings survive each tick.
//      * The selected engagement id is applied even when the system returned no engagement.
//      */
//     private void publish() {
//         PlotLog.info("SystemBackendAdapter.publish", "start");
//         GraphicsSceneState scene = view.getScene();
//         applySelectedEngagementId();
//
//         PlotLog.fields("SystemBackendAdapter.publish", PlotFields.join(new String[] {
//                 "pulledOwnship={" + PlotFields.ownship(pulledOwnship) + "}",
//                 PlotFields.engagements(pulledEngagements),
//                 PlotFields.targets(pulledTargets),
//                 PlotFields.weapons(pulledWeapons),
//                 PlotFields.pair("visibleEngagementIds",
//                         formatIds(pulledVisibleEngagementIds))
//         }));
//
//         if (pulledOwnship == null) {
//             PlotLog.missing("SystemBackendAdapter.publish", "ownship",
//                     "producer returned null ownship");
//             OwnshipData unset = new OwnshipData();
//             unset.setLabel(null);
//             unset.setPosition(null);
//             unset.setCourseDeg(0.0);
//             unset.setSpeedKnots(0.0);
//             unset.setSafetyNm(0.0);
//             PlotLog.info("SystemBackendAdapter.publish", "setOwnship unset");
//             scene.setOwnship(unset);
//         } else {
//             PlotLog.info("SystemBackendAdapter.publish", "setOwnship");
//             scene.setOwnship(pulledOwnship);
//         }
//
//         if (pulledEngagements == null) {
//             PlotLog.missing("SystemBackendAdapter.publish", "engagements",
//                     "producer returned null engagements");
//         }
//         if (pulledTargets == null) {
//             PlotLog.missing("SystemBackendAdapter.publish", "targets",
//                     "producer returned null targets");
//         }
//         if (pulledWeapons == null) {
//             PlotLog.missing("SystemBackendAdapter.publish", "weapons",
//                     "producer returned null weapons");
//         }
//         PlotLog.info("SystemBackendAdapter.publish", "setEngagements");
//         scene.setEngagements(pulledEngagements);
//         PlotLog.info("SystemBackendAdapter.publish", "setTargets");
//         scene.setTargets(pulledTargets);
//         PlotLog.info("SystemBackendAdapter.publish", "setWeapons");
//         scene.setWeapons(pulledWeapons);
//         PlotLog.info("SystemBackendAdapter.publish", "setVisibleEngagementIds");
//         scene.setVisibleEngagementIds(pulledVisibleEngagementIds);
//
//         PlotLog.fields("SystemBackendAdapter.publish.scene",
//                 PlotFields.join(new String[] {
//                         PlotFields.scene(scene),
//                         PlotFields.engagements(scene.getEngagements()),
//                         PlotFields.targets(scene.getTargets()),
//                         PlotFields.weapons(scene.getWeapons())
//                 }));
//         PlotLog.info("SystemBackendAdapter.publish", "setScene");
//         view.setScene(scene);
//         PlotLog.info("SystemBackendAdapter.publish", "done");
//     }
//
//     /**
//      * Their selected engagement id, as the text the plot stores.
//      * Null when the drop-down is blank. This does not read the engagement record,
//      * so a failed apply does not clear it.
//      */
//     private String selectedEngagementId() {
//         if (engagementView == null) {
//             return null;
//         }
//         Integer id = engagementView.getSelectedEngmId();
//         if (id == null) {
//             return null;
//         }
//         return id.toString();
//     }
//
//     /**
//      * Put the selected id onto the snapshot.
//      * When the system returned no engagement, one snapshot is published with that
//      * id and no invented positions. When the system returned engagements, the id
//      * is written onto the first one that does not already carry it.
//      */
//     private void applySelectedEngagementId() {
//         String engId = selectedEngagementId();
//         if (engId == null) {
//             return;
//         }
//         pulledVisibleEngagementIds = new String[] { engId };
//         if (pulledEngagements == null || pulledEngagements.length == 0) {
//             PlotLog.missing("SystemBackendAdapter.publish", "engagements",
//                     "no system engagement; publishing selected id " + engId);
//             EngagementData engagement = new EngagementData();
//             engagement.setId(engId);
//             engagement.setLabel("E" + engId);
//             pulledEngagements = new EngagementData[] { engagement };
//             return;
//         }
//         for (int i = 0; i < pulledEngagements.length; i++) {
//             EngagementData engagement = pulledEngagements[i];
//             if (engagement != null && engId.equals(engagement.getId())) {
//                 return;
//             }
//         }
//         EngagementData first = pulledEngagements[0];
//         if (first == null) {
//             first = new EngagementData();
//             pulledEngagements[0] = first;
//         }
//         first.setId(engId);
//         if (first.getLabel().length() == 0) {
//             first.setLabel("E" + engId);
//         }
//     }
//
//     /** Their int engagement id as the text {@link EngagementData#setId(String)} stores. */
//     static String engIdText(int id) {
//         return Integer.toString(id);
//     }
//
//     /**
//      * Replace the targets on the engagement selected in the Eng drop-down.
//      * A null list does nothing, including when apply failed and only the id is known.
//      * An empty list clears that engagement's targets and leaves other engagements.
//      * Copy their track models into {@link TargetData} first. Their int id is text.
//      *
//      * <pre>
//      * List drawn = new ArrayList();
//      * for (int i = 0; i &lt; tracks.size(); i++) {
//      *     Track track = (Track) tracks.get(i);
//      *     if (track == null) {
//      *         continue;
//      *     }
//      *     TargetData target = new TargetData();
//      *     target.setId(engIdText(track.getId()));
//      *     target.setLabel(track.getName());
//      *     target.setPosition(new LatLon(track.getLat(), track.getLon()));
//      *     target.setCourseDeg(track.getCourse());
//      *     target.setSpeedKnots(track.getSpeed());
//      *     drawn.add(target);
//      * }
//      * publishSelectedTracks(drawn);
//      * </pre>
//      */
//     private void publishSelectedTracks(List tracks) {
//         String engId = selectedEngagementId();
//         if (engId == null || tracks == null) {
//             return;
//         }
//         int count = 0;
//         for (int i = 0; i < tracks.size(); i++) {
//             if (tracks.get(i) instanceof TargetData) {
//                 count = count + 1;
//             }
//         }
//         TargetData[] targets = new TargetData[count];
//         int next = 0;
//         for (int i = 0; i < tracks.size(); i++) {
//             Object item = tracks.get(i);
//             if (item instanceof TargetData) {
//                 targets[next] = (TargetData) item;
//                 next = next + 1;
//             }
//         }
//         view.setTargets(engId, targets);
//     }
//
//     /**
//      * Replace the weapons on the selected engagement.
//      * A null list does nothing. The list holds {@link WeaponData}.
//      */
//     private void publishSelectedWeapons(List weapons) {
//         String engId = selectedEngagementId();
//         if (engId == null || weapons == null) {
//             return;
//         }
//         int count = 0;
//         for (int i = 0; i < weapons.size(); i++) {
//             if (weapons.get(i) instanceof WeaponData) {
//                 count = count + 1;
//             }
//         }
//         WeaponData[] copy = new WeaponData[count];
//         int next = 0;
//         for (int i = 0; i < weapons.size(); i++) {
//             Object item = weapons.get(i);
//             if (item instanceof WeaponData) {
//                 copy[next] = (WeaponData) item;
//                 next = next + 1;
//             }
//         }
//         view.setWeapons(engId, copy);
//     }
//
//     private static String formatIds(String[] ids) {
//         if (ids == null) {
//             return "null";
//         }
//         if (ids.length == 0) {
//             return "[]";
//         }
//         StringBuilder sb = new StringBuilder();
//         sb.append('[');
//         for (int i = 0; i < ids.length; i++) {
//             if (i > 0) {
//                 sb.append(',');
//             }
//             sb.append(ids[i] == null ? "null" : ids[i]);
//         }
//         sb.append(']');
//         return sb.toString();
//     }
// }
