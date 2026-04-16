package org.poo.commands.workflow;

import org.poo.commands.Command;
import org.poo.fileio.CommandInput;
import org.poo.bankdata.people.User;
import org.poo.bankdata.people.accounts.Account;
import org.poo.bankdata.people.accounts.SavingsAccount;
import org.poo.transactions.Transaction;

public class AddAccount implements Command {
    private User user;
    private Account account;
    private Transaction transaction;

    public AddAccount(final User user, final CommandInput accountInput,
                      final Transaction transaction) {
        this.user = user;
        if (accountInput.getAccountType().equals("classic")) {
            account = new Account(accountInput);
        }
        if (accountInput.getAccountType().equals("savings")) {
            account = new SavingsAccount(accountInput);
        }
        this.transaction = transaction;
    }

    @Override
    public final void execute() {
        user.getAccounts().add(account);
        user.addTransaction(transaction);
    }
}
