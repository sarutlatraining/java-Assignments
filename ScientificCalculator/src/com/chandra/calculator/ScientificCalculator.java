package com.chandra.calculator;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

class CalculatorException extends Exception {

    private static final long serialVersionUID = 1L;

    CalculatorException(String message) {
        super(message);
    }
}

enum AngleMode {
    DEGREES, RADIANS
}

class MathEngine {

    private AngleMode angleMode = AngleMode.DEGREES;

    AngleMode getAngleMode() {
        return angleMode;
    }

    void toggleAngleMode() {
        angleMode = angleMode == AngleMode.DEGREES ? AngleMode.RADIANS : AngleMode.DEGREES;
    }

    private double toRadians(double angle) {
        return angleMode == AngleMode.DEGREES ? Math.toRadians(angle) : angle;
    }

    private double fromRadians(double radians) {
        return angleMode == AngleMode.DEGREES ? Math.toDegrees(radians) : radians;
    }

    double add(double a, double b) {
        return a + b;
    }

    double subtract(double a, double b) {
        return a - b;
    }

    double multiply(double a, double b) {
        return a * b;
    }

    double divide(double a, double b) throws CalculatorException {
        if (b == 0) {
            throw new CalculatorException("Cannot divide by zero.");
        }
        return a / b;
    }

    double modulus(double a, double b) throws CalculatorException {
        if (b == 0) {
            throw new CalculatorException("Cannot take modulus by zero.");
        }
        return a % b;
    }

    double power(double base, double exponent) throws CalculatorException {
        double result = Math.pow(base, exponent);
        return check(result, "pow(" + base + ", " + exponent + ")");
    }

    double squareRoot(double x) throws CalculatorException {
        if (x < 0) {
            throw new CalculatorException("Square root of a negative number is not a real number.");
        }
        return Math.sqrt(x);
    }

    double cubeRoot(double x) {
        return Math.cbrt(x);
    }

    double nthRoot(double x, double n) throws CalculatorException {
        if (n == 0) {
            throw new CalculatorException("Root degree cannot be zero.");
        }
        if (x < 0) {
            if (n == Math.rint(n) && ((long) n) % 2 != 0) {
                return -Math.pow(-x, 1.0 / n);
            }
            throw new CalculatorException("Even root of a negative number is not a real number.");
        }
        return Math.pow(x, 1.0 / n);
    }

    double sin(double angle) {
        return clean(Math.sin(toRadians(angle)));
    }

    double cos(double angle) {
        return clean(Math.cos(toRadians(angle)));
    }

    double tan(double angle) throws CalculatorException {
        if (Math.abs(cos(angle)) < 1e-12) {
            throw new CalculatorException("tan is undefined for this angle (cos = 0).");
        }
        return clean(Math.tan(toRadians(angle)));
    }

    double asin(double x) throws CalculatorException {
        if (x < -1 || x > 1) {
            throw new CalculatorException("asin input must be between -1 and 1.");
        }
        return clean(fromRadians(Math.asin(x)));
    }

    double acos(double x) throws CalculatorException {
        if (x < -1 || x > 1) {
            throw new CalculatorException("acos input must be between -1 and 1.");
        }
        return clean(fromRadians(Math.acos(x)));
    }

    double atan(double x) {
        return clean(fromRadians(Math.atan(x)));
    }

    double sinh(double x) {
        return Math.sinh(x);
    }

    double cosh(double x) {
        return Math.cosh(x);
    }

    double tanh(double x) {
        return Math.tanh(x);
    }

    double ln(double x) throws CalculatorException {
        if (x <= 0) {
            throw new CalculatorException("Logarithm is only defined for numbers greater than zero.");
        }
        return Math.log(x);
    }

    double log10(double x) throws CalculatorException {
        if (x <= 0) {
            throw new CalculatorException("Logarithm is only defined for numbers greater than zero.");
        }
        return Math.log10(x);
    }

    double logBase(double x, double base) throws CalculatorException {
        if (base <= 0 || base == 1) {
            throw new CalculatorException("Log base must be greater than zero and not equal to 1.");
        }
        return ln(x) / Math.log(base);
    }

