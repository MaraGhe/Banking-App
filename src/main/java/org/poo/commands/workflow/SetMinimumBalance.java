package org.poo.commands.workflow;

import com.fasterxml.jackson.databind.node.ArrayNode;
import org.poo.commands.Command;
import org.poo.bankdata.people.User;
import org.poo.bankdata.people.accounts.Account;
import org.poo.bankdata.people.cards.Card;

public class SetMinimumBalance implements Command {
    private User user;
    private Account account;
    private double minBalance;
    private ArrayNode output;

    public SetMinimumBalance(final User user, final Account account,
                             final double minBalance, final ArrayNode output) {
        this.user = user;
        this.account = account;
        this.minBalance = minBalance;
        this.output = output;
    }

    @Override
    public final void execute() {
        String errText = "";
        if (user == null) {
            errText = "invalid user";
        } else {
            if (account == null) {
                errText = "invalid account";
            }
        }
        if (errText.isEmpty()) {
            account.setMinBalance(minBalance);
            for (Card card : account.getCards()) {
                card.updateStatus();
            }
        } else {
            output.addObject().put("command", "setMinimumBalance")
                    .put("error", errText);
        }
    }
}
