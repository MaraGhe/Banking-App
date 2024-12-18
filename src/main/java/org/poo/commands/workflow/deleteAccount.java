package org.poo.commands.workflow;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.commands.Command;
import org.poo.people.User;
import org.poo.people.accounts.Account;
import org.poo.people.cards.Card;
import org.poo.transactions.Transaction;

import java.util.ArrayList;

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
            user.getAccounts().remove(account);
            node.put("success", "Account deleted")
                    .put("timestamp", timestamp);
        }
        else {
            Transaction transaction = new Transaction(timestamp,
                    "Account couldn't be deleted - there are funds remaining");
            user.addTransaction(transaction);
            node.put("error", "Account couldn't be deleted - see org.poo.transactions for details")
                    .put("timestamp", timestamp);
        }
        output.addObject().put("command", "deleteAccount")
                .putPOJO("output", node)
                .put("timestamp", timestamp);
    }
}
