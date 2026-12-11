package com.ultrasmartcalculator;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.Map;

final class GraphPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color BACKGROUND = new Color(17, 24, 39);
    private static final Color GRID = new Color(51, 65, 85);
    private static final Color TEXT = new Color(148, 163, 184);
    private static final Color[] CURVES = {
            new Color(96, 165, 250), new Color(52, 211, 153), new Color(251, 191, 36), new Color(244, 114, 182)
    };
    private String[] expressions = {"sin(x)"};
    private double minimum = -10;
    private double maximum = 10;
    private boolean degrees;

    GraphPanel() {
        setBackground(BACKGROUND);
        setOpaque(true);
        setMinimumSize(new java.awt.Dimension(360, 260));
    }

    void setPlot(String expressionText, double minimum, double maximum, boolean degrees) {
        this.expressions = expressionText.split("[;\\n]+");
        this.minimum = minimum;
        this.maximum = maximum;
        this.degrees = degrees;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int left = 58, right = 22, top = 24, bottom = 40;
        int width = getWidth() - left - right;
        int height = getHeight() - top - bottom;
        if (width <= 0 || height <= 0 || !Double.isFinite(minimum) || !Double.isFinite(maximum) || minimum >= maximum) {
            g.dispose();
            return;
        }
        g.setColor(GRID);
        g.setStroke(new BasicStroke(1));
        for (int i = 0; i <= 10; i++) {
            int x = left + i * width / 10;
            int y = top + i * height / 10;
            g.drawLine(x, top, x, top + height);
            g.drawLine(left, y, left + width, y);
        }
        g.setColor(TEXT);
        FontMetrics metrics = g.getFontMetrics();
        g.drawString(String.format("%.3g", minimum), left, top + height + 21);
        String high = String.format("%.3g", maximum);
        g.drawString(high, left + width - metrics.stringWidth(high), top + height + 21);
        g.drawString("x", left + width / 2, top + height + 21);
        g.drawString("y", 16, top + 14);
        g.setColor(new Color(100, 116, 139));
        g.setStroke(new BasicStroke(1.5f));
        g.drawLine(left, top + height / 2, left + width, top + height / 2);
        int axisX = (int) (left + (0 - minimum) / (maximum - minimum) * width);
        if (axisX >= left && axisX <= left + width) g.drawLine(axisX, top, axisX, top + height);
        double[][] samples = new double[expressions.length][width + 1];
        for (double[] curveSamples : samples) Arrays.fill(curveSamples, Double.NaN);
        g.setStroke(new BasicStroke(2.2f));
        for (int curve = 0; curve < expressions.length; curve++) {
            String expression = expressions[curve].trim();
            if (expression.isEmpty()) continue;
            g.setColor(CURVES[curve % CURVES.length]);
            int previousX = -1, previousY = -1;
            for (int pixel = 0; pixel <= width; pixel++) {
                double x = minimum + pixel * (maximum - minimum) / width;
                try {
                    double yValue = ExpressionEngine.evaluate(expression, Map.of("x", x), degrees);
                    if (Double.isFinite(yValue)) samples[curve][pixel] = yValue;
                    double y = top + height / 2.0 - yValue * height / 20.0;
                    if (!Double.isFinite(y) || y < top - height * 3 || y > top + height * 4) {
                        previousX = -1;
                        continue;
                    }
                    int currentY = (int) y;
                    if (previousX >= 0 && Math.abs(currentY - previousY) < height / 2) {
                        g.drawLine(left + previousX, previousY, left + pixel, currentY);
                    }
                    previousX = pixel;
                    previousY = currentY;
                } catch (IllegalArgumentException exception) {
                    previousX = -1;
                }
            }
        }
        double zeroY = top + height / 2.0;
        g.setColor(new Color(248, 113, 113));
        for (int curve = 0; curve < samples.length; curve++) {
            for (int pixel = 1; pixel <= width; pixel++) {
                double previous = samples[curve][pixel - 1];
                double current = samples[curve][pixel];
                if (Double.isFinite(previous) && Double.isFinite(current) && previous != 0 && current != 0
                        && Math.signum(previous) != Math.signum(current)) {
                    double fraction = Math.abs(previous) / (Math.abs(previous) + Math.abs(current));
                    int rootX = (int) Math.round(left + pixel - 1 + fraction);
                    g.fillOval(rootX - 4, (int) zeroY - 4, 8, 8);
                }
            }
        }
        g.setColor(new Color(251, 191, 36));
        for (int first = 0; first < samples.length; first++) {
            for (int second = first + 1; second < samples.length; second++) {
                for (int pixel = 1; pixel <= width; pixel++) {
                    double firstPrevious = samples[first][pixel - 1], firstCurrent = samples[first][pixel];
                    double secondPrevious = samples[second][pixel - 1], secondCurrent = samples[second][pixel];
                    if (!Double.isFinite(firstPrevious) || !Double.isFinite(firstCurrent)
                            || !Double.isFinite(secondPrevious) || !Double.isFinite(secondCurrent)) continue;
                    double previousDifference = firstPrevious - secondPrevious;
                    double currentDifference = firstCurrent - secondCurrent;
                    if (previousDifference != 0 && currentDifference != 0
                            && Math.signum(previousDifference) != Math.signum(currentDifference)) {
                        double portion = Math.abs(previousDifference) / (Math.abs(previousDifference) + Math.abs(currentDifference));
                        double intersectionY = firstPrevious + (firstCurrent - firstPrevious) * portion;
                        int markerX = left + pixel - 1 + (int) Math.round(portion);
                        int markerY = (int) Math.round(zeroY - intersectionY * height / 20.0);
                        if (markerY >= top && markerY <= top + height) g.fillOval(markerX - 4, markerY - 4, 8, 8);
                    }
                }
            }
        }
        g.dispose();
    }
}
