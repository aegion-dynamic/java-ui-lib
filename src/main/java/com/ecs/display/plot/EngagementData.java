package com.ecs.display.plot;

import com.ecs.display.plot.geo.LatLon;

/**
 * One engagement scenario on the PPI: an id, a label, an R-range, ASH chords,
 * an engagement trail, and the targets this engagement draws its scenario around
 * (R-range circle and label). Targets and weapons for the picture itself live as
 * flat bags on the scene and are painted whether or not any engagement mentions
 * them. The id is stored text; nothing matches on it yet.
 */
public class EngagementData {

    private String id;
    private String label;
    private TargetData[] targets;
    private LatLon[] engagementTrail;
    private double rRangeNm;
    private double ashCriticalDistanceM;
    private double ashNominalDistanceM;
    private double ashCriticalBearingDeg;
    private double ashNominalBearingDeg;
    private double ashCriticalChordWidthNm;
    private double ashNominalChordWidthNm;

    public EngagementData() {
        id = "";
        label = "";
        targets = new TargetData[0];
        engagementTrail = new LatLon[0];
        rRangeNm = 0.0;
        ashCriticalDistanceM = 0.0;
        ashNominalDistanceM = 0.0;
        ashCriticalBearingDeg = 0.0;
        ashNominalBearingDeg = 0.0;
        ashCriticalChordWidthNm = 0.0;
        ashNominalChordWidthNm = 0.0;
    }

    /** Engagement id (opaque publisher text, stored only). */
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

    /**
     * Targets this engagement circles and labels (deep copies); never null.
     * Null entries are kept and skipped by the layers.
     */
    public TargetData[] getTargets() {
        return TargetData.copyAll(targets);
    }

    public void setTargets(TargetData[] targets) {
        this.targets = TargetData.copyAll(targets);
    }

    /**
     * Lat/lon path points for the engagement trail (deep copies); never null.
     * Null entries are kept and skipped by the layer. Ownship is prepended at draw time.
     */
    public LatLon[] getEngagementTrail() {
        return copyTrail(engagementTrail);
    }

    public void setEngagementTrail(LatLon[] engagementTrail) {
        this.engagementTrail = copyTrail(engagementTrail);
    }

    /** Engagement RRange in nautical miles. */
    public double getRRangeNm() {
        return rRangeNm;
    }

    public void setRRangeNm(double rRangeNm) {
        this.rRangeNm = rRangeNm < 0 ? 0 : rRangeNm;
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

    /** Deep copy of this engagement, including nested targets, trail, and ASH. */
    public EngagementData copy() {
        EngagementData other = new EngagementData();
        other.id = id;
        other.label = label;
        other.targets = TargetData.copyAll(targets);
        other.engagementTrail = copyTrail(engagementTrail);
        other.rRangeNm = rRangeNm;
        other.ashCriticalDistanceM = ashCriticalDistanceM;
        other.ashNominalDistanceM = ashNominalDistanceM;
        other.ashCriticalBearingDeg = ashCriticalBearingDeg;
        other.ashNominalBearingDeg = ashNominalBearingDeg;
        other.ashCriticalChordWidthNm = ashCriticalChordWidthNm;
        other.ashNominalChordWidthNm = ashNominalChordWidthNm;
        return other;
    }

    private static double normalizeDeg(double degrees) {
        double a = degrees % 360.0;
        if (a < 0) {
            a += 360.0;
        }
        return a;
    }

    /** Deep copy of a lat/lon trail; null array becomes empty, null entries stay null. */
    private static LatLon[] copyTrail(LatLon[] src) {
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
