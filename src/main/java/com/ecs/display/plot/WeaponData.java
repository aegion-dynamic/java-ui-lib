package com.ecs.display.plot;

import com.ecs.display.plot.geo.LatLon;

/**
 * One weapon on the PPI: opaque id, trail points plus vision parameters.
 * Every weapon in the scene bag is painted; the id is stored text, not matched.
 */
public class WeaponData {

    private String id;
    private String label;
    private WeaponTrailPoint[] trailPoints;
    private LatLon targetBoxPosition;
    private WeaponTargetBoxState targetBoxState;
    private double visionAngleDeg;
    private double visionRangeNm;

    public WeaponData() {
        id = "";
        label = "";
        trailPoints = new WeaponTrailPoint[0];
        targetBoxPosition = null;
        targetBoxState = WeaponTargetBoxState.HORIZONTAL_GREEN_VERTICAL_GREEN;
        visionAngleDeg = 0.0;
        visionRangeNm = 0.0;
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
        other.id = id;
        other.label = label;
        other.trailPoints = copyTrail(trailPoints);
        other.targetBoxPosition = targetBoxPosition == null ? null : targetBoxPosition.copy();
        other.targetBoxState = targetBoxState;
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
