package com.ecs.display.plot.geo;

/**
 * Geographic position in decimal degrees.
 */
public class LatLon {

    private final double latDeg;
    private final double lonDeg;

    public LatLon(double latDeg, double lonDeg) {
        this.latDeg = latDeg;
        this.lonDeg = lonDeg;
    }

    public double getLatDeg() {
        return latDeg;
    }

    public double getLonDeg() {
        return lonDeg;
    }

    public LatLon copy() {
        return new LatLon(latDeg, lonDeg);
    }
}
