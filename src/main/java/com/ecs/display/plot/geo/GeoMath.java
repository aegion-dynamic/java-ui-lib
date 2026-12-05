package com.ecs.display.plot.geo;

import com.ecs.display.plot.log.PlotLog;

/**
 * Global lat/lon ↔ local Cartesian about a reference (view centre).
 * Small-area equirectangular: 1° lat ≈ 60 Nm; 1° lon ≈ 60·cos(lat) Nm.
 */
public final class GeoMath {

    private static final double NM_PER_DEG = 60.0;
    private static final String NULL_RETURN = "null value encountered; returning";

    private GeoMath() {
    }

    /** Lat/lon to local Cartesian (Nm east/north of centre). */
    public static Cartesian toCartesian(LatLon point, LatLon centre) {
        if (point == null) {
            PlotLog.debug("point", point, NULL_RETURN);
            return new Cartesian(0, 0);
        }
        if (centre == null) {
            PlotLog.debug("centre", centre, NULL_RETURN);
            return new Cartesian(0, 0);
        }
        double cosLat = Math.cos(Math.toRadians(centre.getLatDeg()));
        double x = (point.getLonDeg() - centre.getLonDeg()) * NM_PER_DEG * cosLat;
        double y = (point.getLatDeg() - centre.getLatDeg()) * NM_PER_DEG;
        return new Cartesian(x, y);
    }

    /** Local Cartesian (Nm) to lat/lon about centre. */
    public static LatLon toLatLon(Cartesian local, LatLon centre) {
        if (local == null) {
            PlotLog.debug("local", local, NULL_RETURN);
            return new LatLon(0, 0);
        }
        if (centre == null) {
            PlotLog.debug("centre", centre, NULL_RETURN);
            return new LatLon(0, 0);
        }
        double cosLat = Math.cos(Math.toRadians(centre.getLatDeg()));
        if (Math.abs(cosLat) < 1e-12) {
            cosLat = 1e-12;
        }
        double lat = centre.getLatDeg() + local.getYNm() / NM_PER_DEG;
        double lon = centre.getLonDeg() + local.getXNm() / (NM_PER_DEG * cosLat);
        return new LatLon(lat, lon);
    }

    /**
     * Geographic half-span in degrees of latitude for a given range in Nm.
     * Longitude half-span = lat half-span / cos(centreLat).
     */
    public static double latHalfSpanDeg(double rangeNm) {
        return rangeNm / NM_PER_DEG;
    }

    public static double lonHalfSpanDeg(double rangeNm, double centreLatDeg) {
        double cosLat = Math.cos(Math.toRadians(centreLatDeg));
        if (Math.abs(cosLat) < 1e-12) {
            cosLat = 1e-12;
        }
        return rangeNm / (NM_PER_DEG * cosLat);
    }
}
