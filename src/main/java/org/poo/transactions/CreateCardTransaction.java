package org.poo.transactions;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

public class CreateCardTransaction extends Transaction{
    private String account;
    private String cardNumber;
    private String cardHolder;

    public CreateCardTransaction(int timestamp, String description, String account,
                                 String cardNumber, String cardHolder) {
        super(timestamp, description);
        this.account = account;
        this.cardNumber = cardNumber;
        this.cardHolder = cardHolder;
    }

    @Override
    public ObjectNode convertJSON() {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode out = mapper.createObjectNode();
        out.put("timestamp", timestamp)
                .put("description", description)
                .put("account", account)
                .put("card", cardNumber)
                .put("cardHolder", cardHolder);
        return out;
    }

    @Override
    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }
}
