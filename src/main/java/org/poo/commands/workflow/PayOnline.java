package org.poo.commands.workflow;

import com.fasterxml.jackson.databind.node.ArrayNode;
import org.poo.commands.Command;
import org.poo.visitorPattern.Visitor;
import org.poo.visitorPattern.PaymentVisitor;
import org.poo.bankdata.people.User;
import org.poo.bankdata.people.accounts.Account;
import org.poo.bankdata.people.cards.Card;
import org.poo.transactions.OnlinePaymentTransaction;
import org.poo.transactions.Transaction;

public class PayOnline implements Command {
    private User user;
    private Account account;
    private Card card;
    private double amount;
    private ArrayNode output;
    private Transaction transaction;

    public PayOnline(final User user, final Account account, final Card card, final double amount,
                     final Transaction transaction, final ArrayNode output) {
        this.user = user;
        this.account = account;
        this.card = card;
        this.amount = amount;
        this.transaction = transaction;
        this.output = output;
    }

    @Override
    public final void execute() {
        if (card == null || !card.isExists()) {
            transaction = new Transaction(transaction.getTimestamp(), "Card not found");
            output.addObject().put("command", "payOnline")
                    .putPOJO("output", transaction.convertJSON())
                    .put("timestamp", transaction.getTimestamp());
        } else {
            if (account.getBalance() < amount) {
                transaction.setDescription("Insufficient funds");
            }
            if (card.getStatus().equals("frozen")) {
                transaction.setDescription("The card is frozen");
            }

            if (transaction.getDescription().equals("Card payment")) {
                if (card.getOwner().getBalance() - amount <= card.getOwner().getMinBalance()) {
                    card.setStatus("frozen");
                    user.addTransaction(new Transaction(transaction.getTimestamp(),
                            "The card is frozen"));
                } else {
                    user.addTransaction(transaction);
                    account.addPayment(((OnlinePaymentTransaction) transaction));
                    Visitor operator = new PaymentVisitor();
                    account.accept(operator, amount);
                    card.hasBeenUsed(transaction.getTimestamp());
                }
            } else {
                user.addTransaction(new Transaction(transaction.getTimestamp(),
                        transaction.getDescription()));
            }
        }
    }
}
