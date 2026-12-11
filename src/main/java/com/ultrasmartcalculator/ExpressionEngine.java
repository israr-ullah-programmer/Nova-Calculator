package com.ultrasmartcalculator;

import java.util.Locale;
import java.util.Map;

/** Small, dependency-free expression parser for calculator input. */
public final class ExpressionEngine {
    private ExpressionEngine() {}

    public static double evaluate(String expression) {
        return evaluate(expression, Map.of(), false);
    }

    public static double evaluate(String expression, Map<String, Double> variables, boolean degrees) {
        if (expression == null || expression.isBlank()) {
            throw new IllegalArgumentException("Enter an expression first.");
        }
        Parser parser = new Parser(expression, variables, degrees);
        double result = parser.expression(0);
        if (parser.current.kind != Kind.END) {
            throw parser.error("Unexpected input: " + parser.current.text);
        }
        if (!Double.isFinite(result)) {
            throw new IllegalArgumentException("The result is outside the real-number range.");
        }
        return result;
    }

    private enum Kind { NUMBER, IDENTIFIER, OPERATOR, LEFT, RIGHT, COMMA, END }
    private record Token(Kind kind, String text, double number) {}

    private static final class Parser {
        private final String input;
        private final Map<String, Double> variables;
        private final boolean degrees;
        private int index;
        private Token current;

        private Parser(String input, Map<String, Double> variables, boolean degrees) {
            this.input = input.replace('\u00d7', '*').replace('\u00f7', '/').replace('\u2212', '-');
            this.variables = variables;
            this.degrees = degrees;
            this.current = next();
        }

        private double expression(int minimumBindingPower) {
            double left;
            Token token = current;
            advance();
            switch (token.kind) {
                case NUMBER -> left = token.number;
                case OPERATOR -> {
                    if (!token.text.equals("+") && !token.text.equals("-")) throw error("Expected a value.");
                    left = expression(25);
                    if (token.text.equals("-")) left = -left;
                }
                case LEFT -> {
                    left = expression(0);
                    expect(Kind.RIGHT, "Missing closing parenthesis.");
                    advance();
                }
                case IDENTIFIER -> left = identifier(token.text);
                default -> throw error("Expected a number, constant, or function.");
            }

            while (true) {
                if (current.kind == Kind.OPERATOR && current.text.equals("!")) {
                    if (40 < minimumBindingPower) break;
                    advance();
                    left = factorial(left);
                    continue;
                }
                boolean implicit = current.kind == Kind.NUMBER || current.kind == Kind.IDENTIFIER || current.kind == Kind.LEFT;
                String operator = implicit ? "*" : current.kind == Kind.OPERATOR ? current.text : "";
                int leftPower = switch (operator) {
                    case "+", "-" -> 10;
                    case "*", "/" -> 20;
                    case "^" -> 30;
                    default -> -1;
                };
                if (leftPower < minimumBindingPower) break;
                if (!implicit) advance();
                double right = expression(operator.equals("^") ? leftPower : leftPower + 1);
                left = switch (operator) {
                    case "+" -> left + right;
                    case "-" -> left - right;
                    case "*" -> left * right;
                    case "/" -> {
                        if (right == 0) throw error("Division by zero.");
                        yield left / right;
                    }
                    case "^" -> Math.pow(left, right);
                    default -> throw error("Unsupported operator.");
                };
            }
            return left;
        }

