package com.ecs.display.plot;

import com.ecs.display.plot.geo.LatLon;

/**
 * One weapon on the PPI: trail points plus ASH and vision parameters.
 */
public class WeaponData {

    /** Nominal ASH offset: 4 Nm (stored as metres). */
    public static final double DEFAULT_ASH_NOMINAL_M = 4.0 * 1852.0;
    /** Critical ASH offset: 3 Nm (stored as metres). */
    public static final double DEFAULT_ASH_CRITICAL_M = 3.0 * 1852.0;
    /** Shared relative ASH bearing (weapon bearing + this); critical and nominal use the same value. */
    public static final double DEFAULT_ASH_BEARING_DEG = 0.0;
    public static final double DEFAULT_ASH_CRITICAL_BEARING_DEG = DEFAULT_ASH_BEARING_DEG;
    public static final double DEFAULT_ASH_NOMINAL_BEARING_DEG = DEFAULT_ASH_BEARING_DEG;
    /** Both ASH chords use the same perpendicular length. */
    public static final double DEFAULT_ASH_CHORD_WIDTH_NM = 48.0;
    public static final double DEFAULT_ASH_CRITICAL_CHORD_WIDTH_NM = DEFAULT_ASH_CHORD_WIDTH_NM;
    public static final double DEFAULT_ASH_NOMINAL_CHORD_WIDTH_NM = DEFAULT_ASH_CHORD_WIDTH_NM;
    public static final double DEFAULT_VISION_ANGLE_DEG = 55.0;
    /** Vision range default in nautical miles (producer seed only). */
    public static final double DEFAULT_VISION_RANGE_NM = 10.0;

    private String label;
    private WeaponTrailPoint[] trailPoints;
    private LatLon targetBoxPosition;
    private WeaponTargetBoxState targetBoxState;
    private double ashCriticalDistanceM;
    private double ashNominalDistanceM;
    private double ashCriticalBearingDeg;
    private double ashNominalBearingDeg;
    private double ashCriticalChordWidthNm;
    private double ashNominalChordWidthNm;
    private double visionAngleDeg;
    private double visionRangeNm;

    public WeaponData() {
        label = "";
        trailPoints = new WeaponTrailPoint[0];
        targetBoxPosition = null;
        targetBoxState = WeaponTargetBoxState.HORIZONTAL_GREEN_VERTICAL_GREEN;
        ashCriticalDistanceM = DEFAULT_ASH_CRITICAL_M;
        ashNominalDistanceM = DEFAULT_ASH_NOMINAL_M;
        ashCriticalBearingDeg = DEFAULT_ASH_CRITICAL_BEARING_DEG;
        ashNominalBearingDeg = DEFAULT_ASH_NOMINAL_BEARING_DEG;
        ashCriticalChordWidthNm = DEFAULT_ASH_CRITICAL_CHORD_WIDTH_NM;
        ashNominalChordWidthNm = DEFAULT_ASH_NOMINAL_CHORD_WIDTH_NM;
        visionAngleDeg = DEFAULT_VISION_ANGLE_DEG;
        visionRangeNm = DEFAULT_VISION_RANGE_NM;
    }

