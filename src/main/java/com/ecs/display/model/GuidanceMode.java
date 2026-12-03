package com.ecs.display.model;

/** The guidance field. Their enum name is GuidanceMode. */
public enum GuidanceMode {

    BG_RIDER_OUT("Bg Rider Out"),
    CCM("CCM"),
    TCCM("TCCM"),
    SELF_GUIDED("Self Guided");

    private final String label;

    private GuidanceMode(String label) {
        this.label = label;
    }

    /** The text shown for this value. */
    public String toString() {
        return label;
    }
}
