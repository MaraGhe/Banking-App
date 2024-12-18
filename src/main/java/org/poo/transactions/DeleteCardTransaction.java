package org.poo.transactions;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

public class DeleteCardTransaction extends Transaction {
    private String account;
    private String card;
    private String cardHolder;

    public DeleteCardTransaction(int timestamp, String description, String account, String card, String cardHolder) {
        super(timestamp, description);
        this.account = account;
        this.card = card;
        this.cardHolder = cardHolder;
    }

    @Override
    public ObjectNode convertJSON() {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode out = mapper.createObjectNode();
        out.put("timestamp", timestamp)
                .put("description", description)
                .put("account", account)
                .put("card", card)
                .put("cardHolder", cardHolder);
        return out;
    }
}
