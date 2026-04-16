package org.poo.commands.workflow;

import org.poo.commands.Command;
import org.poo.bankdata.people.accounts.Account;

public class SetAlias implements Command {
    private String alias;
    private Account account;

    public SetAlias(final Account account, final String alias) {
        this.account = account;
        this.alias = alias;
    }

    @Override
    public final void execute() {
        account.setAlias(alias);
    }
}
