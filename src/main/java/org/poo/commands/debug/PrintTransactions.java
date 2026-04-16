package org.poo.commands.debug;

import com.fasterxml.jackson.databind.node.ArrayNode;
import org.poo.commands.Command;
import org.poo.bankdata.people.User;

public class PrintTransactions implements Command {
    private User user;
    private ArrayNode output;
    private int timestamp;

    public PrintTransactions(final User user, final ArrayNode output, final int timestamp) {
        this.user = user;
        this.output = output;
        this.timestamp = timestamp;
    }

    @Override
    public final void execute() {
        output.addObject().put("command", "printTransactions")
                .putPOJO("output", user.getTransactionsJSON())
                .put("timestamp", timestamp);
    }
}
