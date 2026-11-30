package page.graphics;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * PPI graphics surface for the Eng dark area.
 * Layers paint in fixed z-order when their visibility flag is on.
 * Scene and visibility setters mark the view dirty; a 30 ms timer repaints when dirty.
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

    public GraphicsView() {
        setOpaque(true);
        setBackground(BASE);

        layers = new Layer[] {
            new CheckerboardLayer(),
            new GridLayer(),
            new RangeCirclesLayer(),
            new BaffleLayer(),
            new TorpedoTrailLayer(),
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
        });
    }

    /** Replace the scene snapshot and schedule a redraw. */
    public void setScene(GraphicsSceneState state) {
        if (state == null) {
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

        Graphics2D g = (Graphics2D) graphics.create();
        List<Selectable> picks = new ArrayList<Selectable>();
        for (int i = 0; i < layers.length; i++) {
            Layer layer = layers[i];
            if (!visibility.isVisible(layer.getId())) {
                continue;
            }
            layer.paint(g, width, height, scene);
            layer.collectSelectables(picks, scene);
        }
        selectionRegistry.rebuild(picks);
        g.dispose();
    }
}
