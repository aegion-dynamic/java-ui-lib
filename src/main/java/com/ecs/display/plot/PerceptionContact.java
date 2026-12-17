package com.ecs.display.plot;

/**
 * One row on the Torpedo Perception list (left of the plot).
 * Bearing and range are plain numbers; the panel formats the {@code B.… R.…} text.
 * {@link #id} is an opaque label you choose (track id, index, etc.); may be empty.
 */
public final class PerceptionContact {

    private final String id;
    private final double bearing;
    private final double range;

    /**
     * @param id opaque id shown as the row number/label when non-empty; may be null
     * @param bearing typically degrees (shown after {@code B.})
     * @param range typically nm or km in your units (shown after {@code R})
     */
    public PerceptionContact(String id, double bearing, double range) {
        this.id = id == null ? "" : id;
        this.bearing = bearing;
        this.range = range;
    }

    public PerceptionContact(double bearing, double range) {
        this("", bearing, range);
    }

    /** Opaque id, or empty. */
    public String getId() {
        return id;
    }

    /** Bearing value for the list text. */
    public double getBearing() {
        return bearing;
    }

    /** Range value for the list text. */
    public double getRange() {
        return range;
    }
}
