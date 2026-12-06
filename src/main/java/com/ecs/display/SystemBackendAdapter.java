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
//     /** One poll: pull system state, then publish it. */
//     private void tick() {
//         pull();
//         publish();
//     }
//
//     /**
//      * Read the latest system snapshot into pulled fields.
//      * Until the real system is wired, every field stays null/unset.
//      * Do not seed demo lat/lon, labels, or speeds here.
//      */
//     private void pull() {
//         pulledOwnship = pullOwnship();
//         pulledEngagements = pullEngagements();
//         pulledTargets = pullTargets();
//         pulledWeapons = pullWeapons();
//         pulledVisibleEngagementIds = pullVisibleEngagementIds();
//         pullDepth();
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
//      * Engagements from the system (soft-link id lists only).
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
//      * Visible engagement ids from the system. Returns null when unset.
//      * {@link #publish()} replaces this with the id selected on the engagement view
//      * when one is selected. Replace the body with the real system read.
//      */
//     private String[] pullVisibleEngagementIds() {
//         return null;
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
//             scene.setOwnship(unset);
//         } else {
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
//         scene.setEngagements(pulledEngagements);
//         scene.setTargets(pulledTargets);
//         scene.setWeapons(pulledWeapons);
//         scene.setVisibleEngagementIds(pulledVisibleEngagementIds);
//
//         PlotLog.fields("SystemBackendAdapter.publish.scene",
//                 PlotFields.join(new String[] {
//                         PlotFields.scene(scene),
//                         PlotFields.engagements(scene.getEngagements()),
//                         PlotFields.targets(scene.getTargets()),
//                         PlotFields.weapons(scene.getWeapons())
//                 }));
//         view.setScene(scene);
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
