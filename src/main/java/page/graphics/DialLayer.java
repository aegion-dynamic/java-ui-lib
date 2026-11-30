package page.graphics;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.List;

import page.graphics.geo.Cartesian;
import page.graphics.geo.PolarMath;
import page.graphics.geo.ViewTransform;

/**
 * Grey bearing dial as an annulus from inner to outer range
 * (default 36–45 Nm) with white cardinal markers at 0 / 90 / 180 / 270.
 */
public class DialLayer implements Layer {

    private static final Color RING = new Color(110, 110, 114);
    private static final Color MARK = Color.WHITE;
    private static final Font FONT = new Font("Dialog", Font.BOLD, 12);
    private static final int[] CARDINALS = new int[] {0, 90, 180, 270};

    public String getId() {
        return LayerVisibility.DIAL;
    }

    public void paint(Graphics2D g, int width, int height, GraphicsSceneState scene) {
        ViewTransform tx = new ViewTransform(scene.getCentre(), scene.getRangeNm(), width, height);
        double innerNm = scene.getDialInnerNm();
        double outerNm = scene.getDialOuterNm();
        if (innerNm <= 0) {
            innerNm = GraphicsSceneState.DIAL_INNER_NM;
        }
        if (outerNm <= innerNm) {
            outerNm = GraphicsSceneState.DIAL_OUTER_NM;
        }
        int cx = tx.centreX();
        int cy = tx.centreY();
        double ppm = tx.getPixelsPerNm();
        int outerR = (int) Math.round(outerNm * ppm);
        if (outerR < 20) {
            return;
        }

        float strokePx = (float) Math.max(1.0, (outerNm - innerNm) * ppm);
        double midNm = (innerNm + outerNm) / 2.0;
        int midR = (int) Math.round(midNm * ppm);
        g.setColor(RING);
        g.setStroke(new BasicStroke(strokePx, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
        g.drawOval(cx - midR, cy - midR, midR * 2, midR * 2);

        g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setFont(FONT);
        g.setColor(MARK);
        double labelNm = outerNm + 16.0 / ppm;
        for (int i = 0; i < CARDINALS.length; i++) {
            int bearing = CARDINALS[i];
            Cartesian outer = PolarMath.toCartesian(outerNm, bearing);
            Cartesian inner = PolarMath.toCartesian(innerNm, bearing);
            g.drawLine(tx.toScreenX(inner), tx.toScreenY(inner),
                    tx.toScreenX(outer), tx.toScreenY(outer));

            Cartesian labelPos = PolarMath.toCartesian(labelNm, bearing);
            String text = Integer.toString(bearing);
            int lx = tx.toScreenX(labelPos);
            int ly = tx.toScreenY(labelPos);
            g.drawString(text, lx - 6, ly + 4);
        }
    }

    public void collectSelectables(List<Selectable> out, GraphicsSceneState scene) {
        /* Dial is not selectable. */
    }
}
