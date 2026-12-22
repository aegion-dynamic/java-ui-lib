package com.ecs.display;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import com.ecs.display.common.CommonHeader;
import com.ecs.display.common.FunctionKeyBar;
import com.ecs.display.eng.EngagementView;
import com.ecs.display.plot.GraphicsSceneState;
import com.ecs.display.plot.LayerVisibility;
import com.ecs.display.wg.WgView;

/**
 * Parent view. Header and footer stay here.
 * The centre is either {@link EngagementView} or {@link WgView}.
 */
public class EcsView extends JFrame {

    private static final long serialVersionUID = 1L;

    /** Words beside the blue F1–F12 squares on the Eng page. */
    private static final String[] ENG_TEXT = {
        "Create WC", "Modify", "Delete", "List WC", "List Eng", "Op 6",
        "Op 7", "Op 8", "Op 9", "Op 10", "Op 11", "Op 12"
    };

    /** Words beside the blue squares on the WG page. */
    private static final String[] WG_TEXT = {
        "Guid Mode", "LL BR Out", "BR In", "CCM", "TCCM", "Self Guidance",
        "Manu", "WG End", "Avoid Target", "LLCHM", "--------", "Stop"
    };

    /** WG footer after F7. F7 swaps this set back. */
    private static final String[] WG_TUBE_TEXT = {
        "Tube 1", "LL Tube 2", "Tube 3", "Tube 4", "Tube 5", "Tube 6",
        "TORPS", "Tube 7", "Tube 8", "LLCHM", "--------", "Stop"
    };

    private static final Color DARK = new Color(28, 28, 30);

    private final CardLayout stageCards = new CardLayout();
    private final JPanel stageDeck = new JPanel(stageCards);
    private final EngagementView engagement = new EngagementView();
    private CommonHeader header;
    private FunctionKeyBar footer;
    private WgView wire = new WgView();
    private SceneSimulator simulator;
    // Real-data template. Not started. See SystemBackendAdapter.
    // private SystemBackendAdapter backend;
    private EcsViewMode mode = EcsViewMode.ENGAGEMENT_MODE;
    private boolean wireTubeSet;
    /** Header Trail toggle. When false, engagement and torpedo trails stay hidden. */
    private boolean trailOn = true;
    /** Header Dial toggle. When false, the grey dial ring and degree marks stay hidden. */
    private boolean dialOn = true;
    /** Header Baffle toggle. When false, the baffle wedges stay hidden. */
    private boolean baffleOn = true;

    /**
     * One listener for every function button.
     * The button's action command says which key it was.
     */
    private final ActionListener functionListener = new ActionListener() {
        /** Runs when this control is used. */
        public void actionPerformed(ActionEvent event) {
            String key = event.getActionCommand();
            if (mode == EcsViewMode.WIRE_GUIDANCE_MODE) {
                if ("F7".equals(key)) {
                    onWireF7();
                } else if (wireTubeSet) {
                    onWireTube(key);
                } else {
                    onWireGuidanceKey(key);
                }
                return;
            }
            engagement.onKey(key);
        }
    };

    public EcsView() {
        super("Java UI");

        JPanel page = new JPanel(new BorderLayout(0, 4));
        page.setBackground(DARK);

        header = new CommonHeader(new ActionListener() {
            /** Runs when this control is used. */
            public void actionPerformed(ActionEvent event) {
                onHeader(event.getActionCommand());
            }
        });

        stageDeck.setOpaque(false);
        stageDeck.add(engagement, "eng");
        stageDeck.add(wire, "wg");
        stageCards.show(stageDeck, "eng");

        page.add(header, BorderLayout.NORTH);
        page.add(stageDeck, BorderLayout.CENTER);

        footer = new FunctionKeyBar(64, 96, 40, functionListener);
        footer.setLabels(FunctionKeyBar.KEYS, ENG_TEXT);
        page.add(footer, BorderLayout.SOUTH);

        setContentPane(page);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 760);
        setLocationRelativeTo(null);

