package com.ecs.display.plot;

/**
 * On/off flags for every layer in the PPI stack.
 * All layers default to visible.
 */
public class LayerVisibility {

    public static final String CHECKERBOARD = "checkerboard";
    public static final String GRID = "grid";
    public static final String RANGE_CIRCLES = "rangeCircles";
    public static final String DIAL = "dial";
    public static final String BAFFLE = "baffle";
    public static final String TORPEDO_TRAIL = "torpedoTrail";
    public static final String TARGET_TRAVERSAL_HEAD = "targetTraversalHead";
    public static final String TARGET = "target";
    public static final String SHIP_VECTOR = "shipVector";

    private boolean checkerboard = true;
    private boolean grid = true;
    private boolean rangeCircles = true;
    private boolean dial = true;
    private boolean baffle = true;
    private boolean torpedoTrail = true;
    private boolean targetTraversalHead = true;
    private boolean target = true;
    private boolean shipVector = true;

    public LayerVisibility() {
    }

    /** Copy of these flags. */
    public LayerVisibility copy() {
        LayerVisibility other = new LayerVisibility();
        other.checkerboard = checkerboard;
        other.grid = grid;
        other.rangeCircles = rangeCircles;
        other.dial = dial;
        other.baffle = baffle;
        other.torpedoTrail = torpedoTrail;
        other.targetTraversalHead = targetTraversalHead;
        other.target = target;
        other.shipVector = shipVector;
        return other;
    }

    /** Whether the layer with this id is drawn. Unknown ids are treated as hidden. */
    public boolean isVisible(String layerId) {
        if (CHECKERBOARD.equals(layerId)) {
            return checkerboard;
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
        if (TARGET_TRAVERSAL_HEAD.equals(layerId)) {
            return targetTraversalHead;
        }
        if (TARGET.equals(layerId)) {
            return target;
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
        if (TARGET_TRAVERSAL_HEAD.equals(layerId)) {
            targetTraversalHead = visible;
            return true;
        }
        if (TARGET.equals(layerId)) {
            target = visible;
            return true;
        }
        if (SHIP_VECTOR.equals(layerId)) {
            shipVector = visible;
            return true;
        }
        return false;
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

    public boolean isTargetTraversalHead() {
        return targetTraversalHead;
    }

    public void setTargetTraversalHead(boolean targetTraversalHead) {
        this.targetTraversalHead = targetTraversalHead;
    }

    public boolean isTarget() {
        return target;
    }

    public void setTarget(boolean target) {
        this.target = target;
    }

    public boolean isShipVector() {
        return shipVector;
    }

    public void setShipVector(boolean shipVector) {
        this.shipVector = shipVector;
    }
}
