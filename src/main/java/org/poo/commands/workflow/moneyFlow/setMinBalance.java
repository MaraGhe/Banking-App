package org.poo.commands.workflow.moneyFlow;

import com.fasterxml.jackson.databind.node.ArrayNode;
import org.poo.commands.Command;
import org.poo.people.User;
import org.poo.people.accounts.Account;

public class setMinBalance implements Command {
    private User user;
    private Account account;
    private double minBalance;
    private ArrayNode output;

    public setMinBalance(User user, Account account, double minBalance, ArrayNode output) {
        this.user = user;
        this.account = account;
        this.minBalance = minBalance;
        this.output = output;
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
        }
        else {
            output.addObject().put("command", "setMinBalance")
                    .put("error", errText);
        }
    }
}
