package com.ecs.display.model;

/** A depth in metres. Ordered Depth uses this. */
public final class Depth {

    private final double meters;

    public Depth(double meters) {
        this.meters = meters;
    }

    /** Returns the meters. */
    public double getMeters() {
        return meters;
    }

    /** Blank text is no depth. Anything that is not a number is no depth. */
    public static Depth parse(String text) {
        if (Numbers.blank(text)) {
            return null;
        }
        try {
            return new Depth(Double.parseDouble(text.trim()));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /** The text shown for this value. */
    public String toString() {
        return Numbers.format(meters);
    }
}
