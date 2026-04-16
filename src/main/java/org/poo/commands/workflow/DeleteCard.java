package org.poo.commands.workflow;

import org.poo.commands.Command;
import org.poo.bankdata.people.User;
import org.poo.bankdata.people.accounts.Account;
import org.poo.bankdata.people.cards.Card;
import org.poo.transactions.Transaction;

public class DeleteCard implements Command {
    private User user;
    private Account account;
    private Card card;
    private Transaction transaction;

    public DeleteCard(final User user, final Account account,
                      final Card card, final Transaction transaction) {
        this.user = user;
        this.account = account;
        this.card = card;
        this.transaction = transaction;
    }

    @Override
    public final void execute() {
        account.getCards().remove(card);
        user.addTransaction(transaction);
    }
}
