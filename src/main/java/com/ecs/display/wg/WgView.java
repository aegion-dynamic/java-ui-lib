package com.ecs.display.wg;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.ecs.display.common.MotionReadout;
import com.ecs.display.model.TorpedoParameters;
import com.ecs.display.plot.DepthGraph;
import com.ecs.display.plot.GraphicsView;
import com.ecs.display.model.Trajectory;

/**
 * Wire guidance view. One panel, so the window can show this view or replace it.
 * The note, the Depth Window, and each drop-down body can be replaced on their own.
 * Trajectory and torpedo parameters are {@link WireGuidanceFormPanel}.
 * Use {@link #getForms()} or build that panel on its own and add it to a layout.
 * COG/SOG is not built here. The window places that shared strip in {@link #placeReadout}
 * while this view is showing.
 */
public class WgView extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color DARK = new Color(28, 28, 30);
    private static final Color GREEN = new Color(28, 148, 52);
    private static final Color RED = new Color(196, 32, 40);
    private static final Color CYAN = new Color(0, 206, 209);
    private static final Color INK = new Color(16, 18, 20);
    private static final Color PURPLE = new Color(198, 140, 226);
    private static final int ROW = 26;

    private JComponent leftPanel;
    private JComponent notePanel;
    private JComponent depthPanel;
    private JComponent sections;
    private JComponent gaugesBody;
    private JComponent demonBody;
    private JComponent distanceBody;
    private final JPanel readoutSlot = new JPanel(new BorderLayout());
    private final JPanel rightColumn = new JPanel(new BorderLayout(0, 4));
    private final WireGuidanceFormPanel forms = new WireGuidanceFormPanel();
    private DepthGraph depthGraph;

    public WgView() {
        super(new BorderLayout(4, 0));
        setBackground(DARK);
        setOpaque(true);
        setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        readoutSlot.setOpaque(false);
        rightColumn.setOpaque(false);
        rightColumn.setPreferredSize(new Dimension(300, 100));
        rightColumn.add(readoutSlot, BorderLayout.NORTH);
        sections = side();
        rightColumn.add(sections, BorderLayout.CENTER);
        leftPanel = body();
        add(leftPanel, BorderLayout.CENTER);
        add(rightColumn, BorderLayout.EAST);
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

    /** Replaces one block and returns the new one. */
    private JComponent swap(JComponent current, JComponent next) {
        Container parent = current.getParent();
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

    /** The depth graph and its title. */
    private JPanel depthWindow() {
        JPanel depth = new JPanel(new BorderLayout());
        depth.setBackground(new Color(18, 18, 20));
        depth.setPreferredSize(new Dimension(100, 300));
        depth.setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, new Color(70, 70, 74)));
        JLabel title = new JLabel("Depth Window");
        title.setForeground(new Color(220, 220, 220));
        title.setFont(new Font("Dialog", Font.PLAIN, 16));
        title.setBorder(BorderFactory.createEmptyBorder(6, 12, 0, 12));
        depth.add(title, BorderLayout.NORTH);
        depthGraph = new DepthGraph();
        depth.add(depthGraph, BorderLayout.CENTER);
        loadDummyDepth();
        return depth;
    }

    /** Temporary line so the mouse cross has a curve to sit on. Delete when real samples are wired. */
    private void loadDummyDepth() {
        int count = 70;
        double[] x = new double[count];
        double[] y = new double[count];
        for (int i = 0; i < count; i++) {
            double at = i * 40.0 / (count - 1);
            x[i] = at;
            double rise = at < 2.0 ? 0.0 : (1.0 - Math.exp(-(at - 2.0) / 3.5));
            y[i] = 8.7 * rise;
        }
        depthGraph.setBulk(x, y);
    }

    /** Replace the Depth Window line. The mouse still owns the cross. */
    public void setDepthBulk(double[] x, double[] y) {
        depthGraph.setBulk(x, y);
    }

    /**
     * Append one Depth Window sample. {@code x} is a sim time index;
     * {@code y} is depth in metres. The mouse still owns the cross.
     */
    public void addDepthPoint(double x, double y) {
        depthGraph.addPoint(x, y);
    }

    /** Clear the Depth Window line. The axes stay. */
    public void clearDepth() {
        depthGraph.clear();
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
        distanceBody = blankBody();
        column.add(section("LL Torpedo Distance", distanceBody, false));
        column.add(Box.createVerticalGlue());
        return column;
    }

    /** A cyan bar that opens and closes the rows under it. */
    private JPanel section(String title, final JComponent block, boolean open) {
        block.setVisible(open);
        JPanel header = band(CYAN, INK, title);
        header.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        MouseAdapter toggle = new MouseAdapter() {
            /** Handles a click on this control. */
            public void mousePressed(MouseEvent event) {
                block.setVisible(!block.isVisible());
                block.getParent().revalidate();
                block.getParent().repaint();
            }
        };
        listen(header, toggle);

        JPanel group = new JPanel();
        group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));
        group.setOpaque(false);
        group.setAlignmentX(0f);
        group.add(header);
        group.add(block);
        return group;
    }

    /** The coloured meter column. */
    private JPanel gaugesBody() {
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);
        body.setAlignmentX(0f);
        body.add(gap());
        body.add(meter("OS WIRE (Nm)", GREEN));
        body.add(meter("Weapon Wire (Nm)", GREEN));
        body.add(meter("Battery Auto (KWh)", GREEN));
        body.add(ends("OS/WpnDp", "Wpn/TgtD"));
        body.add(bar(RED));
        body.add(gap());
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
        forms.clearTrajectory(tube);
    }

    /** Blank the torpedo-parameter table. */
    public void clearTorpedoParameters() {
        forms.clearTorpedoParameters();
    }

    /**
     * Write one tube's trajectory boxes.
     * "02" and "2" are the same tube. A missing tube or a null value leaves the form as it is.
     */
    public void applyTrajectory(String tube, Trajectory value) {
        forms.applyTrajectory(tube, value);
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
     */
    public void applyTorpedoParameters(TorpedoParameters value) {
        forms.applyTorpedoParameters(value);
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
        block.setPreferredSize(new Dimension(280, 36));
        block.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        block.setAlignmentX(0f);
        return block;
    }

    /** One named coloured gauge. */
    private static JPanel meter(String name, Color color) {
        JPanel block = new JPanel();
        block.setLayout(new BoxLayout(block, BoxLayout.Y_AXIS));
        block.setOpaque(false);
        block.setAlignmentX(0f);
        JLabel label = new JLabel(name);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Dialog", Font.PLAIN, 13));
        label.setBorder(BorderFactory.createEmptyBorder(2, 8, 0, 8));
        label.setAlignmentX(0f);
        block.add(label);
        block.add(bar(color));
        return block;
    }

    /** The coloured fill of a gauge. */
    private static JPanel bar(Color color) {
        JPanel line = new JPanel();
        line.setBackground(color);
        line.setOpaque(true);
        line.setPreferredSize(new Dimension(260, 8));
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 8));
        line.setAlignmentX(0f);
        JPanel pad = new JPanel(new BorderLayout());
        pad.setOpaque(false);
        pad.setBorder(BorderFactory.createEmptyBorder(2, 8, 4, 8));
        pad.setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));
        pad.setAlignmentX(0f);
        pad.add(line, BorderLayout.CENTER);
        return pad;
    }

    /** A coloured strip of text on a gauge. */
    private static JPanel band(Color background, Color ink, String text) {
        JPanel line = new JPanel(new BorderLayout());
        line.setBackground(background);
        line.setOpaque(true);
        line.setPreferredSize(new Dimension(280, ROW));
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

    /** The two end labels of a gauge. */
    private static JPanel ends(String leftText, String rightText) {
        JPanel line = new JPanel(new BorderLayout());
        line.setOpaque(false);
        line.setPreferredSize(new Dimension(280, 22));
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        line.setAlignmentX(0f);
        JLabel left = new JLabel(leftText);
        left.setForeground(Color.WHITE);
        left.setFont(new Font("Dialog", Font.PLAIN, 13));
        left.setBorder(BorderFactory.createEmptyBorder(2, 8, 0, 8));
        JLabel right = new JLabel(rightText);
        right.setForeground(Color.WHITE);
        right.setFont(new Font("Dialog", Font.PLAIN, 13));
        right.setBorder(BorderFactory.createEmptyBorder(2, 8, 0, 8));
        line.add(left, BorderLayout.WEST);
        line.add(right, BorderLayout.EAST);
        return line;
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
