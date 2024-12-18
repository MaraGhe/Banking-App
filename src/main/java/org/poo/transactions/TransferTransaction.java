package org.poo.transactions;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.people.accounts.Account;

public class TransferTransaction extends Transaction {
    private double amount;
    private String currency;
    private String senderIBAN;
    private String receiverIBAN;
    private String transferType;

    public TransferTransaction(int timestamp, String description, Account sender,
                               Account receiver, double amount, String currency, String transferType) {
        super(timestamp, description);
        this.amount = amount;
        this.currency = currency;
        this.senderIBAN = sender.getIBAN();
        this.receiverIBAN = receiver.getIBAN();
        this.transferType = transferType;
    }

    @Override
    public ObjectNode convertJSON() {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode out = mapper.createObjectNode();
        out.put("timestamp", timestamp)
                .put("description", description)
                .put("amount", amount + " " + currency)
                .put("receiverIBAN", receiverIBAN)
                .put("senderIBAN", senderIBAN)
                .put("transferType", transferType);
        return out;
    }
}
