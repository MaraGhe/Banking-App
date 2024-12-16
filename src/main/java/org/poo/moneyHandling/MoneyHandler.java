package org.poo.moneyHandling;

import org.poo.people.accounts.Account;
import org.poo.transactions.Transaction;

import java.util.List;

public interface MoneyHandler {
    public void operate(Account account, double amount);
    public void operate(List<Account> accounts, double amount);
}
