package page.graphics;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

import page.graphics.geo.Cartesian;
import page.graphics.geo.PolarMath;
import page.graphics.geo.ViewTransform;

/**
 * Own-ship mark at view centre, oriented to course.
 * White course vector length equals speed in knots (Nm on the chart = 1 hour look-ahead).
 * Draws two short lines perpendicular to course: green slightly ahead, red slightly astern.
 */
public class ShipVectorLayer implements Layer {

    private static final Color SHIP = new Color(46, 168, 74);
    private static final Color COURSE = Color.WHITE;
    private static final Color AHEAD = new Color(46, 168, 74);
    private static final Color ASTERN = new Color(210, 60, 60);
    private static final int HIT = 16;
    /** Offset along course from ship, as a fraction of view range. */
    private static final double OFFSET_FRAC = 0.06;

    private int viewWidth;
    private int viewHeight;

    public String getId() {
        return LayerVisibility.SHIP_VECTOR;
    }

    public void paint(Graphics2D g, int width, int height, GraphicsSceneState scene) {
        viewWidth = width;
        viewHeight = height;
        ViewTransform tx = new ViewTransform(scene.getCentre(), scene.getRangeNm(), width, height);
        double course = scene.getCourseDeg();
        double range = scene.getRangeNm();
        double speedNm = scene.getSpeedKnots();
        int cx = tx.centreX();
        int cy = tx.centreY();

        double outerDialNm = scene.getDialOuterNm();
        if (outerDialNm <= 0) {
            outerDialNm = GraphicsSceneState.DIAL_OUTER_NM;
        }
        double offsetNm = range * OFFSET_FRAC;
        double halfLen = dialReachHalfNm(outerDialNm, offsetNm);
        drawPerpLine(g, tx, course, offsetNm, halfLen, AHEAD);
        drawPerpLine(g, tx, course, -offsetNm, halfLen, ASTERN);

        if (speedNm > 0) {
            Cartesian stem = PolarMath.toCartesian(speedNm, course);
            int tipX = tx.toScreenX(stem);
            int tipY = tx.toScreenY(stem);
            g.setColor(COURSE);
            g.setStroke(new BasicStroke(2f));
            g.drawLine(cx, cy, tipX, tipY);
            drawArrowHead(g, tx, course, speedNm);
        }

        double markNm = Math.max(0.4, Math.min(range * 0.04, 1.5));
        Cartesian tip = PolarMath.toCartesian(markNm, course);
        Cartesian port = PolarMath.toCartesian(markNm * 0.55, course + 140);
        Cartesian stbd = PolarMath.toCartesian(markNm * 0.55, course - 140);
        int[] xs = new int[] {tx.toScreenX(tip), tx.toScreenX(port), tx.toScreenX(stbd)};
        int[] ys = new int[] {tx.toScreenY(tip), tx.toScreenY(port), tx.toScreenY(stbd)};
        g.setColor(SHIP);
        g.fillPolygon(xs, ys, 3);
    }

    /** Filled white arrowhead at the tip of the course vector. */
    private static void drawArrowHead(Graphics2D g, ViewTransform tx, double courseDeg, double tipNm) {
        double headNm = Math.max(0.35, Math.min(tipNm * 0.12, 1.2));
        Cartesian tip = PolarMath.toCartesian(tipNm, courseDeg);
        Cartesian left = PolarMath.toCartesian(headNm, courseDeg + 155.0);
        Cartesian right = PolarMath.toCartesian(headNm, courseDeg - 155.0);
        int[] xs = new int[] {
            tx.toScreenX(tip),
            tx.toScreenX(new Cartesian(tip.getXNm() + left.getXNm(), tip.getYNm() + left.getYNm())),
            tx.toScreenX(new Cartesian(tip.getXNm() + right.getXNm(), tip.getYNm() + right.getYNm()))
        };
        int[] ys = new int[] {
            tx.toScreenY(tip),
            tx.toScreenY(new Cartesian(tip.getXNm() + left.getXNm(), tip.getYNm() + left.getYNm())),
            tx.toScreenY(new Cartesian(tip.getXNm() + right.getXNm(), tip.getYNm() + right.getYNm()))
        };
        g.setColor(COURSE);
        g.fillPolygon(xs, ys, 3);
    }

    /**
     * Half-length so a course-offset perp line meets the outer dial circle.
     * Chord half-length = sqrt(R^2 - offset^2).
     */
    private static double dialReachHalfNm(double outerDialNm, double offsetNm) {
        double o = Math.abs(offsetNm);
        if (o >= outerDialNm) {
            return 0;
        }
        return Math.sqrt(outerDialNm * outerDialNm - o * o);
    }

    /**
     * Line through a point offset along course, perpendicular to course.
     * Positive offset is ahead; negative is astern. Ends on the outer dial.
     */
    private static void drawPerpLine(Graphics2D g, ViewTransform tx, double courseDeg,
            double offsetNm, double halfLenNm, Color color) {
        Cartesian mid = PolarMath.toCartesian(offsetNm, courseDeg);
        Cartesian a = PolarMath.toCartesian(halfLenNm, courseDeg + 90.0);
        Cartesian b = PolarMath.toCartesian(halfLenNm, courseDeg - 90.0);
        int x0 = tx.toScreenX(new Cartesian(mid.getXNm() + a.getXNm(), mid.getYNm() + a.getYNm()));
        int y0 = tx.toScreenY(new Cartesian(mid.getXNm() + a.getXNm(), mid.getYNm() + a.getYNm()));
        int x1 = tx.toScreenX(new Cartesian(mid.getXNm() + b.getXNm(), mid.getYNm() + b.getYNm()));
        int y1 = tx.toScreenY(new Cartesian(mid.getXNm() + b.getXNm(), mid.getYNm() + b.getYNm()));
        g.setColor(color);
        g.setStroke(new BasicStroke(2f));
        g.drawLine(x0, y0, x1, y1);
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
