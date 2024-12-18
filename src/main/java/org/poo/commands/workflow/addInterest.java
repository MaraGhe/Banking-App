package org.poo.commands.workflow;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.commands.Command;
import org.poo.people.User;
import org.poo.people.accounts.Account;
import org.poo.people.accounts.SavingsAccount;
import org.poo.transactions.Transaction;

public class addInterest implements Command {
    private User user;
    private Account account;
    private int timestamp;
    private ArrayNode output;

    public addInterest(User user, Account account, ArrayNode output, int timestamp) {
        this.user = user;
        this.account = account;
        this.timestamp = timestamp;
        this.output = output;
    }

    @Override
    public void execute() {
        if (!account.getAccountType().equals("savings")) {
            ObjectMapper mapper = new ObjectMapper();
            ObjectNode errorNode = mapper.createObjectNode();
            errorNode.put("description", "This is not a savings account")
                    .put("timestamp", timestamp);
            output.addObject().put("command", "addInterest")
                    .putPOJO("output", errorNode)
                    .put("timestamp",timestamp);
        }
        else {
            account.addInterest();
            Transaction transaction = new Transaction(timestamp, "Added interest");
            user.addTransaction(transaction);
        }
    }
}
