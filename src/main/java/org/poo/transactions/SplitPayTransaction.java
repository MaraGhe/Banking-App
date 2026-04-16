package org.poo.transactions;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.bankdata.people.accounts.Account;

import java.util.ArrayList;

public class SplitPayTransaction extends Transaction {
    private double amount;
    private String currency;
    private ArrayList<String> accounts = new ArrayList<>();

    public SplitPayTransaction(final int timestamp, final String description, final double amount,
                               final String currency, final ArrayList<Account> accounts) {
        super(timestamp, description);
       this.amount = amount;
       this.currency = currency;
       for (Account account : accounts) {
           this.accounts.add(account.getIban());
       }
    }

    public SplitPayTransaction() { }

    /**
     * Converts a split payment transaction into a JSON object.
     * Works with split payment error transactions too
     * @return the JSON ObjectNode
     */
    @Override
    public ObjectNode convertJSON() {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode out = mapper.createObjectNode();
        out.put("timestamp", timestamp)
                .put("description", description)
                .put("amount", amount)
                .put("currency", currency)
                .putPOJO("involvedAccounts", accounts);
        return out;
    }

    public final String getCurrency() {
        return currency;
    }

    public final double getAmount() {
        return amount;
    }

    public final ArrayList<String> getAccounts() {
        return accounts;
    }

    public final void setAmount(final double amount) {
        this.amount = amount;
    }

    public final void setCurrency(final String currency) {
        this.currency = currency;
    }

    public final void setAccounts(final ArrayList<String> accounts) {
        this.accounts = accounts;
    }

    @Override
    public final int concernsAccount(final String iban) {
        if (accounts.contains(iban)) {
            return 1;
        }
        return 0;
    }
}
