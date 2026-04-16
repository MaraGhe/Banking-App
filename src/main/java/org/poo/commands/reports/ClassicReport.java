package org.poo.commands.reports;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.commands.Command;
import org.poo.bankdata.people.User;
import org.poo.bankdata.people.accounts.Account;
import org.poo.transactions.Transaction;

import java.util.ArrayList;

public class ClassicReport implements Command {
    protected int startTimestamp;
    protected int endTimestamp;
    protected Account account;
    protected User user;
    protected ArrayNode output;
    protected int timestamp;

    public ClassicReport() { }

    public ClassicReport(final int startTimestamp, final int endTimestamp, final Account account,
                          final User user, final ArrayNode output, final int timestamp) {
        this.startTimestamp = startTimestamp;
        this.endTimestamp = endTimestamp;
        this.account = account;
        this.user = user;
        this.output = output;
        this.timestamp = timestamp;
    }

    /**
     * Prints the report. Overridden by the SpendingsReport class
     */
    @Override
    public void execute() {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode accountNode = mapper.createObjectNode();

        if (account == null) {
            accountNode.put("description", "Account not found")
                    .put("timestamp", timestamp);
        } else {
            ArrayList<ObjectNode> transactions = new ArrayList<>();
            int lastTimestamp = -1;
            for (Transaction transaction : user.getTransactions()) {
                if (transaction.getTimestamp() >= startTimestamp
                        && transaction.getTimestamp() <= endTimestamp
                        && transaction.getTimestamp() != lastTimestamp
                        && transaction.concernsAccount(account.getIban()) != 0) {
                    if (!account.getAccountType().equals("savings")
                            || transaction.getDescription().contains("interest")) {
                        transactions.add(transaction.convertJSON());
                        lastTimestamp = transaction.getTimestamp();
                    }
                }
            }

            accountNode.put("IBAN", account.getIban())
                    .put("balance", account.getBalance())
                    .put("currency", account.getCurrency())
                    .putPOJO("transactions", transactions);
        }

        output.addObject().put("command", "report")
                .putPOJO("output", accountNode)
                .put("timestamp", timestamp);
    }
}
