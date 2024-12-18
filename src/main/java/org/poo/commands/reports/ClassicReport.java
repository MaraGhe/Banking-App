package org.poo.commands.reports;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.commands.Command;
import org.poo.people.User;
import org.poo.people.accounts.Account;
import org.poo.transactions.Transaction;

import java.util.ArrayList;

public class ClassicReport implements Command {
    protected int startTimestamp;
    protected int endTimestamp;
    protected Account account;
    protected User user;
    protected ArrayNode output;
    protected int timestamp;

    public ClassicReport() {}

    public ClassicReport (int startTimestamp, int endTimestamp, Account account,
                          User user, ArrayNode output, int timestamp) {
        this.startTimestamp = startTimestamp;
        this.endTimestamp = endTimestamp;
        this.account = account;
        this.user = user;
        this.output = output;
        this.timestamp = timestamp;
    }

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
            for (Transaction transaction : user.getTransactions())
                if (transaction.getTimestamp() >= startTimestamp
                        && transaction.getTimestamp() <= endTimestamp
                        && transaction.getTimestamp() != lastTimestamp) {
                    lastTimestamp = transaction.getTimestamp();
                    if (!account.getAccountType().equals("savings")
                            || transaction.getDescription().contains("interest"))
                        transactions.add(transaction.convertJSON());
                }

            accountNode.put("IBAN", account.getIBAN())
                    .put("balance", account.getBalance())
                    .put("currency", account.getCurrency())
                    .putPOJO("transactions", transactions);
        }

        output.addObject().put("command", "report")
                .putPOJO("output", accountNode)
                .put("timestamp", timestamp);
    }
}
