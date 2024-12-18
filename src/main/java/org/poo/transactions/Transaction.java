package org.poo.transactions;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Transaction {
    protected int timestamp;
    protected String description;

    private static final int MAX_DECIMALS = 13;

    public Transaction() { }

    public Transaction(final int timestamp, final String description) {
        this.timestamp = timestamp;
        this.description = description;
    }

    /**
     * Converts the transaction into a JSON object.
     * Adapted for every type of transaction.
     * @return an ObjectNode containing all the information
     * about the transaction
     */
    public ObjectNode convertJSON() {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode out = mapper.createObjectNode();
        out.put("timestamp", timestamp)
                .put("description", description);
        return out;
    }

    /**
     * Rounds the amount to the bigger value with MAX_DECIMALS decimals
     * @param amount to be rounded
     * @return the rounded amount
     */
    public double roundedAmountCeiling(final double amount) {
        BigDecimal roundedAmount = new BigDecimal(amount).setScale(
                MAX_DECIMALS + 1, RoundingMode.CEILING);
        return roundedAmount.doubleValue();
    }

    /**
     * Checks is a transaction involves a certain account
     * @param iban of the account
     * @return -1 if the transaction doesn't store any account ibans,
     * 0 if the transaction doesn't involve the account and 1 if it does
     */
    public int concernsAccount(final String iban) {
        return -1;
    }

    /**
     * Sets the transaction's card number if the
     * transaction has a cardNumber field
     * @param cardNumber the new card number
     */
    public void setCardNumber(final String cardNumber) { }

    public final int getTimestamp() {
        return timestamp;
    }

    public final void setTimestamp(final int timestamp) {
        this.timestamp = timestamp;
    }

    public final String getDescription() {
        return description;
    }

    public final void setDescription(final String description) {
        this.description = description;
    }
}
