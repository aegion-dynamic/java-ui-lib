package page.graphics;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

/**
 * Bottom-most PPI layer: dark checkerboard fill.
 */
public class CheckerboardLayer implements Layer {

    private static final int TILE = 32;
    private static final Color DARK_A = new Color(28, 28, 30);
    private static final Color DARK_B = new Color(40, 40, 44);

    public String getId() {
        return LayerVisibility.CHECKERBOARD;
    }

    public void paint(Graphics2D g, int width, int height, GraphicsSceneState scene) {
        for (int y = 0; y < height; y += TILE) {
            for (int x = 0; x < width; x += TILE) {
                boolean light = ((x / TILE) + (y / TILE)) % 2 == 0;
                g.setColor(light ? DARK_A : DARK_B);
                g.fillRect(x, y, TILE, TILE);
            }
        }
    }

    public void collectSelectables(List<Selectable> out, GraphicsSceneState scene) {
        /* Checkerboard is not selectable. */
    }
}
