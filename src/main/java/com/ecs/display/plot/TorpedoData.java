package com.ecs.display.plot;

import com.ecs.display.plot.geo.LatLon;

/**
 * One torpedo on the PPI: trail points oldest first.
 */
public class TorpedoData {

    private LatLon[] trailPoints;

    public TorpedoData() {
        trailPoints = new LatLon[0];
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

    /** Deep copy of this torpedo, including each trail point. */
    public TorpedoData copy() {
        TorpedoData other = new TorpedoData();
        other.trailPoints = copyTrail(trailPoints);
        return other;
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
