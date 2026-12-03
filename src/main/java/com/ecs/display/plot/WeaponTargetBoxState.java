package com.ecs.display.plot;

/**
 * Four requirement cases for the weapon target-box cross:
 * horizontal and vertical arms are independently green or red.
 */
public enum WeaponTargetBoxState {

    HORIZONTAL_GREEN_VERTICAL_GREEN,
    HORIZONTAL_GREEN_VERTICAL_RED,
    HORIZONTAL_RED_VERTICAL_GREEN,
    HORIZONTAL_RED_VERTICAL_RED;

    /** Whether the horizontal arm is green. */
    public boolean isHorizontalGreen() {
        return this == HORIZONTAL_GREEN_VERTICAL_GREEN
                || this == HORIZONTAL_GREEN_VERTICAL_RED;
    }

    /** Whether the vertical arm is green. */
    public boolean isVerticalGreen() {
        return this == HORIZONTAL_GREEN_VERTICAL_GREEN
                || this == HORIZONTAL_RED_VERTICAL_GREEN;
    }
}
