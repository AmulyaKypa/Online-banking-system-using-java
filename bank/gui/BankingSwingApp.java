package bank.gui;

import bank.domain.*;
import bank.exception.*;
import bank.service.*;

import javax.swing.*;
import java.awt.*;
import java.util.*;

public class BankingSwingApp extends JFrame {

    private Map<String, Customer> customers = new HashMap<>();
    private Customer loggedInCustomer = null;

    private JTextField tfUsername, tfPassword, tfAccountNumber, tfAmount, tfInterestOrOverdraft;
    private JComboBox<String> cbAccountType, cbAccountSelect, cbOperation, cbFromAccount, cbToCustomer, cbToAccount;
    private JTextArea taOutput;
    private JButton btnLogin, btnCreateCustomer, btnLogout, btnExecute;
    private JLabel lblInterestOrOverdraft;

    private BankingService service = new BankingService();

    public BankingSwingApp() {
        setTitle("Banking System with Swing");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 650);
        setLayout(new BorderLayout());

        JPanel loginPanel = new JPanel(new GridLayout(2, 3, 10, 10));
        loginPanel.setBorder(BorderFactory.createTitledBorder("Login / Create Customer"));

        loginPanel.add(new JLabel("Username:"));
        tfUsername = new JTextField();
        loginPanel.add(tfUsername);

        btnLogin = new JButton("Login");
        btnLogin.addActionListener(e -> loginAction());
        loginPanel.add(btnLogin);

        loginPanel.add(new JLabel("Password:"));
        tfPassword = new JTextField();
        loginPanel.add(tfPassword);

        btnCreateCustomer = new JButton("Create Customer");
        btnCreateCustomer.addActionListener(e -> createCustomerAction());
        loginPanel.add(btnCreateCustomer);

        add(loginPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridLayout(9, 2, 8, 8));
        centerPanel.setBorder(BorderFactory.createTitledBorder("Banking Operations"));

        centerPanel.add(new JLabel("Account Number:"));
        tfAccountNumber = new JTextField();
        tfAccountNumber.setEnabled(false);
        centerPanel.add(tfAccountNumber);

        centerPanel.add(new JLabel("Account Type:"));
        cbAccountType = new JComboBox<>(new String[]{"Savings", "Checking"});
        cbAccountType.setEnabled(false);
        cbAccountType.addActionListener(e -> updateInterestOrOverdraftLabel());
        centerPanel.add(cbAccountType);

        lblInterestOrOverdraft = new JLabel("Interest Rate (Savings) / Overdraft Limit (Checking):");
        centerPanel.add(lblInterestOrOverdraft);
        tfInterestOrOverdraft = new JTextField();
        tfInterestOrOverdraft.setEnabled(false);
        centerPanel.add(tfInterestOrOverdraft);

        centerPanel.add(new JLabel("Select Account:"));
        cbAccountSelect = new JComboBox<>();
        cbAccountSelect.setEnabled(false);
        centerPanel.add(cbAccountSelect);

        centerPanel.add(new JLabel("Operation:"));
        cbOperation = new JComboBox<>(new String[]{"Create Account", "Deposit", "Withdraw", "Transfer", "Statement"});
        cbOperation.setEnabled(false);
        cbOperation.addActionListener(e -> toggleTransferFields());
        centerPanel.add(cbOperation);

        centerPanel.add(new JLabel("Amount:"));
        tfAmount = new JTextField();
        tfAmount.setEnabled(false);
        centerPanel.add(tfAmount);

        centerPanel.add(new JLabel("From Account (for Transfer):"));
        cbFromAccount = new JComboBox<>();
        cbFromAccount.setEnabled(false);
        centerPanel.add(cbFromAccount);

        // New destination user combo box for transfer
        centerPanel.add(new JLabel("To Customer (for Transfer):"));
        cbToCustomer = new JComboBox<>();
        cbToCustomer.setEnabled(false);
        cbToCustomer.addActionListener(e -> updateToAccountChoices());
        centerPanel.add(cbToCustomer);

        centerPanel.add(new JLabel("To Account (for Transfer):"));
        cbToAccount = new JComboBox<>();
        cbToAccount.setEnabled(false);
        centerPanel.add(cbToAccount);

        add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        JPanel buttonPanel = new JPanel();

        btnExecute = new JButton("Execute");
        btnExecute.setEnabled(false);
        btnExecute.addActionListener(e -> executeOperation());
        buttonPanel.add(btnExecute);

        btnLogout = new JButton("Logout");
        btnLogout.setEnabled(false);
        btnLogout.addActionListener(e -> logoutAction());
        buttonPanel.add(btnLogout);

