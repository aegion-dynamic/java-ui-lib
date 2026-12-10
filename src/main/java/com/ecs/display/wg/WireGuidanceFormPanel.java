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
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;

import com.ecs.display.form.Choice;
import com.ecs.display.form.Mono;
import com.ecs.display.model.AcousticHeadMode;
import com.ecs.display.model.AcousticMode;
import com.ecs.display.model.OnOff;
import com.ecs.display.model.TargetType;
import com.ecs.display.model.TorpedoParameters;
import com.ecs.display.model.TorpedoSearchPattern;
import com.ecs.display.model.Trajectory;

/**
 * Wire guidance forms, as one panel.
 * Torpedo Trajectory (tubes 01 through 08) and Torpedo Parameters.
 * Add this panel to a layout. Call apply and read on it.
 * The body scrolls when the slot is shorter than the fields.
 * {@link WgView} shows this same panel in its right column.
 */
public class WireGuidanceFormPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color CYAN = new Color(0, 206, 209);
    private static final Color INK = new Color(16, 18, 20);
    private static final Color LABEL_BG = new Color(58, 58, 62);
    private static final Color OUTPUT_BG = new Color(176, 176, 176);
    private static final Color GRID = new Color(96, 96, 100);
    private static final Color BOX_LINE = new Color(120, 120, 124);
    private static final Color SEND = new Color(32, 148, 232);
    private static final int ROW = 26;
    private static final int PARAM_ROW = 22;
    private static final String[] TUBE_NAMES = {"01", "02", "03", "04", "05", "06", "07", "08"};

    private JLabel trajectoryTitle;
    private JComponent trajectoryBlock;
    private CardLayout trajectoryCards;
    private JPanel trajectoryDeck;
    private JComboBox trajectoryTubes;
    private boolean choosingTube;
    private boolean filling;
    private final List trajectorySendListeners = new ArrayList();
    private final List parametersSendListeners = new ArrayList();
    private JComponent torpedoParametersBody;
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
    private final JTextField[] wCoOutput = new JTextField[TUBE_NAMES.length];
    private final JTextField[] wSpOutput = new JTextField[TUBE_NAMES.length];
    private final JTextField[] wDpOutput = new JTextField[TUBE_NAMES.length];
    private final JTextField[] wCo = new JTextField[TUBE_NAMES.length];
    private final JTextField[] wSp = new JTextField[TUBE_NAMES.length];
    private final JTextField[] wDp = new JTextField[TUBE_NAMES.length];
    private final JComboBox[] tgtId = new JComboBox[TUBE_NAMES.length];
    private JTextField enableDistOutput;
    private JTextField enableDistInput;
    private JComboBox saPatternOutput;
    private JComboBox saPatternInput;
    private JTextField saWidthOutput;
    private JTextField saWidthInput;
    private JTextField saLengthOutput;
    private JTextField saLengthInput;
    private JComboBox ashOutput;
    private JComboBox ashInput;
    private JTextField udlOutput;
    private JTextField udlInput;
    private JTextField ldlOutput;
    private JTextField ldlInput;
    private JComboBox achmOutput;
    private JComboBox achmInput;
    private JComboBox acousticModeOutput;
    private JComboBox acousticModeInput;
    private JComboBox attackModeOutput;
    private JComboBox attackModeInput;
    private JComboBox wakeSensOutput;
    private JComboBox wakeSensInput;
    private JComboBox fuseOutput;
    private JComboBox fuseInput;
    private JComboBox homeEnabOutput;
    private JComboBox homeEnabInput;
    private JComboBox intGuideModeOutput;
    private JComboBox intGuideModeInput;
    private JComboBox torpedoStopOutput;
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

    public WireGuidanceFormPanel() {
        super(new BorderLayout());
        setOpaque(false);
        setAlignmentX(0f);
        FormBody body = new FormBody();
        body.add(trajectorySection());
        body.add(gap());
        torpedoParametersBody = torpedoParameters();
        body.add(section("Torpedo Parameters", torpedoParametersBody, false));
        add(scroller(body), BorderLayout.CENTER);
    }

    /** Only as tall as the open sections. Extra room stays below the last bar. */
    public Dimension getMaximumSize() {
        Dimension preferred = getPreferredSize();
        return new Dimension(Integer.MAX_VALUE, preferred.height);
    }

    /** Scrolls up and down. No sideways bar. */
    private static JScrollPane scroller(FormBody body) {
        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setAlignmentX(0f);
        return scroll;
    }

    /** Replace the body under Torpedo Trajectory. The cyan bar stays. */
    public void setTrajectory(JComponent next) {
        trajectoryBlock = swap(trajectoryBlock, next);
    }

    /** Replace the body under Torpedo Parameters. The cyan bar stays. */
    public void setTorpedoParameters(JComponent next) {
        torpedoParametersBody = swap(torpedoParametersBody, next);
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
        packOpenSections();
        choosingTube = false;
    }

    /** Runs when the user picks another tube. The command is not the tube. Call getSelectedTube. */
    public void addTubeListener(ActionListener listener) {
        trajectoryTubes.addActionListener(listener);
    }

    /** Runs when Send is clicked beside TGT ID. The command is "trajectory-send". */
    public void addTrajectorySendListener(ActionListener listener) {
        if (listener != null) {
            trajectorySendListeners.add(listener);
        }
    }

    /** Runs when Send is clicked on the parameter table. The command is "parameters-send". */
    public void addParametersSendListener(ActionListener listener) {
        if (listener != null) {
            parametersSendListeners.add(listener);
        }
    }

    /** True while showTube or apply is writing the boxes. Listeners should return. */
    public boolean isFilling() {
        return filling || choosingTube;
    }

    /** Blank one tube. "02" and "2" are the same tube. The visible tube does not change. */
    public void clearTrajectory(String tube) {
        applyTrajectory(tube, new Trajectory());
    }

    /** Blank every torpedo-parameter cell. */
    public void clearTorpedoParameters() {
        applyTorpedoParameters(new TorpedoParameters());
    }

    /** Drop the cached height so the column closes up around the open bars. */
    private void packOpenSections() {
        invalidate();
        Container column = getParent();
        if (column == null) {
            revalidate();
            repaint();
            return;
        }
        column.invalidate();
        column.revalidate();
        column.repaint();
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
        filling = true;
        try {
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
            text(wCoOutput[index], value.getWCoOutput());
            text(wSpOutput[index], value.getWSpOutput());
            text(wDpOutput[index], value.getWDpOutput());
            text(wCo[index], value.getWCo());
            text(wSp[index], value.getWSp());
            text(wDp[index], value.getWDp());
            select(tgtId[index], value.getTgtId());
        } finally {
            filling = false;
        }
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
        value.setWCoOutput(wCoOutput[index].getText());
        value.setWSpOutput(wSpOutput[index].getText());
        value.setWDpOutput(wDpOutput[index].getText());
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
        filling = true;
        try {
            text(enableDistOutput, value.getEnableDistOutput());
            text(enableDistInput, value.getEnableDistInput());
            Choice.select(saPatternOutput, value.getSaPatternOutput());
            Choice.select(saPatternInput, value.getSaPatternInput());
            text(saWidthOutput, value.getSaWidthOutput());
            text(saWidthInput, value.getSaWidthInput());
            text(saLengthOutput, value.getSaLengthOutput());
            text(saLengthInput, value.getSaLengthInput());
            Choice.select(ashOutput, value.getAshOutput());
            Choice.select(ashInput, value.getAshInput());
            text(udlOutput, value.getUdlOutput());
            text(udlInput, value.getUdlInput());
            text(ldlOutput, value.getLdlOutput());
            text(ldlInput, value.getLdlInput());
            Choice.select(achmOutput, value.getAchmOutput());
            Choice.select(achmInput, value.getAchmInput());
            Choice.select(acousticModeOutput, value.getAcousticModeOutput());
            Choice.select(acousticModeInput, value.getAcousticModeInput());
            Choice.select(attackModeOutput, value.getAttackModeOutput());
            Choice.select(attackModeInput, value.getAttackModeInput());
            Choice.select(wakeSensOutput, value.getWakeSensOutput());
            Choice.select(wakeSensInput, value.getWakeSensInput());
            Choice.select(fuseOutput, value.getFuseOutput());
            Choice.select(fuseInput, value.getFuseInput());
            Choice.select(homeEnabOutput, value.getHomeEnabOutput());
            Choice.select(homeEnabInput, value.getHomeEnabInput());
            Choice.select(intGuideModeOutput, value.getIntGuideModeOutput());
            Choice.select(intGuideModeInput, value.getIntGuideModeInput());
            Choice.select(torpedoStopOutput, value.getTorpedoStopOutput());
            Choice.select(torpedoStopInput, value.getTorpedoStopInput());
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
        } finally {
            filling = false;
        }
    }

    /** The text now in the torpedo-parameter cells. */
    public TorpedoParameters readTorpedoParameters() {
        TorpedoParameters value = new TorpedoParameters();
        value.setEnableDistOutput(enableDistOutput.getText());
        value.setEnableDistInput(enableDistInput.getText());
        value.setSaPatternOutput(selected(saPatternOutput));
        value.setSaPatternInput(selected(saPatternInput));
        value.setSaWidthOutput(saWidthOutput.getText());
        value.setSaWidthInput(saWidthInput.getText());
        value.setSaLengthOutput(saLengthOutput.getText());
        value.setSaLengthInput(saLengthInput.getText());
        value.setAshOutput(selected(ashOutput));
        value.setAshInput(selected(ashInput));
        value.setUdlOutput(udlOutput.getText());
        value.setUdlInput(udlInput.getText());
        value.setLdlOutput(ldlOutput.getText());
        value.setLdlInput(ldlInput.getText());
        value.setAchmOutput(selected(achmOutput));
        value.setAchmInput(selected(achmInput));
        value.setAcousticModeOutput(selected(acousticModeOutput));
        value.setAcousticModeInput(selected(acousticModeInput));
        value.setAttackModeOutput(selected(attackModeOutput));
        value.setAttackModeInput(selected(attackModeInput));
        value.setWakeSensOutput(selected(wakeSensOutput));
        value.setWakeSensInput(selected(wakeSensInput));
        value.setFuseOutput(selected(fuseOutput));
        value.setFuseInput(selected(fuseInput));
        value.setHomeEnabOutput(selected(homeEnabOutput));
        value.setHomeEnabInput(selected(homeEnabInput));
        value.setIntGuideModeOutput(selected(intGuideModeOutput));
        value.setIntGuideModeInput(selected(intGuideModeInput));
        value.setTorpedoStopOutput(selected(torpedoStopOutput));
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
        block.setVisible(true);
        MouseAdapter toggle = new MouseAdapter() {
            /** Hides this panel. */
            public void mousePressed(MouseEvent event) {
                block.setVisible(!block.isVisible());
                packOpenSections();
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

    /** The selected drop-down row, or null. */
    private static Object chosen(JComboBox box) {
        return box.getSelectedItem();
    }

    /** The selected row as text, or an empty string. */
    private static String selected(JComboBox box) {
        Object item = chosen(box);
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
        wCoOutput[index] = readout("");
        wSpOutput[index] = readout("");
        wDpOutput[index] = readout("");
        wCo[index] = whiteBox();
        wSp[index] = whiteBox();
        wDp[index] = whiteBox();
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
        form.add(trajRow(greyBar("WCo", wCoOutput[index]), sideField("WCo", wCo[index])));
        form.add(gap());
        form.add(trajRow(greyBar("WSp", wSpOutput[index]), sideField("WSp", wSp[index])));
        form.add(gap());
        form.add(trajRow(greyBar("WDp", wDpOutput[index]), sideField("WDp", wDp[index])));
        form.add(gap());
        form.add(trajRow(greyBar("TGT ID", tgtId[index]), sendBox(trajectorySendListeners, "trajectory-send")));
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

    /** The send control beside a trajectory field. A click runs every listener. */
    private static JPanel sendBox(List listeners, String command) {
        JLabel send = new JLabel("Send", SwingConstants.CENTER);
        send.setForeground(Color.WHITE);
        send.setFont(new Font("Dialog", Font.PLAIN, 12));
        JPanel hold = new JPanel(new BorderLayout());
        hold.setBackground(SEND);
        hold.setOpaque(true);
        hold.setBorder(BorderFactory.createLineBorder(BOX_LINE));
        hold.setPreferredSize(new Dimension(72, PARAM_ROW));
        hold.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        hold.add(send, BorderLayout.CENTER);
        listenForSend(hold, listeners, command);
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
        saPatternOutput = outputChoice(TorpedoSearchPattern.values());
        saPatternInput = inputChoice(TorpedoSearchPattern.values(), TorpedoSearchPattern.AUTO);
        saWidthOutput = outputValue();
        saWidthInput = inputField();
        saLengthOutput = outputValue();
        saLengthInput = inputField();
        ashOutput = outputChoice(OnOff.values());
        ashInput = inputChoice(OnOff.values(), OnOff.OFF);
        udlOutput = outputValue();
        udlInput = inputField();
        ldlOutput = outputValue();
        ldlInput = inputField();
        achmOutput = outputChoice(AcousticHeadMode.values());
        achmInput = inputChoice(AcousticHeadMode.values(), AcousticHeadMode.SIMULTANEOUS);
        acousticModeOutput = outputChoice(AcousticMode.values());
        acousticModeInput = inputChoice(AcousticMode.values(), AcousticMode.ACTIVE);
        attackModeOutput = outputChoice(TargetType.values());
        attackModeInput = inputChoice(TargetType.values(), TargetType.SUB_SURFACE);
        wakeSensOutput = outputChoice(OnOff.values());
        wakeSensInput = inputChoice(OnOff.values(), OnOff.OFF);
        fuseOutput = outputChoice(OnOff.values());
        fuseInput = inputChoice(OnOff.values(), OnOff.OFF);
        homeEnabOutput = outputChoice(OnOff.values());
        homeEnabInput = inputChoice(OnOff.values(), OnOff.ON);
        String[] guideModes = new String[] {"Auto", "Pursuit", "PN"};
        intGuideModeOutput = outputChoice(guideModes);
        intGuideModeInput = inputChoice(guideModes, "Auto");
        String[] stopStates = new String[] {"Running", "E Stop", "Stop"};
        torpedoStopOutput = outputChoice(stopStates);
        torpedoStopInput = inputChoice(stopStates, "Stop");
        homingContactOutput = outputValue();
        batteryVoltageOutput = outputValue();
        motorCurrentOutput = outputValue();
        motorCurrentInput = outputValue();
        focRecapOutput = outputValue();
        focRecapInput = outputValue();
        binPressureOutput = outputValue();
        binPressureInput = outputValue();
        acchmEchoOutput = outputValue();
        acchmEchoInput = outputValue();

        JPanel table = new JPanel();
        table.setLayout(new BoxLayout(table, BoxLayout.Y_AXIS));
        table.setBackground(GRID);
        table.setOpaque(true);
        table.setAlignmentX(0f);
        table.add(paramLine("Enable Dist", outputCell(enableDistOutput), enableDistInput));
        table.add(paramLine("SA Pattern", outputCell(saPatternOutput), comboCell(saPatternInput)));
        table.add(paramLine("SA Width", outputCell(saWidthOutput), saWidthInput));
        table.add(paramLine("SA Length", outputCell(saLengthOutput), saLengthInput));
        table.add(paramLine("ASH", outputCell(ashOutput), comboCell(ashInput)));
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
        table.add(paramLine("Homing Contact", greyWord("P Mod A"), outputCell(homingContactOutput)));
        table.add(paramLine("Battery Voltage", greyWord("P Mod B"), outputCell(batteryVoltageOutput)));
        table.add(paramLine("Motor Current", outputCell(motorCurrentOutput), outputCell(motorCurrentInput)));
        table.add(paramLine("FOC Recap", outputCell(focRecapOutput), outputCell(focRecapInput)));
        table.add(paramLine("Bin Pressure", outputCell(binPressureOutput), outputCell(binPressureInput)));
        table.add(paramLine("ACCHM Echo", outputCell(acchmEchoOutput), outputCell(acchmEchoInput)));
        table.add(sendLine(parametersSendListeners, "parameters-send"));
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

    /** The send control on a torpedo-parameter row. A click runs every listener. */
    private static JPanel sendLine(List listeners, String command) {
        JLabel send = new JLabel("Send", SwingConstants.CENTER);
        send.setForeground(Color.WHITE);
        send.setFont(new Font("Dialog", Font.PLAIN, 12));
        JPanel hold = new JPanel(new BorderLayout());
        hold.setBackground(SEND);
        hold.setOpaque(true);
        hold.setBorder(BorderFactory.createLineBorder(BOX_LINE));
        hold.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        hold.add(send, BorderLayout.CENTER);
        listenForSend(hold, listeners, command);
        return paramRow("Wire Guidance Mode", hold);
    }

    /** A click on this control, or on the word inside it, runs the listeners. */
    private static void listenForSend(final JComponent hold, final List listeners, final String command) {
        MouseAdapter click = new MouseAdapter() {
            /** Runs when Send is clicked. */
            public void mousePressed(MouseEvent event) {
                ActionEvent sent = new ActionEvent(hold, ActionEvent.ACTION_PERFORMED, command);
                for (int i = 0; i < listeners.size(); i++) {
                    ActionListener listener = (ActionListener) listeners.get(i);
                    listener.actionPerformed(sent);
                }
            }
        };
        listen(hold, click);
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
    private static JPanel outputCell(JComponent field) {
        JPanel cell = new JPanel(new BorderLayout());
        cell.setBackground(OUTPUT_BG);
        cell.setOpaque(true);
        cell.setBorder(BorderFactory.createLineBorder(BOX_LINE));
        cell.add(field, BorderLayout.CENTER);
        return cell;
    }

    /** A grey cell that shows a fixed word and does not take a value. */
    private static JPanel greyWord(String text) {
        JTextField field = outputValue();
        field.setText(text);
        field.setHorizontalAlignment(SwingConstants.CENTER);
        return outputCell(field);
    }

    /** Drop-down of these rows. Nothing is selected until {@link Choice#select} loads one. */
    private static JComboBox choiceBox(Object[] items) {
        JComboBox box = Mono.combo(items);
        box.setFont(new Font("Dialog", Font.PLAIN, 11));
        box.setSelectedIndex(-1);
        return box;
    }

    /** Grey output drop-down. Same rows as the input beside it. It stays disabled. */
    private static JComboBox outputChoice(Object[] items) {
        JComboBox box = choiceBox(items);
        box.setEnabled(false);
        return box;
    }

    /** White input drop-down. The named row starts selected. */
    private static JComboBox inputChoice(Object[] items, Object selected) {
        JComboBox box = choiceBox(items);
        Choice.select(box, selected);
        return box;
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

    /** The white shell around a drop-down input. */
    private static JPanel comboCell(JComboBox box) {
        JPanel shell = new JPanel(new BorderLayout());
        shell.setBackground(Color.WHITE);
        shell.setOpaque(true);
        shell.setBorder(BorderFactory.createLineBorder(BOX_LINE));
        shell.add(box, BorderLayout.CENTER);
        return shell;
    }

    /** A cyan bar that opens and closes the rows under it. */
    private JPanel section(String title, final JComponent block, boolean open) {
        block.setVisible(open);
        JPanel header = band(title);
        header.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        MouseAdapter toggle = new MouseAdapter() {
            /** Handles a click on this control. */
            public void mousePressed(MouseEvent event) {
                block.setVisible(!block.isVisible());
                packOpenSections();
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

    /** A coloured strip of text. */
    private static JPanel band(String text) {
        JPanel line = new JPanel(new BorderLayout());
        line.setBackground(CYAN);
        line.setOpaque(true);
        line.setPreferredSize(new Dimension(280, ROW));
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, ROW));
        line.setAlignmentX(0f);
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setForeground(INK);
        label.setFont(new Font("Dialog", Font.PLAIN, 13));
        label.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        line.add(label, BorderLayout.CENTER);
        line.add(arrows(INK), BorderLayout.EAST);
        return line;
    }

    /** The small marks at the ends of a title. */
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
    private static Component gap() {
        return Box.createVerticalStrut(3);
    }

    /** Vertical pile. Uses the width of the scroll pane. */
    private static final class FormBody extends JPanel implements Scrollable {

        private static final long serialVersionUID = 1L;

        FormBody() {
            super();
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setOpaque(false);
            setAlignmentX(0f);
        }

        /** The size the scroll pane uses for this stack. */
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        /** How far one wheel notch scrolls. */
        public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
            return 16;
        }

        /** How far one page scrolls. */
        public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
            return Math.max(16, visible.height - 16);
        }

        /** The stack uses the full width of the scroll pane. */
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        /** The stack keeps its own height. */
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
