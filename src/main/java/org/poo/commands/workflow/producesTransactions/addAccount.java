package org.poo.commands.workflow.producesTransactions;

import org.poo.commands.Command;
import org.poo.fileio.CommandInput;
import org.poo.people.User;
import org.poo.people.accounts.Account;
import org.poo.people.accounts.SavingsAccount;
import org.poo.transactions.Transaction;

public class addAccount implements Command {
    private User user;
    private Account account;
    private Transaction transaction;

    public addAccount(User user, CommandInput accountInput, Transaction transaction) {
        this.user = user;
        if (accountInput.getAccountType().equals("classic"))
            account = new Account(accountInput);
        if (accountInput.getAccountType().equals("savings"))
            account = new SavingsAccount(accountInput);
        this.transaction = transaction;
    }

    @Override
    public void execute() {
        user.getAccounts().add(account);
        user.addTransaction(transaction);
    }
}
