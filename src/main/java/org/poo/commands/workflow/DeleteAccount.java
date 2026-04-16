package org.poo.commands.workflow;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.commands.Command;
import org.poo.bankdata.people.User;
import org.poo.bankdata.people.accounts.Account;
import org.poo.transactions.Transaction;

public class DeleteAccount implements Command {
    private User user;
    private Account account;
    private ArrayNode output;
    private int timestamp;

    public DeleteAccount(final User user, final Account account,
                         final ArrayNode output, final int timestamp) {
        this.user = user;
        this.account = account;
        this.output = output;
        this.timestamp = timestamp;
    }

    @Override
    public final void execute() {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode node = mapper.createObjectNode();
        if (account.getBalance() == 0) {
            account.getCards().clear();
            user.getAccounts().remove(account);
            node.put("success", "Account deleted")
                    .put("timestamp", timestamp);
        } else {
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
