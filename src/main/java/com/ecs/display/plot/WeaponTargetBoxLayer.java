package com.ecs.display.plot;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

import com.ecs.display.plot.geo.LatLon;
import com.ecs.display.plot.geo.ViewTransform;
import com.ecs.display.plot.geom.Geom;
import com.ecs.display.plot.geom.ScreenPoint;
import com.ecs.display.plot.log.PlotFields;
import com.ecs.display.plot.log.PlotLog;

/**
 * Weapon target box: colored + (H/V from {@link WeaponTargetBoxState})
 * inside a light-gray square, distinct from the white engagement target mark.
 */
public class WeaponTargetBoxLayer implements Layer {

    private static final Color GREEN = new Color(0x2E, 0xA8, 0x4A);
    private static final Color RED = new Color(0xE5, 0x39, 0x35);
    private static final Color BOX = new Color(0xB0, 0xB0, 0xB0);
    private static final Color LABEL = new Color(0xDC, 0xDC, 0xDC);
    private static final int HALF_BOX = 10;
    private static final int ARM = 14;

    public String getId() {
        return LayerVisibility.WEAPON_TARGET_BOX;
    }

    public void paint(Graphics2D g, int width, int height, GraphicsSceneState scene) {
        if (!PlotLog.requireNonNull("WeaponTargetBoxLayer", "scene", scene)) {
            return;
        }
        LatLon centre = scene.getCentre();
        EngagementData[] engagements = scene.getEngagements();
        if (!PlotLog.requireNonNull("WeaponTargetBoxLayer", "centre", centre,
                PlotFields.scene(scene))) {
            return;
        }
        if (!PlotLog.requireNonNull("WeaponTargetBoxLayer", "engagements", engagements,
                PlotFields.scene(scene))) {
            return;
        }
        ViewTransform tx = new ViewTransform(centre, scene.getRangeNm(), width, height);
        Graphics2D local = (Graphics2D) g.create();
        for (int i = 0; i < engagements.length; i++) {
            EngagementData engagement = engagements[i];
            if (!PlotLog.requireNonNull("WeaponTargetBoxLayer",
                    "engagements[" + i + "]", engagement)) {
                continue;
            }
            String[] weaponIds = engagement.getWeaponIds();
            if (!PlotLog.requireNonNull("WeaponTargetBoxLayer",
                    "weaponIds for engagement=" + engagement.getId(), weaponIds,
                    PlotFields.engagement(engagement))) {
                continue;
            }
            for (int w = 0; w < weaponIds.length; w++) {
                String weaponId = weaponIds[w];
                if (weaponId == null || weaponId.length() == 0) {
                    PlotLog.missing("WeaponTargetBoxLayer",
                            "weaponIds[" + w + "] engagement=" + engagement.getId(),
                            PlotFields.engagement(engagement));
                    continue;
                }
                WeaponData weapon = scene.findWeaponById(weaponId);
                if (weapon == null) {
                    PlotLog.missing("WeaponTargetBoxLayer",
                            "weapon id=" + weaponId + " engagement=" + engagement.getId(),
                            PlotFields.engagement(engagement));
                    continue;
                }
                paintBox(local, tx, centre, weapon);
            }
        }
        local.dispose();
    }

    /**
     * Pure: colored cross and enclosing square at the weapon target-box position.
     */
    public static void paintBox(Graphics2D g, ViewTransform tx, LatLon centre, WeaponData weapon) {
        if (!PlotLog.requireNonNull("WeaponTargetBoxLayer.paintBox", "g", g)) {
            return;
        }
        if (!PlotLog.requireNonNull("WeaponTargetBoxLayer.paintBox", "tx", tx)) {
            return;
        }
        if (!PlotLog.requireNonNull("WeaponTargetBoxLayer.paintBox", "centre", centre)) {
            return;
        }
        if (!PlotLog.requireNonNull("WeaponTargetBoxLayer.paintBox", "weapon", weapon)) {
            return;
        }
        LatLon box = weapon.getTargetBoxPosition();
        if (box == null) {
            PlotLog.missing("WeaponTargetBoxLayer.paintBox",
                    "targetBoxPosition weapon=" + weapon.getLabel(),
                    PlotFields.weapon(weapon));
            return;
        }
        WeaponTargetBoxState state = weapon.getTargetBoxState();
        if (state == null) {
            PlotLog.debug("targetBoxState", state, "null value encountered; using default");
            state = WeaponTargetBoxState.HORIZONTAL_GREEN_VERTICAL_GREEN;
        }
        ScreenPoint p = Geom.latLonToScreen(tx, box, centre);
        int x = p.getX();
        int y = p.getY();
        g.setStroke(new BasicStroke(1.5f));
        g.setColor(state.isHorizontalGreen() ? GREEN : RED);
        g.drawLine(x - ARM, y, x + ARM, y);
        g.setColor(state.isVerticalGreen() ? GREEN : RED);
        g.drawLine(x, y - ARM, x, y + ARM);
        g.setColor(BOX);
        g.drawRect(x - HALF_BOX, y - HALF_BOX, HALF_BOX * 2, HALF_BOX * 2);
        SceneLabel.draw(g, x, y, weapon.getLabel(), LABEL);
    }

    public void collectSelectables(List<Selectable> out, GraphicsSceneState scene,
                                   int width, int height) {
    }
}
