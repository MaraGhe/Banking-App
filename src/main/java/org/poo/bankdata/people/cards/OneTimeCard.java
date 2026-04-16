package org.poo.bankdata.people.cards;

import org.poo.bankdata.people.User;
import org.poo.bankdata.people.accounts.Account;
import org.poo.transactions.CreateCardTransaction;

public class OneTimeCard extends Card {
    public OneTimeCard(final User user, final Account owner) {
        super(user, owner);
    }

    @Override
    public final void hasBeenUsed(final int timestamp) {
        status = "frozen";
        exists = false;
        this.timestamp = timestamp;

        CreateCardTransaction transaction;

        transaction = new CreateCardTransaction(timestamp, "The card has been destroyed",
                owner.getIban(), cardNumber, user.getEmail());
        user.addTransaction(transaction);

        OneTimeCard newCard = new OneTimeCard(user, owner);
        owner.getCards().add(newCard);
        owner.getCards().remove(this);

        transaction = new CreateCardTransaction(timestamp, "New card created",
                owner.getIban(), newCard.getCardNumber(), user.getEmail());
        user.addTransaction(transaction);
    }
}
