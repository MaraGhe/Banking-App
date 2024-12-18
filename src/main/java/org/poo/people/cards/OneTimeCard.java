package org.poo.people.cards;

import org.poo.people.accounts.Account;

public class OneTimeCard extends Card {
    public OneTimeCard(Account owner) {
        super(owner);
    }

    @Override
    public void hasBeenUsed() {
        status = "frozen";
    }
}
