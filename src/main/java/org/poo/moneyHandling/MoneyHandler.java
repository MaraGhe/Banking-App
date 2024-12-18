package org.poo.moneyHandling;

import org.poo.people.accounts.Account;

import java.util.ArrayList;

public interface MoneyHandler {
    /**
     * Executes the operation on an account, using an amount of money
     * @param account to operate on
     * @param amount used in the operation
     */
    void operate(Account account, double amount);

    /**
     * Executes the operation on a list of accounts, using an amount of money
     * @param accounts list to operate on
     * @param amount used in the operation
     */
    void operate(ArrayList<Account> accounts, ArrayList<Double> amount);
}
