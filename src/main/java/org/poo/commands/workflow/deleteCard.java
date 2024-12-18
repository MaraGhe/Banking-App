package org.poo.commands.workflow;

import org.poo.commands.Command;
import org.poo.people.User;
import org.poo.people.accounts.Account;
import org.poo.people.cards.Card;
import org.poo.transactions.Transaction;

import java.util.ArrayList;

public class deleteCard implements Command {
    private User user;
    private Account account;
    private Card card;
    private Transaction transaction;

    public deleteCard(User user, Account account, Card card, Transaction transaction) {
        this.user = user;
        this.account = account;
        this.card = card;
        this.transaction = transaction;
    }

    @Override
    public void execute() {
        account.getCards().remove(card);
        user.addTransaction(transaction);
    }
}
