package com.ecs.display.plot;

/**
 * One engagement snapshot for the PPI: an id, soft-linked target/weapon ids, and RRange.
 * Targets and weapons live as flat bags on the scene; membership is by opaque id only.
 */
public class EngagementData {

    private String id;
    private String label;
    private String[] targetIds;
    private String[] weaponIds;
    private double rRangeNm;

    public EngagementData() {
        id = "";
        label = "";
        targetIds = new String[0];
        weaponIds = new String[0];
        rRangeNm = 0.0;
    }

    /** Engagement id (opaque publisher text). */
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

    /** Soft-linked target ids for this engagement; never null. */
    public String[] getTargetIds() {
        return copyIds(targetIds);
    }

    public void setTargetIds(String[] targetIds) {
        this.targetIds = copyIds(targetIds);
    }

    /** Soft-linked weapon ids for this engagement; never null. */
    public String[] getWeaponIds() {
        return copyIds(weaponIds);
    }

    public void setWeaponIds(String[] weaponIds) {
        this.weaponIds = copyIds(weaponIds);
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

    /** Deep copy of this engagement, including soft-link id arrays. */
    public EngagementData copy() {
        EngagementData other = new EngagementData();
        other.id = id;
        other.label = label;
        other.targetIds = copyIds(targetIds);
        other.weaponIds = copyIds(weaponIds);
        other.rRangeNm = rRangeNm;
        return other;
    }

    static String[] copyIds(String[] src) {
        if (src == null) {
            return new String[0];
        }
        String[] out = new String[src.length];
        for (int i = 0; i < src.length; i++) {
            out[i] = src[i] == null ? "" : src[i];
        }
        return out;
    }
}
