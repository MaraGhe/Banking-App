package org.poo.people.accounts;

import org.poo.people.User;
import org.poo.people.cards.Card;
import org.poo.fileio.CommandInput;
import org.poo.transactions.Transaction;

import java.util.ArrayList;

public class SavingsAccount extends Account {
    private double interestRate;

    public SavingsAccount(String alias, String IBAN, double balance, String currency,
                          String accountType, ArrayList<Card> cards, double interestRate) {
        super(alias, IBAN, balance, currency, accountType, cards);
        this.interestRate = interestRate;
    }

    public SavingsAccount(CommandInput input) {
        super(input);
        interestRate = input.getInterestRate();
    }

    @Override
    public void addInterest() {
        setBalance(getBalance() + (interestRate / 100) * getBalance());
    }

    @Override
    public void setInterestRate(double interestRate) {
        this.interestRate = interestRate;
    }
}
