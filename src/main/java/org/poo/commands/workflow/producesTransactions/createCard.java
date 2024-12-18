package org.poo.commands.workflow.producesTransactions;

import org.poo.people.User;
import org.poo.people.cards.Card;
import org.poo.people.cards.OneTimeCard;
import org.poo.commands.Command;
import org.poo.people.accounts.Account;
import org.poo.transactions.Transaction;

public class createCard implements Command {
    private User user;
    private Account account;
    private Card card;
    private Transaction transaction;

    public createCard(User user, Account account, String command, Transaction transaction) {
        this.user = user;
        this.account = account;
        if (command.equals("createCard"))
            card = new Card(account);
        else
            card = new OneTimeCard(account);
        this.transaction = transaction;
        transaction.setCardNumber(card.getCardNumber());
    }

    @Override
    public void execute() {
        account.getCards().add(card);
        user.addTransaction(transaction);
    }
}
