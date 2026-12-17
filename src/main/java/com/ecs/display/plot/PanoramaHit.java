package com.ecs.display.plot;

/**
 * One acoustic-panorama detection.
 * Axes are general: X is usually relative bearing (deg), Y is usually elevation (deg).
 * {@link #level} is relative strength in 0…1 (0 = faint, 1 = strongest highlight).
 */
public final class PanoramaHit {

    private final double x;
    private final double y;
    private final double level;

    /**
     * @param x horizontal axis value (default range −60…60)
     * @param y vertical axis value (default range 30…−30, higher drawn toward the top)
     * @param level highlight strength 0…1; values outside are clamped when painted
     */
    public PanoramaHit(double x, double y, double level) {
        this.x = x;
        this.y = y;
        this.level = level;
    }

    /** Horizontal axis value. */
    public double getX() {
        return x;
    }

    /** Vertical axis value. */
    public double getY() {
        return y;
    }

    /** Relative strength 0…1. */
    public double getLevel() {
        return level;
    }
}
