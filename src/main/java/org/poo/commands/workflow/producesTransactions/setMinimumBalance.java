package org.poo.commands.workflow.producesTransactions;

import com.fasterxml.jackson.databind.node.ArrayNode;
import org.poo.commands.Command;
import org.poo.people.User;
import org.poo.people.accounts.Account;
import org.poo.people.cards.Card;
import org.poo.transactions.Transaction;

public class setMinimumBalance implements Command {
    private User user;
    private Account account;
    private double minBalance;
    private ArrayNode output;
    private Transaction transaction;

    public setMinimumBalance(User user, Account account, double minBalance, ArrayNode output, Transaction transaction) {
        this.user = user;
        this.account = account;
        this.minBalance = minBalance;
        this.output = output;
        this.transaction = transaction;
    }

    @Override
    public void execute() {
        String errText = "";
        if (user == null)
            errText = "invalid user";
        else
            if (account == null) {
                errText = "invalid account";
            }
        if (errText.isEmpty()) {
            account.setMinBalance(minBalance);
            for (Card card : account.getCards()) {
                card.updateStatus();
            }
        }
        else {
            output.addObject().put("command", "setMinimumBalance")
                    .put("error", errText);
        }
    }
}
