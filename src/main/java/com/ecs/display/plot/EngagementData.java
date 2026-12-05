package com.ecs.display.plot;

/**
 * One engagement snapshot for the PPI: an id, targets, weapons, and RRange.
 * Targets and weapons are parallel arrays; no required link between them.
 */
public class EngagementData {

    private static final double DEFAULT_R_RANGE_NM = 5.0;

    private String id;
    private String label;
    private TargetData[] targets;
    private WeaponData[] weapons;
    private double rRangeNm;

    public EngagementData() {
        id = "";
        label = "";
        targets = new TargetData[0];
        weapons = new WeaponData[0];
        rRangeNm = DEFAULT_R_RANGE_NM;
    }

    /** Engagement id (ENGM-style text). */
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

    /** Targets for this engagement; never null. */
    public TargetData[] getTargets() {
        return targets;
    }

    public void setTargets(TargetData[] targets) {
        this.targets = targets == null ? new TargetData[0] : targets;
    }

    /** Append one target. A null target is skipped. */
    public void addTarget(TargetData target) {
        if (target == null) {
            return;
        }
        TargetData[] next = new TargetData[targets.length + 1];
        System.arraycopy(targets, 0, next, 0, targets.length);
        next[targets.length] = target;
        targets = next;
    }

    /** Weapons for this engagement; never null. */
    public WeaponData[] getWeapons() {
        return weapons;
    }

    public void setWeapons(WeaponData[] weapons) {
        this.weapons = weapons == null ? new WeaponData[0] : weapons;
    }

    /** Append one weapon. A null weapon is skipped. */
    public void addWeapon(WeaponData weapon) {
        if (weapon == null) {
            return;
        }
        WeaponData[] next = new WeaponData[weapons.length + 1];
        System.arraycopy(weapons, 0, next, 0, weapons.length);
        next[weapons.length] = weapon;
        weapons = next;
    }

    /** Engagement RRange in nautical miles. */
    public double getRRangeNm() {
        return rRangeNm;
    }

    public void setRRangeNm(double rRangeNm) {
        this.rRangeNm = rRangeNm < 0 ? 0 : rRangeNm;
    }

    /** Deep copy of this engagement, including targets and weapons. */
    public EngagementData copy() {
        EngagementData other = new EngagementData();
        other.id = id;
        other.label = label;
        other.targets = copyTargets(targets);
        other.weapons = copyWeapons(weapons);
        other.rRangeNm = rRangeNm;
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

    static WeaponData[] copyWeapons(WeaponData[] src) {
        if (src == null) {
            return new WeaponData[0];
        }
        WeaponData[] out = new WeaponData[src.length];
        for (int i = 0; i < src.length; i++) {
            out[i] = src[i] == null ? null : src[i].copy();
        }
        return out;
    }
}