    double exp(double x) throws CalculatorException {
        return check(Math.exp(x), "exp(" + x + ")");
    }

    long factorial(int n) throws CalculatorException {
        if (n < 0) {
            throw new CalculatorException("Factorial is not defined for negative numbers.");
        }
        if (n > 20) {
            throw new CalculatorException("Factorial above 20 is too large for a long.");
        }
        long result = 1;
        for (int i = 2; i <= n; i++) {
            result *= i;
        }
        return result;
    }

    long permutation(int n, int r) throws CalculatorException {
        validateNr(n, r);
        long result = 1;
        for (int i = n - r + 1; i <= n; i++) {
            result = Math.multiplyExact(result, i);
        }
        return result;
    }

    long combination(int n, int r) throws CalculatorException {
        validateNr(n, r);
        int k = Math.min(r, n - r);
        long result = 1;
        for (int i = 1; i <= k; i++) {
            result = Math.multiplyExact(result, n - k + i) / i;
        }
        return result;
    }

    private static void validateNr(int n, int r) throws CalculatorException {
        if (n < 0 || r < 0 || r > n) {
            throw new CalculatorException("Need 0 <= r <= n.");
        }
    }

    double hypotenuse(double a, double b) {
        return Math.hypot(a, b);
    }

    double percentage(double part, double whole) throws CalculatorException {
        return divide(part, whole) * 100;
    }

    private static double clean(double value) {
        return Math.abs(value) < 1e-12 ? 0 : Math.round(value * 1e12) / 1e12;
    }

    private static double check(double value, String what) throws CalculatorException {
        if (Double.isNaN(value)) {
            throw new CalculatorException(what + " is not a real number.");
        }
        if (Double.isInfinite(value)) {
            throw new CalculatorException(what + " is too large.");
        }
        return value;
    }
}

class ExpressionParser {

    private final MathEngine engine;
    private final double lastAnswer;
    private String text;
    private int pos;

    ExpressionParser(MathEngine engine, double lastAnswer) {
        this.engine = engine;
        this.lastAnswer = lastAnswer;
    }

    double evaluate(String expression) throws CalculatorException {
        text = expression.replace(" ", "").toLowerCase();
        pos = 0;
        if (text.isEmpty()) {
            throw new CalculatorException("Expression is empty.");
        }
        double value = parseExpression();
        if (pos < text.length()) {
            throw new CalculatorException("Unexpected '" + text.charAt(pos) + "' at position " + (pos + 1) + ".");
        }
        return value;
    }

    private double parseExpression() throws CalculatorException {
        double value = parseTerm();
        while (pos < text.length()) {
            char c = text.charAt(pos);
            if (c == '+') {
                pos++;
                value = engine.add(value, parseTerm());
            } else if (c == '-') {
                pos++;
                value = engine.subtract(value, parseTerm());
            } else {
                break;
            }
        }
        return value;
    }

    private double parseTerm() throws CalculatorException {
        double value = parseFactor();
        while (pos < text.length()) {
            char c = text.charAt(pos);
            if (c == '*') {
                pos++;
                value = engine.multiply(value, parseFactor());
            } else if (c == '/') {
                pos++;
                value = engine.divide(value, parseFactor());
            } else if (c == '%') {
                pos++;
                value = engine.modulus(value, parseFactor());
            } else {
                break;
            }
        }
        return value;
    }

    private double parseFactor() throws CalculatorException {
        if (pos < text.length() && text.charAt(pos) == '-') {
            pos++;
            return -parseFactor();
        }
        if (pos < text.length() && text.charAt(pos) == '+') {
            pos++;
            return parseFactor();
        }
        double base = parsePostfix();
        if (pos < text.length() && text.charAt(pos) == '^') {
            pos++;
            double exponent = parseFactor();
            return engine.power(base, exponent);
        }
        return base;
    }

    private double parsePostfix() throws CalculatorException {
        double value = parsePrimary();
        while (pos < text.length() && text.charAt(pos) == '!') {
            pos++;
            if (value != Math.rint(value)) {
                throw new CalculatorException("Factorial needs a whole number.");
            }
            value = engine.factorial((int) value);
        }
        return value;
    }

