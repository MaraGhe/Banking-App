package org.poo.commands.workflow;

import org.poo.commands.Command;
import org.poo.visitorPattern.Visitable;
import org.poo.visitorPattern.Visitor;
import org.poo.visitorPattern.PaymentVisitor;
import org.poo.bankdata.people.User;
import org.poo.bankdata.people.accounts.Account;
import org.poo.transactions.SplitPayErrorTransaction;
import org.poo.transactions.SplitPayTransaction;

import java.util.ArrayList;

public class SplitPayment implements Command, Visitable {
    private ArrayList<User> users;
    private ArrayList<Account> accounts;
    private ArrayList<Double> amounts;
    private ArrayList<SplitPayTransaction> transactions;

    public SplitPayment(final ArrayList<User> users,
                        final ArrayList<Account> accounts, final ArrayList<Double> amounts,
                        final ArrayList<SplitPayTransaction> transactions) {
        this.users = users;
        this.accounts = accounts;
        this.amounts = amounts;
        this.transactions = transactions;
    }

    @Override
    public final void execute() {
        boolean fail = false;
        for (int i = accounts.size() - 1; i >= 0 && !fail; i--) {
            Account account = accounts.get(i);
            double amount = amounts.get(i);
            if (account.getBalance() < amount) {
                fail = true;
                for (int j = 0; j < users.size(); j++) {
                    users.get(j).addTransaction(new SplitPayErrorTransaction(transactions.get(j),
                            "Account " + account.getIban()
                                    + " has insufficient funds for a split payment."));
                }
            }
        }

        if (!fail) {
            for (int i = 0; i < accounts.size(); i++) {
                users.get(i).addTransaction(transactions.get(i));
            }
            Visitor paymentVisitor = new PaymentVisitor();
            accept(paymentVisitor);
        }
    }

    @Override
    public final void accept(final Visitor visitor) {
        visitor.visit(this);
    }

    @Override
    public final void accept(final Visitor visitor, final double amount) {
        for (Account account : accounts) {
            visitor.visit(account, amount);
        }
    }

    public final ArrayList<Account> getAccounts() {
        return accounts;
    }

    public final ArrayList<Double> getAmounts() {
        return amounts;
    }

}
