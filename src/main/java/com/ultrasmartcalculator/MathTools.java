package com.ultrasmartcalculator;

import java.math.BigInteger;
import java.util.Map;

final class MathTools {
    private MathTools() {}

    static double derivative(String expression, double x, boolean degrees) {
        double h = Math.max(1e-5, Math.abs(x) * 1e-5);
        double left = ExpressionEngine.evaluate(expression, Map.of("x", x - h), degrees);
        double right = ExpressionEngine.evaluate(expression, Map.of("x", x + h), degrees);
        return (right - left) / (2 * h);
    }

    static double integrate(String expression, double lower, double upper, boolean degrees) {
        return integrate(expression, lower, upper, degrees, "Simpson", 1000);
    }

    static double integrate(String expression, double lower, double upper, boolean degrees, String rule, int intervals) {
        if (!Double.isFinite(lower) || !Double.isFinite(upper)) {
            throw new IllegalArgumentException("Integration bounds must be finite.");
        }
        if (intervals < 2 || intervals > 10000) {
            throw new IllegalArgumentException("Use between 2 and 10,000 intervals.");
        }
        if (lower == upper) return 0;
        if (rule.equals("Simpson") && intervals % 2 != 0) intervals++;
        double step = (upper - lower) / intervals;
        double sum = 0;
        if (rule.equals("Simpson")) {
            sum = value(expression, lower, degrees) + value(expression, upper, degrees);
            for (int i = 1; i < intervals; i++) {
                sum += (i % 2 == 0 ? 2 : 4) * value(expression, lower + i * step, degrees);
            }
            return sum * step / 3;
        }
        for (int i = 0; i < intervals; i++) {
            double x = switch (rule) {
                case "Left" -> lower + i * step;
                case "Right" -> lower + (i + 1) * step;
                case "Midpoint" -> lower + (i + 0.5) * step;
                case "Trapezoid" -> lower + (i + 0.5) * step;
                default -> throw new IllegalArgumentException("Choose a supported integration rule.");
            };
            double sample = value(expression, x, degrees);
            sum += rule.equals("Trapezoid")
                    ? (value(expression, lower + i * step, degrees) + value(expression, lower + (i + 1) * step, degrees)) / 2
                    : sample;
        }
        return sum * step;
    }

    static double solveRoot(String expression, double lower, double upper, boolean degrees) {
        if (!Double.isFinite(lower) || !Double.isFinite(upper) || lower >= upper) {
            throw new IllegalArgumentException("Root bounds must be finite, with lower less than upper.");
        }
        double left = value(expression, lower, degrees);
        double right = value(expression, upper, degrees);
        if (left == 0) return lower;
        if (right == 0) return upper;
        if (Math.signum(left) == Math.signum(right)) {
            throw new IllegalArgumentException("The function values at the bounds must have opposite signs.");
        }
        for (int i = 0; i < 200; i++) {
            double middle = lower + (upper - lower) / 2;
            double center = value(expression, middle, degrees);
            if (center == 0 || Math.abs(upper - lower) <= Math.ulp(middle) * 2) return middle;
            if (Math.signum(center) == Math.signum(left)) {
                lower = middle;
                left = center;
            } else {
                upper = middle;
                right = center;
            }
        }
        return lower + (upper - lower) / 2;
    }

    static double newtonRoot(String expression, double initial, boolean degrees) {
        if (!Double.isFinite(initial)) throw new IllegalArgumentException("The initial guess must be finite.");
        double x = initial;
        for (int i = 0; i < 100; i++) {
            double y = value(expression, x, degrees);
            if (Math.abs(y) < 1e-10) return x;
            double slope = derivative(expression, x, degrees);
            if (!Double.isFinite(slope) || Math.abs(slope) < 1e-12) {
                throw new IllegalArgumentException("Newton's method reached a point with a near-zero derivative.");
            }
            double next = x - y / slope;
            if (!Double.isFinite(next)) throw new IllegalArgumentException("Newton's method diverged; try a different initial guess.");
            if (Math.abs(next - x) <= 1e-12 * Math.max(1, Math.abs(next))) return next;
            x = next;
        }
        throw new IllegalArgumentException("Newton's method did not converge after 100 iterations.");
    }