    private double parsePrimary() throws CalculatorException {
        if (pos >= text.length()) {
            throw new CalculatorException("Expression ended too early.");
        }
        char c = text.charAt(pos);
        if (c == '(') {
            pos++;
            double value = parseExpression();
            expect(')');
            return value;
        }
        if (Character.isDigit(c) || c == '.') {
            int start = pos;
            while (pos < text.length() && (Character.isDigit(text.charAt(pos)) || text.charAt(pos) == '.')) {
                pos++;
            }
            try {
                return Double.parseDouble(text.substring(start, pos));
            } catch (NumberFormatException e) {
                throw new CalculatorException("Invalid number '" + text.substring(start, pos) + "'.");
            }
        }
        if (Character.isLetter(c)) {
            int start = pos;
            while (pos < text.length() && Character.isLetterOrDigit(text.charAt(pos))) {
                pos++;
            }
            String name = text.substring(start, pos);
            switch (name) {
                case "pi":
                    return Math.PI;
                case "e":
                    return Math.E;
                case "ans":
                    return lastAnswer;
                default:
                    expect('(');
                    double arg = parseExpression();
                    expect(')');
                    return applyFunction(name, arg);
            }
        }
        throw new CalculatorException("Unexpected '" + c + "' at position " + (pos + 1) + ".");
    }

    private double applyFunction(String name, double x) throws CalculatorException {
        switch (name) {
            case "sin":
                return engine.sin(x);
            case "cos":
                return engine.cos(x);
            case "tan":
                return engine.tan(x);
            case "asin":
                return engine.asin(x);
            case "acos":
                return engine.acos(x);
            case "atan":
                return engine.atan(x);
            case "sinh":
                return engine.sinh(x);
            case "cosh":
                return engine.cosh(x);
            case "tanh":
                return engine.tanh(x);
            case "sqrt":
                return engine.squareRoot(x);
            case "cbrt":
                return engine.cubeRoot(x);
            case "ln":
                return engine.ln(x);
            case "log":
                return engine.log10(x);
            case "exp":
                return engine.exp(x);
            case "abs":
                return Math.abs(x);
            case "ceil":
                return Math.ceil(x);
            case "floor":
                return Math.floor(x);
            case "round":
                return Math.round(x);
            default:
                throw new CalculatorException("Unknown function '" + name + "'.");
        }
    }

    private void expect(char c) throws CalculatorException {
        if (pos >= text.length() || text.charAt(pos) != c) {
            throw new CalculatorException("Expected '" + c + "' at position " + (pos + 1) + ".");
        }
        pos++;
    }
}

public class ScientificCalculator {

    private static final Scanner SC = new Scanner(System.in);
    private static final MathEngine ENGINE = new MathEngine();
    private static final List<String> HISTORY = new ArrayList<>();

    private static double memory;
    private static double lastAnswer;

