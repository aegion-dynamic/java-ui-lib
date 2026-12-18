package com.ecs.display;

import java.awt.Image;

import javax.swing.ImageIcon;

/**
 * Cartography section.
 * Asks the cartography service for a chart of the ship position and keeps the image.
 * The plot layer only paints what this returns. It does not open the connection.
 *
 * <p>The call matches the old {@code CartoModel.updateCartography}: pixel size,
 * latitude and longitude in degrees, the zoom ratio, and the config word {@code "T"}.
 * {@link #sendCartoRequest} is the client call. It returns null until that service
 * is wired, and the checkerboard stays on screen.
 */
public final class CartographyClient {

    /** Their placeholder config. Still {@code "T"} on the reference. */
    public static final String CONFIG = "T";

    private Image cartography;
    private int pixelsSizeX;
    private int pixelsSizeY;
    private int lastPixelsX = -1;
    private int lastPixelsY = -1;
    private double lastLatitude = Double.NaN;
    private double lastLongitude = Double.NaN;
    private double lastZoom = Double.NaN;

    /**
     * Request a chart when the view size, the ship, or the zoom has changed.
     * Width or height of zero does not send. A null reply leaves the previous image.
     * Returns the image to put on the scene, or null when none has arrived.
     */
    public Image updateCartography(int width, int height, double latitudeDeg, double longitudeDeg,
            double zoomRatio) {
        pixelsSizeX = width;
        pixelsSizeY = height;
        if (pixelsSizeX <= 0 || pixelsSizeY <= 0) {
            return cartography;
        }
        if (sameRequest(latitudeDeg, longitudeDeg, zoomRatio)) {
            return cartography;
        }
        lastLatitude = latitudeDeg;
        lastLongitude = longitudeDeg;
        lastZoom = zoomRatio;
        lastPixelsX = pixelsSizeX;
        lastPixelsY = pixelsSizeY;
        CartographyRequest parameters = new CartographyRequest(
                latitudeDeg, longitudeDeg, pixelsSizeX, pixelsSizeY, zoomRatio, CONFIG);
        byte[] reply = sendCartoRequest(parameters);
        if (reply != null) {
            cartography = new ImageIcon(reply).getImage();
        }
        return cartography;
    }

    /** The chart image, or null when the service has not answered. */
    public Image getCartography() {
        return cartography;
    }

    /**
     * The client call. Same job as {@code CartoClient.sendCartoRequest}.
     *
     * <pre>
     *   CartoClient client = DisplayServiceProvider.getCartoClient();
     *   if (client == null) {
     *       client = new CartoClient();
     *       DisplayServiceProvider.setCartoClient(client);
     *   }
     *   if (DisplayServiceProvider.getClientService() == null) {
     *       return null;
     *   }
     *   return client.sendCartoRequest(parameters);
     * </pre>
     *
     * That client is not in this project. Null means no chart image yet.
     */
    public byte[] sendCartoRequest(CartographyRequest parameters) {
        if (parameters == null) {
            return null;
        }
        return null;
    }

    /** True when this view would ask for the same chart as last time. */
    private boolean sameRequest(double latitudeDeg, double longitudeDeg, double zoomRatio) {
        return latitudeDeg == lastLatitude
                && longitudeDeg == lastLongitude
                && zoomRatio == lastZoom
                && pixelsSizeX == lastPixelsX
                && pixelsSizeY == lastPixelsY;
    }

    /**
     * One chart request. Latitude and longitude are degrees.
     * Pixel sizes are the plot component. Zoom is the world range in nautical miles,
     * standing in for their {@code coordManager.getZoomLevelRatio()}.
     */
    public static final class CartographyRequest {

        private final double latitudeDeg;
        private final double longitudeDeg;
        private final int pixelsSizeX;
        private final int pixelsSizeY;
        private final double zoomRatio;
        private final String config;

        public CartographyRequest(double latitudeDeg, double longitudeDeg, int pixelsSizeX,
                int pixelsSizeY, double zoomRatio, String config) {
            this.latitudeDeg = latitudeDeg;
            this.longitudeDeg = longitudeDeg;
            this.pixelsSizeX = pixelsSizeX;
            this.pixelsSizeY = pixelsSizeY;
            this.zoomRatio = zoomRatio;
            this.config = config == null ? "" : config;
        }

        public double getLatitudeDeg() {
            return latitudeDeg;
        }

        public double getLongitudeDeg() {
            return longitudeDeg;
        }

        public int getPixelsSizeX() {
            return pixelsSizeX;
        }

        public int getPixelsSizeY() {
            return pixelsSizeY;
        }

        public double getZoomRatio() {
            return zoomRatio;
        }

        public String getConfig() {
            return config;
        }
    }
}
