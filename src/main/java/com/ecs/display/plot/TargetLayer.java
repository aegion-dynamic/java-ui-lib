package com.ecs.display.plot;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

import com.ecs.display.plot.geo.Cartesian;
import com.ecs.display.plot.geo.GeoMath;
import com.ecs.display.plot.geo.LatLon;
import com.ecs.display.plot.geo.ViewTransform;
import com.ecs.display.plot.geom.Geom;
import com.ecs.display.plot.geom.ScreenPoint;
import com.ecs.display.plot.log.PlotFields;
import com.ecs.display.plot.log.PlotLog;

/**
 * Engagement target mark: blue square box with a yellow course/speed arrow.
 * Resolves each engagement's soft-linked target ids against the scene bag.
 */
public class TargetLayer implements Layer {

    private static final Color ARROW = new Color(0xF5, 0xC5, 0x18);
    private static final Color BOX = new Color(0x3A, 0x7A, 0xD6);
    private static final Color ENGAGEMENT_LABEL = new Color(180, 200, 220);
    private static final int HALF_BOX = 10;

    public String getId() {
        return LayerVisibility.TARGET;
    }

    public void paint(Graphics2D g, int width, int height, GraphicsSceneState scene) {
        if (!PlotLog.requireNonNull("TargetLayer", "scene", scene)) {
            return;
        }
        LatLon centre = scene.getCentre();
        EngagementData[] engagements = scene.getEngagements();
        if (!PlotLog.requireNonNull("TargetLayer", "centre", centre,
                PlotFields.scene(scene))) {
            return;
        }
        if (!PlotLog.requireNonNull("TargetLayer", "engagements", engagements,
                PlotFields.scene(scene))) {
            return;
        }
        ViewTransform tx = new ViewTransform(centre, scene.getRangeNm(), width, height);
        Graphics2D local = (Graphics2D) g.create();
        for (int i = 0; i < engagements.length; i++) {
            EngagementData engagement = engagements[i];
            if (!PlotLog.requireNonNull("TargetLayer", "engagements[" + i + "]", engagement)) {
                continue;
            }
            String[] targetIds = engagement.getTargetIds();
            if (!PlotLog.requireNonNull("TargetLayer",
                    "targetIds for engagement=" + engagement.getId(), targetIds,
                    PlotFields.engagement(engagement))) {
                continue;
            }
            boolean engagementLabelDrawn = false;
            for (int t = 0; t < targetIds.length; t++) {
                String targetId = targetIds[t];
                if (targetId == null || targetId.length() == 0) {
                    PlotLog.missing("TargetLayer",
                            "targetIds[" + t + "] engagement=" + engagement.getId(),
                            PlotFields.engagement(engagement));
                    continue;
                }
                TargetData target = scene.findTargetById(targetId);
                if (target == null) {
                    PlotLog.missing("TargetLayer",
                            "target id=" + targetId + " engagement=" + engagement.getId(),
                            PlotFields.engagement(engagement));
                    continue;
                }
                if (target.getPosition() == null) {
                    PlotLog.missing("TargetLayer",
                            "target.position id=" + targetId
                                    + " engagement=" + engagement.getId(),
                            PlotFields.join(new String[] {
                                    PlotFields.engagement(engagement),
                                    "target={" + PlotFields.target(target) + "}"
                            }));
                    continue;
                }
                ScreenPoint p = paintTarget(local, tx, centre, target);
                if (p != null) {
                    SceneLabel.draw(local, p.getX(), p.getY(), target.getLabel(), ARROW);
                    if (!engagementLabelDrawn) {
                        SceneLabel.drawOffset(local, p.getX(), p.getY(),
                                engagement.getLabel(), ENGAGEMENT_LABEL, -14);
                        engagementLabelDrawn = true;
                    }
                }
            }
        }
        local.dispose();
    }

    /**
     * Pure: blue square at the target position plus a yellow course vector
     * (length = speed knots as Nm) with a larger arrowhead.
     * @return screen point of the mark, or null when skipped
     */
    public static ScreenPoint paintTarget(Graphics2D g, ViewTransform tx, LatLon centre,
                                          TargetData target) {
        if (!PlotLog.requireNonNull("TargetLayer.paintTarget", "g", g)) {
            return null;
        }
        if (!PlotLog.requireNonNull("TargetLayer.paintTarget", "tx", tx)) {
            return null;
        }
        if (!PlotLog.requireNonNull("TargetLayer.paintTarget", "centre", centre)) {
            return null;
        }
        if (!PlotLog.requireNonNull("TargetLayer.paintTarget", "target", target)) {
            return null;
        }
        if (target.getPosition() == null) {
            PlotLog.missing("TargetLayer.paintTarget", "target.position",
                    PlotFields.target(target));
            return null;
        }
        Cartesian origin = GeoMath.toCartesian(target.getPosition(), centre);
        ScreenPoint p = Geom.toScreen(tx, origin);
        int x = p.getX();
        int y = p.getY();

        g.setColor(BOX);
        g.setStroke(new BasicStroke(1.5f));
        g.drawRect(x - HALF_BOX, y - HALF_BOX, HALF_BOX * 2, HALF_BOX * 2);

        double speedKnots = target.getSpeedKnots();
        if (speedKnots > 0) {
            double courseDeg = target.getCourseDeg();
            ScreenPoint tip = Geom.toScreenFrom(tx, origin, speedKnots, courseDeg);
            g.setColor(ARROW);
            g.setStroke(new BasicStroke(2f));
            g.drawLine(x, y, tip.getX(), tip.getY());
            double headNm = Math.max(1.0, Math.min(speedKnots * 0.28, 3.0));
            ScreenPoint[] head = arrowHeadFrom(tx, origin, speedKnots, courseDeg, headNm);
            g.fillPolygon(Geom.xs(head), Geom.ys(head), head.length);
        }
        return p;
    }

    /**
     * Arrowhead at the tip of a course vector starting from {@code origin}
     * (same geometry as {@link Geom#arrowHead}, offset from an arbitrary point).
     */
    private static ScreenPoint[] arrowHeadFrom(ViewTransform tx, Cartesian origin,
            double tipNm, double courseDeg, double headNm) {
        Cartesian tip = Geom.offsetFrom(origin, tipNm, courseDeg);
        Cartesian left = Geom.offsetFrom(tip, headNm, courseDeg + 155.0);
        Cartesian right = Geom.offsetFrom(tip, headNm, courseDeg - 155.0);
        ScreenPoint[] pts = new ScreenPoint[3];
        pts[0] = Geom.toScreen(tx, tip);
        pts[1] = Geom.toScreen(tx, left);
        pts[2] = Geom.toScreen(tx, right);
        return pts;
    }

    public void collectSelectables(List<Selectable> out, GraphicsSceneState scene,
                                   int width, int height) {
    }
}