    public static void main(String[] args) {
        System.out.println("=====================================================");
        System.out.println("   SCIENTIFIC CALCULATOR - java.lang.Math");
        System.out.println("   Developed by Chandra Vudutha");
        System.out.println("=====================================================");

        int choice;
        do {
            printMenu();
            choice = readInt("Enter your choice: ");
            try {
                switch (choice) {
                    case 1:
                        arithmetic();
                        break;
                    case 2:
                        powersAndRoots();
                        break;
                    case 3:
                        trigonometry();
                        break;
                    case 4:
                        logarithms();
                        break;
                    case 5:
                        rounding();
                        break;
                    case 6:
                        factorials();
                        break;
                    case 7:
                        otherFunctions();
                        break;
                    case 8:
                        expressionMode();
                        break;
                    case 9:
                        memoryMenu();
                        break;
                    case 10:
                        ENGINE.toggleAngleMode();
                        System.out.println("Angle mode is now " + ENGINE.getAngleMode() + ".");
                        break;
                    case 11:
                        showHistory();
                        break;
                    case 12:
                        showConstants();
                        break;
                    case 0:
                        System.out.println("Thank you for using the Scientific Calculator.");
                        break;
                    default:
                        System.out.println("Invalid choice. Please enter 0 to 12.");
                }
            } catch (CalculatorException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (ArithmeticException e) {
                System.out.println("Error: result is too large (" + e.getMessage() + ").");
            }
        } while (choice != 0);
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("------------------ MENU ------------------  [" + ENGINE.getAngleMode()
                + (memory != 0 ? ", M=" + format(memory) : "") + "]");
        System.out.println(" 1. Arithmetic (+ - * / %)");
        System.out.println(" 2. Powers and roots");
        System.out.println(" 3. Trigonometry");
        System.out.println(" 4. Logarithms and exponential");
        System.out.println(" 5. Rounding (ceil, floor, round, rint)");
        System.out.println(" 6. Factorial, permutation, combination");
        System.out.println(" 7. Other (abs, max, min, hypot, signum, random, %)");
        System.out.println(" 8. Expression mode (type e.g. 2*sin(30)+sqrt(16)^2)");
        System.out.println(" 9. Memory (M+, M-, MR, MC)");
        System.out.println("10. Switch angle mode (degrees / radians)");
        System.out.println("11. History");
        System.out.println("12. Math constants");
        System.out.println(" 0. Exit");
    }

    private static void arithmetic() throws CalculatorException {
        double a = readDouble("First number: ");
        String op = readText("Operator (+ - * / %): ");
        double b = readDouble("Second number: ");
        double result;
        switch (op) {
            case "+":
                result = ENGINE.add(a, b);
                break;
            case "-":
                result = ENGINE.subtract(a, b);
                break;
            case "*":
                result = ENGINE.multiply(a, b);
                break;
            case "/":
                result = ENGINE.divide(a, b);
                break;
            case "%":
                result = ENGINE.modulus(a, b);
                break;
            default:
                throw new CalculatorException("Unknown operator '" + op + "'.");
        }
        show(format(a) + " " + op + " " + format(b), result);
    }

    private static void powersAndRoots() throws CalculatorException {
        System.out.println("  1. x^y (Math.pow)  2. Square root (Math.sqrt)  3. Cube root (Math.cbrt)  4. n-th root  5. Square");
        int c = readInt("  Choose: ");
        double x = readDouble("x: ");
        switch (c) {
            case 1:
                double y = readDouble("y: ");
                show(format(x) + " ^ " + format(y), ENGINE.power(x, y));
                break;
            case 2:
                show("sqrt(" + format(x) + ")", ENGINE.squareRoot(x));
                break;
            case 3:
                show("cbrt(" + format(x) + ")", ENGINE.cubeRoot(x));
                break;
            case 4:
                double n = readDouble("n: ");
                show(format(n) + "-th root of " + format(x), ENGINE.nthRoot(x, n));
                break;
            case 5:
                show(format(x) + "^2", ENGINE.power(x, 2));
                break;
            default:
                throw new CalculatorException("Invalid option.");
        }
    }

    private static void trigonometry() throws CalculatorException {
        System.out.println("  Angle mode: " + ENGINE.getAngleMode());
        System.out.println("  1. sin  2. cos  3. tan  4. asin  5. acos  6. atan  7. sinh  8. cosh  9. tanh  10. All of sin/cos/tan");
        int c = readInt("  Choose: ");
        String unit = ENGINE.getAngleMode() == AngleMode.DEGREES ? " deg" : " rad";
        double x = readDouble(c >= 4 && c <= 9 ? "Value: " : "Angle" + unit + ": ");
        switch (c) {
            case 1:
                show("sin(" + format(x) + unit + ")", ENGINE.sin(x));
                break;
            case 2:
                show("cos(" + format(x) + unit + ")", ENGINE.cos(x));
                break;
            case 3:
                show("tan(" + format(x) + unit + ")", ENGINE.tan(x));
                break;
            case 4:
                show("asin(" + format(x) + ") in" + unit, ENGINE.asin(x));
                break;
            case 5:
                show("acos(" + format(x) + ") in" + unit, ENGINE.acos(x));
                break;
            case 6:
                show("atan(" + format(x) + ") in" + unit, ENGINE.atan(x));
                break;
            case 7:
                show("sinh(" + format(x) + ")", ENGINE.sinh(x));
                break;
            case 8:
                show("cosh(" + format(x) + ")", ENGINE.cosh(x));
                break;
            case 9:
                show("tanh(" + format(x) + ")", ENGINE.tanh(x));
                break;
            case 10:
                show("sin(" + format(x) + unit + ")", ENGINE.sin(x));
                show("cos(" + format(x) + unit + ")", ENGINE.cos(x));
                try {
                    show("tan(" + format(x) + unit + ")", ENGINE.tan(x));
                } catch (CalculatorException e) {
                    System.out.println("  tan(" + format(x) + unit + ") = undefined");
                }
                break;
            default:
                throw new CalculatorException("Invalid option.");
        }
    }

    private static void logarithms() throws CalculatorException {
        System.out.println("  1. ln x (Math.log)  2. log10 x (Math.log10)  3. log of x to any base  4. e^x (Math.exp)  5. 10^x");
        int c = readInt("  Choose: ");
        double x = readDouble("x: ");
        switch (c) {
            case 1:
                show("ln(" + format(x) + ")", ENGINE.ln(x));
                break;
            case 2:
                show("log10(" + format(x) + ")", ENGINE.log10(x));
                break;
            case 3:
                double base = readDouble("base: ");
                show("log base " + format(base) + " of " + format(x), ENGINE.logBase(x, base));
                break;
            case 4:
                show("e^" + format(x), ENGINE.exp(x));
                break;
            case 5:
                show("10^" + format(x), ENGINE.power(10, x));
                break;
            default:
                throw new CalculatorException("Invalid option.");
        }
    }

    private static void rounding() {
        double x = readDouble("Number: ");
        show("Math.ceil(" + format(x) + ")", Math.ceil(x));
        show("Math.floor(" + format(x) + ")", Math.floor(x));
        show("Math.round(" + format(x) + ")", Math.round(x));
        show("Math.rint(" + format(x) + ")", Math.rint(x));
        int places = readInt("Round to how many decimal places? ");
        if (places >= 0 && places <= 10) {
            double factor = Math.pow(10, places);
            show("round to " + places + " places", Math.round(x * factor) / factor);
        } else {
            System.out.println("  Decimal places must be 0 to 10.");
        }
    }

    private static void factorials() throws CalculatorException {
        System.out.println("  1. n!  2. nPr (permutation)  3. nCr (combination)");
        int c = readInt("  Choose: ");
        int n = readInt("n: ");
        switch (c) {
            case 1:
                show(n + "!", ENGINE.factorial(n));
                break;
            case 2:
                int r = readInt("r: ");
                show(n + "P" + r, ENGINE.permutation(n, r));
                break;
            case 3:
                int r2 = readInt("r: ");
                show(n + "C" + r2, ENGINE.combination(n, r2));
                break;
            default:
                throw new CalculatorException("Invalid option.");
        }
    }

    private static void otherFunctions() throws CalculatorException {
        System.out.println("  1. abs  2. max/min  3. hypot (right triangle)  4. signum  5. random number  6. percentage");
        int c = readInt("  Choose: ");
        switch (c) {
            case 1:
                double x = readDouble("x: ");
                show("Math.abs(" + format(x) + ")", Math.abs(x));
                break;
            case 2:
                double a = readDouble("a: ");
                double b = readDouble("b: ");
                show("Math.max(" + format(a) + ", " + format(b) + ")", Math.max(a, b));
                show("Math.min(" + format(a) + ", " + format(b) + ")", Math.min(a, b));
                break;
            case 3:
                double s1 = readDouble("side a: ");
                double s2 = readDouble("side b: ");
                show("Math.hypot(" + format(s1) + ", " + format(s2) + ")", ENGINE.hypotenuse(s1, s2));
                break;
            case 4:
                double v = readDouble("x: ");
                show("Math.signum(" + format(v) + ")", Math.signum(v));
                break;
            case 5:
                int low = readInt("From: ");
                int high = readInt("To: ");
                if (high < low) {
                    throw new CalculatorException("'To' must be greater than or equal to 'From'.");
                }
                int random = low + (int) (Math.random() * (high - low + 1));
                show("random number between " + low + " and " + high, random);
                break;
            case 6:
                double part = readDouble("Part: ");
                double whole = readDouble("Whole: ");
                show(format(part) + " is what % of " + format(whole), ENGINE.percentage(part, whole));
                break;
            default:
                throw new CalculatorException("Invalid option.");
        }
    }

    private static void expressionMode() {
        System.out.println("Type an expression and press Enter. Type 'back' to return to the menu.");
        System.out.println("Supports: + - * / % ^ ! ( )  pi  e  ans  sin cos tan asin acos atan sinh cosh tanh");
        System.out.println("          sqrt cbrt ln log exp abs ceil floor round      Angle mode: " + ENGINE.getAngleMode());
        while (true) {
            System.out.print("expr> ");
            String line = nextLine().trim();
            if (line.equalsIgnoreCase("back") || line.equalsIgnoreCase("exit")) {
                return;
            }
            if (line.isEmpty()) {
                continue;
            }
            try {
                show(line, new ExpressionParser(ENGINE, lastAnswer).evaluate(line));
            } catch (CalculatorException e) {
                System.out.println("  Error: " + e.getMessage());
            }
        }
    }

    private static void memoryMenu() {
        System.out.println("  Last answer: " + format(lastAnswer) + "   Memory: " + format(memory));
        System.out.println("  1. M+ (add last answer)  2. M- (subtract last answer)  3. MR (recall)  4. MC (clear)");
        int c = readInt("  Choose: ");
        switch (c) {
            case 1:
                memory += lastAnswer;
                break;
            case 2:
                memory -= lastAnswer;
                break;
            case 3:
                lastAnswer = memory;
                System.out.println("  Memory recalled into 'ans'.");
                break;
            case 4:
                memory = 0;
                break;
            default:
                System.out.println("  Invalid option.");
                return;
        }
        System.out.println("  Memory = " + format(memory));
    }

    private static void showHistory() {
        if (HISTORY.isEmpty()) {
            System.out.println("No calculations yet.");
            return;
        }
        System.out.println();
        for (int i = 0; i < HISTORY.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + HISTORY.get(i));
        }
        String clear = readText("Clear history? (y/n): ");
        if (clear.equalsIgnoreCase("y")) {
            HISTORY.clear();
            System.out.println("History cleared.");
        }
    }

