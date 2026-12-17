package com.ecs.display.plot;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

/**
 * Torpedo Perception: contact list on the left, Cartesian plot on the right.
 * Contacts are list rows ({@code B.… R.…} + placeholder Set).
 * Plot points are separate (X/Y pairs) for the graph beside the list.
 * One torpedo's data at a time.
 */
public class TorpedoPerceptionGraph extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color BG = new Color(18, 18, 20);
    private static final Color AXIS = new Color(200, 200, 200);
    private static final Color CURVE = new Color(48, 196, 72);
    private static final Color ROW_BG = new Color(36, 36, 40);
    private static final Color SET_BG = new Color(40, 120, 200);
    private static final Color INK = new Color(230, 230, 230);
    private static final Font LABEL = new Font("Dialog", Font.PLAIN, 11);

    private static final double DEFAULT_X_MIN = 0;
    private static final double DEFAULT_X_MAX = 6;
    private static final double DEFAULT_Y_MIN = 0;
    private static final double DEFAULT_Y_MAX = 600;

    private final JPanel contactList = new JPanel();
    private final Plot plot = new Plot();
    private final ArrayList contacts = new ArrayList();
    private final ArrayList plotX = new ArrayList();
    private final ArrayList plotY = new ArrayList();

    private double xMin = DEFAULT_X_MIN;
    private double xMax = DEFAULT_X_MAX;
    private double yMin = DEFAULT_Y_MIN;
    private double yMax = DEFAULT_Y_MAX;

    public TorpedoPerceptionGraph() {
        super(new BorderLayout(6, 0));
        setBackground(BG);
        setOpaque(true);
        setPreferredSize(new Dimension(420, 220));

        contactList.setLayout(new BoxLayout(contactList, BoxLayout.Y_AXIS));
        contactList.setBackground(BG);
        contactList.setOpaque(true);
        JScrollPane scroll = new JScrollPane(contactList);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setPreferredSize(new Dimension(168, 100));
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        add(scroll, BorderLayout.WEST);
        add(plot, BorderLayout.CENTER);
        rebuildContactRows();
    }

    /**
     * Visible plot X range. Max must be greater than min.
     * Default 0…6 (units are yours).
     */
    public void setPlotXRange(double min, double max) {
        if (max <= min) {
            return;
        }
        xMin = min;
        xMax = max;
        plot.repaint();
    }

    /**
     * Visible plot Y range. Max must be greater than min.
     * Y increases downward (0 at top), like depth. Default 0…600.
     */
    public void setPlotYRange(double min, double max) {
        if (max <= min) {
            return;
        }
        yMin = min;
        yMax = max;
        plot.repaint();
    }

    /**
     * Replace the contact list.
     * {@code bearings} and {@code ranges} are the same length.
     * Optional {@code ids} may be null or shorter; missing ids use 1-based row numbers.
     */
    public void setContactsBulk(double[] bearings, double[] ranges, String[] ids) {
        contacts.clear();
        if (bearings == null || ranges == null || bearings.length != ranges.length) {
            rebuildContactRows();
            return;
        }
        for (int i = 0; i < bearings.length; i++) {
            String id = "";
            if (ids != null && i < ids.length && ids[i] != null) {
                id = ids[i];
            } else {
                id = Integer.toString(i + 1);
            }
            contacts.add(new PerceptionContact(id, bearings[i], ranges[i]));
        }
        rebuildContactRows();
    }

    /** Replace the contact list. */
    public void setContactsBulk(PerceptionContact[] rows) {
        contacts.clear();
        if (rows != null) {
            for (int i = 0; i < rows.length; i++) {
                if (rows[i] != null) {
                    contacts.add(rows[i]);
                }
            }
        }
        rebuildContactRows();
    }

    /** Append one contact row. */
    public void addContact(double bearing, double range) {
        String id = Integer.toString(contacts.size() + 1);
        contacts.add(new PerceptionContact(id, bearing, range));
        rebuildContactRows();
    }

    /** Append one contact row. */
    public void addContact(PerceptionContact contact) {
        if (contact == null) {
            return;
        }
        contacts.add(contact);
        rebuildContactRows();
    }

    /** Clear the contact list. The plot points stay. */
    public void clearContacts() {
        contacts.clear();
        rebuildContactRows();
    }

    /**
     * Replace the plot line. Arrays are the same length.
     * X/Y units are yours; defaults show 0…6 on X and 0…600 on Y (downward).
     */
    public void setPlotBulk(double[] x, double[] y) {
        plotX.clear();
        plotY.clear();
        if (x == null || y == null || x.length != y.length) {
            plot.repaint();
            return;
        }
        for (int i = 0; i < x.length; i++) {
            plotX.add(new Double(x[i]));
            plotY.add(new Double(y[i]));
        }
        growPlotToFit();
        plot.repaint();
    }

    /** Append one plot sample. */
    public void addPlotPoint(double x, double y) {
        plotX.add(new Double(x));
        plotY.add(new Double(y));
        growPlotToFit();
        plot.repaint();
    }

    /** Clear the plot line. Contact rows stay. */
    public void clearPlot() {
        plotX.clear();
        plotY.clear();
        plot.repaint();
    }

    /** Clear contacts and plot. Axes stay. */
    public void clear() {
        clearContacts();
        clearPlot();
    }

    private void growPlotToFit() {
        for (int i = 0; i < plotX.size(); i++) {
            double x = ((Double) plotX.get(i)).doubleValue();
            double y = ((Double) plotY.get(i)).doubleValue();
            while (x > xMax) {
                xMax = xMax <= 0 ? DEFAULT_X_MAX : xMax * 2.0;
            }
            while (y > yMax) {
                yMax = yMax <= 0 ? DEFAULT_Y_MAX : yMax * 2.0;
            }
            if (x < xMin) {
                xMin = x;
            }
            if (y < yMin) {
                yMin = y;
            }
        }
    }

    private void rebuildContactRows() {
        contactList.removeAll();
        if (contacts.isEmpty()) {
            JLabel empty = new JLabel(" ");
            empty.setPreferredSize(new Dimension(10, 8));
            contactList.add(empty);
        }
        for (int i = 0; i < contacts.size(); i++) {
            PerceptionContact row = (PerceptionContact) contacts.get(i);
            contactList.add(contactRow(row, i));
            contactList.add(Box.createVerticalStrut(4));
        }
        contactList.revalidate();
        contactList.repaint();
    }

    private JPanel contactRow(PerceptionContact row, int index) {
        String label = row.getId().length() == 0 ? Integer.toString(index + 1) : row.getId();
        String text = label + "  B." + format(row.getBearing()) + " R" + format(row.getRange());

        JLabel value = new JLabel(text);
        value.setForeground(INK);
        value.setFont(LABEL);
        value.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 4));

        JButton set = new JButton("Set");
        set.setFont(LABEL);
        set.setForeground(Color.WHITE);
        set.setBackground(SET_BG);
        set.setOpaque(true);
        set.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        set.setFocusPainted(false);
        // Placeholder: no action yet.

        JPanel line = new JPanel(new BorderLayout(4, 0));
        line.setBackground(ROW_BG);
        line.setOpaque(true);
        line.setBorder(BorderFactory.createLineBorder(new Color(70, 70, 74)));
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        line.setAlignmentX(0f);
        line.add(value, BorderLayout.CENTER);
        line.add(set, BorderLayout.EAST);
        return line;
    }

    private static String format(double value) {
        if (Math.abs(value - Math.rint(value)) < 0.000001d) {
            return Long.toString(Math.round(value));
        }
        long hundredths = Math.round(value * 100.0);
        return Double.toString(hundredths / 100.0);
    }

    private final class Plot extends JPanel {

        private static final long serialVersionUID = 1L;

        private Plot() {
            setBackground(BG);
            setOpaque(true);
        }

        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int left = 44;
            int top = 12;
            int plotW = getWidth() - left - 12;
            int plotH = getHeight() - top - 24;
            if (plotW < 30 || plotH < 30) {
                g.dispose();
                return;
            }

            g.setColor(AXIS);
            g.setStroke(new BasicStroke(1f));
            g.drawLine(left, top, left, top + plotH);
            g.drawLine(left, top + plotH, left + plotW, top + plotH);
            g.setFont(LABEL);
            drawTicks(g, left, top, plotW, plotH);

            g.setColor(CURVE);
            g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int lastX = 0;
            int lastY = 0;
            boolean pen = false;
            for (int i = 0; i < plotX.size(); i++) {
                double x = ((Double) plotX.get(i)).doubleValue();
                double y = ((Double) plotY.get(i)).doubleValue();
                int px = xPixel(x, left, plotW);
                int py = yPixel(y, top, plotH);
                if (pen) {
                    g.drawLine(lastX, lastY, px, py);
                }
                lastX = px;
                lastY = py;
                pen = true;
            }
            g.dispose();
        }

        private void drawTicks(Graphics2D g, int left, int top, int plotW, int plotH) {
            double xStep = tickStep(xMax - xMin);
            double yStep = tickStep(yMax - yMin);
            double xStart = Math.ceil(xMin / xStep) * xStep;
            for (double x = xStart; x <= xMax + xStep * 0.001; x += xStep) {
                int px = xPixel(x, left, plotW);
                g.setColor(AXIS);
                g.drawLine(px, top + plotH, px, top + plotH + 3);
                String text = formatTick(x);
                int tw = g.getFontMetrics().stringWidth(text);
                g.drawString(text, px - tw / 2, top + plotH + 16);
            }
            double yStart = Math.ceil(yMin / yStep) * yStep;
            for (double y = yStart; y <= yMax + yStep * 0.001; y += yStep) {
                int py = yPixel(y, top, plotH);
                g.setColor(AXIS);
                g.drawLine(left - 3, py, left, py);
                String text = formatTick(y);
                int tw = g.getFontMetrics().stringWidth(text);
                g.drawString(text, left - 6 - tw, py + 4);
            }
        }

        private int xPixel(double x, int left, int plotW) {
            double t = (x - xMin) / (xMax - xMin);
            return left + (int) Math.round(t * plotW);
        }

        /** Y increases downward. */
        private int yPixel(double y, int top, int plotH) {
            double t = (y - yMin) / (yMax - yMin);
            return top + (int) Math.round(t * plotH);
        }

        private String formatTick(double value) {
            if (Math.abs(value - Math.rint(value)) < 0.000001d) {
                return Long.toString(Math.round(value));
            }
            return Double.toString(value);
        }

        private double tickStep(double span) {
            if (span <= 0) {
                return 1;
            }
            double raw = span / 4.0;
            double mag = Math.pow(10, Math.floor(Math.log(raw) / Math.log(10)));
            if (mag == 0) {
                return 1;
            }
            double norm = raw / mag;
            double step;
            if (norm < 1.5) {
                step = 1;
            } else if (norm < 3.5) {
                step = 2;
            } else if (norm < 7.5) {
                step = 5;
            } else {
                step = 10;
            }
            return step * mag;
        }
    }
}
