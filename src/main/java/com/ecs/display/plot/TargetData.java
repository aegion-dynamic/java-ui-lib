package com.ecs.display.plot;

import com.ecs.display.plot.geo.LatLon;

/**
 * One target contact on the PPI: opaque id, geographic position, course and speed.
 * Every target in the scene bag is painted; the id is stored text, not matched.
 * An engagement nests a copy of a target for its R-range circle and label.
 */
public class TargetData {

    private String id;
    private String label;
    private LatLon position;
    private double courseDeg;
    private double speedKnots;

    public TargetData() {
        id = "";
        label = "";
        position = null;
        courseDeg = 0.0;
        speedKnots = 0.0;
    }

    /** Opaque publisher id; never null (empty when unset). */
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id == null ? "" : id;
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

    /** Deep copy of an array; null array becomes empty, null entries stay null. */
    static TargetData[] copyAll(TargetData[] src) {
        if (src == null) {
            return new TargetData[0];
        }
        TargetData[] out = new TargetData[src.length];
        for (int i = 0; i < src.length; i++) {
            out[i] = src[i] == null ? null : src[i].copy();
        }
        return out;
    }

    /** Deep copy of this target. */
    public TargetData copy() {
        TargetData other = new TargetData();
        other.id = id;
        other.label = label;
        other.position = position == null ? null : position.copy();
        other.courseDeg = courseDeg;
        other.speedKnots = speedKnots;
        return other;
    }
}
