package com.ecs.display.plot;

/**
 * Error printing for invalid PPI snapshot / paint inputs.
 * Use for bad radii, angles, and other values that should have been set by the producer.
 * Do not use for absent optional data (null trail, empty engagements).
 */
final class PlotErrors {

    private PlotErrors() {
    }

    /** Print an invalid-input skip to {@link System#err}. */
    static void invalid(String where, String detail) {
        System.err.println("[plot] " + where + ": " + detail);
    }

    /** Print a skip because a value the paint requires was null. */
    static void requiredNull(String where, String name) {
        System.err.println("[plot] " + where + ": required " + name + " is null");
    }
}
