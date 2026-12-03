package com.ecs.display.plot.geo;

/**
 * Polar offset from view centre.
 * Range is always nautical miles. Bearing is degrees true (0 = north, clockwise).
 */
public class RangeBearing {

    private final double rangeNm;
    private final double bearingDeg;

    public RangeBearing(double rangeNm, double bearingDeg) {
        this.rangeNm = rangeNm;
        this.bearingDeg = bearingDeg;
    }

    public double getRangeNm() {
        return rangeNm;
    }

    public double getBearingDeg() {
        return bearingDeg;
    }

    public RangeBearing copy() {
        return new RangeBearing(rangeNm, bearingDeg);
    }
}
