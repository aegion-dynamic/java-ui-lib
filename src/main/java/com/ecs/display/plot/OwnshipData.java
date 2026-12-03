package com.ecs.display.plot;

import com.ecs.display.plot.geo.LatLon;

/**
 * Ownship snapshot for the PPI: position, course, speed, and safety radius.
 */
public class OwnshipData {

    private static final double DEFAULT_LAT_DEG = 15.0;
    private static final double DEFAULT_LON_DEG = 70.0;
    private static final double DEFAULT_COURSE_DEG = 0.0;
    private static final double DEFAULT_SPEED_KNOTS = 12.0;
    private static final double DEFAULT_SAFETY_NM = 2.0;

    private String label;
    private LatLon position;
    private double courseDeg;
    private double speedKnots;
    private double safetyNm;

    public OwnshipData() {
        label = "";
        position = new LatLon(DEFAULT_LAT_DEG, DEFAULT_LON_DEG);
        courseDeg = DEFAULT_COURSE_DEG;
        speedKnots = DEFAULT_SPEED_KNOTS;
        safetyNm = DEFAULT_SAFETY_NM;
    }

    /** Display label; never null. */
    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label == null ? "" : label;
    }

    /** Geographic position; never null after set. */
    public LatLon getPosition() {
        return position;
    }

    public void setPosition(LatLon position) {
        this.position = position == null ? new LatLon(0, 0) : position;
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

    /** Safety radius in nautical miles. */
    public double getSafetyNm() {
        return safetyNm;
    }

    public void setSafetyNm(double safetyNm) {
        this.safetyNm = safetyNm < 0 ? 0 : safetyNm;
    }

    /** Deep copy of this ownship. */
    public OwnshipData copy() {
        OwnshipData other = new OwnshipData();
        other.label = label;
        other.position = position == null ? null : position.copy();
        other.courseDeg = courseDeg;
        other.speedKnots = speedKnots;
        other.safetyNm = safetyNm;
        return other;
    }
}
