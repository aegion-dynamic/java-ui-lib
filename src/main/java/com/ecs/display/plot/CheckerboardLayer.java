package com.ecs.display.plot;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

/**
 * Checkerboard layer. Drawing is a pure static function of the graphics context and size.
 */
public class CheckerboardLayer implements Layer {

    private static final int TILE = 32;
    /** Night black, blue cast. The two tiles stay close so the field reads as one shade. */
    private static final Color DARK_A = new Color(4, 10, 22);
    private static final Color DARK_B = new Color(8, 16, 32);

    public String getId() {
        return LayerVisibility.CHECKERBOARD;
    }

    public void paint(Graphics2D g, int width, int height, GraphicsSceneState scene) {
        Graphics2D local = (Graphics2D) g.create();
        paintCheckerboard(local, width, height);
        local.dispose();
    }

    /** Pure: fills the checkerboard for the given pixel size. */
    public static void paintCheckerboard(Graphics2D g, int width, int height) {
        for (int y = 0; y < height; y += TILE) {
            for (int x = 0; x < width; x += TILE) {
                boolean light = ((x / TILE) + (y / TILE)) % 2 == 0;
                g.setColor(light ? DARK_A : DARK_B);
                g.fillRect(x, y, TILE, TILE);
            }
        }
    }

    public void collectSelectables(List<Selectable> out, GraphicsSceneState scene,
                                   int width, int height) {
    }
}
