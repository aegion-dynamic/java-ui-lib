package com.ecs.display.plot;

import com.ecs.display.plot.geo.LatLon;

/**
 * One weapon on the PPI: trail points plus ASH and vision parameters.
 */
public class WeaponData {

    private static final double DEFAULT_ASH_CRITICAL_M = 300.0;
    private static final double DEFAULT_ASH_NOMINAL_M = 100.0;
    private static final double DEFAULT_ASH_CRITICAL_BEARING_DEG = 0.0;
    private static final double DEFAULT_ASH_NOMINAL_BEARING_DEG = 0.0;
    private static final double DEFAULT_ASH_CRITICAL_CHORD_WIDTH_NM = 0.0;
    private static final double DEFAULT_ASH_NOMINAL_CHORD_WIDTH_NM = 0.0;
    private static final double DEFAULT_VISION_ANGLE_DEG = 55.0;
    private static final double DEFAULT_VISION_RANGE_M = 10.0;

    private LatLon[] trailPoints;
    private double ashCriticalDistanceM;
    private double ashNominalDistanceM;
    private double ashCriticalBearingDeg;
    private double ashNominalBearingDeg;
    private double ashCriticalChordWidthNm;
    private double ashNominalChordWidthNm;
    private double visionAngleDeg;
    private double visionRangeM;

    public WeaponData() {
        trailPoints = new LatLon[0];
        ashCriticalDistanceM = DEFAULT_ASH_CRITICAL_M;
        ashNominalDistanceM = DEFAULT_ASH_NOMINAL_M;
        ashCriticalBearingDeg = DEFAULT_ASH_CRITICAL_BEARING_DEG;
        ashNominalBearingDeg = DEFAULT_ASH_NOMINAL_BEARING_DEG;
        ashCriticalChordWidthNm = DEFAULT_ASH_CRITICAL_CHORD_WIDTH_NM;
        ashNominalChordWidthNm = DEFAULT_ASH_NOMINAL_CHORD_WIDTH_NM;
        visionAngleDeg = DEFAULT_VISION_ANGLE_DEG;
        visionRangeM = DEFAULT_VISION_RANGE_M;
    }

    /** Trail geographic points, oldest first; never null. */
    public LatLon[] getTrailPoints() {
        return trailPoints;
    }

    public void setTrailPoints(LatLon[] trailPoints) {
        if (trailPoints == null) {
            this.trailPoints = new LatLon[0];
        } else {
            this.trailPoints = trailPoints;
        }
    }

    /** ASH critical distance in metres. */
    public double getAshCriticalDistanceM() {
        return ashCriticalDistanceM;
    }

    public void setAshCriticalDistanceM(double ashCriticalDistanceM) {
        this.ashCriticalDistanceM = ashCriticalDistanceM < 0 ? 0 : ashCriticalDistanceM;
    }

    /** ASH nominal distance in metres. */
    public double getAshNominalDistanceM() {
        return ashNominalDistanceM;
    }

    public void setAshNominalDistanceM(double ashNominalDistanceM) {
        this.ashNominalDistanceM = ashNominalDistanceM < 0 ? 0 : ashNominalDistanceM;
    }

    /** ASH critical bearing in degrees true. */
    public double getAshCriticalBearingDeg() {
        return ashCriticalBearingDeg;
    }

    public void setAshCriticalBearingDeg(double ashCriticalBearingDeg) {
        this.ashCriticalBearingDeg = normalizeDeg(ashCriticalBearingDeg);
    }

    /** ASH nominal bearing in degrees true. */
    public double getAshNominalBearingDeg() {
        return ashNominalBearingDeg;
    }

    public void setAshNominalBearingDeg(double ashNominalBearingDeg) {
        this.ashNominalBearingDeg = normalizeDeg(ashNominalBearingDeg);
    }

    /** ASH critical chord width in nautical miles. */
    public double getAshCriticalChordWidthNm() {
        return ashCriticalChordWidthNm;
    }

    public void setAshCriticalChordWidthNm(double ashCriticalChordWidthNm) {
        this.ashCriticalChordWidthNm = ashCriticalChordWidthNm < 0 ? 0 : ashCriticalChordWidthNm;
    }

    /** ASH nominal chord width in nautical miles. */
    public double getAshNominalChordWidthNm() {
        return ashNominalChordWidthNm;
    }

    public void setAshNominalChordWidthNm(double ashNominalChordWidthNm) {
        this.ashNominalChordWidthNm = ashNominalChordWidthNm < 0 ? 0 : ashNominalChordWidthNm;
    }

    /** Vision angle in degrees. */
    public double getVisionAngleDeg() {
        return visionAngleDeg;
    }

    public void setVisionAngleDeg(double visionAngleDeg) {
        this.visionAngleDeg = normalizeDeg(visionAngleDeg);
    }

    /** Vision range in metres. */
    public double getVisionRangeM() {
        return visionRangeM;
    }

    public void setVisionRangeM(double visionRangeM) {
        this.visionRangeM = visionRangeM < 0 ? 0 : visionRangeM;
    }

    /** Deep copy of this weapon, including each trail point. */
    public WeaponData copy() {
        WeaponData other = new WeaponData();
        other.trailPoints = copyTrail(trailPoints);
        other.ashCriticalDistanceM = ashCriticalDistanceM;
        other.ashNominalDistanceM = ashNominalDistanceM;
        other.ashCriticalBearingDeg = ashCriticalBearingDeg;
        other.ashNominalBearingDeg = ashNominalBearingDeg;
        other.ashCriticalChordWidthNm = ashCriticalChordWidthNm;
        other.ashNominalChordWidthNm = ashNominalChordWidthNm;
        other.visionAngleDeg = visionAngleDeg;
        other.visionRangeM = visionRangeM;
        return other;
    }

    private static double normalizeDeg(double degrees) {
        double a = degrees % 360.0;
        if (a < 0) {
            a += 360.0;
        }
        return a;
    }

    static LatLon[] copyTrail(LatLon[] src) {
        if (src == null) {
            return new LatLon[0];
        }
        LatLon[] out = new LatLon[src.length];
        for (int i = 0; i < src.length; i++) {
            out[i] = src[i] == null ? null : src[i].copy();
        }
        return out;
    }
}
