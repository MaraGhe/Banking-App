package org.poo.moneyHandling;

import org.poo.people.accounts.Account;

import java.util.List;

public class ReceiveOperator implements MoneyHandler {
    public void operate(Account account, double amount) {
        account.setBalance(account.getBalance() + amount);
    }

    @Override
    public void operate (List<Account> accounts, double amount) {
        for (Account account : accounts) {
            operate(account, amount);
        }
    }
}
