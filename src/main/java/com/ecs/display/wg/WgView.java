package com.ecs.display.wg;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;

import com.ecs.display.common.MotionReadout;
import com.ecs.display.form.Mono;
import com.ecs.display.form.OptionGroup;
import com.ecs.display.model.TorpedoParameters;
import com.ecs.display.plot.AcousticPanoramaGraph;
import com.ecs.display.plot.DepthBand;
import com.ecs.display.plot.DepthGraph;
import com.ecs.display.plot.PanoramaHit;
import com.ecs.display.plot.PerceptionContact;
import com.ecs.display.plot.TorpedoPerceptionGraph;
import com.ecs.display.plot.log.PlotLog;
import com.ecs.display.plot.GraphicsView;
import com.ecs.display.model.Trajectory;
import com.ecs.display.tracktree.TrackTreeAdapter;
import com.ecs.display.tracktree.TrackTreeEvent;
import com.ecs.display.tracktree.TrackTreePanel;

/**
 * Wire guidance view. One panel, so the window can show this view or replace it.
 * The note, the Depth Window, and each drop-down body can be replaced on their own.
 * Trajectory and torpedo parameters are {@link WireGuidanceFormPanel}.
 * Use {@link #getForms()} or build that panel on its own and add it to a layout.
 * COG/SOG is not built here. The window places that shared strip in {@link #placeReadout}
 * while this view is showing.
 * A 500 ms scheduler runs only while the WG page is active: it reloads torpedo
 * widgets and pulls depth samples into the Depth Window.
 */
