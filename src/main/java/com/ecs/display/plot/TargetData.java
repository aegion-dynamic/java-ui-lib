package com.ecs.display.plot;

import com.ecs.display.plot.geo.LatLon;

/**
 * One target contact on the PPI: geographic position plus course and speed.
 */
public class TargetData {

    private String label;
    private LatLon position;
    private double courseDeg;
    private double speedKnots;

    public TargetData() {
        label = "";
        position = null;
        courseDeg = 0.0;
        speedKnots = 0.0;
    }

    /** Display label; never null. */
    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label == null ? "" : label;
    }

    /** Geographic position; null when unset. */
    public LatLon getPosition() {
        return position;
    }

    public void setPosition(LatLon position) {
        this.position = position;
    }

    /** Course in degrees true (0 = north, clockwise). */
    public double getCourseDeg() {
        return courseDeg;
    }

    public void setCourseDeg(double courseDeg) {
        double c = courseDeg % 360.0;
        if (c < 0) {
            c += 360.0;
        }
        this.courseDeg = c;
    }

    /** Speed in knots. */
    public double getSpeedKnots() {
        return speedKnots;
    }

    public void setSpeedKnots(double speedKnots) {
        this.speedKnots = speedKnots < 0 ? 0 : speedKnots;
    }

    /** Deep copy of this target. */
    public TargetData copy() {
        TargetData other = new TargetData();
        other.label = label;
        other.position = position == null ? null : position.copy();
        other.courseDeg = courseDeg;
        other.speedKnots = speedKnots;
        return other;
    }
}
