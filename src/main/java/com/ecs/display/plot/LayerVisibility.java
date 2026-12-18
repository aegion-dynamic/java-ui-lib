package com.ecs.display.plot;

/**
 * On/off flags for every layer in the PPI stack.
 * All layers default to visible.
 */
public class LayerVisibility {

    public static final String CHECKERBOARD = "checkerboard";
    public static final String CARTOGRAPHY = "cartography";
    public static final String GRID = "grid";
    public static final String RANGE_CIRCLES = "rangeCircles";
    public static final String DIAL = "dial";
    public static final String BAFFLE = "baffle";
    public static final String TORPEDO_TRAIL = "torpedoTrail";
    public static final String ENGAGEMENT_TRAIL = "engagementTrail";
    public static final String ASH_LINES = "ashLines";
    public static final String VISION_CONE = "visionCone";
    public static final String SAFETY_CIRCLE = "safetyCircle";
    public static final String RRANGE_CIRCLE = "rRangeCircle";
    public static final String TARGET = "target";
    public static final String WEAPON_TARGET_BOX = "weaponTargetBox";
    public static final String SHIP_VECTOR = "shipVector";

    private boolean checkerboard = true;
    private boolean cartography = true;
    private boolean grid = true;
    private boolean rangeCircles = true;
    private boolean dial = true;
    private boolean baffle = true;
    private boolean torpedoTrail = true;
    private boolean engagementTrail = true;
    private boolean ashLines = true;
    private boolean visionCone = true;
    private boolean safetyCircle = true;
    private boolean rRangeCircle = true;
    private boolean target = true;
    private boolean weaponTargetBox = true;
    private boolean shipVector = true;

    public LayerVisibility() {
    }

    /** Copy of these flags. */
    public LayerVisibility copy() {
        LayerVisibility other = new LayerVisibility();
        other.checkerboard = checkerboard;
        other.cartography = cartography;
        other.grid = grid;
        other.rangeCircles = rangeCircles;
        other.dial = dial;
        other.baffle = baffle;
        other.torpedoTrail = torpedoTrail;
        other.engagementTrail = engagementTrail;
        other.ashLines = ashLines;
        other.visionCone = visionCone;
        other.safetyCircle = safetyCircle;
        other.rRangeCircle = rRangeCircle;
        other.target = target;
        other.weaponTargetBox = weaponTargetBox;
        other.shipVector = shipVector;
        return other;
    }

    /** Whether the layer with this id is drawn. Unknown ids are treated as hidden. */
    public boolean isVisible(String layerId) {
        if (CHECKERBOARD.equals(layerId)) {
            return checkerboard;
        }
        if (CARTOGRAPHY.equals(layerId)) {
            return cartography;
        }
        if (GRID.equals(layerId)) {
            return grid;
        }
        if (RANGE_CIRCLES.equals(layerId)) {
            return rangeCircles;
        }
        if (DIAL.equals(layerId)) {
            return dial;
        }
        if (BAFFLE.equals(layerId)) {
            return baffle;
        }
        if (TORPEDO_TRAIL.equals(layerId)) {
            return torpedoTrail;
        }
        if (ENGAGEMENT_TRAIL.equals(layerId)) {
            return engagementTrail;
        }
        if (ASH_LINES.equals(layerId)) {
            return ashLines;
        }
        if (VISION_CONE.equals(layerId)) {
            return visionCone;
        }
        if (SAFETY_CIRCLE.equals(layerId)) {
            return safetyCircle;
        }
        if (RRANGE_CIRCLE.equals(layerId)) {
            return rRangeCircle;
        }
        if (TARGET.equals(layerId)) {
            return target;
        }
        if (WEAPON_TARGET_BOX.equals(layerId)) {
            return weaponTargetBox;
        }
        if (SHIP_VECTOR.equals(layerId)) {
            return shipVector;
        }
        return false;
    }

