package com.ecs.display.eng;

import java.awt.BorderLayout;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import com.ecs.display.form.Block;
import com.ecs.display.form.Choice;
import com.ecs.display.form.FormRow;
import com.ecs.display.form.FormStack;
import com.ecs.display.form.GroupLabel;
import com.ecs.display.form.Mono;
import com.ecs.display.form.OptionGroup;
import com.ecs.display.model.AcousticHeadMode;
import com.ecs.display.model.GuidanceMode;
import com.ecs.display.model.OnOff;
import com.ecs.display.model.TargetType;
import com.ecs.display.model.Engagement;
import com.ecs.display.model.WeaponConfig;
import com.ecs.display.model.WeaponConfigState;

/**
 * Engagement Parameters. This is the screen shown when the window opens.
 * ASH is ON or OFF. Acoustic head mode is Passive, Simultaneous, or Wake.
 * Attack mode and Type are Sub Surface or Surface. Wake Sensor is OFF or ON.
 * Guidance Mode is Bg Rider Out, CCM, or TCCM.
 */
public class EngagementParametersPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JComboBox engm;
    private final JTextField tube;
    private final JTextField engmType;
    private final OptionGroup weapon;
    private final JTextField configName;
    private final JTextField initialSpeed;
    private final JTextField orderedSpeed;
    private final JTextField orderedDepth;
    private final JTextField searchSpeed;
    private final JTextField enbDist;
    private final JTextField safDist;
    private final JTextField udl;
    private final JTextField ldl;
    private final JTextField safetySonarRange;
    private final JComboBox ash;
    private final JTextField maxRd;
    private final JComboBox acousticHeadMode;
    private final JComboBox attackMode;
    private final JComboBox wakeSensor;
    private final JComboBox guidanceMode;
    private final JComboBox type;
    private final JTextField track;
    private final JTextField tb;
    private final JTextField tr;
    private final JTextField tCo;
    private final JTextField tSp;
    private final JTextField atb;
    private final JTextField rb;
    private final JTextField dp;
    private final JTextField lat;
    private final JTextField lng;
    private final JTextField wcse;
    private final JTextField progCse;
    private final JTextField ita;
    private final JTextField wakeEal;
    private final JTextField wakeEalUpper;
    private final JTextField rt;
    private final JTextField maxRt;
    private final JButton cancelButton;
    private boolean filling;
    private JScrollPane formScroll;

    public EngagementParametersPanel() {
        this(false);
    }

    /**
     * displayOnly is the list of engagements.
     * ENGM stays a drop-down of integer ids. Every other field only displays.
     */
    protected EngagementParametersPanel(boolean displayOnly) {
        super(new BorderLayout());
        Mono.paint(this);

        engm = Mono.combo(new String[] {""});
        tube = Mono.number(8);
        engmType = Mono.field(16);
        weapon = new OptionGroup(new String[] {"EHWT WAR", "EHWT EXE"}, 0, 2);
        configName = Mono.field(16);
        initialSpeed = Mono.number(12);
        orderedSpeed = Mono.number(12);
        orderedDepth = Mono.number(12);
        searchSpeed = Mono.number(12);
        enbDist = Mono.number(8);
        safDist = Mono.number(8);
        udl = Mono.number(8);
        ldl = Mono.number(8);
        safetySonarRange = Mono.number(8);
        ash = Mono.combo(new String[] {"OFF", "ON"});
        ash.setSelectedIndex(-1);
        maxRd = Mono.number(12);
        acousticHeadMode = Mono.combo(new String[] {"Passive", "Simultaneous", "Wake"});
        attackMode = Mono.combo(new String[] {"Sub Surface", "Surface"});
        wakeSensor = Mono.combo(new String[] {"OFF", "ON"});
        guidanceMode = Mono.combo(new String[] {"Bg Rider Out", "CCM", "TCCM"});
        type = Mono.combo(new String[] {"Sub Surface", "Surface"});
        type.setSelectedIndex(-1);
        track = Mono.number(8);
        tb = Mono.number(8);
        tr = Mono.number(8);
        tCo = Mono.number(8);
        tSp = Mono.number(8);
        atb = Mono.number(8);
        rb = Mono.number(8);
        dp = Mono.number(8);
        lat = Mono.number(8);
        lng = Mono.number(8);
        wcse = Mono.number(8);
        progCse = Mono.number(8);
        ita = Mono.number(8);
        wakeEal = Mono.number(8);
        wakeEalUpper = Mono.number(8);
        rt = Mono.number(8);
        maxRt = Mono.number(8);
        cancelButton = Mono.button("Cancel");

        formScroll = scroller(form());
        add(formScroll, BorderLayout.CENTER);
        if (displayOnly) {
            lockForDisplay(formScroll);
            JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
            Mono.paint(bar);
            bar.add(cancelButton);
            add(bar, BorderLayout.SOUTH);
        }
        engm.addActionListener(new ActionListener() {
            /** A new engagement id blanks the form so the next apply starts empty. */
            public void actionPerformed(ActionEvent event) {
                if (filling) {
                    return;
                }
                clearDetails();
            }
        });
    }

    /** Lays out every labeled control on this screen. */
    private FormStack form() {
        FormStack form = new FormStack();
        form.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));

        form.add(banner("ENGAGEMENT PARAMETERS"));
        form.add(pad(pair(labeled("ENGM", engm), labeled("Tube", tube))));
        form.add(pad(new FormRow("ENGM Type", engmType)));

        form.add(banner("WEAPON CONFIGURATION"));
        form.add(pad(weapon));
        form.add(pad(new FormRow("CONFIG NAME", configName)));

        form.add(banner("PARAMETER CONFIGURATION"));
        form.add(new GroupLabel("TORPEDO TRAJECTORY"));
        form.add(pad(new FormRow("Initial Speed", initialSpeed)));
        form.add(pad(new FormRow("Ordered Speed", orderedSpeed)));
        form.add(pad(new FormRow("Ordered Depth", orderedDepth)));
        form.add(pad(new FormRow("Search Speed", searchSpeed)));

        form.add(new GroupLabel("SAFTEY PARAMETERS"));
        form.add(pad(pair(labeled("Enab dist (m)", enbDist), labeled("Saf dist (m)", safDist))));
        form.add(pad(pair(labeled("UDL ( M)", udl), labeled("LDL (m)", ldl))));
        form.add(pad(pair(labeled("MAX DIST", maxRd), empty())));

        form.add(new GroupLabel("CAL ENGM PARAMETERS"));
        form.add(pad(pair(labeled("WCse", wcse), labeled("Prog CSe", progCse))));
        form.add(pad(pair(labeled("ITA", ita), labeled("Sonar Range", safetySonarRange))));
        form.add(pad(pair(labeled("Wake EAl", wakeEal), labeled("WAKE EAL", wakeEalUpper))));
        form.add(pad(pair(labeled("RT", rt), labeled("MAX. RT", maxRt))));

        form.add(new GroupLabel("ATTACK PARAMETERS"));
        form.add(pad(new FormRow("Acoustic head mode", acousticHeadMode)));
        form.add(pad(new FormRow("Attack mode", attackMode)));
        form.add(pad(new FormRow("Wake Sensor", wakeSensor)));
        form.add(pad(new FormRow("Guidance Mode", guidanceMode)));

        form.add(banner("TARGET PARAMETERS"));
        form.add(pad(pair(labeled("TRACK", track), labeled("RB", rb))));
        form.add(pad(pair(labeled("TB", tb), labeled("Dp", dp))));
        form.add(pad(pair(labeled("TR", tr), labeled("TCo", tCo))));
        form.add(pad(pair(labeled("TSp", tSp), labeled("Type", type))));
        form.add(pad(pair(labeled("ATB", atb), labeled("Lat", lat))));
        form.add(pad(pair(labeled("Lng", lng), empty())));
        return form;
    }

    /**
     * Copy a weapon configuration onto this screen.
     * Uses only their getters. The struct has no to-methods and no configNameText.
     * Numbers are written as text. Enums are matched to the words already in each box.
     */
    public void applyWeapon(WeaponConfig config) {
        if (config == null) {
            return;
        }
        weapon.setSelected(choiceText(config.getWeapon()));
        configName.setText(nameText(config.getConfigName()));
        text(initialSpeed, numberText(config.getInitialSpeed()));
        text(orderedSpeed, numberText(config.getOrderedSpeed()));
        text(orderedDepth, numberText(config.getOrderedDepth()));
        text(searchSpeed, numberText(config.getSearchSpeed()));
        text(enbDist, numberText(config.getEnbDist()));
        text(udl, numberText(config.getUdl()));
        text(ldl, numberText(config.getLdl()));
        text(safetySonarRange, numberText(config.getAttackSonarRange()));
        Choice.select(ash, config.getAsh());
        text(maxRd, numberText(config.getMaxRd()));
        Choice.select(acousticHeadMode, config.getAcousticHeadMode());
        Choice.select(attackMode, config.getAttackMode());
        Choice.select(wakeSensor, config.getWakeGuidance());
        Choice.select(guidanceMode, config.getGuidanceMode());
    }
    /** ENGM ids already stored. The first id is selected. A value that is not an integer is skipped. */
    public void setEngmIds(String[] ids) {
        filling = true;
        engm.removeAllItems();
        if (ids != null) {
            for (int i = 0; i < ids.length; i++) {
                String id = wholeNumber(ids[i]);
                if (id != null) {
                    engm.addItem(id);
                }
            }
        }
        filling = false;
        if (engm.getItemCount() > 0) {
            engm.setSelectedIndex(0);
        }
    }

    /** The selected ENGM id, or null when the row is blank. */
    public Integer getEngmId() {
        Object item = engm.getSelectedItem();
        if (item == null) {
            return null;
        }
        try {
            return new Integer(Integer.parseInt(item.toString()));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /** The text when it is a whole number, otherwise null. */
    private static String wholeNumber(String text) {
        if (text == null) {
            return null;
        }
        String trimmed = text.trim();
        if (trimmed.length() == 0) {
            return null;
        }
        try {
            return Integer.toString(Integer.parseInt(trimmed));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /** Runs when the user picks another ENGM id. */
    public void addEngmListener(ActionListener listener) {
        engm.addActionListener(listener);
    }

    /** True while setEngmIds or apply is changing the controls. */
    public boolean isFilling() {
        return filling;
    }

    /** The Cancel button on the list screen. */
    public JButton getCancelButton() {
        return cancelButton;
    }

    /**
     * Blank every box except the selected ENGM id.
     * Choosing an engagement id runs this first, so the previous engagement does not stay on screen.
     */
    public void clearDetails() {
        boolean already = filling;
        filling = true;
        engmType.setText("");
        text(tube, "");
        weapon.setSelected("");
        configName.setText("");
        text(initialSpeed, "");
        text(orderedSpeed, "");
        text(orderedDepth, "");
        text(searchSpeed, "");
        text(enbDist, "");
        text(safDist, "");
        text(udl, "");
        text(ldl, "");
        text(maxRd, "");
        text(safetySonarRange, "");
        ash.setSelectedIndex(-1);
        acousticHeadMode.setSelectedIndex(-1);
        attackMode.setSelectedIndex(-1);
        wakeSensor.setSelectedIndex(-1);
        guidanceMode.setSelectedIndex(-1);
        text(wcse, "");
        text(progCse, "");
        text(ita, "");
        text(wakeEal, "");
        text(wakeEalUpper, "");
        text(rt, "");
        text(maxRt, "");
        text(track, "");
        text(tb, "");
        text(tr, "");
        text(tCo, "");
        text(tSp, "");
        text(atb, "");
        text(rb, "");
        text(dp, "");
        text(lat, "");
        text(lng, "");
        type.setSelectedIndex(-1);
        filling = already;
    }

    /** Fill this screen from a stored engagement. The layout stays Engagement Parameters. */
    public void apply(Engagement engagement) {
        filling = true;
        clearDetails();
        engm.setSelectedItem(wholeNumber(engagement.getField2()));
        engmType.setText(textOf(engagement.getGroup1()));
        text(tube, numeric(engagement.getField3()));
        configName.setText(textOf(engagement.getGroup5()));
        text(tb, numeric(engagement.getP1()));
        text(rb, numeric(engagement.getP2()));
        text(dp, numeric(engagement.getP4()));
        text(lat, numeric(engagement.getP9()));
        text(lng, numeric(engagement.getP8()));
        text(track, numeric(engagement.getTrack()));
        text(tr, numeric(engagement.getTr()));
        text(tCo, numeric(engagement.getTCo()));
        text(tSp, numeric(engagement.getTSp()));
        text(atb, numeric(engagement.getAtb()));
        Choice.select(type, engagement.getTargetType());
        text(wcse, numeric(engagement.getField1()));
        text(progCse, numeric(engagement.getGroup2()));
        text(ita, numeric(engagement.getGroup3()));
        text(wakeEal, numeric(engagement.getGroup4()));
        text(wakeEalUpper, numeric(engagement.getP3()));
        text(rt, numeric(engagement.getP5()));
        text(maxRt, numeric(engagement.getP6()));
        filling = false;
        if (formScroll != null) {
            formScroll.getVerticalScrollBar().setValue(0);
        }
    }

    /** Makes every field display-only except the ENGM drop-down. */
    private void lockForDisplay(Container parent) {
        java.awt.Component[] kids = parent.getComponents();
        for (int i = 0; i < kids.length; i++) {
            java.awt.Component kid = kids[i];
            if (kid == engm) {
                continue;
            }
            if (kid instanceof JTextField) {
                ((JTextField) kid).setEditable(false);
            } else if (kid instanceof JComboBox) {
                kid.setEnabled(false);
            } else if (kid instanceof JRadioButton) {
                kid.setEnabled(false);
            }
            if (kid instanceof Container) {
                lockForDisplay((Container) kid);
            }
        }
    }

    /** Keeps a numeric string and drops anything else. */
    private static String numeric(String value) {
        if (value == null || !value.matches("[0-9]*\\.?[0-9]*")) {
            return "";
        }
        return value;
    }

    /** EHWT_WAR or EHWT_EXE from the selected radio, or null. */
    public WeaponConfigState getWeapon() {
        String label = weapon.getSelected();
        if ("EHWT WAR".equals(label)) {
            return WeaponConfigState.EHWT_WAR;
        }
        if ("EHWT EXE".equals(label)) {
            return WeaponConfigState.EHWT_EXE;
        }
        return null;
    }
    /** The number in Initial Speed. Their Speed is built from this decimal, not from Speed.parse. */
    public Double getInitialSpeed() {
        return decimal(initialSpeed.getText());
    }

    /** The number in Ordered Speed. */
    public Double getOrderedSpeed() {
        return decimal(orderedSpeed.getText());
    }

    /** The ordered-depth decimal, or null when the box has no number. */
    public Double getOrderedDepth() {
        return decimal(orderedDepth.getText());
    }

    /** The search-speed decimal, or null when the box has no number. */
    public Double getSearchSpeed() {
        return decimal(searchSpeed.getText());
    }

    /** The enable-distance decimal, or null. */
    public Float getEnbDist() {
        return metres(enbDist.getText());
    }

    /** The safety-distance decimal, or null. */
    public Float getSafDist() {
        return metres(safDist.getText());
    }

    /** The UDL decimal, or null. */
    public Float getUdl() {
        return metres(udl.getText());
    }

    /** The LDL decimal, or null. */
    public Float getLdl() {
        return metres(ldl.getText());
    }

    /** The sonar-range decimal, or null. */
    public Float getSonarRange() {
        return metres(safetySonarRange.getText());
    }

    /** The max-distance decimal, or null. */
    public Float getMaxDist() {
        return metres(maxRd.getText());
    }

    /** The OnOff value matching the ASH word, or null. */
    public OnOff getAsh() {
        return (OnOff) Choice.pick(chosen(ash), OnOff.values());
    }

    /** The acoustic mode matching the selected word, or null. */
    public AcousticHeadMode getAcousticHeadMode() {
        return (AcousticHeadMode) Choice.pick(chosen(acousticHeadMode), AcousticHeadMode.values());
    }

    /** The attack mode matching the selected word, or null. */
    public TargetType getAttackMode() {
        return (TargetType) Choice.pick(chosen(attackMode), TargetType.values());
    }

    /** The OnOff value matching the wake-sensor word, or null. */
    public OnOff getWakeSensor() {
        return (OnOff) Choice.pick(chosen(wakeSensor), OnOff.values());
    }

    /** The guidance mode matching the selected word, or null. */
    public GuidanceMode getGuidanceMode() {
        return (GuidanceMode) Choice.pick(chosen(guidanceMode), GuidanceMode.values());
    }

    /** The target type matching the Type word, or null. */
    public TargetType getTargetType() {
        return (TargetType) Choice.pick(chosen(type), TargetType.values());
    }

    /** Selects Type. Null clears the drop-down. */
    public void setTargetType(TargetType value) {
        Choice.select(type, value);
    }

    /** TRACK. */
    public String getTrack() {
        return track.getText();
    }

    /** Sets TRACK. */
    public void setTrack(String value) {
        text(track, value);
    }

    /** TB. */
    public String getTb() {
        return tb.getText();
    }

    /** Sets TB. */
    public void setTb(String value) {
        text(tb, value);
    }

    /** TR. */
    public String getTr() {
        return tr.getText();
    }

    /** Sets TR. */
    public void setTr(String value) {
        text(tr, value);
    }

    /** TCo. Target course. */
    public String getTCo() {
        return tCo.getText();
    }

    /** Sets TCo. */
    public void setTCo(String value) {
        text(tCo, value);
    }

    /** TSp. Target speed. */
    public String getTSp() {
        return tSp.getText();
    }

    /** Sets TSp. */
    public void setTSp(String value) {
        text(tSp, value);
    }

    /** ATB. */
    public String getAtb() {
        return atb.getText();
    }

    /** Sets ATB. */
    public void setAtb(String value) {
        text(atb, value);
    }

    /** RB. */
    public String getRb() {
        return rb.getText();
    }

    /** Sets RB. */
    public void setRb(String value) {
        text(rb, value);
    }

    /** Dp. */
    public String getDp() {
        return dp.getText();
    }

    /** Sets Dp. */
    public void setDp(String value) {
        text(dp, value);
    }

    /** Lat. */
    public String getLat() {
        return lat.getText();
    }

    /** Sets Lat. */
    public void setLat(String value) {
        text(lat, value);
    }

    /** Lng. */
    public String getLng() {
        return lng.getText();
    }

    /** Sets Lng. */
    public void setLng(String value) {
        text(lng, value);
    }
    /**
     * The first number in the text. "24", "24.5", and "24 kn" all become 24 or 24.5.
     * A blank box, or text with no number, is null.
     */
    private static Double decimal(String text) {
        if (text == null) {
            return null;
        }
        String trimmed = text.trim();
        int start = -1;
        int end = trimmed.length();
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if ((c >= '0' && c <= '9') || c == '.') {
                if (start < 0) {
                    start = i;
                }
            } else if (start >= 0) {
                end = i;
                break;
            }
        }
        if (start < 0) {
            return null;
        }
        if (start > 0 && trimmed.charAt(start - 1) == '-') {
            start = start - 1;
        }
        try {
            return new Double(trimmed.substring(start, end));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /**
     * Knots from their getter.
     * A Double is used as it is. A Speed object is read from its text, so getKnots is not required.
     */
    private static Double knotsOf(Object speed) {
        if (speed instanceof Number) {
            return new Double(((Number) speed).doubleValue());
        }
        if (speed == null) {
            return null;
        }
        return decimal(String.valueOf(speed));
    }

    /** The first number in the text as a Float, or null. */
    private static Float metres(String text) {
        Double value = decimal(text);
        return value == null ? null : new Float(value.floatValue());
    }


    /** Writes the text into the field. Null becomes an empty box. */
    private static void text(JTextField field, String value) {
        field.setText(textOf(value));
    }

    /** The string, or an empty string when the value is null. */
    private static String textOf(String value) {
        return value == null ? "" : value;
    }

    /** char[] from getConfigName. Their struct has no configNameText. */
    private static String nameText(char[] name) {
        return name == null ? "" : new String(name);
    }

    /**
     * A number for a text box.
     * A Double or Float is written as it is.
     * A Speed, Depth, or Distance is written from the number in its text.
     * Null, or text with no number, leaves the box blank. It does not throw.
     */
    private static String numberText(Object number) {
        Double value = knotsOf(number);
        if (value == null) {
            return "";
        }
        DecimalFormat format = new DecimalFormat("0.##");
        format.setDecimalFormatSymbols(new DecimalFormatSymbols(Locale.US));
        return format.format(value.doubleValue());
    }

    /** Enum.name() when they have one, so EHWT_WAR can select the EHWT WAR radio. */
    private static String choiceText(Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof Enum) {
            return ((Enum) value).name();
        }
        return String.valueOf(value);
    }

    /** The selected drop-down row, or null. */
    private static Object chosen(JComboBox box) {
        return box.getSelectedItem();
    }

    /** Scrolls the form vertically and hides the horizontal bar. */
    private static JScrollPane scroller(FormStack form) {
        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Mono.BACKGROUND);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        return scroll;
    }

    /** Cyan bar with the section name centred in black. */
    private static Block banner(String title) {
        Block bar = new Block();
        bar.setLayout(new BorderLayout());
        bar.setBackground(Mono.ACCENT);
        bar.setOpaque(true);
        JLabel label = new JLabel(title, SwingConstants.CENTER);
        label.setForeground(Color.BLACK);
        label.setFont(new Font("Dialog", Font.BOLD, 14));
        label.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        bar.add(label, BorderLayout.CENTER);
        return bar;
    }

    /** Adds the side space around one row. */
    private static Block pad(JComponent child) {
        Block line = new Block();
        line.setLayout(new BorderLayout());
        line.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        line.add(child, BorderLayout.CENTER);
        return line;
    }

    /** Places two labeled fields on one row. */
    private static Block pair(JPanel left, JPanel right) {
        Block line = new Block();
        line.setLayout(new GridLayout(1, 2, 8, 0));
        line.add(left);
        line.add(right);
        return line;
    }

    /** A label and its field on one row. */
    private static JPanel labeled(String name, JComponent field) {
        JPanel line = new JPanel(new BorderLayout(8, 0));
        Mono.paint(line);
        JLabel label = new JLabel(name);
        Mono.paint(label);
        label.setPreferredSize(new Dimension(92, 24));
        line.add(label, BorderLayout.WEST);
        line.add(field, BorderLayout.CENTER);
        return line;
    }

    /** A blank cell so a pair can leave the right side unused. */
    private static JPanel empty() {
        JPanel blank = new JPanel();
        Mono.paint(blank);
        return blank;
    }
}
