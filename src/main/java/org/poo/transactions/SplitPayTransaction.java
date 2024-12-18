package org.poo.transactions;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.people.accounts.Account;

import java.util.ArrayList;

public class SplitPayTransaction extends Transaction {
    private double amount;
    private String currency;
    private ArrayList<String> accounts = new ArrayList<>();

    public SplitPayTransaction(int timestamp, String description, double amount,
                               String currency, ArrayList<Account> accounts) {
        super(timestamp, description);
       this.amount = amount;
       this.currency = currency;
       for (Account account : accounts) {
           this.accounts.add(account.getIBAN());
       }
    }

    public SplitPayTransaction() {}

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

    public String getCurrency() {
        return currency;
    }

    public double getAmount() {
        return amount;
    }

    public ArrayList<String> getAccounts() {
        return accounts;
    }
    public void setAmount(double amount) {
        this.amount = amount;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public void setAccounts(ArrayList<String> accounts) {
        this.accounts = accounts;
    }
}
