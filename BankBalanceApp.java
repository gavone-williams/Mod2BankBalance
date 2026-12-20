import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class BankBalanceApp extends JFrame {

    private static class BankAccount {
        private double balance;

        public BankAccount(double initialBalance) {
            this.balance = Math.max(0.0, initialBalance);
        }

        public double getBalance() {
            return balance;
        }

        public void deposit(double amount) {
            if (amount <= 0) {
                throw new IllegalArgumentException("Deposit amount must be greater than 0.");
            }
            balance += amount;
        }

        public void withdraw(double amount) {
            if (amount <= 0) {
                throw new IllegalArgumentException("Withdrawal amount must be greater than 0.");
            }
            if (amount > balance) {
                throw new IllegalArgumentException("Insufficient funds for withdrawal.");
            }
            balance -= amount;
        }
    }

    private final BankAccount account;
    private final JLabel balanceLabel;
    private final JLabel statusLabel;
    private final JTextField amountField;

    public BankBalanceApp(double startingBalance) {
        super("Bank Balance Application");
        this.account = new BankAccount(startingBalance);

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(440, 220);
        setLocationRelativeTo(null);

        // Main panel using JPanel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        // Balance display panel
        JPanel balancePanel = new JPanel(new GridLayout(2, 1, 4, 4));
        balancePanel.setBorder(BorderFactory.createTitledBorder("Account Balance"));
        balanceLabel = new JLabel(formatBalance(), SwingConstants.CENTER);
        statusLabel = new JLabel("Enter an amount and choose an action.", SwingConstants.CENTER);
        balancePanel.add(balanceLabel);
        balancePanel.add(statusLabel);

        // Input panel
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        inputPanel.add(new JLabel("Amount ($):"));
        amountField = new JTextField(12);
        inputPanel.add(amountField);

        // Button panel using JButton and ActionListener
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        JButton showBalanceButton = new JButton("Show Balance");
        JButton depositButton = new JButton("Deposit");
        JButton withdrawButton = new JButton("Withdraw");
        JButton exitButton = new JButton("Exit");

        ActionHandler handler = new ActionHandler();
        showBalanceButton.addActionListener(handler);
        depositButton.addActionListener(handler);
        withdrawButton.addActionListener(handler);
        exitButton.addActionListener(handler);

        showBalanceButton.setActionCommand("SHOW");
        depositButton.setActionCommand("DEPOSIT");
        withdrawButton.setActionCommand("WITHDRAW");
        exitButton.setActionCommand("EXIT");

        buttonPanel.add(showBalanceButton);
        buttonPanel.add(depositButton);
        buttonPanel.add(withdrawButton);
        buttonPanel.add(exitButton);

        mainPanel.add(balancePanel, BorderLayout.NORTH);
        mainPanel.add(inputPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Ensure remaining balance is shown if the user closes via the window 'X'
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitWithBalance();
            }
        });
    }

    private class ActionHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String cmd = e.getActionCommand();
            switch (cmd) {
                case "SHOW":
                    refreshBalanceDisplay("Displayed current balance.");
                    break;
                case "DEPOSIT":
                    handleTransaction(true);
                    break;
                case "WITHDRAW":
                    handleTransaction(false);
                    break;
                case "EXIT":
                    exitWithBalance();
                    break;
                default:
                    break;
            }
        }
    }

    private void handleTransaction(boolean isDeposit) {
        String raw = amountField.getText().trim();
        try {
            double amount = Double.parseDouble(raw);
            if (isDeposit) {
                account.deposit(amount);
                refreshBalanceDisplay(String.format("Deposited $%.2f.", amount));
            } else {
                account.withdraw(amount);
                refreshBalanceDisplay(String.format("Withdrew $%.2f.", amount));
            }
            amountField.setText("");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Please enter a valid numeric amount.",
                "Invalid Input",
                JOptionPane.ERROR_MESSAGE
            );
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Transaction Error",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void refreshBalanceDisplay(String message) {
        balanceLabel.setText(formatBalance());
        statusLabel.setText(message);
    }

    private String formatBalance() {
        return String.format("Current Balance: $%.2f", account.getBalance());
    }

    private void exitWithBalance() {
        JOptionPane.showMessageDialog(
            this,
            "Thank you for banking with us.\nRemaining " + formatBalance(),
            "Final Balance",
            JOptionPane.INFORMATION_MESSAGE
        );
        dispose();
        System.exit(0);
    }

    private static double promptInitialBalance() {
        while (true) {
            String input = JOptionPane.showInputDialog(
                null,
                "Enter starting BankAccount balance ($):",
                "Initial Balance",
                JOptionPane.QUESTION_MESSAGE
            );
            if (input == null) {
                System.exit(0);
            }
            try {
                double value = Double.parseDouble(input.trim());
                if (value < 0) {
                    JOptionPane.showMessageDialog(
                        null,
                        "Starting balance cannot be negative.",
                        "Invalid Balance",
                        JOptionPane.WARNING_MESSAGE
                    );
                    continue;
                }
                return value;
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                    null,
                    "Please enter a valid number.",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            double initialBalance = promptInitialBalance();
            BankBalanceApp app = new BankBalanceApp(initialBalance);
            app.setVisible(true);
        });
    }
}