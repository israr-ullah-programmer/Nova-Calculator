package com.ultrasmartcalculator;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

final class UnitCirclePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private double angle;

    UnitCirclePanel() {
        setBackground(new Color(17, 24, 39));
        setOpaque(true);
        setMinimumSize(new java.awt.Dimension(250, 230));
    }

    void setAngle(double degrees) {
        angle = degrees;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int cx = getWidth() / 2;
        int cy = getHeight() / 2;
        int radius = Math.max(20, Math.min(getWidth(), getHeight()) / 2 - 28);
        g.setColor(new Color(51, 65, 85));
        g.setStroke(new BasicStroke(1.2f));
        g.drawOval(cx - radius, cy - radius, radius * 2, radius * 2);
        g.drawLine(cx - radius - 12, cy, cx + radius + 12, cy);
        g.drawLine(cx, cy - radius - 12, cx, cy + radius + 12);
        double radians = Math.toRadians(angle);
        int x = cx + (int) Math.round(radius * Math.cos(radians));
        int y = cy - (int) Math.round(radius * Math.sin(radians));
        g.setColor(new Color(96, 165, 250));
        g.setStroke(new BasicStroke(2.4f));
        g.drawLine(cx, cy, x, y);
        g.setColor(new Color(52, 211, 153));
        g.drawLine(x, y, x, cy);
        g.setColor(new Color(251, 191, 36));
        g.fillOval(x - 5, y - 5, 10, 10);
        g.setColor(new Color(148, 163, 184));
        g.drawString("cos θ = x", cx + radius / 2, cy + 18);
        g.drawString("sin θ = y", cx + 7, cy - radius / 2);
        g.dispose();
    }
}
