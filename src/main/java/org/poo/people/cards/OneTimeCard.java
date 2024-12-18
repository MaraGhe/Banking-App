package org.poo.people.cards;

import org.poo.commands.workflow.createCard;
import org.poo.people.User;
import org.poo.people.accounts.Account;
import org.poo.transactions.CreateCardTransaction;
import org.poo.transactions.Transaction;

public class OneTimeCard extends Card {
    public OneTimeCard(User user, Account owner) {
        super(user, owner);
    }

    @Override
    public void hasBeenUsed(int timestamp) {
        status = "frozen";
        exists = false;
        this.timestamp = timestamp;

        CreateCardTransaction transaction;

        transaction = new CreateCardTransaction (timestamp, "The card has been destroyed",
                owner.getIBAN(), cardNumber, user.getEmail());
        user.addTransaction(transaction);

        OneTimeCard newCard = new OneTimeCard(user, owner);
        owner.getCards().add(newCard);
        owner.getCards().remove(this);

        transaction = new CreateCardTransaction (timestamp, "New card created",
                owner.getIBAN(), newCard.getCardNumber(), user.getEmail());
        user.addTransaction(transaction);
    }
}
