
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class ScientificCalculator extends JFrame
        implements ActionListener {

    private final JTextField display;
    private double firstNumber = 0;
    private String operator = "";
    private boolean newInput = true;

    public ScientificCalculator() {

        setTitle("Scientific Calculator");
        setSize(450, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        display = new JTextField("0");
        display.setFont(new Font("Arial", Font.BOLD, 30));
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setEditable(false);
        display.setBackground(new Color(30, 30, 30));
        display.setForeground(Color.WHITE);

        add(display, BorderLayout.NORTH);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(7, 5, 6, 6));
        panel.setBackground(new Color(25, 25, 25));

        String[] buttons = {
            "sin", "cos", "tan", "log", "ln",
            "sqrt", "x²", "x^y", "n!", "%",
            "7", "8", "9", "/", "DEL",
            "4", "5", "6", "*", "C",
            "1", "2", "3", "-", "π",
            "0", ".", "±", "+", "e",
            "1/x", "10^x", "e^x", "ABS", "="
        };

        for (String text : buttons) {

            JButton button = new JButton(text);

            button.setFont(new Font("Arial", Font.BOLD, 18));
            button.setFocusPainted(false);
            button.setForeground(Color.WHITE);
            button.setBackground(new Color(55, 55, 55));

            if (text.equals("=")) {
                button.setBackground(new Color(0, 140, 90));
            } else if (text.equals("C")) {
                button.setBackground(new Color(180, 50, 50));
            }

            button.addActionListener(this);
            panel.add(button);
        }

        add(panel, BorderLayout.CENTER);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent event) {

        String command = event.getActionCommand();

        try {

            if (command.equals("C")) {
                display.setText("0");
                firstNumber = 0;
                operator = "";
                newInput = true;
                return;
            }

            if (command.matches("[0-9]")) {

                if (newInput || display.getText().equals("0")) {
                    display.setText(command);
                    newInput = false;
                } else {
                    display.setText(display.getText() + command);
                }

                return;
            }

            if (command.equals(".")) {

                if (newInput) {
                    display.setText("0.");
                    newInput = false;
                } else if (!display.getText().contains(".")) {
                    display.setText(display.getText() + ".");
                }

                return;
            }

            if (command.equals("DEL")) {

                String text = display.getText();

                if (text.length() > 1) {
                    text = text.substring(0, text.length() - 1);
                    display.setText(text.equals("-") ? "0" : text);
                } else {
                    display.setText("0");
                }

                return;
            }

            if (command.equals("π")) {
                display.setText(String.valueOf(Math.PI));
                newInput = false;
                return;
            }

            if (command.equals("e")) {
                display.setText(String.valueOf(Math.E));
                newInput = false;
                return;
            }

            double number = Double.parseDouble(display.getText());

            switch (command) {

                case "+":
                case "-":
                case "*":
                case "/":
                case "x^y":

                    if (!operator.isEmpty() && !newInput) {
                        number = calculate(firstNumber, number);
                        showResult(number);
                    }

                    firstNumber = number;
                    operator = command;
                    newInput = true;
                    break;

                case "=":

                    if (!operator.isEmpty()) {
                        showResult(calculate(firstNumber, number));
                        operator = "";
                    }

                    newInput = true;
                    break;

                case "sin":
                    showResult(Math.sin(Math.toRadians(number)));
                    break;

                case "cos":
                    showResult(Math.cos(Math.toRadians(number)));
                    break;

                case "tan":

                    if (Math.abs(Math.cos(Math.toRadians(number)))
                            < 1e-12) {
                        throw new ArithmeticException();
                    }

                    showResult(Math.tan(Math.toRadians(number)));
                    break;

                case "log":
                    showResult(Math.log10(number));
                    break;

                case "ln":
                    showResult(Math.log(number));
                    break;

                case "sqrt":
                    showResult(Math.sqrt(number));
                    break;

                case "x²":
                    showResult(number * number);
                    break;

                case "n!":
                    showResult(factorial(number));
                    break;

                case "%":
                    showResult(number / 100);
                    break;

                case "±":
                    showResult(-number);
                    break;

                case "1/x":
                    showResult(1 / number);
                    break;

                case "10^x":
                    showResult(Math.pow(10, number));
                    break;

                case "e^x":
                    showResult(Math.exp(number));
                    break;

                case "ABS":
                    showResult(Math.abs(number));
                    break;
            }

        } catch (Exception exception) {

            display.setText("Error");
            firstNumber = 0;
            operator = "";
            newInput = true;
        }
    }

    private double calculate(double a, double b) {

        switch (operator) {

            case "+":
                return a + b;

            case "-":
                return a - b;

            case "*":
                return a * b;

            case "/":

                if (b == 0) {
                    throw new ArithmeticException();
                }

                return a / b;

            case "x^y":
                return Math.pow(a, b);

            default:
                return b;
        }
    }

    private double factorial(double number) {

        if (number < 0 || number > 170 ||
                number != Math.floor(number)) {
            throw new ArithmeticException();
        }

        double result = 1;

        for (int i = 1; i <= (int) number; i++) {
            result *= i;
        }

        return result;
    }

    private void showResult(double result) {

        if (!Double.isFinite(result)) {
            throw new ArithmeticException();
        }

        if (result == Math.rint(result) &&
                Math.abs(result) < 1e15) {
            display.setText(String.valueOf((long) result));
        } else {
            display.setText(String.valueOf(result));
        }

        newInput = true;
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(ScientificCalculator::new);
    }
}