    private static void showConstants() {
        System.out.println("  Math.PI    = " + Math.PI);
        System.out.println("  Math.E     = " + Math.E);
        System.out.println("  Double.MAX_VALUE = " + Double.MAX_VALUE);
        System.out.println("  Integer.MAX_VALUE = " + Integer.MAX_VALUE + ",  Long.MAX_VALUE = " + Long.MAX_VALUE);
        System.out.println("  Math.toRadians(180) = " + Math.toRadians(180) + ",  Math.toDegrees(Math.PI) = "
                + Math.toDegrees(Math.PI));
    }

    private static void show(String expression, double result) {
        lastAnswer = result;
        String line = expression + " = " + format(result);
        HISTORY.add(line);
        System.out.println("  " + line);
    }

    static String format(double value) {
        if (value == Math.rint(value) && Math.abs(value) < 1e15) {
            return String.valueOf((long) value);
        }
        String s = String.format("%.10f", value).replaceAll("\\.?0+$", "");
        if (Math.abs(value) >= 1e15 || (Math.abs(value) < 1e-6 && value != 0)) {
            s = String.format("%.6e", value);
        }
        return s;
    }

    private static String nextLine() {
        if (!SC.hasNextLine()) {
            System.out.println();
            System.out.println("Input closed. Goodbye.");
            System.exit(0);
        }
        return SC.nextLine();
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = nextLine().trim();
            if (line.equalsIgnoreCase("ans")) {
                return lastAnswer;
            }
            if (line.equalsIgnoreCase("pi")) {
                return Math.PI;
            }
            if (line.equalsIgnoreCase("e")) {
                return Math.E;
            }
            try {
                double value = Double.parseDouble(line);
                if (Double.isNaN(value) || Double.isInfinite(value)) {
                    throw new NumberFormatException();
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number (or pi, e, ans).");
            }
        }
    }

    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("This field cannot be empty.");
        }
    }
}
