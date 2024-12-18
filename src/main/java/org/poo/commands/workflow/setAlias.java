package org.poo.commands.workflow;

import org.poo.commands.Command;
import org.poo.people.accounts.Account;

public class setAlias implements Command {
    private String alias;
    private Account account;

    public setAlias(Account account, String alias) {
        this.account = account;
        this.alias = alias;
    }

    @Override
    public void execute() {
        account.setAlias(alias);
    }
}
