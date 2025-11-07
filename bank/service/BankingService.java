package bank.service;

import bank.domain.Account;
import bank.exception.InsufficientFundsException;

public class BankingService {

    public void deposit(Account acc, double amount) {
        acc.deposit(amount);
    }

    public void withdraw(Account acc, double amount) throws InsufficientFundsException {
        try {
            acc.withdraw(amount);
        } catch (Exception e) {
            throw new InsufficientFundsException(e.getMessage());
        }
    }

    public void transfer(Account from, Account to, double amount) throws InsufficientFundsException {
        try {
            from.withdraw(amount);
            to.deposit(amount);
            from.addTransaction("Transferred ₹" + String.format("%.2f", amount) + " to " + to.getAccountNumber());
            to.addTransaction("Received ₹" + String.format("%.2f", amount) + " from " + from.getAccountNumber());
        } catch (Exception e) {
            throw new InsufficientFundsException(e.getMessage());
        }
    }

    public String generateStatement(Account acc) {
        StringBuilder sb = new StringBuilder();
        sb.append("Statement for Account ").append(acc.getAccountNumber()).append("\n");
        for (String tx : acc.getTransactions()) {
            sb.append(tx).append("\n");
        }
        sb.append(String.format("Current balance: ₹%.2f\n", acc.getBalance()));
        return sb.toString();
    }

    public void applyInterest(Account acc) {
        acc.addInterest();
    }
}
