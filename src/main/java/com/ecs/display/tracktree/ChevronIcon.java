package com.ecs.display.tracktree;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.Icon;

/** The wide V at the right end of a drop-down bar. ^ when pointing up. */
final class ChevronIcon implements Icon {

    private final int width;
    private final int height;
    private final Color color;
    private boolean up;

    ChevronIcon(int width, int height, Color color) {
        this.width = width;
        this.height = height;
        this.color = color;
    }

    void setUp(boolean up) {
        this.up = up;
    }

    public int getIconWidth() {
        return width;
    }

    public int getIconHeight() {
        return height;
    }

    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int top = y + 1;
            int bottom = y + height - 1;
            int middle = x + width / 2;
            if (up) {
                g2.drawLine(x, bottom, middle, top);
                g2.drawLine(middle, top, x + width - 1, bottom);
            } else {
                g2.drawLine(x, top, middle, bottom);
                g2.drawLine(middle, bottom, x + width - 1, top);
            }
        } finally {
            g2.dispose();
        }
    }
}
