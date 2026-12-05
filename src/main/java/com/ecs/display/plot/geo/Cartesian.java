package com.ecs.display.plot.geo;

/**
 * Local Cartesian offset from view centre in nautical miles.
 * +X east, +Y north.
 */
public class Cartesian {

    private final double xNm;
    private final double yNm;

    public Cartesian(double xNm, double yNm) {
        this.xNm = xNm;
        this.yNm = yNm;
    }

    public double getXNm() {
        return xNm;
    }

    public double getYNm() {
        return yNm;
    }

    public Cartesian copy() {
        return new Cartesian(xNm, yNm);
    }
}
