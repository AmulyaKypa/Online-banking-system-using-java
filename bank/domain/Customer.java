package bank.domain;

import java.util.ArrayList;
import java.util.List;

public class Customer {
    private String name;
    private String username;
    private String password;
    private List<Account> accounts;

    public Customer(String name, String username, String password) {
        this.name = name;
        this.username = username;
        this.password = password;
        this.accounts = new ArrayList<>();
    }

    public boolean authenticate(String username, String password) {
        return this.username.equals(username) && this.password.equals(password);
    }

    public void addAccount(Account account) {
        accounts.add(account);
    }

    public List<Account> getAccounts() {
        return accounts;
    }

    public String getName() {
        return name;
    }
    
    public String getUsername() {
        return username;
    }
}
