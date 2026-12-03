package com.ecs.display.plot;

import com.ecs.display.plot.geo.LatLon;

/**
 * One sample on a weapon trail: geographic position plus bearing at that sample.
 */
public class WeaponTrailPoint {

    private LatLon position;
    private double bearingDeg;

    public WeaponTrailPoint() {
        position = null;
        bearingDeg = 0.0;
    }

    public WeaponTrailPoint(LatLon position, double bearingDeg) {
        this.position = position;
        setBearingDeg(bearingDeg);
    }

    /** Geographic position; null when unset. */
    public LatLon getPosition() {
        return position;
    }

    public void setPosition(LatLon position) {
        this.position = position;
    }

    /** Bearing in degrees true at this sample (0 = north, clockwise). */
    public double getBearingDeg() {
        return bearingDeg;
    }

    public void setBearingDeg(double bearingDeg) {
        double a = bearingDeg % 360.0;
        if (a < 0) {
            a += 360.0;
        }
        this.bearingDeg = a;
    }

    /** Deep copy of this trail sample. */
    public WeaponTrailPoint copy() {
        WeaponTrailPoint other = new WeaponTrailPoint();
        other.position = position == null ? null : position.copy();
        other.bearingDeg = bearingDeg;
        return other;
    }
}
