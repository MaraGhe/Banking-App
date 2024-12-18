package org.poo.commands.workflow.producesTransactions;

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
    private ArrayList <Card> deletedCards;

    public deleteCard(User user, Account account, Card card, Transaction transaction, ArrayList<Card> deletedCards) {
        this.user = user;
        this.account = account;
        this.card = card;
        this.transaction = transaction;
        this.deletedCards = deletedCards;
    }

    @Override
    public void execute() {
        deletedCards.add(card);
        account.getCards().remove(card);
        user.addTransaction(transaction);
    }
}
