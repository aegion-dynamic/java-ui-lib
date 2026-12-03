package com.ecs.display.plot.geo;

/**
 * Length unit for labels. Internal storage and API input stay in nautical miles.
 * Display conversion is multiply/divide by the Nm scale (dimension addition/reduction).
 */
public final class DistanceUnit {

    /** One nautical mile equals this many of the unit. */
    public static final DistanceUnit NM = new DistanceUnit("Nm", 1.0);
    public static final DistanceUnit KM = new DistanceUnit("km", 1.852);
    public static final DistanceUnit M = new DistanceUnit("m", 1852.0);
    public static final DistanceUnit YD = new DistanceUnit("yd", 2025.3718285);
    public static final DistanceUnit MI = new DistanceUnit("mi", 1.150779448);

    private final String suffix;
    /** How many of this unit equal 1 Nm. */
    private final double perNm;

    private DistanceUnit(String suffix, double perNm) {
        this.suffix = suffix;
        this.perNm = perNm;
    }

    public String labelSuffix() {
        return suffix;
    }

    /** Convert an internal Nm value to this display unit. */
    public double toDisplay(double nm) {
        return nm * perNm;
    }

    /** Convert a value in this display unit back to Nm. */
    public double fromDisplay(double value) {
        return value / perNm;
    }

    /**
     * Format a Nm length for labels using this unit.
     * Example: {@code 5.0} Nm with KM → {@code "9.26 km"}.
     */
    public String format(double nm) {
        double v = toDisplay(nm);
        return round3(v) + " " + suffix;
    }

    private static String round3(double value) {
        double scaled = Math.round(value * 1000.0) / 1000.0;
        return Double.toString(scaled);
    }
}