        engagement.getPlot().setDisplayRangeNm(GraphicsSceneState.FIXED_DRAW_NM);
        setMode(EcsViewMode.ENGAGEMENT_MODE);
        simulator = new SceneSimulator(engagement.getPlot(), wire, engagement);
        simulator.start();
        // Real-data template. Not started. See SystemBackendAdapter.
        // backend = new SystemBackendAdapter(engagement.getPlot(), wire, engagement);
        // backend.start();
    }

    /** Current top-level view mode. */
    public EcsViewMode getMode() {
        return mode;
    }

    /**
     * Sets the view mode and syncs which trail layers draw.
     * Engagement mode draws the engagement trail. Wire guidance draws the
     * torpedo trail and the vision cone. The samples stay on their own objects.
     * Header Trail / Baffle toggles still gate visibility.
     * Does not switch the Eng/WC page cards; {@link #showPage(boolean)} does that.
     */
    public void setMode(EcsViewMode mode) {
        this.mode = mode == null ? EcsViewMode.ENGAGEMENT_MODE : mode;
        applyLayerGates();
    }

    /**
     * Applies page mode plus header Trail / Baffle toggles to PPI layer flags.
     * Engagement trail on Eng, torpedo trail / vision / target box on WG.
     */
    private void applyLayerGates() {
        boolean wire = this.mode == EcsViewMode.WIRE_GUIDANCE_MODE;
        engagement.getPlot().setLayerVisible(LayerVisibility.ENGAGEMENT_TRAIL, !wire && trailOn);
        engagement.getPlot().setLayerVisible(LayerVisibility.TORPEDO_TRAIL, wire && trailOn);
        engagement.getPlot().setLayerVisible(LayerVisibility.VISION_CONE, wire);
        engagement.getPlot().setLayerVisible(LayerVisibility.WEAPON_TARGET_BOX, wire);
        engagement.getPlot().setLayerVisible(LayerVisibility.DIAL, dialOn);
        engagement.getPlot().setLayerVisible(LayerVisibility.BAFFLE, baffleOn);
    }

    /** F7 on the WG page. Swaps the bottom bar between the two WG word sets. */
    private void onWireF7() {
        wireTubeSet = !wireTubeSet;
        if (wireTubeSet) {
            footer.setLabels(FunctionKeyBar.KEYS, WG_TUBE_TEXT);
            engagement.setStatus("WC tubes");
        } else {
            footer.setLabels(FunctionKeyBar.KEYS, WG_TEXT);
            engagement.setStatus("WC");
        }
    }

    /**
     * Guidance-bar keys on WC (not the tube set).
     * F2 swaps LL Torpedo Distance variant 1 / 2.
     * F3 shows Wake Enable. F4 shows Offset.
     */
    private void onWireGuidanceKey(String key) {
        if ("F2".equals(key)) {
            wire.toggleLlDistance();
        } else if ("F3".equals(key)) {
            wire.showWakeEnable();
        } else if ("F4".equals(key)) {
            wire.showOffset();
        }
    }

    /**
     * Tube 1 through Tube 8 on the swapped WG bar. F7 stays the swap key.
     * Show the tube, then load that torpedo. The drop-down listener does not
     * load during showTube, because isFilling is true, so this call is the one
     * that fills the boxes:
     *
     * wire.showTube("02");
     * wire.loadSelectedTorpedo();
     *
     * Load every tube when the page should be replaced from the adapter:
     *
     * wire.loadTorpedoes();
     */
    private void onWireTube(String key) {
        if ("F1".equals(key)) {
            wire.showTube("01");
        } else if ("F2".equals(key)) {
            wire.showTube("02");
        } else if ("F3".equals(key)) {
            wire.showTube("03");
        } else if ("F4".equals(key)) {
            wire.showTube("04");
        } else if ("F5".equals(key)) {
            wire.showTube("05");
        } else if ("F6".equals(key)) {
            wire.showTube("06");
        } else if ("F8".equals(key)) {
            wire.showTube("07");
        } else if ("F9".equals(key)) {
            wire.showTube("08");
        } else {
            return;
        }
        wire.loadSelectedTorpedo();
    }

    /** Home and the ENGM chip. The header stays put. Only the centre view changes. */
    private void onHeader(String command) {
        if (command.startsWith("page:")) {
            String name = command.substring(5);
            showPage("WC".equals(name));
            header.setPageName(name);
            return;
        }
        if ("page".equals(command)) {
            showPage(mode != EcsViewMode.WIRE_GUIDANCE_MODE);
            return;
        }
        if (command.endsWith(":ppi")) {
            onPpi(command);
            return;
        }
        if (command.startsWith("select:")) {
            engagement.setStatus(command);
            return;
        }
        if (command.startsWith("pov:")) {
            engagement.setStatus(command);
            return;
        }
        engagement.setStatus(command);
    }

    /**
     * Header icons whose command ends in ":ppi".
     * Grid state 0 is off and state 1 is on. R-ring state 0 is on and state 1 is off.
     * Trail state 0 is off and state 1 is on. Dial state 0 is on and state 1 is off.
     * Baffle state 0 is on and state 1 is off.
     * range: scales ships, targets, and weapons. The rings stay put.
     */
    private void onPpi(String command) {
        if (command.startsWith("grid:")) {
            engagement.getPlot().setLayerVisible(LayerVisibility.GRID, "grid:1:ppi".equals(command));
            return;
        }
        if (command.startsWith("rring:")) {
            engagement.getPlot().setLayerVisible(LayerVisibility.RANGE_CIRCLES, "rring:0:ppi".equals(command));
            return;
        }
        if (command.startsWith("trail:")) {
            trailOn = "trail:1:ppi".equals(command);
            applyLayerGates();
            return;
        }
        if (command.startsWith("dial:")) {
            dialOn = "dial:0:ppi".equals(command);
            applyLayerGates();
            return;
        }
        if (command.startsWith("baffle:")) {
            baffleOn = "baffle:0:ppi".equals(command);
            applyLayerGates();
            return;
        }
        if (command.startsWith("range:")) {
            applyRange(command);
        }
    }

    /**
     * range:48:ppi paints 0, 12, 24, 36, 48 and draws a 48 Nm contact on that outer number.
     */
    private void applyRange(String command) {
        String number = command.substring("range:".length(), command.length() - ":ppi".length());
        try {
            engagement.getPlot().setDisplayRangeNm(Double.parseDouble(number));
        } catch (NumberFormatException ex) {
            /* Leave the range numbers that are already showing. */
        }
    }

    /** Eng is the engagement view. WC is the wire-guidance view. */
    private void showPage(boolean wireGuidance) {
        EcsViewMode next = wireGuidance
                ? EcsViewMode.WIRE_GUIDANCE_MODE
                : EcsViewMode.ENGAGEMENT_MODE;
        if (next == mode) {
            header.setPageName(wireGuidance ? "WC" : "ENGM");
            return;
        }
        if (wireGuidance) {
            setMode(EcsViewMode.WIRE_GUIDANCE_MODE);
            wire.placeReadout(engagement.detachReadout());
            wire.placePlot(engagement.detachPlot());
            stageCards.show(stageDeck, "wg");
            footer.setLabels(FunctionKeyBar.KEYS, wireTubeSet ? WG_TUBE_TEXT : WG_TEXT);
            wire.setPageActive(true);
            simulator.setWirePageActive(true);
        } else {
            wire.setPageActive(false);
            simulator.setWirePageActive(false);
            setMode(EcsViewMode.ENGAGEMENT_MODE);
            engagement.attachReadout(wire.takeReadout());
            engagement.attachPlot(wire.takePlot());
            stageCards.show(stageDeck, "eng");
            footer.setLabels(FunctionKeyBar.KEYS, ENG_TEXT);
        }
        header.setPageName(wireGuidance ? "WC" : "ENGM");
        stageDeck.revalidate();
        stageDeck.repaint();
    }

    /** Swap the whole wire-guidance view. The footer and the top bar stay. */
    public void setWireGuidance(WgView next) {
        if (next == null || next == wire) {
            return;
        }
        boolean onWire = mode == EcsViewMode.WIRE_GUIDANCE_MODE;
        if (onWire) {
            wire.setPageActive(false);
            engagement.attachReadout(wire.takeReadout());
            engagement.attachPlot(wire.takePlot());
        }
        stageDeck.remove(wire);
        wire = next;
        stageDeck.add(wire, "wg");
        if (onWire) {
            wire.placeReadout(engagement.detachReadout());
            wire.placePlot(engagement.detachPlot());
            stageCards.show(stageDeck, "wg");
            wire.setPageActive(true);
        }
        simulator.stop();
        simulator = new SceneSimulator(engagement.getPlot(), wire, engagement);
        simulator.setWirePageActive(onWire);
        simulator.start();
        // Real-data template. Not started. See SystemBackendAdapter.
        // backend.stop();
        // backend = new SystemBackendAdapter(engagement.getPlot(), wire, engagement);
        // backend.start();
        stageDeck.revalidate();
        stageDeck.repaint();
    }

    /** Opens the window on the event thread. */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            /** Builds and shows the window. */
            public void run() {
                new EcsView().setVisible(true);
            }
        });
    }
}