        private double identifier(String rawName) {
            String name = rawName.toLowerCase(Locale.ROOT);
            if (current.kind != Kind.LEFT) {
                return switch (name) {
                    case "pi", "π" -> Math.PI;
                    case "e" -> Math.E;
                    case "tau", "τ" -> Math.PI * 2;
                    default -> {
                        Double value = variables.get(name);
                        if (value == null) throw error("Unknown variable or constant: " + rawName);
                        yield value;
                    }
                };
            }
            advance();
            double first = expression(0);
            double second = Double.NaN;
            if (current.kind == Kind.COMMA) {
                advance();
                second = expression(0);
            }
            expect(Kind.RIGHT, "Missing closing parenthesis after " + rawName + ".");
            advance();
            double angle = degrees ? Math.toRadians(first) : first;
            double result = switch (name) {
                case "sin" -> Math.sin(angle);
                case "cos" -> Math.cos(angle);
                case "tan" -> Math.tan(angle);
                case "asin" -> angleResult(Math.asin(first));
                case "acos" -> angleResult(Math.acos(first));
                case "atan" -> angleResult(Math.atan(first));
                case "sqrt" -> Math.sqrt(nonNegative(first, "Square root"));
                case "abs" -> Math.abs(first);
                case "ln" -> Math.log(positive(first, "Natural logarithm"));
                case "log", "log10" -> Math.log10(positive(first, "Logarithm"));
                case "log2" -> Math.log(positive(first, "Logarithm")) / Math.log(2);
                case "exp" -> Math.exp(first);
                case "floor" -> Math.floor(first);
                case "ceil" -> Math.ceil(first);
                case "round" -> (double) Math.round(first);
                case "sinh" -> Math.sinh(first);
                case "cosh" -> Math.cosh(first);
                case "tanh" -> Math.tanh(first);
                case "min" -> requireSecond(name, first, second, Math::min);
                case "max" -> requireSecond(name, first, second, Math::max);
                case "pow" -> requireSecond(name, first, second, Math::pow);
                case "root" -> {
                    double degree = requireSecond(name, first, second, (a, b) -> b);
                    if (degree == 0) throw error("Root degree cannot be zero.");
                    yield Math.copySign(Math.pow(Math.abs(first), 1 / degree), first);
                }
                default -> throw error("Unknown function: " + rawName);
            };
            if (!Double.isFinite(result)) throw error("That operation has no finite real result.");
            return result;
        }

        private double angleResult(double value) { return degrees ? Math.toDegrees(value) : value; }
        private static double positive(double value, String operation) {
            if (value <= 0) throw new IllegalArgumentException(operation + " requires a value greater than zero.");
            return value;
        }
        private static double nonNegative(double value, String operation) {
            if (value < 0) throw new IllegalArgumentException(operation + " requires a non-negative value.");
            return value;
        }
        private double requireSecond(String name, double first, double second, BinaryOperation operation) {
            if (Double.isNaN(second)) throw error(name + " requires two arguments, for example " + name + "(2, 3).");
            return operation.apply(first, second);
        }
        private double factorial(double value) {
            if (value < 0 || value != Math.rint(value) || value > 170) {
                throw error("Factorial requires a whole number from 0 to 170.");
            }
            double result = 1;
            for (int i = 2; i <= (int) value; i++) result *= i;
            return result;
        }
        private void expect(Kind kind, String message) {
            if (current.kind != kind) throw error(message);
        }
        private void advance() { current = next(); }
        private IllegalArgumentException error(String message) {
            return new IllegalArgumentException(message + " (at position " + (index + 1) + ")");
        }

        private Token next() {
            while (index < input.length() && Character.isWhitespace(input.charAt(index))) index++;
            if (index >= input.length()) return new Token(Kind.END, "", 0);
            char character = input.charAt(index);
            if (Character.isDigit(character) || character == '.') {
                int start = index++;
                while (index < input.length() && (Character.isDigit(input.charAt(index)) || input.charAt(index) == '.')) index++;
                if (index < input.length() && (input.charAt(index) == 'e' || input.charAt(index) == 'E')) {
                    int exponent = index++;
                    if (index < input.length() && (input.charAt(index) == '+' || input.charAt(index) == '-')) index++;
                    int digits = index;
                    while (index < input.length() && Character.isDigit(input.charAt(index))) index++;
                    if (digits == index) index = exponent;
                }
                String text = input.substring(start, index);
                try {
                    return new Token(Kind.NUMBER, text, Double.parseDouble(text));
                } catch (NumberFormatException exception) {
                    throw error("Invalid number: " + text);
                }
            }
            if (Character.isLetter(character) || character == '\u03c0' || character == '\u03c4' || character == '_') {
                int start = index++;
                while (index < input.length() && (Character.isLetterOrDigit(input.charAt(index)) || input.charAt(index) == '_')) index++;
                return new Token(Kind.IDENTIFIER, input.substring(start, index), 0);
            }
            index++;
            return switch (character) {
                case '(' -> new Token(Kind.LEFT, "(", 0);
                case ')' -> new Token(Kind.RIGHT, ")", 0);
                case ',' -> new Token(Kind.COMMA, ",", 0);
                case '+', '-', '*', '/', '^', '!' -> new Token(Kind.OPERATOR, String.valueOf(character), 0);
                default -> throw error("Unsupported character: " + character);
            };
        }
    }

    @FunctionalInterface
    private interface BinaryOperation { double apply(double first, double second); }
}
