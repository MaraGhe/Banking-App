package org.poo.bankdata.people.accounts;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.visitorPattern.Visitable;
import org.poo.visitorPattern.Visitor;
import org.poo.bankdata.people.cards.Card;
import org.poo.fileio.CommandInput;
import org.poo.transactions.OnlinePaymentTransaction;
import org.poo.utils.Utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;

public class Account implements Visitable {
    private String alias;
    private String iban;
    private double balance;
    private String currency;
    private String accountType;
    private double minBalance;
    private ArrayList<Card> cards;
    private ArrayList<OnlinePaymentTransaction> onlinePayments = new ArrayList<>();

    private static final int MAX_DECIMALS = 13;

    public Account(final String alias, final String iban, final double balance,
                   final String currency, final String accountType, final ArrayList<Card> cards) {
        this.alias = alias;
        this.iban = iban;
        this.balance = balance;
        this.currency = currency;
        this.accountType = accountType;
        this.cards = cards;
        minBalance = -1;
    }

    public Account(final CommandInput input) {
        this(null, Utils.generateIBAN(), 0, input.getCurrency(),
                input.getAccountType(), new ArrayList<>());
    }

    /**
     * Let the Visitor operate on (visit)
     * the account, be it for paying or receiving money
     * @param visitor a PaymentOperator or ReceiverOperator
     * @param amount the operator will use
     */
    @Override
    public void accept(final Visitor visitor, final double amount) {
        visitor.visit(this, amount);
    }

    /**
     * Adds an OnlinePayment transaction to the list (used for reports)
     * @param transaction to be added
     */
    public void addPayment(final OnlinePaymentTransaction transaction) {
        onlinePayments.add(transaction);
    }

    /**
     * Converts the account into a JSON object suitable for output
     * @return an ObjectNode containing all account data
     */
    public ObjectNode convertJSON() {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode out = mapper.createObjectNode();
        ArrayNode cardsArray = mapper.createArrayNode();
        for (Card card : cards) {
            ObjectNode cardNode = card.convertJson();
            if (cardNode != null) {
                cardsArray.addPOJO(card.convertJson());
            }
        }

        BigDecimal roundedBalance = new BigDecimal(balance)
                .setScale(MAX_DECIMALS, RoundingMode.CEILING);
        roundedBalance.doubleValue();
        out.put("IBAN", iban)
                .put("balance", roundedBalance)
                .put("currency", currency)
                .put("type", accountType)
                .putPOJO("cards", cardsArray);
        return out;
    }

    /**
     * Finds a specific card
     * @param cardNumber of the card
     * @return the found Card or null if it couldn't be found
     */
    public Card getCard(final String cardNumber) {
        for (Card card : cards) {
            if (card.getCardNumber().equals(cardNumber)) {
                return card;
            }
        }
        return null;
    }

    public final ArrayList<OnlinePaymentTransaction> getOnlinePayments() {
        return onlinePayments;
    }

    /**
     * Function used by the SavingsAccount to set the interest rate
     */
    public void setInterestRate(final double interestRate) { }

    /**
     * Function used by the SavingsAccount to add the interest
     */
    public void addInterest() { }

    public final String getAlias() {
        return alias;
    }

    public final void setAlias(final String alias) {
        this.alias = alias;
    }

    public final String getIban() {
        return iban;
    }

    public final double getBalance() {
        return balance;
    }

    public final void setBalance(final double balance) {
        this.balance = balance;
    }

    public final String getCurrency() {
        return currency;
    }

    public final String getAccountType() {
        return accountType;
    }

    public final double getMinBalance() {
        return minBalance;
    }

    public final void setMinBalance(final double minBalance) {
        this.minBalance = minBalance;
    }

    public final ArrayList<Card> getCards() {
        return cards;
    }

    @Override
    public final void accept(final Visitor visitor) {
        visitor.visit(this, 0.0);
    }
}
