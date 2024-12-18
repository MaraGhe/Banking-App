package org.poo.transactions;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

public class SplitPayErrorTransaction extends SplitPayTransaction {
    private String error;

    public SplitPayErrorTransaction(final SplitPayTransaction transaction, final String error) {
        timestamp = transaction.getTimestamp();
        description = transaction.getDescription();
        setAmount(transaction.getAmount());
        setCurrency(transaction.getCurrency());
        setAccounts(transaction.getAccounts());
        this.error = error;
    }

    @Override
    public final ObjectNode convertJSON() {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode out = mapper.createObjectNode();
        out.put("timestamp", timestamp)
                .put("description", description)
                .put("error", error)
                .put("amount", getAmount())
                .put("currency", getCurrency())
                .putPOJO("involvedAccounts", getAccounts());
        return out;
    }
}
