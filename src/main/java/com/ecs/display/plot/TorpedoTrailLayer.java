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
import com.ecs.display.plot.log.PlotFields;
import com.ecs.display.plot.log.PlotLog;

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
        if (!PlotLog.requireNonNull("TorpedoTrailLayer", "scene", scene)) {
            return;
        }
        LatLon centre = scene.getCentre();
        if (!PlotLog.requireNonNull("TorpedoTrailLayer", "centre", centre,
                PlotFields.scene(scene))) {
            return;
        }
        ViewTransform tx = new ViewTransform(centre, scene.getRangeNm(), width, height);
        Graphics2D local = (Graphics2D) g.create();

        EngagementData[] engagements = scene.getEngagements();
        if (engagements != null) {
            for (int i = 0; i < engagements.length; i++) {
                EngagementData engagement = engagements[i];
                if (!PlotLog.requireNonNull("TorpedoTrailLayer",
                        "engagements[" + i + "]", engagement)) {
                    continue;
                }
                String[] weaponIds = engagement.getWeaponIds();
                if (!PlotLog.requireNonNull("TorpedoTrailLayer",
                        "weaponIds for engagement=" + engagement.getId(), weaponIds,
                        PlotFields.engagement(engagement))) {
                    continue;
                }
                for (int w = 0; w < weaponIds.length; w++) {
                    String weaponId = weaponIds[w];
                    if (weaponId == null || weaponId.length() == 0) {
                        PlotLog.missing("TorpedoTrailLayer",
                                "weaponIds[" + w + "] engagement=" + engagement.getId(),
                                PlotFields.engagement(engagement));
                        continue;
                    }
                    WeaponData weapon = scene.findWeaponById(weaponId);
                    if (weapon == null) {
                        PlotLog.missing("TorpedoTrailLayer",
                                "weapon id=" + weaponId + " engagement=" + engagement.getId(),
                                PlotFields.engagement(engagement));
                        continue;
                    }
                    LatLon[] trail = weapon.getTrailPositions();
                    paintTrail(local, tx, trail, centre, weapon);
                    paintWeaponLabel(local, tx, centre, weapon, trail);
                }
            }
        } else {
            PlotLog.missing("TorpedoTrailLayer", "engagements", PlotFields.scene(scene));
            paintTrail(local, tx, scene.getTrailPoints(), centre, null);
        }
        local.dispose();
    }

    /** Pure: Catmull-Rom trail from lat/lon control points. */
    public static void paintTrail(Graphics2D g, ViewTransform tx, LatLon[] trail, LatLon centre) {
        paintTrail(g, tx, trail, centre, null);
    }

    /**
     * Same as {@link #paintTrail(Graphics2D, ViewTransform, LatLon[], LatLon)} with an
     * optional weapon for field dumps when the trail cannot be plotted.
     */
    public static void paintTrail(Graphics2D g, ViewTransform tx, LatLon[] trail, LatLon centre,
            WeaponData weapon) {
        if (!PlotLog.requireNonNull("TorpedoTrailLayer.paintTrail", "tx", tx)) {
            return;
        }
        if (!PlotLog.requireNonNull("TorpedoTrailLayer.paintTrail", "centre", centre)) {
            return;
        }
        String fields = weapon == null
                ? PlotFields.trailPositions(trail)
                : PlotFields.join(new String[] {
                        PlotFields.weapon(weapon),
                        PlotFields.trailPositions(trail)
                });
        if (trail == null) {
            PlotLog.missing("TorpedoTrailLayer.paintTrail", "trail", fields);
            return;
        }
        if (trail.length < 2) {
            PlotLog.invalid("TorpedoTrailLayer.paintTrail",
                    "trail too short length=" + trail.length, fields);
            return;
        }
        Cartesian[] samples = Geom.trailSamples(trail, centre, SAMPLES);
        if (samples.length < 2) {
            PlotLog.invalid("TorpedoTrailLayer.paintTrail",
                    "trail samples too short length=" + samples.length, fields);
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
        if (!PlotLog.requireNonNull("TorpedoTrailLayer.paintWeaponLabel", "weapon", weapon)) {
            return;
        }
        String fields = PlotFields.join(new String[] {
                PlotFields.weapon(weapon),
                PlotFields.trailPositions(trail)
        });
        if (trail == null) {
            PlotLog.missing("TorpedoTrailLayer.paintWeaponLabel",
                    "trail weapon=" + weapon.getLabel(), fields);
            return;
        }
        if (trail.length == 0) {
            PlotLog.invalid("TorpedoTrailLayer.paintWeaponLabel",
                    "empty trail weapon=" + weapon.getLabel(), fields);
            return;
        }
        LatLon tip = trail[trail.length - 1];
        if (tip == null) {
            PlotLog.missing("TorpedoTrailLayer.paintWeaponLabel",
                    "trail tip weapon=" + weapon.getLabel(), fields);
            return;
        }
        ScreenPoint p = Geom.latLonToScreen(tx, tip, centre);
        SceneLabel.draw(g, p.getX(), p.getY(), weapon.getLabel(), TRAIL);
    }

    public void collectSelectables(List<Selectable> out, GraphicsSceneState scene,
                                   int width, int height) {
    }
}
