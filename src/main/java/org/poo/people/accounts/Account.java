package org.poo.people.accounts;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.moneyHandling.MoneyHandler;
import org.poo.people.cards.Card;
import org.poo.fileio.CommandInput;
import org.poo.transactions.OnlinePaymentTransaction;
import org.poo.utils.Utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;

public class Account {
    private String alias;
    private String IBAN;
    private double balance;
    private String currency;
    private String accountType;
    private double minBalance;
    private ArrayList<Card> cards;
    private ArrayList<OnlinePaymentTransaction> onlinePayments = new ArrayList<>() ;

    private int maxDecimals = 13;

    public Account(String alias, String IBAN, double balance,
                   String currency, String accountType, ArrayList<Card> cards) {
        this.alias = alias;
        this.IBAN = IBAN;
        this.balance = balance;
        this.currency = currency;
        this.accountType = accountType;
        this.cards = cards;
        minBalance = -1;
    }

    public Account (CommandInput input) {
        this(null, Utils.generateIBAN(), 0, input.getCurrency(),
                input.getAccountType(), new ArrayList<>());
    }

    public void payOrReceive(MoneyHandler visitor, double amount) {
        visitor.operate(this, amount);
    }

    public void addPayment(OnlinePaymentTransaction transaction) {
        onlinePayments.add(transaction);
    }

    public ObjectNode convertJSON() {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode out = mapper.createObjectNode();
        ArrayNode cardsArray = mapper.createArrayNode();
        for (Card card : cards) {
            ObjectNode cardNode = card.toJson();
            if (cardNode != null)
                cardsArray.addPOJO(card.toJson());
        }

        BigDecimal roundedBalance = new BigDecimal(balance).setScale(maxDecimals, RoundingMode.CEILING);
        roundedBalance.doubleValue();
        out.put("IBAN", IBAN)
                .put("balance", roundedBalance)
                .put("currency", currency)
                .put("type", accountType)
                .putPOJO("cards", cardsArray);
        return out;
    }

    public Card getCard(String cardNumber) {
        for (Card card : cards) {
            if (card.getCardNumber().equals(cardNumber)) {
                return card;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        String s = IBAN + ": ";
        for (Card card : cards) {
            s += card.getCardNumber() + ", ";
        }
        return s;
    }

    public ArrayList<OnlinePaymentTransaction> getOnlinePayments() {
        return onlinePayments;
    }

    public void setInterestRate(double interestRate) {}

    public void addInterest() {}

    public String getAlias() {
        return alias;
    }

    public void setAlias(String alias) {
        this.alias = alias;
    }

    public String getIBAN() {
        return IBAN;
    }

    public void setIBAN(String IBAN) {
        this.IBAN = IBAN;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public double getMinBalance() {
        return minBalance;
    }

    public void setMinBalance(double minBalance) {
        this.minBalance = minBalance;
    }

    public ArrayList<Card> getCards() {
        return cards;
    }

    public void setCards(ArrayList<Card> cards) {
        this.cards = cards;
    }
}