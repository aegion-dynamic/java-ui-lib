package com.ecs.display.common;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.MouseInfo;
import java.awt.Point;
import java.awt.PointerInfo;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;

/**
 * The one top bar for Eng and wire guidance.
 * ECS adds this once, to itself. A child view does not add, hide, or rebuild it.
 * Each icon keeps its own state. A click advances that state and tells the listener.
 * Commands that change the PPI end with ":ppi".
 */
public class CommonHeader extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color BAR = new Color(16, 16, 18);
    private static final Color GREEN = new Color(46, 168, 74);
    private static final Color YELLOW = new Color(232, 196, 40);
    private static final int ICON = 28;

    private final ActionListener listener;
    private final JLabel pageChip;
    private final JPanel rangeSlot;
    private String rangeText = "0.125 Nm";
    private final JLabel monit;
    private boolean monitOn = true;
    private boolean mapOn;
    private String[] pages = new String[] {"ENGM", "WC"};
    private Tool homeTool;
    private JPopupMenu homeMenu;
    private Timer homeHide;
    private JLabel selectionModeChip;
    private String selectionMode = "SINGLE";
    private JLabel povModeChip;
    private String povMode = "Own Ship";

    public CommonHeader(ActionListener listener) {
        super(new BorderLayout());
        this.listener = listener;
        setBackground(BAR);
        setOpaque(true);
        setPreferredSize(new Dimension(100, 52));

        pageChip = chip("ENGM", GREEN, Color.BLACK);
        pageChip.addMouseListener(new MouseAdapter() {
            /** Opens or closes the page list with the pointer. */
            public void mousePressed(MouseEvent event) {
                tell("page");
            }
        });

        rangeSlot = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        rangeSlot.setOpaque(false);
        rangeSlot.setPreferredSize(new Dimension(128, 28));
        rangeSlot.add(new RangeScale());

        monit = chip("MONIT", YELLOW, Color.WHITE);
        monit.addMouseListener(new MouseAdapter() {
            /** Sends this control's command to the window. */
            public void mousePressed(MouseEvent event) {
                monitOn = !monitOn;
                monit.setBackground(monitOn ? YELLOW : new Color(48, 48, 52));
                monit.setForeground(Color.WHITE);
                tell(monitOn ? "monit:on" : "monit:off");
            }
        });

        JPanel tools = row();
        tools.add(homeButton());
        tools.add(gap());
        tools.add(pageChip);
        tools.add(gap());
        tools.add(cycle("label", false, new String[] {"label-mark.png", "label-degree.png"}));
        tools.add(cycle("vector", false, new String[] {
            "vector-degree.png", "vector-15.png", "vector-30.png", "vector-60.png"
        }));
        // Trail on/off: 0 = Off (red mark), 1 = On. Starts On.
        tools.add(cycle("trail", true, new String[] {
            "trail-off-degree.png", "trail-off.png"
        }, 1));
        // Trail time preset: 15 / 30 / 60 / 4H.
        tools.add(cycle("trail-time", false, new String[] {
            "trail-15.png", "trail-30.png", "trail-60.png", "trail-4h.png"
        }));
        // State 0 = Dial On (green), state 1 = Dial Off (red). Starts On.
        tools.add(cycle("dial", true, new String[] {"dial-green.png", "dial-red.png"}));
        tools.add(cycle("grid", true, new String[] {"grid-light.png", "grid-blue.png"}, 1));
        // State 0 = Baffle On (blue), state 1 = Baffle Off (gray). Starts On.
        tools.add(cycle("baffle", true, new String[] {"baffle-blue.png", "baffle-gray.png"}));
        tools.add(mapButton());
        tools.add(cycle("rring", true, new String[] {"ring-blue.png", "ring-red.png"}));
        tools.add(selectionModeButton());
        tools.add(povModeButton());

        JPanel side = row();
        side.add(cycle("north", false, new String[] {"north-n.png", "north-c.png"}));
        side.add(rangeSlot);
        side.add(cycle("relative", false, new String[] {"relative-rel.png", "relative-tru.png"}));
        side.add(monit);
        side.add(plain("clock", false, "clock.png"));
        side.add(plain("calculator", false, "calendar.png"));
        side.add(plain("stopwatch", false, "stopwatch.png"));

        add(tools, BorderLayout.WEST);
        add(side, BorderLayout.EAST);
    }

    /**
     * The names on the home hover list.
     * The selected name is sent to the listener as "page:" plus that name.
     */
    public void setPages(String[] names) {
        if (names == null || names.length == 0) {
            return;
        }
        pages = new String[names.length];
        System.arraycopy(names, 0, pages, 0, names.length);
    }

    /** The green chip. ECS sets this when the view changes. ENGM or WC. */
    public void setPageName(String name) {
        pageChip.setText(name);
    }

    /** The range scale between North and REL. */
    public JPanel getRangeSlot() {
        return rangeSlot;
    }

    /** The words on the range scale, such as "0.125 Nm". */
    public void setRangeText(String text) {
        rangeText = text == null ? "" : text;
    }

    /** The words currently on the range scale. */
    public String getRangeText() {
        return rangeText;
    }

    /** True when Map On was chosen. */
    public boolean isMapOn() {
        return mapOn;
    }

    /** The black bar that holds every header control. */
    private JPanel row() {
        JPanel line = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 8));
        line.setOpaque(false);
        return line;
    }

    /** The space between two header controls. */
    private static JLabel gap() {
        JLabel space = new JLabel(" ");
        space.setPreferredSize(new Dimension(8, 8));
        return space;
    }

    /** The green page-name chip. */
    private JLabel chip(String text, Color background, Color foreground) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(background);
        label.setForeground(foreground);
        label.setFont(new Font("Dialog", Font.BOLD, 13));
        label.setPreferredSize(new Dimension(72, 34));
        label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return label;
    }

    /** The house. Hover opens the page list. */
    private JLabel homeButton() {
        homeTool = new Tool("home", false, new ImageIcon[] {icon("home.png")}, false, 0);
        homeTool.addMouseListener(new MouseAdapter() {
            /** Tracks the pointer so the popup stays open while it is covered. */
            public void mouseEntered(MouseEvent event) {
                showHomeMenu(homeTool);
            }

            /** Opens or closes the page list with the pointer. */
            public void mouseExited(MouseEvent event) {
                scheduleHomeHide();
            }
        });
        return homeTool;
    }

    /** Shows the page names under the house. */
    private void showHomeMenu(final Component source) {
        cancelHomeHide();
        if (homeMenu != null && homeMenu.isVisible()) {
            return;
        }
        homeMenu = new JPopupMenu();
        homeMenu.setLightWeightPopupEnabled(false);
        homeMenu.addMouseListener(new MouseAdapter() {
            /** Opens or closes the page list with the pointer. */
            public void mouseEntered(MouseEvent event) {
                cancelHomeHide();
            }

            /** Opens or closes the page list with the pointer. */
            public void mouseExited(MouseEvent event) {
                scheduleHomeHide();
            }
        });
        for (int i = 0; i < pages.length; i++) {
            final String name = pages[i];
            JMenuItem item = new JMenuItem(name);
            item.addMouseListener(new MouseAdapter() {
                /** Tracks the pointer so the popup stays open while it is covered. */
                public void mouseEntered(MouseEvent event) {
                    cancelHomeHide();
                }

                /** Removes the cross when the pointer leaves the plot. */
                public void mouseExited(MouseEvent event) {
                    scheduleHomeHide();
                }

                /** Handles a click on this control. */
                public void mousePressed(MouseEvent event) {
                    choosePage(name);
                }
            });
            homeMenu.add(item);
        }
        homeMenu.show(source, 0, source.getHeight());
    }

    /** Closes the list and sends page: plus the chosen name. */
    private void choosePage(String name) {
        cancelHomeHide();
        if (homeMenu != null) {
            homeMenu.setVisible(false);
        }
        tell("page:" + name);
    }

    /** Closes the page list shortly after the pointer leaves it. */
    private void scheduleHomeHide() {
        if (homeHide == null) {
            homeHide = new Timer(300, new ActionListener() {
                /** Sends this control's command to the window. */
                public void actionPerformed(ActionEvent event) {
                    if (pointerOverHome()) {
                        homeHide.restart();
                        return;
                    }
                    if (homeMenu != null) {
                        homeMenu.setVisible(false);
                    }
                }
            });
            homeHide.setRepeats(false);
        }
        homeHide.restart();
    }

    /** True while the pointer is still on the house or on the open list. */
    private boolean pointerOverHome() {
        PointerInfo info = MouseInfo.getPointerInfo();
        if (info == null) {
            return false;
        }
        Point screen = info.getLocation();
        return covers(homeMenu, screen, 8) || covers(homeTool, screen, 4);
    }

    /** True when the pointer is over this component. */
    private static boolean covers(Component component, Point screen, int pad) {
        if (component == null || !component.isShowing()) {
            return false;
        }
        Point origin = component.getLocationOnScreen();
        Rectangle area = new Rectangle(
                origin.x - pad, origin.y - pad,
                component.getWidth() + pad * 2, component.getHeight() + pad * 2);
        return area.contains(screen);
    }

    /** Keeps the page list open while the pointer is still over it. */
    private void cancelHomeHide() {
        if (homeHide != null) {
            homeHide.stop();
        }
    }

    /** An icon that steps through its pictures on each click. It starts on the first picture. */
    private JLabel cycle(String name, boolean ppi, String[] files) {
        return cycle(name, ppi, files, 0);
    }

    /** An icon that steps through its pictures. start is the picture showing when the window opens. */
    private JLabel cycle(String name, boolean ppi, String[] files, int start) {
        ImageIcon[] frames = new ImageIcon[files.length];
        for (int i = 0; i < files.length; i++) {
            frames[i] = icon(files[i]);
        }
        return new Tool(name, ppi, frames, true, start);
    }

    /** An icon that sends one command. */
    private JLabel plain(final String name, boolean ppi, String file) {
        final Tool tool = new Tool(name, ppi, new ImageIcon[] {icon(file)}, false, 0);
        if ("clock".equals(name)) {
            tool.setExtra(new Runnable() {
                /** Runs this icon's extra action. */
                public void run() {
                    showClocks(tool);
                }
            });
        } else if ("calculator".equals(name)) {
            tool.setExtra(new Runnable() {
                /** Runs this icon's extra action. */
                public void run() {
                    showCalculator();
                }
            });
        } else if ("stopwatch".equals(name)) {
            tool.setExtra(new Runnable() {
                /** Runs this icon's extra action. */
                public void run() {
                    showStopwatch();
                }
            });
        }
        return tool;
    }

    /** Opens the map menu. */
    private JLabel mapButton() {
        final Tool tool = new Tool("map", true, new ImageIcon[] {icon("diamond.png")}, false, 0);
        tool.setExtra(new Runnable() {
            /** Runs this icon's extra action. */
            public void run() {
                showMapMenu(tool);
            }
        });
        return tool;
    }

    /**
     * SINGLE / MULTIPLE selection-mode drop-down on the tool row.
     * Sends {@code select:SINGLE} or {@code select:MULTIPLE} when the choice changes.
     */
    private JLabel selectionModeButton() {
        selectionModeChip = chip(selectionMode + "  ▼", new Color(40, 110, 180), Color.WHITE);
        selectionModeChip.setPreferredSize(new Dimension(108, 28));
        selectionModeChip.setFont(new Font("Dialog", Font.BOLD, 12));
        selectionModeChip.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent event) {
                showSelectionModeMenu(selectionModeChip);
            }
        });
        return selectionModeChip;
    }

    /** Popup with SINGLE and MULTIPLE. */
    private void showSelectionModeMenu(Component source) {
        JPopupMenu menu = new JPopupMenu();
        addSelectionModeItem(menu, "SINGLE");
        addSelectionModeItem(menu, "MULTIPLE");
        menu.show(source, 0, source.getHeight());
    }

    private void addSelectionModeItem(JPopupMenu menu, final String mode) {
        JMenuItem item = new JMenuItem(mode);
        item.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                selectionMode = mode;
                if (selectionModeChip != null) {
                    selectionModeChip.setText(mode + "  ▼");
                }
                tell("select:" + mode);
            }
        });
        menu.add(item);
    }

    /** Current SINGLE / MULTIPLE selection mode. */
    public String getSelectionMode() {
        return selectionMode;
    }

    /**
     * Own Ship / Torpedo / Launch POV drop-down on the tool row.
     * Starts showing "Own Ship POV"; choosing an item shows that name without the POV suffix
     * and sends {@code pov:Own Ship}, {@code pov:Torpedo}, or {@code pov:Launch}.
     */
    private JLabel povModeButton() {
        povModeChip = chip("Own Ship POV  ▼", new Color(40, 110, 180), Color.WHITE);
        povModeChip.setPreferredSize(new Dimension(132, 28));
        povModeChip.setFont(new Font("Dialog", Font.BOLD, 12));
        povModeChip.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent event) {
                showPovModeMenu(povModeChip);
            }
        });
        return povModeChip;
    }

    /** Popup with Own Ship, Torpedo, and Launch. */
    private void showPovModeMenu(Component source) {
        JPopupMenu menu = new JPopupMenu();
        addPovModeItem(menu, "Own Ship");
        addPovModeItem(menu, "Torpedo");
        addPovModeItem(menu, "Launch");
        menu.show(source, 0, source.getHeight());
    }

    private void addPovModeItem(JPopupMenu menu, final String mode) {
        JMenuItem item = new JMenuItem(mode);
        item.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                povMode = mode;
                if (povModeChip != null) {
                    povModeChip.setText(mode + "  ▼");
                }
                tell("pov:" + mode);
            }
        });
        menu.add(item);
    }

    /** Current POV mode: "Own Ship", "Torpedo", or "Launch". */
    public String getPovMode() {
        return povMode;
    }

    /** Map on, map off, and the colour schemes. */
    private void showMapMenu(final Component source) {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem map = new JMenuItem(mapOn ? "Map Off" : "Map On");
        map.addActionListener(new ActionListener() {
            /** Runs when this control is used. */
            public void actionPerformed(ActionEvent event) {
                mapOn = !mapOn;
                tell(mapOn ? "map:on:ppi" : "map:off:ppi");
            }
        });
        JMenuItem zoom = new JMenuItem("Map Zoom");
        zoom.setEnabled(false);
        JMenu scheme = new JMenu("Color Scheme");
        String[] colors = {
            "Day Bright", "Day_Black Back", "Dusk_Black Back", "Night_Bright", "Night_Filter"
        };
        for (int i = 0; i < colors.length; i++) {
            final String color = colors[i];
            JMenuItem item = new JMenuItem(color);
            item.addActionListener(new ActionListener() {
                /** Sends this control's command to the window. */
                public void actionPerformed(ActionEvent event) {
                    tell("color:" + color + ":ppi");
                }
            });
            scheme.add(item);
        }
        JMenuItem group = new JMenuItem("Display Group");
        group.setEnabled(false);
        menu.add(map);
        menu.add(zoom);
        menu.add(scheme);
        menu.add(group);
        menu.show(source, 0, source.getHeight());
    }

    /** The Mumbai and GMT clock popup. */
    private void showClocks(Component source) {
        final JPopupMenu menu = new JPopupMenu();
        final JLabel mumbai = new JLabel(" ");
        final JLabel gmt = new JLabel(" ");
        mumbai.setBorder(BorderFactory.createEmptyBorder(6, 10, 2, 10));
        gmt.setBorder(BorderFactory.createEmptyBorder(2, 10, 6, 10));
        menu.add(mumbai);
        menu.add(gmt);
        final SimpleDateFormat mumbaiClock = clock("Asia/Kolkata");
        final SimpleDateFormat gmtClock = clock("GMT+2");
        final Timer timer = new Timer(1000, new ActionListener() {
            /** Runs when this control is used. */
            public void actionPerformed(ActionEvent event) {
                Date now = new Date();
                mumbai.setText("Mumbai  " + mumbaiClock.format(now));
                gmt.setText("GMT+2   " + gmtClock.format(now));
            }
        });
        timer.setInitialDelay(0);
        timer.start();
        menu.addPopupMenuListener(new PopupMenuListener() {
            /** Tracks whether this popup is open. */
            public void popupMenuWillBecomeInvisible(PopupMenuEvent event) {
                timer.stop();
            }

            /** Tracks whether this popup is open. */
            public void popupMenuCanceled(PopupMenuEvent event) {
                timer.stop();
            }

            /** Tracks whether this popup is open. */
            public void popupMenuWillBecomeVisible(PopupMenuEvent event) {
            }
        });
        menu.show(source, 0, source.getHeight());
    }

    /** A clock formatted for that time zone. */
    private static SimpleDateFormat clock(String zone) {
        SimpleDateFormat format = new SimpleDateFormat("HH:mm:ss");
        format.setTimeZone(TimeZone.getTimeZone(zone));
        return format;
    }

    /** Opens the calculator window. */
    private void showCalculator() {
        final JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Calculator");
        dialog.setLayout(new BorderLayout());
        final JTextField display = new JTextField("0");
        display.setEditable(false);
        display.setHorizontalAlignment(SwingConstants.RIGHT);
        display.setFont(new Font("Dialog", Font.BOLD, 18));
        dialog.add(display, BorderLayout.NORTH);
        JPanel keys = new JPanel(new GridLayout(4, 4, 4, 4));
        String[] labels = {
            "7", "8", "9", "/",
            "4", "5", "6", "*",
            "1", "2", "3", "-",
            "0", "C", "=", "+"
        };
        final String[] pending = new String[] {""};
        final double[] left = new double[] {0};
        final boolean[] fresh = new boolean[] {true};
        for (int i = 0; i < labels.length; i++) {
            final String label = labels[i];
            JButton key = new JButton(label);
            key.addActionListener(new ActionListener() {
                /** Runs when this control is used. */
                public void actionPerformed(ActionEvent event) {
                    pressCalculator(display, label, pending, left, fresh);
                }
            });
            keys.add(key);
        }
        dialog.add(keys, BorderLayout.CENTER);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    /** Press Calculator. */
    private static void pressCalculator(JTextField display, String key, String[] pending,
            double[] left, boolean[] fresh) {
        if ("C".equals(key)) {
            display.setText("0");
            pending[0] = "";
            left[0] = 0;
            fresh[0] = true;
            return;
        }
        if ("=".equals(key)) {
            display.setText(applyOp(left[0], pending[0], number(display.getText())));
            pending[0] = "";
            fresh[0] = true;
            return;
        }
        if ("+".equals(key) || "-".equals(key) || "*".equals(key) || "/".equals(key)) {
            left[0] = number(display.getText());
            pending[0] = key;
            fresh[0] = true;
            return;
        }
        if (fresh[0] || "0".equals(display.getText())) {
            display.setText(key);
            fresh[0] = false;
        } else {
            display.setText(display.getText() + key);
        }
    }

    /** Apply Op. */
    private static String applyOp(double left, String op, double right) {
        double result = right;
        if ("+".equals(op)) {
            result = left + right;
        } else if ("-".equals(op)) {
            result = left - right;
        } else if ("*".equals(op)) {
            result = left * right;
        } else if ("/".equals(op) && right != 0) {
            result = left / right;
        }
        if (result == Math.rint(result)) {
            return Long.toString(Math.round(result));
        }
        return Double.toString(result);
    }

    /** Number. */
    private static double number(String text) {
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    /** Opens the stopwatch window. */
    private void showStopwatch() {
        final JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Stopwatch");
        final JLabel time = new JLabel("00:00.0", SwingConstants.CENTER);
        time.setFont(new Font("Dialog", Font.BOLD, 28));
        time.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        final long[] started = new long[] {0};
        final long[] accumulated = new long[] {0};
        final boolean[] running = new boolean[] {false};
        final Timer timer = new Timer(100, new ActionListener() {
            /** Runs when this control is used. */
            public void actionPerformed(ActionEvent event) {
                long elapsed = accumulated[0];
                if (running[0]) {
                    elapsed += System.currentTimeMillis() - started[0];
                }
                time.setText(formatWatch(elapsed));
            }
        });
        final JButton toggle = new JButton("Start");
        toggle.addActionListener(new ActionListener() {
            /** Runs when this control is used. */
            public void actionPerformed(ActionEvent event) {
                JButton button = (JButton) event.getSource();
                if (running[0]) {
                    accumulated[0] += System.currentTimeMillis() - started[0];
                    running[0] = false;
                    button.setText("Start");
                } else {
                    started[0] = System.currentTimeMillis();
                    running[0] = true;
                    button.setText("Stop");
                    timer.start();
                }
            }
        });
        JButton reset = new JButton("Reset");
        reset.addActionListener(new ActionListener() {
            /** Runs when this control is used. */
            public void actionPerformed(ActionEvent event) {
                running[0] = false;
                accumulated[0] = 0;
                time.setText("00:00.0");
                toggle.setText("Start");
            }
        });
        JPanel buttons = new JPanel();
        buttons.add(toggle);
        buttons.add(reset);
        dialog.add(time, BorderLayout.CENTER);
        dialog.add(buttons, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    /** Format Watch. */
    private static String formatWatch(long millis) {
        long tenths = (millis / 100) % 10;
        long seconds = (millis / 1000) % 60;
        long minutes = millis / 60000;
        String secondText = seconds < 10 ? "0" + seconds : Long.toString(seconds);
        String minuteText = minutes < 10 ? "0" + minutes : Long.toString(minutes);
        return minuteText + ":" + secondText + "." + tenths;
    }

    /** Tell. */
    private void tell(String command) {
        if (listener != null) {
            listener.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, command));
        }
    }

    /** Sends this control's command to the window. */
    private static ImageIcon icon(String name) {
        URL url = CommonHeader.class.getResource("/icons/" + name);
        if (url == null) {
            return new ImageIcon();
        }
        Image scaled = new ImageIcon(url).getImage().getScaledInstance(ICON, ICON, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    /**
     * The range scale. Right steps up, left steps down.
     * 0.125 Nm is the bottom, so the left mark is gray there.
     * 2048 Nm is the top, so the right mark is gray there.
     * Each step is sent as range: plus the number plus :ppi.
     */
    private final class RangeScale extends JPanel {

        private static final long serialVersionUID = 1L;

        private final double[] steps = {
            0.125, 0.25, 0.5, 1, 2, 3, 6, 12, 24, 36, 48, 64, 128, 256, 1024, 2048
        };
        private final String[] labels = {
            "0.125", "0.250", "0.500", "1.0", "2.0", "3.0", "6.0",
            "12", "24", "36", "48", "64", "128", "256", "1024", "2048"
        };
        private final Color armedColor = new Color(70, 160, 220);
        private final Color idleColor = new Color(150, 150, 154);
        private final Color ink = new Color(186, 214, 240);

        private final Caret down = new Caret(true);
        private final Caret up = new Caret(false);
        private final JLabel value = new JLabel("", SwingConstants.CENTER);
        /** 36 Nm, the length the rings are drawn at, so the picture starts at true size. */
        private int index = 9;

        private RangeScale() {
            super(new FlowLayout(FlowLayout.CENTER, 2, 2));
            setOpaque(false);
            value.setFont(new Font("Dialog", Font.PLAIN, 12));
            value.setForeground(ink);
            value.setOpaque(true);
            value.setBackground(new Color(10, 16, 28));
            value.setBorder(BorderFactory.createLineBorder(armedColor));
            value.setPreferredSize(new Dimension(72, 22));
            add(down);
            add(value);
            add(up);
            showStep();
        }

        /** Paint the current step and tell the window, unless the mark is gray. */
        private void step(int next) {
            if (next < 0 || next >= steps.length || next == index) {
                return;
            }
            index = next;
            showStep();
            tell("range:" + steps[index] + ":ppi");
        }

        /** The number, and which marks can still be clicked. */
        private void showStep() {
            String text = labels[index] + " Nm";
            value.setText(text);
            rangeText = text;
            down.setArmed(index > 0);
            up.setArmed(index < steps.length - 1);
        }

        /** One arrow. Gray means that direction is not available. */
        private final class Caret extends JPanel {

            private static final long serialVersionUID = 1L;

            private final boolean left;
            private boolean armed = true;

            private Caret(final boolean left) {
                this.left = left;
                setOpaque(false);
                setPreferredSize(new Dimension(16, 22));
                addMouseListener(new MouseAdapter() {
                    /** Steps the range when this mark is blue. */
                    public void mousePressed(MouseEvent event) {
                        if (!armed) {
                            return;
                        }
                        step(left ? index - 1 : index + 1);
                    }
                });
            }

            /** Blue when the click will change the range, gray at the end of the list. */
            private void setArmed(boolean armed) {
                this.armed = armed;
                setCursor(Cursor.getPredefinedCursor(armed
                        ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                repaint();
            }

            protected void paintComponent(Graphics graphics) {
                int width = getWidth();
                int height = getHeight();
                int mid = height / 2;
                int[] xs;
                int[] ys;
                if (left) {
                    xs = new int[] {width - 3, 3, width - 3};
                    ys = new int[] {3, mid, height - 3};
                } else {
                    xs = new int[] {3, width - 3, 3};
                    ys = new int[] {3, mid, height - 3};
                }
                graphics.setColor(armed ? armedColor : idleColor);
                graphics.fillPolygon(xs, ys, 3);
            }
        }
    }

    private final class Tool extends JLabel {

        private static final long serialVersionUID = 1L;

        private final String name;
        private final boolean ppi;
        private final ImageIcon[] frames;
        private final boolean cycles;
        private int state;
        private Runnable extra;

        private Tool(String name, boolean ppi, ImageIcon[] frames, boolean cycles, int start) {
            this.name = name;
            this.ppi = ppi;
            this.frames = frames;
            this.cycles = cycles;
            if (start < 0 || start >= frames.length) {
                start = 0;
            }
            state = start;
            setIcon(frames[state]);
            setPreferredSize(new Dimension(36, 36));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                /** Handles a click on this control. */
                public void mousePressed(MouseEvent event) {
                    pressed();
                }
            });
        }

        /** Sets the extra. */
        private void setExtra(Runnable extra) {
            this.extra = extra;
        }

        /** Pressed. */
        private void pressed() {
            if (cycles && frames.length > 1) {
                state = (state + 1) % frames.length;
                setIcon(frames[state]);
            }
            if (extra != null) {
                extra.run();
            }
            if ("home".equals(name)) {
                return;
            }
            String command = cycles ? name + ":" + state : name;
            if (ppi) {
                command = command + ":ppi";
            }
            tell(command);
        }
    }
}
