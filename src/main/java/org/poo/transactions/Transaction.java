package org.poo.transactions;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Transaction {
    protected int timestamp;
    protected String description;

    private int maxDecimals = 13;

    public Transaction() {}

    public Transaction(int timestamp, String description) {
        this.timestamp = timestamp;
        this.description = description;
    }

    public ObjectNode convertJSON() {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode out = mapper.createObjectNode();
        out.put("timestamp", timestamp)
                .put("description", description);
        return out;
    }

    public boolean canAppearInReport() {
        if (description.contains("create"))
            return false;
        return true;
    }

    public int getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(int timestamp) {
        this.timestamp = timestamp;
    }

    public double roundedAmountCeiling(double amount) {
        BigDecimal roundedAmount = new BigDecimal(amount).setScale(maxDecimals + 1, RoundingMode.CEILING);
        return roundedAmount.doubleValue();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setCardNumber(String cardNumber) {}
}
