package com.ecs.display.wg;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import com.ecs.display.plot.DepthGraph;
import com.ecs.display.common.MotionReadout;
import com.ecs.display.form.Mono;
import com.ecs.display.model.TorpedoParameters;
import com.ecs.display.model.Trajectory;

/**
 * Wire guidance view. One panel, so the window can show this view or replace it.
 * The note, the Depth Window, and each drop-down body can be replaced on their own.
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
    private static final Color LABEL_BG = new Color(58, 58, 62);
    private static final Color OUTPUT_BG = new Color(176, 176, 176);
    private static final Color GRID = new Color(96, 96, 100);
    private static final Color BOX_LINE = new Color(120, 120, 124);
    private static final Color SEND = new Color(32, 148, 232);
    private static final int ROW = 26;
    private static final int PARAM_ROW = 22;
    private static final String[] TUBE_NAMES = {"01", "02", "03", "04", "05", "06", "07", "08"};

    private JComponent leftPanel;
    private JComponent notePanel;
    private JComponent depthPanel;
    private JComponent sections;
    private JComponent gaugesBody;
    private JComponent torpedoParametersBody;
    private JComponent demonBody;
    private JComponent distanceBody;
    private final JPanel readoutSlot = new JPanel(new BorderLayout());
    private final JPanel rightColumn = new JPanel(new BorderLayout(0, 4));
    private DepthGraph depthGraph;
    private JLabel trajectoryTitle;
    private JComponent trajectoryBlock;
    private CardLayout trajectoryCards;
    private JPanel trajectoryDeck;
    private JComboBox trajectoryTubes;
    private boolean choosingTube;
    private final JTextField[] rt = new JTextField[TUBE_NAMES.length];
    private final JTextField[] maxRt = new JTextField[TUBE_NAMES.length];
    private final JTextField[] wtb = new JTextField[TUBE_NAMES.length];
    private final JTextField[] tthb = new JTextField[TUBE_NAMES.length];
    private final JTextField[] ttvb = new JTextField[TUBE_NAMES.length];
    private final JTextField[] wr = new JTextField[TUBE_NAMES.length];
    private final JTextField[] apfDtn = new JTextField[TUBE_NAMES.length];
    private final JTextField[] achm = new JTextField[TUBE_NAMES.length];
    private final JTextField[] ndb = new JTextField[TUBE_NAMES.length];
    private final JTextField[] lat = new JTextField[TUBE_NAMES.length];
    private final JTextField[] lon = new JTextField[TUBE_NAMES.length];
    private final JTextField[] ttr = new JTextField[TUBE_NAMES.length];
    private final JTextField[] wtr = new JTextField[TUBE_NAMES.length];
    private final JTextField[] wCo = new JTextField[TUBE_NAMES.length];
    private final JTextField[] wSp = new JTextField[TUBE_NAMES.length];
    private final JTextField[] wDp = new JTextField[TUBE_NAMES.length];
    private final JComboBox[] tgtId = new JComboBox[TUBE_NAMES.length];
    private JTextField enableDistOutput;
    private JTextField enableDistInput;
    private JTextField saPatternOutput;
    private JComboBox saPatternInput;
    private JTextField saWidthOutput;
    private JTextField saWidthInput;
    private JTextField saLengthOutput;
    private JTextField saLengthInput;
    private JTextField ashOutput;
    private JTextField ashInput;
    private JTextField udlOutput;
    private JTextField udlInput;
    private JTextField ldlOutput;
    private JTextField ldlInput;
    private JTextField achmOutput;
    private JComboBox achmInput;
    private JTextField acousticModeOutput;
    private JComboBox acousticModeInput;
    private JTextField attackModeOutput;
    private JComboBox attackModeInput;
    private JTextField wakeSensOutput;
    private JComboBox wakeSensInput;
    private JTextField fuseOutput;
    private JComboBox fuseInput;
    private JTextField homeEnabOutput;
    private JComboBox homeEnabInput;
    private JTextField intGuideModeOutput;
    private JComboBox intGuideModeInput;
    private JTextField torpedoStopOutput;
    private JComboBox torpedoStopInput;
    private JTextField homingContactOutput;
    private JTextField batteryVoltageOutput;
    private JTextField motorCurrentOutput;
    private JTextField motorCurrentInput;
    private JTextField focRecapOutput;
    private JTextField focRecapInput;
    private JTextField binPressureOutput;
    private JTextField binPressureInput;
    private JTextField acchmEchoOutput;
    private JTextField acchmEchoInput;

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

    /** Replace the purple note. */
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
        trajectoryBlock = swap(trajectoryBlock, next);
    }

    /** Replace the body under Torpedo Parameters. The cyan bar stays. */
    public void setTorpedoParameters(JComponent next) {
        torpedoParametersBody = swap(torpedoParametersBody, next);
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
        notePanel = note();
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

    /** Append one Depth Window sample. The mouse still owns the cross. */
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
        column.add(trajectorySection());
        column.add(gap());
        torpedoParametersBody = torpedoParameters();
        column.add(section("Torpedo Parameters", torpedoParametersBody, false));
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

    /**
     * Torpedo Trajectory. Tubes are 01 through 08. Each tube keeps its own fields.
     * The cyan title shows the tube that is selected.
     */
    private JPanel trajectorySection() {
        trajectoryTitle = new JLabel("Torpedo Trajectory - Tube:06", SwingConstants.CENTER);
        trajectoryTitle.setForeground(INK);
        trajectoryTitle.setFont(new Font("Dialog", Font.PLAIN, 13));
        trajectoryTitle.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(CYAN);
        header.setOpaque(true);
        header.setPreferredSize(new Dimension(280, ROW));
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, ROW));
        header.setAlignmentX(0f);
        header.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        header.add(trajectoryTitle, BorderLayout.CENTER);
        header.add(arrows(INK), BorderLayout.EAST);

        final JPanel block = trajectoryBody();
        trajectoryBlock = block;
        block.setVisible(false);
        MouseAdapter toggle = new MouseAdapter() {
            /** Hides this panel. */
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

    /** Show one tube, 01 through 08, and open the trajectory section. */
    public void showTube(String tube) {
        int index = tubeIndex(tube);
        if (choosingTube || index < 0) {
            return;
        }
        String name = TUBE_NAMES[index];
        choosingTube = true;
        trajectoryTubes.setSelectedItem(name);
        trajectoryCards.show(trajectoryDeck, name);
        trajectoryTitle.setText("Torpedo Trajectory - Tube:" + name);
        trajectoryBlock.setVisible(true);
        trajectoryBlock.getParent().revalidate();
        trajectoryBlock.getParent().repaint();
        choosingTube = false;
    }

    /** The tube choice and the trajectory fields. */
    private JPanel trajectoryBody() {
        trajectoryCards = new CardLayout();
        trajectoryDeck = new JPanel(trajectoryCards);
        trajectoryDeck.setOpaque(false);
        for (int i = 0; i < TUBE_NAMES.length; i++) {
            trajectoryDeck.add(trajectoryForm(i), TUBE_NAMES[i]);
        }
        trajectoryCards.show(trajectoryDeck, "06");

        trajectoryTubes = new JComboBox(TUBE_NAMES);
        trajectoryTubes.setSelectedItem("06");
        trajectoryTubes.setFont(new Font("Dialog", Font.PLAIN, 11));
        trajectoryTubes.setBackground(Color.WHITE);
        trajectoryTubes.setForeground(INK);
        trajectoryTubes.addActionListener(new ActionListener() {
            /** Runs when this control is used. */
            public void actionPerformed(ActionEvent event) {
                showTube((String) trajectoryTubes.getSelectedItem());
            }
        });

        JPanel shell = new JPanel(new BorderLayout());
        shell.setBackground(Color.WHITE);
        shell.setOpaque(true);
        shell.setBorder(BorderFactory.createLineBorder(BOX_LINE));
        shell.add(trajectoryTubes, BorderLayout.CENTER);

        JPanel stack = new JPanel();
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.setOpaque(false);
        stack.setAlignmentX(0f);
        stack.add(gap());
        stack.add(trajRow(null, sideField("Tube", shell)));
        stack.add(gap());
        stack.add(trajectoryDeck);
        return stack;
    }

    /** The tube showing in the trajectory drop-down. 01 through 08. */
    public String getSelectedTube() {
        if (trajectoryTubes == null) {
            return "";
        }
        Object item = trajectoryTubes.getSelectedItem();
        return item == null ? "" : item.toString();
    }

    /**
     * Write one tube's trajectory boxes.
     * "02" and "2" are the same tube. A missing tube or a null value leaves the form as it is.
     */
    public void applyTrajectory(String tube, Trajectory value) {
        int index = tubeIndex(tube);
        if (index < 0 || value == null) {
            return;
        }
        text(rt[index], value.getRt());
        text(maxRt[index], value.getMaxRt());
        text(wtb[index], value.getWtb());
        text(tthb[index], value.getTthb());
        text(ttvb[index], value.getTtvb());
        text(wr[index], value.getWr());
        text(apfDtn[index], value.getApfDtn());
        text(achm[index], value.getAchm());
        text(ndb[index], value.getNdb());
        text(lat[index], value.getLat());
        text(lon[index], value.getLon());
        text(ttr[index], value.getTtr());
        text(wtr[index], value.getWtr());
        text(wCo[index], value.getWCo());
        text(wSp[index], value.getWSp());
        text(wDp[index], value.getWDp());
        select(tgtId[index], value.getTgtId());
    }

    /** The text now in that tube's boxes, or null when the tube is not 01 through 08. */
    public Trajectory readTrajectory(String tube) {
        int index = tubeIndex(tube);
        if (index < 0) {
            return null;
        }
        Trajectory value = new Trajectory();
        value.setRt(rt[index].getText());
        value.setMaxRt(maxRt[index].getText());
        value.setWtb(wtb[index].getText());
        value.setTthb(tthb[index].getText());
        value.setTtvb(ttvb[index].getText());
        value.setWr(wr[index].getText());
        value.setApfDtn(apfDtn[index].getText());
        value.setAchm(achm[index].getText());
        value.setNdb(ndb[index].getText());
        value.setLat(lat[index].getText());
        value.setLon(lon[index].getText());
        value.setTtr(ttr[index].getText());
        value.setWtr(wtr[index].getText());
        value.setWCo(wCo[index].getText());
        value.setWSp(wSp[index].getText());
        value.setWDp(wDp[index].getText());
        value.setTgtId(selected(tgtId[index]));
        return value;
    }

    /**
     * Write the torpedo-parameter outputs and inputs.
     * A null value leaves the table as it is. A null property blanks that one cell.
     */
    public void applyTorpedoParameters(TorpedoParameters value) {
        if (value == null) {
            return;
        }
        text(enableDistOutput, value.getEnableDistOutput());
        text(enableDistInput, value.getEnableDistInput());
        text(saPatternOutput, value.getSaPatternOutput());
        select(saPatternInput, value.getSaPatternInput());
        text(saWidthOutput, value.getSaWidthOutput());
        text(saWidthInput, value.getSaWidthInput());
        text(saLengthOutput, value.getSaLengthOutput());
        text(saLengthInput, value.getSaLengthInput());
        text(ashOutput, value.getAshOutput());
        text(ashInput, value.getAshInput());
        text(udlOutput, value.getUdlOutput());
        text(udlInput, value.getUdlInput());
        text(ldlOutput, value.getLdlOutput());
        text(ldlInput, value.getLdlInput());
        text(achmOutput, value.getAchmOutput());
        select(achmInput, value.getAchmInput());
        text(acousticModeOutput, value.getAcousticModeOutput());
        select(acousticModeInput, value.getAcousticModeInput());
        text(attackModeOutput, value.getAttackModeOutput());
        select(attackModeInput, value.getAttackModeInput());
        text(wakeSensOutput, value.getWakeSensOutput());
        select(wakeSensInput, value.getWakeSensInput());
        text(fuseOutput, value.getFuseOutput());
        select(fuseInput, value.getFuseInput());
        text(homeEnabOutput, value.getHomeEnabOutput());
        select(homeEnabInput, value.getHomeEnabInput());
        text(intGuideModeOutput, value.getIntGuideModeOutput());
        select(intGuideModeInput, value.getIntGuideModeInput());
        text(torpedoStopOutput, value.getTorpedoStopOutput());
        select(torpedoStopInput, value.getTorpedoStopInput());
        text(homingContactOutput, value.getHomingContactOutput());
        text(batteryVoltageOutput, value.getBatteryVoltageOutput());
        text(motorCurrentOutput, value.getMotorCurrentOutput());
        text(motorCurrentInput, value.getMotorCurrentInput());
        text(focRecapOutput, value.getFocRecapOutput());
        text(focRecapInput, value.getFocRecapInput());
        text(binPressureOutput, value.getBinPressureOutput());
        text(binPressureInput, value.getBinPressureInput());
        text(acchmEchoOutput, value.getAcchmEchoOutput());
        text(acchmEchoInput, value.getAcchmEchoInput());
    }

    /** The text now in the torpedo-parameter cells. */
    public TorpedoParameters readTorpedoParameters() {
        TorpedoParameters value = new TorpedoParameters();
        value.setEnableDistOutput(enableDistOutput.getText());
        value.setEnableDistInput(enableDistInput.getText());
        value.setSaPatternOutput(saPatternOutput.getText());
        value.setSaPatternInput(selected(saPatternInput));
        value.setSaWidthOutput(saWidthOutput.getText());
        value.setSaWidthInput(saWidthInput.getText());
        value.setSaLengthOutput(saLengthOutput.getText());
        value.setSaLengthInput(saLengthInput.getText());
        value.setAshOutput(ashOutput.getText());
        value.setAshInput(ashInput.getText());
        value.setUdlOutput(udlOutput.getText());
        value.setUdlInput(udlInput.getText());
        value.setLdlOutput(ldlOutput.getText());
        value.setLdlInput(ldlInput.getText());
        value.setAchmOutput(achmOutput.getText());
        value.setAchmInput(selected(achmInput));
        value.setAcousticModeOutput(acousticModeOutput.getText());
        value.setAcousticModeInput(selected(acousticModeInput));
        value.setAttackModeOutput(attackModeOutput.getText());
        value.setAttackModeInput(selected(attackModeInput));
        value.setWakeSensOutput(wakeSensOutput.getText());
        value.setWakeSensInput(selected(wakeSensInput));
        value.setFuseOutput(fuseOutput.getText());
        value.setFuseInput(selected(fuseInput));
        value.setHomeEnabOutput(homeEnabOutput.getText());
        value.setHomeEnabInput(selected(homeEnabInput));
        value.setIntGuideModeOutput(intGuideModeOutput.getText());
        value.setIntGuideModeInput(selected(intGuideModeInput));
        value.setTorpedoStopOutput(torpedoStopOutput.getText());
        value.setTorpedoStopInput(selected(torpedoStopInput));
        value.setHomingContactOutput(homingContactOutput.getText());
        value.setBatteryVoltageOutput(batteryVoltageOutput.getText());
        value.setMotorCurrentOutput(motorCurrentOutput.getText());
        value.setMotorCurrentInput(motorCurrentInput.getText());
        value.setFocRecapOutput(focRecapOutput.getText());
        value.setFocRecapInput(focRecapInput.getText());
        value.setBinPressureOutput(binPressureOutput.getText());
        value.setBinPressureInput(binPressureInput.getText());
        value.setAcchmEchoOutput(acchmEchoOutput.getText());
        value.setAcchmEchoInput(acchmEchoInput.getText());
        return value;
    }

    /** 01 through 08. A single digit is the same tube. Anything else is -1. */
    private static int tubeIndex(String tube) {
        if (tube == null) {
            return -1;
        }
        String key = tube.trim();
        if (key.length() == 1) {
            key = "0" + key;
        }
        for (int i = 0; i < TUBE_NAMES.length; i++) {
            if (TUBE_NAMES[i].equals(key)) {
                return i;
            }
        }
        return -1;
    }

    /** Writes the text. Null becomes an empty box. */
    private static void text(JTextField field, String value) {
        field.setText(value == null ? "" : value);
    }

    /** Selects that row. A blank clears the selection. An unknown word is added so the load still shows. */
    private static void select(JComboBox box, String value) {
        if (value == null || value.trim().length() == 0) {
            box.setSelectedIndex(-1);
            return;
        }
        String word = value.trim();
        for (int i = 0; i < box.getItemCount(); i++) {
            Object item = box.getItemAt(i);
            if (item != null && word.equals(item.toString())) {
                box.setSelectedIndex(i);
                return;
            }
        }
        box.addItem(word);
        box.setSelectedItem(word);
    }

    /** The selected row, or an empty string. */
    private static String selected(JComboBox box) {
        Object item = box.getSelectedItem();
        return item == null ? "" : item.toString();
    }

    /** One tube. Left bars are output. White boxes on the right are input. */
    private JPanel trajectoryForm(int index) {
        rt[index] = readout("0:0:0");
        maxRt[index] = whiteBox();
        wtb[index] = readout("");
        tthb[index] = readout("");
        ttvb[index] = whiteBox();
        wr[index] = readout("");
        apfDtn[index] = whiteBox();
        achm[index] = readout("");
        ndb[index] = readout("");
        lat[index] = readout("");
        lon[index] = whiteBox();
        ttr[index] = readout("");
        wtr[index] = whiteBox();
        wCo[index] = readout("");
        wSp[index] = readout("");
        wDp[index] = readout("");
        tgtId[index] = tinyChoice();

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);
        form.setAlignmentX(0f);
        form.add(trajRow(greyBar("RT", rt[index]), sideField("Max RT", maxRt[index])));
        form.add(gap());
        form.add(trajRow(greyBar("WTB", wtb[index]), null));
        form.add(gap());
        form.add(trajRow(greyBar("TTHB", tthb[index]), sideField("TTVB", ttvb[index])));
        form.add(gap());
        form.add(trajRow(greyBar("WR", wr[index]), sideField("ApfDtn", apfDtn[index])));
        form.add(gap());
        form.add(trajRow(greyBar("Achm", achm[index]), null));
        form.add(gap());
        form.add(trajRow(greyBar("NDB", ndb[index]), null));
        form.add(gap());
        form.add(trajRow(greyBar("Lat", lat[index]), sideField("Lon", lon[index])));
        form.add(gap());
        form.add(trajRow(greyBar("TTR", ttr[index]), sideField("WTR", wtr[index])));
        form.add(gap());
        form.add(trajRow(greyBar("WCo", wCo[index]), null));
        form.add(gap());
        form.add(trajRow(greyBar("WSp", wSp[index]), null));
        form.add(gap());
        form.add(trajRow(greyBar("WDp", wDp[index]), null));
        form.add(gap());
        form.add(trajRow(greyBar("TGT ID", tgtId[index]), sendBox()));
        return form;
    }

    /** Two trajectory cells on one row. */
    private static JPanel trajRow(JComponent left, JComponent right) {
        JPanel line = new JPanel(new GridLayout(1, 2, 6, 0));
        line.setOpaque(false);
        line.setPreferredSize(new Dimension(280, PARAM_ROW));
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, PARAM_ROW));
        line.setAlignmentX(0f);
        line.add(left == null ? spacer() : left);
        line.add(right == null ? spacer() : right);
        return line;
    }

    /** An empty cell in the trajectory grid. */
    private static JPanel spacer() {
        JPanel blank = new JPanel();
        blank.setOpaque(false);
        return blank;
    }

    /** Grey output bar. value sits at the right when the row shows one. */
    private static JPanel greyBar(String name, JComponent value) {
        JLabel label = new JLabel(name);
        label.setForeground(INK);
        label.setFont(new Font("Dialog", Font.PLAIN, 11));
        label.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 4));
        JPanel bar = new JPanel(new BorderLayout(4, 0));
        bar.setBackground(OUTPUT_BG);
        bar.setOpaque(true);
        bar.setBorder(BorderFactory.createLineBorder(BOX_LINE));
        bar.add(label, BorderLayout.WEST);
        if (value != null) {
            bar.add(value, BorderLayout.EAST);
        }
        return bar;
    }

    /** A grey value that this form does not edit. */
    private static JTextField readout(String text) {
        JTextField field = new JTextField(text);
        field.setEditable(false);
        field.setFont(new Font("Dialog", Font.PLAIN, 11));
        field.setBackground(new Color(210, 210, 210));
        field.setForeground(INK);
        field.setBorder(BorderFactory.createLineBorder(BOX_LINE));
        field.setPreferredSize(new Dimension(52, PARAM_ROW - 6));
        return field;
    }

    /** A side-column label and its input. */
    private static JPanel sideField(String name, JComponent input) {
        JLabel label = new JLabel(name);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Dialog", Font.PLAIN, 11));
        label.setPreferredSize(new Dimension(52, PARAM_ROW));
        JPanel line = new JPanel(new BorderLayout(4, 0));
        line.setOpaque(false);
        line.add(label, BorderLayout.WEST);
        line.add(input, BorderLayout.CENTER);
        return line;
    }

    /** An empty white input. */
    private static JTextField whiteBox() {
        JTextField field = new JTextField();
        field.setFont(new Font("Dialog", Font.PLAIN, 11));
        field.setBackground(Color.WHITE);
        field.setForeground(INK);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BOX_LINE),
            BorderFactory.createEmptyBorder(0, 4, 0, 4)));
        return field;
    }

    /** A small drop-down used in the side column. */
    private static JComboBox tinyChoice() {
        JComboBox box = new JComboBox(new String[] {""});
        box.setFont(new Font("Dialog", Font.PLAIN, 11));
        box.setBackground(Color.WHITE);
        box.setForeground(INK);
        box.setPreferredSize(new Dimension(56, PARAM_ROW - 6));
        return box;
    }

    /** The send control beside a trajectory field. */
    private static JPanel sendBox() {
        JLabel send = new JLabel("Send", SwingConstants.CENTER);
        send.setForeground(Color.WHITE);
        send.setFont(new Font("Dialog", Font.PLAIN, 12));
        JPanel hold = new JPanel(new BorderLayout());
        hold.setBackground(SEND);
        hold.setOpaque(true);
        hold.setBorder(BorderFactory.createLineBorder(BOX_LINE));
        hold.setPreferredSize(new Dimension(72, PARAM_ROW));
        hold.add(send, BorderLayout.CENTER);
        JPanel align = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        align.setOpaque(false);
        align.add(hold);
        return align;
    }

    /**
     * Torpedo Parameters. Grey cells are the output and stay disabled.
     * White cells are the input. A choice cell uses the command list.
     */
    private JPanel torpedoParameters() {
        enableDistOutput = outputValue();
        enableDistInput = inputField();
        saPatternOutput = outputValue();
        saPatternInput = combo(new String[] {"Auto", "SP1", "SP2", "SP3", "SP4", "SP5", "SP6"}, "Auto");
        saWidthOutput = outputValue();
        saWidthInput = inputField();
        saLengthOutput = outputValue();
        saLengthInput = inputField();
        ashOutput = outputValue();
        ashInput = inputField();
        udlOutput = outputValue();
        udlInput = inputField();
        ldlOutput = outputValue();
        ldlInput = inputField();
        achmOutput = outputValue();
        achmInput = combo(new String[] {"Acoustic", "wake"}, "Acoustic");
        acousticModeOutput = outputValue();
        acousticModeInput = combo(new String[] {"Simultaneous", "Passive"}, "Simultaneous");
        attackModeOutput = outputValue();
        attackModeInput = combo(new String[] {"Sub Surface", "Surface"}, "Sub Surface");
        wakeSensOutput = outputValue();
        wakeSensInput = combo(new String[] {"ON", "OFF"}, "OFF");
        fuseOutput = outputValue();
        fuseInput = combo(new String[] {"Auto", "ON", "OFF"}, "Auto");
        homeEnabOutput = outputValue();
        homeEnabInput = combo(new String[] {"ON", "OFF"}, "ON");
        intGuideModeOutput = outputValue();
        intGuideModeInput = combo(new String[] {"Auto", "Pursuit", "PN"}, "Auto");
        torpedoStopOutput = outputValue();
        torpedoStopInput = combo(new String[] {"Running", "E Stop", "Stop"}, "Stop");
        homingContactOutput = outputValue();
        batteryVoltageOutput = outputValue();
        motorCurrentOutput = outputValue();
        motorCurrentInput = inputField();
        focRecapOutput = outputValue();
        focRecapInput = inputField();
        binPressureOutput = outputValue();
        binPressureInput = inputField();
        acchmEchoOutput = outputValue();
        acchmEchoInput = inputField();

        JPanel table = new JPanel();
        table.setLayout(new BoxLayout(table, BoxLayout.Y_AXIS));
        table.setBackground(GRID);
        table.setOpaque(true);
        table.setAlignmentX(0f);
        table.add(paramLine("Enable Dist", outputCell(enableDistOutput), enableDistInput));
        table.add(paramLine("SA Pattern", outputCell(saPatternOutput), comboCell(saPatternInput)));
        table.add(paramLine("SA Width", outputCell(saWidthOutput), saWidthInput));
        table.add(paramLine("SA Length", outputCell(saLengthOutput), saLengthInput));
        table.add(paramLine("ASH", outputCell(ashOutput), ashInput));
        table.add(paramLine("UDL", outputCell(udlOutput), udlInput));
        table.add(paramLine("LDL", outputCell(ldlOutput), ldlInput));
        table.add(paramLine("ACHM", outputCell(achmOutput), comboCell(achmInput)));
        table.add(paramLine("Acoustic Mode", outputCell(acousticModeOutput), comboCell(acousticModeInput)));
        table.add(paramLine("Attack Mode", outputCell(attackModeOutput), comboCell(attackModeInput)));
        table.add(paramLine("Wake Sens", outputCell(wakeSensOutput), comboCell(wakeSensInput)));
        table.add(paramLine("Fuse", outputCell(fuseOutput), comboCell(fuseInput)));
        table.add(paramLine("Home Enab", outputCell(homeEnabOutput), comboCell(homeEnabInput)));
        table.add(paramLine("Int Guide Mode", outputCell(intGuideModeOutput), comboCell(intGuideModeInput)));
        table.add(paramLine("Torpedo Stop", outputCell(torpedoStopOutput), comboCell(torpedoStopInput)));
        table.add(paramLine("Homing Contact", outputBadge("P Mod A"), outputCell(homingContactOutput)));
        table.add(paramLine("Battery Voltage", outputBadge("P Mod B"), outputCell(batteryVoltageOutput)));
        table.add(paramLine("Motor Current", outputCell(motorCurrentOutput), motorCurrentInput));
        table.add(paramLine("FOC Recap", outputCell(focRecapOutput), focRecapInput));
        table.add(paramLine("Bin Pressure", outputCell(binPressureOutput), binPressureInput));
        table.add(paramLine("ACCHM Echo", outputCell(acchmEchoOutput), acchmEchoInput));
        table.add(sendLine());
        return table;
    }

    /** Label, grey output, white input. */
    private static JPanel paramLine(String name, JComponent output, JComponent input) {
        JPanel values = new JPanel(new GridLayout(1, 2, 2, 0));
        values.setOpaque(false);
        values.add(output);
        values.add(input);
        return paramRow(name, values);
    }

    /** The send control on a torpedo-parameter row. */
    private static JPanel sendLine() {
        JLabel send = new JLabel("Send", SwingConstants.CENTER);
        send.setForeground(Color.WHITE);
        send.setFont(new Font("Dialog", Font.PLAIN, 12));
        JPanel hold = new JPanel(new BorderLayout());
        hold.setBackground(SEND);
        hold.setOpaque(true);
        hold.setBorder(BorderFactory.createLineBorder(BOX_LINE));
        hold.add(send, BorderLayout.CENTER);
        return paramRow("Wire Guidance Mode", hold);
    }

    /** One parameter name and its values. */
    private static JPanel paramRow(String name, JComponent values) {
        JPanel line = new JPanel(new BorderLayout(1, 0));
        line.setOpaque(false);
        line.setPreferredSize(new Dimension(280, PARAM_ROW));
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, PARAM_ROW));
        line.setAlignmentX(0f);
        line.add(nameCell(name), BorderLayout.WEST);
        line.add(values, BorderLayout.CENTER);
        return line;
    }

    /** The parameter name cell. */
    private static JPanel nameCell(String name) {
        JLabel label = new JLabel(name);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Dialog", Font.PLAIN, 11));
        label.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 4));
        JPanel cell = new JPanel(new BorderLayout());
        cell.setBackground(LABEL_BG);
        cell.setOpaque(true);
        cell.setPreferredSize(new Dimension(118, PARAM_ROW));
        cell.add(label, BorderLayout.CENTER);
        return cell;
    }

    /** Grey output text. The cell paints the background. The field only holds the words. */
    private static JTextField outputValue() {
        JTextField field = new JTextField();
        field.setEditable(false);
        field.setOpaque(false);
        field.setFont(new Font("Dialog", Font.PLAIN, 11));
        field.setForeground(INK);
        field.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
        field.setHorizontalAlignment(SwingConstants.RIGHT);
        return field;
    }

    /** Grey output. It stays disabled until a launch fills it. */
    private static JPanel outputCell(JTextField field) {
        JPanel cell = new JPanel(new BorderLayout());
        cell.setBackground(OUTPUT_BG);
        cell.setOpaque(true);
        cell.setBorder(BorderFactory.createLineBorder(BOX_LINE));
        cell.add(field, BorderLayout.CENTER);
        return cell;
    }

    /** The coloured output value. */
    private static JPanel outputBadge(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Dialog", Font.PLAIN, 11));
        JPanel cell = new JPanel(new BorderLayout());
        cell.setBackground(INK);
        cell.setOpaque(true);
        cell.setBorder(BorderFactory.createLineBorder(BOX_LINE));
        cell.add(label, BorderLayout.CENTER);
        return cell;
    }

    /** White input. Digits and one decimal point. */
    private static JTextField inputField() {
        JTextField field = Mono.number(4);
        field.setFont(new Font("Dialog", Font.PLAIN, 11));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BOX_LINE),
            BorderFactory.createEmptyBorder(0, 4, 0, 4)));
        return field;
    }

    /** A drop-down with one row selected. */
    private static JComboBox combo(String[] items, String selected) {
        JComboBox box = new JComboBox(items);
        box.setSelectedItem(selected);
        box.setFont(new Font("Dialog", Font.PLAIN, 11));
        box.setBackground(Color.WHITE);
        box.setForeground(INK);
        return box;
    }

    /** The white shell around a drop-down input. */
    private static JPanel comboCell(JComboBox box) {
        JPanel shell = new JPanel(new BorderLayout());
        shell.setBackground(Color.WHITE);
        shell.setOpaque(true);
        shell.setBorder(BorderFactory.createLineBorder(BOX_LINE));
        shell.add(box, BorderLayout.CENTER);
        return shell;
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
