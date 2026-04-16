package org.poo.commands.workflow;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.commands.Command;
import org.poo.bankdata.people.accounts.Account;
import org.poo.bankdata.people.User;
import org.poo.transactions.Transaction;

public class ChangeInterestRate implements Command {
    private User user;
    private Account account;
    private double interestRate;
    private int timestamp;
    private ArrayNode output;

    public ChangeInterestRate(final User user, final Account account, final double interestRate,
                              final ArrayNode output, final int timestamp) {
        this.user = user;
        this.account = account;
        this.interestRate = interestRate;
        this.timestamp = timestamp;
        this.output = output;
    }

    @Override
    public final void execute() {
        if (!account.getAccountType().equals("savings")) {
            ObjectMapper mapper = new ObjectMapper();
            ObjectNode errorNode = mapper.createObjectNode();
            errorNode.put("description", "This is not a savings account")
                    .put("timestamp", timestamp);
            output.addObject().put("command", "changeInterestRate")
                    .putPOJO("output", errorNode)
                    .put("timestamp", timestamp);
        } else {
            account.setInterestRate(interestRate);
            Transaction transaction = new Transaction(timestamp,
                    "Interest rate of the account changed to " + interestRate);
            user.addTransaction(transaction);
        }
    }
}
