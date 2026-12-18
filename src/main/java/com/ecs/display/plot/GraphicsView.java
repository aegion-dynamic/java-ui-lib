package com.ecs.display.plot;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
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
 * Double-click enables the measuring cursor (circle + line from ownship to the pointer);
 * Esc disables it. While on, the radius follows the mouse.
 */
public class GraphicsView extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final int REFRESH_MS = 30;
    /** Night black with a blue cast. Shown when the checkerboard layer is off. */
    private static final Color BASE = new Color(4, 10, 22);
    private static final Color FRAME = new Color(46, 130, 220);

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
        setBorder(BorderFactory.createLineBorder(FRAME, 2));
        setFocusable(true);

        layers = new Layer[] {
            new CheckerboardLayer(),
            /* Cartography section. The chart covers the checkerboard when an image arrives. */
            new CartographyLayer(),
            new GridLayer(),
            new RangeCirclesLayer(),
            new DialLayer(),
            new BaffleLayer(),
            new TorpedoTrailLayer(),
            new EngagementTrailLayer(),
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
                requestFocusInWindow();
                if (selectionRegistry.selectAt(event.getX(), event.getY())) {
                    markDirty();
                }
            }

            /** Double-click turns the measuring cursor on at the pointer. */
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2 && event.getButton() == MouseEvent.BUTTON1) {
                    enableCursor(event.getX(), event.getY());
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
        // Esc while this window is focused (does not require the PPI to hold focus).
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "ppi-cursor-off");
        getActionMap().put("ppi-cursor-off", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            public void actionPerformed(ActionEvent event) {
                disableCursor();
            }
        });
    }

    /** Turn on the measuring cursor at this tip and keep focus for Esc. */
    private void enableCursor(int x, int y) {
        cursorX = x;
        cursorY = y;
        cursorOn = true;
        requestFocusInWindow();
        markDirty();
    }

    /** Turn off the measuring cursor. */
    private void disableCursor() {
        if (!cursorOn) {
            return;
        }
        cursorOn = false;
        markDirty();
    }

    /** Update cursor tip while the measuring cursor is enabled. */
    private void trackCursor(MouseEvent event) {
        if (!cursorOn) {
            return;
        }
        cursorX = event.getX();
        cursorY = event.getY();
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
     * Header range. Ring numbers follow it.
     * Ships, targets, and weapons scale onto {@link GraphicsSceneState#FIXED_DRAW_NM}.
     * The rings and the dial stay where they are.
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

    /** Own-ship speed in knots. The course vector is this many Nm at a 36 Nm world range. */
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
