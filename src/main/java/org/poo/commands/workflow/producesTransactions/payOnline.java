package org.poo.commands.workflow.producesTransactions;

import com.fasterxml.jackson.databind.node.ArrayNode;
import org.poo.commands.Command;
import org.poo.moneyHandling.MoneyHandler;
import org.poo.moneyHandling.PayOperator;
import org.poo.people.User;
import org.poo.people.accounts.Account;
import org.poo.people.cards.Card;
import org.poo.transactions.Transaction;

import java.util.ArrayList;

public class payOnline implements Command {
    private User user;
    private Account account;
    private Card card;
    private double convertedAmount;
    private ArrayNode output;
    private Transaction transaction;
    private ArrayList<Card> deletedCards;

    public payOnline(User user, Account account, Card card, double convertedAmount,
                     Transaction transaction, ArrayList <Card> deletedCards, ArrayNode output) {
        this.user = user;
        this.account = account;
        this.card = card;
        this.convertedAmount = convertedAmount;
        this.transaction = transaction;
        this.deletedCards = deletedCards;
        this.output = output;
    }

    @Override
    public void execute() {
        if (card == null) {
            transaction.setDescription("Card not found");
            if (deletedCards.contains(card))
                transaction.setDescription("Card was previously deleted");
            output.addObject().put("command", "payOnline")
                    .putPOJO("output", transaction.simpleConvertJSON())
                    .put("timestamp", transaction.getTimestamp());
        } else {
            if (account.getBalance() < convertedAmount)
                transaction.setDescription("Insufficient funds");
            if (card.getStatus().equals("frozen"))
                transaction.setDescription("The card is frozen");

            if (transaction.getDescription().equals("Card payment")) {
                if (card.getOwner().getBalance() - convertedAmount <= card.getOwner().getMinBalance()) {
                    card.setStatus("frozen");
                    user.addTransaction(new Transaction(transaction.getTimestamp(), "The card is frozen"));
                }
                else {
                    user.addTransaction(transaction);
                    MoneyHandler operator = new PayOperator();
                    account.payOrReceive(operator, convertedAmount);
                    card.hasBeenUsed();
                }
            }
            else
                user.addTransaction(new Transaction(transaction.getTimestamp(), transaction.getDescription()));
        }
    }
}
