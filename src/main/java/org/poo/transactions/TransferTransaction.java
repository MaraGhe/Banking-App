package org.poo.transactions;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.bankdata.people.accounts.Account;

public class TransferTransaction extends Transaction {
    private double amount;
    private String currency;
    private String senderIBAN;
    private String receiverIBAN;
    private String transferType;

    public TransferTransaction(final int timestamp, final String description, final Account sender,
                               final Account receiver, final double amount, final String currency,
                               final String transferType) {
        super(timestamp, description);
        this.amount = amount;
        this.currency = currency;
        this.senderIBAN = sender.getIban();
        this.receiverIBAN = receiver.getIban();
        this.transferType = transferType;
    }

    @Override
    public final ObjectNode convertJSON() {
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

    @Override
    public final int concernsAccount(final String iban) {
        if (iban.equals(senderIBAN) || iban.equals(receiverIBAN)) {
            return 1;
        }
        return 0;
    }
}
