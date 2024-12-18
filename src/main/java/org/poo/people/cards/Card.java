package org.poo.people.cards;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.people.accounts.Account;
import org.poo.utils.Utils;

public class Card {
    protected String cardNumber;
    protected String status;
    protected Account owner;

    public Card(Account owner) {
        cardNumber = Utils.generateCardNumber();
        status = "active";
        this.owner = owner;
    }

    public ObjectNode toJson() {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode node = mapper.createObjectNode();
        node.put("cardNumber", cardNumber);
        node.put("status", status);
        return node;
    }

    public void hasBeenUsed() {
        updateStatus();
    }

    public void updateStatus() {
        if (status.equals("frozen"))
            return;

        if (owner.getBalance() <= owner.getMinBalance())
            status = "frozen";
        else
            if (owner.getBalance() - owner.getMinBalance() <= 30)
                status = "warning";
            else
                status = "active";
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Account getOwner() {
        return owner;
    }
}
