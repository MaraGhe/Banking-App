package org.poo.moneyHandling;

import org.poo.people.accounts.Account;

import java.util.ArrayList;

public class ReceiveOperator implements MoneyHandler {
    @Override
    public final void operate(final Account account, final double amount) {
        account.setBalance(account.getBalance() + amount);
    }

    @Override
    public final void operate(final ArrayList<Account> accounts, final ArrayList<Double> amount) {
        for (int i = 0; i < accounts.size(); i++) {
            accounts.get(i).setBalance(accounts.get(i).getBalance() - amount.get(i));
        }
    }
}
