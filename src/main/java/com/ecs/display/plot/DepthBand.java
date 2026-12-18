package com.ecs.display.plot;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.GeneralPath;

import javax.swing.JPanel;

/**
 * Depth Band beside the Depth Window. No time axis: only depth.
 * Ownship is the right-angled triangle. The reversed-rainbow mark is a separate depth.
 * Both marks move down as depth increases and up as it decreases.
 */
public class DepthBand extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color BG = new Color(12, 12, 14);
    private static final Color AXIS = new Color(200, 200, 200);
    private static final Color LABEL = new Color(220, 220, 220);
    private static final Color OWN_SHIP = new Color(64, 140, 220);
    private static final Color MARKER = new Color(240, 240, 240);
    private static final Color LIMIT = new Color(196, 48, 48);
    private static final Font TICK_FONT = new Font("Dialog", Font.PLAIN, 11);

    private double depthMinM = 0;
    private double depthMaxM = 600;
    private double ownshipDepthM;
    private boolean ownshipOn;
    private double markerDepthM;
    private boolean markerOn;
    private double ceilingDepthM;
    private boolean ceilingOn;
    private double floorDepthM;
    private boolean floorOn;

    public DepthBand() {
        setBackground(BG);
        setOpaque(true);
        setPreferredSize(new Dimension(246, 170));
    }

    /** Visible depth axis. Max must be greater than min. */
    public void setYRange(double min, double max) {
        if (max <= min) {
            return;
        }
        depthMinM = min;
        depthMaxM = max;
        repaint();
    }

    public double getDepthMinM() {
        return depthMinM;
    }

    public double getDepthMaxM() {
        return depthMaxM;
    }

    /** Ownship depth in metres. Drawn as the blue right-angled triangle. */
    public void setOwnshipDepth(double depthM) {
        ownshipDepthM = depthM;
        ownshipOn = true;
        repaint();
    }

    /** Reversed-rainbow marker depth in metres. */
    public void setMarkerDepth(double depthM) {
        markerDepthM = depthM;
        markerOn = true;
        repaint();
    }

    /** Optional red ceiling line. */
    public void setCeilingDepth(double depthM) {
        ceilingDepthM = depthM;
        ceilingOn = true;
        repaint();
    }

    /** Optional red floor line. */
    public void setFloorDepth(double depthM) {
        floorDepthM = depthM;
        floorOn = true;
        repaint();
    }

    /** Clears marks. The depth axis stays. */
    public void clear() {
        ownshipOn = false;
        markerOn = false;
        ceilingOn = false;
        floorOn = false;
        repaint();
    }

    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int left = 10;
        int right = 28;
        int top = 14;
        int bottom = 18;
        int bandW = getWidth() - left - right;
        int bandH = getHeight() - top - bottom;
        if (bandW < 12 || bandH < 20) {
            g.dispose();
            return;
        }

        int axisX = left + bandW + 4;
        g.setColor(AXIS);
        g.setStroke(new BasicStroke(1f));
        g.drawLine(axisX, top, axisX, top + bandH);
        g.drawRect(left, top, bandW, bandH);
        drawTicks(g, axisX, top, bandH);

        Graphics2D clipped = (Graphics2D) g.create();
        clipped.setClip(left, top, bandW, bandH);
        if (ceilingOn) {
            drawLimit(clipped, ceilingDepthM, left, bandW, top, bandH);
        }
        if (floorOn) {
            drawLimit(clipped, floorDepthM, left, bandW, top, bandH);
        }
        if (markerOn) {
            drawRainbow(clipped, markerDepthM, left, bandW, top, bandH);
        }
        if (ownshipOn) {
            drawOwnship(clipped, ownshipDepthM, left, bandW, top, bandH);
        }
        clipped.dispose();
        g.dispose();
    }

    private void drawTicks(Graphics2D g, int axisX, int top, int bandH) {
        g.setFont(TICK_FONT);
        double step = tickStep(depthMaxM - depthMinM);
        double start = Math.ceil(depthMinM / step) * step;
        for (double y = start; y <= depthMaxM + step * 0.001; y += step) {
            int py = yPixel(y, top, bandH);
            g.setColor(AXIS);
            g.drawLine(axisX, py, axisX + 4, py);
            g.setColor(LABEL);
            g.drawString(format(y), axisX + 6, py + 4);
        }
    }

    private void drawLimit(Graphics2D g, double depthM, int left, int bandW, int top, int bandH) {
        int py = yPixel(depthM, top, bandH);
        g.setColor(LIMIT);
        g.setStroke(new BasicStroke(1.2f));
        g.drawLine(left + 1, py, left + bandW - 1, py);
    }

    private void drawOwnship(Graphics2D g, double depthM, int left, int bandW, int top, int bandH) {
        int py = yPixel(depthM, top, bandH);
        int tipX = left + bandW - 2;
        int size = 10;
        GeneralPath tri = new GeneralPath();
        tri.moveTo(tipX, py);
        tri.lineTo(tipX - size, py - size / 2.0);
        tri.lineTo(tipX - size, py + size / 2.0);
        tri.closePath();
        g.setColor(OWN_SHIP);
        g.fill(tri);
        g.setColor(OWN_SHIP.brighter());
        g.setStroke(new BasicStroke(1f));
        g.draw(tri);
    }

    /** White arcs opening downward — the reversed rainbow. */
    private void drawRainbow(Graphics2D g, double depthM, int left, int bandW, int top, int bandH) {
        int cy = yPixel(depthM, top, bandH);
        int cx = left + bandW / 2;
        g.setColor(MARKER);
        g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int[] radii = new int[] { 5, 9, 13 };
        for (int i = 0; i < radii.length; i++) {
            int r = radii[i];
            g.drawArc(cx - r, cy - r, r * 2, r * 2, 200, 140);
        }
        g.fillOval(cx - 2, cy - 2, 4, 4);
    }

    /** Depth increases downward: 0 at the top. */
    private int yPixel(double y, int top, int bandH) {
        double t = (y - depthMinM) / (depthMaxM - depthMinM);
        if (t < -1) {
            t = -1;
        } else if (t > 2) {
            t = 2;
        }
        return top + (int) Math.round(t * bandH);
    }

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

    private static String format(double value) {
        if (Math.abs(value - Math.rint(value)) < 0.000001d) {
            return Long.toString(Math.round(value));
        }
        return Double.toString(value);
    }
}