        bottomPanel.add(buttonPanel, BorderLayout.NORTH);

        taOutput = new JTextArea(10, 70);
        taOutput.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(taOutput);
        bottomPanel.add(scrollPane, BorderLayout.CENTER);

        add(bottomPanel, BorderLayout.SOUTH);

        setLocationRelativeTo(null);
        setVisible(true);

        updateUIState(false);
    }

    private void updateInterestOrOverdraftLabel() {
        if ("Savings".equals(cbAccountType.getSelectedItem())) {
            lblInterestOrOverdraft.setText("Interest Rate (e.g., 0.01 for 1%)");
        } else {
            lblInterestOrOverdraft.setText("Overdraft Limit (e.g., 500.0)");
        }
    }

    // Populates account combo boxes and user combo box for transfers
    private void updateAccountChoices() {
        cbAccountSelect.removeAllItems();
        cbFromAccount.removeAllItems();
        cbToCustomer.removeAllItems();
        if (loggedInCustomer != null) {
            for (Account acc : loggedInCustomer.getAccounts()) {
                cbAccountSelect.addItem(acc.getAccountNumber());
                cbFromAccount.addItem(acc.getAccountNumber());
            }
            for (String username : customers.keySet()) {
                if (!username.equals(loggedInCustomer.getUsername())) {
                    cbToCustomer.addItem(username);
                }
            }
        }
        updateToAccountChoices();
    }

    // Populates the destination account combo box based on selected user
    private void updateToAccountChoices() {
        cbToAccount.removeAllItems();
        String destUsername = (String) cbToCustomer.getSelectedItem();
        if (destUsername != null && customers.containsKey(destUsername)) {
            Customer destCustomer = customers.get(destUsername);
            for (Account acc : destCustomer.getAccounts()) {
                cbToAccount.addItem(acc.getAccountNumber());
            }
        }
    }

    private void updateUIState(boolean loggedIn) {
        tfUsername.setEnabled(!loggedIn);
        tfPassword.setEnabled(!loggedIn);
        btnLogin.setEnabled(!loggedIn);
        btnCreateCustomer.setEnabled(!loggedIn);

        tfAccountNumber.setEnabled(false);
        cbAccountType.setEnabled(false);
        tfInterestOrOverdraft.setEnabled(false);
        cbAccountSelect.setEnabled(false);
        cbOperation.setEnabled(false);
        tfAmount.setEnabled(false);
        cbFromAccount.setEnabled(false);
        cbToCustomer.setEnabled(false);
        cbToAccount.setEnabled(false);
        btnExecute.setEnabled(false);
        btnLogout.setEnabled(loggedIn);

        if (loggedIn) {
            cbOperation.setEnabled(true);
            updateAccountChoices();
            toggleTransferFields();
            printToOutput("Welcome " + loggedInCustomer.getName() + "!");
        } else {
            loggedInCustomer = null;
            cbAccountSelect.removeAllItems();
            cbFromAccount.removeAllItems();
            cbToCustomer.removeAllItems();
            cbToAccount.removeAllItems();
            printToOutput("Logged out.");
        }
    }

    private void loginAction() {
        String username = tfUsername.getText().trim();
        String password = tfPassword.getText().trim();

        Customer cust = customers.get(username);
        if (cust != null && cust.authenticate(username, password)) {
            loggedInCustomer = cust;
            updateUIState(true);
        } else {
            printToOutput("Login failed: Invalid credentials.");
        }
    }

    private void createCustomerAction() {
        String username = tfUsername.getText().trim();
        String password = tfPassword.getText().trim();
        if (username.isEmpty() || password.isEmpty()) {
            printToOutput("Username and password cannot be empty.");
            return;
        }
        if (customers.containsKey(username)) {
            printToOutput("Username already exists.");
            return;
        }
        Customer newCust = new Customer(username, username, password);
        customers.put(username, newCust);
        printToOutput("Customer created: " + username);
    }

    private void logoutAction() {
        updateUIState(false);
    }

    private void toggleTransferFields() {
        String op = (String) cbOperation.getSelectedItem();
        boolean isTransfer = "Transfer".equals(op);
        tfAmount.setEnabled(!op.equals("Create Account") && !op.equals("Statement"));
        cbFromAccount.setEnabled(isTransfer);
        cbToCustomer.setEnabled(isTransfer);      // Enabled for transfer
        cbToAccount.setEnabled(isTransfer);       // Enabled for transfer
        tfAccountNumber.setEnabled(op.equals("Create Account"));
        cbAccountType.setEnabled(op.equals("Create Account"));
        tfInterestOrOverdraft.setEnabled(op.equals("Create Account"));
        cbAccountSelect.setEnabled(!op.equals("Create Account"));
        btnExecute.setEnabled(loggedInCustomer != null);
    }

    private void executeOperation() {
        String operation = (String) cbOperation.getSelectedItem();

        try {
            switch (operation) {
                case "Create Account":
                    createAccount();
                    break;
                case "Deposit":
                    deposit();
                    break;
                case "Withdraw":
                    withdraw();
                    break;
                case "Transfer":
                    transfer();
                    break;
                case "Statement":
                    printStatement();
                    break;
                default:
                    printToOutput("Unknown operation.");
            }
        } catch (Exception e) {
            printToOutput("Error: " + e.getMessage());
        }
    }

    private void createAccount() throws Exception {
        String accNum = tfAccountNumber.getText().trim();
        if (accNum.isEmpty()) {
            throw new Exception("Account number cannot be empty.");
        }
        for (Account acc : loggedInCustomer.getAccounts()) {
            if (acc.getAccountNumber().equals(accNum)) {
                throw new Exception("Account number already exists.");
            }
        }
        String accType = (String) cbAccountType.getSelectedItem();
        double val = Double.parseDouble(tfInterestOrOverdraft.getText().trim());

        Account acc;
        if ("Savings".equals(accType)) {
            acc = new SavingsAccount(accNum, val);
        } else {
            acc = new CheckingAccount(accNum, val);
        }
        loggedInCustomer.addAccount(acc);
        updateAccountChoices(); // <--- Refresh choices
        printToOutput("Created " + accType + " account " + accNum + " with "
                + (accType.equals("Savings") ? "interest rate " : "overdraft limit ") + val);
    }

    private Account findAccountByNumber(Customer cust, String accNum) throws Exception {
        for (Account acc : cust.getAccounts()) {
            if (acc.getAccountNumber().equals(accNum)) {
                return acc;
            }
        }
        throw new Exception("Account not found: " + accNum);
    }

    private void deposit() throws Exception {
        String selectedAccNum = (String) cbAccountSelect.getSelectedItem();
        Account acc = findAccountByNumber(loggedInCustomer, selectedAccNum);
        double amount = Double.parseDouble(tfAmount.getText().trim());
        if (amount <= 0) throw new Exception("Deposit amount must be positive.");
        service.deposit(acc, amount);
        updateAccountChoices();
        printToOutput("Deposited ₹" + String.format("%.2f", amount) + " into account " + acc.getAccountNumber());
    }

    private void withdraw() throws Exception {
        String selectedAccNum = (String) cbAccountSelect.getSelectedItem();
        Account acc = findAccountByNumber(loggedInCustomer, selectedAccNum);
        double amount = Double.parseDouble(tfAmount.getText().trim());
        if (amount <= 0) throw new Exception("Withdrawal amount must be positive.");
        service.withdraw(acc, amount);
        updateAccountChoices();
        printToOutput("Withdrew ₹" + String.format("%.2f", amount) + " from account " + acc.getAccountNumber());
    }

    // Allows transfer between different users' accounts
    private void transfer() throws Exception {
        String fromAccNum = (String) cbFromAccount.getSelectedItem();
        String toUsername = (String) cbToCustomer.getSelectedItem();
        String toAccNum = (String) cbToAccount.getSelectedItem();
        if (fromAccNum == null || toUsername == null || toAccNum == null) {
            throw new Exception("Source account, destination user, and destination account must be selected.");
        }
        Account fromAcc = findAccountByNumber(loggedInCustomer, fromAccNum);
        Customer destCustomer = customers.get(toUsername);
        Account toAcc = findAccountByNumber(destCustomer, toAccNum);
        double amount = Double.parseDouble(tfAmount.getText().trim());
        if (fromAcc == toAcc && loggedInCustomer == destCustomer) throw new Exception("Cannot transfer to the same account.");
        if (amount <= 0) throw new Exception("Transfer amount must be positive.");
        service.transfer(fromAcc, toAcc, amount);
        updateAccountChoices();
        printToOutput("Transferred ₹" + String.format("%.2f", amount)
                + " from account " + fromAcc.getAccountNumber()
                + " (user: " + loggedInCustomer.getUsername() + ")"
                + " to account " + toAcc.getAccountNumber()
                + " (user: " + toUsername + ")");
    }

    private void printStatement() throws Exception {
        String selectedAccNum = (String) cbAccountSelect.getSelectedItem();
        Account acc = findAccountByNumber(loggedInCustomer, selectedAccNum);
        String statement = service.generateStatement(acc);
        printToOutput(statement);
    }

    private void printToOutput(String msg) {
        taOutput.append(msg + "\n");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BankingSwingApp());
    }
}
