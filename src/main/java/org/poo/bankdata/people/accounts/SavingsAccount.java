package org.poo.bankdata.people.accounts;

import org.poo.bankdata.people.cards.Card;
import org.poo.fileio.CommandInput;

import java.util.ArrayList;

public class SavingsAccount extends Account {
    private double interestRate;

    public SavingsAccount(final String alias, final String iban, final double balance,
                          final String currency, final String accountType,
                          final ArrayList<Card> cards, final double interestRate) {
        super(alias, iban, balance, currency, accountType, cards);
        this.interestRate = interestRate;
    }

    public SavingsAccount(final CommandInput input) {
        super(input);
        interestRate = input.getInterestRate();
    }

    @Override
    public final void addInterest() {
        setBalance(getBalance() + (interestRate / 100) * getBalance());
    }

    @Override
    public final void setInterestRate(final double interestRate) {
        this.interestRate = interestRate;
    }
}
