package com.ecs.display;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.Timer;

import com.ecs.display.plot.GraphicsSceneState;
import com.ecs.display.plot.GraphicsView;
import com.ecs.display.wg.WgView;
import com.ecs.display.plot.geo.LatLon;

/**
 * Stand-in for the server while the graphics are checked.
 * Each tick moves the ship, lays a trail, parks a target ahead of it,
 * and appends one depth sample. It does not store a record of its own.
 */
public final class SceneSimulator {

    private static final int TICK_MS = 200;
    private static final int TRAIL_LIMIT = 48;
    private static final double NM_PER_DEG = 60.0;
    /** Hours of motion squeezed into one tick, so 12 knots is visible on the PPI. */
    private static final double HOURS_PER_TICK = 30.0 / 3600.0;

    private final GraphicsView view;
    private final WgView wire;
    private final Timer timer;
    private final List trail = new ArrayList();

    private double lat = 15.0;
    private double lon = 70.0;
    private double course = 30.0;
    private double depthX;
    private boolean depthCleared;

    public SceneSimulator(GraphicsView view, WgView wire) {
        this.view = view;
        this.wire = wire;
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

    /** One step of ship motion, trail, target, and depth. */
    private void tick() {
        course = course + 1.2;
        if (course >= 360.0) {
            course = course - 360.0;
        }
        double speed = 12.0;
        double nm = speed * HOURS_PER_TICK;
        double rad = Math.toRadians(course);
        double north = nm * Math.cos(rad);
        double east = nm * Math.sin(rad);
        double cosLat = Math.cos(Math.toRadians(lat));
        if (Math.abs(cosLat) < 1e-6) {
            cosLat = 1e-6;
        }
        lat = lat + north / NM_PER_DEG;
        lon = lon + east / (NM_PER_DEG * cosLat);

        LatLon ship = new LatLon(lat, lon);
        trail.add(ship);
        while (trail.size() > TRAIL_LIMIT) {
            trail.remove(0);
        }

        double ahead = Math.toRadians(course);
        double side = Math.toRadians(course + 90.0);
        double targetNorth = 8.0 * Math.cos(ahead) + 4.0 * Math.cos(side);
        double targetEast = 8.0 * Math.sin(ahead) + 4.0 * Math.sin(side);
        LatLon target = new LatLon(
            lat + targetNorth / NM_PER_DEG,
            lon + targetEast / (NM_PER_DEG * cosLat));

        GraphicsSceneState scene = view.getScene();
        scene.setCentre(ship);
        scene.setCourseDeg(course);
        scene.setSpeedKnots(speed);
        scene.setTarget(target);
        scene.setTrailPoints(trailPoints());
        view.setScene(scene);

        if (wire == null) {
            return;
        }
        if (!depthCleared) {
            wire.clearDepth();
            depthCleared = true;
        }
        depthX = depthX + 0.4;
        double depth = 4.0 + 3.0 * Math.sin(depthX / 4.0);
        wire.addDepthPoint(depthX, depth);
    }

    /** The trail kept so far, oldest first. */
    private LatLon[] trailPoints() {
        LatLon[] points = new LatLon[trail.size()];
        for (int i = 0; i < trail.size(); i++) {
            points[i] = (LatLon) trail.get(i);
        }
        return points;
    }
}
