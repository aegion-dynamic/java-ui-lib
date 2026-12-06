package com.ecs.display;

/**
 * REFERENCE ONLY — system pull/publish shim, kept commented out.
 * The live writer is {@link SceneSimulator}.
 * Uncomment this class and restore the EcsView {@code new SystemBackendAdapter(...)}
 * wiring when connecting to the real system again.
 */

// package com.ecs.display;
//
// import java.awt.event.ActionEvent;
// import java.awt.event.ActionListener;
//
// import javax.swing.Timer;
//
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
//  * Shim for the system backend while wiring is unfinished.
//  * A timer periodically {@link #pull() pulls} from the system and
//  * {@link #publish() publishes} onto the plot. Pull does not invent
//  * positions, courses, speeds, trails, or labels that look like live data —
//  * unset/null values stay unset so wrong or missing handoff data is visible.
//  * Targets and weapons are flat bags and every entry paints; an engagement nests the
//  * targets its R-range circle wraps. Ids are stored text, not matched.
//  */
// public final class SystemBackendAdapter {
//
//     private static final int TICK_MS = 200;
//
//     private final GraphicsView view;
//     private final WgView wire;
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
//     public SystemBackendAdapter(GraphicsView view, WgView wire) {
//         this.view = view;
//         this.wire = wire;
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
//      * Until the real system is wired, every field stays null/unset —
//      * do not seed demo lat/lon, labels, or speeds here.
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
//      * Engagements from the system (label, R-range, nested targets).
//      * Returns null when none are available. Replace the body with the real system read.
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
//      * Replace the body with the real system read.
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
//      */
//     private void publish() {
//         GraphicsSceneState scene = view.getScene();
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
