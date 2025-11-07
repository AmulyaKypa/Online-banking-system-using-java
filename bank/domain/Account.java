package bank.domain;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public abstract class Account {
    protected String accountNumber;
    protected double balance;
    protected List<String> transactions;

    public Account(String accountNumber) {
        this.accountNumber = accountNumber;
        this.balance = 0;
        this.transactions = new ArrayList<>();
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public double getBalance() {
        return balance;
    }

    public List<String> getTransactions() {
        return transactions;
    }

    public void deposit(double amount) {
        balance += amount;
        transactions.add(new Date() + ": Deposited ₹" + amount);
    }

    public void withdraw(double amount) throws Exception {
        if (balance >= amount) {
            balance -= amount;
            transactions.add(new Date() + ": Withdrew ₹" + amount);
        } else {
            throw new Exception("Insufficient funds.");
        }
    }

    public void addTransaction(String transaction) {
        transactions.add(new Date() + ": " + transaction);
    }

    public abstract void addInterest();
}
