package com.ultrasmartcalculator;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Map;

final class SurfacePlotPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color BG = new Color(17, 24, 39);
    private static final Color GRID = new Color(51, 65, 85);
    private String expression = "sin(sqrt(x^2+y^2))";
    private double minimum = -5;
    private double maximum = 5;

    SurfacePlotPanel() {
        setBackground(BG);
        setOpaque(true);
        setMinimumSize(new java.awt.Dimension(360, 280));
    }

    void setSurface(String expression, double minimum, double maximum) {
        this.expression = expression;
        this.minimum = minimum;
        this.maximum = maximum;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (!Double.isFinite(minimum) || !Double.isFinite(maximum) || minimum >= maximum) {
            g.dispose();
            return;
        }
        int count = 34;
        double[][] z = new double[count + 1][count + 1];
        double zRange = 1;
        for (int row = 0; row <= count; row++) {
            double y = maximum - row * (maximum - minimum) / count;
            for (int column = 0; column <= count; column++) {
                double x = minimum + column * (maximum - minimum) / count;
                try {
                    z[row][column] = ExpressionEngine.evaluate(expression, Map.of("x", x, "y", y), false);
                    if (Double.isFinite(z[row][column])) zRange = Math.max(zRange, Math.abs(z[row][column]));
                    else z[row][column] = Double.NaN;
                } catch (IllegalArgumentException exception) {
                    z[row][column] = Double.NaN;
                }
            }
        }
        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2 + 25;
        double scale = Math.min(getWidth() / (maximum - minimum) * 0.7,
                getHeight() / (maximum - minimum) * 0.7);
        double verticalScale = Math.min(65, getHeight() * 0.22) / zRange;
        g.setStroke(new BasicStroke(1));
        g.setColor(GRID);
        for (int row = 0; row <= count; row += 2) {
            int prevX = Integer.MIN_VALUE, prevY = 0;
            for (int column = 0; column <= count; column++) {
                if (!Double.isFinite(z[row][column])) { prevX = Integer.MIN_VALUE; continue; }
                int px = projectX(centerX, minimum + column * (maximum - minimum) / count,
                        maximum - row * (maximum - minimum) / count, scale);
                int py = projectY(centerY, minimum + column * (maximum - minimum) / count,
                        z[row][column], verticalScale);
                g.setColor(colorFor(z[row][column] / zRange));
                if (prevX != Integer.MIN_VALUE) g.drawLine(prevX, prevY, px, py);
                prevX = px;
                prevY = py;
            }
        }
        for (int column = 0; column <= count; column += 2) {
            int prevX = Integer.MIN_VALUE, prevY = 0;
            for (int row = 0; row <= count; row++) {
                if (!Double.isFinite(z[row][column])) { prevX = Integer.MIN_VALUE; continue; }
                int px = projectX(centerX, minimum + column * (maximum - minimum) / count,
                        maximum - row * (maximum - minimum) / count, scale);
                int py = projectY(centerY, minimum + column * (maximum - minimum) / count,
                        z[row][column], verticalScale);
                g.setColor(colorFor(z[row][column] / zRange));
                if (prevX != Integer.MIN_VALUE) g.drawLine(prevX, prevY, px, py);
                prevX = px;
                prevY = py;
            }
        }
        g.setColor(new Color(148, 163, 184));
        g.drawString("x", getWidth() - 28, centerY + 10);
        g.drawString("y", 12, centerY - 30);
        g.drawString("z", centerX + 8, 22);
        g.dispose();
    }

    private static int projectX(int centerX, double x, double y, double scale) {
        return (int) Math.round(centerX + (x - y) * scale * 0.5);
    }
    private static int projectY(int centerY, double y, double z, double scale) {
        return (int) Math.round(centerY - y * scale * 0.5 - z * scale * 0.35);
    }
    private static Color colorFor(double value) {
        float normalized = (float) Math.max(0, Math.min(1, (value + 1) / 2));
        return new Color(0.15f + normalized * 0.2f, 0.35f + normalized * 0.45f, 0.85f - normalized * 0.2f);
    }
}
