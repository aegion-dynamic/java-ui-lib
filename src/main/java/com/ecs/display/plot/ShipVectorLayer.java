package com.ecs.display.plot;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

import com.ecs.display.plot.geo.ViewTransform;
import com.ecs.display.plot.geom.Geom;
import com.ecs.display.plot.geom.ScreenPoint;
import com.ecs.display.plot.log.PlotFields;
import com.ecs.display.plot.log.PlotLog;


/**
 * Own-ship layer. Drawing is a pure static function of course, speed, and range.
 * ASH chords belong on {@link AshLinesLayer}, not here.
 */
public class ShipVectorLayer implements Layer {

    private static final Color SHIP = new Color(46, 168, 74);
    private static final Color COURSE = Color.WHITE;
    private static final double MARK_NM = 0.001;
    private static final int HIT = 16;

    public String getId() {
        return LayerVisibility.SHIP_VECTOR;
    }

    public void paint(Graphics2D g, int width, int height, GraphicsSceneState scene) {
        if (!PlotLog.requireNonNull("ShipVectorLayer", "scene", scene)) {
            return;
        }
        if (scene.getCentre() == null) {
            PlotLog.missing("ShipVectorLayer", "centre", PlotFields.scene(scene));
            return;
        }
        ViewTransform tx = new ViewTransform(scene.getCentre(), scene.worldRangeNm(), width, height);
        Graphics2D local = (Graphics2D) g.create();
        paintShip(local, tx, scene.getCourseDeg(), scene.getSpeedKnots());
        OwnshipData ownship = scene.getOwnship();
        if (ownship == null) {
            PlotLog.missing("ShipVectorLayer", "ownship", PlotFields.scene(scene));
        } else {
            SceneLabel.draw(local, tx.centreX(), tx.centreY(), ownship.getLabel(), SHIP);
        }
        local.dispose();
    }

    /**
     * Pure: white course vector, arrowhead, and ship mark.
     * Shaft and head are one hour of speed at 36 Nm, then scaled by the world range.
     */
    public static void paintShip(Graphics2D g, ViewTransform tx, double courseDeg,
            double speedKnots) {
        if (!PlotLog.requireNonNull("ShipVectorLayer.paintShip", "tx", tx)) {
            return;
        }

        double tipNm = GraphicsSceneState.courseVectorNm(speedKnots, tx.getRangeNm());
        if (tipNm > 0) {
            ScreenPoint tip = Geom.toScreen(tx, tipNm, courseDeg);
            g.setColor(COURSE);
            g.setStroke(new BasicStroke(2f));
            g.drawLine(tx.centreX(), tx.centreY(), tip.getX(), tip.getY());
            double headNm = GraphicsSceneState.courseHeadNm(speedKnots, tx.getRangeNm());
            ScreenPoint[] head = Geom.arrowHead(tx, tipNm, courseDeg, headNm);
            g.fillPolygon(Geom.xs(head), Geom.ys(head), head.length);
        }

        ScreenPoint[] mark = Geom.shipMark(tx, courseDeg, MARK_NM);
        g.setColor(SHIP);
        g.fillPolygon(Geom.xs(mark), Geom.ys(mark), mark.length);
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
