package org.poo.commands.workflow;

import org.poo.commands.Command;
import org.poo.moneyHandling.MoneyHandler;
import org.poo.moneyHandling.PayOperator;
import org.poo.people.User;
import org.poo.people.accounts.Account;
import org.poo.transactions.SplitPayErrorTransaction;
import org.poo.transactions.SplitPayTransaction;

import java.util.ArrayList;

public class splitPayment implements Command {
    private ArrayList <User> users;
    private ArrayList <Account> accounts;
    private ArrayList <Double> amounts;
    private ArrayList<SplitPayTransaction> transactions;

    public splitPayment(ArrayList <User> users, ArrayList<Account> accounts,
                        ArrayList <Double> amounts, ArrayList<SplitPayTransaction> transactions) {
        this.users = users;
        this.accounts = accounts;
        this.amounts = amounts;
        this.transactions = transactions;
    }

    @Override
    public void execute() {
        boolean fail = false;
        for (int i = accounts.size() - 1; i >= 0 && !fail; i--) {
            Account account = accounts.get(i);
            double amount = amounts.get(i);
            if (account.getBalance() < amount) {
                fail = true;
                for (int j = 0; j < users.size(); j++) {
                    users.get(j).addTransaction(new SplitPayErrorTransaction(transactions.get(j),
                            "Account " + account.getIBAN() + " has insufficient funds for a split payment."));
                }
            }
        }

        if (!fail) {
            MoneyHandler paymentOperator = new PayOperator();
            for (int i = 0; i < accounts.size(); i++) {
                users.get(i).addTransaction(transactions.get(i));
                Account account = accounts.get(i);
                double amount = amounts.get(i);
                account.payOrReceive(paymentOperator, amount);
            }
        }
    }
}
