package bank.domain;

public class CheckingAccount extends Account {
    private double overdraftLimit;

    public CheckingAccount(String accountNumber, double overdraftLimit) {
        super(accountNumber);
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public void withdraw(double amount) throws Exception {
        if (balance + overdraftLimit >= amount) {
            balance -= amount;
            addTransaction("Withdrew ₹" + String.format("%.2f", amount) + " (including overdraft if used)");
        } else {
            throw new Exception("Insufficient funds including overdraft limit.");
        }
    }

    @Override
    public void addInterest() {
        // No interest for checking accounts
    }
}
