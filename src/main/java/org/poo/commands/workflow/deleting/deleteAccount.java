package org.poo.commands.workflow.deleting;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.commands.Command;
import org.poo.people.User;
import org.poo.people.accounts.Account;

public class deleteAccount implements Command {
    private User user;
    private Account account;
    private ArrayNode output;
    private int timestamp;

    public deleteAccount(User user, Account account, ArrayNode output, int timestamp) {
        this.user = user;
        this.account = account;
        this.output = output;
        this.timestamp = timestamp;
    }

    @Override
    public void execute() {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode node = mapper.createObjectNode();
        if (account.getBalance() == 0) {
            account.getCards().clear();
            account.getTransactions().clear();
            user.getAccounts().remove(account);
            node.put("success", "Account deleted")
                    .put("timestamp", timestamp);
        }
        else {
            node.put("error", "Account not deleted")
                    .put("timestamp", timestamp);
        }
        output.addObject().put("command", "deleteAccount")
                .putPOJO("output", node)
                .put("timestamp", timestamp);
    }
}
