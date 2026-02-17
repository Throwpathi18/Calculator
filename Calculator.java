

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.swing.*;

public class Calculator implements ActionListener {

    JFrame jf;
    JTextField displayField;
    JTextArea historyArea;
    JScrollPane historyScroll;
    JButton historyButton;

    ArrayList<String> history = new ArrayList<>();

    Calculator() {

        jf = new JFrame("Advanced Calculator - BODMAS");
        jf.setSize(520, 650);
        jf.setLayout(null);
        jf.getContentPane().setBackground(new Color(30, 30, 30));
        jf.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Display Field
        displayField = new JTextField();
        displayField.setBounds(30, 40, 350, 60);
        displayField.setFont(new Font("Arial", Font.BOLD, 24));
        displayField.setHorizontalAlignment(SwingConstants.RIGHT);
        displayField.setBackground(Color.BLACK);
        displayField.setForeground(Color.GREEN);
        jf.add(displayField);

        // History Button
        historyButton = new JButton("📜");
        historyButton.setBounds(400, 40, 60, 60);
        historyButton.addActionListener(this);
        jf.add(historyButton);

        // History Area
        historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setBackground(Color.BLACK);
        historyArea.setForeground(Color.WHITE);

        historyScroll = new JScrollPane(historyArea);
        historyScroll.setBounds(30, 500, 430, 100);
        historyScroll.setVisible(false);
        jf.add(historyScroll);

        // Buttons
        String[] buttons = {
                "7","8","9","/",
                "4","5","6","*",
                "1","2","3","-",
                "0",".","=","+",
                "(",")","C","x"
        };

        int x = 30, y = 130;
        int count = 0;

        for (String text : buttons) {

            JButton btn = new JButton(text);
            btn.setBounds(x, y, 80, 50);
            btn.setBackground(new Color(60,60,60));
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("Arial", Font.BOLD, 16));
            btn.addActionListener(this);
            jf.add(btn);

            x += 90;
            count++;

            if (count % 4 == 0) {
                x = 30;
                y += 60;
            }
        }

        jf.setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {

        String command = e.getActionCommand();

        if (command.matches("[0-9+\\-*/().]")) {
            displayField.setText(displayField.getText() + command);
        }

        else if (command.equals("=")) {
            try {
                String expression = displayField.getText();
                double result = evaluate(expression);

                history.add(expression + " = " + result);
                historyArea.append(expression + " = " + result + "\n");

                displayField.setText(String.valueOf(result));

            } catch (Exception ex) {
                displayField.setText("Error");
            }
        }

        else if (command.equals("C")) {
            displayField.setText("");
        }

        else if (command.equals("📜")) {
            historyScroll.setVisible(!historyScroll.isVisible());
        }
        else if (command.equals("x")) {

             String currentText = displayField.getText();

            if (currentText.length() > 0) {
                  displayField.setText(
                  currentText.substring(0, currentText.length() - 1)
                  );
            }
        }
    }

    // ------------------ BODMAS EVALUATION ------------------

    private double evaluate(String expression) {

        expression = expression.replaceAll(" ", "");

        Stack<Double> numbers = new Stack<>();
        Stack<Character> operators = new Stack<>();

        for (int i = 0; i < expression.length(); i++) {

            char ch = expression.charAt(i);

            if (Character.isDigit(ch) || ch == '.') {

                StringBuilder sb = new StringBuilder();

                while (i < expression.length() &&
                        (Character.isDigit(expression.charAt(i)) ||
                         expression.charAt(i) == '.')) {

                    sb.append(expression.charAt(i++));
                }

                numbers.push(Double.parseDouble(sb.toString()));
                i--;
            }

            else if (ch == '(') {
                operators.push(ch);
            }

            else if (ch == ')') {
                while (operators.peek() != '(') {
                    numbers.push(applyOperation(
                            operators.pop(),
                            numbers.pop(),
                            numbers.pop()));
                }
                operators.pop();
            }

            else if (ch == '+' || ch == '-' || ch == '*' || ch == '/') {

                while (!operators.empty() &&
                        precedence(ch) <= precedence(operators.peek())) {

                    numbers.push(applyOperation(
                            operators.pop(),
                            numbers.pop(),
                            numbers.pop()));
                }

                operators.push(ch);
            }
        }

        while (!operators.empty()) {
            numbers.push(applyOperation(
                    operators.pop(),
                    numbers.pop(),
                    numbers.pop()));
        }

        return numbers.pop();
    }

    private int precedence(char op) {
        if (op == '+' || op == '-') return 1;
        if (op == '*' || op == '/') return 2;
        return 0;
    }

    private double applyOperation(char op, double b, double a) {

        switch (op) {
            case '+': return a + b;
            case '-': return a - b;
            case '*': return a * b;
            case '/': return a / b;
        }
        return 0;
    }

    public static void main(String[] args) {
        new Calculator();
    }
}