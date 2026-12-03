package com.ecs.display.plot.geo;

/**
 * Range/bearing ↔ Cartesian about view centre.
 * +X east, +Y north; bearing 0 = north, clockwise.
 */
public final class PolarMath {

    private PolarMath() {
    }

    /** Range/bearing (Nm, deg true) to Cartesian Nm. */
    public static Cartesian toCartesian(RangeBearing rb) {
        if (rb == null) {
            return new Cartesian(0, 0);
        }
        return toCartesian(rb.getRangeNm(), rb.getBearingDeg());
    }

    public static Cartesian toCartesian(double rangeNm, double bearingDeg) {
        double rad = Math.toRadians(bearingDeg);
        double x = rangeNm * Math.sin(rad);
        double y = rangeNm * Math.cos(rad);
        return new Cartesian(x, y);
    }

    /** Cartesian Nm to range/bearing (deg true). */
    public static RangeBearing toRangeBearing(Cartesian local) {
        if (local == null) {
            return new RangeBearing(0, 0);
        }
        return toRangeBearing(local.getXNm(), local.getYNm());
    }

    public static RangeBearing toRangeBearing(double xNm, double yNm) {
        double range = Math.sqrt(xNm * xNm + yNm * yNm);
        double bearing = Math.toDegrees(Math.atan2(xNm, yNm));
        if (bearing < 0) {
            bearing += 360.0;
        }
        return new RangeBearing(range, bearing);
    }
}
