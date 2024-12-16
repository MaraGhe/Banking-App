package org.poo.commands.workflow.moneyFlow;

import com.fasterxml.jackson.databind.node.ArrayNode;
import org.poo.commands.Command;
import org.poo.moneyHandling.MoneyHandler;
import org.poo.moneyHandling.PayOperator;
import org.poo.people.accounts.Account;
import org.poo.people.cards.Card;
import org.poo.transactions.Transaction;

public class payOnline implements Command {
    private Account account;
    private Card card;
    private double convertedAmount;
    private int timestamp;
    private ArrayNode output;

    public payOnline(Account account, Card card, double convertedAmount, int timestamp, ArrayNode output) {
        this.account = account;
        this.card = card;
        this.convertedAmount = convertedAmount;
        this.timestamp = timestamp;
        this.output = output;
    }

    @Override
    public void execute() {
        Transaction transaction = new Transaction();
        transaction.setTimestamp(timestamp);
        if (card == null) {
            transaction.setDescription("Card not found");
            output.addObject().put("command", "payOnline")
                    .putPOJO("output", transaction.convertJSON())
                    .put("timestamp", timestamp);
        } else {
            if (account.getBalance() < convertedAmount)
                transaction.setDescription("Insufficient balance");
            else if (card.getStatus().equals("frozen"))
                transaction.setDescription("Frozen card");
        }
        if (transaction.getDescription() == null) {
            transaction.setDescription("Online payment");
            MoneyHandler operator = new PayOperator();
            account.payOrReceive(operator, convertedAmount);
            card.hasBeenUsed();
        }

        try {
            account.addTransaction(transaction);
        }
        catch (NullPointerException e) {}
    }
}
