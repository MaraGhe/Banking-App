package org.poo.transactions;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

public class OnlinePaymentTransaction extends Transaction {
    private double amount;
    private String merchant;

    public OnlinePaymentTransaction(int timestamp, String description,
                                    double amount, String merchant) {
        super(timestamp, description);
        this.amount = amount;
        this.merchant = merchant;
    }

    @Override
    public ObjectNode convertJSON() {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode out = mapper.createObjectNode();
        out.put("timestamp", timestamp)
                .put("description", description)
                .put("amount", roundedAmountCeiling(amount))
                .put("commerciant", merchant);
        return out;
    }

    public double getAmount() {
        return amount;
    }

    public String getMerchant() {
        return merchant;
    }
}