    static Eigenvalues eigenvalues2x2(double a, double b, double c, double d) {
        double trace = a + d;
        double determinant = a * d - b * c;
        double discriminant = trace * trace - 4 * determinant;
        double real = trace / 2;
        double imaginary = Math.sqrt(Math.max(0, -discriminant)) / 2;
        double root = Math.sqrt(Math.max(0, discriminant)) / 2;
        return new Eigenvalues(determinant, real + root, real - root, real, imaginary);
    }

    static BigInteger factorial(int n) {
        requireNonNegative(n, 5000, "Factorial");
        BigInteger result = BigInteger.ONE;
        for (int i = 2; i <= n; i++) result = result.multiply(BigInteger.valueOf(i));
        return result;
    }

    static BigInteger permutations(int n, int r) {
        requireSelection(n, r);
        BigInteger result = BigInteger.ONE;
        for (int i = n - r + 1; i <= n; i++) result = result.multiply(BigInteger.valueOf(i));
        return result;
    }

    static BigInteger combinations(int n, int r) {
        requireSelection(n, r);
        int k = Math.min(r, n - r);
        BigInteger result = BigInteger.ONE;
        for (int i = 1; i <= k; i++) {
            result = result.multiply(BigInteger.valueOf(n - k + i)).divide(BigInteger.valueOf(i));
        }
        return result;
    }

    static BigInteger[] fibonacci(int count) {
        requireNonNegative(count, 100, "Sequence length");
        BigInteger[] sequence = new BigInteger[count];
        BigInteger previous = BigInteger.ZERO;
        BigInteger current = BigInteger.ONE;
        for (int i = 0; i < count; i++) {
            sequence[i] = previous;
            BigInteger next = previous.add(current);
            previous = current;
            current = next;
        }
        return sequence;
    }

    static Roots solveQuadratic(double a, double b, double c) {
        if (!Double.isFinite(a) || !Double.isFinite(b) || !Double.isFinite(c)) {
            throw new IllegalArgumentException("Equation coefficients must be finite.");
        }
        if (a == 0) {
            if (b == 0) throw new IllegalArgumentException("The equation has no unique solution.");
            return new Roots(-c / b, Double.NaN, 0, true);
        }
        double discriminant = b * b - 4 * a * c;
        double denominator = 2 * a;
        if (discriminant >= 0) {
            double root = Math.sqrt(discriminant);
            double q = -0.5 * (b + Math.copySign(root, b));
            double first = q / a;
            double second = q == 0 ? -b / denominator : c / q;
            return new Roots(first, second, 0, false);
        }
        return new Roots(-b / denominator, Double.NaN, Math.sqrt(-discriminant) / Math.abs(denominator), false);
    }

    static LinearSystem solveSystem2x2(double a, double b, double e, double c, double d, double f) {
        double determinant = a * d - b * c;
        if (Math.abs(determinant) < 1e-12) {
            throw new IllegalArgumentException("The system has no unique solution (its determinant is zero).");
        }
        return new LinearSystem((e * d - b * f) / determinant, (a * f - e * c) / determinant, determinant);
    }

    private static void requireSelection(int n, int r) {
        requireNonNegative(n, 5000, "n");
        if (r < 0 || r > n) throw new IllegalArgumentException("r must be between 0 and n.");
    }

    private static void requireNonNegative(int value, int maximum, String name) {
        if (value < 0 || value > maximum) {
            throw new IllegalArgumentException(name + " must be between 0 and " + maximum + ".");
        }
    }

    private static double value(String expression, double x, boolean degrees) {
        double result = ExpressionEngine.evaluate(expression, Map.of("x", x), degrees);
        if (!Double.isFinite(result)) throw new IllegalArgumentException("The function is not finite within the selected range.");
        return result;
    }

    record Eigenvalues(double determinant, double firstReal, double secondReal, double complexReal, double imaginary) {
        boolean areComplex() { return imaginary > 0; }
    }
    record Roots(double first, double second, double imaginary, boolean linear) {}
    record LinearSystem(double x, double y, double determinant) {}
}
