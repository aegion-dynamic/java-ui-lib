package com.ecs.display.plot;

/**
 * One engagement snapshot for the PPI: an id, targets, and torpedoes.
 * Targets and torpedoes are parallel arrays; no required link between them.
 */
public class EngagementData {

    private String id;
    private TargetData[] targets;
    private TorpedoData[] torpedos;

    public EngagementData() {
        id = "";
        targets = new TargetData[0];
        torpedos = new TorpedoData[0];
    }

    /** Engagement id (ENGM-style text). */
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id == null ? "" : id;
    }

    /** Targets for this engagement; never null. */
    public TargetData[] getTargets() {
        return targets;
    }

    public void setTargets(TargetData[] targets) {
        this.targets = targets == null ? new TargetData[0] : targets;
    }

    /** Torpedoes for this engagement; never null. */
    public TorpedoData[] getTorpedos() {
        return torpedos;
    }

    public void setTorpedos(TorpedoData[] torpedos) {
        this.torpedos = torpedos == null ? new TorpedoData[0] : torpedos;
    }

    /** Deep copy of this engagement, including targets and torpedoes. */
    public EngagementData copy() {
        EngagementData other = new EngagementData();
        other.id = id;
        other.targets = copyTargets(targets);
        other.torpedos = copyTorpedos(torpedos);
        return other;
    }

    static TargetData[] copyTargets(TargetData[] src) {
        if (src == null) {
            return new TargetData[0];
        }
        TargetData[] out = new TargetData[src.length];
        for (int i = 0; i < src.length; i++) {
            out[i] = src[i] == null ? null : src[i].copy();
        }
        return out;
    }

    static TorpedoData[] copyTorpedos(TorpedoData[] src) {
        if (src == null) {
            return new TorpedoData[0];
        }
        TorpedoData[] out = new TorpedoData[src.length];
        for (int i = 0; i < src.length; i++) {
            out[i] = src[i] == null ? null : src[i].copy();
        }
        return out;
    }
}
