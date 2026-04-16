package org.poo.bankdata.people.cards;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.bankdata.people.User;
import org.poo.bankdata.people.accounts.Account;
import org.poo.utils.Utils;

public class Card {
    protected String cardNumber;
    protected String status;
    protected Account owner;
    protected User user;
    protected int timestamp;
    protected boolean exists = true;

    private static final int WARNING_STATUS_DIFF = 30;

    public Card(final User user, final Account owner) {
        cardNumber = Utils.generateCardNumber();
        status = "active";
        this.user = user;
        this.owner = owner;
    }

    /**
     * converts the card data into JSON format
     * @return an ObjectNode with the card information
     */
    public ObjectNode convertJson() {
        if (exists) {
            ObjectMapper mapper = new ObjectMapper();
            ObjectNode node = mapper.createObjectNode();
            node.put("cardNumber", cardNumber);
            node.put("status", status);
            return node;
        }
        return null;
    }

    /**
     * OneTimeCards will be deleted and a new OneTimeCard will be created
     * All Cards will have their timestamp set
     * (useful for reports and transactions with OneTimeCards)
     * @param newTimestamp at which the online payment took place
     */
    public void hasBeenUsed(final int newTimestamp) {
        timestamp = newTimestamp;
        updateStatus();
    }

    /**
     * Updates the Card's status by checking the owner's balance
     * against its minimum balance
     */
    public void updateStatus() {
        if (status.equals("frozen")) {
            return;
        }

        if (owner.getBalance() <= owner.getMinBalance()) {
            status = "frozen";
        } else {
            if (owner.getBalance() - owner.getMinBalance() <= WARNING_STATUS_DIFF) {
                status = "warning";
            } else {
                status = "active";
            }
        }
    }

    public final String getCardNumber() {
        return cardNumber;
    }

    public final void setCardNumber(final String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public final String getStatus() {
        return status;
    }

    public final void setStatus(final String status) {
        this.status = status;
    }

    public final Account getOwner() {
        return owner;
    }

    public final boolean isExists() {
        return exists;
    }
}
