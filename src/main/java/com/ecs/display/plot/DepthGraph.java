package com.ecs.display.plot;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Cursor;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.ArrayList;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import com.ecs.display.form.Mono;
import com.ecs.display.plot.log.PlotLog;

/**
 * Depth Window curve. Nothing is drawn until data arrives.
 * X is a sim time index (not wall-clock seconds); Y is depth in metres.
 * {@link #setBulk} replaces the whole line. {@link #addPoint} appends one sample.
 * The gold cross follows the mouse along X. Its Y is the curve at that X.
 * Visible axis limits only change how much of that line is in view.
 */
public class DepthGraph extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color BG = new Color(18, 18, 20);
    private static final Color AXIS = new Color(186, 186, 186);
    private static final Color CURVE = new Color(226, 226, 226);
    private static final Color GOLD = new Color(214, 186, 96);
    private static final Font LABEL = new Font("Dialog", Font.PLAIN, 12);

    private final Plot plot = new Plot();
    private final JTextField xMinField = Mono.number(6);
    private final JTextField xMaxField = Mono.number(6);
    private final JTextField yMinField = Mono.number(6);
    private final JTextField yMaxField = Mono.number(6);

    private double timeIndexMin = 0;
    private double timeIndexMax = 40;
    private double depthMinM = 0;
    private double depthMaxM = 10;
    private final ArrayList<Double> timeIndexes = new ArrayList<Double>();
    private final ArrayList<Double> depthsM = new ArrayList<Double>();
    private double markerX;
    private double markerY;
    private boolean markerOn;

    public DepthGraph() {
        super(new BorderLayout());
        setBackground(BG);
        setOpaque(true);
        xMinField.setText("0");
        xMaxField.setText("40");
        yMinField.setText("0");
        yMaxField.setText("10");
        add(plot, BorderLayout.CENTER);
        add(rangeBar(), BorderLayout.SOUTH);
        listen(xMinField);
        listen(xMaxField);
        listen(yMinField);
        listen(yMaxField);
    }

    /** Visible X axis (sim time index). The max has to be greater than the min. */
    public void setXRange(double min, double max) {
        if (max <= min) {
            return;
        }
        timeIndexMin = min;
        timeIndexMax = max;
        xMinField.setText(format(min));
        xMaxField.setText(format(max));
        plot.repaint();
    }

    /** Visible Y axis (depth in metres). The max has to be greater than the min. */
    public void setYRange(double min, double max) {
        if (max <= min) {
            return;
        }
        depthMinM = min;
        depthMaxM = max;
        yMinField.setText(format(min));
        yMaxField.setText(format(max));
        plot.repaint();
    }

    /**
     * Replace the line with this set. Both arrays are the same length.
     * {@code x} values are sim time indexes; {@code y} values are depths in metres.
     * The cross stays where the mouse left it.
     */
    public void setBulk(double[] x, double[] y) {
        if (x == null) {
            PlotLog.debug("x", x, "null value encountered; returning");
            return;
        }
        if (y == null) {
            PlotLog.debug("y", y, "null value encountered; returning");
            return;
        }
        if (x.length != y.length) {
            return;
        }
        timeIndexes.clear();
        depthsM.clear();
        for (int i = 0; i < x.length; i++) {
            timeIndexes.add(new Double(x[i]));
            depthsM.add(new Double(y[i]));
        }
        plot.repaint();
    }

    /**
     * Append one sample. {@code x} is a sim time index; {@code y} is depth in metres.
     * The cross stays where the mouse left it.
     */
    public void addPoint(double x, double y) {
        timeIndexes.add(new Double(x));
        depthsM.add(new Double(y));
        plot.repaint();
    }

    /** Drop every sample. The axes stay. */
    public void clear() {
        timeIndexes.clear();
        depthsM.clear();
        plot.repaint();
    }

    /** Move the cross without adding a sample. */
    public void setMarker(double x, double y) {
        markerX = x;
        markerY = y;
        markerOn = true;
        plot.repaint();
    }

    /** The controls that set the axis limits. */
    private JPanel rangeBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        bar.setBackground(BG);
        bar.setOpaque(true);
        bar.add(caption("X min"));
        bar.add(xMinField);
        bar.add(caption("X max"));
        bar.add(xMaxField);
        bar.add(caption("Y min"));
        bar.add(yMinField);
        bar.add(caption("Y max"));
        bar.add(yMaxField);
        return bar;
    }

    /** The small label beside an axis field. */
    private static JLabel caption(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(GOLD);
        label.setFont(LABEL);
        return label;
    }

    /** Applies the axis limits when the field is left. */
    private void listen(JTextField field) {
        field.addActionListener(new ActionListener() {
            /** Runs when this control is used. */
            public void actionPerformed(ActionEvent event) {
                applyRanges();
            }
        });
        field.addFocusListener(new FocusAdapter() {
            /** Restores the hint when the field is left empty. */
            public void focusLost(FocusEvent event) {
                applyRanges();
            }
        });
    }

    /** Reads the axis fields and redraws the plot. */
    private void applyRanges() {
        Double nextXMin = read(xMinField);
        Double nextXMax = read(xMaxField);
        Double nextYMin = read(yMinField);
        Double nextYMax = read(yMaxField);
        if (nextXMin == null) {
            PlotLog.debug("nextXMin", nextXMin, "null value encountered; returning");
            return;
        }
        if (nextXMax == null) {
            PlotLog.debug("nextXMax", nextXMax, "null value encountered; returning");
            return;
        }
        if (nextYMin == null) {
            PlotLog.debug("nextYMin", nextYMin, "null value encountered; returning");
            return;
        }
        if (nextYMax == null) {
            PlotLog.debug("nextYMax", nextYMax, "null value encountered; returning");
            return;
        }
        if (nextXMax.doubleValue() <= nextXMin.doubleValue()) {
            return;
        }
        if (nextYMax.doubleValue() <= nextYMin.doubleValue()) {
            return;
        }
        timeIndexMin = nextXMin.doubleValue();
        timeIndexMax = nextXMax.doubleValue();
        depthMinM = nextYMin.doubleValue();
        depthMaxM = nextYMax.doubleValue();
        plot.repaint();
    }

    /** The number in an axis field, or the current limit when it is blank. */
    private static Double read(JTextField field) {
        String text = field.getText().trim();
        if (text.length() == 0 || ".".equals(text)) {
            return null;
        }
        try {
            return new Double(text);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /** Y of the line at this X, or null when the line does not pass that X. */
    private Double yOnGraph(double x) {
        Double found = null;
        for (int i = 0; i < timeIndexes.size() - 1; i++) {
            double x0 = timeIndexes.get(i).doubleValue();
            double x1 = timeIndexes.get(i + 1).doubleValue();
            double y0 = depthsM.get(i).doubleValue();
            double y1 = depthsM.get(i + 1).doubleValue();
            double lo = x0 < x1 ? x0 : x1;
            double hi = x0 < x1 ? x1 : x0;
            if (x < lo || x > hi) {
                continue;
            }
            if (x1 == x0) {
                found = new Double(y1);
                continue;
            }
            double t = (x - x0) / (x1 - x0);
            found = new Double(y0 + t * (y1 - y0));
        }
        return found;
    }

    /** The axis number shown in a field. */
    private static String format(double value) {
        if (Math.abs(value - Math.rint(value)) < 0.000001d) {
            return Long.toString(Math.round(value));
        }
        return Double.toString(value);
    }

    private final class Plot extends JPanel {

        private static final long serialVersionUID = 1L;

        private Plot() {
            setBackground(BG);
            setOpaque(true);
            setPreferredSize(new Dimension(420, 170));
            setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
            addMouseMotionListener(new MouseMotionAdapter() {
                /** Moves the cross with the pointer. */
                public void mouseMoved(MouseEvent event) {
                    track(event);
                }

                /** Moves the cross with the pointer. */
                public void mouseDragged(MouseEvent event) {
                    track(event);
                }
            });
            addMouseListener(new MouseAdapter() {
                /** Removes the cross when the pointer leaves the plot. */
                public void mouseExited(MouseEvent event) {
                    markerOn = false;
                    repaint();
                }
            });
        }

        /** Moves the cross to this X and the curve's Y there. */
        private void track(MouseEvent event) {
            int left = 58;
            int top = 14;
            int plotW = getWidth() - left - 14;
            int plotH = getHeight() - top - 30;
            if (plotW < 20 || plotH < 20) {
                return;
            }
            int px = event.getX();
            int py = event.getY();
            if (px < left || px > left + plotW || py < top || py > top + plotH) {
                markerOn = false;
                repaint();
                return;
            }
            markerX = timeIndexMin + (px - left) * (timeIndexMax - timeIndexMin) / plotW;
            Double onCurve = yOnGraph(markerX);
            if (onCurve == null) {
                PlotLog.debug("onCurve", onCurve, "null value encountered; returning");
                markerOn = false;
                repaint();
                return;
            }
            markerY = onCurve.doubleValue();
            markerOn = true;
            repaint();
        }

        /** Draws the axes, the curve, and the cross. */
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int left = 58;
            int top = 14;
            int plotW = getWidth() - left - 14;
            int plotH = getHeight() - top - 30;
            if (plotW < 20 || plotH < 20) {
                g.dispose();
                return;
            }

            int originX = xPixel(0, left, plotW);
            int originY = yPixel(0, top, plotH);
            boolean xZero = timeIndexMin <= 0 && timeIndexMax >= 0;
            boolean yZero = depthMinM <= 0 && depthMaxM >= 0;
            int axisX = xZero ? originX : left;
            int axisY = yZero ? originY : top + plotH;

            g.setColor(AXIS);
            g.setStroke(new BasicStroke(1f));
            g.drawLine(axisX, top, axisX, top + plotH);
            g.drawLine(left, axisY, left + plotW, axisY);
            drawTicks(g, left, top, plotW, plotH, axisX, axisY);

            Graphics2D clipped = (Graphics2D) g.create();
            clipped.setClip(left, top, plotW, plotH);
            clipped.setColor(CURVE);
            clipped.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            drawCurve(clipped, left, top, plotW, plotH);
            if (markerInside()) {
                clipped.setColor(GOLD);
                clipped.setStroke(new BasicStroke(1.2f));
                int mx = xPixel(markerX, left, plotW);
                int my = yPixel(markerY, top, plotH);
                clipped.drawLine(left, my, left + plotW, my);
                clipped.drawLine(mx, top, mx, top + plotH);
            }
            clipped.dispose();

            g.setFont(LABEL);
            g.setColor(GOLD);
            if (markerInside()) {
                int mx = xPixel(markerX, left, plotW);
                int my = yPixel(markerY, top, plotH);
                g.drawString("y", 8, my + 4);
                drawVertical(g, format(markerY), 22, my);
                g.drawString("x", axisX + 8, axisY - 6);
                g.drawString(format(markerX), mx + 6, axisY + 16);
            } else {
                g.drawString("y", 8, top + 14);
                g.drawString("x", left + 8, axisY - 6);
            }
            g.dispose();
        }

        /** Connects the points in the order they were given. */
        private void drawCurve(Graphics2D g, int left, int top, int plotW, int plotH) {
            if (timeIndexes.size() < 2) {
                return;
            }
            int lastX = 0;
            int lastY = 0;
            boolean pen = false;
            for (int i = 0; i < timeIndexes.size(); i++) {
                int px = xPixel(timeIndexes.get(i).doubleValue(), left, plotW);
                int py = yPixel(depthsM.get(i).doubleValue(), top, plotH);
                if (pen) {
                    g.drawLine(lastX, lastY, px, py);
                }
                lastX = px;
                lastY = py;
                pen = true;
            }
        }

        /** Draws the axis marks and their numbers. */
        private void drawTicks(Graphics2D g, int left, int top, int plotW, int plotH, int axisX, int axisY) {
            g.setFont(LABEL);
            g.setColor(GOLD);
            double xStep = tickStep(timeIndexMax - timeIndexMin);
            double yStep = tickStep(depthMaxM - depthMinM);
            double xStart = Math.ceil(timeIndexMin / xStep) * xStep;
            for (double x = xStart; x <= timeIndexMax + xStep * 0.001; x += xStep) {
                int px = xPixel(x, left, plotW);
                g.setColor(AXIS);
                g.drawLine(px, axisY - 3, px, axisY + 3);
                g.setColor(GOLD);
                String text = format(x);
                int width = g.getFontMetrics().stringWidth(text);
                g.drawString(text, px - width / 2, axisY + 16);
            }
            double yStart = Math.ceil(depthMinM / yStep) * yStep;
            for (double y = yStart; y <= depthMaxM + yStep * 0.001; y += yStep) {
                int py = yPixel(y, top, plotH);
                g.setColor(AXIS);
                g.drawLine(axisX - 3, py, axisX + 3, py);
                g.setColor(GOLD);
                g.drawString(format(y), axisX - 28, py + 4);
            }
        }

        /** Draws one dashed line of the cross. */
        private void drawVertical(Graphics2D g, String text, int x, int y) {
            Graphics2D turned = (Graphics2D) g.create();
            turned.rotate(-Math.PI / 2, x, y);
            int width = turned.getFontMetrics().stringWidth(text);
            turned.drawString(text, x - width / 2, y);
            turned.dispose();
        }

        /** True when the cross point is inside the plot. */
        private boolean markerInside() {
            return markerOn
                && markerX >= timeIndexMin && markerX <= timeIndexMax
                && markerY >= depthMinM && markerY <= depthMaxM;
        }

        /** The pixel for this X value. */
        private int xPixel(double x, int left, int plotW) {
            double t = (x - timeIndexMin) / (timeIndexMax - timeIndexMin);
            if (t < -1) {
                t = -1;
            } else if (t > 2) {
                t = 2;
            }
            return left + (int) Math.round(t * plotW);
        }

        /** The pixel for this Y value. */
        private int yPixel(double y, int top, int plotH) {
            double t = (depthMaxM - y) / (depthMaxM - depthMinM);
            if (t < -1) {
                t = -1;
            } else if (t > 2) {
                t = 2;
            }
            return top + (int) Math.round(t * plotH);
        }
    }

    /** The spacing between axis marks. */
    private static double tickStep(double span) {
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
