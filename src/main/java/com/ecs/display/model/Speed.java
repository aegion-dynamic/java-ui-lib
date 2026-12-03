package com.ecs.display.model;

/**
 * A speed in knots. Knots are not an SI unit.
 * Initial Speed and Search Speed use this.
 */
public final class Speed {

    private final double knots;

    public Speed(double knots) {
        this.knots = knots;
    }

    /** Returns the knots. */
    public double getKnots() {
        return knots;
    }

    /** Blank text is no speed. Anything that is not a number is no speed. */
    public static Speed parse(String text) {
        if (Numbers.blank(text)) {
            return null;
        }
        try {
            return new Speed(Double.parseDouble(text.trim()));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /** True when the other value is the same number. */
    public boolean equals(Object other) {
        if (!(other instanceof Speed)) {
            return false;
        }
        return Double.doubleToLongBits(knots) == Double.doubleToLongBits(((Speed) other).knots);
    }

    /** The hash of this number. */
    public int hashCode() {
        long bits = Double.doubleToLongBits(knots);
        return (int) (bits ^ (bits >>> 32));
    }

    /** The text shown for this value. */
    public String toString() {
        return Numbers.format(knots);
    }
}
