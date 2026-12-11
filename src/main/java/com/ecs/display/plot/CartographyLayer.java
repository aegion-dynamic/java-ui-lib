package com.ecs.display.plot;

import java.awt.Graphics2D;
import java.awt.Image;
import java.util.List;

/**
 * Cartography section.
 * Paints the chart image stretched to the plot, the way {@code CartoLayer} drew
 * {@code cartoModel.getCartography()}. No image leaves the checkerboard showing.
 * The request itself is {@link com.ecs.display.CartographyClient}.
 */
public class CartographyLayer implements Layer {

    public String getId() {
        return LayerVisibility.CARTOGRAPHY;
    }

    public void paint(Graphics2D g, int width, int height, GraphicsSceneState scene) {
        if (scene == null || width <= 0 || height <= 0) {
            return;
        }
        Image cartography = scene.getCartography();
        if (cartography == null) {
            return;
        }
        int imageWidth = cartography.getWidth(null);
        int imageHeight = cartography.getHeight(null);
        if (imageWidth <= 0 || imageHeight <= 0) {
            return;
        }
        g.drawImage(cartography, 0, 0, width, height, 0, 0, imageWidth, imageHeight, null);
    }

    public void collectSelectables(List<Selectable> out, GraphicsSceneState scene,
            int width, int height) {
    }
}
