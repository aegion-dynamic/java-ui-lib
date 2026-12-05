package com.ecs.display.plot.log;

import com.ecs.display.plot.EngagementData;
import com.ecs.display.plot.GraphicsSceneState;
import com.ecs.display.plot.OwnshipData;
import com.ecs.display.plot.TargetData;
import com.ecs.display.plot.WeaponData;
import com.ecs.display.plot.WeaponTrailPoint;
import com.ecs.display.plot.geo.LatLon;

/**
 * Formats PPI snapshot fields into compact strings for {@link PlotLog}.
 * Call from layers, producers, or any other site that needs the same dump.
 */
public final class PlotFields {

    private PlotFields() {
    }

    /** {@code name=value} pair; null values become the text {@code null}. */
    public static String pair(String name, Object value) {
        return name + "=" + (value == null ? "null" : String.valueOf(value));
    }

    /** Join already-formatted fragments with spaces; null/empty fragments are skipped. */
    public static String join(String[] parts) {
        if (parts == null || parts.length == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (parts[i] == null || parts[i].length() == 0) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(parts[i]);
        }
        return sb.toString();
    }

    /** Geographic point, or {@code null}. */
    public static String latLon(LatLon position) {
        if (position == null) {
            return "null";
        }
        return "latDeg=" + position.getLatDeg() + ",lonDeg=" + position.getLonDeg();
    }

    /** Ownship fields. */
    public static String ownship(OwnshipData ownship) {
        if (ownship == null) {
            return "ownship=null";
        }
        return join(new String[] {
                pair("label", quote(ownship.getLabel())),
                "position={" + latLon(ownship.getPosition()) + "}",
                pair("courseDeg", Double.valueOf(ownship.getCourseDeg())),
                pair("speedKnots", Double.valueOf(ownship.getSpeedKnots())),
                pair("safetyNm", Double.valueOf(ownship.getSafetyNm()))
        });
    }

    /** Target contact fields. */
    public static String target(TargetData target) {
        if (target == null) {
            return "target=null";
        }
        return join(new String[] {
                pair("id", quote(target.getId())),
                pair("label", quote(target.getLabel())),
                "position={" + latLon(target.getPosition()) + "}",
                pair("courseDeg", Double.valueOf(target.getCourseDeg())),
                pair("speedKnots", Double.valueOf(target.getSpeedKnots()))
        });
    }

    /** One trail sample. */
    public static String trailPoint(WeaponTrailPoint point) {
        if (point == null) {
            return "null";
        }
        return "{position={" + latLon(point.getPosition()) + "} "
                + pair("bearingDeg", Double.valueOf(point.getBearingDeg())) + "}";
    }

