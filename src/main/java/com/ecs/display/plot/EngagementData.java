package com.ecs.display.plot;

/**
 * One engagement scenario on the PPI: an id, a label, an R-range, and the targets
 * this engagement draws its scenario around (R-range circle and label).
 * Targets and weapons for the picture itself live as flat bags on the scene and
 * are painted whether or not any engagement mentions them. The id is stored text;
 * nothing matches on it yet.
 */
public class EngagementData {

    private String id;
    private String label;
    private TargetData[] targets;
    private double rRangeNm;

    public EngagementData() {
        id = "";
        label = "";
        targets = new TargetData[0];
        rRangeNm = 0.0;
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

    /** Engagement RRange in nautical miles. */
    public double getRRangeNm() {
        return rRangeNm;
    }

    public void setRRangeNm(double rRangeNm) {
        this.rRangeNm = rRangeNm < 0 ? 0 : rRangeNm;
    }

    /** Deep copy of this engagement, including its nested targets. */
    public EngagementData copy() {
        EngagementData other = new EngagementData();
        other.id = id;
        other.label = label;
        other.targets = TargetData.copyAll(targets);
        other.rRangeNm = rRangeNm;
        return other;
    }
}
