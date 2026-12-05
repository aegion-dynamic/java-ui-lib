package com.ecs.display.plot;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

import com.ecs.display.plot.geo.Cartesian;
import com.ecs.display.plot.geo.LatLon;
import com.ecs.display.plot.geo.ViewTransform;
import com.ecs.display.plot.geom.Geom;
import com.ecs.display.plot.geom.ScreenPoint;

/**
 * Torpedo trail layer. Drawing is a pure static function of lat/lon controls + transform.
 */
public class TorpedoTrailLayer implements Layer {

    private static final Color TRAIL = new Color(220, 120, 80);
    private static final int SAMPLES = 16;

    public String getId() {
        return LayerVisibility.TORPEDO_TRAIL;
    }

    public void paint(Graphics2D g, int width, int height, GraphicsSceneState scene) {
        if (scene == null) {
            PlotErrors.requiredNull("TorpedoTrailLayer", "scene");
            return;
        }
        LatLon centre = scene.getCentre();
        if (centre == null) {
            PlotErrors.requiredNull("TorpedoTrailLayer", "centre");
            return;
        }
        ViewTransform tx = new ViewTransform(centre, scene.getRangeNm(), width, height);
        Graphics2D local = (Graphics2D) g.create();

        EngagementData[] engagements = scene.getEngagements();
        if (engagements != null) {
            for (int i = 0; i < engagements.length; i++) {
                EngagementData engagement = engagements[i];
                if (engagement == null) {
                    PlotErrors.requiredNull("TorpedoTrailLayer", "engagements[" + i + "]");
                    continue;
                }
                WeaponData[] weapons = engagement.getWeapons();
                if (weapons == null) {
                    PlotErrors.requiredNull("TorpedoTrailLayer",
                            "weapons for engagement=" + engagement.getId());
                    continue;
                }
                for (int w = 0; w < weapons.length; w++) {
                    WeaponData weapon = weapons[w];
                    if (weapon == null) {
                        PlotErrors.requiredNull("TorpedoTrailLayer",
                                "weapons[" + w + "] engagement=" + engagement.getId());
                        continue;
                    }
                    LatLon[] trail = weapon.getTrailPositions();
                    paintTrail(local, tx, trail, centre);
                    paintWeaponLabel(local, tx, centre, weapon, trail);
                }
            }
        } else {
            PlotErrors.requiredNull("TorpedoTrailLayer", "engagements");
            paintTrail(local, tx, scene.getTrailPoints(), centre);
        }
        local.dispose();
    }

    /** Pure: Catmull-Rom trail from lat/lon control points. */
    public static void paintTrail(Graphics2D g, ViewTransform tx, LatLon[] trail, LatLon centre) {
        if (tx == null) {
            PlotErrors.requiredNull("TorpedoTrailLayer.paintTrail", "tx");
            return;
        }
        if (centre == null) {
            PlotErrors.requiredNull("TorpedoTrailLayer.paintTrail", "centre");
            return;
        }
        if (trail == null) {
            PlotErrors.requiredNull("TorpedoTrailLayer.paintTrail", "trail");
            return;
        }
        if (trail.length < 2) {
            PlotErrors.invalid("TorpedoTrailLayer.paintTrail",
                    "trail too short length=" + trail.length);
            return;
        }
        Cartesian[] samples = Geom.trailSamples(trail, centre, SAMPLES);
        if (samples.length < 2) {
            PlotErrors.invalid("TorpedoTrailLayer.paintTrail",
                    "trail samples too short length=" + samples.length);
            return;
        }
        g.setColor(TRAIL);
        g.setStroke(new BasicStroke(2f));
        for (int i = 1; i < samples.length; i++) {
            ScreenPoint a = Geom.toScreen(tx, samples[i - 1]);
            ScreenPoint b = Geom.toScreen(tx, samples[i]);
            g.drawLine(a.getX(), a.getY(), b.getX(), b.getY());
        }
    }

    private static void paintWeaponLabel(Graphics2D g, ViewTransform tx, LatLon centre,
                                         WeaponData weapon, LatLon[] trail) {
        if (weapon == null) {
            PlotErrors.requiredNull("TorpedoTrailLayer.paintWeaponLabel", "weapon");
            return;
        }
        if (trail == null) {
            PlotErrors.requiredNull("TorpedoTrailLayer.paintWeaponLabel",
                    "trail weapon=" + weapon.getLabel());
            return;
        }
        if (trail.length == 0) {
            PlotErrors.invalid("TorpedoTrailLayer.paintWeaponLabel",
                    "empty trail weapon=" + weapon.getLabel());
            return;
        }
        LatLon tip = trail[trail.length - 1];
        if (tip == null) {
            PlotErrors.requiredNull("TorpedoTrailLayer.paintWeaponLabel",
                    "trail tip weapon=" + weapon.getLabel());
            return;
        }
        ScreenPoint p = Geom.latLonToScreen(tx, tip, centre);
        SceneLabel.draw(g, p.getX(), p.getY(), weapon.getLabel(), TRAIL);
    }

    public void collectSelectables(List<Selectable> out, GraphicsSceneState scene,
                                   int width, int height) {
    }
}
