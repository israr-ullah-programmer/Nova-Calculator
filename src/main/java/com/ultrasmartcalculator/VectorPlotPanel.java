package com.ultrasmartcalculator;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

final class VectorPlotPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color BG = new Color(17, 24, 39);
    private static final Color GRID = new Color(51, 65, 85);
    private static final Color MUTED = new Color(148, 163, 184);
    private double ax = 3, ay = 1, bx = 1, by = 3;

    VectorPlotPanel() {
        setBackground(BG);
        setOpaque(true);
        setMinimumSize(new java.awt.Dimension(300, 240));
    }

    void setVectors(double ax, double ay, double bx, double by) {
        this.ax = ax;
        this.ay = ay;
        this.bx = bx;
        this.by = by;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2;
        double max = Math.max(4, Math.max(Math.max(Math.abs(ax), Math.abs(ay)), Math.max(Math.abs(bx), Math.abs(by))) * 1.4);
        double scale = Math.min((getWidth() - 70) / (2 * max), (getHeight() - 65) / (2 * max));
        if (!Double.isFinite(scale) || scale <= 0) {
            g.dispose();
            return;
        }
        g.setStroke(new BasicStroke(1));
        g.setColor(GRID);
        for (int i = -10; i <= 10; i++) {
            int offset = (int) Math.round(i * scale);
            g.drawLine(centerX + offset, 20, centerX + offset, getHeight() - 30);
            g.drawLine(20, centerY + offset, getWidth() - 20, centerY + offset);
        }
        g.setColor(MUTED);
        g.setStroke(new BasicStroke(1.5f));
        g.drawLine(20, centerY, getWidth() - 20, centerY);
        g.drawLine(centerX, 20, centerX, getHeight() - 30);

        int axp = pointX(centerX, ax, scale), ayp = pointY(centerY, ay, scale);
        int bxp = pointX(centerX, bx, scale), byp = pointY(centerY, by, scale);
        int sumX = pointX(centerX, ax + bx, scale), sumY = pointY(centerY, ay + by, scale);
        g.setColor(new Color(96, 165, 250, 55));
        g.fillPolygon(new int[]{centerX, axp, sumX, bxp}, new int[]{centerY, ayp, sumY, byp}, 4);
        arrow(g, centerX, centerY, axp, ayp, new Color(96, 165, 250));
        arrow(g, centerX, centerY, bxp, byp, new Color(52, 211, 153));
        arrow(g, centerX, centerY, sumX, sumY, new Color(251, 191, 36));
        g.setColor(new Color(96, 165, 250));
        g.drawString("A", axp + 6, ayp - 6);
        g.setColor(new Color(52, 211, 153));
        g.drawString("B", bxp + 6, byp - 6);
        g.setColor(new Color(251, 191, 36));
        g.drawString("A + B", sumX + 6, sumY - 6);
        g.dispose();
    }

    private static int pointX(int center, double value, double scale) { return center + (int) Math.round(value * scale); }
    private static int pointY(int center, double value, double scale) { return center - (int) Math.round(value * scale); }

    private static void arrow(Graphics2D g, int x1, int y1, int x2, int y2, Color color) {
        g.setColor(color);
        g.setStroke(new BasicStroke(2.5f));
        g.drawLine(x1, y1, x2, y2);
        double angle = Math.atan2(y2 - y1, x2 - x1);
        int size = 10;
        int x3 = (int) (x2 - size * Math.cos(angle - Math.PI / 6));
        int y3 = (int) (y2 - size * Math.sin(angle - Math.PI / 6));
        int x4 = (int) (x2 - size * Math.cos(angle + Math.PI / 6));
        int y4 = (int) (y2 - size * Math.sin(angle + Math.PI / 6));
        g.drawLine(x2, y2, x3, y3);
        g.drawLine(x2, y2, x4, y4);
    }
}
