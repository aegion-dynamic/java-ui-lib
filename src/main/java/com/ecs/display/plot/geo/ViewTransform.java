package com.ecs.display.plot.geo;

/**
 * Maps local Cartesian Nm (origin = view centre) to screen pixels and back.
 * Screen Y increases downward, so north (+Y) maps upward on screen.
 * {@code rangeNm} is the half-span from centre to the nearer view edge.
 */
public class ViewTransform {

    private final LatLon centre;
    private final double rangeNm;
    private final int width;
    private final int height;
    private final double pixelsPerNm;
    /** True nautical miles times this land on the fixed drawing. 1 leaves them as they are. */
    private final double worldScale;

    public ViewTransform(LatLon centre, double rangeNm, int width, int height) {
        this(centre, rangeNm, width, height, 1.0);
    }

    /**
     * {@code worldScale} stretches true distances onto the fixed drawing.
     * Ring and dial radii stay in drawing nautical miles and are not scaled.
     */
    public ViewTransform(LatLon centre, double rangeNm, int width, int height, double worldScale) {
        this.centre = centre;
        this.rangeNm = rangeNm <= 0 ? 1.0 : rangeNm;
        this.width = width < 1 ? 1 : width;
        this.height = height < 1 ? 1 : height;
        this.worldScale = worldScale <= 0 ? 1.0 : worldScale;
        double halfMin = Math.min(this.width, this.height) / 2.0;
        this.pixelsPerNm = halfMin / this.rangeNm;
    }

    public LatLon getCentre() {
        return centre;
    }

    public double getRangeNm() {
        return rangeNm;
    }

    public double getPixelsPerNm() {
        return pixelsPerNm;
    }

    public double getWorldScale() {
        return worldScale;
    }

    /** A true length, in the nautical miles the fixed drawing uses. */
    public double drawNm(double trueNm) {
        return trueNm * worldScale;
    }

    /** A true local offset, in drawing nautical miles. */
    public Cartesian scale(Cartesian trueLocal) {
        if (trueLocal == null) {
            return new Cartesian(0, 0);
        }
        return new Cartesian(trueLocal.getXNm() * worldScale, trueLocal.getYNm() * worldScale);
    }

    /** A drawing offset turned back into true nautical miles. */
    public Cartesian unscale(Cartesian drawLocal) {
        if (drawLocal == null) {
            return new Cartesian(0, 0);
        }
        return new Cartesian(drawLocal.getXNm() / worldScale, drawLocal.getYNm() / worldScale);
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int centreX() {
        return width / 2;
    }

    public int centreY() {
        return height / 2;
    }

    /** Local Cartesian (Nm) to screen pixel X. */
    public int toScreenX(Cartesian local) {
        double x = local == null ? 0 : local.getXNm();
        return (int) Math.round(centreX() + x * pixelsPerNm);
    }

    /** Local Cartesian (Nm) to screen pixel Y (north up). */
    public int toScreenY(Cartesian local) {
        double y = local == null ? 0 : local.getYNm();
        return (int) Math.round(centreY() - y * pixelsPerNm);
    }

    public Cartesian fromScreen(int px, int py) {
        double xNm = (px - centreX()) / pixelsPerNm;
        double yNm = (centreY() - py) / pixelsPerNm;
        return new Cartesian(xNm, yNm);
    }

    public LatLon toLatLon(Cartesian local) {
        return GeoMath.toLatLon(unscale(local), centre);
    }

    public Cartesian toCartesian(LatLon point) {
        return scale(GeoMath.toCartesian(point, centre));
    }

    /** Geographic bounds visible in the view (axis-aligned approx). */
    public LatLonBounds bounds() {
        double halfH = (height / 2.0) / pixelsPerNm / worldScale;
        double halfW = (width / 2.0) / pixelsPerNm / worldScale;
        LatLon sw = GeoMath.toLatLon(new Cartesian(-halfW, -halfH), centre);
        LatLon ne = GeoMath.toLatLon(new Cartesian(halfW, halfH), centre);
        return new LatLonBounds(sw.getLatDeg(), ne.getLatDeg(), sw.getLonDeg(), ne.getLonDeg());
    }

    /**
     * Axis-aligned lat/lon window covered by the current transform.
     */
    public static final class LatLonBounds {
        private final double minLat;
        private final double maxLat;
        private final double minLon;
        private final double maxLon;

        public LatLonBounds(double minLat, double maxLat, double minLon, double maxLon) {
            this.minLat = minLat;
            this.maxLat = maxLat;
            this.minLon = minLon;
            this.maxLon = maxLon;
        }

        public double getMinLat() {
            return minLat;
        }

        public double getMaxLat() {
            return maxLat;
        }

        public double getMinLon() {
            return minLon;
        }

        public double getMaxLon() {
            return maxLon;
        }
    }
}
