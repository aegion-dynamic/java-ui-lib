package com.ecs.display.tracktree;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * Wide, 50 px-high bar with two drop-down sections side by side:
 * <ul>
 *   <li>Left (red badge): WARNING messages</li>
 *   <li>Right (green badge): NOTICE messages</li>
 * </ul>
 *
 * Call {@link #setMessages(List)} with a mixed list of {@link NoticeWarningMessage}s;
 * the panel filters by {@link NoticeWarningMessage.Type} and keeps the top {@value #MAX_ITEMS}
 * of each. Clicking either section opens its drop-down; selecting a row shows it in the bar
 * and notifies every {@link NoticeWarningListener}.
 *
 * Self-contained Swing component (Java 1.6 compatible).
 */
public class NoticeWarningPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    /** Maximum number of messages kept per section. */
    public static final int MAX_ITEMS = 50;

    private static final int BAR_HEIGHT = 50;
    private static final int BADGE_WIDTH = 52;
    private static final int MAX_VISIBLE_ROWS = 8;
    private static final int ROW_HEIGHT = 24;

    private static final Color WARNING_RED = new Color(235, 16, 16);
    private static final Color NOTICE_GREEN = new Color(20, 140, 52);
    private static final Color BAR_BG = new Color(22, 22, 24);
    private static final Color BAR_BORDER = new Color(165, 165, 170);
    private static final Color TEXT_COLOR = new Color(215, 215, 220);
    private static final Color PLACEHOLDER_COLOR = new Color(130, 130, 136);
    private static final Color SELECTED_BG = new Color(40, 110, 180);

    private final Section warningSection;
    private final Section noticeSection;
    private final List<NoticeWarningListener> listeners = new ArrayList<NoticeWarningListener>();

    public NoticeWarningPanel() {
        super(new GridLayout(1, 2, 0, 0));
        setOpaque(true);
        setBackground(BAR_BG);
        setPreferredSize(new Dimension(600, BAR_HEIGHT));
        setMinimumSize(new Dimension(240, BAR_HEIGHT));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, BAR_HEIGHT));

        warningSection = new Section(NoticeWarningMessage.Type.WARNING, WARNING_RED, "No warnings");
        noticeSection = new Section(NoticeWarningMessage.Type.NOTICE, NOTICE_GREEN, "No notices");

        add(warningSection);
        add(noticeSection);
    }

    public void addNoticeWarningListener(NoticeWarningListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    public void removeNoticeWarningListener(NoticeWarningListener listener) {
        listeners.remove(listener);
    }

    /**
     * Filter a mixed list of {@link NoticeWarningMessage}s by type and load the top
     * {@value #MAX_ITEMS} warnings and top {@value #MAX_ITEMS} notices.
     * Safe to call from any thread. Does not fire selection listeners.
     */
    public void setMessages(List messages) {
        final List warnings = new ArrayList();
        final List notices = new ArrayList();
        if (messages != null) {
            for (int i = 0; i < messages.size(); i++) {
                Object entry = messages.get(i);
                if (!(entry instanceof NoticeWarningMessage)) {
                    continue;
                }
                NoticeWarningMessage msg = (NoticeWarningMessage) entry;
                if (msg.getType() == NoticeWarningMessage.Type.WARNING) {
                    if (warnings.size() < MAX_ITEMS) {
                        warnings.add(msg);
                    }
                } else if (msg.getType() == NoticeWarningMessage.Type.NOTICE) {
                    if (notices.size() < MAX_ITEMS) {
                        notices.add(msg);
                    }
                }
            }
        }
        runOnEdt(new Runnable() {
            public void run() {
                warningSection.load(warnings);
                noticeSection.load(notices);
            }
        });
    }

    /**
     * Load warning texts directly (keeps top {@value #MAX_ITEMS}).
     * Safe to call from any thread.
     */
    public void setWarnings(List texts) {
        final List items = wrapTexts(NoticeWarningMessage.Type.WARNING, texts);
        runOnEdt(new Runnable() {
            public void run() {
                warningSection.load(items);
            }
        });
    }

    /**
     * Load notice texts directly (keeps top {@value #MAX_ITEMS}).
     * Safe to call from any thread.
     */
    public void setNotices(List texts) {
        final List items = wrapTexts(NoticeWarningMessage.Type.NOTICE, texts);
        runOnEdt(new Runnable() {
            public void run() {
                noticeSection.load(items);
            }
        });
    }

    /** Clear both sections. Safe to call from any thread. */
    public void clear() {
        runOnEdt(new Runnable() {
            public void run() {
                warningSection.load(new ArrayList());
                noticeSection.load(new ArrayList());
            }
        });
    }

    /** Currently shown warning message, or null. */
    public NoticeWarningMessage getSelectedWarning() {
        return warningSection.selected;
    }

    /** Currently shown notice message, or null. */
    public NoticeWarningMessage getSelectedNotice() {
        return noticeSection.selected;
    }

    /** Number of loaded warnings (0..50). */
    public int getWarningCount() {
        return warningSection.model.getSize();
    }

    /** Number of loaded notices (0..50). */
    public int getNoticeCount() {
        return noticeSection.model.getSize();
    }

    private void notifySelected(NoticeWarningMessage message) {
        NoticeWarningListener[] copy = listeners.toArray(new NoticeWarningListener[listeners.size()]);
        for (int i = 0; i < copy.length; i++) {
            copy[i].messageSelected(message);
        }
    }

    private static List wrapTexts(NoticeWarningMessage.Type type, List texts) {
        List out = new ArrayList();
        if (texts == null) {
            return out;
        }
        for (int i = 0; i < texts.size() && out.size() < MAX_ITEMS; i++) {
            Object item = texts.get(i);
            if (item == null) {
                continue;
            }
            if (item instanceof NoticeWarningMessage) {
                out.add(item);
            } else {
                out.add(new NoticeWarningMessage(type, item.toString()));
            }
        }
        return out;
    }

    private static void runOnEdt(Runnable task) {
        if (SwingUtilities.isEventDispatchThread()) {
            task.run();
        } else {
            SwingUtilities.invokeLater(task);
        }
    }

    /** One half of the bar: coloured count badge + dark message strip + drop-down popup. */
    private final class Section extends JPanel {

        private static final long serialVersionUID = 1L;

        private final NoticeWarningMessage.Type type;
        private final String emptyText;
        private final JLabel badge;
        private final JLabel display;
        private final DefaultListModel model = new DefaultListModel();
        private final JList list = new JList(model);
        private final JPopupMenu popup = new JPopupMenu();
        private final JScrollPane scroll;
        private NoticeWarningMessage selected;

        Section(NoticeWarningMessage.Type type, Color badgeColor, String emptyText) {
            super(new BorderLayout(0, 0));
            this.type = type;
            this.emptyText = emptyText;

            setOpaque(true);
            setBackground(BAR_BG);
            setBorder(BorderFactory.createLineBorder(BAR_BORDER, 1));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            badge = new JLabel("0", SwingConstants.CENTER);
            badge.setOpaque(true);
            badge.setBackground(badgeColor);
            badge.setForeground(Color.WHITE);
            badge.setFont(new Font("Dialog", Font.PLAIN, 20));
            badge.setPreferredSize(new Dimension(BADGE_WIDTH, BAR_HEIGHT));
            badge.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BAR_BORDER));

            display = new JLabel(emptyText);
            display.setOpaque(false);
            display.setForeground(PLACEHOLDER_COLOR);
            display.setFont(new Font("Dialog", Font.PLAIN, 14));
            display.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 10));

            add(badge, BorderLayout.WEST);
            add(display, BorderLayout.CENTER);

            list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            list.setBackground(BAR_BG);
            list.setForeground(TEXT_COLOR);
            list.setFont(new Font("Dialog", Font.PLAIN, 13));
            list.setFixedCellHeight(ROW_HEIGHT);
            list.setCellRenderer(new MessageRenderer());
            list.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    int idx = list.locationToIndex(e.getPoint());
                    if (idx >= 0 && idx < model.getSize()) {
                        NoticeWarningMessage chosen = (NoticeWarningMessage) model.getElementAt(idx);
                        select(chosen, true);
                        popup.setVisible(false);
                    }
                }
            });

            scroll = new JScrollPane(list);
            scroll.setBorder(BorderFactory.createLineBorder(BAR_BORDER, 1));
            scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            scroll.getVerticalScrollBar().setUnitIncrement(ROW_HEIGHT);

            popup.setBorder(BorderFactory.createEmptyBorder());
            popup.add(scroll);

            MouseAdapter opener = new MouseAdapter() {
                public void mousePressed(MouseEvent e) {
                    if (SwingUtilities.isLeftMouseButton(e)) {
                        togglePopup();
                    }
                }
            };
            addMouseListener(opener);
            badge.addMouseListener(opener);
            display.addMouseListener(opener);
        }

        void load(List items) {
            model.clear();
            for (int i = 0; i < items.size() && i < MAX_ITEMS; i++) {
                model.addElement(items.get(i));
            }
            int count = model.getSize();
            badge.setText(String.valueOf(count));
            if (count == 0) {
                selected = null;
                display.setText(emptyText);
                display.setForeground(PLACEHOLDER_COLOR);
            } else {
                // Default to showing the first (most recent) item without firing listener.
                select((NoticeWarningMessage) model.getElementAt(0), false);
            }
        }

        private void select(NoticeWarningMessage message, boolean fromUser) {
            selected = message;
            display.setText(message.getText());
            display.setForeground(TEXT_COLOR);
            if (fromUser) {
                notifySelected(message);
            }
        }

        private void togglePopup() {
            if (popup.isVisible()) {
                popup.setVisible(false);
                return;
            }
            int count = model.getSize();
            if (count == 0) {
                return;
            }
            int rows = Math.min(count, MAX_VISIBLE_ROWS);
            int width = Math.max(getWidth(), 220);
            int height = rows * ROW_HEIGHT + 4;
            scroll.setPreferredSize(new Dimension(width, height));
            if (selected != null) {
                list.setSelectedValue(selected, true);
            }
            popup.show(this, 0, getHeight());
        }
    }

    private static final class MessageRenderer extends DefaultListCellRenderer {

        private static final long serialVersionUID = 1L;

        public Component getListCellRendererComponent(JList list, Object value, int index,
                boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, false);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            setBackground(isSelected ? SELECTED_BG : BAR_BG);
            setForeground(isSelected ? Color.WHITE : TEXT_COLOR);
            return this;
        }
    }
}