    /** Trail summary: length plus first/last samples. */
    public static String trail(WeaponTrailPoint[] trail) {
        if (trail == null) {
            return "trail=null";
        }
        if (trail.length == 0) {
            return "trail=empty";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("trailLen=").append(trail.length);
        sb.append(" first=").append(trailPoint(trail[0]));
        if (trail.length > 1) {
            sb.append(" last=").append(trailPoint(trail[trail.length - 1]));
        }
        return sb.toString();
    }

    /** Lat/lon trail positions only. */
    public static String trailPositions(LatLon[] trail) {
        if (trail == null) {
            return "trailPositions=null";
        }
        if (trail.length == 0) {
            return "trailPositions=empty";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("trailPositionsLen=").append(trail.length);
        sb.append(" first={").append(latLon(trail[0])).append('}');
        if (trail.length > 1) {
            sb.append(" last={").append(latLon(trail[trail.length - 1])).append('}');
        }
        return sb.toString();
    }

    /** Weapon fields including trail and ASH/vision. */
    public static String weapon(WeaponData weapon) {
        if (weapon == null) {
            return "weapon=null";
        }
        return join(new String[] {
                pair("id", quote(weapon.getId())),
                pair("label", quote(weapon.getLabel())),
                trail(weapon.getTrailPoints()),
                "targetBoxPosition={" + latLon(weapon.getTargetBoxPosition()) + "}",
                pair("targetBoxState", weapon.getTargetBoxState()),
                pair("ashCriticalDistanceM", Double.valueOf(weapon.getAshCriticalDistanceM())),
                pair("ashNominalDistanceM", Double.valueOf(weapon.getAshNominalDistanceM())),
                pair("ashCriticalBearingDeg", Double.valueOf(weapon.getAshCriticalBearingDeg())),
                pair("ashNominalBearingDeg", Double.valueOf(weapon.getAshNominalBearingDeg())),
                pair("ashCriticalChordWidthNm", Double.valueOf(weapon.getAshCriticalChordWidthNm())),
                pair("ashNominalChordWidthNm", Double.valueOf(weapon.getAshNominalChordWidthNm())),
                pair("visionAngleDeg", Double.valueOf(weapon.getVisionAngleDeg())),
                pair("visionRangeNm", Double.valueOf(weapon.getVisionRangeNm()))
        });
    }

    /** Soft-link id list summary. */
    public static String ids(String name, String[] values) {
        if (values == null) {
            return name + "=null";
        }
        if (values.length == 0) {
            return name + "=empty";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(name).append("Len=").append(values.length).append('[');
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(values[i] == null ? "null" : values[i]);
        }
        sb.append(']');
        return sb.toString();
    }

    /** Engagement id, label, soft-link ids, and RRange. */
    public static String engagement(EngagementData engagement) {
        if (engagement == null) {
            return "engagement=null";
        }
        String[] targetIds = engagement.getTargetIds();
        String[] weaponIds = engagement.getWeaponIds();
        return join(new String[] {
                pair("id", quote(engagement.getId())),
                pair("label", quote(engagement.getLabel())),
                ids("targetIds", targetIds),
                ids("weaponIds", weaponIds),
                pair("rRangeNm", Double.valueOf(engagement.getRRangeNm()))
        });
    }

    /** Compact scene summary: range, centre, ownship, bag counts. */
    public static String scene(GraphicsSceneState scene) {
        if (scene == null) {
            return "scene=null";
        }
        EngagementData[] engagements = scene.getEngagements();
        TargetData[] targets = scene.getTargets();
        WeaponData[] weapons = scene.getWeapons();
        String[] visibleIds = scene.getVisibleEngagementIds();
        return join(new String[] {
                "centre={" + latLon(scene.getCentre()) + "}",
                pair("rangeNm", Double.valueOf(scene.getRangeNm())),
                pair("displayRangeNm", Double.valueOf(scene.getDisplayRangeNm())),
                pair("displayUnit", scene.getDisplayUnit()),
                pair("gridStepDeg", Double.valueOf(scene.getGridStepDeg())),
                pair("dialInnerNm", Double.valueOf(scene.getDialInnerNm())),
                pair("dialOuterNm", Double.valueOf(scene.getDialOuterNm())),
                pair("baffleDeltaDeg", Double.valueOf(scene.getBaffleDeltaDeg())),
                pair("engagementCount",
                        Integer.valueOf(engagements == null ? -1 : engagements.length)),
                pair("targetCount",
                        Integer.valueOf(targets == null ? -1 : targets.length)),
                pair("weaponCount",
                        Integer.valueOf(weapons == null ? -1 : weapons.length)),
                pair("visibleEngagementIdCount",
                        Integer.valueOf(visibleIds == null ? -1 : visibleIds.length)),
                "ownship={" + ownship(scene.getOwnship()) + "}"
        });
    }

    /** Full engagement list dump (id + soft-link id arrays). */
    public static String engagements(EngagementData[] engagements) {
        if (engagements == null) {
            return "engagements=null";
        }
        if (engagements.length == 0) {
            return "engagements=empty";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("engagementsLen=").append(engagements.length);
        for (int i = 0; i < engagements.length; i++) {
            sb.append(" [").append(i).append("]{");
            EngagementData engagement = engagements[i];
            if (engagement == null) {
                sb.append("null");
            } else {
                sb.append(engagement(engagement));
            }
            sb.append('}');
        }
        return sb.toString();
    }

    /** Full target bag dump. */
    public static String targets(TargetData[] targets) {
        if (targets == null) {
            return "targets=null";
        }
        if (targets.length == 0) {
            return "targets=empty";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("targetsLen=").append(targets.length);
        for (int i = 0; i < targets.length; i++) {
            sb.append(" [").append(i).append("]={").append(target(targets[i])).append('}');
        }
        return sb.toString();
    }

    /** Full weapon bag dump. */
    public static String weapons(WeaponData[] weapons) {
        if (weapons == null) {
            return "weapons=null";
        }
        if (weapons.length == 0) {
            return "weapons=empty";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("weaponsLen=").append(weapons.length);
        for (int i = 0; i < weapons.length; i++) {
            sb.append(" [").append(i).append("]={").append(weapon(weapons[i])).append('}');
        }
        return sb.toString();
    }

    private static String quote(String text) {
        if (text == null) {
            return "null";
        }
        return "\"" + text + "\"";
    }
}
