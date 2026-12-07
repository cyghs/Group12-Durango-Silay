/*
 * CPE 3108 - Numerical Methods
 * Project 12: Water Pipe Leak Equation Solver (Java GUI)
 * Method: Bisection Method
 *
 * Module 3 (main): Main - the GUI.
 * It uses:  PipeEquation   (the equation model)
 *           BisectionSolver (the root-finding method)
 *
 * Compile: javac *.java
 * Run:     java Main
 */
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class Main extends JFrame {

    JComboBox<String> cbModel = new JComboBox<>(new String[] {
        "1. Linear pressure drop: P0 - k*x",
        "2. Quadratic pressure: a*x^2 + b*x + c",
        "3. Exponential flow: Q0*e^(-k*x)",
        "4. Cubic: a*x^3 + b*x^2 + c*x + d" });
    JLabel[] lblP = { new JLabel(), new JLabel(), new JLabel(), new JLabel() };
    JTextField[] txtP = { new JTextField("500000"), new JTextField("2000"),
                          new JTextField(), new JTextField() };
    JTextField txtObs = new JTextField("420000");
    JTextField txtA   = new JTextField("0");
    JTextField txtB   = new JTextField("100");
    JTextField txtTol = new JTextField("0.0001");
    DefaultTableModel tableModel = new DefaultTableModel(
        new String[] { "Iter", "a", "b", "c", "g(c)" }, 0);
    JLabel lblResult = new JLabel(" ");

    public Main() {
        super("Water Pipe Leak Equation Solver (Bisection Method)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // --- input panel (left) ---
        JPanel input = new JPanel(new GridLayout(0, 2, 6, 6));
        input.setBorder(BorderFactory.createTitledBorder("Inputs"));
        input.add(new JLabel("Equation model:"));
        input.add(cbModel);
        for (int i = 0; i < 4; i++) {
            input.add(lblP[i]);
            input.add(txtP[i]);
        }
        input.add(new JLabel("Observed (Pa, bar, L/s):")); input.add(txtObs);
        input.add(new JLabel("Interval start a (m):"));    input.add(txtA);
        input.add(new JLabel("Interval end b (m):"));      input.add(txtB);
        input.add(new JLabel("Tolerance:"));               input.add(txtTol);

        JButton btnSolve = new JButton("Solve");
        JButton btnClear = new JButton("Clear");
        input.add(btnSolve);
        input.add(btnClear);

        // --- table (center) ---
        JTable table = new JTable(tableModel);
        table.setEnabled(false);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Bisection iterations"));
        scroll.setPreferredSize(new Dimension(450, 300));

        // --- result (bottom) ---
        lblResult.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblResult.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));

        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        top.add(input, BorderLayout.WEST);
        top.add(scroll, BorderLayout.CENTER);
        add(top, BorderLayout.CENTER);
        add(lblResult, BorderLayout.SOUTH);

        // --- events ---
        cbModel.addActionListener(e -> updateFields());
        btnSolve.addActionListener(e -> solve());
        btnClear.addActionListener(e -> clear());

        updateFields();
        pack();
        setLocationRelativeTo(null);
    }

    // show only the constants needed by the selected model
    void updateFields() {
        String[][] labels = {
            { "P0 (initial pressure):", "k (loss per meter):", "", "" },
            { "a:", "b:", "c:", "" },
            { "Q0 (initial flow):", "k (decay constant):", "", "" },
            { "a:", "b:", "c:", "d:" } };
        int sel = cbModel.getSelectedIndex();
        for (int i = 0; i < 4; i++) {
            lblP[i].setText(labels[sel][i]);
            txtP[i].setEnabled(!labels[sel][i].isEmpty());
        }
    }

    void clear() {
        for (JTextField t : txtP) t.setText("");
        txtObs.setText("");
        txtA.setText("");
        txtB.setText("");
        txtTol.setText("0.0001");
        tableModel.setRowCount(0);
        lblResult.setText(" ");
    }

    void solve() {
        try {
            // read the inputs
            double[] p = new double[4];
            for (int i = 0; i < 4; i++)
                if (txtP[i].isEnabled()) p[i] = Double.parseDouble(txtP[i].getText().trim());
            double observed = Double.parseDouble(txtObs.getText().trim());
            double a   = Double.parseDouble(txtA.getText().trim());
            double b   = Double.parseDouble(txtB.getText().trim());
            double tol = Double.parseDouble(txtTol.getText().trim());

            if (a >= b) {
                JOptionPane.showMessageDialog(this, "Interval start a must be less than end b.",
                        "Invalid Interval", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (tol <= 0) {
                JOptionPane.showMessageDialog(this, "Tolerance must be greater than 0.",
                        "Invalid Tolerance", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Module 1: build the equation
            PipeEquation eq = new PipeEquation(cbModel.getSelectedIndex() + 1, p, observed);

            // Module 2: solve using bisection
            BisectionSolver.Result r = BisectionSolver.solve(eq, a, b, tol);

            // show the results
            tableModel.setRowCount(0);
            for (double[] s : r.steps)
                tableModel.addRow(new Object[] { (int) s[0], String.format("%.6f", s[1]),
                        String.format("%.6f", s[2]), String.format("%.6f", s[3]),
                        String.format("%.6f", s[4]) });

            switch (r.status) {
                case FOUND:
                    lblResult.setText(String.format("Estimated leak location: %.6f m  (iterations: %d)",
                            r.root, r.iterations));
                    break;
                case NO_SIGN_CHANGE:
                    lblResult.setText(String.format(
                            "No solution found: g(a) and g(b) have the same sign in [%.2f, %.2f] m.", a, b));
                    break;
                default:
                    lblResult.setText("Method did not converge within "
                            + BisectionSolver.MAX_ITER + " iterations.");
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers in all enabled fields.",
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}