package org.poo.commands.workflow;

import org.poo.commands.Command;
import org.poo.moneyHandling.MoneyHandler;
import org.poo.moneyHandling.ReceiveOperator;
import org.poo.people.accounts.Account;

public class AddFunds implements Command {
    private Account account;
    private double amount;
    private MoneyHandler operator = new ReceiveOperator();

    public AddFunds(final Account account, final double amount) {
        this.account = account;
        this.amount = amount;
    }

    @Override
    public final void execute() {
        account.payOrReceive(operator, amount);
    }
}
