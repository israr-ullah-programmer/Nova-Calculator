package com.ultrasmartcalculator;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.math.BigInteger;
import java.util.Map;

public final class ExpressionEngineTest {
    public static void main(String[] args) {
        check("2 + 3 * 4", 14);
        check("-2^2", -4);
        check("2^3^2", 512);
        check("3!", 6);
        check("2pi", 2 * Math.PI);
        check("sqrt(81) + log10(100)", 11);
        check("sin(90)", 1, true);
        check("root(27, 3)", 3);
        check(ExpressionEngine.evaluate("x^2 + offset", Map.of("x", 4.0, "offset", 1.0), false), 17);
        expectFailure("1/0");
        expectFailure("sqrt(-1)");
        expectFailure("unknown");
        expectFailure("2 +");
        GraphPanel graph = new GraphPanel();
        graph.setSize(640, 360);
        graph.setPlot("sin(x)\nx^2/10", -10, 10, false);
        BufferedImage image = new BufferedImage(640, 360, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graph.paint(graphics);
        graphics.dispose();
        VectorPlotPanel vectors = new VectorPlotPanel();
        vectors.setSize(420, 260);
        vectors.setVectors(3, 1, 1, 3);
        BufferedImage vectorImage = new BufferedImage(420, 260, BufferedImage.TYPE_INT_ARGB);
        Graphics2D vectorGraphics = vectorImage.createGraphics();
        vectors.paint(vectorGraphics);
        vectorGraphics.dispose();
        SurfacePlotPanel surface = new SurfacePlotPanel();
        surface.setSize(480, 320);
        surface.setSurface("x^2-y^2", -3, 3);
        BufferedImage surfaceImage = new BufferedImage(480, 320, BufferedImage.TYPE_INT_ARGB);
        Graphics2D surfaceGraphics = surfaceImage.createGraphics();
        surface.paint(surfaceGraphics);
        surfaceGraphics.dispose();
        UnitCirclePanel unitCircle = new UnitCirclePanel();
        unitCircle.setSize(300, 240);
        unitCircle.setAngle(45);
        BufferedImage circleImage = new BufferedImage(300, 240, BufferedImage.TYPE_INT_ARGB);
        Graphics2D circleGraphics = circleImage.createGraphics();
        unitCircle.paint(circleGraphics);
        circleGraphics.dispose();
        check(MathTools.derivative("x^2", 3, false), 6, "numerical derivative");
        check(MathTools.integrate("x^2", 0, 3, false), 9, "Simpson integration");
        check(MathTools.integrate("x", 0, 1, false, "Trapezoid", 100), 0.5, "trapezoid integration");
        check(MathTools.integrate("x", 0, 1, false, "Midpoint", 100), 0.5, "midpoint integration");
        check(MathTools.solveRoot("x^2 - 2", 1, 2, false), Math.sqrt(2), "bisection root");
        check(MathTools.newtonRoot("x^2 - 2", 1, false), Math.sqrt(2), "Newton root");
        MathTools.Eigenvalues eigenvalues = MathTools.eigenvalues2x2(0, -1, 1, 0);
        check(eigenvalues.determinant(), 1, "matrix determinant");
        check(eigenvalues.imaginary(), 1, "complex matrix eigenvalues");
        check(MathTools.factorial(10).equals(BigInteger.valueOf(3628800)), "factorial");
        check(MathTools.permutations(5, 2).equals(BigInteger.valueOf(20)), "permutations");
        check(MathTools.combinations(5, 2).equals(BigInteger.TEN), "combinations");
        check(java.util.Arrays.equals(MathTools.fibonacci(8),
                new BigInteger[]{BigInteger.ZERO, BigInteger.ONE, BigInteger.ONE, BigInteger.valueOf(2),
                        BigInteger.valueOf(3), BigInteger.valueOf(5), BigInteger.valueOf(8), BigInteger.valueOf(13)}), "Fibonacci sequence");
        MathTools.Roots quadratic = MathTools.solveQuadratic(1, -3, 2);
        check(quadratic.first(), 2, "quadratic first root");
        check(quadratic.second(), 1, "quadratic second root");
        MathTools.LinearSystem system = MathTools.solveSystem2x2(1, 1, 5, 2, -1, 1);
        check(system.x(), 2, "linear system x");
        check(system.y(), 3, "linear system y");
        System.out.println("ExpressionEngineTest: all checks passed");
    }

    private static void check(String expression, double expected) {
        check(ExpressionEngine.evaluate(expression), expected);
    }
    private static void check(String expression, double expected, boolean degrees) {
        check(ExpressionEngine.evaluate(expression, Map.of(), degrees), expected, expression);
    }
    private static void check(double actual, double expected) {
        check(actual, expected, "variable evaluation");
    }
    private static void check(double actual, double expected, String description) {
        if (Math.abs(actual - expected) > 1e-9) {
            throw new AssertionError(description + ": expected " + expected + ", got " + actual);
        }
    }
    private static void check(boolean passed, String description) {
        if (!passed) throw new AssertionError(description + " check failed");
    }
    private static void expectFailure(String expression) {
        try {
            ExpressionEngine.evaluate(expression);
            throw new AssertionError("Expected expression to fail: " + expression);
        } catch (IllegalArgumentException expected) {
            // Expected validation path.
        }
    }
}
