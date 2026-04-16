package org.poo.commands.workflow;

import org.poo.commands.Command;
import org.poo.visitorPattern.Visitor;
import org.poo.visitorPattern.ReceiveVisitor;
import org.poo.bankdata.people.accounts.Account;

public class AddFunds implements Command {
    private Account account;
    private double amount;
    private Visitor operator = new ReceiveVisitor();

    public AddFunds(final Account account, final double amount) {
        this.account = account;
        this.amount = amount;
    }

    @Override
    public final void execute() {
        account.accept(operator, amount);
    }
}