public class WgView extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color DARK = new Color(28, 28, 30);
    private static final Color GREEN = new Color(28, 148, 52);
    private static final Color RED = new Color(196, 32, 40);
    private static final Color CYAN = new Color(0, 206, 209);
    private static final Color INK = new Color(16, 18, 20);
    private static final Color PURPLE = new Color(198, 140, 226);
    private static final Color PLOT_BAR = new Color(70, 150, 210);
    private static final int ROW = 26;
    /** How often the WG page reloads torpedo widgets and depth while it is showing. */
    private static final int PAGE_REFRESH_MS = 500;

    private static final String PLOT_DEPTH = "Depth Window";
    private static final String PLOT_PANORAMA = "Acoustic Panorama";
    private static final String PLOT_PERCEPTION = "Torpedo Perception";
    private static final String CARD_DEPTH = "depth";
    private static final String CARD_PANORAMA = "panorama";
    private static final String CARD_PERCEPTION = "perception";

    private JComponent leftPanel;
    private JComponent notePanel;
    private JComponent depthPanel;
    private JComponent sections;
    private JComponent gaugesBody;
    private JLabel osWireValue;
    private JLabel weaponWireValue;
    private JLabel batteryValue;
    private JLabel osWpnDpValue;
    private JLabel wpnTgtDValue;
    private JComponent demonBody;
    private JComponent distanceBody;
    private JLabel distanceTitle;
    private JPanel distanceGroup;
    /** F2 press parity: false = next show distance-1, true = next show distance-2. */
    private boolean llDistanceSecond;
    private JTextField torpedoInBetweenVal;
    private JTextField crossGuidanceDisVal;
    private OptionGroup wakeEnable;
    private JCheckBox enableOffset;
    private JTextField offsetVal;
    private final JPanel readoutSlot = new JPanel(new BorderLayout());
    private final JPanel rightColumn = new JPanel(new BorderLayout(0, 4));
    private final WireGuidanceFormPanel forms = new WireGuidanceFormPanel();
    private final TrackTreePanel trackTree = new TrackTreePanel();
    private DepthGraph depthGraph;
    private DepthBand depthBand;
    private AcousticPanoramaGraph panoramaGraph;
    private TorpedoPerceptionGraph perceptionGraph;
    private CardLayout depthPlotCards;
    private JPanel depthPlotDeck;
    private JComboBox depthPlotChoice;
    private final Timer pageRefresh;
    private boolean pageActive;

    public WgView() {
        super(new BorderLayout(4, 0));
        setBackground(DARK);
        setOpaque(true);
        setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        readoutSlot.setOpaque(false);
        rightColumn.setOpaque(false);
        rightColumn.setPreferredSize(new Dimension(400, 100));
        rightColumn.add(readoutSlot, BorderLayout.NORTH);
        sections = side();
        rightColumn.add(sections, BorderLayout.CENTER);
        leftPanel = body();
        add(leftPanel, BorderLayout.CENTER);
        add(rightColumn, BorderLayout.EAST);
        wireFormListeners();
        pageRefresh = new Timer(PAGE_REFRESH_MS, new ActionListener() {
            /** Reloads torpedo widgets and depth while the WG page is showing. */
            public void actionPerformed(ActionEvent event) {
                refreshPage();
            }
        });
        pageRefresh.setRepeats(true);
    }

    /**
     * Start or stop the 500 ms page scheduler.
     * {@link com.ecs.display.EcsView} calls this when the WG card is shown or hidden.
     * When turned on, one refresh runs immediately, then every 500 ms.
     */
    public void setPageActive(boolean active) {
        if (pageActive == active) {
            return;
        }
        pageActive = active;
        if (active) {
            refreshPage();
            pageRefresh.start();
        } else {
            pageRefresh.stop();
        }
    }

    /** True while the WG page is showing and the 500 ms scheduler is running. */
    public boolean isPageActive() {
        return pageActive;
    }

    /**
     * One WG refresh tick: load the selected tube into the widgets, then pull depth
     * into the Depth Window (all points when the adapter has a series, otherwise
     * one new point when the adapter has a sample).
     */
    private void refreshPage() {
        if (!pageActive) {
            return;
        }
        loadSelectedTorpedo();
        refreshDepth();
        refreshTracks();
    }

    /**
     * Pull every Track Tree list from the adapter. A null list leaves that
     * list as it is, so tracks loaded by other code stay.
     */
    private void refreshTracks() {
        String[] groups = trackTree.getGroupNames();
        for (int g = 0; g < groups.length; g++) {
            String[] types = trackTree.getTypeNames(groups[g]);
            for (int t = 0; t < types.length; t++) {
                List tracks = tracksFromAdapter(groups[g], types[t]);
                if (tracks != null) {
                    trackTree.setTracks(groups[g], types[t], tracks);
                }
            }
        }
    }

    /**
     * Tracks of one Track Tree list from the adapter, or null when not wired.
     * Each entry is shown with its {@code toString()} and comes back in
     * {@link TrackTreeEvent#getTrack()} when the operator selects it.
     *
     * <pre>
     *   return TrackModel.getTracks(group, type);
     * </pre>
     */
    private List tracksFromAdapter(String group, String type) {
        return null;
    }

    /**
     * The operator selected a track in the Track Tree. Hand it to the system here.
     *
     * <pre>
     *   TrackModel.selectTrack(event.getGroup(), event.getType(), event.getTrack());
     * </pre>
     */
    private void sendTrackSelection(TrackTreeEvent event) {
        PlotLog.info("WgView.sendTrackSelection", event.toString());
    }

    /**
     * Pull depth from the adapter into the graph.
     * Prefers a full series via {@link #loadAllDepthPoints}; otherwise appends
     * one sample via {@link #addOneDepthPoint}. Null adapter data leaves the graph alone.
     */
    private void refreshDepth() {
        double[][] series = depthSeriesFromAdapter();
        if (series != null && series.length >= 2) {
            loadAllDepthPoints(series[0], series[1]);
            return;
        }
        double[] point = nextDepthPointFromAdapter();
        if (point != null && point.length >= 2) {
            addOneDepthPoint(point[0], point[1]);
        }
    }

    /**
     * Tube list loads the torpedo that was just picked.
     * Send reads the boxes and writes them back with apply.
     */
    private void wireFormListeners() {
        addTubeListener(new ActionListener() {
            /** Runs when the tube drop-down changes. */
            public void actionPerformed(ActionEvent event) {
                if (isFilling()) {
                    return;
                }
                loadSelectedTorpedo();
            }
        });
        forms.addTrajectorySendListener(new ActionListener() {
            /** Runs when Send is clicked on the trajectory form. */
            public void actionPerformed(ActionEvent event) {
                sendTrajectory();
            }
        });
        forms.addParametersSendListener(new ActionListener() {
            /** Runs when Send is clicked on the torpedo-parameter table. */
            public void actionPerformed(ActionEvent event) {
                sendParameters();
            }
        });
        trackTree.addTrackTreeListener(new TrackTreeAdapter() {
            /** Runs when the operator selects a track in the Track Tree. */
            public void trackSelected(TrackTreeEvent event) {
                sendTrackSelection(event);
            }
        });
    }

    /** The note and the Depth Window. */
    public JComponent getBody() {
        return leftPanel;
    }

    /** The five drop-downs. COG and SOG are the strip above this, when the view is showing. */
    public JComponent getSide() {
        return sections;
    }

    /** Trajectory and torpedo parameters. Add this panel on its own to use the forms. */
    public WireGuidanceFormPanel getForms() {
        return forms;
    }

    /**
     * The Track Tree at the bottom of the right column. Fill it with
     * {@code setTracks} / {@code addTrack}; listen with {@code addTrackTreeListener}.
     */
    public TrackTreePanel getTrackTree() {
        return trackTree;
    }

    /** Put the shared COG/SOG strip at the top of this view's right column. */
    public void placeReadout(MotionReadout readout) {
        readoutSlot.removeAll();
        if (readout != null) {
            readoutSlot.add(readout, BorderLayout.CENTER);
        }
        readoutSlot.revalidate();
        readoutSlot.repaint();
    }

    /** Take the shared COG/SOG strip back. The slot is left empty. */
    public MotionReadout takeReadout() {
        if (readoutSlot.getComponentCount() == 0) {
            return null;
        }
        MotionReadout readout = (MotionReadout) readoutSlot.getComponent(0);
        readoutSlot.remove(readout);
        readoutSlot.revalidate();
        return readout;
    }

    /** Replace the left half. The right column stays. */
    public void setLeft(JComponent next) {
        remove(leftPanel);
        leftPanel = next;
        add(leftPanel, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    /** Replace the five drop-downs. The COG/SOG slot stays. */
    public void setSide(JComponent next) {
        rightColumn.remove(sections);
        sections = next;
        rightColumn.add(sections, BorderLayout.CENTER);
        rightColumn.revalidate();
        rightColumn.repaint();
    }

    /** The PPI sits where the note was, above the depth window. */
    public void placePlot(GraphicsView plot) {
        if (plot == null) {
            return;
        }
        setNote(plot);
    }

    /** Take the PPI back. The centre slot is left empty. */
    public GraphicsView takePlot() {
        if (!(notePanel instanceof GraphicsView)) {
            return null;
        }
        GraphicsView plot = (GraphicsView) notePanel;
        JPanel empty = new JPanel();
        empty.setOpaque(false);
        setNote(empty);
        return plot;
    }

    /** Replace the centre of the left side. That slot holds the PPI. */
    public void setNote(JComponent next) {
        ((Container) leftPanel).remove(notePanel);
        notePanel = next;
        leftPanel.add(notePanel, BorderLayout.CENTER);
        leftPanel.revalidate();
        leftPanel.repaint();
    }

    /** Replace the Depth Window. Later depth samples go to the graph this view built. */
    public void setDepthWindow(JComponent next) {
        ((Container) leftPanel).remove(depthPanel);
        depthPanel = next;
        leftPanel.add(depthPanel, BorderLayout.SOUTH);
        leftPanel.revalidate();
        leftPanel.repaint();
    }

    /** Replace the open body under Gauges. The cyan bar stays. */
    public void setGauges(JComponent next) {
        gaugesBody = swap(gaugesBody, next);
    }

    /**
     * Update the gauge value labels. Null leaves that label unchanged.
     * Bars stay; only the numeric text is refreshed.
     */
    public void setGaugeReadings(String osWireNm, String weaponWireNm, String batteryKwh,
            String osWpnDp, String wpnTgtD) {
        if (osWireValue != null && osWireNm != null) {
            osWireValue.setText(osWireNm);
        }
        if (weaponWireValue != null && weaponWireNm != null) {
            weaponWireValue.setText(weaponWireNm);
        }
        if (batteryValue != null && batteryKwh != null) {
            batteryValue.setText(batteryKwh);
        }
        if (osWpnDpValue != null && osWpnDp != null) {
            osWpnDpValue.setText(osWpnDp);
        }
        if (wpnTgtDValue != null && wpnTgtD != null) {
            wpnTgtDValue.setText(wpnTgtD);
        }
    }

    /** Replace the body under Torpedo Trajectory. The cyan bar stays. */
    public void setTrajectory(JComponent next) {
        forms.setTrajectory(next);
    }

    /** Replace the body under Torpedo Parameters. The cyan bar stays. */
    public void setTorpedoParameters(JComponent next) {
        forms.setTorpedoParameters(next);
    }

    /** Replace the body under Demon Spectrum. The cyan bar stays. */
    public void setDemonSpectrum(JComponent next) {
        demonBody = swap(demonBody, next);
    }

    /** Replace the body under LL Torpedo Distance. The cyan bar stays. */
    public void setLlTorpedoDistance(JComponent next) {
        distanceBody = swap(distanceBody, next);
    }

    /**
     * F2 once: LL TORPEDO DISTANCE with Torpedo In Between Val.
     * Opens the section and resets the F2 alternate so a later second press shows variant 2.
     */
    public void showLlDistanceBetween() {
        llDistanceSecond = true;
        showDistanceSlot("LL TORPEDO DISTANCE", llDistanceBetweenBody());
    }

    /**
     * F2 twice: LL TORPEDO DISTANCE with Cross Guidance Dis Val.
     * Opens the section; the next F2 returns to variant 1.
     */
    public void showLlDistanceCross() {
        llDistanceSecond = false;
        showDistanceSlot("LL TORPEDO DISTANCE", llDistanceCrossBody());
    }

    /** F2 toggle: first press → between, second → cross, then repeats. */
    public void toggleLlDistance() {
        if (llDistanceSecond) {
            showLlDistanceCross();
        } else {
            showLlDistanceBetween();
        }
    }

    /** F3: WAKE ENABLE with Yes / No. */
    public void showWakeEnable() {
        llDistanceSecond = false;
        showDistanceSlot("WAKE ENABLE", wakeEnableBody());
    }

    /** F4: OFFSET with enable checkbox and value. */
    public void showOffset() {
        llDistanceSecond = false;
        showDistanceSlot("OFFSET", offsetBody());
    }

    /** Swap the LL slot title and body, and open the section. */
    private void showDistanceSlot(String title, JComponent body) {
        if (distanceTitle != null) {
            distanceTitle.setText(title);
        }
        setLlTorpedoDistance(body);
        if (distanceBody != null) {
            distanceBody.setVisible(true);
        }
        if (distanceGroup != null) {
            distanceGroup.revalidate();
            distanceGroup.repaint();
        }
    }

    /** Replaces one block and returns the new one. */
    private JComponent swap(JComponent current, JComponent next) {
        Container parent = current == null ? null : current.getParent();
        if (parent == null) {
            next.setAlignmentX(0f);
            return next;
        }
        int index = 0;
        for (int i = 0; i < parent.getComponentCount(); i++) {
            if (parent.getComponent(i) == current) {
                index = i;
                break;
            }
        }
        boolean open = current.isVisible();
        parent.remove(index);
        next.setVisible(open);
        next.setAlignmentX(0f);
        parent.add(next, index);
        parent.revalidate();
        parent.repaint();
        return next;
    }

    /** The note and the depth window. */
    private JPanel body() {
        JPanel left = new JPanel(new BorderLayout());
        left.setBackground(DARK);
        left.setOpaque(true);
        notePanel = new JPanel();
        notePanel.setOpaque(false);
        depthPanel = depthWindow();
        left.add(notePanel, BorderLayout.CENTER);
        left.add(depthPanel, BorderLayout.SOUTH);
        return left;
    }

    /** The text block above the depth window. */
    private JPanel note() {
        JPanel area = new JPanel(new GridBagLayout());
        area.setBackground(DARK);
        area.setOpaque(true);

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(PURPLE);
        card.setOpaque(true);
        card.setPreferredSize(new Dimension(360, 190));
        JLabel text = new JLabel(
            "<html><center>"
                + "On Click F1 - Guid mode the bottom<br>navigation bar changes .<br><br>"
                + "And to get back to the original Navigation<br>bar , they must click again on the F1 Guid<br>Mode button.<br><br>"
                + "These F1 to F6 are automatic algorithms ,<br>they are applied automatically."
                + "</center></html>");
        text.setForeground(Color.BLACK);
        text.setFont(new Font("Dialog", Font.PLAIN, 13));
        text.setHorizontalAlignment(SwingConstants.CENTER);
        text.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        card.add(text, BorderLayout.CENTER);
        area.add(card);
        return area;
    }

    /**
     * Plot strip under the PPI. The blue bar chooses among Depth Window,
     * Acoustic Panorama, and Torpedo Perception.
     */
    private JPanel depthWindow() {
        JPanel depth = new JPanel(new BorderLayout());
        depth.setBackground(new Color(18, 18, 20));
        depth.setPreferredSize(new Dimension(100, 200));
        depth.setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, new Color(70, 70, 74)));

        depthPlotChoice = new JComboBox(new String[] {
            PLOT_DEPTH, PLOT_PANORAMA, PLOT_PERCEPTION
        });
        depthPlotChoice.setFont(new Font("Dialog", Font.PLAIN, 14));
        depthPlotChoice.setBackground(PLOT_BAR);
        depthPlotChoice.setForeground(Color.WHITE);
        depthPlotChoice.setFocusable(false);
        depthPlotChoice.addActionListener(new ActionListener() {
            /** Shows the plot named in the blue strip. */
            public void actionPerformed(ActionEvent event) {
                showSelectedDepthPlot();
            }
        });

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PLOT_BAR);
        header.setOpaque(true);
        header.setPreferredSize(new Dimension(100, 28));
        header.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        header.add(depthPlotChoice, BorderLayout.CENTER);
        depth.add(header, BorderLayout.NORTH);

        depthGraph = new DepthGraph();
        depthBand = new DepthBand();
        depthBand.setPreferredSize(new Dimension(246, 100));
        depthBand.setCeilingDepth(0);
        depthBand.setFloorDepth(600);
        JPanel depthPlots = new JPanel(new BorderLayout(4, 0));
        depthPlots.setOpaque(false);
        depthPlots.add(depthGraph, BorderLayout.CENTER);
        depthPlots.add(depthBand, BorderLayout.EAST);

        panoramaGraph = new AcousticPanoramaGraph();
        perceptionGraph = new TorpedoPerceptionGraph();

        depthPlotCards = new CardLayout();
        depthPlotDeck = new JPanel(depthPlotCards);
        depthPlotDeck.setOpaque(false);
        depthPlotDeck.add(depthPlots, CARD_DEPTH);
        depthPlotDeck.add(panoramaGraph, CARD_PANORAMA);
        depthPlotDeck.add(perceptionGraph, CARD_PERCEPTION);
        depth.add(depthPlotDeck, BorderLayout.CENTER);
        depthPlotCards.show(depthPlotDeck, CARD_DEPTH);
        return depth;
    }

    /** Shows the plot chosen in the blue strip drop-down. */
    private void showSelectedDepthPlot() {
        if (depthPlotChoice == null || depthPlotCards == null) {
            return;
        }
        Object item = depthPlotChoice.getSelectedItem();
        String name = item == null ? PLOT_DEPTH : item.toString();
        if (PLOT_PANORAMA.equals(name)) {
            depthPlotCards.show(depthPlotDeck, CARD_PANORAMA);
        } else if (PLOT_PERCEPTION.equals(name)) {
            depthPlotCards.show(depthPlotDeck, CARD_PERCEPTION);
        } else {
            depthPlotCards.show(depthPlotDeck, CARD_DEPTH);
        }
    }

    /**
     * Select which plot is under the PPI: {@code "Depth Window"},
     * {@code "Acoustic Panorama"}, or {@code "Torpedo Perception"}.
     */
    public void showDepthPlot(String name) {
        if (depthPlotChoice == null || name == null) {
            return;
        }
        depthPlotChoice.setSelectedItem(name);
        showSelectedDepthPlot();
    }

    /**
     * Replace the Depth Window time history. Both arrays are the same length:
     * {@code x} is time in seconds, {@code y} is depth in metres.
     * Ownship on the Depth Band moves to the latest depth.
     * Same work as {@link #loadAllDepthPoints(double[], double[])}.
     */
    public void setDepthBulk(double[] x, double[] y) {
        loadAllDepthPoints(x, y);
    }

    /**
     * Load every depth sample into the graph at once (replace the line).
     * {@code x} is time in seconds; {@code y} is depth in metres.
     * Ownship on the Depth Band moves to the latest depth.
     */
    public void loadAllDepthPoints(double[] x, double[] y) {
        depthGraph.setBulk(x, y);
        syncBandFromGraph();
        syncBandDepthRange();
    }

    /**
     * Append one Depth Window sample. {@code x} is time in seconds;
     * {@code y} is depth in metres. Ownship on the Depth Band follows {@code y}.
     * When {@code x} reaches the visible time max, that max doubles and the graph redraws.
     * Same work as {@link #addOneDepthPoint(double, double)}.
     */
    public void addDepthPoint(double x, double y) {
        addOneDepthPoint(x, y);
    }

    /**
     * Append one depth sample to the graph.
     * {@code x} is time in seconds; {@code y} is depth in metres.
     * Ownship on the Depth Band follows {@code y}.
     */
    public void addOneDepthPoint(double x, double y) {
        depthGraph.addPoint(x, y);
        depthBand.setOwnshipDepth(y);
        syncBandDepthRange();
    }

    /** Clear the Depth Window time history. The axes stay. The Depth Band marks stay. */
    public void clearDepth() {
        depthGraph.clear();
    }

    /**
     * Ownship depth on the Depth Band, in metres.
     * The blue right-angled triangle moves down as depth increases.
     */
    public void setDepthOwnship(double depthM) {
        depthBand.setOwnshipDepth(depthM);
    }

    /**
     * Reversed-rainbow marker depth on the Depth Band, in metres.
     * Moves down as depth increases and up as it decreases.
     */
    public void setDepthMarker(double depthM) {
        depthBand.setMarkerDepth(depthM);
    }

    /** Red ceiling line on the Depth Band, in metres. */
    public void setDepthCeiling(double depthM) {
        depthBand.setCeilingDepth(depthM);
    }

    /** Red floor line on the Depth Band, in metres. */
    public void setDepthFloor(double depthM) {
        depthBand.setFloorDepth(depthM);
    }

    /** Clears Depth Band marks. The depth axis stays. */
    public void clearDepthBand() {
        depthBand.clear();
    }

    /**
     * Visible depth axis for both the time graph and the Depth Band.
     * Max must be greater than min. Depth increases downward.
     */
    public void setDepthYRange(double minM, double maxM) {
        depthGraph.setYRange(minM, maxM);
        depthBand.setYRange(minM, maxM);
    }

    /**
     * Visible time axis for the left graph, in seconds.
     * Max must be greater than min. Auto-doubling still applies after later samples.
     */
    public void setDepthXRange(double minS, double maxS) {
        depthGraph.setXRange(minS, maxS);
    }

    /** Turns time-axis auto-doubling on or off for the left graph. Default is on. */
    public void setDepthAutoGrowTime(boolean on) {
        depthGraph.setAutoGrowTime(on);
    }

    /**
     * Replace every acoustic-panorama hit for the selected torpedo.
     * {@code x} / {@code y} are axis values (defaults: bearing −60…60, elevation 30…−30).
     * {@code level} is optional strength 0…1 (null → all 1.0).
     */
    public void loadAllPanoramaHits(double[] x, double[] y, double[] level) {
        panoramaGraph.setBulk(x, y, level);
    }

    /** Replace every acoustic-panorama hit. */
    public void loadAllPanoramaHits(PanoramaHit[] hits) {
        panoramaGraph.setBulk(hits);
    }

    /** Append one panorama hit. Level 0…1. */
    public void addPanoramaHit(double x, double y, double level) {
        panoramaGraph.addHit(x, y, level);
    }

    /** Append one panorama hit. */
    public void addPanoramaHit(PanoramaHit hit) {
        panoramaGraph.addHit(hit);
    }

    /** Clear panorama hits. Axes stay. */
    public void clearPanorama() {
        panoramaGraph.clear();
    }

    /** Panorama X range (default −60…60). Max must be greater than min. */
    public void setPanoramaXRange(double min, double max) {
        panoramaGraph.setXRange(min, max);
    }

    /**
     * Panorama Y range. {@code top} is drawn at the top, {@code bottom} at the bottom
     * (default top=30, bottom=−30).
     */
    public void setPanoramaYRange(double top, double bottom) {
        panoramaGraph.setYRange(top, bottom);
    }

    /**
     * Replace Torpedo Perception contact rows.
     * {@code bearings} / {@code ranges} same length. {@code ids} optional.
     */
    public void loadAllPerceptionContacts(double[] bearings, double[] ranges, String[] ids) {
        perceptionGraph.setContactsBulk(bearings, ranges, ids);
    }

    /** Replace Torpedo Perception contact rows. */
    public void loadAllPerceptionContacts(PerceptionContact[] contacts) {
        perceptionGraph.setContactsBulk(contacts);
    }

    /** Append one perception contact row. */
    public void addPerceptionContact(double bearing, double range) {
        perceptionGraph.addContact(bearing, range);
    }

    /** Append one perception contact row. */
    public void addPerceptionContact(PerceptionContact contact) {
        perceptionGraph.addContact(contact);
    }

    /** Clear perception contact rows. Plot points stay. */
    public void clearPerceptionContacts() {
        perceptionGraph.clearContacts();
    }

    /**
     * Replace the Torpedo Perception plot line.
     * Defaults: X 0…6, Y 0…600 (Y increases downward).
     */
    public void loadAllPerceptionPlotPoints(double[] x, double[] y) {
        perceptionGraph.setPlotBulk(x, y);
    }

    /** Append one perception plot sample. */
    public void addPerceptionPlotPoint(double x, double y) {
        perceptionGraph.addPlotPoint(x, y);
    }

    /** Clear the perception plot line. Contact rows stay. */
    public void clearPerceptionPlot() {
        perceptionGraph.clearPlot();
    }

    /** Clear perception contacts and plot. */
    public void clearPerception() {
        perceptionGraph.clear();
    }

    /** Perception plot X range (default 0…6). */
    public void setPerceptionPlotXRange(double min, double max) {
        perceptionGraph.setPlotXRange(min, max);
    }

    /** Perception plot Y range (default 0…600, downward). */
    public void setPerceptionPlotYRange(double min, double max) {
        perceptionGraph.setPlotYRange(min, max);
    }

    /** Moves band ownship to the latest history depth, when the line is not empty. */
    private void syncBandFromGraph() {
        Double latest = depthGraph.latestDepthM();
        if (latest == null) {
            PlotLog.debug("latest", latest, "null value encountered; returning");
            return;
        }
        depthBand.setOwnshipDepth(latest.doubleValue());
    }

    /** Keeps the band on the same depth scale as the time graph. */
    private void syncBandDepthRange() {
        depthBand.setYRange(depthGraph.getDepthMinM(), depthGraph.getDepthMaxM());
    }

    /** The gauges, trajectory, and the other side sections. */
    private JPanel side() {
        JPanel column = new JPanel();
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.setBackground(DARK);
        column.setOpaque(true);
        column.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 2));

        gaugesBody = gaugesBody();
        column.add(section("Gauges", gaugesBody, true));
        column.add(gap());
        column.add(forms);
        column.add(gap());
        demonBody = blankBody();
        column.add(section("Demon Spectrum", demonBody, false));
        column.add(gap());
        distanceBody = llDistanceBetweenBody();
        distanceGroup = section("LL TORPEDO DISTANCE", distanceBody, false);
        distanceTitle = findSectionTitle(distanceGroup);
        column.add(distanceGroup);
        column.add(gap());
        column.add(trackTree);
        column.add(Box.createVerticalGlue());
        return column;
    }

    /** A cyan bar that opens and closes the rows under it. */
    private JPanel section(String title, final JComponent block, boolean open) {
        block.setVisible(open);
        final JPanel header = band(CYAN, INK, title);
        header.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        final JPanel group = new JPanel();
        group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));
        group.setOpaque(false);
        group.setAlignmentX(0f);
        group.add(header);
        group.add(block);

        MouseAdapter toggle = new MouseAdapter() {
            /**
             * Opens or closes the body currently under this header.
             * Uses the live sibling in {@code group} so a swapped LL body still works.
             */
            public void mousePressed(MouseEvent event) {
                if (group.getComponentCount() < 2) {
                    return;
                }
                Component body = group.getComponent(1);
                body.setVisible(!body.isVisible());
                group.revalidate();
                group.repaint();
            }
        };
        listen(header, toggle);
        return group;
    }

    /** Title label on a section cyan bar, or null. */
    private static JLabel findSectionTitle(JPanel group) {
        if (group.getComponentCount() == 0) {
            return null;
        }
        Component header = group.getComponent(0);
        if (!(header instanceof Container)) {
            return null;
        }
        Container bar = (Container) header;
        for (int i = 0; i < bar.getComponentCount(); i++) {
            if (bar.getComponent(i) instanceof JLabel) {
                return (JLabel) bar.getComponent(i);
            }
        }
        return null;
    }

    /** LL distance variant 1: Torpedo In Between Val. */
    private JPanel llDistanceBetweenBody() {
        if (torpedoInBetweenVal == null) {
            torpedoInBetweenVal = Mono.field(16);
            torpedoInBetweenVal.setText("abc");
        }
        return labeledFieldBody("Torpedo In Between Val", torpedoInBetweenVal);
    }

    /** LL distance variant 2: Cross Guidance Dis Val. */
    private JPanel llDistanceCrossBody() {
        if (crossGuidanceDisVal == null) {
            crossGuidanceDisVal = Mono.field(16);
        }
        return labeledFieldBody("Cross Guidance Dis Val", crossGuidanceDisVal);
    }

    /** Wake Enable: Yes / No radios. */
    private JPanel wakeEnableBody() {
        if (wakeEnable == null) {
            wakeEnable = new OptionGroup(new String[] { "Yes", "No" }, 0, 2);
        }
        JPanel body = slotBody();
        body.add(Box.createVerticalStrut(8));
        wakeEnable.setAlignmentX(0f);
        body.add(wakeEnable);
        body.add(Box.createVerticalStrut(8));
        return body;
    }

    /** Offset: enable checkbox and value field. */
    private JPanel offsetBody() {
        if (enableOffset == null) {
            enableOffset = Mono.check("Enable Off set");
        }
        if (offsetVal == null) {
            offsetVal = Mono.field(16);
        }
        JPanel body = slotBody();
        body.add(Box.createVerticalStrut(6));
        enableOffset.setAlignmentX(0f);
        body.add(enableOffset);
        body.add(Box.createVerticalStrut(6));
        JLabel label = new JLabel("Off Set Val");
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Dialog", Font.PLAIN, 12));
        label.setAlignmentX(0f);
        label.setBorder(BorderFactory.createEmptyBorder(0, 4, 2, 4));
        body.add(label);
        offsetVal.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        offsetVal.setAlignmentX(0f);
        body.add(offsetVal);
        body.add(Box.createVerticalStrut(8));
        return body;
    }

    /** Dark body with a label above a text field. */
    private JPanel labeledFieldBody(String caption, JTextField field) {
        JPanel body = slotBody();
        body.add(Box.createVerticalStrut(8));
        JLabel label = new JLabel(caption);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Dialog", Font.PLAIN, 12));
        label.setAlignmentX(0f);
        label.setBorder(BorderFactory.createEmptyBorder(0, 4, 4, 4));
        body.add(label);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        field.setAlignmentX(0f);
        body.add(field);
        body.add(Box.createVerticalStrut(8));
        return body;
    }

    /** Shared dark shell for the LL / Wake / Offset slot body. */
    private static JPanel slotBody() {
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(DARK);
        body.setOpaque(true);
        body.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        body.setAlignmentX(0f);
        body.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        return body;
    }

    /** The coloured meter column. Height is capped ~100 px below the prior open size. */
    private JPanel gaugesBody() {
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);
        body.setAlignmentX(0f);
        body.setPreferredSize(new Dimension(Integer.MAX_VALUE, 80));
        body.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        osWireValue = new JLabel("--");
        weaponWireValue = new JLabel("--");
        batteryValue = new JLabel("--");
        body.add(meter("OS WIRE (Nm)", GREEN, osWireValue));
        body.add(meter("Weapon Wire (Nm)", GREEN, weaponWireValue));
        body.add(meter("Battery Auto (KWh)", GREEN, batteryValue));
        osWpnDpValue = new JLabel("--");
        wpnTgtDValue = new JLabel("--");
        body.add(ends("OS/WpnDp", "Wpn/TgtD", osWpnDpValue, wpnTgtDValue));
        body.add(bar(RED));
        return body;
    }

    /** Show one tube, 01 through 08, and open the trajectory section. */
    public void showTube(String tube) {
        forms.showTube(tube);
    }

    /** The tube showing in the trajectory drop-down. 01 through 08. */
    public String getSelectedTube() {
        return forms.getSelectedTube();
    }

    /** Runs when the user picks another tube. Skip the call while isFilling is true. */
    public void addTubeListener(ActionListener listener) {
        forms.addTubeListener(listener);
    }

    /** True while a tube is being shown or a form is being filled from a record. */
    public boolean isFilling() {
        return forms.isFilling();
    }

    /** Blank one tube. The tube on screen stays as it is. */
    public void clearTrajectory(String tube) {
        applyTrajectory(tube, new Trajectory());
    }

    /** Blank the torpedo-parameter table. */
    public void clearTorpedoParameters() {
        applyTorpedoParameters(new TorpedoParameters());
    }

    /**
     * Write one tube's trajectory boxes.
     * "02" and "2" are the same tube. A missing tube or a null value leaves the form as it is.
     * A null inside the record is logged and the rest of the load continues.
     */
    public void applyTrajectory(String tube, Trajectory value) {
        try {
            forms.applyTrajectory(tube, value);
        } catch (NullPointerException ex) {
            PlotLog.missing("WgView.applyTrajectory", "null tube=" + tube);
        }
    }

    /**
     * Load the selected tube (and its parameters) from the adapter.
     * The trajectory form shows one tube at a time, so this matches
     * {@link #loadSelectedTorpedo()}. Kept as a name callers already use.
     *
     * <pre>
     *   wire.loadTorpedoes();
     * </pre>
     */
    public void loadTorpedoes() {
        loadSelectedTorpedo();
    }

    /**
     * Load the tube on screen from the adapter.
     * No arguments. The tube is {@link #getSelectedTube()}.
     *
     * Call it after a function key has shown that tube:
     *
     * <pre>
     *   wire.showTube("02");
     *   wire.loadSelectedTorpedo();
     * </pre>
     *
     * The tube drop-down calls it too. That listener returns while
     * {@link #isFilling()} is true, so a function key does not load twice:
     *
     * <pre>
     *   wire.addTubeListener(new ActionListener() {
     *       public void actionPerformed(ActionEvent event) {
     *           if (wire.isFilling()) {
     *               return;
     *           }
     *           wire.loadSelectedTorpedo();
     *       }
     *   });
     * </pre>
     *
     * The matching entry is cleared, then applied. Its parameters, when
     * present, clear the parameter table and then apply. A null list from
     * the adapter leaves the form as it is.
     */
    public void loadSelectedTorpedo() {
        String tube = getSelectedTube();
        List incoming = torpedoesFromAdapter();
        if (incoming == null || tube == null || tube.length() == 0) {
            return;
        }
        PulledTorpedo pulled = torpedoForTube(incoming, tube);
        clearTrajectory(tube);
        if (pulled == null || pulled.trajectory == null) {
            return;
        }
        applyTrajectory(tube, pulled.trajectory);
        if (pulled.parameters != null) {
            clearTorpedoParameters();
            applyTorpedoParameters(pulled.parameters);
        }
    }

    /**
     * Send on the trajectory form. Read the tube on screen and write it back.
     * Hand the same record to the adapter before apply when the system should
     * keep it:
     *
     * <pre>
     *   Trajectory value = wire.readTrajectory(wire.getSelectedTube());
     *   TorpedoModel.sendTrajectory(wire.getSelectedTube(), value);
     *   wire.applyTrajectory(wire.getSelectedTube(), value);
     * </pre>
     */
    private void sendTrajectory() {
        String tube = getSelectedTube();
        Trajectory value = readTrajectory(tube);
        applyTrajectory(tube, value);
    }

    /**
     * Send on the parameter table. Read the table and write it back.
     *
     * <pre>
     *   TorpedoParameters value = wire.readTorpedoParameters();
     *   TorpedoModel.sendParameters(value);
     *   wire.applyTorpedoParameters(value);
     * </pre>
     */
    private void sendParameters() {
        applyTorpedoParameters(readTorpedoParameters());
    }

    /**
     * The adapter list. One {@link PulledTorpedo} is one tube.
     * Null means the adapter is not wired. Do not invent samples here.
     *
     * <pre>
     *   ArrayList incoming = TorpedoModel.getTorpedoes();
     *   if (incoming == null) {
     *       return null;
     *   }
     *   ArrayList pulled = new ArrayList();
     *   for (int i = 0; i &lt; incoming.size(); i++) {
     *       Torpedo torpedo = (Torpedo) incoming.get(i);
     *       if (torpedo == null) {
     *           continue;
     *       }
     *       Trajectory trajectory = new Trajectory();
     *       trajectory.setRt(torpedo.getRunTime());
     *       trajectory.setMaxRt(Convert.text(torpedo.getMaxRt()));
     *       trajectory.setWCoOutput(Convert.text(torpedo.getWCo()));
     *       trajectory.setWCo(Convert.text(torpedo.getWCoOrder()));
     *       TorpedoParameters parameters = new TorpedoParameters();
     *       parameters.setAchmOutput(torpedo.getAchm());
     *       parameters.setAchmInput(torpedo.getAchmOrder());
     *       pulled.add(new PulledTorpedo(torpedo.getTube(), trajectory, parameters));
     *   }
     *   return pulled;
     * </pre>
     */
    private List torpedoesFromAdapter() {
        return null;
    }

    /**
     * Full depth series from the adapter, or null when not wired.
     * Return {@code new double[][] { timesSeconds, depthsMetres }} with equal lengths.
     * The 500 ms scheduler prefers this and calls {@link #loadAllDepthPoints}.
     *
     * <pre>
     *   ArrayList samples = TorpedoModel.getDepthSeries(getSelectedTube());
     *   if (samples == null) {
     *       return null;
     *   }
     *   double[] x = new double[samples.size()];
     *   double[] y = new double[samples.size()];
     *   for (int i = 0; i &lt; samples.size(); i++) {
     *       DepthSample sample = (DepthSample) samples.get(i);
     *       x[i] = sample.getTimeS();
     *       y[i] = sample.getDepthM();
     *   }
     *   return new double[][] { x, y };
     * </pre>
     */
    private double[][] depthSeriesFromAdapter() {
        return null;
    }

    /**
     * Next single depth sample from the adapter, or null when not wired.
     * Return {@code new double[] { timeSeconds, depthMetres }}.
     * Used by the 500 ms scheduler when {@link #depthSeriesFromAdapter()} is null.
     *
     * <pre>
     *   DepthSample sample = TorpedoModel.pollDepthSample(getSelectedTube());
     *   if (sample == null) {
     *       return null;
     *   }
     *   return new double[] { sample.getTimeS(), sample.getDepthM() };
     * </pre>
     */
    private double[] nextDepthPointFromAdapter() {
        return null;
    }

    /** The list entry for this tube, or null. "02" and "2" are the same tube. */
    private static PulledTorpedo torpedoForTube(List incoming, String tube) {
        String key = tubeKey(tube);
        for (int i = 0; i < incoming.size(); i++) {
            PulledTorpedo pulled = (PulledTorpedo) incoming.get(i);
            if (pulled != null && key.equals(tubeKey(pulled.tube))) {
                return pulled;
            }
        }
        return null;
    }

    /** "2" becomes "02". Anything else is trimmed. */
    private static String tubeKey(String tube) {
        if (tube == null) {
            return "";
        }
        String key = tube.trim();
        if (key.length() == 1) {
            key = "0" + key;
        }
        return key;
    }

    /** One tube from the adapter: its name, its trajectory, and the shared parameter table. */
    private static final class PulledTorpedo {

        private final String tube;
        private final Trajectory trajectory;
        private final TorpedoParameters parameters;

        private PulledTorpedo(String tube, Trajectory trajectory, TorpedoParameters parameters) {
            this.tube = tube;
            this.trajectory = trajectory;
            this.parameters = parameters;
        }
    }

    /**
     * Load one tube from the model array when a function key or the tube list selects it.
     * Index 0 is tube 01. A missing tube or a null entry leaves the form as it is.
     */
    public void loadTube(String tube, Trajectory[] tubes) {
        if (tube == null || tubes == null) {
            return;
        }
        String key = tube.trim();
        if (key.length() == 1) {
            key = "0" + key;
        }
        int index = -1;
        if (key.length() == 2 && key.charAt(0) == '0') {
            index = key.charAt(1) - '1';
        }
        if (index < 0 || index >= tubes.length) {
            return;
        }
        applyTrajectory(key, tubes[index]);
    }

    /** The text now in that tube's boxes, or null when the tube is not 01 through 08. */
    public Trajectory readTrajectory(String tube) {
        return forms.readTrajectory(tube);
    }

    /**
     * Write the torpedo-parameter outputs and inputs.
     * A null value leaves the table as it is. A null property blanks that one cell.
     * A null inside the record is logged and the rest of the load continues.
     */
    public void applyTorpedoParameters(TorpedoParameters value) {
        try {
            forms.applyTorpedoParameters(value);
        } catch (NullPointerException ex) {
            PlotLog.missing("WgView.applyTorpedoParameters", "null");
        }
    }

    /** The text now in the torpedo-parameter cells. */
    public TorpedoParameters readTorpedoParameters() {
        return forms.readTorpedoParameters();
    }

    /** Closed drop-downs open onto an empty dark block. */
    private static JPanel blankBody() {
        JPanel block = new JPanel();
        block.setBackground(DARK);
        block.setOpaque(true);
        block.setPreferredSize(new Dimension(380, 36));
        block.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        block.setAlignmentX(0f);
        return block;
    }

    /** One named coloured gauge with a live value label. */
    private static JPanel meter(String name, Color color, JLabel value) {
        JPanel block = new JPanel();
        block.setLayout(new BoxLayout(block, BoxLayout.Y_AXIS));
        block.setOpaque(false);
        block.setAlignmentX(0f);
        JPanel title = new JPanel(new BorderLayout());
        title.setOpaque(false);
        title.setAlignmentX(0f);
        title.setMaximumSize(new Dimension(Integer.MAX_VALUE, 14));
        JLabel label = new JLabel(name);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Dialog", Font.PLAIN, 11));
        label.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        value.setForeground(Color.WHITE);
        value.setFont(new Font("Dialog", Font.PLAIN, 11));
        value.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        value.setHorizontalAlignment(SwingConstants.RIGHT);
        title.add(label, BorderLayout.WEST);
        title.add(value, BorderLayout.EAST);
        block.add(title);
        block.add(bar(color));
        return block;
    }

    /** The coloured fill of a gauge. */
    private static JPanel bar(Color color) {
        JPanel line = new JPanel();
        line.setBackground(color);
        line.setOpaque(true);
        line.setPreferredSize(new Dimension(360, 4));
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 4));
        line.setAlignmentX(0f);
        JPanel pad = new JPanel(new BorderLayout());
        pad.setOpaque(false);
        pad.setBorder(BorderFactory.createEmptyBorder(1, 8, 1, 8));
        pad.setMaximumSize(new Dimension(Integer.MAX_VALUE, 8));
        pad.setAlignmentX(0f);
        pad.add(line, BorderLayout.CENTER);
        return pad;
    }

    /** A coloured strip of text on a gauge. */
    private static JPanel band(Color background, Color ink, String text) {
        JPanel line = new JPanel(new BorderLayout());
        line.setBackground(background);
        line.setOpaque(true);
        line.setPreferredSize(new Dimension(380, ROW));
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, ROW));
        line.setAlignmentX(0f);
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setForeground(ink);
        label.setFont(new Font("Dialog", Font.PLAIN, 13));
        label.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        line.add(label, BorderLayout.CENTER);
        line.add(arrows(ink), BorderLayout.EAST);
        return line;
    }

    /** The two end labels of a gauge, each with a live value beside the name. */
    private static JPanel ends(String leftText, String rightText, JLabel leftValue, JLabel rightValue) {
        JPanel line = new JPanel(new BorderLayout());
        line.setOpaque(false);
        line.setPreferredSize(new Dimension(380, 16));
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));
        line.setAlignmentX(0f);
        line.add(endPair(leftText, leftValue), BorderLayout.WEST);
        line.add(endPair(rightText, rightValue), BorderLayout.EAST);
        return line;
    }

    /** Name and value on one row for a gauge end. */
    private static JPanel endPair(String name, JLabel value) {
        JPanel pair = new JPanel(new BorderLayout());
        pair.setOpaque(false);
        JLabel title = new JLabel(name);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Dialog", Font.PLAIN, 11));
        title.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 4));
        value.setForeground(Color.WHITE);
        value.setFont(new Font("Dialog", Font.PLAIN, 11));
        value.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        pair.add(title, BorderLayout.WEST);
        pair.add(value, BorderLayout.EAST);
        return pair;
    }

    /** The small marks at the ends of a gauge. */
    private static JPanel arrows(Color ink) {
        JPanel marks = new JPanel(new GridLayout(2, 1));
        marks.setOpaque(false);
        marks.setBorder(BorderFactory.createEmptyBorder(1, 0, 1, 6));
        JLabel up = new JLabel("^", SwingConstants.CENTER);
        JLabel down = new JLabel("v", SwingConstants.CENTER);
        up.setForeground(ink);
        down.setForeground(ink);
        up.setFont(new Font("Dialog", Font.BOLD, 9));
        down.setFont(new Font("Dialog", Font.BOLD, 9));
        marks.add(up);
        marks.add(down);
        return marks;
    }

    /** Toggles a section when its title is clicked. */
    private static void listen(Component component, MouseAdapter toggle) {
        component.addMouseListener(toggle);
        if (component instanceof Container) {
            Component[] children = ((Container) component).getComponents();
            for (int i = 0; i < children.length; i++) {
                listen(children[i], toggle);
            }
        }
    }

    /** Gap. */
    private static java.awt.Component gap() {
        return Box.createVerticalStrut(3);
    }
}
