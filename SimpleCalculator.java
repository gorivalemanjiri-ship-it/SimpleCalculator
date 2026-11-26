import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;

public class SimpleCalculator extends JFrame implements ActionListener {

    JTextField display;
    JLabel expression;

    double firstNumber = 0;
    String operator = "";
    boolean newNumber = true;

    public SimpleCalculator() {

        setTitle("Simple Calculator");
        setSize(380, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        getContentPane().setBackground(new Color(35, 35, 45));
        setLayout(new BorderLayout(10, 10));

        // Display panel
        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        topPanel.setBackground(new Color(245, 245, 245));

        expression = new JLabel(" ");
        expression.setFont(new Font("Arial", Font.PLAIN, 18));
        expression.setHorizontalAlignment(JLabel.RIGHT);
        expression.setForeground(Color.GRAY);
        expression.setBorder(
            BorderFactory.createEmptyBorder(10, 15, 0, 15));

        display = new JTextField("0");
        display.setFont(new Font("Arial", Font.BOLD, 34));
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setEditable(false);
        display.setBorder(
            BorderFactory.createEmptyBorder(5, 15, 10, 15));
        display.setBackground(new Color(245, 245, 245));

        topPanel.add(expression);
        topPanel.add(display);

        add(topPanel, BorderLayout.NORTH);

        // Button panel
        JPanel panel = new JPanel(new GridLayout(5, 4, 8, 8));
        panel.setBackground(new Color(35, 35, 45));
        panel.setBorder(
            BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] buttons = {
            "C", "DEL", "%", "/",
            "7", "8", "9", "*",
            "4", "5", "6", "-",
            "1", "2", "3", "+",
            "+/-", "0", ".", "="
        };

        for (String value : buttons) {

            JButton button = new JButton(value);
            button.setFont(new Font("Arial", Font.BOLD, 20));
            button.setFocusPainted(false);
            button.setOpaque(true);
            button.setBorderPainted(false);

            if (value.equals("=")) {
                button.setBackground(new Color(30, 150, 90));
                button.setForeground(Color.WHITE);
            }
            else if ("+-*/%".contains(value)
                    || value.equals("C")
                    || value.equals("DEL")
                    || value.equals("+/-")) {

                button.setBackground(new Color(90, 100, 125));
                button.setForeground(Color.WHITE);
            }
            else {
                button.setBackground(new Color(230, 230, 240));
                button.setForeground(Color.BLACK);
            }

            button.addActionListener(this);
            panel.add(button);
        }

        add(panel, BorderLayout.CENTER);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        String command = e.getActionCommand();

        if (command.equals("C")) {
            clearCalculator();
            return;
        }

        if (command.equals("DEL")) {

            if (!newNumber && !display.getText().equals("Error")) {

                String value = display.getText();

                if (value.length() > 1) {
                    display.setText(
                        value.substring(0, value.length() - 1));
                }
                else {
                    display.setText("0");
                }

                updateExpression();
            }
            return;
        }

        if (command.equals("+/-")) {

            if (!display.getText().equals("Error")) {
                double value = Double.parseDouble(display.getText());
                display.setText(formatNumber(-value));
                newNumber = false;
                updateExpression();
            }
            return;
        }

        if (command.equals("%")) {

            if (!display.getText().equals("Error")) {
                double value = Double.parseDouble(display.getText());
                display.setText(formatNumber(value / 100));
                newNumber = false;
                updateExpression();
            }
            return;
        }

        if (command.equals(".")) {

            if (display.getText().equals("Error")) {
                clearCalculator();
            }

            if (newNumber) {
                display.setText("0.");
                newNumber = false;
            }
            else if (!display.getText().contains(".")) {
                display.setText(display.getText() + ".");
            }

            updateExpression();
            return;
        }

        if (command.matches("[0-9]")) {

            if (display.getText().equals("Error")) {
                clearCalculator();
            }

            if (newNumber) {
                display.setText(command);
                newNumber = false;
            }
            else {
                display.setText(display.getText() + command);
            }

            updateExpression();
            return;
        }

        if (command.equals("=")) {

            if (!operator.equals("") && !newNumber) {
                calculate();
            }
            return;
        }

        if (command.equals("+") || command.equals("-")
                || command.equals("*") || command.equals("/")) {

            if (display.getText().equals("Error")) {
                clearCalculator();
                return;
            }

            if (!operator.equals("") && !newNumber) {
                calculate();
                if (!operator.equals("") ||
                        display.getText().equals("Error")) {
                    return;
                }
            }

            firstNumber = Double.parseDouble(display.getText());
            operator = command;
            newNumber = true;

            expression.setText(
                formatNumber(firstNumber) + " " + operator);
        }
    }

    private void updateExpression() {

        if (!operator.equals("")) {
            expression.setText(
                formatNumber(firstNumber) + " " +
                operator + " " + display.getText());
        }
        else if (newNumber) {
            expression.setText(" ");
        }
    }

    private void calculate() {

        double secondNumber =
            Double.parseDouble(display.getText());

        double result = 0;

        String oldOperator = operator;
        double oldFirst = firstNumber;

        switch (operator) {

            case "+":
                result = firstNumber + secondNumber;
                break;

            case "-":
                result = firstNumber - secondNumber;
                break;

            case "*":
                result = firstNumber * secondNumber;
                break;

            case "/":

                if (secondNumber == 0) {
                    display.setText("Error");
                    expression.setText("Cannot divide by zero");
                    operator = "";
                    newNumber = true;
                    return;
                }

                result = firstNumber / secondNumber;
                break;
        }

        expression.setText(
            formatNumber(oldFirst) + " " +
            oldOperator + " " +
            formatNumber(secondNumber) + " =");

        display.setText(formatNumber(result));

        firstNumber = result;
        operator = "";
        newNumber = true;
    }

    private void clearCalculator() {

        display.setText("0");
        expression.setText(" ");
        firstNumber = 0;
        operator = "";
        newNumber = true;
    }

    private String formatNumber(double number) {

        if (Double.isNaN(number) ||
                Double.isInfinite(number)) {
            return "Error";
        }

        DecimalFormat df = new DecimalFormat("0.##########");
        return df.format(number);
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(new Runnable() {

            public void run() {
                new SimpleCalculator();
            }
        });
    }
}
