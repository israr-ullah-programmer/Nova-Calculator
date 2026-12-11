package com.ultrasmartcalculator;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.io.IOException;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

public final class UltraSmartCalculator {
    private static final Color BG = new Color(15, 23, 42);
    private static final Color PANEL = new Color(30, 41, 59);
    private static final Color ACCENT = new Color(96, 165, 250);
    private static final Color MUTED = new Color(148, 163, 184);
    private static final Color WHITE = new Color(241, 245, 249);
    private static final DecimalFormat NUMBER = new DecimalFormat("#,##0.##########");
    private final JFrame frame = new JFrame("NOVA · Ultra Smart Calculator");
    private final JPanel pages = new JPanel(new CardLayout());
    private final Map<String, Double> variables = new LinkedHashMap<>();
    private final List<String[]> history = new ArrayList<>();
    private final Path historyPath = Path.of(System.getProperty("user.home"), ".ultra-smart-calculator", "history.tsv");
    private GraphPanel activeGraph;
    private JTextArea graphExpressions;
    private JTextField graphMinimum;
    private JTextField graphMaximum;
    private DefaultTableModel historyModel;
    private UnitCirclePanel unitCircle;
    private boolean degrees;

    private UltraSmartCalculator() {
        loadHistory();
        buildWindow();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException exception) {
                System.err.println("Using the default Swing look and feel: " + exception.getMessage());
            }
            configureTheme();
            new UltraSmartCalculator().frame.setVisible(true);
        });
    }

    private static void configureTheme() {
        UIManager.put("Panel.background", BG);
        UIManager.put("Label.foreground", WHITE);
        UIManager.put("Button.foreground", WHITE);
        UIManager.put("Button.background", PANEL);
        UIManager.put("TextField.foreground", WHITE);
        UIManager.put("TextField.background", new Color(17, 24, 39));
        UIManager.put("TextArea.foreground", WHITE);
        UIManager.put("TextArea.background", new Color(17, 24, 39));
        UIManager.put("ComboBox.foreground", WHITE);
        UIManager.put("ComboBox.background", PANEL);
        UIManager.put("ComboBox.selectionForeground", WHITE);
        UIManager.put("ComboBox.selectionBackground", new Color(51, 65, 85));
        UIManager.put("Spinner.foreground", WHITE);
        UIManager.put("Spinner.background", PANEL);
        UIManager.put("TabbedPane.foreground", WHITE);
        UIManager.put("TabbedPane.background", PANEL);
        UIManager.put("Table.foreground", WHITE);
        UIManager.put("Table.background", new Color(17, 24, 39));
        UIManager.put("TableHeader.foreground", WHITE);
        UIManager.put("TableHeader.background", PANEL);
        UIManager.put("Viewport.background", new Color(17, 24, 39));
    }

    private void buildWindow() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int width = Math.min(1220, Math.max(320, screen.width - 40));
        int height = Math.min(800, Math.max(320, screen.height - 80));
        frame.setMinimumSize(new Dimension(Math.min(720, width), Math.min(520, height)));
        frame.setSize(width, height);
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(BG);
        frame.setLayout(new BorderLayout());
        frame.add(buildSidebar(), BorderLayout.WEST);
        JPanel shell = new JPanel(new BorderLayout(0, 18));
        shell.setBackground(BG);
        shell.setBorder(new EmptyBorder(24, 28, 22, 28));
        shell.add(buildHeader(), BorderLayout.NORTH);
        addPages();
        shell.add(pages, BorderLayout.CENTER);
        frame.add(shell, BorderLayout.CENTER);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout(0, 22));
        sidebar.setBackground(new Color(17, 24, 39));
        sidebar.setBorder(new EmptyBorder(24, 14, 18, 14));
        sidebar.setPreferredSize(new Dimension(220, 0));
        JLabel brand = label("✳  NOVA", 22, ACCENT);
        JPanel brandBox = new JPanel(new BorderLayout());
        brandBox.setOpaque(false);
        brandBox.add(brand, BorderLayout.NORTH);
        JLabel tagline = label("SMART CALCULATOR", 10, MUTED);
        tagline.setBorder(new EmptyBorder(9, 3, 0, 0));
        brandBox.add(tagline, BorderLayout.CENTER);
        sidebar.add(brandBox, BorderLayout.NORTH);

        JPanel nav = new JPanel();
        nav.setOpaque(false);
        nav.setLayout(new javax.swing.BoxLayout(nav, javax.swing.BoxLayout.Y_AXIS));
        String[][] items = {
                {"⌂", "Workspace"}, {"ƒ", "Scientific"}, {"⌁", "Graphing"}, {"∫", "Math Lab"}, {"⇄", "Conversions"},
                {"$", "Finance"}, {"▥", "Statistics"}, {"01", "Programmer"}, {"◷", "History"}, {"i", "About"}
        };
        for (String[] item : items) {
            JButton button = new JButton(item[0] + "    " + item[1]);
            button.setHorizontalAlignment(JButton.LEFT);
            button.setForeground(WHITE);
            button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            button.setBackground(PANEL);
            button.setBorder(new EmptyBorder(12, 12, 12, 8));
            button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            button.addActionListener(event -> showPage(item[1]));
            nav.add(button);
            nav.add(javax.swing.Box.createVerticalStrut(7));
        }
        sidebar.add(scrollable(nav), BorderLayout.CENTER);
        JLabel offline = label("●  READY  ·  OFFLINE", 10, new Color(52, 211, 153));
        sidebar.add(offline, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel title = new JPanel();
        title.setOpaque(false);
        title.setLayout(new javax.swing.BoxLayout(title, javax.swing.BoxLayout.Y_AXIS));
        title.add(label("Your ideas, calculated.", 25, WHITE));
        JLabel subheading = label("A focused workspace for maths, graphs and everyday decisions.", 13, MUTED);
        subheading.setBorder(new EmptyBorder(6, 0, 0, 0));
        title.add(subheading);
        header.add(title, BorderLayout.WEST);
        JButton angle = button(degrees ? "DEG" : "RAD", ACCENT);
        angle.addActionListener(event -> {
            degrees = !degrees;
            angle.setText(degrees ? "DEG" : "RAD");
            refreshGraph();
        });
        JPanel status = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        status.setOpaque(false);
        status.add(angle);
        header.add(status, BorderLayout.EAST);
        return header;
    }

    private void addPages() {
        pages.add(scrollable(buildWorkspace()), "Workspace");
        pages.add(scrollable(buildScientific()), "Scientific");
        pages.add(scrollable(buildGraphing()), "Graphing");
        pages.add(scrollable(buildMathLab()), "Math Lab");
        pages.add(scrollable(buildConversions()), "Conversions");
        pages.add(scrollable(buildFinance()), "Finance");
        pages.add(scrollable(buildStatistics()), "Statistics");
        pages.add(scrollable(buildProgrammer()), "Programmer");
        pages.add(scrollable(buildHistoryPage()), "History");
        pages.add(scrollable(buildAbout()), "About");
    }

    private JPanel buildWorkspace() {
        JPanel page = page();
        page.setLayout(new BorderLayout(16, 16));
        JPanel top = card();
        top.setLayout(new BorderLayout(12, 14));
        JPanel prompt = new JPanel(new BorderLayout());
        prompt.setOpaque(false);
        prompt.add(label("QUICK CALCULATION", 11, ACCENT), BorderLayout.NORTH);
        JTextField input = input("");
        input.setToolTipText("Try 15% tip on 2340, or type an expression…");
        prompt.add(input, BorderLayout.CENTER);
        top.add(prompt, BorderLayout.NORTH);
        JPanel keys = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        keys.setOpaque(false);
        for (String key : new String[]{"sin(", "cos(", "sqrt(", "log(", "pi", "x^2", "(", ")", "!"}) {
            JButton insert = button(key, PANEL);
            insert.addActionListener(event -> input.replaceSelection(key.equals("x^2") ? "^2" : key));
            keys.add(insert);
        }
        top.add(keys, BorderLayout.CENTER);
        JLabel live = label("Live preview appears as you type.", 13, MUTED);
        top.add(live, BorderLayout.SOUTH);
        input.getDocument().addDocumentListener(listener(() -> preview(input.getText(), live)));
        JPanel answer = card();
        answer.setLayout(new BorderLayout(8, 12));
        JLabel value = label("Ready when you are", 30, WHITE);
        JLabel steps = label("Enter an expression to see the result and a concise calculation summary.", 13, MUTED);
        answer.add(label("RESULT", 11, ACCENT), BorderLayout.NORTH);
        answer.add(value, BorderLayout.CENTER);
        answer.add(steps, BorderLayout.SOUTH);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton copy = button("Copy result", PANEL);
        JButton save = button("Save variable", PANEL);
        JButton calculate = button("Calculate  ↗", ACCENT);
        actions.add(copy);
        actions.add(save);
        actions.add(calculate);
        answer.add(actions, BorderLayout.EAST);
        Runnable run = () -> calculate(input.getText(), value, steps);
        calculate.addActionListener(event -> run.run());
        input.addActionListener(event -> run.run());
        copy.addActionListener(event -> copy(value.getText()));
        save.addActionListener(event -> {
            if (value.getText().equals("Ready when you are") || value.getText().startsWith("Error:")) {
                showError("Calculate a valid result before saving it.");
                return;
            }
            String name = JOptionPane.showInputDialog(frame, "Variable name (letters, digits, underscore):", "Save variable", JOptionPane.PLAIN_MESSAGE);
            if (name == null || name.isBlank()) return;
            if (!name.matches("[A-Za-z_][A-Za-z0-9_]*") || isFunctionName(name)) {
                showError("Use a valid variable name that is not a built-in function.");
                return;
            }
            try {
                variables.put(name.toLowerCase(Locale.ROOT), Double.parseDouble(value.getText().replace(",", "")));
                steps.setText("Saved " + name + " for this session.");
            } catch (NumberFormatException exception) {
                showError("That displayed result cannot be saved as a numeric variable.");
            }
        });
        page.add(top, BorderLayout.NORTH);
        page.add(answer, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildScientific() {
        JPanel page = page();
        page.setLayout(new BorderLayout(14, 14));
        page.add(sectionHeading("Scientific calculator", "Functions, constants, implicit multiplication and reusable variables."), BorderLayout.NORTH);
        JPanel card = card();
        card.setLayout(new BorderLayout(10, 14));
        JTextField expression = input("e.g. 2sin(pi/4) + ln(e^3)");
        card.add(expression, BorderLayout.NORTH);
        JTextArea notes = textArea("Functions: sin cos tan asin acos atan sinh cosh tanh sqrt root abs ln log log2 exp floor ceil round min max pow\nConstants: pi, e, tau   ·   Operators: + − × ÷ ^ !   ·   Use DEG/RAD in the header for trig.");
        notes.setRows(4);
        card.add(notes, BorderLayout.CENTER);
        JPanel resultPanel = new JPanel(new BorderLayout(6, 6));
        resultPanel.setOpaque(false);
        JLabel result = label("Enter an expression above.", 24, WHITE);
        JLabel explanation = label("Domain errors and unknown variables are reported here.", 12, MUTED);
        JButton evaluate = button("Evaluate", ACCENT);
        evaluate.addActionListener(event -> calculate(expression.getText(), result, explanation));
        resultPanel.add(result, BorderLayout.CENTER);
        resultPanel.add(explanation, BorderLayout.SOUTH);
        resultPanel.add(evaluate, BorderLayout.EAST);
        card.add(resultPanel, BorderLayout.SOUTH);
        page.add(card, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildGraphing() {
        JPanel page = page();
        page.setLayout(new BorderLayout(12, 12));
        page.add(sectionHeading("Graphing studio", "Cartesian plots mark sign-change roots and intersections. Separate curves with semicolons or new lines."), BorderLayout.NORTH);
        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setOpaque(false);
        activeGraph = new GraphPanel();
        graphExpressions = textArea("sin(x)\nx^2/10");
        graphExpressions.setRows(2);
        JPanel controls = card();
        controls.setLayout(new BorderLayout(8, 8));
        controls.add(graphExpressions, BorderLayout.CENTER);
        JPanel range = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        range.setOpaque(false);
        graphMinimum = input("-10");
        graphMaximum = input("10");
        graphMinimum.setPreferredSize(new Dimension(90, 38));
        graphMaximum.setPreferredSize(new Dimension(90, 38));
        JButton plot = button("Plot", ACCENT);
        range.add(label("x from", 12, MUTED)); range.add(graphMinimum);
        range.add(label("to", 12, MUTED)); range.add(graphMaximum); range.add(plot);
        controls.add(range, BorderLayout.SOUTH);
        plot.addActionListener(event -> plot(activeGraph, graphExpressions.getText(), graphMinimum.getText(), graphMaximum.getText()));
        center.add(controls, BorderLayout.NORTH);
        center.add(activeGraph, BorderLayout.CENTER);
        page.add(center, BorderLayout.CENTER);
        plot(activeGraph, graphExpressions.getText(), graphMinimum.getText(), graphMaximum.getText());
        return page;
    }

    private JPanel buildMathLab() {
        JPanel page = page();
        page.setLayout(new BorderLayout(12, 12));
        page.add(sectionHeading("Math & science lab", "Explore vectors, equations, physics, sequences, geometry and 3D surfaces."), BorderLayout.NORTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Math", buildMathTools());
        tabs.addTab("Science", buildScienceTools());
        styleTabs(tabs);
        page.add(tabs, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildMathTools() {
        JPanel page = new JPanel(new BorderLayout());
        page.setOpaque(false);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Calculus", buildCalculusTools());
        tabs.addTab("Algebra", buildAlgebraTools());
        tabs.addTab("Vectors", buildVectorTools());
        tabs.addTab("Matrices", buildMatrixTools());
        tabs.addTab("Sequences", buildCombinatoricsTools());
        tabs.addTab("Number theory", buildNumberTheoryTools());
        styleTabs(tabs);
        page.add(tabs, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildScienceTools() {
        JPanel page = new JPanel(new BorderLayout());
        page.setOpaque(false);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Physics", buildPhysicsTools());
        tabs.addTab("Trig & geometry", buildGeometryTools());
        tabs.addTab("3D surface", buildSurfaceTools());
        styleTabs(tabs);
        page.add(tabs, BorderLayout.CENTER);
        return page;
    }

    private static void styleTabs(JTabbedPane tabs) {
        tabs.setForeground(WHITE);
        tabs.setBackground(PANEL);
        tabs.setOpaque(true);
        tabs.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
    }

    private JPanel buildCalculusTools() {
        JPanel panel = card();
        panel.setLayout(new GridBagLayout());
        GridBagConstraints c = constraints();
        JTextField expression = input("x^2 - 2");
        JTextField xValue = input("3");
        JTextField lower = input("1");
        JTextField upper = input("2");
        JComboBox<String> rule = new JComboBox<>(new String[]{"Simpson", "Trapezoid", "Left", "Right", "Midpoint"});
        styleCombo(rule);
        JTextField intervals = input("100");
        JLabel output = label("Derivative, numerical integral, and root results appear here.", 14, WHITE);
        JButton derivative = button("Evaluate f′(x)", ACCENT);
        JButton integral = button("Integrate f(x)", PANEL);
        JButton root = button("Find root in range", PANEL);
        JButton newton = button("Newton from x", PANEL);
        addRow(panel, c, 0, "Function f(x)", expression);
        addRow(panel, c, 1, "x for derivative", xValue);
        addRow(panel, c, 2, "Lower bound", lower);
        addRow(panel, c, 3, "Upper bound", upper);
        addRow(panel, c, 4, "Integration rule", rule);
        addRow(panel, c, 5, "Rectangles / intervals", intervals);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        actions.add(derivative); actions.add(integral); actions.add(root); actions.add(newton);
        c.gridy = 6; c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL; panel.add(actions, c);
        c.gridy = 7; panel.add(output, c);
        derivative.addActionListener(event -> calculus(expression.getText(), xValue.getText(), lower.getText(), upper.getText(), "derivative", output));
        integral.addActionListener(event -> integrate(expression.getText(), lower.getText(), upper.getText(),
                (String) rule.getSelectedItem(), intervals.getText(), output));
        root.addActionListener(event -> calculus(expression.getText(), xValue.getText(), lower.getText(), upper.getText(), "root", output));
        newton.addActionListener(event -> newton(expression.getText(), xValue.getText(), output));
        return panel;
    }

    private JPanel buildMatrixTools() {
        JPanel panel = card();
        panel.setLayout(new GridBagLayout());
        GridBagConstraints c = constraints();
        JTextField a = input("1"), b = input("2"), cValue = input("3"), d = input("4");
        JComboBox<String> operation = new JComboBox<>(new String[]{"Determinant & eigenvalues", "Inverse", "Transpose", "Trace"});
        styleCombo(operation);
        JLabel result = label("Determinant is the signed area of the transformed unit square.", 14, WHITE);
        VectorPlotPanel determinantPlot = new VectorPlotPanel();
        determinantPlot.setVectors(1, 3, 2, 4);
        JButton calculate = button("Analyze matrix", ACCENT);
        addRow(panel, c, 0, "Matrix operation", operation);
        addRow(panel, c, 1, "Entry a₁₁", a);
        addRow(panel, c, 2, "Entry a₁₂", b);
        addRow(panel, c, 3, "Entry a₂₁", cValue);
        addRow(panel, c, 4, "Entry a₂₂", d);
        c.gridy = 5; c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL; panel.add(calculate, c);
        c.gridy = 6; panel.add(result, c);
        c.gridy = 7; c.weighty = 1; c.fill = GridBagConstraints.BOTH; c.gridwidth = 2;
        determinantPlot.setPreferredSize(new Dimension(440, 220));
        panel.add(determinantPlot, c);
        calculate.addActionListener(event -> matrix(a.getText(), b.getText(), cValue.getText(), d.getText(),
                operation.getSelectedIndex(), result, determinantPlot));
        return panel;
    }

    private JPanel buildAlgebraTools() {
        JPanel page = new JPanel(new BorderLayout());
        page.setOpaque(false);
        JTabbedPane tabs = new JTabbedPane();
        JPanel polynomial = card();
        polynomial.setLayout(new GridBagLayout());
        GridBagConstraints c = constraints();
        JTextField a = input("1"), b = input("-3"), coefficientC = input("2");
        JLabel roots = label("Solve ax² + bx + c = 0 (set a = 0 for a linear equation).", 14, WHITE);
        JButton solve = button("Solve polynomial", ACCENT);
        addRow(polynomial, c, 0, "Coefficient a", a);
        addRow(polynomial, c, 1, "Coefficient b", b);
        addRow(polynomial, c, 2, "Coefficient c", coefficientC);
        c.gridy = 3; c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL; polynomial.add(solve, c);
        c.gridy = 4; polynomial.add(roots, c);
        solve.addActionListener(event -> solvePolynomial(a.getText(), b.getText(), coefficientC.getText(), roots));

        JPanel systems = card();
        systems.setLayout(new GridBagLayout());
        GridBagConstraints s = constraints();
        JTextField[] values = {input("1"), input("1"), input("5"), input("2"), input("-1"), input("1")};
        String[] names = {"a in ax + by = e", "b in ax + by = e", "e in ax + by = e",
                "c in cx + dy = f", "d in cx + dy = f", "f in cx + dy = f"};
        for (int i = 0; i < values.length; i++) addRow(systems, s, i, names[i], values[i]);
        JLabel solution = label("Solve a pair of linear equations.", 14, WHITE);
        JButton solveSystem = button("Solve system", ACCENT);
        s.gridy = 6; s.gridx = 1; s.weightx = 1; s.fill = GridBagConstraints.HORIZONTAL; systems.add(solveSystem, s);
        s.gridy = 7; systems.add(solution, s);
        solveSystem.addActionListener(event -> solveSystem(values, solution));
        tabs.addTab("Linear & quadratic", polynomial);
        tabs.addTab("2×2 system", systems);
        styleTabs(tabs);
        page.add(tabs, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildVectorTools() {
        JPanel panel = card();
        panel.setLayout(new BorderLayout(10, 10));
        JTextField[] values = {input("3"), input("1"), input("1"), input("3"), input("0"), input("0")};
        JPanel inputs = new JPanel(new GridBagLayout());
        inputs.setOpaque(false);
        GridBagConstraints c = constraints();
        String[] names = {"Aₓ", "Aᵧ", "Bₓ", "Bᵧ", "Aᶻ", "Bᶻ"};
        for (int i = 0; i < values.length; i++) addRow(inputs, c, i, names[i], values[i]);
        JButton calculate = button("Draw & analyze vectors", ACCENT);
        JLabel output = label("Dot product, cross product, projection, lengths and determinant.", 13, WHITE);
        VectorPlotPanel plot = new VectorPlotPanel();
        calculate.addActionListener(event -> analyzeVectors(values, output, plot));
        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.setOpaque(false);
        top.add(inputs, BorderLayout.CENTER);
        JPanel actions = new JPanel(new BorderLayout(4, 4));
        actions.setOpaque(false);
        actions.add(calculate, BorderLayout.NORTH);
        actions.add(output, BorderLayout.CENTER);
        top.add(actions, BorderLayout.SOUTH);
        panel.add(top, BorderLayout.WEST);
        panel.add(plot, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildCombinatoricsTools() {
        JPanel panel = card();
        panel.setLayout(new GridBagLayout());
        GridBagConstraints c = constraints();
        JTextField n = input("10"), r = input("3"), count = input("12");
        JLabel output = label("Calculate nPr, nCr, factorials, and Fibonacci numbers.", 13, WHITE);
        JButton calculate = button("Generate", ACCENT);
        addRow(panel, c, 0, "n (0–5000)", n);
        addRow(panel, c, 1, "r (0–n)", r);
        addRow(panel, c, 2, "Fibonacci terms (0–100)", count);
        c.gridy = 3; c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL; panel.add(calculate, c);
        c.gridy = 4; c.weighty = 1; c.fill = GridBagConstraints.BOTH; panel.add(output, c);
        calculate.addActionListener(event -> sequences(n.getText(), r.getText(), count.getText(), output));
        return panel;
    }

    private JPanel buildPhysicsTools() {
        JPanel panel = card();
        panel.setLayout(new GridBagLayout());
        GridBagConstraints c = constraints();
        JComboBox<String> formulas = new JComboBox<>(new String[]{
                "Newton's second law · F = ma", "Kinetic energy · KE = ½mv²",
                "Gravitational energy · PE = mgh", "Weight · W = mg", "Ohm's law · V = IR",
                "Electric power · P = VI", "Work · W = Fd cos θ", "Density · ρ = m/V",
                "Pressure · p = F/A", "Free fall · h = ½gt²"});
        styleCombo(formulas);
        JTextField first = input("2"), second = input("3"), third = input("9.80665");
        JLabel help = label("Choose a formula; enter the named SI quantities below.", 13, MUTED);
        JLabel output = label("Use SI units (kg, m, s, A, V, N) unless the formula says otherwise.", 14, WHITE);
        JButton calculate = button("Calculate", ACCENT);
        addRow(panel, c, 0, "Physics formula", formulas);
        addRow(panel, c, 1, "Quantity 1", first);
        addRow(panel, c, 2, "Quantity 2", second);
        addRow(panel, c, 3, "Quantity 3", third);
        c.gridy = 4; c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL; panel.add(help, c);
        c.gridy = 5; panel.add(calculate, c);
        c.gridy = 6; c.weighty = 1; c.fill = GridBagConstraints.BOTH; panel.add(output, c);
        calculate.addActionListener(event -> physics(formulas.getSelectedIndex(), first.getText(), second.getText(), third.getText(), output));
        formulas.addActionListener(event -> help.setText(physicsHelp(formulas.getSelectedIndex())));
        help.setText(physicsHelp(formulas.getSelectedIndex()));
        return panel;
    }

    private JPanel buildGeometryTools() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        JTabbedPane tabs = new JTabbedPane();
        JPanel circle = card();
        circle.setLayout(new GridBagLayout());
        GridBagConstraints c = constraints();
        JTextField radius = input("5");
        JLabel circleResult = label("Circle area and circumference.", 14, WHITE);
        JButton circleButton = button("Calculate circle", ACCENT);
        addRow(circle, c, 0, "Radius", radius);
        c.gridy = 1; c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL; circle.add(circleButton, c);
        c.gridy = 2; circle.add(circleResult, c);
        circleButton.addActionListener(event -> circle(radius.getText(), circleResult));

        JPanel triangle = card();
        triangle.setLayout(new GridBagLayout());
        GridBagConstraints t = constraints();
        JTextField sideA = input("3"), sideB = input("4"), angle = input("90");
        JLabel triangleResult = label("Enter two sides and their included angle.", 14, WHITE);
        JButton triangleButton = button("Solve triangle", ACCENT);
        addRow(triangle, t, 0, "Side a", sideA);
        addRow(triangle, t, 1, "Side b", sideB);
        addRow(triangle, t, 2, "Included angle (degrees)", angle);
        t.gridy = 3; t.gridx = 1; t.weightx = 1; t.fill = GridBagConstraints.HORIZONTAL; triangle.add(triangleButton, t);
        t.gridy = 4; triangle.add(triangleResult, t);
        triangleButton.addActionListener(event -> triangle(sideA.getText(), sideB.getText(), angle.getText(), triangleResult));

        JPanel trig = card();
        trig.setLayout(new BorderLayout(10, 10));
        JTextField angleInput = input("45");
        JLabel trigResult = label("sin θ · cos θ · tan θ", 15, WHITE);
        JButton trigButton = button("Show angle", ACCENT);
        unitCircle = new UnitCirclePanel();
        trigButton.addActionListener(event -> unitCircle(angleInput.getText(), trigResult));
        JPanel trigControls = new JPanel(new BorderLayout(6, 6));
        trigControls.setOpaque(false);
        trigControls.add(label("Angle in degrees", 12, MUTED), BorderLayout.WEST);
        trigControls.add(angleInput, BorderLayout.CENTER);
        trigControls.add(trigButton, BorderLayout.EAST);
        trigControls.add(trigResult, BorderLayout.SOUTH);
        trig.add(trigControls, BorderLayout.NORTH);
        trig.add(unitCircle, BorderLayout.CENTER);
        tabs.addTab("Circle", circle);
        tabs.addTab("Triangle", triangle);
        tabs.addTab("Unit circle", trig);
        styleTabs(tabs);
        panel.add(tabs, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildSurfaceTools() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setOpaque(false);
        JPanel controls = card();
        controls.setLayout(new BorderLayout(8, 8));
        JTextField expression = input("sin(sqrt(x^2+y^2))");
        JPanel range = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        range.setOpaque(false);
        JTextField minimum = input("-5"), maximum = input("5");
        minimum.setPreferredSize(new Dimension(75, 38));
        maximum.setPreferredSize(new Dimension(75, 38));
        JButton plot = button("Plot z = f(x,y)", ACCENT);
        range.add(label("x,y range", 12, MUTED)); range.add(minimum); range.add(label("to", 12, MUTED));
        range.add(maximum); range.add(plot);
        controls.add(expression, BorderLayout.CENTER);
        controls.add(range, BorderLayout.SOUTH);
        SurfacePlotPanel surface = new SurfacePlotPanel();
        plot.addActionListener(event -> surface(surface, expression.getText(), minimum.getText(), maximum.getText()));
        panel.add(controls, BorderLayout.NORTH);
        panel.add(surface, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildNumberTheoryTools() {
        JPanel panel = card();
        panel.setLayout(new GridBagLayout());
        GridBagConstraints c = constraints();
        JTextField first = input("48"), second = input("18"), modulus = input("7");
        JLabel result = label("GCD, LCM, primality, modulo and modular exponentiation.", 14, WHITE);
        JButton calculate = button("Analyze integers", ACCENT);
        addRow(panel, c, 0, "Integer A", first);
        addRow(panel, c, 1, "Integer B / exponent", second);
        addRow(panel, c, 2, "Modulus", modulus);
        c.gridy = 3; c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL; panel.add(calculate, c);
        c.gridy = 4; panel.add(result, c);
        calculate.addActionListener(event -> numberTheory(first.getText(), second.getText(), modulus.getText(), result));
        return panel;
    }

    private void calculus(String expression, String xText, String lowerText, String upperText, String operation, JLabel output) {
        try {
            double value;
            String label;
            if (operation.equals("derivative")) {
                value = MathTools.derivative(expression, Double.parseDouble(xText.trim()), degrees);
                label = "Numerical derivative f′(x) ≈ ";
            } else if (operation.equals("integral")) {
                value = MathTools.integrate(expression, Double.parseDouble(lowerText.trim()), Double.parseDouble(upperText.trim()), degrees);
                label = "Definite integral ≈ ";
            } else {
                value = MathTools.solveRoot(expression, Double.parseDouble(lowerText.trim()), Double.parseDouble(upperText.trim()), degrees);
                label = "Root ≈ ";
            }
            if (!Double.isFinite(value)) throw new IllegalArgumentException("The result is outside the finite number range.");
            output.setText(label + NUMBER.format(value));
        } catch (NumberFormatException exception) {
            showError("Enter valid numeric x values and bounds.");
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void integrate(String expression, String lowerText, String upperText, String rule, String intervalsText, JLabel output) {
        try {
            double result = MathTools.integrate(expression, finiteNumber(lowerText), finiteNumber(upperText), degrees,
                    rule, Integer.parseInt(intervalsText.trim()));
            if (!Double.isFinite(result)) throw new IllegalArgumentException("The integral is outside the finite number range.");
            output.setText(rule + " numerical integral ≈ " + NUMBER.format(result));
        } catch (NumberFormatException exception) {
            showError("Enter numeric integration bounds and a whole-number interval count.");
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void newton(String expression, String initialText, JLabel output) {
        try {
            double root = MathTools.newtonRoot(expression, finiteNumber(initialText), degrees);
            output.setText("Newton-Raphson root ≈ " + NUMBER.format(root) + " (initial x = " + initialText.trim() + ")");
        } catch (NumberFormatException exception) {
            showError("Enter a finite numeric initial guess.");
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void solvePolynomial(String aText, String bText, String cText, JLabel output) {
        try {
            double a = finiteNumber(aText), b = finiteNumber(bText), c = finiteNumber(cText);
            MathTools.Roots roots = MathTools.solveQuadratic(a, b, c);
            if (roots.linear()) {
                output.setText("Linear solution: x = " + NUMBER.format(roots.first()));
            } else if (roots.imaginary() > 0) {
                output.setText("Complex roots: " + NUMBER.format(roots.first()) + " ± " + NUMBER.format(roots.imaginary()) + "i");
            } else if (Math.abs(roots.first() - roots.second()) < 1e-10) {
                output.setText("Repeated root: x = " + NUMBER.format(roots.first()));
            } else {
                output.setText("Roots: x₁ = " + NUMBER.format(roots.first()) + "   ·   x₂ = " + NUMBER.format(roots.second()));
            }
        } catch (NumberFormatException exception) {
            showError("Enter finite numeric polynomial coefficients.");
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void solveSystem(JTextField[] fields, JLabel output) {
        try {
            MathTools.LinearSystem solution = MathTools.solveSystem2x2(
                    finiteNumber(fields[0].getText()), finiteNumber(fields[1].getText()), finiteNumber(fields[2].getText()),
                    finiteNumber(fields[3].getText()), finiteNumber(fields[4].getText()), finiteNumber(fields[5].getText()));
            output.setText("x = " + NUMBER.format(solution.x()) + "   ·   y = " + NUMBER.format(solution.y())
                    + "   ·   determinant = " + NUMBER.format(solution.determinant()));
        } catch (NumberFormatException exception) {
            showError("Enter finite numeric coefficients for both equations.");
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void analyzeVectors(JTextField[] fields, JLabel output, VectorPlotPanel plot) {
        try {
            double ax = finiteNumber(fields[0].getText()), ay = finiteNumber(fields[1].getText());
            double bx = finiteNumber(fields[2].getText()), by = finiteNumber(fields[3].getText());
            double az = finiteNumber(fields[4].getText()), bz = finiteNumber(fields[5].getText());
            double dot = ax * bx + ay * by + az * bz;
            double crossX = ay * bz - az * by;
            double crossY = az * bx - ax * bz;
            double crossZ = ax * by - ay * bx;
            double area = Math.sqrt(crossX * crossX + crossY * crossY + crossZ * crossZ);
            double magnitudeA = Math.sqrt(ax * ax + ay * ay + az * az);
            double magnitudeB = Math.sqrt(bx * bx + by * by + bz * bz);
            if (!Double.isFinite(dot + area + magnitudeA + magnitudeB)) {
                throw new IllegalArgumentException("Vector values are too large to calculate safely.");
            }
            String projection = magnitudeB == 0 ? "undefined (B is the zero vector)"
                    : "<" + NUMBER.format(dot / (magnitudeB * magnitudeB) * bx) + ", "
                    + NUMBER.format(dot / (magnitudeB * magnitudeB) * by) + ", "
                    + NUMBER.format(dot / (magnitudeB * magnitudeB) * bz) + ">";
            output.setText("<html>|A| = " + NUMBER.format(magnitudeA) + " · |B| = " + NUMBER.format(magnitudeB)
                    + "<br>A · B = " + NUMBER.format(dot) + " · A × B = <" + NUMBER.format(crossX) + ", "
                    + NUMBER.format(crossY) + ", " + NUMBER.format(crossZ) + ">"
                    + "<br>Area |A×B| = " + NUMBER.format(area) + " · proj<sub>B</sub>(A) = " + projection + "</html>");
            plot.setVectors(ax, ay, bx, by);
        } catch (NumberFormatException exception) {
            showError("Enter finite numeric vector components.");
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void sequences(String nText, String rText, String countText, JLabel output) {
        try {
            int n = Integer.parseInt(nText.trim());
            int r = Integer.parseInt(rText.trim());
            int count = Integer.parseInt(countText.trim());
            output.setText("<html>n! = " + MathTools.factorial(n)
                    + "<br>nPr = " + MathTools.permutations(n, r)
                    + " · nCr = " + MathTools.combinations(n, r)
                    + "<br>Fibonacci: " + java.util.Arrays.toString(MathTools.fibonacci(count)) + "</html>");
        } catch (NumberFormatException exception) {
            showError("Enter whole numbers for n, r and the sequence length.");
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void physics(int formula, String firstText, String secondText, String thirdText, JLabel output) {
        try {
            double a = finiteNumber(firstText), b = finiteNumber(secondText), c = finiteNumber(thirdText);
            double result;
            String label;
            switch (formula) {
                case 0 -> { result = a * b; label = "Force = " + NUMBER.format(result) + " N (mass × acceleration)"; }
                case 1 -> { result = 0.5 * a * b * b; label = "Kinetic energy = " + NUMBER.format(result) + " J"; }
                case 2 -> { result = a * b * c; label = "Gravitational potential energy = " + NUMBER.format(result) + " J"; }
                case 3 -> { result = a * b; label = "Weight = " + NUMBER.format(result) + " N"; }
                case 4 -> { result = a * b; label = "Voltage = " + NUMBER.format(result) + " V (current × resistance)"; }
                case 5 -> { result = a * b; label = "Electric power = " + NUMBER.format(result) + " W"; }
                case 6 -> { result = a * b * Math.cos(Math.toRadians(c)); label = "Work = " + NUMBER.format(result) + " J"; }
                case 7 -> {
                    if (b == 0) throw new IllegalArgumentException("Volume must not be zero.");
                    result = a / b; label = "Density = " + NUMBER.format(result) + " kg/m³";
                }
                case 8 -> {
                    if (b == 0) throw new IllegalArgumentException("Area must not be zero.");
                    result = a / b; label = "Pressure = " + NUMBER.format(result) + " Pa";
                }
                case 9 -> { result = 0.5 * b * a * a; label = "Free-fall distance = " + NUMBER.format(result) + " m"; }
                default -> throw new IllegalArgumentException("Choose a supported physics formula.");
            }
            if (!Double.isFinite(result)) throw new IllegalArgumentException("The result is outside the finite number range.");
            output.setText(label);
        } catch (NumberFormatException exception) {
            showError("Enter finite numeric values in SI units.");
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private static String physicsHelp(int formula) {
        return switch (formula) {
            case 0 -> "Mass (kg) × acceleration (m/s²).";
            case 1 -> "Mass (kg) × speed (m/s); computes ½mv².";
            case 2 -> "Mass (kg), height (m), gravity (m/s²); Earth gravity ≈ 9.80665.";
            case 3 -> "Mass (kg) × gravity (m/s²); Earth gravity ≈ 9.80665.";
            case 4 -> "Current (A) × resistance (Ω) gives voltage (V).";
            case 5 -> "Voltage (V) × current (A) gives power (W).";
            case 6 -> "Force (N), distance (m), angle between them (degrees).";
            case 7 -> "Mass (kg) ÷ volume (m³).";
            case 8 -> "Force (N) ÷ area (m²).";
            case 9 -> "Time (seconds), gravity (m/s²); starts from rest.";
            default -> "Enter the required quantities in SI units.";
        };
    }

    private void circle(String radiusText, JLabel output) {
        try {
            double radius = finiteNumber(radiusText);
            if (radius < 0) throw new IllegalArgumentException("Radius cannot be negative.");
            output.setText("Area = " + NUMBER.format(Math.PI * radius * radius)
                    + " · Circumference = " + NUMBER.format(2 * Math.PI * radius));
        } catch (NumberFormatException exception) {
            showError("Enter a finite numeric radius.");
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void triangle(String aText, String bText, String angleText, JLabel output) {
        try {
            double a = finiteNumber(aText), b = finiteNumber(bText), angle = finiteNumber(angleText);
            if (a <= 0 || b <= 0 || angle <= 0 || angle >= 180) {
                throw new IllegalArgumentException("Sides must be positive and the included angle must be between 0° and 180°.");
            }
            double sideC = Math.sqrt(a * a + b * b - 2 * a * b * Math.cos(Math.toRadians(angle)));
            double area = 0.5 * a * b * Math.sin(Math.toRadians(angle));
            if (!Double.isFinite(sideC + area)) throw new IllegalArgumentException("The result is outside the finite number range.");
            output.setText("Third side = " + NUMBER.format(sideC) + " · Area = " + NUMBER.format(area));
        } catch (NumberFormatException exception) {
            showError("Enter finite numeric side lengths and an angle.");
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void unitCircle(String angleText, JLabel output) {
        try {
            double angle = finiteNumber(angleText);
            if (Math.abs(angle) > 1e9) throw new IllegalArgumentException("Enter an angle between -1,000,000,000° and 1,000,000,000°.");
            double normalized = angle % 360;
            double radians = Math.toRadians(normalized);
            double sin = Math.sin(radians), cos = Math.cos(radians);
            double tangent = Math.abs(cos) < 1e-12 ? Double.NaN : sin / cos;
            output.setText("sin = " + NUMBER.format(sin) + " · cos = " + NUMBER.format(cos)
                    + " · tan = " + (Double.isNaN(tangent) ? "undefined" : NUMBER.format(tangent)));
            unitCircle.setAngle(normalized);
        } catch (NumberFormatException exception) {
            showError("Enter a finite angle in degrees.");
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void surface(SurfacePlotPanel plot, String expression, String minimumText, String maximumText) {
        try {
            double minimum = finiteNumber(minimumText), maximum = finiteNumber(maximumText);
            if (minimum >= maximum) throw new IllegalArgumentException("The lower bound must be smaller than the upper bound.");
            if (maximum - minimum > 1000) throw new IllegalArgumentException("Choose a surface range no wider than 1000.");
            ExpressionEngine.evaluate(expression, Map.of("x", 0.5, "y", -0.5), false);
            plot.setSurface(expression, minimum, maximum);
        } catch (NumberFormatException exception) {
            showError("Enter finite numeric surface bounds.");
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private static double finiteNumber(String text) {
        double value = Double.parseDouble(text.trim());
        if (!Double.isFinite(value)) throw new IllegalArgumentException("Use finite numeric values.");
        return value;
    }

    private void matrix(String aText, String bText, String cText, String dText, int operation,
                        JLabel output, VectorPlotPanel determinantPlot) {
        try {
            double a = finiteNumber(aText), b = finiteNumber(bText), c = finiteNumber(cText), d = finiteNumber(dText);
            MathTools.Eigenvalues result = MathTools.eigenvalues2x2(a, b, c, d);
            if (!Double.isFinite(result.determinant()) || !Double.isFinite(result.complexReal())
                    || !Double.isFinite(result.imaginary()) || !Double.isFinite(result.firstReal())
                    || !Double.isFinite(result.secondReal())) {
                throw new IllegalArgumentException("Matrix values are too large to analyze safely.");
            }
            switch (operation) {
                case 1 -> {
                    if (Math.abs(result.determinant()) < 1e-12) {
                        throw new IllegalArgumentException("A matrix with zero determinant has no inverse.");
                    }
                    double inverseDeterminant = 1 / result.determinant();
                    output.setText("A⁻¹ = [[" + NUMBER.format(d * inverseDeterminant) + ", "
                            + NUMBER.format(-b * inverseDeterminant) + "], ["
                            + NUMBER.format(-c * inverseDeterminant) + ", "
                            + NUMBER.format(a * inverseDeterminant) + "]]");
                }
                case 2 -> output.setText("Aᵀ = [[" + NUMBER.format(a) + ", " + NUMBER.format(c)
                        + "], [" + NUMBER.format(b) + ", " + NUMBER.format(d) + "]]");
                case 3 -> output.setText("Trace(A) = " + NUMBER.format(a + d));
                default -> {
                    String eigenvalues = result.areComplex()
                            ? NUMBER.format(result.complexReal()) + " ± " + NUMBER.format(result.imaginary()) + "i"
                            : NUMBER.format(result.firstReal()) + ", " + NUMBER.format(result.secondReal());
                    output.setText("det(A) = " + NUMBER.format(result.determinant())
                            + " (signed area)   ·   Eigenvalues = " + eigenvalues);
                }
            }
            determinantPlot.setVectors(a, c, b, d);
        } catch (NumberFormatException exception) {
            showError("Enter four valid matrix entries.");
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void numberTheory(String firstText, String secondText, String modulusText, JLabel output) {
        try {
            BigInteger first = new BigInteger(firstText.trim());
            BigInteger second = new BigInteger(secondText.trim());
            BigInteger modulus = new BigInteger(modulusText.trim());
            if (modulus.signum() <= 0) {
                showError("The modulus must be a positive integer.");
                return;
            }
            if (second.signum() < 0) {
                showError("The modular exponent must be zero or a positive integer.");
                return;
            }
            BigInteger gcd = first.gcd(second);
            BigInteger lcm = first.signum() == 0 || second.signum() == 0
                    ? BigInteger.ZERO : first.divide(gcd).multiply(second).abs();
            output.setText("<html>GCD = " + gcd + " · LCM = " + lcm + " · A mod m = " + first.mod(modulus)
                    + " · A<sup>B</sup> mod m = " + first.mod(modulus).modPow(second.abs(), modulus)
                    + "<br>Prime? A: " + first.isProbablePrime(40) + " · B: " + second.isProbablePrime(40) + "</html>");
        } catch (NumberFormatException exception) {
            showError("Enter valid whole integers.");
        }
    }

    private JPanel buildConversions() {
        JPanel page = page();
        page.setLayout(new BorderLayout(14, 14));
        page.add(sectionHeading("Unit converter", "Instant, offline conversions with units grouped by dimension."), BorderLayout.NORTH);
        JPanel card = card();
        card.setLayout(new GridBagLayout());
        GridBagConstraints c = constraints();
        String[] units = {"km → mi", "mi → km", "m → ft", "ft → m", "cm → in", "in → cm",
                "kg → lb", "lb → kg", "°C → °F", "°F → °C", "L → US gal", "US gal → L",
                "hours → minutes", "minutes → hours", "days → weeks", "weeks → days"};
        JComboBox<String> choices = new JComboBox<>(units);
        styleCombo(choices);
        JTextField amount = input("1");
        JLabel output = label("Your converted value appears here.", 23, WHITE);
        JButton convert = button("Convert", ACCENT);
        addRow(card, c, 0, "Conversion", choices);
        addRow(card, c, 1, "Value", amount);
        c.gridy = 2; c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL; card.add(convert, c);
        c.gridy = 3; card.add(output, c);
        Consumer<Object> run = ignored -> convert(choices.getSelectedIndex(), amount.getText(), output);
        convert.addActionListener(event -> run.accept(null));
        amount.addActionListener(event -> run.accept(null));
        page.add(card, BorderLayout.CENTER);
        JLabel footnote = label("Currency rates are intentionally not shown as live: this build works offline and avoids stale financial quotes.", 12, MUTED);
        page.add(footnote, BorderLayout.SOUTH);
        return page;
    }

    private JPanel buildFinance() {
        JPanel page = page();
        page.setLayout(new BorderLayout(14, 14));
        page.add(sectionHeading("Loan & savings planner", "Estimate a fixed-rate monthly payment or future compound balance."), BorderLayout.NORTH);
        JPanel card = card();
        card.setLayout(new GridBagLayout());
        GridBagConstraints c = constraints();
        JTextField principal = input("250000");
        JTextField annualRate = input("6.5");
        JSpinner years = new JSpinner(new SpinnerNumberModel(30, 1, 100, 1));
        years.setBackground(PANEL);
        years.setForeground(WHITE);
        JComponent editor = years.getEditor();
        editor.setBackground(PANEL);
        if (editor instanceof JSpinner.DefaultEditor spinnerEditor) {
            spinnerEditor.getTextField().setForeground(WHITE);
            spinnerEditor.getTextField().setBackground(new Color(17, 24, 39));
            spinnerEditor.getTextField().setCaretColor(ACCENT);
        }
        JLabel payment = label("Enter values to estimate.", 24, WHITE);
        JLabel total = label("Loan payment uses monthly compounding and end-of-month payments.", 13, MUTED);
        JButton calculate = button("Calculate payment", ACCENT);
        addRow(card, c, 0, "Principal / loan amount", principal);
        addRow(card, c, 1, "Annual interest rate (%)", annualRate);
        addRow(card, c, 2, "Term (years)", years);
        c.gridy = 3; c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL; card.add(calculate, c);
        c.gridy = 4; card.add(payment, c);
        c.gridy = 5; card.add(total, c);
        calculate.addActionListener(event -> finance(principal.getText(), annualRate.getText(), ((Number) years.getValue()).intValue(), payment, total));
        page.add(card, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildStatistics() {
        JPanel page = page();
        page.setLayout(new BorderLayout(14, 14));
        page.add(sectionHeading("Statistics", "Descriptive statistics for a pasted list of comma-, space- or line-separated values."), BorderLayout.NORTH);
        JPanel card = card();
        card.setLayout(new BorderLayout(10, 10));
        JTextArea values = textArea("12, 18, 21, 21, 28, 35");
        values.setRows(5);
        JLabel output = label("Mean · median · mode · standard deviation · range", 15, WHITE);
        JButton analyze = button("Analyze data", ACCENT);
        analyze.addActionListener(event -> statistics(values.getText(), output));
        card.add(values, BorderLayout.NORTH);
        card.add(output, BorderLayout.CENTER);
        card.add(analyze, BorderLayout.SOUTH);
        page.add(card, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildProgrammer() {
        JPanel page = page();
        page.setLayout(new BorderLayout(14, 14));
        page.add(sectionHeading("Programmer tools", "Convert whole numbers between bases and inspect their binary representation."), BorderLayout.NORTH);
        JPanel card = card();
        card.setLayout(new GridBagLayout());
        GridBagConstraints c = constraints();
        JTextField number = input("255");
        JComboBox<String> base = new JComboBox<>(new String[]{"Decimal", "Binary", "Octal", "Hexadecimal"});
        styleCombo(base);
        JLabel output = label("Binary · Octal · Decimal · Hexadecimal", 17, WHITE);
        JTextField second = input("1");
        JComboBox<String> operation = new JComboBox<>(new String[]{"AND", "OR", "XOR"});
        styleCombo(operation);
        JLabel bitwise = label("Bitwise output appears here.", 15, WHITE);
        JButton convert = button("Convert", ACCENT);
        JButton apply = button("Apply bitwise operation", PANEL);
        addRow(card, c, 0, "Input value", number);
        addRow(card, c, 1, "Input base", base);
        c.gridy = 2; c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL; card.add(convert, c);
        c.gridy = 3; card.add(output, c);
        addRow(card, c, 4, "Second decimal integer", second);
        addRow(card, c, 5, "Operation", operation);
        c.gridy = 6; card.add(apply, c);
        c.gridy = 7; card.add(bitwise, c);
        convert.addActionListener(event -> programmer(number.getText(), base.getSelectedIndex(), output));
        apply.addActionListener(event -> bitwise(number.getText(), second.getText(), base.getSelectedIndex(), operation.getSelectedIndex(), bitwise));
        page.add(card, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildHistoryPage() {
        JPanel page = page();
        page.setLayout(new BorderLayout(10, 10));
        page.add(sectionHeading("Calculation history", "Recent calculations are saved locally on this device."), BorderLayout.NORTH);
        String[] columns = {"Expression", "Result"};
        historyModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        history.forEach(historyModel::addRow);
        JTable table = new JTable(historyModel);
        styleTable(table);
        JButton clear = button("Clear history", PANEL);
        clear.addActionListener(event -> {
            int answer = JOptionPane.showConfirmDialog(frame, "Clear all saved calculation history?", "Clear history", JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) return;
            history.clear();
            historyModel.setRowCount(0);
            saveHistory();
        });
        JPanel wrapper = card();
        wrapper.setLayout(new BorderLayout(8, 8));
        wrapper.add(new JScrollPane(table), BorderLayout.CENTER);
        wrapper.add(clear, BorderLayout.SOUTH);
        page.add(wrapper, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildAbout() {
        JPanel page = page();
        page.setLayout(new BorderLayout());
        JPanel card = card();
        card.setLayout(new BorderLayout(12, 16));
        card.add(label("Made for curious minds.", 27, WHITE), BorderLayout.NORTH);
        JTextArea about = textArea("Israr Ullah\nBS Computer Science student\n\nIsrar is building a strong foundation in software engineering and software development, with a curiosity for turning thoughtful ideas into useful, well-crafted applications.\n\nThis calculator is a showcase of that learning: a practical workspace bringing scientific maths, visualization and everyday tools together in one approachable interface.\n\nContact\nisraranon@gmail.com");
        about.setEditable(false);
        about.setRows(10);
        card.add(about, BorderLayout.CENTER);
        JLabel version = label("NOVA · Ultra Smart Calculator  |  Java Swing  |  Offline-ready", 12, MUTED);
        card.add(version, BorderLayout.SOUTH);
        page.add(card, BorderLayout.NORTH);
        return page;
    }

    private void calculate(String raw, JLabel result, JLabel explanation) {
        try {
            String expression = normalizeNaturalLanguage(raw);
            double value = ExpressionEngine.evaluate(expression, variables, degrees);
            String formatted = NUMBER.format(value);
            result.setText(formatted);
            explanation.setText("Evaluated " + expression.trim() + (degrees ? " · angles in degrees" : " · angles in radians"));
            addHistory(raw, formatted);
        } catch (IllegalArgumentException exception) {
            result.setText("Error: " + exception.getMessage());
            explanation.setText("Check the expression, function arguments, or variable names.");
        }
    }

    private static String normalizeNaturalLanguage(String raw) {
        String input = raw == null ? "" : raw.trim();
        input = input.replaceAll("(?i)^what\\s+is\\s+", "");
        java.util.regex.Matcher tip = java.util.regex.Pattern.compile("(?i)^(\\d+(?:\\.\\d+)?)\\s*%\\s*tip\\s+on\\s+([\\d,]+(?:\\.\\d+)?)$").matcher(input);
        if (tip.matches()) return "(" + tip.group(1) + "/100)*" + tip.group(2).replace(",", "");
        java.util.regex.Matcher percent = java.util.regex.Pattern.compile("(?i)^(\\d+(?:\\.\\d+)?)\\s*%\\s*of\\s*([\\d,]+(?:\\.\\d+)?)$").matcher(input);
        if (percent.matches()) return "(" + percent.group(1) + "/100)*" + percent.group(2).replace(",", "");
        java.util.regex.Matcher conversion = java.util.regex.Pattern.compile(
                "(?i)^convert\\s+([\\d,]+(?:\\.\\d+)?)\\s+([a-z]+)\\s+to\\s+([a-z]+)$").matcher(input);
        if (conversion.matches()) {
            double factor = conversionFactor(conversion.group(2), conversion.group(3));
            return "(" + conversion.group(1).replace(",", "") + ")*" + factor;
        }
        return input.replace(",", "");
    }

    private void addHistory(String expression, String result) {
        history.add(0, new String[]{expression, result});
        if (history.size() > 200) history.remove(history.size() - 1);
        if (historyModel != null) {
            historyModel.insertRow(0, new Object[]{expression, result});
            if (historyModel.getRowCount() > 200) historyModel.removeRow(historyModel.getRowCount() - 1);
        }
        saveHistory();
    }

    private void loadHistory() {
        if (!Files.exists(historyPath)) return;
        try {
            for (String line : Files.readAllLines(historyPath, StandardCharsets.UTF_8)) {
                int separator = line.indexOf('\t');
                if (separator > 0) history.add(new String[]{line.substring(separator + 1), line.substring(0, separator)});
            }
        } catch (IOException exception) {
            System.err.println("Could not load calculator history: " + exception.getMessage());
        }
    }

    private void saveHistory() {
        try {
            Files.createDirectories(historyPath.getParent());
            List<String> rows = history.stream().map(row -> cleanHistoryField(row[1]) + "\t" + cleanHistoryField(row[0])).toList();
            Files.write(historyPath, rows, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            showError("Could not save calculation history: " + exception.getMessage());
        }
    }

    private static String cleanHistoryField(String value) {
        return value.replace('\t', ' ').replace('\r', ' ').replace('\n', ' ');
    }

    private void preview(String expression, JLabel output) {
        if (expression.isBlank()) {
            output.setText("Live preview appears as you type.");
            return;
        }
        try {
            output.setText("=  " + NUMBER.format(ExpressionEngine.evaluate(normalizeNaturalLanguage(expression), variables, degrees)));
        } catch (IllegalArgumentException exception) {
            output.setText("Keep typing…");
        }
    }

    private void plot(GraphPanel graph, String expression, String low, String high) {
        try {
            double minimum = Double.parseDouble(low);
            double maximum = Double.parseDouble(high);
            if (!Double.isFinite(minimum) || !Double.isFinite(maximum) || minimum >= maximum) {
                showError("The graph range must have a finite lower bound smaller than its upper bound.");
                return;
            }
            graph.setPlot(expression, minimum, maximum, degrees);
        } catch (NumberFormatException exception) {
            showError("Enter numeric graph bounds, such as -10 and 10.");
        } catch (IllegalArgumentException exception) {
            if (!exception.getMessage().contains("Unknown variable or constant: x")) showError(exception.getMessage());
            else graph.setPlot(expression, parseOr(low, -10), parseOr(high, 10), degrees);
        }
    }

    private void refreshGraph() {
        if (activeGraph != null) plot(activeGraph, graphExpressions.getText(), graphMinimum.getText(), graphMaximum.getText());
    }

    private static double conversionFactor(String from, String to) {
        Map<String, Double> metres = Map.ofEntries(
                Map.entry("km", 1000.0), Map.entry("kilometer", 1000.0), Map.entry("kilometers", 1000.0),
                Map.entry("mi", 1609.344), Map.entry("mile", 1609.344), Map.entry("miles", 1609.344),
                Map.entry("m", 1.0), Map.entry("meter", 1.0), Map.entry("meters", 1.0),
                Map.entry("ft", 0.3048), Map.entry("foot", 0.3048), Map.entry("feet", 0.3048),
                Map.entry("cm", 0.01), Map.entry("mm", 0.001), Map.entry("in", 0.0254),
                Map.entry("inch", 0.0254), Map.entry("inches", 0.0254));
        Double source = metres.get(from.toLowerCase(Locale.ROOT));
        Double destination = metres.get(to.toLowerCase(Locale.ROOT));
        if (source == null || destination == null) {
            throw new IllegalArgumentException("Natural-language conversion currently supports distance units (km, mi, m, ft, cm, mm and in).");
        }
        return source / destination;
    }

    private void convert(int index, String input, JLabel output) {
        try {
            double value = Double.parseDouble(input.replace(",", "").trim());
            double converted = switch (index) {
                case 0 -> value * 0.6213711922;
                case 1 -> value / 0.6213711922;
                case 2 -> value * 3.280839895;
                case 3 -> value / 3.280839895;
                case 4 -> value * 0.3937007874;
                case 5 -> value / 0.3937007874;
                case 6 -> value * 2.2046226218;
                case 7 -> value / 2.2046226218;
                case 8 -> value * 9 / 5 + 32;
                case 9 -> (value - 32) * 5 / 9;
                case 10 -> value * 0.2641720524;
                case 11 -> value / 0.2641720524;
                case 12 -> value * 60;
                case 13 -> value / 60;
                case 14 -> value / 7;
                case 15 -> value * 7;
                default -> throw new IllegalArgumentException("Choose a supported conversion.");
            };
            String[] parts = {"mi", "km", "ft", "m", "in", "cm", "lb", "kg", "°F", "°C",
                    "US gal", "L", "minutes", "hours", "weeks", "days"};
            output.setText(NUMBER.format(converted) + " " + parts[index]);
        } catch (NumberFormatException exception) {
            showError("Enter a valid numeric amount.");
        }
    }

    private void finance(String principalText, String rateText, int years, JLabel payment, JLabel total) {
        try {
            double principal = Double.parseDouble(principalText.replace(",", "").trim());
            double annualRate = Double.parseDouble(rateText.trim()) / 100;
            if (!Double.isFinite(principal) || !Double.isFinite(annualRate) || principal <= 0 || annualRate < 0) {
                showError("Principal must be positive and the annual rate cannot be negative.");
                return;
            }
            int months = Math.multiplyExact(years, 12);
            double monthlyRate = annualRate / 12;
            double monthlyPayment = monthlyRate == 0 ? principal / months
                    : principal * monthlyRate / (1 - Math.pow(1 + monthlyRate, -months));
            payment.setText("Estimated monthly payment: " + NUMBER.format(monthlyPayment));
            total.setText("Total paid " + NUMBER.format(monthlyPayment * months) + "  ·  Interest " + NUMBER.format(monthlyPayment * months - principal));
        } catch (NumberFormatException | ArithmeticException exception) {
            showError("Enter a valid amount and interest rate.");
        }
    }

    private void statistics(String text, JLabel output) {
        try {
            String[] tokens = text.trim().split("[\\s,;]+");
            double[] values = new double[tokens.length];
            for (int i = 0; i < tokens.length; i++) {
                values[i] = Double.parseDouble(tokens[i]);
                if (!Double.isFinite(values[i])) throw new NumberFormatException();
            }
            if (values.length == 0 || tokens.length == 1 && tokens[0].isBlank()) {
                showError("Enter at least one numeric value.");
                return;
            }
            double[] sorted = values.clone();
            java.util.Arrays.sort(sorted);
            double sum = 0;
            Map<Double, Integer> counts = new LinkedHashMap<>();
            for (double value : values) { sum += value; counts.merge(value, 1, Integer::sum); }
            double mean = sum / values.length;
            double squared = 0;
            for (double value : values) squared += Math.pow(value - mean, 2);
            double median = sorted.length % 2 == 0
                    ? (sorted[sorted.length / 2 - 1] + sorted[sorted.length / 2]) / 2
                    : sorted[sorted.length / 2];
            double q1 = median(sorted, 0, sorted.length / 2);
            double q3 = median(sorted, (sorted.length + 1) / 2, sorted.length);
            double iqr = q3 - q1;
            int outliers = 0;
            for (double value : sorted) {
                if (value < q1 - 1.5 * iqr || value > q3 + 1.5 * iqr) outliers++;
            }
            int highest = counts.values().stream().max(Comparator.naturalOrder()).orElse(0);
            String mode = highest == 1 ? "none" : counts.entrySet().stream().filter(entry -> entry.getValue() == highest)
                    .map(entry -> NUMBER.format(entry.getKey())).reduce((a, b) -> a + ", " + b).orElse("none");
            output.setText("<html>n = " + values.length + " &nbsp;·&nbsp; mean = " + NUMBER.format(mean)
                    + " &nbsp;·&nbsp; median = " + NUMBER.format(median) + " &nbsp;·&nbsp; mode = " + mode
                    + "<br>population σ = " + NUMBER.format(Math.sqrt(squared / values.length))
                    + " &nbsp;·&nbsp; sample s = " + (values.length > 1 ? NUMBER.format(Math.sqrt(squared / (values.length - 1))) : "—")
                    + " &nbsp;·&nbsp; range = " + NUMBER.format(sorted[sorted.length - 1] - sorted[0])
                    + "<br>Q1 = " + NUMBER.format(q1) + " · Q3 = " + NUMBER.format(q3)
                    + " · IQR = " + NUMBER.format(iqr) + " · 1.5×IQR outliers = " + outliers + "</html>");
        } catch (NumberFormatException exception) {
            showError("All entries must be finite numbers separated by commas, spaces or new lines.");
        }
    }

    private static double median(double[] sorted, int start, int end) {
        int length = end - start;
        if (length <= 0) return sorted[0];
        int middle = start + length / 2;
        return length % 2 == 0 ? (sorted[middle - 1] + sorted[middle]) / 2 : sorted[middle];
    }

    private void programmer(String raw, int baseIndex, JLabel output) {
        try {
            int radix = switch (baseIndex) { case 1 -> 2; case 2 -> 8; case 3 -> 16; default -> 10; };
            String normalized = raw.trim().replace("_", "");
            if (baseIndex == 3 && normalized.toLowerCase(Locale.ROOT).startsWith("0x")) normalized = normalized.substring(2);
            if (baseIndex == 1 && normalized.toLowerCase(Locale.ROOT).startsWith("0b")) normalized = normalized.substring(2);
            long number = Long.parseLong(normalized, radix);
            output.setText("BIN  " + Long.toBinaryString(number) + "     OCT  " + Long.toOctalString(number)
                    + "     DEC  " + number + "     HEX  " + Long.toHexString(number).toUpperCase(Locale.ROOT));
        } catch (NumberFormatException exception) {
            showError("That value is not a valid whole number in the selected base.");
        }
    }

    private void bitwise(String first, String second, int baseIndex, int operationIndex, JLabel output) {
        try {
            int radix = switch (baseIndex) { case 1 -> 2; case 2 -> 8; case 3 -> 16; default -> 10; };
            long a = Long.parseLong(first.trim().replace("_", ""), radix);
            long b = Long.parseLong(second.trim().replace("_", ""), 10);
            long result = switch (operationIndex) { case 1 -> a | b; case 2 -> a ^ b; default -> a & b; };
            output.setText("Result: " + result + "   ·   BIN " + Long.toBinaryString(result) + "   ·   HEX " + Long.toHexString(result).toUpperCase(Locale.ROOT));
        } catch (NumberFormatException exception) {
            showError("Enter valid whole numbers for the selected operation.");
        }
    }

    private void showPage(String name) {
        CardLayout layout = (CardLayout) pages.getLayout();
        layout.show(pages, name);
        frame.setTitle("NOVA · " + name);
    }

    private void copy(String text) {
        try {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
        } catch (java.awt.HeadlessException | IllegalStateException exception) {
            showError("The clipboard is not available right now.");
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(frame, message, "NOVA · Check your input", JOptionPane.WARNING_MESSAGE);
    }

    private static boolean isFunctionName(String name) {
        return List.of("sin", "cos", "tan", "asin", "acos", "atan", "sinh", "cosh", "tanh",
                "sqrt", "root", "log", "log10", "log2", "ln", "abs", "exp", "min", "max",
                "pow", "floor", "ceil", "round", "pi", "e", "tau").contains(name.toLowerCase(Locale.ROOT));
    }

    private static JPanel page() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(2, 0, 0, 0));
        return panel;
    }
    private static JScrollPane scrollable(Component view) {
        JScrollPane scroll = new JScrollPane(view, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        return scroll;
    }
    private static JPanel card() {
        JPanel panel = new JPanel();
        panel.setBackground(PANEL);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        return panel;
    }
    private static JLabel label(String text, int size, Color color) {
        JLabel label = new JLabel(text);
        label.setForeground(color);
        label.setFont(new Font("Segoe UI", Font.PLAIN, size));
        return label;
    }
    private static JTextField input(String placeholder) {
        JTextField field = new JTextField();
        field.setText(placeholder);
        field.setForeground(WHITE);
        field.setCaretColor(ACCENT);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setBackground(new Color(17, 24, 39));
        field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(51, 65, 85)),
                new EmptyBorder(10, 12, 10, 12)));
        return field;
    }
    private static JTextArea textArea(String text) {
        JTextArea area = new JTextArea(text);
        area.setForeground(WHITE);
        area.setCaretColor(ACCENT);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        area.setBackground(new Color(17, 24, 39));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(10, 12, 10, 12));
        return area;
    }
    private static JButton button(String text, Color background) {
        JButton button = new JButton(text);
        button.setForeground(isLight(background) ? BG : WHITE);
        button.setBackground(background);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBorder(new EmptyBorder(10, 14, 10, 14));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setRolloverEnabled(false);
        return button;
    }
    private static boolean isLight(Color color) {
        double luminance = (0.2126 * color.getRed() + 0.7152 * color.getGreen() + 0.0722 * color.getBlue()) / 255;
        return luminance > 0.55;
    }
    private static void styleCombo(JComboBox<String> combo) {
        combo.setForeground(WHITE);
        combo.setBackground(PANEL);
        combo.setOpaque(true);
        combo.setRenderer((list, value, index, selected, focused) -> {
            JLabel item = new JLabel(value == null ? "" : value);
            item.setOpaque(true);
            item.setBorder(new EmptyBorder(6, 8, 6, 8));
            item.setForeground(WHITE);
            item.setBackground(selected ? new Color(51, 65, 85) : PANEL);
            return item;
        });
    }
    private static GridBagConstraints constraints() {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 12);
        c.anchor = GridBagConstraints.WEST;
        return c;
    }
    private static void addRow(JPanel panel, GridBagConstraints c, int row, String name, Component field) {
        c.gridy = row; c.gridx = 0; c.weightx = 0; c.fill = GridBagConstraints.NONE;
        panel.add(label(name, 13, MUTED), c);
        c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        field.setPreferredSize(new Dimension(280, 42));
        panel.add(field, c);
    }
    private static void styleTable(JTable table) {
        table.setBackground(new Color(17, 24, 39));
        table.setForeground(WHITE);
        table.setSelectionBackground(new Color(51, 65, 85));
        table.setSelectionForeground(WHITE);
        table.setGridColor(new Color(51, 65, 85));
        table.setRowHeight(32);
        table.getTableHeader().setBackground(PANEL);
        table.getTableHeader().setForeground(WHITE);
        table.getTableHeader().setOpaque(true);
    }
    private static DocumentListener listener(Runnable action) {
        return new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { action.run(); }
            @Override public void removeUpdate(DocumentEvent event) { action.run(); }
            @Override public void changedUpdate(DocumentEvent event) { action.run(); }
        };
    }
    private static double parseOr(String value, double fallback) {
        try { return Double.parseDouble(value); } catch (NumberFormatException exception) { return fallback; }
    }
    private static JPanel sectionHeading(String title, String subtitle) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new javax.swing.BoxLayout(panel, javax.swing.BoxLayout.Y_AXIS));
        panel.add(label(title, 21, WHITE));
        JLabel sub = label(subtitle, 12, MUTED);
        sub.setBorder(new EmptyBorder(5, 0, 0, 0));
        panel.add(sub);
        return panel;
    }
}
