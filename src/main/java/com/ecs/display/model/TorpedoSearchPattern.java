package com.ecs.display.model;

/**
 * SA Pattern on Torpedo Parameters.
 * These rows are stand-ins. Replace them with the search patterns from the other system.
 */
public enum TorpedoSearchPattern {

    AUTO("Auto"),
    SP1("SP1"),
    SP2("SP2"),
    SP3("SP3"),
    SP4("SP4"),
    SP5("SP5"),
    SP6("SP6");

    private final String label;

    private TorpedoSearchPattern(String label) {
        this.label = label;
    }

    /** The text shown for this value. */
    public String toString() {
        return label;
    }
}
