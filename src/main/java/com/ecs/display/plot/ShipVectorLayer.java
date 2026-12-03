package com.ecs.display.plot;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

import com.ecs.display.plot.geo.ViewTransform;
import com.ecs.display.plot.geom.Geom;
import com.ecs.display.plot.geom.ScreenPoint;

/**
 * Own-ship layer. Drawing is a pure static function of course, speed, range, and dial outer Nm.
 */
public class ShipVectorLayer implements Layer {

    private static final Color SHIP = new Color(46, 168, 74);
    private static final Color COURSE = Color.WHITE;
    private static final Color AHEAD = new Color(46, 168, 74);
    private static final Color ASTERN = new Color(210, 60, 60);
    private static final int HIT = 16;
    private static final double OFFSET_FRAC = 0.06;

    public String getId() {
        return LayerVisibility.SHIP_VECTOR;
    }

    public void paint(Graphics2D g, int width, int height, GraphicsSceneState scene) {
        ViewTransform tx = new ViewTransform(scene.getCentre(), scene.getRangeNm(), width, height);
        double outerDialNm = scene.getDialOuterNm();
        if (outerDialNm <= 0) {
            outerDialNm = GraphicsSceneState.DIAL_OUTER_NM;
        }
        Graphics2D local = (Graphics2D) g.create();
        paintShip(local, tx, scene.getCourseDeg(), scene.getSpeedKnots(),
                scene.getRangeNm(), outerDialNm);
        local.dispose();
    }

    /**
     * Pure: green/red dial chords, white course vector (length = speed knots as Nm),
     * arrowhead, and ship mark — all via bearing↔Cartesian helpers.
     */
    public static void paintShip(Graphics2D g, ViewTransform tx, double courseDeg,
            double speedKnots, double rangeNm, double outerDialNm) {
        if (tx == null) {
            return;
        }
        double offsetNm = rangeNm * OFFSET_FRAC;
        drawChord(g, Geom.perpChord(tx, courseDeg, offsetNm, outerDialNm), AHEAD);
        drawChord(g, Geom.perpChord(tx, courseDeg, -offsetNm, outerDialNm), ASTERN);

        if (speedKnots > 0) {
            ScreenPoint tip = Geom.toScreen(tx, speedKnots, courseDeg);
            g.setColor(COURSE);
            g.setStroke(new BasicStroke(2f));
            g.drawLine(tx.centreX(), tx.centreY(), tip.getX(), tip.getY());
            double headNm = Math.max(0.35, Math.min(speedKnots * 0.12, 1.2));
            ScreenPoint[] head = Geom.arrowHead(tx, speedKnots, courseDeg, headNm);
            g.fillPolygon(Geom.xs(head), Geom.ys(head), head.length);
        }

        double markNm = Math.max(0.4, Math.min(rangeNm * 0.04, 1.5));
        ScreenPoint[] mark = Geom.shipMark(tx, courseDeg, markNm);
        g.setColor(SHIP);
        g.fillPolygon(Geom.xs(mark), Geom.ys(mark), mark.length);
    }

    private static void drawChord(Graphics2D g, ScreenPoint[] ends, Color color) {
        if (ends == null || ends.length < 2) {
            return;
        }
        g.setColor(color);
        g.setStroke(new BasicStroke(2f));
        g.drawLine(ends[0].getX(), ends[0].getY(), ends[1].getX(), ends[1].getY());
    }

    public void collectSelectables(List<Selectable> out, GraphicsSceneState scene,
                                   int width, int height) {
        out.add(ownShipSelectable(width, height));
    }

    /** Pure selectable for own-ship at view centre. */
    public static Selectable ownShipSelectable(int width, int height) {
        return new OwnShipSelectable(width, height);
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
