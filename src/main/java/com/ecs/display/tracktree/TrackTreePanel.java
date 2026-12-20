package com.ecs.display.tracktree;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GridBagLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

/**
 * Track Tree drop-down.
 *
 * <pre>
 *   TRACK TREE                    V     closed at start
 *     SYSTEM TRACK                V
 *       UNKNOWN / SURFACE / SUB SURFACE / AIR / LAND   [count]
 *         track rows
 *     TACTICAL TRACK              V
 *       (same five types)
 * </pre>
 *
 * Each type holds a list of track objects; the black square shows how many.
 * The lists are filled with {@link #setTracks}, {@link #addTrack} and
 * {@link #removeTrack}. Those may be called from any thread.
 * One track is selected at a time across the whole tree. The operator's
 * selections and type toggles reach the system through {@link TrackTreeListener}.
 * Calls made from code never notify the listeners.
 *
 * Group and type names are matched without regard to case or surrounding spaces.
 * An unknown group or type is ignored.
 */
public class TrackTreePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    public static final String TITLE = "TRACK TREE";
    public static final String SYSTEM_TRACK = "SYSTEM TRACK";
    public static final String TACTICAL_TRACK = "TACTICAL TRACK";
    public static final String UNKNOWN = "UNKNOWN";
    public static final String SURFACE = "SURFACE";
    public static final String SUB_SURFACE = "SUB SURFACE";
    public static final String AIR = "AIR";
    public static final String LAND = "LAND";

    private final TrackTreeStyle style;
    private final Bar rootBar;
    private final Stack rootBody;
    private final Map<String, Group> groups = new LinkedHashMap<String, Group>();
    private final List<TrackTreeListener> listeners = new ArrayList<TrackTreeListener>();
    private TypeList selectedList;
    private Object selectedTrack;
    /** True while code changes a list, so selection events are not reported as the operator's. */
    private boolean filling;

    /** TRACK TREE with SYSTEM TRACK and TACTICAL TRACK, each with the five types, default style. */
    public TrackTreePanel() {
        this(null);
    }

    /** The default tree drawn with this style. */
    public TrackTreePanel(TrackTreeStyle style) {
        this(TITLE, new String[] {SYSTEM_TRACK, TACTICAL_TRACK},
            new String[] {UNKNOWN, SURFACE, SUB_SURFACE, AIR, LAND}, style);
    }

    /**
     * A tree with its own title, groups and types. Every group gets every type, in the
     * order given. A null style is the default one. The style is copied.
     */
    public TrackTreePanel(String title, String[] groupNames, String[] typeNames, TrackTreeStyle style) {
        this.style = style == null ? new TrackTreeStyle() : style.copy();
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);
        setAlignmentX(0f);

        rootBar = new Bar(title, true);
        rootBar.onPress(new Runnable() {
            public void run() {
                setRootOpen(!isRootOpen());
            }
        });
        rootBody = new Stack();
        rootBody.setVisible(false);
        for (int i = 0; i < groupNames.length; i++) {
            Group group = new Group(groupNames[i], typeNames);
            groups.put(key(groupNames[i]), group);
            rootBody.add(Box.createVerticalStrut(this.style.gap));
            rootBody.add(group.bar);
            rootBody.add(group.body);
        }
        add(rootBar);
        add(rootBody);
    }

    /** Only as tall as the open rows, so a column can stack more below it. */
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    /** A copy of the style this panel was built with. */
    public TrackTreeStyle getStyle() {
        return style.copy();
    }

    public void addTrackTreeListener(TrackTreeListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    public void removeTrackTreeListener(TrackTreeListener listener) {
        listeners.remove(listener);
    }

    // ---------------------------------------------------------------- data

    /**
     * Replace every track of one group and type. Null entries are skipped.
     * The selected track stays selected when an equal object is still in the list.
     */
    public void setTracks(final String group, final String type, List tracks) {
        final List copy = tracks == null ? new ArrayList() : new ArrayList(tracks);
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    setTracks(group, type, copy);
                }
            });
            return;
        }
        TypeList node = node(group, type);
        if (node == null) {
            return;
        }
        filling = true;
        try {
            node.model.clear();
            for (int i = 0; i < copy.size(); i++) {
                if (copy.get(i) != null) {
                    node.model.addElement(copy.get(i));
                }
            }
            restoreSelection(node);
        } finally {
            filling = false;
        }
        node.refresh();
    }

    /** Same as {@link #setTracks(String, String, List)}. */
    public void setTracks(String group, String type, Object[] tracks) {
        setTracks(group, type, tracks == null ? null : Arrays.asList(tracks));
    }

    /** Append one track to the end of a list. Null is ignored. */
    public void addTrack(final String group, final String type, final Object track) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    addTrack(group, type, track);
                }
            });
            return;
        }
        TypeList node = node(group, type);
        if (node == null || track == null) {
            return;
        }
        filling = true;
        try {
            node.model.addElement(track);
        } finally {
            filling = false;
        }
        node.refresh();
    }

    /** Remove the first track equal to this one. Removing the selected track clears the selection. */
    public void removeTrack(final String group, final String type, final Object track) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    removeTrack(group, type, track);
                }
            });
            return;
        }
        TypeList node = node(group, type);
        if (node == null) {
            return;
        }
        filling = true;
        try {
            node.model.removeElement(track);
            restoreSelection(node);
        } finally {
            filling = false;
        }
        node.refresh();
    }

    /** Empty one list. The count shows 0. */
    public void clearTracks(String group, String type) {
        setTracks(group, type, (List) null);
    }

    /** Empty every list. */
    public void clearAllTracks() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    clearAllTracks();
                }
            });
            return;
        }
        for (Group group : groups.values()) {
            for (TypeList node : group.types.values()) {
                setTracks(group.name, node.name, (List) null);
            }
        }
    }

    /** Number of tracks in one list. 0 for an unknown group or type. Call on the Swing thread. */
    public int getTrackCount(String group, String type) {
        TypeList node = node(group, type);
        return node == null ? 0 : node.model.getSize();
    }

    /** A copy of one list. Empty for an unknown group or type. Call on the Swing thread. */
    public List getTracks(String group, String type) {
        List copy = new ArrayList();
        TypeList node = node(group, type);
        if (node != null) {
            for (int i = 0; i < node.model.getSize(); i++) {
                copy.add(node.model.getElementAt(i));
            }
        }
        return copy;
    }

    /** Group names in display order. */
    public String[] getGroupNames() {
        String[] names = new String[groups.size()];
        int i = 0;
        for (Group group : groups.values()) {
            names[i++] = group.name;
        }
        return names;
    }

    /** Type names of one group in display order. Empty for an unknown group. */
    public String[] getTypeNames(String group) {
        Group found = groups.get(key(group));
        if (found == null) {
            return new String[0];
        }
        String[] names = new String[found.types.size()];
        int i = 0;
        for (TypeList node : found.types.values()) {
            names[i++] = node.name;
        }
        return names;
    }

    // ----------------------------------------------------------- selection

    /** The selected track, or null. */
    public Object getSelectedTrack() {
        return selectedTrack;
    }

    /** Group of the selected track, or null. */
    public String getSelectedGroup() {
        return selectedList == null ? null : selectedList.group.name;
    }

    /** Type of the selected track, or null. */
    public String getSelectedType() {
        return selectedList == null ? null : selectedList.name;
    }

    /**
     * Select a track from code. Listeners are not told. A track that is not in
     * that list leaves the selection as it is. The list is not opened;
     * call {@link #setTypeOpen} as well to show it.
     */
    public void selectTrack(final String group, final String type, final Object track) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    selectTrack(group, type, track);
                }
            });
            return;
        }
        TypeList node = node(group, type);
        if (node == null) {
            return;
        }
        int index = node.model.indexOf(track);
        if (index < 0) {
            return;
        }
        filling = true;
        try {
            if (selectedList != null && selectedList != node) {
                selectedList.list.clearSelection();
            }
            node.list.setSelectedIndex(index);
            node.list.ensureIndexIsVisible(index);
        } finally {
            filling = false;
        }
        selectedList = node;
        selectedTrack = node.model.getElementAt(index);
    }

    /** Clear the selection from code. Listeners are not told. */
    public void clearSelection() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    clearSelection();
                }
            });
            return;
        }
        if (selectedList != null) {
            filling = true;
            try {
                selectedList.list.clearSelection();
            } finally {
                filling = false;
            }
        }
        selectedList = null;
        selectedTrack = null;
    }

    /** Draw every track row with this renderer. Null restores the default rows. */
    public void setTrackRenderer(ListCellRenderer renderer) {
        ListCellRenderer next = renderer == null ? new TrackRenderer() : renderer;
        for (Group group : groups.values()) {
            for (TypeList node : group.types.values()) {
                node.list.setCellRenderer(next);
            }
        }
    }

    // ---------------------------------------------------------- open state

    public boolean isRootOpen() {
        return rootBody.isVisible();
    }

    /** Open or close the TRACK TREE bar. Groups and types keep their own open state. */
    public void setRootOpen(boolean open) {
        rootBody.setVisible(open);
        rootBar.setOpen(open);
        packUp();
    }

    public boolean isGroupOpen(String group) {
        Group found = groups.get(key(group));
        return found != null && found.body.isVisible();
    }

    /** Open or close one group bar. */
    public void setGroupOpen(String group, boolean open) {
        Group found = groups.get(key(group));
        if (found == null) {
            return;
        }
        found.body.setVisible(open);
        found.bar.setOpen(open);
        packUp();
    }

    public boolean isTypeOpen(String group, String type) {
        TypeList node = node(group, type);
        return node != null && node.body.isVisible();
    }

    /** Open or close the track list under one type row. */
    public void setTypeOpen(String group, String type, boolean open) {
        TypeList node = node(group, type);
        if (node == null) {
            return;
        }
        node.body.setVisible(open);
        packUp();
    }

    // ------------------------------------------------------------ internal

    private TypeList node(String group, String type) {
        Group found = groups.get(key(group));
        return found == null ? null : found.types.get(key(type));
    }

    private static String key(String name) {
        return name == null ? "" : name.trim().toUpperCase(Locale.ROOT);
    }

    /** After a list change: keep the selected track if an equal one is still there. */
    private void restoreSelection(TypeList node) {
        if (selectedList != node) {
            return;
        }
        int index = node.model.indexOf(selectedTrack);
        if (index < 0) {
            node.list.clearSelection();
            selectedList = null;
            selectedTrack = null;
            return;
        }
        node.list.setSelectedIndex(index);
        selectedTrack = node.model.getElementAt(index);
    }

    /** The operator picked a track row. */
    private void operatorSelected(TypeList node, Object track) {
        if (selectedList != null && selectedList != node) {
            filling = true;
            try {
                selectedList.list.clearSelection();
            } finally {
                filling = false;
            }
        }
        selectedList = node;
        selectedTrack = track;
        TrackTreeEvent event = new TrackTreeEvent(this, node.group.name, node.name, track,
            node.model.getSize(), node.body.isVisible());
        TrackTreeListener[] each = listeners.toArray(new TrackTreeListener[listeners.size()]);
        for (int i = 0; i < each.length; i++) {
            each[i].trackSelected(event);
        }
    }

    /** The operator ctrl-clicked the selected row. */
    private void operatorCleared(TypeList node) {
        Object previous = selectedTrack;
        selectedList = null;
        selectedTrack = null;
        TrackTreeEvent event = new TrackTreeEvent(this, node.group.name, node.name, previous,
            node.model.getSize(), node.body.isVisible());
        TrackTreeListener[] each = listeners.toArray(new TrackTreeListener[listeners.size()]);
        for (int i = 0; i < each.length; i++) {
            each[i].selectionCleared(event);
        }
    }

    /** The operator clicked a type row. */
    private void operatorToggled(TypeList node) {
        boolean open = !node.body.isVisible();
        node.body.setVisible(open);
        packUp();
        TrackTreeEvent event = new TrackTreeEvent(this, node.group.name, node.name, null,
            node.model.getSize(), open);
        TrackTreeListener[] each = listeners.toArray(new TrackTreeListener[listeners.size()]);
        for (int i = 0; i < each.length; i++) {
            each[i].typeToggled(event);
        }
    }

    private void packUp() {
        revalidate();
        repaint();
    }

    private static void pressed(Component component, final Runnable action) {
        component.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        component.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event)) {
                    action.run();
                }
            }
        });
    }

    /** Vertical pile, only as tall as what it shows. */
    private static class Stack extends JPanel {

        private static final long serialVersionUID = 1L;

        Stack() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setOpaque(false);
            setAlignmentX(0f);
        }

        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }
    }

    /** TRACK TREE or a group bar: title on the left, V on the right. */
    private final class Bar extends JPanel {

        private static final long serialVersionUID = 1L;

        private final ChevronIcon chevron;
        private final JLabel arrow;

        Bar(String text, boolean root) {
            super(new BorderLayout());
            setBackground(style.barFill);
            setOpaque(true);
            setAlignmentX(0f);
            setBorder(BorderFactory.createLineBorder(style.barBorder));
            setPreferredSize(new Dimension(200, style.barHeight));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, style.barHeight));
            JLabel title = new JLabel(text);
            title.setFont(root ? style.titleFont : style.groupFont);
            title.setForeground(style.barText);
            title.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            int chevronHeight = Math.max(6, style.barHeight / 3);
            chevron = new ChevronIcon(chevronHeight * 3, chevronHeight, style.chevron);
            arrow = new JLabel(chevron);
            arrow.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 14));
            add(title, BorderLayout.CENTER);
            add(arrow, BorderLayout.EAST);
        }

        void onPress(Runnable action) {
            pressed(this, action);
        }

        void setOpen(boolean open) {
            chevron.setUp(open && style.flipChevronWhenOpen);
            arrow.repaint();
        }
    }

    /** SYSTEM TRACK or TACTICAL TRACK: a bar and the white area with its type rows. */
    private final class Group {

        final String name;
        final Bar bar;
        final Stack body;
        final Map<String, TypeList> types = new LinkedHashMap<String, TypeList>();

        Group(String name, String[] typeNames) {
            this.name = name;
            bar = new Bar(name, false);
            bar.onPress(new Runnable() {
                public void run() {
                    setGroupOpen(Group.this.name, !isGroupOpen(Group.this.name));
                }
            });
            body = new Stack();
            body.setBackground(style.bodyFill);
            body.setOpaque(true);
            body.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 1, 1, style.bodyBorder),
                BorderFactory.createEmptyBorder(style.groupBodyInsets.top, style.groupBodyInsets.left,
                    style.groupBodyInsets.bottom, style.groupBodyInsets.right)));
            body.setVisible(false);
            for (int i = 0; i < typeNames.length; i++) {
                TypeList node = new TypeList(this, typeNames[i]);
                types.put(key(typeNames[i]), node);
                if (i > 0) {
                    body.add(Box.createVerticalStrut(style.gap));
                }
                body.add(node.row);
                body.add(node.body);
            }
        }
    }

    /** One type row with its count square, and the track list it opens. */
    private final class TypeList {

        final Group group;
        final String name;
        final DefaultListModel model = new DefaultListModel();
        final JList list = new JList(model);
        final JScrollPane scroll;
        final JLabel empty;
        final Badge badge = new Badge();
        final JPanel row;
        final Stack body = new Stack();

        TypeList(Group group, String name) {
            this.group = group;
            this.name = name;

            JLabel title = new JLabel(name);
            title.setFont(style.typeFont);
            title.setForeground(style.typeText);
            JPanel badgeHolder = new JPanel(new GridBagLayout());
            badgeHolder.setOpaque(false);
            badgeHolder.add(badge);
            row = new JPanel(new BorderLayout());
            row.setBackground(style.typeFill);
            row.setOpaque(true);
            row.setAlignmentX(0f);
            row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(style.typeBorder),
                BorderFactory.createEmptyBorder(0, 6, 0, 3)));
            row.setPreferredSize(new Dimension(160, style.typeHeight));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, style.typeHeight));
            row.add(title, BorderLayout.CENTER);
            row.add(badgeHolder, BorderLayout.EAST);
            pressed(row, new Runnable() {
                public void run() {
                    operatorToggled(TypeList.this);
                }
            });

            list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            list.setFont(style.trackFont);
            list.setBackground(style.trackFill);
            list.setFixedCellHeight(style.trackHeight);
            list.setCellRenderer(new TrackRenderer());
            list.addListSelectionListener(new ListSelectionListener() {
                public void valueChanged(ListSelectionEvent event) {
                    if (event.getValueIsAdjusting() || filling) {
                        return;
                    }
                    Object track = list.getSelectedValue();
                    if (track != null) {
                        operatorSelected(TypeList.this, track);
                    } else if (selectedList == TypeList.this) {
                        operatorCleared(TypeList.this);
                    }
                }
            });
            scroll = new JScrollPane(list);
            scroll.setBorder(BorderFactory.createMatteBorder(0, 1, 1, 1, style.bodyBorder));
            scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            scroll.getVerticalScrollBar().setUnitIncrement(style.trackHeight);
            scroll.setAlignmentX(0f);

            empty = new JLabel(style.emptyMessage);
            empty.setFont(style.trackFont);
            empty.setForeground(style.emptyText);
            empty.setAlignmentX(0f);
            empty.setBorder(BorderFactory.createEmptyBorder(2, style.trackIndent, 2, 4));

            body.setVisible(false);
            refresh();
        }

        /** Show the count and resize the list to its rows. */
        void refresh() {
            int count = model.getSize();
            badge.setText(String.valueOf(count));
            body.removeAll();
            if (count == 0) {
                body.add(empty);
            } else {
                int rows = Math.max(1, Math.min(count, style.maxVisibleTracks));
                int height = rows * style.trackHeight + 1;
                scroll.setPreferredSize(new Dimension(100, height));
                scroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
                body.add(scroll);
            }
            body.revalidate();
            body.repaint();
            row.revalidate();
            packUp();
        }
    }

    /** Black square with the track count in it. Widens for long numbers. */
    private final class Badge extends JLabel {

        private static final long serialVersionUID = 1L;

        Badge() {
            super("0", SwingConstants.CENTER);
            setOpaque(true);
            setBackground(style.badgeFill);
            setForeground(style.badgeText);
            setFont(style.badgeFont);
        }

        public Dimension getPreferredSize() {
            int side = Math.max(10, style.typeHeight - 6);
            FontMetrics metrics = getFontMetrics(getFont());
            int width = metrics.stringWidth(getText() == null ? "" : getText()) + 6;
            return new Dimension(Math.max(side, width), side);
        }
    }

    /** Default track row: indented text, blue when selected. */
    private final class TrackRenderer extends DefaultListCellRenderer {

        private static final long serialVersionUID = 1L;

        public Component getListCellRendererComponent(JList list, Object value, int index,
                boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, false);
            setFont(style.trackFont);
            setBorder(BorderFactory.createEmptyBorder(0, style.trackIndent, 0, 4));
            setBackground(isSelected ? style.trackSelectedFill : style.trackFill);
            setForeground(isSelected ? style.trackSelectedText : style.trackText);
            return this;
        }
    }
}
