package com.ecs.display.model;

/** Acoustic Mode on Torpedo Parameters. Active or Wake. */
public enum AcousticMode {

    ACTIVE("Active"),
    WAKE("Wake");

    private final String label;

    private AcousticMode(String label) {
        this.label = label;
    }

    /** The text shown for this value. */
    public String toString() {
        return label;
    }
}
