package com.ecs.display.plot;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

import com.ecs.display.plot.geo.LatLon;
import com.ecs.display.plot.geo.ViewTransform;
import com.ecs.display.plot.geom.Geom;
import com.ecs.display.plot.geom.ScreenPoint;

/**
 * Engagement target mark: white crosshair inside a square box.
 * Draws every non-null TargetData under the scene's engagements, with labels.
 */
public class TargetLayer implements Layer {

    private static final Color MARK = Color.WHITE;
    private static final Color ENGAGEMENT_LABEL = new Color(180, 200, 220);
    private static final int HALF_BOX = 10;
    private static final int ARM = 14;

    public String getId() {
        return LayerVisibility.TARGET;
    }

    public void paint(Graphics2D g, int width, int height, GraphicsSceneState scene) {
        if (scene == null) {
            return;
        }
        LatLon centre = scene.getCentre();
        EngagementData[] engagements = scene.getEngagements();
        if (centre == null || engagements == null) {
            return;
        }
        ViewTransform tx = new ViewTransform(centre, scene.getRangeNm(), width, height);
        Graphics2D local = (Graphics2D) g.create();
        for (int i = 0; i < engagements.length; i++) {
            EngagementData engagement = engagements[i];
            if (engagement == null) {
                continue;
            }
            TargetData[] targets = engagement.getTargets();
            if (targets == null) {
                continue;
            }
            boolean engagementLabelDrawn = false;
            for (int t = 0; t < targets.length; t++) {
                TargetData target = targets[t];
                if (target == null || target.getPosition() == null) {
                    continue;
                }
                ScreenPoint p = paintTarget(local, tx, centre, target.getPosition());
                if (p != null) {
                    SceneLabel.draw(local, p.getX(), p.getY(), target.getLabel(), MARK);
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
     * Pure: white crosshair and enclosing square at the target geographic position.
     * @return screen point of the mark, or null when skipped
     */
    public static ScreenPoint paintTarget(Graphics2D g, ViewTransform tx, LatLon centre,
                                          LatLon target) {
        if (g == null || tx == null || centre == null || target == null) {
            return null;
        }
        ScreenPoint p = Geom.latLonToScreen(tx, target, centre);
        int x = p.getX();
        int y = p.getY();
        g.setColor(MARK);
        g.setStroke(new BasicStroke(1.5f));
        g.drawLine(x - ARM, y, x + ARM, y);
        g.drawLine(x, y - ARM, x, y + ARM);
        g.drawRect(x - HALF_BOX, y - HALF_BOX, HALF_BOX * 2, HALF_BOX * 2);
        return p;
    }

    public void collectSelectables(List<Selectable> out, GraphicsSceneState scene,
                                   int width, int height) {
    }
}
