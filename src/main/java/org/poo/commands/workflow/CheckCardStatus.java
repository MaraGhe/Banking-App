package org.poo.commands.workflow;

import com.fasterxml.jackson.databind.node.ArrayNode;
import org.poo.commands.Command;
import org.poo.bankdata.people.User;
import org.poo.bankdata.people.cards.Card;
import org.poo.transactions.Transaction;

public class CheckCardStatus implements Command {
    private User user;
    private Card card;
    private ArrayNode output;
    private Transaction transaction;

    public CheckCardStatus(final User user, final Card card,
                           final ArrayNode output, final Transaction transaction) {
        this.user = user;
        this.card = card;
        this.output = output;
        this.transaction = transaction;
    }

    @Override
    public final void execute() {
        if (card == null || !card.isExists()) {
            transaction.setDescription("Card not found");
            output.addObject().put("command", "checkCardStatus")
                    .putPOJO("output", transaction.convertJSON())
                    .put("timestamp", transaction.getTimestamp());
        } else {
            String error = "";
            card.updateStatus();
            if (card.getStatus().equals("frozen")) {
                error = "The card is frozen";
            }
            if (card.getStatus().equals("warning")) {
                error = "You have reached the minimum amount of funds, the card will be frozen";
                transaction.setDescription(error);
                user.addTransaction(transaction);
            }
        }
    }
}