    /** Display label; never null. */
    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label == null ? "" : label;
    }

    /** Trail samples oldest first; never null. */
    public WeaponTrailPoint[] getTrailPoints() {
        return trailPoints;
    }

    public void setTrailPoints(WeaponTrailPoint[] trailPoints) {
        this.trailPoints = copyTrail(trailPoints);
    }

    /** Weapon target-box geographic position; null when unset. */
    public LatLon getTargetBoxPosition() {
        return targetBoxPosition;
    }

    public void setTargetBoxPosition(LatLon targetBoxPosition) {
        this.targetBoxPosition = targetBoxPosition == null ? null : targetBoxPosition.copy();
    }

    /** Horizontal/vertical arm colors for the target box. */
    public WeaponTargetBoxState getTargetBoxState() {
        return targetBoxState;
    }

    public void setTargetBoxState(WeaponTargetBoxState targetBoxState) {
        this.targetBoxState = targetBoxState == null
                ? WeaponTargetBoxState.HORIZONTAL_GREEN_VERTICAL_GREEN
                : targetBoxState;
    }

    /** Positions only, oldest first; empty when no trail. */
    public LatLon[] getTrailPositions() {
        if (trailPoints == null || trailPoints.length == 0) {
            return new LatLon[0];
        }
        LatLon[] out = new LatLon[trailPoints.length];
        for (int i = 0; i < trailPoints.length; i++) {
            if (trailPoints[i] == null || trailPoints[i].getPosition() == null) {
                out[i] = null;
            } else {
                out[i] = trailPoints[i].getPosition().copy();
            }
        }
        return out;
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
        // Critical and nominal always share one bearing.
        setAshBearingDeg(ashCriticalBearingDeg);
    }

    /** ASH nominal bearing in degrees true. */
    public double getAshNominalBearingDeg() {
        return ashNominalBearingDeg;
    }

    public void setAshNominalBearingDeg(double ashNominalBearingDeg) {
        // Critical and nominal always share one bearing.
        setAshBearingDeg(ashNominalBearingDeg);
    }

    /** Sets both ASH critical and nominal bearings to the same relative value. */
    public void setAshBearingDeg(double ashBearingDeg) {
        double normalized = normalizeDeg(ashBearingDeg);
        this.ashCriticalBearingDeg = normalized;
        this.ashNominalBearingDeg = normalized;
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

    /** Vision range in nautical miles (fixed PPI cone radius). */
    public double getVisionRangeNm() {
        return visionRangeNm;
    }

    public void setVisionRangeNm(double visionRangeNm) {
        this.visionRangeNm = visionRangeNm < 0 ? 0 : visionRangeNm;
    }

    /** Deep copy of this weapon, including each trail point. */
    public WeaponData copy() {
        WeaponData other = new WeaponData();
        other.label = label;
        other.trailPoints = copyTrail(trailPoints);
        other.targetBoxPosition = targetBoxPosition == null ? null : targetBoxPosition.copy();
        other.targetBoxState = targetBoxState;
        other.ashCriticalDistanceM = ashCriticalDistanceM;
        other.ashNominalDistanceM = ashNominalDistanceM;
        other.ashCriticalBearingDeg = ashCriticalBearingDeg;
        other.ashNominalBearingDeg = ashNominalBearingDeg;
        other.ashCriticalChordWidthNm = ashCriticalChordWidthNm;
        other.ashNominalChordWidthNm = ashNominalChordWidthNm;
        other.visionAngleDeg = visionAngleDeg;
        other.visionRangeNm = visionRangeNm;
        return other;
    }

    private static double normalizeDeg(double degrees) {
        double a = degrees % 360.0;
        if (a < 0) {
            a += 360.0;
        }
        return a;
    }

    static WeaponTrailPoint[] copyTrail(WeaponTrailPoint[] src) {
        if (src == null) {
            return new WeaponTrailPoint[0];
        }
        WeaponTrailPoint[] out = new WeaponTrailPoint[src.length];
        for (int i = 0; i < src.length; i++) {
            out[i] = src[i] == null ? null : src[i].copy();
        }
        return out;
    }

    /** Wrap lat/lon positions as trail points with bearing 0. */
    static WeaponTrailPoint[] fromPositions(LatLon[] positions) {
        if (positions == null) {
            return new WeaponTrailPoint[0];
        }
        WeaponTrailPoint[] out = new WeaponTrailPoint[positions.length];
        for (int i = 0; i < positions.length; i++) {
            out[i] = new WeaponTrailPoint(positions[i] == null ? null : positions[i].copy(), 0.0);
        }
        return out;
    }
}
