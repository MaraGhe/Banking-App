package org.poo.commands.workflow;

import org.poo.bankdata.people.User;
import org.poo.bankdata.people.cards.Card;
import org.poo.bankdata.people.cards.OneTimeCard;
import org.poo.commands.Command;
import org.poo.bankdata.people.accounts.Account;
import org.poo.transactions.Transaction;

public class CreateCard implements Command {
    private User user;
    private Account account;
    private Card card;
    private Transaction transaction;

    public CreateCard(final User user, final Account account,
                      final String command, final Transaction transaction) {
        this.user = user;
        this.account = account;
        if (command.equals("createCard")) {
            card = new Card(user, account);
        } else {
            card = new OneTimeCard(user, account);
        }
        this.transaction = transaction;
        transaction.setCardNumber(card.getCardNumber());
    }

    @Override
    public final void execute() {
        account.getCards().add(card);
        user.addTransaction(transaction);
    }
}
