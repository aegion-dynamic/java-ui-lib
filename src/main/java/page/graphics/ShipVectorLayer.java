package page.graphics;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

/**
 * Stub own-ship vector layer.
 * Contributes one dummy selectable at the view centre for registry smoke tests.
 */
public class ShipVectorLayer implements Layer {

    private static final Color SHIP = new Color(46, 168, 74);
    private static final int HIT = 16;

    private int viewWidth;
    private int viewHeight;

    public String getId() {
        return LayerVisibility.SHIP_VECTOR;
    }

    public void paint(Graphics2D g, int width, int height, GraphicsSceneState scene) {
        viewWidth = width;
        viewHeight = height;
        int cx = width / 2;
        int cy = height / 2;
        g.setColor(SHIP);
        int[] xs = new int[] {cx, cx - 8, cx + 8};
        int[] ys = new int[] {cy - 14, cy + 10, cy + 10};
        g.fillPolygon(xs, ys, 3);
        g.drawLine(cx, cy, cx, cy - 36);
        g.drawString("ShipVectorLayer", 8, 80);
    }

    public void collectSelectables(List<Selectable> out, GraphicsSceneState scene) {
        out.add(new OwnShipSelectable(viewWidth, viewHeight));
    }

    private static final class OwnShipSelectable implements Selectable {

        private final int width;
        private final int height;

        private OwnShipSelectable(int width, int height) {
            this.width = width;
            this.height = height;
        }

        public String getId() {
            return "own-ship";
        }

        public String getLayerId() {
            return LayerVisibility.SHIP_VECTOR;
        }

        public boolean contains(int x, int y) {
            int cx = width / 2;
            int cy = height / 2;
            return Math.abs(x - cx) <= HIT && Math.abs(y - cy) <= HIT;
        }

        public Object getPayload() {
            return null;
        }
    }
}
