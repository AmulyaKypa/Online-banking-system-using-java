package bank.domain;

public class SavingsAccount extends Account {
    private double interestRate;

    public SavingsAccount(String accountNumber, double interestRate) {
        super(accountNumber);
        this.interestRate = interestRate;
    }

    @Override
    public void addInterest() {
        double interest = balance * interestRate;
        balance += interest;
        addTransaction("Interest added: ₹" + String.format("%.2f", interest));
    }
}
