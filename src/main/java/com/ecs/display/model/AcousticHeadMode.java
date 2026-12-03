package com.ecs.display.model;

/** Acoustic Head Mode. Their enum name is AcousticHeadMode. */
public enum AcousticHeadMode {

    PASSIVE("Passive"),
    SIMULTANEOUS("Simultaneous"),
    WAKE("Wake");

    private final String label;

    private AcousticHeadMode(String label) {
        this.label = label;
    }

    /** The text shown for this value. */
    public String toString() {
        return label;
    }
}
