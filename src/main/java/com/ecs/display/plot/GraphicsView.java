package com.ecs.display.plot;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.Timer;

import com.ecs.display.plot.geo.DistanceUnit;
import com.ecs.display.plot.geo.LatLon;
import com.ecs.display.plot.geo.ViewTransform;
import com.ecs.display.plot.log.PlotFields;
import com.ecs.display.plot.log.PlotLog;

/**
 * PPI graphics surface for the Eng dark area.
 * Layers paint in fixed z-order when their visibility flag is on.
 * Scene and visibility setters mark the view dirty; a 30 ms timer repaints when dirty.
 * Zoom is the geographic span ({@link GraphicsSceneState#getRangeNm()}).
 */
public class GraphicsView extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final int REFRESH_MS = 30;
    private static final Color BASE = new Color(28, 28, 30);

    private final Layer[] layers;
    private final SelectionRegistry selectionRegistry = new SelectionRegistry();
    private final Timer refreshTimer;

    private GraphicsSceneState scene = new GraphicsSceneState();
    private LayerVisibility visibility = new LayerVisibility();
    private boolean dirty = true;
    private boolean cursorOn = false;
    private int cursorX;
    private int cursorY;

    public GraphicsView() {
        setOpaque(true);
        setBackground(BASE);

        layers = new Layer[] {
            new CheckerboardLayer(),
            new GridLayer(),
            new RangeCirclesLayer(),
            new DialLayer(),
            new BaffleLayer(),
            new TorpedoTrailLayer(),
            new AshLinesLayer(),
            new VisionConeLayer(),
            new SafetyCircleLayer(),
            new RRangeCircleLayer(),
            new TargetLayer(),
            new WeaponTargetBoxLayer(),
            new ShipVectorLayer()
        };

        refreshTimer = new Timer(REFRESH_MS, new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                if (dirty) {
                    dirty = false;
                    repaint();
                }
            }
        });
        refreshTimer.setRepeats(true);
        refreshTimer.start();

        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent event) {
                if (selectionRegistry.selectAt(event.getX(), event.getY())) {
                    markDirty();
                }
            }

            public void mouseExited(MouseEvent event) {
                if (cursorOn) {
                    cursorOn = false;
                    markDirty();
                }
            }
        });
        addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseMoved(MouseEvent event) {
                trackCursor(event);
            }

            public void mouseDragged(MouseEvent event) {
                trackCursor(event);
            }
        });
    }

    private void trackCursor(MouseEvent event) {
        cursorX = event.getX();
        cursorY = event.getY();
        cursorOn = true;
        markDirty();
    }

    /** Replace the scene snapshot and schedule a redraw. */
    public void setScene(GraphicsSceneState state) {
        if (state == null) {
            PlotLog.missing("GraphicsView.setScene", "state",
                    "incoming scene was null; using empty default");
            scene = new GraphicsSceneState();
        } else {
            scene = state.copy();
        }
        markDirty();
    }

    public GraphicsSceneState getScene() {
        return scene.copy();
    }

    /** Replace all layer visibility flags and schedule a redraw. */
    public void setVisibility(LayerVisibility next) {
        if (next == null) {
            PlotLog.debug("next", next, "null value encountered; returning");
            visibility = new LayerVisibility();
        } else {
            visibility = next.copy();
        }
        markDirty();
    }

    public LayerVisibility getVisibility() {
        return visibility.copy();
    }

    /**
     * Toggle one layer by id (including {@link LayerVisibility#CHECKERBOARD}).
     * Unknown ids are ignored.
     */
    public void setLayerVisible(String layerId, boolean visible) {
        if (visibility.setVisible(layerId, visible)) {
            markDirty();
        }
    }

    public SelectionRegistry getSelectionRegistry() {
        return selectionRegistry;
    }

    /** Geographic point at view centre. */
    public void setCentre(LatLon centre) {
        scene.setCentre(centre);
        markDirty();
    }

    public LatLon getCentre() {
        return scene.getCentre() == null ? null : scene.getCentre().copy();
    }

    /**
     * Half-span from ownship centre to nearer edge, always nautical miles.
     * Variable span for a future external range control; default is 45 Nm.
     */
    public void setRangeNm(double rangeNm) {
        scene.setRangeNm(rangeNm);
        markDirty();
    }

    /**
     * Header range. Updates ring numbers only.
     * TODO: length calculations should follow this range. The drawing stays fixed at 36 Nm.
     */
    public void setDisplayRangeNm(double displayRangeNm) {
        scene.setDisplayRangeNm(displayRangeNm);
        markDirty();
    }

    public double getRangeNm() {
        return scene.getRangeNm();
    }

    /** Own-ship course in degrees true. */
    public void setCourseDeg(double courseDeg) {
        scene.setCourseDeg(courseDeg);
        markDirty();
    }

    public double getCourseDeg() {
        return scene.getCourseDeg();
    }

    /** Own-ship speed in knots; course vector length equals this in Nm. */
    public void setSpeedKnots(double speedKnots) {
        scene.setSpeedKnots(speedKnots);
        markDirty();
    }

    public double getSpeedKnots() {
        return scene.getSpeedKnots();
    }

    /** Replace the ownship snapshot and schedule a redraw. */
    public void setOwnship(OwnshipData ownship) {
        scene.setOwnship(ownship);
        markDirty();
    }

    public OwnshipData getOwnship() {
        return scene.getOwnship();
    }

    /** Ownship safety radius in nautical miles. */
    public void setSafetyNm(double safetyNm) {
        scene.setSafetyNm(safetyNm);
        markDirty();
    }

    public double getSafetyNm() {
        return scene.getSafetyNm();
    }

    /** Replace all engagements in the scene snapshot and schedule a redraw. */
    public void setEngagements(EngagementData[] engagements) {
        scene.setEngagements(engagements);
        markDirty();
    }

    public EngagementData[] getEngagements() {
        return scene.getEngagements();
    }

    /** Replace all targets in the scene snapshot and schedule a redraw. */
    public void setTargets(TargetData[] targets) {
        scene.setTargets(targets);
        markDirty();
    }

    public TargetData[] getTargets() {
        return scene.getTargets();
    }

    /** Replace all weapons in the scene snapshot and schedule a redraw. */
    public void setWeapons(WeaponData[] weapons) {
        scene.setWeapons(weapons);
        markDirty();
    }

    public WeaponData[] getWeapons() {
        return scene.getWeapons();
    }

    /** Append one engagement and schedule a redraw. A null value is skipped. */
    public void addEngagement(EngagementData engagement) {
        scene.addEngagement(engagement);
        markDirty();
    }

    /**
     * Replace the targets on one engagement and schedule a redraw.
     * A null array leaves the targets already drawn. An empty array clears them.
     * Other engagements keep their targets. The id is the text form of their int.
     */
    public void setTargets(String engagementId, TargetData[] targets) {
        scene.setTargets(engagementId, targets);
        markDirty();
    }

    /**
     * Put one target on that engagement and schedule a redraw.
     * The same id replaces that target. It does not draw a second square.
     */
    public void addTarget(String engagementId, TargetData target) {
        scene.addTarget(engagementId, target);
        markDirty();
    }

    /**
     * Replace the weapons on one engagement and schedule a redraw.
     * A null array leaves the weapons already drawn. An empty array clears them.
     */
    public void setWeapons(String engagementId, WeaponData[] weapons) {
        scene.setWeapons(engagementId, weapons);
        markDirty();
    }

    /** Put one weapon on that engagement and schedule a redraw. The same id replaces it. */
    public void addWeapon(String engagementId, WeaponData weapon) {
        scene.addWeapon(engagementId, weapon);
        markDirty();
    }

    /**
     * Ids of engagements considered visible.
     * Stored for a later paint filter; not applied by layers yet.
     */
    public void setVisibleEngagementIds(String[] ids) {
        scene.setVisibleEngagementIds(ids);
        markDirty();
    }

    public String[] getVisibleEngagementIds() {
        return scene.getVisibleEngagementIds();
    }

    /** Target geographic position; null clears the target. */
    public void setTarget(LatLon target) {
        scene.setTarget(target);
        markDirty();
    }

    public LatLon getTarget() {
        LatLon t = scene.getTarget();
        return t == null ? null : t.copy();
    }

    /** First target position, course, and speed in one update. */
    public void setTargetData(LatLon position, double courseDeg, double speedKnots) {
        scene.setTargetData(position, courseDeg, speedKnots);
        markDirty();
    }

    /** Shrink geographic span by 10% (zoom in). */
    public void zoomIn() {
        scene.zoomIn();
        markDirty();
    }

    /** Grow geographic span by 10% (zoom out). */
    public void zoomOut() {
        scene.zoomOut();
        markDirty();
    }

    /** Switch length labels only; stored ranges stay in Nm. */
    public void setDisplayUnit(DistanceUnit unit) {
        scene.setDisplayUnit(unit);
        markDirty();
    }

    public DistanceUnit getDisplayUnit() {
        return scene.getDisplayUnit();
    }

    /** Current geographic window for this panel size. */
    public ViewTransform.LatLonBounds getLatLonBounds() {
        return scene.latLonBounds(getWidth(), getHeight());
    }

    /** Mark the surface for redraw on the next 30 ms tick. */
    public void markDirty() {
        dirty = true;
    }

    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        int width = getWidth();
        int height = getHeight();
        graphics.setColor(BASE);
        graphics.fillRect(0, 0, width, height);

        if (scene == null) {
            PlotLog.missing("GraphicsView.paintComponent", "scene");
            return;
        }
        if (scene.getCentre() == null) {
            PlotLog.missing("GraphicsView.paintComponent", "centre",
                    PlotFields.scene(scene));
        }

        Graphics2D g = (Graphics2D) graphics.create();
        List<Selectable> picks = new ArrayList<Selectable>();
        for (int i = 0; i < layers.length; i++) {
            Layer layer = layers[i];
            if (!visibility.isVisible(layer.getId())) {
                continue;
            }
            layer.paint(g, width, height, scene);
            layer.collectSelectables(picks, scene, width, height);
        }
        selectionRegistry.rebuild(picks);
        if (cursorOn) {
            CursorHud.paint(g, width, height, scene, cursorX, cursorY);
        }
        g.dispose();
    }
}
