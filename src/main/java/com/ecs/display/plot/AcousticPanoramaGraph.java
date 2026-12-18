package com.ecs.display.plot;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;

import javax.swing.JPanel;

/**
 * Acoustic panorama: X × Y grid of bins with optional detection highlights.
 * Defaults match a typical bearing (−60…60) × elevation (30…−30) picture.
 * One torpedo's data at a time; replace or append via bulk / single / clear.
 */
public class AcousticPanoramaGraph extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color BG = new Color(8, 8, 10);
    private static final Color AXIS = new Color(210, 210, 210);
    private static final Color BIN = new Color(70, 78, 92);
    private static final Color BIN_EDGE = new Color(40, 44, 52);
    private static final Color HIT = new Color(230, 210, 40);
    private static final Font LABEL = new Font("Dialog", Font.PLAIN, 10);

    private static final double DEFAULT_X_MIN = -60;
    private static final double DEFAULT_X_MAX = 60;
    private static final double DEFAULT_Y_MAX = 30;
    private static final double DEFAULT_Y_MIN = -30;

    private double xMin = DEFAULT_X_MIN;
    private double xMax = DEFAULT_X_MAX;
    /** Drawn at the top of the plot. */
    private double yTop = DEFAULT_Y_MAX;
    /** Drawn at the bottom of the plot. */
    private double yBottom = DEFAULT_Y_MIN;
    private final ArrayList hits = new ArrayList();

    public AcousticPanoramaGraph() {
        setBackground(BG);
        setOpaque(true);
        setPreferredSize(new Dimension(420, 220));
    }

    /**
     * Visible X range. Max must be greater than min.
     * Default −60…60 (relative bearing degrees is typical).
     */
    public void setXRange(double min, double max) {
        if (max <= min) {
            return;
        }
        xMin = min;
        xMax = max;
        repaint();
    }

    /**
     * Visible Y range. {@code top} is drawn at the top of the plot, {@code bottom} at the bottom.
     * Default top=30, bottom=−30 (elevation degrees is typical).
     */
    public void setYRange(double top, double bottom) {
        if (top == bottom) {
            return;
        }
        yTop = top;
        yBottom = bottom;
        repaint();
    }

    /**
     * Replace every hit. Arrays are the same length.
     * {@code x} / {@code y} are axis values; {@code level} is 0…1 strength (may be null → 1.0).
     */
    public void setBulk(double[] x, double[] y, double[] level) {
        hits.clear();
        if (x == null || y == null || x.length != y.length) {
            repaint();
            return;
        }
        for (int i = 0; i < x.length; i++) {
            double lv = 1.0;
            if (level != null && i < level.length) {
                lv = level[i];
            }
            hits.add(new PanoramaHit(x[i], y[i], lv));
        }
        growToFit();
        repaint();
    }

    /** Replace every hit with these samples. */
    public void setBulk(PanoramaHit[] samples) {
        hits.clear();
        if (samples != null) {
            for (int i = 0; i < samples.length; i++) {
                if (samples[i] != null) {
                    hits.add(samples[i]);
                }
            }
        }
        growToFit();
        repaint();
    }

    /** Append one hit. Level is clamped to 0…1 when painted. */
    public void addHit(double x, double y, double level) {
        hits.add(new PanoramaHit(x, y, level));
        growToFit();
        repaint();
    }

    /** Append one hit. */
    public void addHit(PanoramaHit hit) {
        if (hit == null) {
            return;
        }
        hits.add(hit);
        growToFit();
        repaint();
    }

    /** Drop every hit. Axes stay. */
    public void clear() {
        hits.clear();
        repaint();
    }

    /** Widens axes so every hit stays in view (doubling-style growth from defaults). */
    private void growToFit() {
        for (int i = 0; i < hits.size(); i++) {
            PanoramaHit hit = (PanoramaHit) hits.get(i);
            while (hit.getX() < xMin) {
                xMin = xMin - (xMax - xMin);
            }
            while (hit.getX() > xMax) {
                xMax = xMax + (xMax - xMin);
            }
            double yHi = yTop > yBottom ? yTop : yBottom;
            double yLo = yTop > yBottom ? yBottom : yTop;
            if (hit.getY() > yHi) {
                if (yTop > yBottom) {
                    yTop = hit.getY();
                } else {
                    yBottom = hit.getY();
                }
            }
            if (hit.getY() < yLo) {
                if (yTop > yBottom) {
                    yBottom = hit.getY();
                } else {
                    yTop = hit.getY();
                }
            }
        }
    }

    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int left = 36;
        int right = 10;
        int top = 22;
        int bottom = 14;
        int plotW = getWidth() - left - right;
        int plotH = getHeight() - top - bottom;
        if (plotW < 40 || plotH < 40) {
            g.dispose();
            return;
        }

        drawBins(g, left, top, plotW, plotH);
        drawAxes(g, left, top, plotW, plotH);
        drawHits(g, left, top, plotW, plotH);
        g.dispose();
    }

    private void drawBins(Graphics2D g, int left, int top, int plotW, int plotH) {
        int cols = 20;
        int rows = 11;
        double cellW = plotW / (double) cols;
        double cellH = plotH / (double) rows;
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int cx = left + (int) Math.round((col + 0.5) * cellW);
                int cy = top + (int) Math.round((row + 0.5) * cellH);
                int rw = Math.max(4, (int) (cellW * 0.85));
                int rh = Math.max(3, (int) (cellH * 0.55));
                g.setColor(BIN);
                g.fillOval(cx - rw / 2, cy - rh / 2, rw, rh);
                g.setColor(BIN_EDGE);
                g.drawOval(cx - rw / 2, cy - rh / 2, rw, rh);
            }
        }
    }

    private void drawAxes(Graphics2D g, int left, int top, int plotW, int plotH) {
        g.setColor(AXIS);
        g.setStroke(new BasicStroke(1f));
        g.setFont(LABEL);
        g.drawLine(left, top, left, top + plotH);
        g.drawLine(left, top + plotH, left + plotW, top + plotH);

        double xStep = tickStep(xMax - xMin);
        double xStart = Math.ceil(xMin / xStep) * xStep;
        for (double x = xStart; x <= xMax + xStep * 0.001; x += xStep) {
            int px = xPixel(x, left, plotW);
            g.drawLine(px, top + plotH, px, top + plotH + 3);
            String text = format(x);
            int tw = g.getFontMetrics().stringWidth(text);
            g.drawString(text, px - tw / 2, top - 6);
        }

        double ySpan = yTop - yBottom;
        double yStep = tickStep(Math.abs(ySpan));
        double yLo = yTop < yBottom ? yTop : yBottom;
        double yHi = yTop < yBottom ? yBottom : yTop;
        double yStart = Math.ceil(yLo / yStep) * yStep;
        for (double y = yStart; y <= yHi + yStep * 0.001; y += yStep) {
            int py = yPixel(y, top, plotH);
            g.drawLine(left - 3, py, left, py);
            String text = format(y);
            int tw = g.getFontMetrics().stringWidth(text);
            g.drawString(text, left - 6 - tw, py + 4);
        }
    }

    private void drawHits(Graphics2D g, int left, int top, int plotW, int plotH) {
        for (int i = 0; i < hits.size(); i++) {
            PanoramaHit hit = (PanoramaHit) hits.get(i);
            int px = xPixel(hit.getX(), left, plotW);
            int py = yPixel(hit.getY(), top, plotH);
            double level = hit.getLevel();
            if (level < 0) {
                level = 0;
            } else if (level > 1) {
                level = 1;
            }
            int size = 8 + (int) Math.round(level * 10);
            int alpha = 120 + (int) Math.round(level * 135);
            g.setColor(new Color(HIT.getRed(), HIT.getGreen(), HIT.getBlue(), alpha));
            g.fillOval(px - size / 2, py - size / 2, size, size);
            g.setColor(HIT);
            g.setStroke(new BasicStroke(1.2f));
            g.drawOval(px - size / 2, py - size / 2, size, size);
        }
    }

    private int xPixel(double x, int left, int plotW) {
        double t = (x - xMin) / (xMax - xMin);
        return left + (int) Math.round(t * plotW);
    }

    private int yPixel(double y, int top, int plotH) {
        double t = (yTop - y) / (yTop - yBottom);
        return top + (int) Math.round(t * plotH);
    }

    private static double tickStep(double span) {
        if (span <= 0) {
            return 1;
        }
        double raw = span / 10.0;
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

    private static String format(double value) {
        if (Math.abs(value - Math.rint(value)) < 0.000001d) {
            return Long.toString(Math.round(value));
        }
        return Double.toString(value);
    }
}