    /**
     * Set one layer flag by id.
     * Returns false when the id is unknown.
     */
    public boolean setVisible(String layerId, boolean visible) {
        if (CHECKERBOARD.equals(layerId)) {
            checkerboard = visible;
            return true;
        }
        if (CARTOGRAPHY.equals(layerId)) {
            cartography = visible;
            return true;
        }
        if (GRID.equals(layerId)) {
            grid = visible;
            return true;
        }
        if (RANGE_CIRCLES.equals(layerId)) {
            rangeCircles = visible;
            return true;
        }
        if (DIAL.equals(layerId)) {
            dial = visible;
            return true;
        }
        if (BAFFLE.equals(layerId)) {
            baffle = visible;
            return true;
        }
        if (TORPEDO_TRAIL.equals(layerId)) {
            torpedoTrail = visible;
            return true;
        }
        if (ENGAGEMENT_TRAIL.equals(layerId)) {
            engagementTrail = visible;
            return true;
        }
        if (ASH_LINES.equals(layerId)) {
            ashLines = visible;
            return true;
        }
        if (VISION_CONE.equals(layerId)) {
            visionCone = visible;
            return true;
        }
        if (SAFETY_CIRCLE.equals(layerId)) {
            safetyCircle = visible;
            return true;
        }
        if (RRANGE_CIRCLE.equals(layerId)) {
            rRangeCircle = visible;
            return true;
        }
        if (TARGET.equals(layerId)) {
            target = visible;
            return true;
        }
        if (WEAPON_TARGET_BOX.equals(layerId)) {
            weaponTargetBox = visible;
            return true;
        }
        if (SHIP_VECTOR.equals(layerId)) {
            shipVector = visible;
            return true;
        }
        return false;
    }

    public boolean isCartography() {
        return cartography;
    }

    public void setCartography(boolean cartography) {
        this.cartography = cartography;
    }

    public boolean isCheckerboard() {
        return checkerboard;
    }

    public void setCheckerboard(boolean checkerboard) {
        this.checkerboard = checkerboard;
    }

    public boolean isGrid() {
        return grid;
    }

    public void setGrid(boolean grid) {
        this.grid = grid;
    }

    public boolean isRangeCircles() {
        return rangeCircles;
    }

    public void setRangeCircles(boolean rangeCircles) {
        this.rangeCircles = rangeCircles;
    }

    public boolean isDial() {
        return dial;
    }

    public void setDial(boolean dial) {
        this.dial = dial;
    }

    public boolean isBaffle() {
        return baffle;
    }

    public void setBaffle(boolean baffle) {
        this.baffle = baffle;
    }

    public boolean isTorpedoTrail() {
        return torpedoTrail;
    }

    public void setTorpedoTrail(boolean torpedoTrail) {
        this.torpedoTrail = torpedoTrail;
    }

    public boolean isEngagementTrail() {
        return engagementTrail;
    }

    public void setEngagementTrail(boolean engagementTrail) {
        this.engagementTrail = engagementTrail;
    }

    public boolean isAshLines() {
        return ashLines;
    }

    public void setAshLines(boolean ashLines) {
        this.ashLines = ashLines;
    }

    public boolean isVisionCone() {
        return visionCone;
    }

    public void setVisionCone(boolean visionCone) {
        this.visionCone = visionCone;
    }

    public boolean isSafetyCircle() {
        return safetyCircle;
    }

    public void setSafetyCircle(boolean safetyCircle) {
        this.safetyCircle = safetyCircle;
    }

    public boolean isRRangeCircle() {
        return rRangeCircle;
    }

    public void setRRangeCircle(boolean rRangeCircle) {
        this.rRangeCircle = rRangeCircle;
    }

    public boolean isTarget() {
        return target;
    }

    public void setTarget(boolean target) {
        this.target = target;
    }

    public boolean isWeaponTargetBox() {
        return weaponTargetBox;
    }

    public void setWeaponTargetBox(boolean weaponTargetBox) {
        this.weaponTargetBox = weaponTargetBox;
    }

    public boolean isShipVector() {
        return shipVector;
    }

    public void setShipVector(boolean shipVector) {
        this.shipVector = shipVector;
    }
}
