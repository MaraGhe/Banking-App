package org.poo.people.cards;

public class OneTimeCard extends Card {
    @Override
    public void hasBeenUsed() {
        status = "frozen";
    }
}
