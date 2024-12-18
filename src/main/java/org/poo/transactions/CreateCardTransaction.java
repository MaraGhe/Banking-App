package org.poo.transactions;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

public class CreateCardTransaction extends Transaction {
    private String account;
    private String cardNumber;
    private String cardHolder;

    public CreateCardTransaction(final int timestamp, final String description,
                                 final String account, final String cardNumber,
                                 final String cardHolder) {
        super(timestamp, description);
        this.account = account;
        this.cardNumber = cardNumber;
        this.cardHolder = cardHolder;
    }

    @Override
    public final ObjectNode convertJSON() {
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
    public final void setCardNumber(final String cardNumber) {
        this.cardNumber = cardNumber;
    }

    @Override
    public final int concernsAccount(final String iban) {
        if (account.equals(iban)) {
            return 1;
        }
        return 0;
    }
}
